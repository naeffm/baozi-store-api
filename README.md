# 🥟 Baozi Store API

API REST para gestão de pedidos de uma rede de food service com múltiplas unidades,
desenvolvida em Java com Spring Boot. O sistema cobre catálogo, estoque por unidade,
pedidos multicanal, pagamento (mock), fidelidade e promoções.

Este projeto começou pequeno, como um trabalho da faculdade — no começo não tinha quase
nada do que tem hoje. Quando precisei entregar um trabalho mais aprofundado, decidi partir
dele e ir melhorando aos poucos, até chegar na API atual. O objetivo foi colocar em prática
os conceitos que aprendi no curso.

---

## 📋 Funcionalidades

- Cadastro e login de usuários (senha com hash BCrypt) e autenticação por token
- Perfis de acesso: `ADMIN`, `GERENTE`, `ATENDENTE`, `CLIENTE`
- Gestão de categorias e produtos (catálogo)
- Gestão de unidades e controle de estoque **por unidade**
- Cardápio por unidade (derivado do estoque disponível)
- Pedidos com múltiplos itens, cálculo de total e **baixa automática de estoque**
- Canais de venda: `APP`, `WEB`, `TOTEM`, `BALCAO`, `PICKUP`
- Ciclo de status do pedido (`CRIADO` → `CONFIRMADO` → ... → `ENTREGUE` / `CANCELADO`)
- Pagamento simulado (mock) com aprovação/recusa
- Programa de fidelidade com consentimento (LGPD)
- Promoções por categoria e período, aplicadas no preço do pedido

---

## ✅ Requisitos

- **JDK 21** instalado (`java -version` deve mostrar 21)
- **Maven** — não é necessário instalar: o projeto já inclui o Maven Wrapper (`mvnw` / `mvnw.cmd`)
- **Banco de dados** — não é necessário instalar nada: o H2 roda embutido, em memória

## 🛠️ Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.0.4 |
| Persistência | Spring Data JPA + Hibernate 7 |
| Banco de dados | H2 (em memória) |
| Validação | Bean Validation (Jakarta) |
| Documentação | springdoc-openapi (Swagger UI) |
| Criptografia de senha | spring-security-crypto (BCrypt) |
| Build | Maven |

---

## ⚙️ Configuração e variáveis de ambiente

A aplicação **não exige variáveis de ambiente** para rodar: usa banco H2 em memória e não
depende de serviços externos ou segredos. Toda a configuração está em
`src/main/resources/application.properties`.

O arquivo `.env.example` na raiz documenta as variáveis **opcionais** (porta e banco) que o
Spring Boot lê do sistema, caso você queira sobrescrever a configuração padrão sem editar o código.

## 📦 Instalação de dependências

As dependências são resolvidas automaticamente pelo Maven na primeira execução. Se quiser
baixá-las e compilar antes:

```bash
./mvnw clean compile
# no Windows:  mvnw.cmd clean compile
```

## 🗄️ Banco de dados e seed

- O **schema** é criado automaticamente pelo Hibernate ao subir (`spring.jpa.hibernate.ddl-auto=update`).
- O arquivo `src/main/resources/data.sql` popula um **seed** de exemplo (categorias, produtos,
  unidades, estoque, usuários e uma promoção) automaticamente na inicialização.
- Como o banco é em memória, os dados são recriados a cada restart.

## ▶️ Como executar

```bash
# 1. Clonar o repositório
git clone https://github.com/naeffm/baozi-store-api.git
cd baozi-store-api

# 2. Executar
./mvnw spring-boot:run
# no Windows:  mvnw.cmd spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

## 📖 Como acessar a documentação (Swagger / OpenAPI)

Com a aplicação rodando:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html` (rota: `/swagger-ui.html`)
- **OpenAPI (JSON):** `http://localhost:8080/v3/api-docs`

Para chamar endpoints protegidos no Swagger: faça `POST /login`, copie o `token` da resposta,
clique em **Authorize** (topo da página) e cole o token.

## 🧪 Como rodar os testes

Os cenários de teste estão documentados em `docs/PLANO_DE_TESTES.md` (13 casos: 7 positivos e 6 negativos).

**Opção 1 — Postman (coleção pronta):**
1. Importe `postman/baozi-store.postman_collection.json` no Postman.
2. Rode primeiro **Auth → Login (ADMIN)** (ela salva o token na variável `{{token}}` automaticamente).
3. Use **Run collection** para executar todas as requisições na ordem (Auth → Produtos → Pedidos → Pagamento → Erros).

**Opção 2 — Swagger:** faça login, autorize com o token e execute os endpoints manualmente.

> Pré-condição: subir a API com o seed aplicado. Usuários: `admin@baozi.com` e `cliente@baozi.com` (senha `senha123`).

---

## 🏗️ Arquitetura

O projeto segue uma arquitetura em camadas, com separação clara de responsabilidades:

```
Controller  ->  recebe as requisições HTTP e devolve as respostas
Service     ->  concentra as regras de negócio
Repository  ->  acesso ao banco (Spring Data JPA)
DTO         ->  objetos de entrada/saída (a entidade nunca é exposta direto)
```

Estrutura de pastas:

```
src/main/java/com/baozi/baozi_store/
├── auth/         # autenticação por token (interceptor) e controle de acesso
├── config/       # OpenAPI (Swagger), PasswordEncoder (BCrypt) e interceptors
├── controller/   # endpoints REST
├── dto/          # objetos de requisição e resposta
├── exception/    # exceções e tratamento global de erros (401, 403, 404, 409, 400)
├── model/        # entidades JPA e enums
├── repository/   # interfaces Spring Data JPA
└── service/      # regras de negócio
```

Como o foco era aplicar os conceitos aprendidos no curso, tomei algumas decisões de propósito:

- Separei o código em camadas (Controller, Service, Repository) para cada parte ter uma responsabilidade só.
- Usei DTOs em vez de devolver as entidades direto, para controlar o que entra e sai da API e não expor dados como a senha.
- Coloquei o estoque por unidade, e não no produto, porque a mesma comida pode ter quantidades diferentes em cada loja.
- Guardei o preço do item no momento da compra, para que pedidos antigos não mudem se o produto mudar de preço depois.

---

## 🔑 Acessos úteis

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Console do banco H2 | http://localhost:8080/h2-console |

**Console H2** — JDBC URL `jdbc:h2:mem:baozidb`, usuário `sa`, sem senha.

**Usuários de exemplo** (senha: `senha123`):

| E-mail | Perfil |
|---|---|
| admin@baozi.com | ADMIN |
| cliente@baozi.com | CLIENTE |

---

## 📚 Principais endpoints

| Método | Rota | Descrição |
|---|---|---|
| POST | `/usuarios` | Cadastro de usuário |
| POST | `/login` | Autenticação (retorna token) |
| GET | `/categorias` · `/produtos` | Listagem do catálogo |
| GET | `/unidades/{id}/cardapio` | Cardápio de uma unidade |
| POST | `/estoque` | Cadastro de estoque por unidade |
| POST | `/pedidos` | Criação de pedido |
| GET | `/pedidos?canalPedido=APP` | Pedidos filtrados por canal |
| PUT | `/pedidos/{id}/status` | Alteração do status do pedido |
| POST | `/pagamentos` | Pagamento (mock) de um pedido |
| POST | `/fidelidade` | Adesão ao programa de fidelidade |
| GET/POST/PUT/DELETE | `/promocoes` | CRUD de promoções |

A documentação completa e interativa de todos os endpoints está no **Swagger UI**.

---

## 🔒 Segurança e LGPD

- Autenticação por **token** emitido no login; rotas protegidas retornam **401** sem token
- Autorização por perfil: operações administrativas exigem `ADMIN`/`GERENTE`, senão **403**
- Senhas armazenadas apenas como **hash BCrypt** (nunca em texto puro)
- DTOs de resposta **não expõem** a senha/hash do usuário
- Programa de fidelidade exige **consentimento explícito**, que pode ser revogado
- Padrão de erro consistente em JSON (`timestamp`, `status`, `erro`, `mensagem`, `caminho`)

---

## 📎 Evidências

- **Repositório:** https://github.com/naeffm/baozi-store-api
- **Swagger local:** `http://localhost:8080/swagger-ui.html` (rota `/swagger-ui.html`)
- **Coleção Postman:** [`postman/baozi-store.postman_collection.json`](postman/baozi-store.postman_collection.json)
- **Plano de testes:** [`docs/PLANO_DE_TESTES.md`](docs/PLANO_DE_TESTES.md)
- **DER (modelo do banco):** [`docs/DER.png`](docs/DER.png)

---

## 👤 Autor

**Naeff Matheus** — Análise e Desenvolvimento de Sistemas
