# Menjalankan aplikasi untuk development di laptop.
# Pemakaian biasa : .\scripts\run-local.ps1
# Buat SUPER_ADMIN: .\scripts\run-local.ps1 -Bootstrap
# Password tidak pernah ditulis di file ini; semuanya diminta lewat prompt.
param(
    [switch]$Bootstrap,                              # buat SUPER_ADMIN awal bila belum ada
    [string]$AdminEmail = "superadmin@example.com"
)

$ErrorActionPreference = "Stop"
Set-Location (Split-Path -Parent $PSScriptRoot)      # pindah ke folder project

function Read-Secret([string]$prompt) {
    $secure = Read-Host $prompt -AsSecureString      # ketikan tidak tampil di layar
    return [System.Net.NetworkCredential]::new("", $secure).Password
}

# 1. Kunci JWT. Dibuat baru jika belum ada. Token lama tidak berlaku lagi, jadi login ulang.
if (-not $env:JWT_SECRET) {
    $bytes = New-Object byte[] 32
    [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    $env:JWT_SECRET = [Convert]::ToBase64String($bytes)
}

# 2. Password database
if (-not $env:DB_PASSWORD) {
    $env:DB_PASSWORD = Read-Secret "Password database airline_app"
}

# 3. Bootstrap SUPER_ADMIN (hanya jika diminta)
if ($Bootstrap) {
    $env:BOOTSTRAP_ADMIN_EMAIL = $AdminEmail
    $env:BOOTSTRAP_ADMIN_PASSWORD = Read-Secret "Password SUPER_ADMIN (12-72 karakter)"
    Write-Host "Panjang password SUPER_ADMIN: $($env:BOOTSTRAP_ADMIN_PASSWORD.Length)"
} else {
    Remove-Item Env:BOOTSTRAP_ADMIN_EMAIL, Env:BOOTSTRAP_ADMIN_PASSWORD -ErrorAction SilentlyContinue
}

# 4. Jalankan
Write-Host "Menjalankan aplikasi di http://localhost:8080 ..."
.\mvnw.cmd spring-boot:run