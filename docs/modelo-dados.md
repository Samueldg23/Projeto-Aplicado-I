# Modelo de dados

Cada serviço tem o seu próprio banco, e um não acessa o banco do outro

## Banco do catálogo

Nome: db_catalogo

```mermaid
erDiagram
    CATEGORIAS ||--o{ SERVICOS : tem
    SLAS ||--o{ SERVICOS : define

    CATEGORIAS {
        bigint id PK
        varchar nome UK
        varchar descricao
    }
    SLAS {
        bigint id PK
        varchar nome UK
        varchar prioridade
        int prazo_horas
    }
    SERVICOS {
        bigint id PK
        varchar nome UK
        varchar descricao
        boolean ativo
        bigint categoria_id FK
        bigint sla_id FK
    }
```

Cada serviço de TI pertence a uma categoria e tem um SLA, que guarda a prioridade e o prazo em horas

## Banco dos chamados

Nome: db_chamados

```mermaid
erDiagram
    CHAMADOS ||--o{ CHAMADO_HISTORICO : tem

    CHAMADOS {
        bigint id PK
        varchar titulo
        varchar descricao
        varchar solicitante
        varchar tecnico
        bigint servico_id
        varchar servico_nome
        varchar prioridade
        varchar status
        datetime data_abertura
        datetime prazo
        datetime data_encerramento
        varchar solucao
    }
    CHAMADO_HISTORICO {
        bigint id PK
        bigint chamado_id FK
        varchar status_anterior
        varchar status_novo
        varchar observacao
        datetime data_mudanca
    }
```

Cada mudança de status do chamado gera um registro no histórico.

## Ligação entre os bancos

O campo servico_id guarda o código do serviço do catálogo, mas não é estrangeira, pq a tabela de serviços está em outro banco. Quem confere se o serviço existe é a aplicação, consultando o catálogo