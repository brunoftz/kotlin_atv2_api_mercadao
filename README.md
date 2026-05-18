# Estocadão API — Controle de Estoque

API REST em **Kotlin Multiplatform** com servidor **Ktor**, persistência no **Supabase (PostgreSQL)** via cliente HTTP PostgREST e serialização **kotlinx.serialization**.

## Estrutura do projeto

| Módulo | Responsabilidade |
|--------|------------------|
| `shared` | Modelos, repositórios (Supabase), serviços de domínio |
| `server` | Servidor Ktor: rotas HTTP e configuração |
| `schema/` | Script SQL para criar tabelas e view no Supabase |

### Camadas

- **Rotas** (`server/.../routes`) — endpoints HTTP
- **Serviços** (`shared/.../domain/service`) — regras de negócio e validação
- **Repositórios** (`shared/.../data`) — acesso ao Supabase
- **Modelos** (`shared/.../domain/models`) — DTOs serializáveis

## Pré-requisitos

- JDK 21+
- Conta no [Supabase](https://supabase.com)
- Gradle (wrapper incluído)

## Configuração do Supabase

1. Crie um projeto no Supabase.
2. No **SQL Editor**, execute o script [`schema/estocadao_schema.sql`](schema/estocadao_schema.sql).
3. (Opcional) Popule dados de exemplo com [`schema/seed_data.sql`](schema/seed_data.sql).
4. Confirme as tabelas `products`, `stock_items` e a view `stock_summary`.
5. Em **Project Settings → API**, copie:
   - **Project URL** → `SUPABASE_URL`
   - **anon public** ou **service_role** key → `SUPABASE_KEY`  
     (para desenvolvimento local, a chave `anon` costuma bastar com as políticas RLS do script)

### Integridade referencial

`stock_items.product_id` referencia `products.id` com **`ON DELETE CASCADE`**: ao remover um produto, os itens de estoque vinculados são removidos automaticamente.

### Endpoint `/stock/summary`

A agregação é feita no PostgreSQL pela view `stock_summary` (`GROUP BY` + `SUM`), exposta via PostgREST — não há soma manual em Kotlin.

## Variáveis de ambiente

| Variável | Descrição |
|----------|-----------|
| `SUPABASE_URL` | URL base do projeto (ex.: `https://abc123.supabase.co`, **sem** `/rest/v1`) |
| `SUPABASE_KEY` | Chave da API (não commitar) |
| `PORT` | Porta do servidor (opcional, padrão `8080`) |

### Opção A — `local.properties` (recomendado no desenvolvimento)

Crie na raiz do repositório:

```properties
SUPABASE_URL=https://xxxx.supabase.co
SUPABASE_KEY=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

O arquivo já está no `.gitignore`.

### Opção B — variáveis de ambiente

```powershell
$env:SUPABASE_URL="https://xxxx.supabase.co"
$env:SUPABASE_KEY="sua-chave"
```

Veja também [`.env.example`](.env.example).

## Executar localmente

```powershell
.\gradlew.bat :server:run
```

A API sobe em `http://localhost:8080`.

## Endpoints

### Produtos — `/products`

| Método | Rota | Descrição | Status |
|--------|------|-----------|--------|
| GET | `/products` | Listar produtos | 200 |
| GET | `/products/{id}` | Buscar por ID | 200 / 404 |
| POST | `/products` | Criar produto | 201 / 400 / 409 |
| PUT | `/products/{id}` | Atualizar produto | 200 / 400 / 404 |
| DELETE | `/products/{id}` | Remover produto | 204 / 404 |

**Exemplo POST `/products`:**

```json
{
  "name": "Caneta Azul",
  "description": "Caneta esferográfica",
  "sku": "CANETA-AZUL-001",
  "category": "Papelaria"
}
```

### Estoque — `/stock`

| Método | Rota | Descrição | Status |
|--------|------|-----------|--------|
| GET | `/stock` | Listar itens | 200 |
| GET | `/stock/summary` | Resumo por produto (SQL) | 200 |
| GET | `/stock/{id}` | Buscar item | 200 / 404 |
| POST | `/stock` | Adicionar item | 201 / 400 |
| PUT | `/stock/{id}` | Atualizar item | 200 / 400 / 404 |
| DELETE | `/stock/{id}` | Remover item | 204 / 404 |

**Exemplo POST `/stock`:**

```json
{
  "product_id": "uuid-do-produto",
  "quantity": 100,
  "unit_price": 2.50,
  "location": "Prateleira A3"
}
```

**Exemplo GET `/stock/summary`:**

```json
[
  {
    "product_id": "uuid-do-produto",
    "product_name": "Caneta Azul",
    "total_quantity": 350
  }
]
```

## Entregáveis da atividade

- Código-fonte neste repositório
- Este `README.md` com instruções de execução
- Variáveis de ambiente documentadas
- Schema SQL em `schema/estocadao_schema.sql` (exporte um print do diagrama/tabelas no painel Supabase após executar o script)

## Build

```powershell
.\gradlew.bat :server:build
```

## Tecnologias

- Kotlin Multiplatform (JVM)
- Ktor Server
- Supabase Kotlin SDK (PostgREST)
- kotlinx.serialization
