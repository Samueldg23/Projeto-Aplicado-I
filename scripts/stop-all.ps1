# Encerra os processos que estão ouvindo nas portas do projeto
$portas = 8080, 8082, 8091, 8081, 8761

foreach ($porta in $portas) {
    $conexao = Get-NetTCPConnection -LocalPort $porta -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($conexao) {
        Write-Host "Encerrando o processo $($conexao.OwningProcess) da porta $porta..." -ForegroundColor Yellow
        Stop-Process -Id $conexao.OwningProcess -Force
    }
}
Write-Host "Serviços encerrados." -ForegroundColor Green
