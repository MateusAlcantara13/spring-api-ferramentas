# 🔧 Spring API Ferramentas

API REST para uma locadora de ferramentas, com controle de estoque, empréstimo, devolução e **autenticação JWT**.

Quarto e último projeto de uma sequência de estudos em Spring Boot, e o único que reúne os três assuntos: API REST, testes unitários e segurança.

---

## 🛠 Tecnologias

| Tecnologia | Uso |
|---|---|
| **Java 21** | Linguagem |
| **Spring Boot 4.2** | Framework base |
| **Spring Web MVC** | Camada REST |
| **Spring Data JPA** | Persistência |
| **Hibernate** | ORM |
| **H2 Database** | Banco em memória |
| **Bean Validation** | Validação de dados |
| **Spring Security** | Proteção das rotas |
| **OAuth2 Resource Server** | Emissão e validação de JWT |
| **Nimbus JOSE** | Assinatura do token (HS256) |
| **BCrypt** | Hash de senha |
| **Lombok** | Redução de boilerplate |
| **JUnit 5** | Testes unitários |
| **Mockito** | Simulação de dependências |
| **Maven** | Gerenciamento de dependências |

---

## 🏛 Arquitetura

```
Requisição → 🚧 Filtro de segurança → Controller → Service → Repository → Banco
```

A segurança é uma **catraca na entrada**: ela valida o token e a permissão antes de qualquer Controller. As quatro camadas da aplicação não sabem que ela existe.

```
src/main/java/br/edu/springapiferramentas/
├── config/
│   └── SecurityConfig.java        # usuários, chave JWT, regras de acesso
├── controller/
│   ├── AuthController.java        # emissão do token
│   └── FerramentaController.java  # recebe e responde HTTP
├── service/
│   └── FerramentaService.java     # coordena o fluxo e aplica as regras
├── repository/
│   └── FerramentaRepository.java  # única camada que fala com o banco
├── dto/
│   ├── LoginRequest.java
│   └── LoginResponse.java
└── model/
    ├── Ferramenta.java            # o dado e as regras que pertencem a ele
    └── CategoriaFerramenta.java
```

---

## 📦 Modelo de dados

### Ferramenta

| Campo | Tipo | Regras |
|---|---|---|
| `id` | `Long` | Gerado automaticamente |
| `nome` | `String` | Obrigatório, 2 a 80 caracteres |
| `categoria` | `CategoriaFerramenta` | Obrigatório, gravado como texto |
| `valorDiaria` | `BigDecimal` | Obrigatório, mínimo 0.01 |
| `estoque` | `Integer` | Obrigatório, zero ou positivo |

### CategoriaFerramenta

`ELETRICA` · `MANUAL` · `MEDICAO`

---

## 🔐 Autenticação e autorização

A API é **stateless**: não há sessão no servidor. Cada requisição se identifica pelo token que carrega.

### Usuários

| Usuário | Senha | Permissões |
|---|---|---|
| `admin` | `Admin@123` | `ferramentas:read` e `ferramentas:write` |
| `aluno` | `Aluno@123` | apenas `ferramentas:read` |

As senhas são guardadas com hash BCrypt, nunca em texto puro.

### Fluxo

1. `POST /api/auth/login` com usuário e senha — **uma única vez**
2. A API devolve um JWT assinado em HS256, válido por 1 hora
3. As requisições seguintes enviam o token no cabeçalho:

```
Authorization: Bearer <token>
```

4. O filtro valida a assinatura e confere se o escopo da rota está no token

### Respostas de erro

| Status | Significa |
|---|---|
| `401 Unauthorized` | Token ausente, inválido ou expirado |
| `403 Forbidden` | Token válido, mas sem o escopo exigido pela rota |

---

## 🔌 Endpoints

### Autenticação

| Método | Rota | Escopo | Status |
|---|---|---|---|
| `POST` | `/api/auth/login` | 🔓 público | `200 OK` / `401` |

### CRUD

| Método | Rota | Escopo | Status |
|---|---|---|---|
| `POST` | `/api/ferramentas` | `write` | `201 Created` + `Location` |
| `GET` | `/api/ferramentas` | `read` | `200 OK` |
| `GET` | `/api/ferramentas/{id}` | `read` | `200 OK` / `404` |
| `PUT` | `/api/ferramentas/{id}` | `write` | `200 OK` / `404` |
| `DELETE` | `/api/ferramentas/{id}` | `write` | `204 No Content` / `404` |

### Buscas

| Método | Rota | Escopo | Status |
|---|---|---|---|
| `GET` | `/api/ferramentas/busca?nome=alicate` | `read` | `200 OK` |
| `GET` | `/api/ferramentas/categoria/ELETRICA` | `read` | `200 OK` |

> Busca sem resultado devolve `200 OK` com lista vazia `[]`, não `404`.

### Operações de estoque

| Método | Rota | Escopo | Status |
|---|---|---|---|
| `POST` | `/api/ferramentas/{id}/emprestar` | `write` | `200 OK` / `400` |
| `POST` | `/api/ferramentas/{id}/devolver` | `write` | `200 OK` / `400` |

---

## 📐 Regras de negócio

- Não é possível emprestar uma ferramenta com estoque zerado
- Não é possível emprestar ou devolver uma ferramenta inexistente
- Emprestar diminui o estoque em 1; devolver aumenta em 1

As regras que pertencem ao dado ficam no próprio Model (`temEstoque()`, `emprestar()`, `devolver()`). O Service coordena o fluxo: busca → valida → executa → grava.

---

## ✅ Validações

**Formato** — declarativas na entidade, retornam `400 Bad Request` automaticamente via `@Valid`:

```json
{
  "nome": "A",
  "categoria": null,
  "valorDiaria": 0,
  "estoque": -5
}
```

**Regra de negócio** — verificadas no Service, retornam `400` com a mensagem correspondente.

---

## 🧪 Testes

Testes unitários da camada de Service com **JUnit 5** e **Mockito**. O repositório é substituído por um mock, então as regras são verificadas sem banco de dados.

    ./mvnw test

| Teste | O que verifica |
|---|---|
| `deveEmprestarFerramentaQuandoTemEstoque` | O empréstimo diminui o estoque em 1 |
| `naoDeveEmprestarFerramentaSemEstoque` | Lança exceção e **não** grava no banco |
| `naoDeveEmprestarFerramentaInexistente` | Lança exceção quando o id não existe |
| `deveDevolverFerramentaAumentandoEstoque` | A devolução aumenta o estoque em 1 |
| `naoDeveDevolverFerramentaInexistente` | Lança exceção quando o id não existe |
| `deveChamarRepositoryUmaUnicaVezAoEmprestar` | `findById` e `save` chamados exatamente uma vez |
| `deveEmprestarFerramentaDiminuindoEstoqueEmUm` | Teste parametrizado com estoques 1, 2, 10 e 50 |

---

## ▶️ Como executar

**Pré-requisitos:** Java 21+ e Maven

```bash
git clone https://github.com/MateusAlcantara13/spring-api-ferramentas.git
cd spring-api-ferramentas
./mvnw spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

### Console do banco

`http://localhost:8080/h2-console`

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:mem:spring-api-ferramentasdb` |
| User | `sa` |
| Password | *(vazio)* |

> O H2 roda em memória: os dados são apagados a cada reinicialização.

### Chave do JWT

A chave de assinatura é lida da variável de ambiente `APP_JWT_SECRET`, com um valor padrão didático para execução local:

```properties
app.jwt.secret=${APP_JWT_SECRET:...}
```

Em produção ela deve vir de um cofre de segredos, nunca do código.

---

## 📥 Exemplo de uso

**1. Login**

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "Admin@123"
}
```

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

**2. Cadastrar uma ferramenta**

```http
POST /api/ferramentas
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

{
  "nome": "Furadeira de Impacto",
  "categoria": "ELETRICA",
  "valorDiaria": 45.00,
  "estoque": 3
}
```

Resposta `201 Created`:

```json
{
  "id": 1,
  "nome": "Furadeira de Impacto",
  "categoria": "ELETRICA",
  "valorDiaria": 45.00,
  "estoque": 3
}
```

**3. Emprestar**

```http
POST /api/ferramentas/1/emprestar
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

Resposta `200 OK` com o estoque em 2.

> Com o token do usuário `aluno`, esta mesma requisição devolve **403 Forbidden**: ele tem permissão de leitura, não de escrita.

---

## 👤 Autor

**Mateus de Alcantara Silva**

Estudante de Análise e Desenvolvimento de Sistemas — Centro Universitário SENAI-SP

[LinkedIn](https://linkedin.com/in/mateusalcantara13/) · [GitHub](https://github.com/MateusAlcantara13)
