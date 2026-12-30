# Evidências

## Eureka

Todos os serviços aparecem registrados, e o catálogo está com duas instâncias, nas portas 8081 e 8091

![Eureka](eureka.png)

## Swagger agregado

Pelo endereço do gateway dá para escolher a documentação de cada serviço

![Swagger do catálogo](swagger-catalogo.png)

![Swagger dos chamados](swagger-chamado.png)

## Round-robin

As chamadas alternam entre as duas instâncias do catálogo, tanto pelo gateway quanto pelo serviço de chamados

![Round-robin](round-robin.png)

## Erro de validação

Ao tentar abrir um chamado com campos vazios, a resposta é o código 400, mostrando quais campos faltam

![Erro de validação](erro-validacao.png)

## Experimento de caos

O teste foi derrubar as duas instâncias do catálogo com o resto do sistema no ar, para ver se ainda dava para abrir chamados

| Momento | Resposta | Tempo | Circuito |
|---|---|---|---|
| Antes de derrubar | Catálogo 8091 | 32 ms | Fechado |
| Primeira chamada sem o catálogo | Fallback | 1556 ms | Aberto |
| Chamadas seguintes | Fallback | 25 a 31 ms | Aberto |
| Catálogo de volta | Catálogo 8091 | 39 ms | Meio aberto |
| Segunda chamada com ele de volta | Catálogo 8081 | 173 ms | Fechado |

A primeira chamada demorou mais porque o sistema tentou 3 vezes antes de desistir. Depois disso o Circuit Breaker abriu, e as próximas chamadas foram direto para o fallback, sem esperar o catálogo

Mesmo sem o catálogo, o chamado foi aberto com o código 202 e ficou aguardando classificação. Ao tentar classificar com ele ainda fora do ar, a resposta foi 503

Quando o catálogo voltou, o circuito fechou sozinho e o chamado foi classificado com prioridade média

![Experimento de caos](caos.png)