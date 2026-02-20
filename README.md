# 🧪 Teste API - CRUD de Usuários com Spring Boot

API REST completa para gerenciamento de usuários, desenvolvida com **Java + Spring Boot**, com foco em **testes funcionais de API**, **testes de integração** e **validação de dados**.

## 📋 Endpoints da API

| Método | Endpoint | Descrição | Status Codes |
|--------|----------|-----------|-------------|
| `GET` | `/usuarios` | Listar todos os usuários | `200 OK` |
| `GET` | `/usuarios/{id}` | Buscar usuário por ID | `200 OK`, `404 Not Found` |
| `POST` | `/usuarios` | Criar novo usuário | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `PUT` | `/usuarios/{id}` | Atualizar usuário | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `DELETE` | `/usuarios/{id}` | Deletar usuário | `204 No Content`, `404 Not Found` |

### Exemplo de Request Body (POST/PUT)

```json
{
  "nome": "João Silva",
  "email": "joao@email.com",
  "telefone": "11999999999"
}
```

### Exemplo de Response Body

```json
{
  "id": 1,
  "nome": "João Silva",
  "email": "joao@email.com",
  "telefone": "11999999999"
}
```

### Exemplo de Response de Erro (Validação)

```json
{
  "timestamp": "2026-02-19T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Erro de validação",
  "errors": {
    "nome": "Nome é obrigatório",
    "email": "Email deve ser válido"
  }
}
```

## ▶️ Como Executar

### Pré-requisitos
- Java 25+
- Maven 3.9+

### Executar a aplicação
```bash
./mvnw spring-boot:run
```

### Acessar o H2 Console
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`
- Password: *(vazio)*

### Executar os testes
```bash
./mvnw test
```

## 🧪 Estratégia de Testes

O projeto implementa **3 camadas de testes** que cobrem diferentes aspectos da qualidade:

### 1. Testes Unitários do Service (`UserServiceTest`)
- **Objetivo**: Validar regras de negócio isoladamente
- **Técnica**: Mock do repositório com Mockito
- **Cobertura**: 10 cenários

### 2. Testes Unitários do Controller (`UserControllerTest`)
- **Objetivo**: Validar endpoints HTTP, status codes e contratos da API
- **Técnica**: `@WebMvcTest` + MockMvc com service mockado
- **Cobertura**: 12 cenários

### 3. Testes de Integração (`UserIntegrationTest`)
- **Objetivo**: Validar fluxo completo (controller → service → repository → banco)
- **Técnica**: `@SpringBootTest` + MockMvc + banco H2 real
- **Cobertura**: 10 cenários com verificação direta no banco de dados

## 📝 Caderno de Testes

### Testes Unitários - Service Layer

| ID | Cenário | Resultado Esperado |
|----|---------|-------------------|
| S01 | Buscar todos com registros existentes | Retorna lista com DTOs |
| S02 | Buscar todos sem registros | Retorna lista vazia |
| S03 | Buscar por ID existente | Retorna DTO do usuário |
| S04 | Buscar por ID inexistente | Lança `UserNotFoundException` |
| S05 | Criar com email único | Salva e retorna DTO |
| S06 | Criar com email duplicado | Lança `DuplicateEmailException` |
| S07 | Atualizar com dados válidos | Atualiza e retorna DTO |
| S08 | Atualizar com ID inexistente | Lança `UserNotFoundException` |
| S09 | Atualizar com email de outro usuário | Lança `DuplicateEmailException` |
| S10 | Deletar com ID existente | Remove do repositório |
| S11 | Deletar com ID inexistente | Lança `UserNotFoundException` |

### Testes de API - Controller Layer

| ID | Cenário | Método | Endpoint | Status Esperado |
|----|---------|--------|----------|----------------|
| C01 | Listar usuários existentes | GET | `/usuarios` | 200 |
| C02 | Listar sem usuários | GET | `/usuarios` | 200 (lista vazia) |
| C03 | Buscar por ID existente | GET | `/usuarios/1` | 200 |
| C04 | Buscar por ID inexistente | GET | `/usuarios/99` | 404 |
| C05 | Criar com dados válidos | POST | `/usuarios` | 201 + Location |
| C06 | Criar com nome em branco | POST | `/usuarios` | 400 |
| C07 | Criar com email inválido | POST | `/usuarios` | 400 |
| C08 | Criar com telefone em branco | POST | `/usuarios` | 400 |
| C09 | Criar com todos campos inválidos | POST | `/usuarios` | 400 |
| C10 | Criar com email duplicado | POST | `/usuarios` | 409 |
| C11 | Atualizar com dados válidos | PUT | `/usuarios/1` | 200 |
| C12 | Atualizar com ID inexistente | PUT | `/usuarios/99` | 404 |
| C13 | Deletar com sucesso | DELETE | `/usuarios/1` | 204 |
| C14 | Deletar ID inexistente | DELETE | `/usuarios/99` | 404 |

### Testes de Integração - Fluxo Completo

| ID | Cenário | Validação no Banco |
|----|---------|-------------------|
| I01 | Ciclo CRUD completo (criar → buscar → atualizar → deletar) | ✅ Verifica cada etapa no H2 |
| I02 | Listar sem registros | ✅ Confirma count = 0 |
| I03 | Listar após múltiplas inserções | ✅ Confirma count = 3 |
| I04 | Validação: nome em branco | ✅ Confirma que não foi persistido |
| I05 | Validação: email inválido | ✅ Confirma que não foi persistido |
| I06 | Validação: telefone muito curto | ✅ Confirma que não foi persistido |
| I07 | Validação: todos os campos inválidos | ✅ Confirma que não foi persistido |
| I08 | Email duplicado retorna 409 | ✅ Confirma count = 1 (apenas o primeiro) |
| I09 | Buscar ID inexistente retorna 404 | - |
| I10 | Atualizar ID inexistente retorna 404 | - |
| I11 | Deletar ID inexistente retorna 404 | - |

## 🛡️ Validações Implementadas

| Campo | Regra | Mensagem de Erro |
|-------|-------|-----------------|
| `nome` | Obrigatório, 2-100 caracteres | "Nome é obrigatório" / "Nome deve ter entre 2 e 100 caracteres" |
| `email` | Obrigatório, formato válido, único | "Email é obrigatório" / "Email deve ser válido" |
| `telefone` | Obrigatório, 8-20 caracteres | "Telefone é obrigatório" / "Telefone deve ter entre 8 e 20 caracteres" |

## 📌 Tratamento de Erros

| Exceção | HTTP Status | Quando ocorre |
|---------|-------------|--------------|
| `UserNotFoundException` | 404 Not Found | ID não encontrado |
| `DuplicateEmailException` | 409 Conflict | Email já cadastrado |
| `MethodArgumentNotValidException` | 400 Bad Request | Dados inválidos no request body |
| `Exception` (genérica) | 500 Internal Server Error | Erro inesperado |

---

