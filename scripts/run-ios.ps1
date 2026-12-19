param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$ExtraArgs
)

$ErrorActionPreference = 'Stop'

# Force UTF-8 across Python (pymobiledevice3) and console I/O so xcross's Dart UTF-8 decoder never hits Windows CP1252 bytes.
$env:PYTHONUTF8 = '1'
$env:PYTHONIOENCODING = 'utf-8'
[Console]::InputEncoding = [System.Text.UTF8Encoding]::new($false)
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)
$OutputEncoding = [System.Text.UTF8Encoding]::new($false)

# Refresh PATH from User + Machine registry so Android Studio sees newly installed toolchains immediately.
$userPath = [Environment]::GetEnvironmentVariable('Path', 'User')
$machinePath = [Environment]::GetEnvironmentVariable('Path', 'Machine')
$env:Path = @($userPath, $machinePath) -join ';'

$xcross = Get-Command xcross -ErrorAction SilentlyContinue
if (-not $xcross) {
    $fallback = Join-Path $env:LOCALAPPDATA 'xcross\bin\xcross.exe'
    if (Test-Path $fallback) {
        $xcross = Get-Item $fallback
    } else {
        Write-Error "xcross is not installed. Run: irm https://raw.githubusercontent.com/arxdeus/xcross/main/install.ps1 | iex"
        exit 1
    }
}

$xcrossExe = if ($xcross.Source) { $xcross.Source } else { $xcross.FullName }

function Test-TunnelRunning {
    try {
        $resp = Invoke-WebRequest -Uri 'http://127.0.0.1:49151/' -UseBasicParsing -TimeoutSec 2 -ErrorAction Stop
        return $resp.StatusCode -eq 200
    } catch {
        return $false
    }
}

function Test-IsAdmin {
    $identity = [Security.Principal.WindowsIdentity]::GetCurrent()
    $principal = [Security.Principal.WindowsPrincipal]$identity
    return $principal.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
}

$isHelp = ($ExtraArgs -contains '-h') -or ($ExtraArgs -contains '--help')

if (-not $isHelp) {
    if (Test-TunnelRunning) {
        Write-Host "==> iOS tunnel is already running on 127.0.0.1:49151." -ForegroundColor Green
    } else {
        Write-Host "==> Starting xcross tunnel (Administrator permission required)..." -ForegroundColor Yellow

        $tunnelCommand = @"
`$env:PYTHONUTF8 = '1'
`$env:PYTHONIOENCODING = 'utf-8'
`$userPath = [Environment]::GetEnvironmentVariable('Path', 'User')
`$machinePath = [Environment]::GetEnvironmentVariable('Path', 'Machine')
`$env:Path = @(`$userPath, `$machinePath) -join ';'
Write-Host '==> Starting xcross iOS tunnel (keep this window open while developing)...' -ForegroundColor Cyan
& '$xcrossExe' tunnel
if (`$LASTEXITCODE -ne 0) {
    Write-Host ''
    Read-Host 'xcross tunnel exited with an error. Press Enter to close'
}
"@
        $encoded = [Convert]::ToBase64String([Text.Encoding]::Unicode.GetBytes($tunnelCommand))

        try {
            $procArgs = @('-NoProfile', '-ExecutionPolicy', 'Bypass', '-EncodedCommand', $encoded)
            if (Test-IsAdmin) {
                $tunnelProc = Start-Process -FilePath 'powershell.exe' -ArgumentList $procArgs -PassThru
            } else {
                $tunnelProc = Start-Process -FilePath 'powershell.exe' -ArgumentList $procArgs -Verb RunAs -PassThru
            }
        } catch [System.ComponentModel.Win32Exception] {
            Write-Error "Administrator prompt was cancelled. xcross tunnel is required to launch on iOS 17+/18."
            exit 1
        }

        Write-Host "==> Waiting for iOS tunnel to become ready..." -ForegroundColor Cyan
        $ready = $false
        for ($i = 0; $i -lt 45; $i++) {
            Start-Sleep -Seconds 1
            if (Test-TunnelRunning) {
                $ready = $true
                break
            }
            $exited = $false
            try { $exited = $tunnelProc.HasExited } catch { $exited = $false }
            if ($exited) {
                $code = 0
                try { if ($null -ne $tunnelProc.ExitCode) { $code = $tunnelProc.ExitCode } } catch {}
                if ($code -ne 0) {
                    Write-Error "xcross tunnel exited early with code $code."
                    exit $code
                }
                break
            }
        }

        if ($ready) {
            # Give tunneld a brief moment to register the connected USB device after port opens
            Start-Sleep -Seconds 2
            Write-Host "==> iOS tunnel ready!" -ForegroundColor Green
        } else {
            Write-Warning "iOS tunnel did not respond on 127.0.0.1:49151 within 45s - continuing anyway."
        }
    }
}

Write-Host "==> Building and running Tallyon on iPhone via xcross..." -ForegroundColor Cyan
& $xcrossExe compose run @ExtraArgs
exit $LASTEXITCODE
