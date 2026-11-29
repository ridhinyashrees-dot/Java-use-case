<#
  GridSilo - one-click start script for Windows.
  Run from the project folder (VS Code terminal or PowerShell):

      powershell -ExecutionPolicy Bypass -File .\run.ps1
#>

$ErrorActionPreference = "Stop"
Set-Location -Path $PSScriptRoot
$ProgressPreference = "SilentlyContinue"

function Stop-WithError([string]$Message) {
    Write-Host ""
    Write-Host "ERROR: $Message" -ForegroundColor Red
    Write-Host ""
    exit 1
}

function Test-Port([int]$Port) {
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $async = $client.BeginConnect("127.0.0.1", $Port, $null, $null)
        if ($async.AsyncWaitHandle.WaitOne(1500) -and $client.Connected) { return $true }
        return $false
    } catch { return $false } finally { $client.Close() }
}

Write-Host ""
Write-Host "=== GridSilo - Grain Silo Management ===" -ForegroundColor Green
Write-Host ""

# ---------------------------------------------------------------
# 1) Java 21
# ---------------------------------------------------------------
if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    Stop-WithError "Java was not found. Install JDK 21 (for example Eclipse Temurin 21 from https://adoptium.net), then reopen VS Code and run this script again."
}
$javaLine = (cmd /c "java -version 2>&1" | Select-Object -First 1)
if ($javaLine -match '"(\d+)(\.\d+)*') { $javaMajor = [int]$Matches[1] } else { $javaMajor = 0 }
if ($javaMajor -lt 21) {
    Stop-WithError "Java 21 or newer is required, but found: $javaLine"
}
Write-Host "[1/4] Java OK ($javaLine)"

# ---------------------------------------------------------------
# 2) Maven (uses the installed one, otherwise downloads a private copy to .tools)
# ---------------------------------------------------------------
$mvn = $null
$systemMvn = Get-Command mvn -ErrorAction SilentlyContinue
if ($systemMvn) {
    $mvn = $systemMvn.Source
} else {
    $mavenVersion = "3.9.9"
    $mavenHome = Join-Path $PSScriptRoot ".tools\apache-maven-$mavenVersion"
    $mvn = Join-Path $mavenHome "bin\mvn.cmd"
    if (-not (Test-Path $mvn)) {
        Write-Host "      Maven not found - downloading Apache Maven $mavenVersion (one time only)..."
        New-Item -ItemType Directory -Force -Path (Join-Path $PSScriptRoot ".tools") | Out-Null
        $zip = Join-Path $PSScriptRoot ".tools\maven.zip"
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        try {
            Invoke-WebRequest -UseBasicParsing -Uri "https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip" -OutFile $zip
            Expand-Archive -Path $zip -DestinationPath (Join-Path $PSScriptRoot ".tools") -Force
            Remove-Item $zip -Force
        } catch {
            Stop-WithError "Could not download Maven. Check your internet connection, or install Maven from https://maven.apache.org and run again."
        }
    }
}
Write-Host "[2/4] Maven OK"

# ---------------------------------------------------------------
# 3) MySQL connection + password (stored only in config\local.properties)
# ---------------------------------------------------------------
if (-not (Test-Port 3306)) {
    Stop-WithError "MySQL is not running on localhost:3306. Start the MySQL service (for example run  net start MySQL80  in an Administrator terminal, or start it from the Services app), then run this script again."
}

$localConfig = Join-Path $PSScriptRoot "config\local.properties"
if (-not (Test-Path $localConfig) -and -not $env:DB_PASSWORD) {
    Write-Host ""
    Write-Host "First-time setup: enter your MySQL login (saved only on this computer in config\local.properties)."
    $user = Read-Host "MySQL username [root]"
    if ([string]::IsNullOrWhiteSpace($user)) { $user = "root" }
    $secure = Read-Host "MySQL password (leave empty if none)" -AsSecureString
    $bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    $plain = [Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr)
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)

    $escape = { param($t) $t.Replace('\', '\\') }
    $text = "spring.datasource.username=" + (& $escape $user) + "`r`n" +
            "spring.datasource.password=" + (& $escape $plain) + "`r`n"
    New-Item -ItemType Directory -Force -Path (Join-Path $PSScriptRoot "config") | Out-Null
    [System.IO.File]::WriteAllText($localConfig, $text, (New-Object System.Text.UTF8Encoding $false))
    Write-Host "Saved."
}
Write-Host "[3/4] MySQL reachable"

# ---------------------------------------------------------------
# 4) Build and start
# ---------------------------------------------------------------
if (Test-Port 8080) {
    Stop-WithError "Port 8080 is already in use. Close the other program (or an older GridSilo window) and run again."
}

# open the browser automatically once the website is up
Start-Job -ScriptBlock {
    for ($i = 0; $i -lt 150; $i++) {
        try {
            Invoke-WebRequest -UseBasicParsing -Uri "http://localhost:8080/api/reports/dashboard" -TimeoutSec 2 | Out-Null
            Start-Process "http://localhost:8080"
            break
        } catch { Start-Sleep -Seconds 2 }
    }
} | Out-Null

Write-Host "[4/4] Building and starting GridSilo (the first run downloads libraries and can take a few minutes)..."
Write-Host "      Website:  http://localhost:8080      Stop with Ctrl+C"
Write-Host ""

$ErrorActionPreference = "Continue"
& $mvn spring-boot:run
$code = $LASTEXITCODE
if ($code -ne 0) {
    Write-Host ""
    Write-Host "GridSilo stopped with an error." -ForegroundColor Red
    Write-Host "If you saw 'Access denied for user', your MySQL login is wrong: delete config\local.properties and run this script again."
    exit $code
}
