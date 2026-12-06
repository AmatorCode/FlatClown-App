"""Ustawia nową wersję aplikacji (RRRR.MM.DD.NN) w index.html, sw.js i version.json.
Uruchom przed każdym wysłaniem zmian na GitHub:  python3 tools/bump_version.py
Zainstalowane aplikacje zobaczą nową wersję i zapytają użytkownika, czy ją pobrać."""
import os, re, json, datetime
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
p = lambda f: os.path.join(ROOT, f)
cur = json.load(open(p('version.json')))['version']
today = datetime.date.today().strftime('%Y.%m.%d')
n = int(cur.split('.')[-1]) + 1 if cur.startswith(today) else 1
new = f'{today}.{n:02d}'
for f, pat, rep in [('index.html', r"const APP_VERSION='[^']*';", f"const APP_VERSION='{new}';"),
                    ('sw.js', r"const VERSION='[^']*';", f"const VERSION='{new}';")]:
    s = open(p(f), encoding='utf-8').read(); s2 = re.sub(pat, rep, s, count=1)
    assert s2 != s or new == cur, f'nie znaleziono wersji w {f}'
    open(p(f), 'w', encoding='utf-8').write(s2)
json.dump({'version': new}, open(p('version.json'), 'w')); open(p('version.json'), 'a').write('\n')
print(cur, '->', new)
