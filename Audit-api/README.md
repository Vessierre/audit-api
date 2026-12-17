# API de Auditoria

API desenvolvida com **Spring Boot** e **Spring AI**, integrada aos modelos Gemini da Google, com o objetivo de gerar a seção **Entendimento de Controle Interno** do documento *Entendimento do Objeto*, utilizado na realização de auditorias por meio de inteligência artificial generativa.

A aplicação disponibiliza diferentes endpoints para processar entradas de usuários utilizando modelos com capacidades e níveis de processamento distintos.

## Tecnologias utilizadas

- Java
- Spring Boot
- Spring AI
- Google Gemini AI
- PostgreSQL (Supabase)
- Maven

## Pré-requisitos

Antes de executar a aplicação, certifique-se de possuir:

- JDK instalado e configurado.
- Maven instalado (ou Maven Wrapper disponível no projeto).
- Uma API Key do Google Gemini.

## Configuração

### 1. Obtenha uma API Key

A aplicação utiliza os modelos Gemini, sendo necessário obter uma API Key através do Google AI Studio.

Configure sua chave como variável de ambiente:

**Windows PowerShell:**

```powershell
$env:GOOGLE_API_KEY="SUA_API_KEY"
```

Substitua `SUA_API_KEY` pela chave gerada.

> A variável configurada dessa forma fica disponível apenas na sessão atual do PowerShell.

### 2. Configuração da aplicação

Verifique as configurações presentes no arquivo:

```text
src/main/resources/application.properties
```

Certifique-se de que as configurações necessárias para integração com o Gemini estejam devidamente configuradas.

### 3. Configuração do Supabase

No painel do Supabase, obtenha os dados de conexão PostgreSQL do projeto e configure as variáveis de ambiente:

```powershell
$env:SUPABASE_DB_URL="jdbc:postgresql://HOST:PORT/postgres"
$env:SUPABASE_DB_USERNAME="USUARIO"
$env:SUPABASE_DB_PASSWORD="SENHA"
```

Execute o script `db/create-score-table.sql` no SQL Editor do Supabase antes de iniciar a aplicação. O script cria a tabela usada para persistir a pontuação.

## Executando a aplicação

Execute a aplicação utilizando Maven:

```bash
mvn spring-boot:run
```

Ou, caso o projeto possua Maven Wrapper:

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run
```

Após a inicialização, a API estará disponível localmente na porta configurada no projeto.

## Endpoints

A aplicação disponibiliza três endpoints para realização de auditorias:

| Método | Endpoint | Modelo |
|---|---|---|
| POST | `/api/audit/natural-text/hydrogen` | Hydrogen |
| POST | `/api/audit/natural-text/flash` | Gemini Flash |
| POST | `/api/audit/natural-text/flash-lite` | Gemini Flash Lite |

Cada endpoint recebe uma requisição de auditoria e delega seu processamento ao serviço responsável, utilizando o modelo de IA correspondente.

## Realizando uma requisição

As auditorias podem ser realizadas através de ferramentas como:

- Postman
- Insomnia
- cURL

### Exemplo de requisição

**Endpoint:**

```http
POST http://localhost:8080/api/audit/natural-text/flash
```

**Headers:**

```http
Content-Type: application/json
```

**Body (JSON):**

```json
{
  "entrada": "Esse é o link da Ata de Reunião Preliminar: https://exemplo.com/ata. O Questionário de Avaliação do Controle Interno está em https://exemplo.com/questionario."
}
```

### Exemplo utilizando cURL

```bash
curl -X POST "http://localhost:8080/api/audit/natural-text/flash" \
     -H "Content-Type: application/json" \
     -d "{\"entrada\":\"Esse é o link da Ata de Reunião Preliminar: https://exemplo.com/ata. O Questionário de Avaliação do Controle Interno está em https://exemplo.com/questionario.\"}"
```

O campo `entrada` deve conter o texto utilizado como referência para a auditoria, podendo incluir informações e links para documentos relevantes ao processo.

## Pontuação

O front-end pode salvar e consultar a pontuação atual pelos endpoints abaixo. A pontuação aceita valores inteiros de `0` a `100`; cada novo `POST` substitui a pontuação e o timestamp anteriores.

### Salvar ou sobrescrever a pontuação

```http
POST http://localhost:8080/api/score
Content-Type: application/json
```

Body:

```json
{
  "score": 80
}
```

A resposta retorna a pontuação persistida e o horário em que foi registrada:

```json
{
  "score": 80,
  "timestamp": "2026-12-17T14:30:00Z"
}
```

Se ainda não houver uma pontuação salva, o `GET` retorna `404 Not Found`.

### Consultar a pontuação atual

```http
GET http://localhost:8080/api/score
```

A resposta tem o mesmo formato JSON do `POST`:

```json
{
  "score": 90,
  "timestamp": "2026-12-17T14:35:00Z"
}
```
