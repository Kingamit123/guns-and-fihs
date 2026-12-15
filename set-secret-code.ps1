# Changes the secret Gun Forge code. Run it, type a new code, then build the mod again.
# Only a scrambled version is saved, so nobody can read the code from the mod. Do not forget it!
param([string]$Code, [string]$OutFile = "$PSScriptRoot\src\main\resources\guns_and_fihs_secret.properties")

if (-not $Code) { $Code = Read-Host "New secret code (at least 8 characters)" }
$Code = $Code.Trim()
if ($Code.Length -lt 8 -or $Code.Length -gt 64) {
    Write-Host "The code must be 8 to 64 characters. Nothing was changed."
    exit 1
}

$iterations = 200000
$salt = New-Object byte[] 16
$random = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$random.GetBytes($salt)
$kdf = New-Object System.Security.Cryptography.Rfc2898DeriveBytes($Code, $salt, $iterations, [System.Security.Cryptography.HashAlgorithmName]::SHA256)
$hash = $kdf.GetBytes(32)

function ConvertTo-HexText($bytes) { -join ($bytes | ForEach-Object { $_.ToString("x2") }) }
$lines = "# Made by set-secret-code.ps1. This is not the code itself.", "iterations=$iterations", "salt=$(ConvertTo-HexText $salt)", "hash=$(ConvertTo-HexText $hash)"
[System.IO.File]::WriteAllLines($OutFile, $lines)
Write-Host "Saved. Build the mod again to use the new code."
