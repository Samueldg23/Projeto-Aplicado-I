# Help Desk de TI com Microsserviços
Trabalho da disciplina Projeto Aplicado I
Tema: Proposta 10 - Central de atendimento (help desk de TI)

- Samuel Duarte Gomes

## Resumo do sistema

O sistema controla os chamados de suporte de TI de uma empresa. O usuário abre um chamado escolhendo um serviço do catálogo, e o sistema define a prioridade e o prazo de acordo com o SLA desse serviço. Se o catálogo estiver fora do ar, o chamado é aberto mesmo assim e fica aguardando classificação

| Serviço | Porta | Responsabilidade |
|---|---|---|
| eureka-server | 8761 | Registro dos serviços |
| api-gateway | 8080 | Entrada única e Swagger agregado |
| catalogo-servicos | 8081 e 8091 | Serviços, categorias e SLAs |
| chamados-service | 8082 | Abertura, atribuição e encerramento dos chamados |

## Pré-requisitos

- Windows 11
- Java 21
- Maven 3.9.16
- MariaDB 13.1

## Como executar

Abra o PowerShell na pasta do projeto e libere a execução dos scripts:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
```

## Criar o banco

O script cria os dois bancos, os usuários, as tabelas e os dados de exemplo. Ele pede a senha do root do MariaDB.

```powershell
.\scripts\setup-db.ps1
```

Se o MariaDB não estiver na porta 3306, informe a porta antes de rodar o script, na mesma janela:

```powershell
$env:DB_PORT = "3360"
```

As senhas abaixo são só para uso local:

| Banco | Usuário | Senha |
|---|---|---|
| db_catalogo | user_catalogo | senha_catalogo_123 |
| db_chamados | user_chamados | senha_chamados_123 |

## Compilar

Compila os quatro projetos com o Maven

```powershell
.\scripts\build-all.ps1
```

## Subir os serviços

Sobe o Eureka, as duas instâncias do catálogo, o serviço de chamados e o gateway

```powershell
.\scripts\start-all.ps1
```

Os serviços rodam em segundo plano e os logs ficam na pasta logs.

## Testar

Testa o caminho feliz, os erros, o round-robin e o experimento de caos, que derruba o catálogo e sobe de novo.

```powershell
.\scripts\test-api.ps1
```

## Parar os serviços

```powershell
.\scripts\stop-all.ps1
```

Para limpar os dados e repetir os testes:

```powershell
.\scripts\setup-db.ps1 -Reset
```

## Como acessar

| Página | Endereço |
|---|---|
| Eureka | http://localhost:8761 |
| Swagger | http://localhost:8080/swagger-ui.html |
| Serviços | http://localhost:8080/api/servicos |
| Chamados | http://localhost:8080/api/chamados |

## Documentação

A documentação está na pasta docs

## Limitações e melhorias futuras

- O sistema não tem login. Uma melhoria seria colocar autenticação no gateway.
- O chamado aberto sem o catálogo precisa ser classificado manualmente. Uma melhoria seria classificar sozinho quando o catálogo voltar.
- O Eureka e o gateway têm só uma instância. Uma melhoria seria subir mais de uma de cada.