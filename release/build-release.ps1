# Timemanage 一键打包脚本：构建 release -> zipalign -> apksigner 签名
$ErrorActionPreference = 'Stop'
$env:JAVA_HOME = 'D:\1\jbr'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$bt = 'D:\dev\android\SDK\build-tools\36.0.0'
$version = '1.0'   # 每次发版改这里，并同步改 build.gradle.kts 的 versionCode/versionName

Set-Location 'D:\Timemanage'
.\gradlew.bat assembleRelease --console=plain
if ($LASTEXITCODE -ne 0) { throw 'Gradle 构建失败' }

$src     = 'D:\Timemanage\app\build\outputs\apk\release\app-release-unsigned.apk'
$aligned = 'D:\Timemanage\app\build\outputs\apk\release\app-release-aligned.apk'
$out     = "D:\Timemanage\dist\Timemanage-v$version.apk"
New-Item -ItemType Directory -Force 'D:\Timemanage\dist' | Out-Null

& "$bt\zipalign.exe" -p -f 4 $src $aligned
if ($LASTEXITCODE -ne 0) { throw 'zipalign 失败' }

& "$bt\apksigner.bat" sign `
    --ks 'D:\Timemanage\release\timemanage-release.jks' `
    --ks-key-alias timemanage `
    --ks-pass 'pass:2E5j8EaXgSLWfsui' `
    --key-pass 'pass:2E5j8EaXgSLWfsui' `
    --out $out $aligned
if ($LASTEXITCODE -ne 0) { throw '签名失败' }

& "$bt\apksigner.bat" verify --print-certs $out | Select-Object -First 3
Write-Host "`n完成: $out" -ForegroundColor Green
