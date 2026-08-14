# Plano de Testes — Baozi Store API

## Como executar os testes

1. **Suba a API** (`./mvnw spring-boot:run`) com o **seed aplicado** (`data.sql`), que cria
   os usuários `admin@baozi.com` e `cliente@baozi.com` (senha `senha123`), produtos, unidades e estoque.
2. **Importe a coleção** `postman/baozi-store.postman_collection.json` no Postman.
3. **Rode primeiro** a requisição **Auth → Login (ADMIN)**: ela salva o token na variável
   `{{token}}` automaticamente. Rode também **Login (CLIENTE)** para salvar `{{tokenCliente}}`.
4. As demais requisições já usam o token via header `Authorization: Bearer {{token}}`.
   Requisições que criam pedidos salvam o id em `{{pedidoId}}` para os testes seguintes.
5. **Ordem sugerida:** Auth → Produtos → Pedidos → Pagamento → Erros.

Ambiente: `baseUrl = http://localhost:8080`. Documentação interativa: `http://localhost:8080/swagger-ui.html`.

## Cenários

### Positivos

| ID | Endpoint (método) | Pré-condição | Entrada | Saída esperada | Evidência (Postman) |
|---|---|---|---|---|---|
| T01 | `/login` (POST) | Seed aplicado | `{email: admin@baozi.com, senha: senha123}` | **200**; corpo contém `token` e `perfil: ADMIN` | Auth → Login (ADMIN) |
| T02 | `/usuarios` (POST) | — | `{nome, email, senha, perfil}` | **201**; corpo sem `senha`/hash | Auth → Cadastro de usuario |
| T03 | `/produtos` (GET) | Logado (token) | header `Authorization: Bearer {{token}}` | **200**; lista de produtos do seed | Produtos → Listar produtos |
| T04 | `/produtos` (POST) | Logado como ADMIN | `{nome, preco, categoriaId:1}` | **201**; produto criado com `id` | Produtos → Criar produto (ADMIN) |
| T05 | `/pedidos` (POST) | Logado; produto/unidade/estoque existentes | `{usuarioId:2, unidadeId:1, canal:APP, itens:[{produtoId:1, quantidade:2}]}` | **201**; `status: CRIADO`, `total` calculado; estoque decrementado | Pedidos → Criar pedido |
| T06 | `/pedidos/{id}/status` (PUT) | Pedido existente | `{status: EM_PREPARO}` | **200**; `status` atualizado | Pedidos → Alterar status do pedido |
| T07 | `/pagamentos` (POST) | Pedido existente sem pagamento | `{pedidoId, metodo: PIX}` | **201**; `status: APROVADO`; pedido passa a `CONFIRMADO` | Pagamento → Pagamento aprovado (mock) |

### Negativos / regras

| ID | Endpoint (método) | Pré-condição | Entrada | Saída esperada | Evidência (Postman) |
|---|---|---|---|---|---|
| T08 | `/produtos` (GET) | Sem enviar token | (sem header Authorization) | **401**; `erro: "Nao autorizado"` | Erros → 401 - Sem token |
| T09 | `/produtos` (POST) | Logado como CLIENTE | `{nome, preco, categoriaId:1}` | **403**; mensagem de perfil sem permissão | Erros → 403 - Perfil sem permissao |
| T10 | `/produtos/999` (GET) | Logado | id inexistente | **404**; `erro: "Nao encontrado"` | Erros → 404 - Recurso inexistente |
| T11 | `/produtos` (POST) | Logado como ADMIN | `{preco:10, categoriaId:1}` (sem `nome`) | **400**; `camposInvalidos.nome` preenchido | Erros → 400 - Campo obrigatorio ausente |
| T12 | `/pedidos` (POST) | Estoque menor que o pedido | `itens:[{produtoId:1, quantidade:999}]` | **409**; "Estoque insuficiente"; nada é gravado | Erros → 409 - Estoque insuficiente |
| T13 | `/pagamentos` (POST) | Pedido existente | `{pedidoId, metodo: CARTAO, simularRecusa: true}` | **201**; `status: RECUSADO`; pedido permanece `CRIADO` | Pagamento → Pagamento recusado (mock) |


## Cobertura obrigatória

- **Autenticação/autorização:** login com token válido (T01), acesso sem token → 401 (T08), perfil sem permissão → 403 (T09).
- **Validação de dados:** campo obrigatório ausente → 400 (T11). *(Formato inválido, ex.: e-mail malformado ou preço negativo, segue o mesmo tratamento de validação e retorna 400.)*
- **Regras do fluxo principal:** pedido com itens válidos → 201 (T05); estoque insuficiente → 409 (T12); recurso inexistente → 404 (T10).
- **Pagamento mock:** aprovado → pedido atualizado para CONFIRMADO (T07); recusado → status e mensagem coerentes (T13).
