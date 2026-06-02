# Sistema de Reservas UniFil - Estagio

Projeto com 1 backend Spring Boot e 1 frontend React/Vite, organizado em padrao MVC.

## Requisitos

- Java 17+
- Maven Wrapper incluido em `backend/`
- Node.js 18+
- PostgreSQL 13+

## Estrutura

- `backend/`: API Spring Boot 3.3, Spring Security 6, JWT stateless, JPA, Flyway e Swagger.
- `frontend/`: React + Vite, React Router, rotas protegidas e cliente HTTP com Bearer token.

## Banco de dados

Crie um banco PostgreSQL:

```sql
CREATE DATABASE crud_user_db;
```

Configuracao padrao do backend:

```properties
spring.datasource.url=jdbc:postgresql://127.0.0.1:5433/crud_user_db
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD:postgres}
```

Se seu PostgreSQL estiver em outra porta ou com outra senha, ajuste `backend/src/main/resources/application.properties` ou defina variaveis de ambiente.

O schema e os dados iniciais sao criados pelo Flyway em `backend/src/main/resources/db/migration/V1__schema_inicial.sql`.

## Rodar backend

```bash
cd backend
./mvnw spring-boot:run
```

No Windows PowerShell:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Swagger:

```text
http://localhost:8080/swagger-ui
```

Usuario inicial:

```text
email: admin@unifil.br
senha: Admin@123
perfil: GESTOR
```

## Rodar frontend

```bash
cd frontend
npm install
npm run dev
```

URL de desenvolvimento:

```text
http://localhost:5173
```

## Endpoints principais

- `POST /api/auth/login`
- `GET /api/users`
- `GET /api/users/{id}`
- `POST /api/users`
- `PUT /api/users/{id}`
- `PATCH /api/users/{id}/inativar`
- `PATCH /api/users/{id}/ativar`
- `PATCH /api/users/{id}/atribuir-perfil`
- `PATCH /api/users/{id}/remover-perfil`
- `GET /api/perfis`
- `GET /api/recursos`
- `POST /api/recursos`
- `GET /api/ambientes`
- `GET /api/ambientes/{id}`
- `POST /api/ambientes`
- `PUT /api/ambientes/{id}`
- `PATCH /api/ambientes/{id}/inativar`
- `PATCH /api/ambientes/{id}/ativar`
- `GET /api/ambientes/{id}/disponibilidade`
- `GET /api/ambientes/{id}/reservas`

## Exemplos JSON

Login:

```json
{
  "email": "admin@unifil.br",
  "senha": "Admin@123"
}
```

Criar usuario:

```json
{
  "nome": "Professor Exemplo",
  "email": "professor@unifil.br",
  "senha": "Senha@123",
  "perfilId": "22222222-2222-2222-2222-222222222222"
}
```

Filtros de usuarios:

```text
GET /api/users?ativo=true
GET /api/users?ativo=false
GET /api/users?nome=professor&email=unifil&perfil=PROFESSOR
```

Quando `ativo` nao e enviado, a API e a tela usam `ativo=true` por padrao.

Atribuir perfil:

```json
{
  "perfilId": "11111111-1111-1111-1111-111111111111"
}
```

Criar ambiente:

```json
{
  "nome": "Laboratorio 01",
  "tipo": "Laboratorio",
  "capacidade": 40,
  "territorioCampus": "Campus Sede",
  "recursoIds": [
    "33333333-3333-3333-3333-333333333333",
    "55555555-5555-5555-5555-555555555555"
  ],
  "observacoes": "Uso prioritario para aulas praticas"
}
```

Criar recurso:

```json
{
  "nome": "Microfone",
  "descricao": "Microfone sem fio para apresentacoes"
}
```

Filtros de ambientes:

```text
GET /api/ambientes?ativo=true
GET /api/ambientes?ativo=false
GET /api/ambientes?nome=lab&tipo=laboratorio&campus=sede
GET /api/ambientes?recursoId=33333333-3333-3333-3333-333333333333
```

## Casos de uso implementados neste bimestre

- `Suc_Gerenciar_Usuarios`: visualizar, cadastrar, validar credenciais, criar, buscar, atualizar, validar alteracoes, exibir erros, inativar, autenticar, atribuir perfil e remover perfil.
- `Suc_Gerenciar_Ambientes`: visualizar, cadastrar, criar, buscar, atualizar, validar alteracoes, exibir erros, inativar, verificar disponibilidade e listar reservas.
