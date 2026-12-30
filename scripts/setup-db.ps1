# Cria os bancos, as tabelas e os dados de exemplo
# Uso: .\scripts\setup-db.ps1          (criar)
#      .\scripts\setup-db.ps1 -Reset   (limpar e recarregar os dados)
param([switch]$Reset)

$raiz = Split-Path $PSScriptRoot -Parent

$cliente = Get-Command mariadb, mysql -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty Source
if (-not $cliente) {
    $cliente = Get-Item "C:\Program Files\MariaDB*\bin\mariadb.exe" -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName
}
if (-not $cliente) {
    Write-Host "Cliente do MariaDB não encontrado. Instale o MariaDB antes de continuar." -ForegroundColor Red
    exit 1
}

if ($Reset) {
    $arquivos = "reset-db.sql"
} else {
    $arquivos = "init-db.sql", "schema-catalogo-servicos.sql", "data-catalogo-servicos.sql", "schema-chamados.sql", "data-chamados.sql"
}

$porta = 3306
if ($env:DB_PORT) {
    $porta = $env:DB_PORT
}

$senha = Read-Host "Senha do usuário root do MariaDB" -AsSecureString
$env:MYSQL_PWD = (New-Object System.Net.NetworkCredential("", $senha)).Password
Push-Location $raiz

foreach ($arquivo in $arquivos) {
    Write-Host "Executando $arquivo..." -ForegroundColor Cyan
    & $cliente -u root -P $porta --default-character-set=utf8mb4 -e "source scripts/$arquivo"
    if ($LASTEXITCODE -ne 0) {
        break
    }
}
$resultado = $LASTEXITCODE

Pop-Location
Remove-Item Env:\MYSQL_PWD

if ($resultado -ne 0) {
    Write-Host "Erro ao executar $arquivo." -ForegroundColor Red
    exit 1
}
Write-Host "Banco de dados pronto." -ForegroundColor Green
