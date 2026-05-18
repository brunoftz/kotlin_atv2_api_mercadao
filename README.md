# Estocadão API — Controle de Estoque

API REST em **Kotlin Multiplatform** com servidor **Ktor**, persistência no **Supabase (PostgreSQL)** via cliente HTTP PostgREST e serialização **kotlinx.serialization**.

## Como rodar o projeto

### 1. Pré-requisitos

- **JDK 21+** instalado e `JAVA_HOME` apontando para ele
- Conta no [Supabase](https://supabase.com)
- Terminal na **raiz do repositório** (onde está o `gradlew.bat`)

### 2. Banco de dados no Supabase

1. Crie um projeto no Supabase.
2. No **SQL Editor**, execute [`schema/estocadao_schema.sql`](schema/estocadao_schema.sql).
3. (Opcional) Popule dados de exemplo com [`schema/seed_data.sql`](schema/seed_data.sql).
4. Confirme as tabelas `products`, `stock_items` e a view `stock_summary`.
5. Em **Project Settings → API**, anote:
   - **Project URL** → será o `SUPABASE_URL`
   - **anon public** (ou **service_role**) → será o `SUPABASE_KEY`  
     Para desenvolvimento local, a chave `anon` costuma bastar com as políticas RLS do script.

### 3. Variáveis de ambiente

Configure **obrigatoriamente** `SUPABASE_URL` e `SUPABASE_KEY`. A porta `PORT` é opcional (padrão `8080`).

| Variável | Obrigatória | Descrição |
|----------|-------------|-----------|
| `SUPABASE_URL` | Sim | URL do projeto (ex.: `https://abc123.supabase.co`). **Sem** `/rest/v1` no final. |
| `SUPABASE_KEY` | Sim | Chave da API (anon ou service_role). **Não commitar.** |
| `PORT` | Não | Porta HTTP do servidor Ktor (padrão: `8080`). |

**Ordem de leitura das credenciais** (a primeira encontrada vale):

1. Propriedades JVM (`-DSUPABASE_URL=...`) — usadas automaticamente pelo Gradle ao rodar `:server:run` se você tiver `.env` ou `local.properties`
2. Variáveis de ambiente do sistema (`SUPABASE_URL`, `SUPABASE_KEY`)
3. Arquivos na raiz: `local.properties` e/ou `.env`

Escolha **uma** das formas abaixo:

#### Opção A — arquivo `.env` (recomendado)

```powershell
copy .env.example .env
```

Edite `.env` na raiz:

```env
SUPABASE_URL=https://xxxx.supabase.co
SUPABASE_KEY=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
PORT=8080
```

O arquivo `.env` está no `.gitignore` e não deve ir para o Git.

#### Opção B — `local.properties`

Crie `local.properties` na raiz (também ignorado pelo Git):

```properties
SUPABASE_URL=https://xxxx.supabase.co
SUPABASE_KEY=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

#### Opção C — variáveis de ambiente do terminal

**PowerShell (sessão atual):**

```powershell
$env:SUPABASE_URL="https://xxxx.supabase.co"
$env:SUPABASE_KEY="sua-chave"
$env:PORT="8080"
```

**Linux / macOS:**

```bash
export SUPABASE_URL="https://xxxx.supabase.co"
export SUPABASE_KEY="sua-chave"
export PORT=8080
```

Modelo completo: [`.env.example`](.env.example).

### 4. Subir a API

Na raiz do projeto:

```powershell
.\gradlew.bat :server:run
```

**Linux / macOS:**

```bash
./gradlew :server:run
```

A API fica disponível em **http://localhost:8080** (ou na porta definida em `PORT`).

Teste rápido:

```powershell
curl http://localhost:8080/
curl http://localhost:8080/products
```

Se `SUPABASE_URL` ou `SUPABASE_KEY` estiverem ausentes, o servidor encerra com erro pedindo para configurar `.env` ou `local.properties`.

### 5. Build (sem rodar)

```powershell
.\gradlew.bat :server:build
```

---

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

### Integridade referencial

`stock_items.product_id` referencia `products.id` com **`ON DELETE CASCADE`**: ao remover um produto, os itens de estoque vinculados são removidos automaticamente.

### Endpoint `/stock/summary`

A agregação é feita no PostgreSQL pela view `stock_summary` (`GROUP BY` + `SUM`), exposta via PostgREST — não há soma manual em Kotlin.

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

## Tecnologias

- Kotlin Multiplatform (JVM)
- Ktor Server
- Supabase Kotlin SDK (PostgREST)
- kotlinx.serialization
