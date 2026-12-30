# Arquitetura

O sistema tem um gateway na entrada, dois serviços de domínio e o Eureka, que guarda o endereço de cada serviço. Cada serviço de domínio tem o seu próprio banco

```mermaid
flowchart TD
    cliente["Cliente (navegador ou PowerShell)"]
    gateway["api-gateway<br/>porta 8080"]
    eureka["eureka-server<br/>porta 8761"]
    chamados["chamados-service<br/>porta 8082"]
    catalogo1["catalogo-servicos<br/>porta 8081"]
    catalogo2["catalogo-servicos<br/>porta 8091"]
    dbcatalogo[("db_catalogo<br/>MariaDB")]
    dbchamados[("db_chamados<br/>MariaDB")]

    cliente -->|HTTP| gateway
    gateway -->|"/api/chamados"| chamados
    gateway -->|"/api/servicos, categorias, slas"| catalogo1
    gateway -->|round-robin| catalogo2
    chamados -->|"consulta o SLA"| catalogo1
    chamados -->|round-robin| catalogo2
    catalogo1 --> dbcatalogo
    catalogo2 --> dbcatalogo
    chamados --> dbchamados
    gateway -.->|registro| eureka
    chamados -.->|registro| eureka
    catalogo1 -.->|registro| eureka
    catalogo2 -.->|registro| eureka
```

Quando um chamado é aberto, o pedido passa pelo gateway e chega no serviço de chamados. Ele consulta o catálogo para saber o SLA do serviço escolhido e calcula a prioridade e o prazo

## Divisão dos serviços

| Serviço | O que é dele | O que não é dele |
|---|---|---|
| catalogo-servicos | Serviços de TI, categorias e SLAs | Não conhece os chamados |
| chamados-service | Chamados, status e histórico | Não altera o catálogo, só consulta |

O sistema foi dividido assim porque as duas partes mudam por motivos diferentes
O catálogo muda pouco e é cuidado pela gestão de TI
Os chamados mudam o dia inteiro e são usados pelos atendentes
Com os serviços separados, o atendimento continua funcionando mesmo se o catálogo cair

## Regras de negócio

- A prioridade e o prazo do chamado vêm do SLA do serviço escolhido
- Não dá para abrir chamado para um serviço inexistente ou inativo
- Um chamado só pode ser encerrado depois de ser atribuído a um técnico
- Um chamado encerrado ou cancelado não pode mais ser alterado

| Status | Pode mudar para |
|---|---|
| Aguardando classificação | Aberto ou Cancelado |
| Aberto | Em atendimento ou Cancelado |
| Em atendimento | Encerrado ou Cancelado |
| Encerrado | Não muda mais |
| Cancelado | Não muda mais |

## Endpoints

Todas as rotas passam pelo gateway, em http://localhost:8080.

### Catálogo

| Método | Rota | Descrição |
|---|---|---|
| GET | /api/servicos | Lista os serviços |
| GET | /api/servicos/{id} | Busca um serviço |
| POST | /api/servicos | Cadastra um serviço |
| PUT | /api/servicos/{id} | Altera um serviço |
| DELETE | /api/servicos/{id} | Exclui um serviço |

As rotas /api/categorias e /api/slas têm as mesmas cinco operações

### Chamados

| Método | Rota | Descrição |
|---|---|---|
| GET | /api/chamados | Lista os chamados |
| GET | /api/chamados/{id} | Busca um chamado |
| POST | /api/chamados | Abre um chamado |
| PUT | /api/chamados/{id} | Altera título, descrição e solicitante |
| DELETE | /api/chamados/{id} | Exclui um chamado |
| PATCH | /api/chamados/{id}/atribuir | Atribui para um técnico |
| PATCH | /api/chamados/{id}/encerrar | Encerra com a solução |
| PATCH | /api/chamados/{id}/cancelar | Cancela o chamado |
| PATCH | /api/chamados/{id}/classificar | Define a prioridade e o prazo de um chamado pendente |
| GET | /api/chamados/{id}/historico | Mostra as mudanças de status |
| GET | /api/chamados/consultar-servico/{servicoId} | Consulta um serviço no catálogo |

### Erros

| Código | Quando acontece |
|---|---|
| 400 | Campo obrigatório vazio ou formato inválido |
| 404 | Registro não encontrado |
| 409 | Nome repetido ou registro em uso |
| 422 | Regra de negócio não atendida |
| 503 | Catálogo fora do ar ao classificar um chamado |