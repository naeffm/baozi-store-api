# 🥟 Baozi Store API

API REST para gestão de pedidos de uma rede de food service com múltiplas unidades,
desenvolvida em Java com Spring Boot. O sistema cobre catálogo, estoque por unidade,
pedidos multicanal, pagamento (mock), fidelidade e promoções.

Este projeto começou pequeno, como um trabalho da faculdade no começo não tinha quase
nada do que tem hoje. Quando precisei entregar um trabalho mais aprofundado, decidi partir
dele e ir melhorando aos poucos, até chegar na API atual. O objetivo foi colocar em prática
os conceitos que aprendi no curso.

---

## 📋 Funcionalidades

- Cadastro e login de usuários (senha com hash BCrypt)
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
├── config/       # OpenAPI (Swagger) e PasswordEncoder (BCrypt)
├── controller/   # endpoints REST
├── dto/          # objetos de requisição e resposta
├── exception/    # exceções e tratamento global de erros (404, 409, 401, 400)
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

## ▶️ Como executar

**Pré-requisitos:** JDK 21 instalado.

```bash
# 1. Clonar o repositório
git clone https://github.com/naeffm/baozi-store-api.git
cd baozi-store-api

# 2. Executar (usando o Maven Wrapper que já vem no projeto)
./mvnw spring-boot:run
# no Windows:  mvnw.cmd spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

O banco é **em memória**, então os dados são recriados a cada inicialização. Um script de
dados de exemplo (`src/main/resources/data.sql`) popula categorias, produtos, unidades,
estoque, usuários e uma promoção automaticamente ao subir.

---

## 🔑 Acessos úteis

| Recurso | URL |
|---|---|
| Swagger UI (documentação da API) | http://localhost:8080/swagger-ui.html |
| Console do banco H2 | http://localhost:8080/h2-console |

**Console H2** — use a JDBC URL `jdbc:h2:mem:baozidb`, usuário `sa`, sem senha.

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
| POST | `/login` | Autenticação |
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

- Senhas armazenadas apenas como **hash BCrypt** (nunca em texto puro)
- DTOs de resposta **não expõem** a senha/hash do usuário
- Programa de fidelidade exige **consentimento explícito**, que pode ser revogado
- Códigos HTTP adequados a cada situação (401, 404, 409, 400)

---

## 👤 Autor

**Naeff Matheus** — Análise e Desenvolvimento de Sistemas
