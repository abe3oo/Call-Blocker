$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
$sdk='D:\Android\Sdk'
$bt="$sdk\build-tools\36.0.0"
$jar="$sdk\platforms\android-36\android.jar"
function RunTool($tool) { & $tool @args; if($LASTEXITCODE){throw "$tool failed"} }
$dir="work\build-"+[guid]::NewGuid().ToString('N').Substring(0,8)
New-Item -ItemType Directory -Force "$dir\classes","$dir\test",'outputs' | Out-Null
$main='app\src\main'
RunTool "$bt\aapt2.exe" compile --dir "$main\res" -o "$dir\res.zip"
RunTool "$bt\aapt2.exe" link -I $jar --manifest "$main\AndroidManifest.xml" --java "$dir\gen" -o "$dir\base.apk" "$dir\res.zip"
$src=(Get-ChildItem "$main\java","$dir\gen" -Recurse -Filter *.java).FullName
RunTool javac -encoding UTF-8 --release 11 -cp $jar -d "$dir\classes" @src
RunTool javac --release 11 -cp "$dir\classes" -d "$dir\test" tests\Test.java
RunTool java -cp "$dir\classes;$dir\test" ir.callshield.Test
RunTool jar cf "$dir\app.jar" -C "$dir\classes" .
RunTool "$bt\d8.bat" --min-api 29 --lib $jar --output $dir "$dir\app.jar"
RunTool jar uf "$dir\base.apk" -C $dir classes.dex
RunTool "$bt\zipalign.exe" -f 4 "$dir\base.apk" "$dir\ready.apk"
$key='work\callshield-test.jks'
if(!(Test-Path $key)){RunTool keytool -genkeypair -keystore $key -storepass android -keypass android -alias callshield -dname 'CN=CallShield Test' -keyalg RSA -keysize 2048 -validity 10000}
$out='outputs\CallShield-1.1.1.apk'
RunTool "$bt\apksigner.bat" sign --ks $key --ks-pass pass:android --out $out "$dir\ready.apk"
RunTool "$bt\apksigner.bat" verify --verbose $out
RunTool "$bt\aapt2.exe" dump badging $out
