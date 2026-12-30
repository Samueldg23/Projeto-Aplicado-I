# Testa o caminho feliz, os erros, o round-robin e o experimento de caos
$gateway = "http://localhost:8080/api"
$arquivoCorpo = Join-Path $env:TEMP "test-api-corpo.json"
$arquivoResposta = Join-Path $env:TEMP "test-api-resposta.json"
$acertos = 0
$falhas = 0

function Mostrar($texto, $cor = "Gray") {
    Write-Host $texto -ForegroundColor $cor
}

function Chamar($metodo, $url, $corpo) {
    Remove-Item $arquivoResposta -ErrorAction SilentlyContinue
    $argumentos = "-s", "-X", $metodo, "-o", $arquivoResposta, "-w", "%{http_code}"
    if ($corpo) {
        [System.IO.File]::WriteAllText($arquivoCorpo, ($corpo | ConvertTo-Json))
        $argumentos += "-H", "Content-Type: application/json", "--data-binary", "@$arquivoCorpo"
    }
    $script:status = curl.exe @argumentos $url
    if (Test-Path $arquivoResposta) {
        $texto = Get-Content $arquivoResposta -Raw -Encoding UTF8
        if ($texto) {
            return $texto | ConvertFrom-Json
        }
    }
}

function Testar($descricao, $esperado, $metodo, $rota, $corpo) {
    $resposta = Chamar $metodo "$gateway$rota" $corpo
    if ($status -eq $esperado) {
        $script:acertos++
        Mostrar "[OK]    HTTP $status | $metodo $rota | $descricao" "Green"
    } else {
        $script:falhas++
        Mostrar "[FALHA] HTTP $status (esperado $esperado) | $metodo $rota | $descricao" "Red"
    }
    if ([int]$status -ge 400) {
        Mostrar "        $($resposta.detail)"
    }
    return $resposta
}

function Consultar-Catalogo {
    $inicio = Get-Date
    $servico = Chamar "GET" "$gateway/chamados/consultar-servico/1"
    $tempo = [int]((Get-Date) - $inicio).TotalMilliseconds
    $circuito = (Chamar "GET" "http://localhost:8082/actuator/circuitbreakers").circuitBreakers.catalogoCB.state
    Mostrar "        resposta: $($servico.instanciaOrigem) | tempo: $tempo ms | circuito: $circuito"
    return $servico
}

Mostrar "Testes executados em $(Get-Date -Format 'dd/MM/yyyy HH:mm')"

Mostrar ""
Mostrar "=== Caminho feliz ===" "Cyan"
Testar "Listar serviços do catálogo" 200 "GET" "/servicos" | Out-Null
$categoria = Testar "Criar categoria" 201 "POST" "/categorias" @{ nome = "Telefonia"; descricao = "Ramais e celulares" }
Testar "Alterar categoria" 200 "PUT" "/categorias/$($categoria.id)" @{ nome = "Telefonia"; descricao = "Ramais, celulares e headsets" } | Out-Null
Testar "Excluir categoria" 204 "DELETE" "/categorias/$($categoria.id)" | Out-Null
$chamado = Testar "Abrir chamado" 201 "POST" "/chamados" @{ titulo = "Recepção sem internet"; descricao = "Nenhum computador conecta"; solicitante = "Ana Souza"; servicoId = 1 }
Mostrar "        prioridade: $($chamado.prioridade) | abertura: $($chamado.dataAbertura) | prazo: $($chamado.prazo)"
Testar "Atribuir para um técnico" 200 "PATCH" "/chamados/$($chamado.id)/atribuir" @{ tecnico = "Paulo Henrique" } | Out-Null
Testar "Encerrar o chamado" 200 "PATCH" "/chamados/$($chamado.id)/encerrar" @{ solucao = "Cabo de rede trocado" } | Out-Null
$historico = Testar "Consultar o histórico" 200 "GET" "/chamados/$($chamado.id)/historico"
foreach ($item in $historico) {
    Mostrar "        $($item.statusNovo): $($item.observacao)"
}

Mostrar ""
Mostrar "=== Erros esperados ===" "Cyan"
Testar "Campos obrigatórios vazios" 400 "POST" "/chamados" @{ titulo = ""; solicitante = "Ana Souza" } | Out-Null
Testar "Prazo do SLA inválido" 400 "POST" "/slas" @{ nome = "Teste"; prioridade = "ALTA"; prazoHoras = 0 } | Out-Null
Testar "Chamado que não existe" 404 "GET" "/chamados/99999" | Out-Null
Testar "Nome de categoria repetido" 409 "POST" "/categorias" @{ nome = "Rede" } | Out-Null
Testar "Serviço que não existe" 422 "POST" "/chamados" @{ titulo = "Teste"; descricao = "Teste"; solicitante = "Ana Souza"; servicoId = 99999 } | Out-Null
Testar "Serviço inativo" 422 "POST" "/chamados" @{ titulo = "Fax parado"; descricao = "Teste"; solicitante = "Ana Souza"; servicoId = 8 } | Out-Null
Testar "Atribuir chamado já encerrado" 422 "PATCH" "/chamados/$($chamado.id)/atribuir" @{ tecnico = "Juliana Alves" } | Out-Null
Testar "Excluir o chamado de teste" 204 "DELETE" "/chamados/$($chamado.id)" | Out-Null

Mostrar ""
Mostrar "=== Round-robin (gateway para catálogo) ===" "Cyan"
for ($i = 1; $i -le 6; $i++) {
    Mostrar "        chamada $i -> $((Chamar "GET" "$gateway/servicos/1").instanciaOrigem)"
}
Mostrar "=== Round-robin (chamados para catálogo) ===" "Cyan"
for ($i = 1; $i -le 6; $i++) {
    Mostrar "        chamada $i -> $((Chamar "GET" "$gateway/chamados/consultar-servico/1").instanciaOrigem)"
}

Mostrar ""
Mostrar "=== Experimento de caos ===" "Cyan"
Mostrar "1. Situação normal"
Consultar-Catalogo | Out-Null

Mostrar "2. Derrubando as duas instâncias do catálogo (8081 e 8091)" "Yellow"
foreach ($porta in 8081, 8091) {
    $conexao = Get-NetTCPConnection -LocalPort $porta -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($conexao) {
        Stop-Process -Id $conexao.OwningProcess -Force
    }
}
Start-Sleep -Seconds 1

Mostrar "3. Consultando o catálogo com ele fora do ar"
for ($i = 1; $i -le 5; $i++) {
    Consultar-Catalogo | Out-Null
}

Mostrar "4. Abrindo um chamado mesmo sem o catálogo"
$pendente = Testar "Abrir chamado com catálogo fora do ar" 202 "POST" "/chamados" @{ titulo = "Notebook não conecta na VPN"; descricao = "Erro ao entrar na VPN"; solicitante = "Lucas Pereira"; servicoId = 5 }
Mostrar "        status: $($pendente.status)"
Testar "Classificar com catálogo fora do ar" 503 "PATCH" "/chamados/$($pendente.id)/classificar" | Out-Null

Mostrar "5. Subindo o catálogo de novo" "Yellow"
& "$PSScriptRoot\start-all.ps1"

Mostrar "6. Esperando o circuito fechar"
for ($i = 1; $i -le 20; $i++) {
    $servico = Consultar-Catalogo
    $circuito = (Chamar "GET" "http://localhost:8082/actuator/circuitbreakers").circuitBreakers.catalogoCB.state
    if ($circuito -eq "CLOSED" -and $servico.instanciaOrigem -ne "FALLBACK-LOCAL") {
        break
    }
    Start-Sleep -Seconds 3
}

Mostrar "7. Classificando o chamado que ficou pendente"
$classificado = Testar "Classificar com catálogo no ar" 200 "PATCH" "/chamados/$($pendente.id)/classificar"
Mostrar "        status: $($classificado.status) | prioridade: $($classificado.prioridade) | prazo: $($classificado.prazo)"

Mostrar ""
if ($falhas -eq 0) {
    Mostrar "Resultado: $acertos testes OK, nenhuma falha" "Green"
} else {
    Mostrar "Resultado: $acertos testes OK, $falhas com falha" "Red"
}
