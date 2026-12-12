param([switch]$Offline)
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
Set-Location (Split-Path $PSScriptRoot -Parent)
$base = (Resolve-Path '..').Path
$storeLocal = (Resolve-Path '../wurados-store/.local').Path
$env:JAVA_HOME = (Resolve-Path "$base/.tools/jdk17.0.21_1").Path
$env:ANDROID_HOME = (Resolve-Path "$storeLocal/sdk").Path
$env:GRADLE_USER_HOME = (Resolve-Path "$storeLocal/gradle-home").Path
$env:ANDROID_USER_HOME = (Resolve-Path "$storeLocal/android-user").Path
$keystore = "$storeLocal/keys/smoke.p12"
$password = "$storeLocal/keys/smoke.key"
if ((Test-Path $keystore) -ne (Test-Path $password)) { throw 'Signing files are incomplete. Restore the original key pair.' }
if (!(Test-Path $keystore)) {
    [IO.File]::WriteAllText($password, [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32)))
    & "$env:JAVA_HOME/bin/keytool.exe" -genkeypair -alias wurados-smoke -storetype PKCS12 -keystore $keystore -storepass:file $password -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=WuradOS Smoke'
}
$env:ANDROID_KEYSTORE = $keystore
$env:ANDROID_STORE_PASSWORD = [IO.File]::ReadAllText($password)
$env:ANDROID_KEY_ALIAS = 'wurados-smoke'
$env:ANDROID_KEY_PASSWORD = $env:ANDROID_STORE_PASSWORD
$gradle = "$storeLocal/gradle-8.11.1/bin/gradle.bat"
$common = @(':app:assembleRelease','--console=plain')
if ($Offline) { $common += '--offline' }
New-Item -ItemType Directory -Force dist | Out-Null
& $gradle @common '-PsmokeCode=1' '-PsmokeVersion=1.0.0'
Copy-Item app/build/outputs/apk/release/app-release.apk dist/WuradOS-Smoke-1.0.0.apk -Force
& $gradle @common '-PsmokeCode=2' '-PsmokeVersion=1.1.0'
Copy-Item app/build/outputs/apk/release/app-release.apk dist/WuradOS-Smoke-1.1.0.apk -Force
