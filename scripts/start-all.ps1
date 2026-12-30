# Sobe os serviços na ordem correta e espera cada um responder UP no Actuator
$raiz = Split-Path $PSScriptRoot -Parent
$logs = "$raiz\logs"
New-Item -ItemType Directory -Force -Path $logs | Out-Null

$servicos = @(
    @{ Projeto = "eureka-server"; Porta = 8761 },
    @{ Projeto = "catalogo-servicos"; Porta = 8081 },
    @{ Projeto = "catalogo-servicos"; Porta = 8091 },
    @{ Projeto = "chamados-service"; Porta = 8082 },
    @{ Projeto = "api-gateway"; Porta = 8080 }
)

foreach ($servico in $servicos) {
    $projeto = $servico.Projeto
    $porta = $servico.Porta

    if (Get-NetTCPConnection -LocalPort $porta -State Listen -ErrorAction SilentlyContinue) {
        Write-Host "$projeto ($porta): a porta já está em uso, pulando." -ForegroundColor Yellow
        continue
    }

    $jar = Get-ChildItem "$raiz\$projeto\target\*.jar" -ErrorAction SilentlyContinue | Select-Object -First 1
    if (-not $jar) {
        Write-Host "$projeto não foi compilado. Rode .\scripts\build-all.ps1 antes." -ForegroundColor Red
        exit 1
    }

    Write-Host "Iniciando $projeto ($porta)..." -ForegroundColor Cyan
    Start-Process java -ArgumentList "-jar", "`"$($jar.FullName)`"", "--server.port=$porta" -WindowStyle Hidden `
        -RedirectStandardOutput "$logs\$projeto-$porta.log" -RedirectStandardError "$logs\$projeto-$porta.erro.log"

    $status = ""
    for ($i = 1; $i -le 60 -and $status -ne "UP"; $i++) {
        Start-Sleep -Seconds 2
        try {
            $status = (Invoke-RestMethod "http://localhost:$porta/actuator/health" -TimeoutSec 5).status
        } catch {
            $status = ""
        }
    }
    if ($status -ne "UP") {
        Write-Host "$projeto ($porta) não subiu. Veja o log em logs\$projeto-$porta.log" -ForegroundColor Red
        exit 1
    }
    Write-Host "$projeto ($porta): UP" -ForegroundColor Green
}

Write-Host "Aguardando as rotas do gateway..." -ForegroundColor Cyan
foreach ($rota in "servicos", "chamados") {
    $pronta = $false
    for ($i = 1; $i -le 45 -and -not $pronta; $i++) {
        try {
            Invoke-RestMethod "http://localhost:8080/api/$rota" -TimeoutSec 5 | Out-Null
            $pronta = $true
        } catch {
            Start-Sleep -Seconds 2
        }
    }
    if (-not $pronta) {
        Write-Host "A rota /api/$rota não respondeu pelo gateway." -ForegroundColor Red
        exit 1
    }
}
Write-Host "Sistema pronto." -ForegroundColor Green

Write-Host ""
Write-Host "Eureka:  http://localhost:8761"
Write-Host "Swagger: http://localhost:8080/swagger-ui.html"
