# Tarefas API

API REST de gerenciamento de tarefas construída com Java e Spring Boot, desenvolvida como projeto de estudo com foco em **Docker**, **testes automatizados** (JUnit e Mockito) e **containerização de banco de dados**.

## Sobre o projeto

O sistema permite criar, listar, atualizar e excluir tarefas, organizadas opcionalmente por categorias. Cada tarefa possui um prazo e um status, que é atualizado automaticamente para **atrasado** por um job agendado quando o prazo vence.

## Tecnologias utilizadas

- **Java 25**
- **Spring Boot 4.1**
- **Spring Data JPA / Hibernate**
- **Spring Validation** (Bean Validation)
- **MySQL** (banco de dados principal)
- **H2** (banco em memória, usado exclusivamente nos testes)
- **JUnit 5** e **Mockito** (testes unitários e de integração)
- **Docker** e **Docker Compose** (containerização do banco de dados)
- **Swagger / OpenAPI** (documentação interativa da API)
- **Maven** (gerenciador de dependências e build)

## Modelagem

### Tarefa
| Campo | Tipo | Observações |
|---|---|---|
| id | Long | Gerado automaticamente |
| titulo | String | Obrigatório |
| descricao | String | Obrigatório |
| prazo | LocalDate | Obrigatório, formato `dd-MM-yyyy` |
| status | Enum | `PENDENTE`, `EM_ANDAMENTO`, `CONCLUIDA`, `ATRASADA` |
| dataCriacao | LocalDate | Preenchida automaticamente na criação |
| categoria | Categoria | Opcional |

### Categoria
| Campo | Tipo | Observações |
|---|---|---|
| id | Long | Gerado automaticamente |
| nome | String | Obrigatório |

Uma tarefa pode existir sem categoria vinculada. Se a categoria de uma tarefa for excluída, a tarefa não é removida — apenas fica sem categoria (`ON DELETE SET NULL` configurado no banco).

## Funcionalidades

- CRUD completo de Tarefas e Categorias
- Filtro de tarefas por status
- Filtro de tarefas por categoria
- Atualização do status de uma tarefa de forma isolada, sem precisar reenviar todos os campos
- Listagem de tarefas ordenada por prazo (mais próximo primeiro)
- Job agendado (`@Scheduled`), executado diariamente à meia-noite, que atualiza automaticamente para `ATRASADA` toda tarefa com prazo vencido que ainda não foi concluída
- Tratamento centralizado de erros (`GlobalExceptionHandler`), retornando status HTTP apropriados para recurso não encontrado, erro de validação e corpo de requisição inválido

## Como executar o projeto

### Pré-requisitos
- JDK 25
- Maven
- Docker e Docker Compose

### 1. Clonar o repositório
```bash
git clone https://github.com/MthsMotta/tarefas-api.git
cd tarefas-api
```

### 2. Configurar variáveis de ambiente
Crie um arquivo `.env` na raiz do projeto, usando o `.env.example` como referência, preenchendo com valores de sua escolha:
```
DATABASE_URL=jdbc:mysql://localhost:3307/tarefas_db
DATABASE_USERNAME=tarefas_user
DATABASE_PASSWORD=tarefas_pass
DATABASE_NAME=tarefas_db
DATABASE_ROOT_PASSWORD=root
```

Crie também o arquivo `src/main/resources/application.properties`, usando o `application.properties.example` como referência.

> **Nota:** o `.env` é lido automaticamente pelo Docker Compose, tanto para configurar o MySQL quanto para injetar as variáveis de conexão na aplicação.

### 3. Subir o banco de dados e a aplicação com Docker Compose

```bash
docker-compose up -d --build
```

Esse comando sobe dois containers: o banco de dados MySQL (porta `3307`, mapeada para evitar conflito com instalações locais na porta padrão 3306) e a aplicação Spring Boot (porta `8080`), já conectados entre si pela rede interna do Compose. O `--build` garante que a imagem da aplicação seja construída a partir do Dockerfile local.

A aplicação sobe em `http://localhost:8080`.

> **Rodando a aplicação pela IDE (modo desenvolvimento):** caso prefira rodar e depurar a aplicação diretamente pela IDE em vez de pelo Compose, comente ou remova o serviço `app` do `docker-compose.yml`, suba apenas o `mysql`, e configure as mesmas variáveis do `.env` na *Run Configuration* da IDE (em IntelliJ: Edit Configurations → Environment Variables) — o Spring Boot não lê arquivos `.env` nativamente.

### 4. Acessar a documentação da API
```
http://localhost:8080/swagger-ui/index.html
```

## Rodando os testes

```bash
mvn test
```

Os testes usam um banco H2 em memória, configurado separadamente em `src/test/resources/application-test.properties`, sem necessidade de Docker ou MySQL rodando.

- **Testes de repositório** (`@DataJpaTest`): validam as queries customizadas contra um banco real (H2), incluindo ordenação, filtros e persistência do relacionamento entre Tarefa e Categoria.
- **Testes de serviço** (Mockito): validam as regras de negócio de forma isolada, mockando as dependências de repositório.

## Estrutura do projeto

```
src/main/java/br/com/motta/tarefas/
├── model/          # Entidades JPA e Enum de Status
├── repository/     # Interfaces JpaRepository com queries customizadas
├── dto/            # Records de entrada e saída da API
├── mapper/         # Conversão entre Entity e DTO
├── service/        # Interfaces e implementações de regra de negócio
├── controller/     # Endpoints REST
├── scheduler/      # Job agendado de atualização de tarefas atrasadas
└── exception/      # Exceções customizadas e handler global
```