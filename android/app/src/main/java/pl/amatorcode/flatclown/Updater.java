package pl.amatorcode.flatclown;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Aktualizacje FlatClown na Androidzie.
 *
 * Zasady bezpieczeństwa:
 *  1. Sprawdza WYŁĄCZNIE oficjalne wydania z github.com/AmatorCode/FlatClown-App (stały adres w kodzie).
 *  2. Pobiera tylko przez HTTPS i tylko z hostów GitHuba (każde przekierowanie jest sprawdzane).
 *  3. Nic nie pobiera bez zgody użytkownika.
 *  4. Przed instalacją sprawdza, że pobrany APK:
 *     - ma tę samą nazwę pakietu,
 *     - ma wyższy numer wersji,
 *     - jest podpisany DOKŁADNIE tym samym kluczem co zainstalowana aplikacja,
 *     - (gdy GitHub podaje skrót) zgadza się jego SHA-256.
 *  5. Na końcu Android sam ponownie sprawdza podpis i odrzuci obcy klucz.
 */
final class Updater {

    private static final String RELEASES_API =
            "https://api.github.com/repos/AmatorCode/FlatClown-App/releases/latest";
    private static final Set<String> ALLOWED_HOSTS = new HashSet<>(Arrays.asList(
            "api.github.com",
            "github.com",
            "objects.githubusercontent.com",
            "release-assets.githubusercontent.com",
            "github-releases.githubusercontent.com"));
    private static final long LATER_MS = 6L * 3600 * 1000;
    private static final long MAX_APK = 200L * 1024 * 1024;

    private final Activity act;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final SharedPreferences prefs;
    private volatile boolean busy;
    private File pendingApk;

    Updater(Activity act) {
        this.act = act;
        this.prefs = act.getSharedPreferences("updater", Context.MODE_PRIVATE);
    }

    /** Po powrocie z ustawień "instaluj nieznane aplikacje" kończymy rozpoczętą instalację. */
    void onResume() {
        if (pendingApk != null && canInstall()) {
            File f = pendingApk;
            pendingApk = null;
            install(f);
        }
    }

    void check(boolean manual) {
        if (busy) return;
        if (!manual && System.currentTimeMillis() < prefs.getLong("laterUntil", 0)) return;
        busy = true;
        new Thread(() -> {
            try {
                JSONObject rel = new JSONObject(new String(get(RELEASES_API, 2_000_000), "UTF-8"));
                if (rel.optBoolean("draft") || rel.optBoolean("prerelease")) throw new IOException("draft");
                String tag = rel.optString("tag_name", "").replaceFirst("^[vV]", "");
                JSONObject asset = pickApk(rel.optJSONArray("assets"));
                String cur = BuildConfig.VERSION_NAME;
                if (asset == null || compare(tag, cur) <= 0) {
                    busy = false;
                    if (manual) toast(R.string.upd_latest);
                    return;
                }
                ui.post(() -> ask(tag, cur, asset));
            } catch (Exception e) {
                busy = false;
                if (manual) toast(R.string.upd_failed);
            }
        }, "fc-update-check").start();
    }

    private void ask(String tag, String cur, JSONObject asset) {
        if (act.isFinishing()) { busy = false; return; }
        new AlertDialog.Builder(act)
                .setTitle(R.string.upd_title)
                .setMessage(act.getString(R.string.upd_msg, tag, cur))
                .setCancelable(false)
                .setNegativeButton(R.string.upd_later, (d, w) -> {
                    prefs.edit().putLong("laterUntil", System.currentTimeMillis() + LATER_MS).apply();
                    busy = false;
                })
                .setPositiveButton(R.string.upd_update, (d, w) -> download(asset))
                .show();
    }

    private void download(JSONObject asset) {
        final AlertDialog dlg = new AlertDialog.Builder(act)
                .setTitle(R.string.upd_title)
                .setMessage(act.getString(R.string.upd_downloading, 0))
                .setCancelable(false)
                .show();
        new Thread(() -> {
            File out = new File(act.getCacheDir(), "update.apk");
            try {
                String url = asset.getString("browser_download_url");
                long size = asset.optLong("size", -1);
                if (size > MAX_APK) throw new IOException("too big");
                HttpURLConnection c = open(url);
                long total = c.getContentLengthLong() > 0 ? c.getContentLengthLong() : size;
                MessageDigest sha = MessageDigest.getInstance("SHA-256");
                try (InputStream in = c.getInputStream(); OutputStream os = new FileOutputStream(out)) {
                    byte[] buf = new byte[64 * 1024];
                    long done = 0; int n, lastPct = -1;
                    while ((n = in.read(buf)) > 0) {
                        os.write(buf, 0, n); sha.update(buf, 0, n); done += n;
                        if (done > MAX_APK) throw new IOException("too big");
                        if (total > 0) {
                            int pct = (int) (done * 100 / total);
                            if (pct != lastPct) {
                                lastPct = pct;
                                ui.post(() -> dlg.setMessage(act.getString(R.string.upd_downloading, pct)));
                            }
                        }
                    }
                } finally {
                    c.disconnect();
                }
                // Skrót SHA-256 podany przez GitHub (pole "digest": "sha256:...") – jeśli jest.
                String digest = asset.optString("digest", "");
                if (digest.startsWith("sha256:")) {
                    String got = hex(sha.digest());
                    if (!got.equalsIgnoreCase(digest.substring(7))) {
                        reject(dlg, out, R.string.upd_bad_file);
                        return;
                    }
                }
                int v = verify(out);
                if (v != 0) {
                    reject(dlg, out, v);
                    return;
                }
                ui.post(() -> {
                    dlg.dismiss();
                    install(out);
                });
            } catch (Exception e) {
                out.delete();
                ui.post(() -> { dlg.dismiss(); busy = false; });
                toast(R.string.upd_failed);
            }
        }, "fc-update-download").start();
    }

    private void reject(AlertDialog dlg, File f, int msg) {
        f.delete();
        ui.post(() -> {
            dlg.dismiss();
            busy = false;
            new AlertDialog.Builder(act)
                    .setTitle(R.string.upd_title)
                    .setMessage(msg)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
        });
    }

    /** 0 = OK, inaczej id komunikatu o odrzuceniu. */
    @SuppressWarnings("deprecation")
    private int verify(File apk) {
        PackageManager pm = act.getPackageManager();
        int flags = PackageManager.GET_SIGNATURES;
        if (Build.VERSION.SDK_INT >= 28) flags |= PackageManager.GET_SIGNING_CERTIFICATES;
        PackageInfo neu = pm.getPackageArchiveInfo(apk.getAbsolutePath(), flags);
        if (neu == null) return R.string.upd_bad_file;
        if (!act.getPackageName().equals(neu.packageName)) return R.string.upd_bad_file;
        long newCode = Build.VERSION.SDK_INT >= 28 ? neu.getLongVersionCode() : neu.versionCode;
        if (newCode <= BuildConfig.VERSION_CODE) return R.string.upd_bad_file;
        try {
            PackageInfo own = pm.getPackageInfo(act.getPackageName(), flags);
            Set<String> a = certs(own), b = certs(neu);
            if (a.isEmpty() || b.isEmpty() || !a.equals(b)) return R.string.upd_bad_sig;
        } catch (Exception e) {
            return R.string.upd_bad_sig;
        }
        return 0;
    }

    @SuppressWarnings("deprecation")
    private static Set<String> certs(PackageInfo pi) throws Exception {
        Signature[] sigs = null;
        if (Build.VERSION.SDK_INT >= 28 && pi.signingInfo != null) {
            sigs = pi.signingInfo.hasMultipleSigners()
                    ? pi.signingInfo.getApkContentsSigners()
                    : pi.signingInfo.getSigningCertificateHistory();
        }
        if (sigs == null || sigs.length == 0) sigs = pi.signatures;
        Set<String> out = new HashSet<>();
        if (sigs == null) return out;
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        for (Signature s : sigs) out.add(hex(md.digest(s.toByteArray())));
        return out;
    }

    private boolean canInstall() {
        return Build.VERSION.SDK_INT < 26 || act.getPackageManager().canRequestPackageInstalls();
    }

    private void install(File apk) {
        if (!canInstall()) {
            pendingApk = apk;
            new AlertDialog.Builder(act)
                    .setTitle(R.string.upd_allow_title)
                    .setMessage(R.string.upd_allow_msg)
                    .setNegativeButton(R.string.upd_later, (d, w) -> { pendingApk = null; busy = false; })
                    .setPositiveButton(R.string.upd_settings, (d, w) -> {
                        try {
                            act.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                    Uri.parse("package:" + act.getPackageName())));
                        } catch (Exception e) {
                            pendingApk = null; busy = false;
                        }
                    })
                    .show();
            return;
        }
        try {
            PackageInstaller pi = act.getPackageManager().getPackageInstaller();
            PackageInstaller.SessionParams params =
                    new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
            params.setAppPackageName(act.getPackageName());
            int id = pi.createSession(params);
            try (PackageInstaller.Session s = pi.openSession(id)) {
                try (InputStream in = new FileInputStream(apk);
                     OutputStream os = s.openWrite("base.apk", 0, apk.length())) {
                    byte[] buf = new byte[64 * 1024];
                    int n;
                    while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
                    s.fsync(os);
                }
                Intent i = new Intent(act, InstallReceiver.class);
                int pf = PendingIntent.FLAG_UPDATE_CURRENT;
                if (Build.VERSION.SDK_INT >= 31) pf |= PendingIntent.FLAG_MUTABLE;
                PendingIntent p = PendingIntent.getBroadcast(act, id, i, pf);
                s.commit(p.getIntentSender());
            }
        } catch (Exception e) {
            toast(R.string.upd_failed);
        } finally {
            busy = false;
        }
    }

    // ---------- sieć: tylko HTTPS, tylko hosty GitHuba ----------

    private static HttpURLConnection open(String url) throws IOException {
        for (int hop = 0; hop < 6; hop++) {
            URL u = new URL(url);
            if (!"https".equals(u.getProtocol()) || !ALLOWED_HOSTS.contains(u.getHost().toLowerCase(Locale.ROOT)))
                throw new IOException("host not allowed: " + u.getHost());
            HttpURLConnection c = (HttpURLConnection) u.openConnection();
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(15000);
            c.setReadTimeout(30000);
            c.setRequestProperty("User-Agent", "FlatClown-Android/" + BuildConfig.VERSION_NAME);
            c.setRequestProperty("Accept", url.equals(RELEASES_API) ? "application/vnd.github+json" : "application/octet-stream");
            int code = c.getResponseCode();
            if (code >= 300 && code < 400) {
                String loc = c.getHeaderField("Location");
                c.disconnect();
                if (loc == null) throw new IOException("redirect");
                url = new URL(u, loc).toString();
                continue;
            }
            if (code != 200) { c.disconnect(); throw new IOException("HTTP " + code); }
            return c;
        }
        throw new IOException("too many redirects");
    }

    private static byte[] get(String url, int max) throws IOException {
        HttpURLConnection c = open(url);
        try (InputStream in = c.getInputStream()) {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) {
                bo.write(buf, 0, n);
                if (bo.size() > max) throw new IOException("too big");
            }
            return bo.toByteArray();
        } finally {
            c.disconnect();
        }
    }

    // ---------- pomocnicze ----------

    private static JSONObject pickApk(JSONArray assets) {
        if (assets == null) return null;
        for (int i = 0; i < assets.length(); i++) {
            JSONObject a = assets.optJSONObject(i);
            if (a == null) continue;
            String n = a.optString("name", "").toLowerCase(Locale.ROOT);
            if (n.endsWith(".apk") && !n.contains("unsigned")) return a;
        }
        return null;
    }

    /** Porównuje wersje typu 2026.12.06.04. */
    static int compare(String a, String b) {
        String[] x = a.split("\\."), y = b.split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            long p = i < x.length ? num(x[i]) : 0, q = i < y.length ? num(y[i]) : 0;
            if (p != q) return p < q ? -1 : 1;
        }
        return 0;
    }

    private static long num(String s) {
        try { return Long.parseLong(s.replaceAll("[^0-9]", "")); } catch (Exception e) { return -1; }
    }

    private static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte v : b) sb.append(String.format("%02x", v));
        return sb.toString();
    }

    private void toast(int res) {
        ui.post(() -> Toast.makeText(act, res, Toast.LENGTH_LONG).show());
    }
}
