# Khoi tao database MathBridge trong container SQL Server (chay sau: docker compose up -d)
# - Tao file .env va application-local.properties neu chua co (lay mat khau tu .env)
# - Tao database MathBridge neu chua co
# - Tao bang (schema.sql) neu database chua co bang
# - Nap du lieu demo (seed_demo.sql) neu chua co tai khoan
[CmdletBinding()]
param([string]$Container = 'mathbridge-mssql')

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$envFile = Join-Path $root '.env'
$envExample = Join-Path $root '.env.example'
$resources = Join-Path $root 'mathbridge-backend\src\main\resources'
$localCfg = Join-Path $resources 'application-local.properties'
$localExample = Join-Path $resources 'application-local.properties.example'

# 1. File .env
if (-not (Test-Path $envFile)) {
    Copy-Item $envExample $envFile
    throw 'Da tao file .env tu .env.example. Hay mo .env, dien MSSQL_SA_PASSWORD roi chay lai script nay.'
}
$pw = (Select-String -Path $envFile -Pattern '^MSSQL_SA_PASSWORD=(.*)$').Matches[0].Groups[1].Value.Trim()
if (-not $pw) { throw 'MSSQL_SA_PASSWORD dang trong trong file .env.' }

# 2. File cau hinh ca nhan cua backend (mat khau DB + khoa JWT ngau nhien)
if (-not (Test-Path $localCfg)) {
    $jwt = [guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')
    $text = (Get-Content $localExample -Raw).Replace('spring.datasource.password=CHANGE_ME', 'spring.datasource.password=' + $pw)
    $text = $text.Replace('mathbridge.security.jwt-secret=CHANGE_ME_TO_A_RANDOM_STRING_AT_LEAST_32_CHARS', 'mathbridge.security.jwt-secret=' + $jwt)
    Set-Content -Path $localCfg -Value $text -Encoding UTF8
    Write-Host 'Da tao application-local.properties (mat khau DB va khoa JWT).'
} else {
    $cur = Select-String -Path $localCfg -Pattern '^spring.datasource.password=(.*)$'
    if (-not $cur -or $cur.Matches[0].Groups[1].Value -ne $pw) {
        Write-Warning 'Mat khau trong application-local.properties khac voi .env. Hay sua cho khop.'
    }
}

function Invoke-Sql([string]$Query, [string]$Database = 'master') {
    $out = docker exec $Container /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P $pw -C -b -f 65001 -d $Database -h -1 -W -Q $Query
    if ($LASTEXITCODE -ne 0) { throw ('SQL loi: ' + $Query) }
    return $out
}

function Get-Count([string]$Query, [string]$Database = 'MathBridge') {
    $line = Invoke-Sql $Query $Database | Where-Object { $_ -match '^\s*\d+\s*$' } | Select-Object -First 1
    return [int]$line.Trim()
}

function Invoke-SqlFile([string]$Path) {
    docker cp $Path ($Container + ':/var/opt/mssql/init.sql') | Out-Null
    docker exec $Container /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P $pw -C -b -f 65001 -d MathBridge -i /var/opt/mssql/init.sql
    if ($LASTEXITCODE -ne 0) { throw ('Chay file loi: ' + $Path) }
}

# 3. Cho SQL Server san sang
Write-Host 'Dang cho SQL Server san sang...'
$ready = $false
for ($i = 0; $i -lt 60 -and -not $ready; $i++) {
    try { Invoke-Sql 'SELECT 1' | Out-Null; $ready = $true } catch { Start-Sleep -Seconds 2 }
}
if (-not $ready) { throw ('SQL Server chua san sang. Kiem tra: docker logs ' + $Container) }

# 4. Database, bang, du lieu demo
Invoke-Sql "IF DB_ID('MathBridge') IS NULL CREATE DATABASE MathBridge;" | Out-Null
Write-Host 'Database MathBridge: OK'

$tables = Get-Count 'SET NOCOUNT ON; SELECT COUNT(*) FROM sys.tables;'
if ($tables -eq 0) {
    Write-Host 'Tao bang tu schema.sql ...'
    Invoke-SqlFile (Join-Path $PSScriptRoot 'schema.sql')
} else {
    Write-Host ('Database da co ' + $tables + ' bang, bo qua schema.sql')
}

$accounts = Get-Count 'SET NOCOUNT ON; SELECT COUNT(*) FROM TaiKhoan;'
if ($accounts -eq 0) {
    Write-Host 'Nap du lieu demo tu seed_demo.sql ...'
    Invoke-SqlFile (Join-Path $PSScriptRoot 'seed_demo.sql')
} else {
    Write-Host ('Da co ' + $accounts + ' tai khoan, bo qua seed_demo.sql')
}

Write-Host ''
Write-Host 'XONG. Tai khoan demo (mat khau luu dang chu thuong):'
Write-Host '  admin@mathbridge.local  / admin123  (quan tri)'
Write-Host '  gv1@mathbridge.local    / gv123     (giao vien)'
Write-Host '  covan1@mathbridge.local / cv123     (co van)'
Write-Host '  hs1@mathbridge.local    / hs123     (hoc sinh)'
