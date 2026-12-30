# Decisões do projeto

## Um banco para cada serviço

Cada serviço tem o seu banco e o seu usuário, que só acessa os próprios dados. A desvantagem é que não dá para juntar as tabelas dos dois serviços em uma consulta só

## Copiar os dados do serviço para o chamado

O nome do serviço, a prioridade e o prazo ficam gravados no chamado. Assim a consulta do chamado não depende do catálogo. A desvantagem é que se o SLA mudar, os chamados antigos continuam com o prazo antigo

## Abrir o chamado mesmo sem o catálogo

Se o catálogo cair, o usuário ainda consegue abrir o chamado, que fica aguardando classificação. A desvantagem é que ele fica sem prioridade e sem prazo até ser classificado

## Resiliência na chamada ao catálogo

| Recurso | Como foi configurado |
|---|---|
| Retry | Tenta 3 vezes antes de desistir |
| Circuit Breaker | Abre quando metade das últimas 6 chamadas falha e testa de novo depois de 15 segundos |
| Bulkhead | Aceita até 5 chamadas ao mesmo tempo |
| Tempo limite | 3 segundos para o catálogo responder |

Coloquei o fallback no Retry pq ele é o mais externo dos 3 pra tentar de novo

## Criar as tabelas por script

As tabelas são criadas pelos scripts SQL, e não pelo Hibernate. Assim o banco fica igual em qualquer computador. A desvantagem é que, se uma entidade mudar, o script também precisa ser alterado, coloquei só pra testes ficarem iguais localmente
