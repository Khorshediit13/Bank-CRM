@echo off
setlocal
cd /d "%~dp0"
set "BANKCRM_MODE=%~1"
powershell.exe -NoProfile -Command ^
 "$ErrorActionPreference='Stop';" ^
 "$choices=@(); if($env:JAVA_HOME){$choices+=Join-Path $env:JAVA_HOME 'bin/java.exe'};" ^
 "$choices+=@(Get-ChildItem -Path (Join-Path $env:USERPROFILE '.p2/pool/plugins') -Directory -Filter '*jre.full.win32.x86_64_21.*' -ErrorAction SilentlyContinue | ForEach-Object {Join-Path $_.FullName 'jre/bin/java.exe'});" ^
 "$choices+=@(Get-Command java.exe -All -ErrorAction SilentlyContinue | ForEach-Object Source);" ^
 "$java=$null; foreach($c in $choices){if((Test-Path -LiteralPath $c) -and ((& $c --version | Select-Object -First 1) -match '^(openjdk|java) 21[.]')){$java=$c; break}};" ^
 "if(!$java){throw 'Java 21 is required. Set JAVA_HOME to your Java 21 installation.'};" ^
 "$jar='target/bankcrm-backend-options.jar'; if(!(Test-Path $jar)){$jar='target/bankcrm-1.0.0.jar'}; if(!(Test-Path $jar)){throw 'BankCRM JAR is missing. Build with Maven first.'};" ^
 "if($env:BANKCRM_MODE -eq '--check'){& $java --version; Write-Host ('BankCRM JAR found: '+$jar); exit 0};" ^
 "if(!(Test-Path 'data/bankcrm-full.mv.db') -and !(Test-Path 'config/local-secrets.properties') -and !$env:BOOTSTRAP_PASSWORD){$key=Read-Host 'Set the initial admin password (at least 6 characters)' -AsSecureString; try{$env:BOOTSTRAP_PASSWORD=[pscredential]::new('admin',$key).GetNetworkCredential().Password}finally{$key.Dispose()}};" ^
 "Write-Host 'Starting BankCRM at http://localhost:8080'; & $java -jar $jar '--spring.profiles.active=demo'; exit $LASTEXITCODE"
if errorlevel 1 if /i not "%BANKCRM_MODE%"=="--check" pause
exit /b
