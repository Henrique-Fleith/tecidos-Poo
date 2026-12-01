# TecnoTecido

Sistema web simples de **controle de estoque de tecidos** para uma pequena loja do ramo têxtil, com um **assistente de inteligência artificial** (Spring AI + Google Gemini) que responde perguntas usando os dados reais do banco.

Trabalho acadêmico — Java 21, Spring Boot, Spring AI, MySQL, Thymeleaf e Bootstrap 5.

## 1. Objetivo do sistema

Permitir cadastrar, listar, editar e excluir tecidos, acompanhar a quantidade disponível (em metros) e perguntar em linguagem natural sobre a situação do estoque. A IA **não inventa dados**: o sistema consulta o MySQL, monta um contexto com os números reais e envia junto com a pergunta ao Gemini.

## 2. Tecnologias utilizadas

| Tecnologia | Uso |
|---|---|
| Java 21 | Linguagem |
| Spring Boot 4.1.0 | Estrutura da aplicação |
| Spring AI 2.0.2 | Integração com IA generativa (`ChatClient`) |
| Google Gemini | Modelo de linguagem (padrão: `gemini-3.5-flash`) |
| MySQL 8+ | Banco de dados |
| Spring Data JPA | Persistência |
| Thymeleaf + Bootstrap 5.3 | Interface web responsiva |
| Maven (wrapper incluso) | Dependências e build |
| Git | Versionamento |

## 3. Funcionalidades

- **Dashboard**: total de tipos de tecidos, total de metros em estoque, quantidade com estoque baixo e últimos tecidos cadastrados (tudo vindo do banco).
- **Cadastro** de tecidos com validações (nome e tipo obrigatórios; quantidade, preço e estoque mínimo não podem ser negativos).
- **Listagem** em tabela, com destaque visual para **estoque baixo** (quantidade ≤ estoque mínimo).
- **Edição** e **exclusão** (com confirmação).
- **Assistente IA**: chat que responde sobre o estoque real.
- Dados de exemplo inseridos automaticamente **somente se o banco estiver vazio**.
- Tratamento de erros: banco indisponível, dados inválidos, tecido inexistente, falha do Gemini, chave ausente e pergunta vazia.

## 4. Pré-requisitos

- **JDK 21** instalado (`java -version` deve mostrar 21).
- **MySQL 8 ou superior** em execução (porta 3306).
- **Git**.
- Uma **chave da API do Google Gemini** (gratuita no Google AI Studio — veja a seção 6).
- Maven **não** precisa estar instalado: o projeto inclui o Maven Wrapper (`mvnw` / `mvnw.cmd`).

## 5. Configurando o banco de dados MySQL

1. Inicie o servidor MySQL.
2. O banco `tecnotecido_db` e a tabela `tecidos` são **criados automaticamente** na primeira execução (`createDatabaseIfNotExist=true` + `ddl-auto=update`).
3. Se o seu MySQL tiver senha (o mais comum), informe-a no arquivo `.env` (próxima seção) em `DB_USERNAME` e `DB_PASSWORD`. Sem essas variáveis, o sistema tenta usuário `root` sem senha.
4. *(Opcional)* Para criar tudo manualmente, execute o script `database/schema.sql` no MySQL Workbench ou no terminal:
   ```
   mysql -u root -p < database/schema.sql
   ```

Estrutura da tabela `tecidos`:

| Coluna | Tipo |
|---|---|
| id | BIGINT, chave primária, autoincremento |
| nome | VARCHAR(100) |
| tipo | VARCHAR(100) |
| cor | VARCHAR(50) |
| quantidade | DECIMAL(10,2) |
| preco_por_metro | DECIMAL(10,2) |
| estoque_minimo | DECIMAL(10,2) |

## 6. Criando uma chave de API do Google Gemini

1. Acesse https://aistudio.google.com/app/apikey e entre com sua conta Google.
2. Clique em **Create API key** (Criar chave de API) e escolha/crie um projeto.
3. Copie a chave gerada. **Trate-a como uma senha: não publique, não envie em prints nem em commits.**

## 7. Configurando a variável `GEMINI_API_KEY`

### Opção A — arquivo `.env` (mais simples)

Na raiz do projeto, copie o modelo e edite:

```bash
# Linux / macOS / Git Bash
cp .env.example .env

# Windows (PowerShell ou CMD)
copy .env.example .env
```

Abra o `.env` e troque `sua_chave_aqui` pela sua chave real (e `sua_senha_aqui` pela senha do MySQL):

```
GEMINI_API_KEY=sua_chave_aqui
DB_USERNAME=root
DB_PASSWORD=sua_senha_aqui
```

O `.env` está no `.gitignore` e **nunca vai para o GitHub**. A aplicação o lê automaticamente ao iniciar (a partir da pasta raiz do projeto).

### Opção B — variável de ambiente do sistema

```powershell
# Windows PowerShell (vale só para este terminal)
$env:GEMINI_API_KEY="sua_chave_aqui"
```
```bash
# Linux / macOS
export GEMINI_API_KEY="sua_chave_aqui"
```
No IntelliJ: *Run > Edit Configurations > Environment variables* → `GEMINI_API_KEY=sua_chave_aqui`.

### Modelo do Gemini (opcional)

O padrão é `gemini-3.5-flash`. Para trocar, defina `GEMINI_MODEL` (por exemplo `gemini-2.5-flash` ou `gemini-3.1-flash-lite`) no `.env`.

## 8. Executando o projeto

```bash
# Linux / macOS / Git Bash
./mvnw spring-boot:run

# Windows (PowerShell ou CMD)
mvnw.cmd spring-boot:run
```

Também é possível abrir o projeto no IntelliJ/Eclipse/VS Code e executar a classe `TecnoTecidoApplication`.

Para rodar os testes automatizados:

```bash
./mvnw test
```

## 9. Acessando a aplicação

http://localhost:8080

## 10. Exemplos de perguntas para o assistente de IA

- Quais tecidos estão com estoque baixo?
- Quantos metros de algodão temos disponíveis?
- Qual tecido possui a maior quantidade em estoque?
- Quais tecidos precisam ser reabastecidos?
- Qual é o valor total aproximado do nosso estoque?
- Faça um resumo da situação atual do estoque.

## 11. Como a IA funciona neste projeto

1. O usuário escreve a pergunta na página **Assistente IA**.
2. O navegador envia a pergunta ao `AiController`.
3. O `AiController` chama o `AiService` (nenhuma chamada à API fica no controller).
4. O `AiService` usa o `TecidoService` → `TecidoRepository` para ler o estoque no MySQL e monta um contexto (totais, valor do estoque, lista de tecidos, estoque baixo).
5. O `ChatClient` do Spring AI envia o contexto + pergunta ao Gemini. As instruções do sistema (`AiConfig`) proíbem inventar quantidades, preços ou produtos.
6. A resposta volta ao navegador e é exibida no chat.

## 12. Estrutura do projeto

```
src/main/java/com/tecnotecido/
├── TecnoTecidoApplication.java
├── config/       AiConfig (ChatClient), DataLoader (dados de exemplo)
├── controller/   DashboardController, TecidoController, AiController
├── exception/    exceções e GlobalExceptionHandler
├── model/        Tecido
├── repository/   TecidoRepository
└── service/      TecidoService, AiService
src/main/resources/
├── templates/    dashboard, tecidos, cadastrar-tecido, editar-tecido, assistente, error
├── static/css/   style.css
└── application.properties
```

## 13. Roteiro de teste manual

1. Abra o Dashboard: os números devem bater com a tabela do estoque.
2. Cadastre um tecido válido; depois tente cadastrar com nome vazio e quantidade negativa (deve mostrar erros).
3. Edite o tecido e confirme que a lista mudou. Exclua-o (aparece uma confirmação).
4. Deixe a quantidade de um tecido igual ou abaixo do mínimo: a linha fica destacada como **Estoque baixo**.
5. No Assistente IA, faça pelo menos uma pergunta e confira se a resposta bate com os dados do banco.
6. Envie uma pergunta vazia (deve avisar). Remova a chave do `.env` e reinicie (deve avisar que a chave não está configurada).

## 14. Problemas comuns

| Sintoma | Solução |
|---|---|
| `Access denied for user 'root'` | Informe `DB_USERNAME` e `DB_PASSWORD` no `.env`. |
| `Communications link failure` ao iniciar | O MySQL não está rodando ou a porta não é 3306. |
| Assistente diz que a chave não foi configurada | Confira o `.env` (na raiz do projeto) ou a variável de ambiente e reinicie a aplicação. |
| Assistente diz que a IA está indisponível | Verifique internet, validade da chave e o modelo (`GEMINI_MODEL`). Veja o log no terminal para o motivo exato (por exemplo, limite de uso excedido ou modelo inexistente). |
| `mvnw: Permission denied` (Linux/macOS) | `chmod +x mvnw` |

## 15. Segurança

- A chave do Gemini **nunca** é escrita no código. Ela vem de `GEMINI_API_KEY` (variável de ambiente ou `.env`).
- `.env` está no `.gitignore`; apenas `.env.example` (sem chave real) é versionado.
- Se uma chave vazar, apague-a no Google AI Studio e gere outra.
