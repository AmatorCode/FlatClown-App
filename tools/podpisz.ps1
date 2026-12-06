# FlatClown – podpis APK Twoim kluczem (Windows).
# Klucz powstaje i zostaje TYLKO na tym komputerze: %USERPROFILE%\FlatClown-klucz\flatclown-release.jks
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$D = $PSScriptRoot
$KeyDir = Join-Path $env:USERPROFILE 'FlatClown-klucz'
$KS = Join-Path $KeyDir 'flatclown-release.jks'
$APKSIGNER_SHA = '2defad215d7ff52968a409cde528cdaef7918b115e276b8e3378ca7a178e4180'

function Krok($t) { Write-Host ''; Write-Host "=== $t ===" -ForegroundColor Cyan }

# --- 0. Sprawdzenie plików ---
$jar = Join-Path $D 'apksigner.jar'
if (-not (Test-Path $jar)) { throw "Brak apksigner.jar w $D" }
if ((Get-FileHash $jar -Algorithm SHA256).Hash.ToLower() -ne $APKSIGNER_SHA) { throw 'apksigner.jar ma zly skrot SHA-256 – przerywam.' }
$in = Get-ChildItem $D -Filter 'FlatClown-*-unsigned.apk' | Sort-Object { [version](($_.Name -replace '^FlatClown-','' -replace '-unsigned\.apk$','') -replace '\.0+(\d)','.$1') } | Select-Object -Last 1
if (-not $in) { throw "Brak pliku *-unsigned.apk w $D" }

# --- 1. Java (przenosna, bez instalacji) ---
Krok '1/3 Java'
$java = $null; $keytool = $null
$jreDir = Join-Path $D 'jre'
$found = Get-ChildItem $jreDir -Recurse -Filter java.exe -ErrorAction SilentlyContinue | Select-Object -First 1
if (-not $found) {
  $sys = Get-Command java.exe -ErrorAction SilentlyContinue
  $sysK = Get-Command keytool.exe -ErrorAction SilentlyContinue
  if ($sys -and $sysK) { $java = $sys.Source; $keytool = $sysK.Source }
}
if (-not $java -and -not $found) {
  Write-Host 'Pobieram przenosna Jave (Eclipse Temurin JRE 17, ok. 45 MB) z api.adoptium.net ...'
  $meta = Invoke-RestMethod 'https://api.adoptium.net/v3/assets/latest/17/hotspot?architecture=x64&image_type=jre&os=windows&vendor=eclipse'
  $pkg = ($meta | Where-Object { $_.binary.package.name -like '*.zip' } | Select-Object -First 1).binary.package
  if (-not $pkg) { throw 'Nie znaleziono paczki JRE.' }
  if ($pkg.link -notlike 'https://github.com/adoptium/*') { throw "Nieoczekiwany adres: $($pkg.link)" }
  $zip = Join-Path $D 'jre.zip'
  Invoke-WebRequest $pkg.link -OutFile $zip -UseBasicParsing
  if ((Get-FileHash $zip -Algorithm SHA256).Hash.ToLower() -ne $pkg.checksum.ToLower()) { Remove-Item $zip; throw 'Zly skrot SHA-256 Javy – przerywam.' }
  Expand-Archive $zip $jreDir -Force
  Remove-Item $zip
  $found = Get-ChildItem $jreDir -Recurse -Filter java.exe | Select-Object -First 1
}
if ($found) { $java = $found.FullName; $keytool = Join-Path $found.DirectoryName 'keytool.exe' }
Write-Host "Java: $java"

# --- 2. Klucz ---
Krok '2/3 Twoj klucz'
if (-not (Test-Path $KS)) {
  New-Item -ItemType Directory -Force $KeyDir | Out-Null
  Write-Host 'Tworze NOWY klucz. Za chwile wpiszesz haslo (2 razy). Zapamietaj je!' -ForegroundColor Yellow
  Write-Host '(Podczas wpisywania hasla nic sie nie wyswietla – to normalne.)'
  & $keytool -genkeypair -keystore $KS -storetype PKCS12 -alias flatclown -keyalg RSA -keysize 4096 -validity 10000 -dname 'CN=AmatorCode, O=FlatClown, C=PL'
  if ($LASTEXITCODE -ne 0 -or -not (Test-Path $KS)) { throw 'Nie udalo sie utworzyc klucza.' }
  Write-Host "Klucz zapisany: $KS" -ForegroundColor Green
} else {
  Write-Host "Uzywam istniejacego klucza: $KS"
}

# --- 3. Podpis ---
Krok '3/3 Podpis APK'
$out = Join-Path $D ($in.Name -replace '-unsigned\.apk$', '.apk')
Write-Host "Podpisuje $($in.Name). Wpisz haslo klucza:" -ForegroundColor Yellow
& $java -jar $jar sign --ks $KS --ks-key-alias flatclown --out $out $in.FullName
if ($LASTEXITCODE -ne 0) { throw 'Podpis nie powiodl sie (zle haslo?). Uruchom ponownie.' }
Remove-Item "$out.idsig" -ErrorAction SilentlyContinue
& $java -jar $jar verify --print-certs $out | Select-String 'Signer #1 certificate (DN|SHA-256)'
if ($LASTEXITCODE -ne 0) { throw 'Weryfikacja podpisu nie powiodla sie.' }

Write-Host ''
Write-Host "GOTOWE: $out" -ForegroundColor Green
Write-Host ''
Write-Host 'ZROB KOPIE ZAPASOWA folderu z kluczem (pendrive / menedzer hasel) i zapamietaj haslo:' -ForegroundColor Yellow
Write-Host "  $KeyDir"
Write-Host 'Bez klucza i hasla nie wydasz juz zadnej aktualizacji FlatClown na Androida.'
