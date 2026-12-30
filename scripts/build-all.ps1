# Compila os 4 projetos
$raiz = Split-Path $PSScriptRoot -Parent
$projetos = "eureka-server", "catalogo-servicos", "chamados-service", "api-gateway"

foreach ($projeto in $projetos) {
    Write-Host "Compilando $projeto..." -ForegroundColor Cyan
    mvn -q -DskipTests -f "$raiz\$projeto\pom.xml" clean package
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Erro ao compilar $projeto." -ForegroundColor Red
        exit 1
    }
}
Write-Host "Todos os projetos foram compilados." -ForegroundColor Green
