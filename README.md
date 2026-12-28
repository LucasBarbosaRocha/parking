# Parking API

API REST de estacionamento em Java 17 e Spring Boot 3: cadastra usuários, clientes e vagas, registra entrada e saída de veículos e calcula o valor a pagar.

Projeto de estudo, feito com o curso [API REST e Spring Boot: aprenda do zero e na prática](https://www.udemy.com/course/api-rest-e-spring-boot-aprenda-do-zero-e-na-pratica). Demonstração em vídeo: https://youtu.be/nNUduY_wVbM

## O que o projeto mostra

- Autenticação com JWT e senhas com BCrypt.
- Permissões por perfil (`ADMIN` e `CLIENTE`) com Spring Security.
- Validação de entrada e tratamento de erros centralizado, com mensagens externalizadas.
- Auditoria de criação e alteração com Spring Data JPA.
- Documentação OpenAPI (Swagger).

## Estrutura

| Pacote | Conteúdo |
|---|---|
| `application` | Controllers e tratamento de exceções |
| `core` | Serviços com as regras de negócio e exceções |
| `dataprovider` | Repositórios JPA e projeções |
| `domain` | Entidades, DTOs e mapeadores |
| `infrastructure` | Configurações do Spring, JWT e cálculo de valores |

## Como rodar

Requisitos: JDK 17 ou superior e Docker.

```bash
docker compose up -d
./mvnw spring-boot:run
```

O `docker-compose.yml` sobe o MySQL na porta 3306, cria as tabelas (`sql/schema.sql`) e insere dados de exemplo. Para usar outro banco, defina `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`.

A API fica em `http://localhost:8080/park`, e o Swagger em http://localhost:8080/park/docs-park.html.

Usuários de exemplo, todos com a senha `123456`:

| Usuário | Perfil |
|---|---|
| `ana@email.com.br` | ADMIN |
| `bia@email.com.br` | CLIENTE |
| `bob@email.com.br` | CLIENTE |

```bash
curl -X POST http://localhost:8080/park/api/v1/auth \
  -H 'Content-Type: application/json' \
  -d '{"username":"ana@email.com.br","password":"123456"}'
```

Use o token recebido no cabeçalho `Authorization: Bearer <token>` e envie também `Accept: application/json`; sem ele, algumas respostas saem em XML.

## Rotas

Todas começam com `/park/api/v1`.

| Método | Rota | Acesso | Função |
|---|---|---|---|
| POST | `/auth` | Livre | Autentica e devolve o token |
| POST | `/usuarios` | Livre | Cadastra um usuário `CLIENTE` |
| GET | `/usuarios` | ADMIN | Lista os usuários |
| GET | `/usuarios/{id}` | ADMIN ou o próprio | Busca um usuário |
| PATCH | `/usuarios/{id}` | O próprio | Altera a senha |
| POST | `/clientes` | CLIENTE | Cadastra os dados do cliente logado |
| GET | `/clientes` | ADMIN | Lista os clientes, com paginação |
| GET | `/clientes/{id}` | ADMIN | Busca um cliente |
| GET | `/clientes/detalhes` | CLIENTE | Dados do cliente logado |
| POST | `/vagas` | ADMIN | Cadastra uma vaga |
| GET | `/vagas/{codigo}` | ADMIN | Busca uma vaga |
| POST | `/estacionamentos/check-in` | ADMIN | Registra a entrada e ocupa uma vaga livre |
| GET | `/estacionamentos/check-in/{recibo}` | ADMIN ou CLIENTE | Busca um veículo estacionado |
| PUT | `/estacionamentos/check-out/{recibo}` | ADMIN | Registra a saída e calcula o valor |
| GET | `/estacionamentos/cpf/{cpf}` | ADMIN | Histórico de um cliente |
| GET | `/estacionamentos` | ADMIN ou CLIENTE | Histórico do cliente logado |

## Cálculo do valor

| Tempo | Valor |
|---|---|
| Até 15 minutos | R$ 5,00 |
| Até 60 minutos | R$ 9,25 |
| Cada 15 minutos a mais, ou fração | R$ 1,75 |

Se o cliente já tem 10, 20, 30... estacionamentos concluídos, o seguinte tem 30% de desconto.

## Testes

```bash
./mvnw test
```

Os testes usam H2 em memória e não precisam do MySQL.

## Limitações conhecidas

- A chave que assina os tokens JWT está fixa no código (`JwtUtils`). Serve para estudo; não use assim em produção.
- A geração de relatório em PDF (`JasperService`) não tem rota nem o modelo `estacionamentos.jasper`.
- O recibo é a data e a hora com segundos, então duas entradas no mesmo segundo geram conflito.
- Qualquer cliente autenticado consegue consultar um veículo estacionado se souber o recibo.
