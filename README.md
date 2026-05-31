# Agenda Telefônica

Aplicação desktop de gerenciamento de contatos telefônicos desenvolvida em Java, este projeto faz parte do Projeto Integrador II-A do curso de Análise e Desenvolvimento de Sistemas
da Pontifícia Universidade Católica de Goiás (PUC Goiás).

<img width="1920" height="1080" alt="Demonstração" src="https://github.com/user-attachments/assets/2ab7d975-c710-4aa3-95db-ac1fcbe5e8ea" />

---

## Sobre o projeto

A aplicação permite cadastrar, consultar, editar e excluir contatos telefônicos,
adotando o padrão CRUD (Create, Read, Update e Delete) com persistência de dados
em banco de dados relacional MySQL. A interface gráfica foi desenvolvida com a
biblioteca Swing nativa do Java.

### Funcionalidades

- Cadastro de contatos com nome, telefone e e-mail
- Listagem de todos os contatos em ordem alfabética
- Busca em tempo real pelo nome do contato
- Edição de contatos existentes
- Exclusão de contatos
- Máscara automática de telefone (emergência, 0800, fixo e celular)
- Validação de e-mail, telefone duplicado e campos obrigatórios

---

## Arquitetura do projeto
```
src/
├── database/
│   └── ConexaoDB.java        # Conexão JDBC com o MySQL
├── model/
│   └── Contato.java          # Representação dos dados de um contato
├── repository/
│   └── AgendaTelefonica.java # Operações CRUD no banco de dados
└── view/
├── AgendaTeste.java       # Janela principal e modais da interface
└── Estilos.java           # Cores, fontes e componentes visuais
```
---

## Tecnologias utilizadas

- **Linguagem:** Java 
- **Interface Gráfica:** Java Swing / Java 2D
- **Banco de Dados:** MySQL 8.0
- **Conector BD:** Driver JDBC (`mysql-connector-j-9.7.0`)
- **IDE:** IntelliJ IDEA

---

## Como executar o projeto

Siga os passos abaixo para configurar e rodar a aplicação na sua máquina local:

### Pré-requisitos

- Java JDK 17 ou superior instalado
- MySQL 8.0 ou superior instalado e em execução
- Uma IDE de sua preferência (**IntelliJ IDEA (Recomendada)**, **Eclipse** ou **VS Code** (com o *Extension Pack for Java* instalado)).

### 1.  **Clone o repositório** (ou baixe os arquivos):

```bash
git clone https://github.com/Felipe-Sant-ana/agenda-telefonica-java.git
```

Ou baixe o ZIP clicando em **Code → Download ZIP** e extraia a pasta.

### 2. Configurar o banco de dados

O projeto inclui o arquivo `dump_agenda.sql` na raiz do repositório, que cria
o banco de dados, a tabela e insere os contatos de exemplo automaticamente.

**Importando pelo MySQL Workbench:**

1. Abra o MySQL Workbench e conecte ao seu servidor local
2. No menu superior acesse **Server → Data Import**
3. Selecione a opção **Import from Self-Contained File**
4. Localize e selecione o arquivo `dump_agenda.sql`
5. Troque para aba **Import Progress** e clique em **Start Import**

Caso prefira executar os comandos manualmente, abra uma nova aba de query
no Workbench, copie e cole o comando abaixo, por fim rode:

```sql
CREATE DATABASE IF NOT EXISTS agenda_telefonica
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE agenda_telefonica;

CREATE TABLE IF NOT EXISTS contatos (
    id       INT          NOT NULL AUTO_INCREMENT,
    nome     VARCHAR(150) NOT NULL,
    telefone VARCHAR(20)  NOT NULL,
    email    VARCHAR(150),
    PRIMARY KEY (id)
);

INSERT INTO contatos (nome, telefone, email) VALUES
  ('Ana Oliveira',   '(11) 97777-3333', 'ana@email.com'),
  ('Carlos Pereira', '(21) 96666-4444', 'carlos@email.com'),
  ('João Souza',     '(62) 98888-2222', 'joao@email.com'),
  ('Maria Silva',    '(62) 99999-1111', 'maria@email.com');
```

### 3. Configuração do Driver JDBC na IDE

O arquivo `.jar` do conector MySQL já está incluído na pasta `lib` do projeto,
não sendo necessário baixá-lo separadamente. O processo de registro do driver
varia conforme a IDE utilizada, abaixo está o passo a passo para as principais (clique na qual deseja ver):

<details>
<summary><strong>IntelliJ IDEA (recomendada)</strong></summary>

1. No painel lateral, localize a pasta `lib` e expanda-a
2. Clique com o **botão direito** sobre o arquivo `mysql-connector-j-9.7.0.jar`
3. Selecione **Add as Library...**
4. Clique em **OK** na janela que aparecer

</details>

<details>
<summary><strong>Eclipse</strong></summary>

1. Clique com o **botão direito** sobre o projeto no painel **Package Explorer**
2. Acesse **Build Path → Configure Build Path**
3. Na aba **Libraries**, clique em **Add External JARs...**
4. Localize e selecione o arquivo `mysql-connector-j-9.7.0.jar` dentro da pasta `lib`
5. Clique em **Apply and Close**

</details>

<details>
<summary><strong>VS Code</strong></summary>

1. No menu lateral esquerdo, expanda a aba **JAVA PROJECTS**
2. Expanda o nome do projeto e localize a seção **Referenced Libraries**
3. Clique no ícone **+** e selecione o arquivo `mysql-connector-j-9.7.0.jar`
   dentro da pasta `lib` do projeto

</details>

### 4. Configurar a conexão com o banco de dados

Abra o arquivo `src/database/ConexaoDB.java`. Localize o bloco de constantes
no início da classe:

```java
private static final String URL     = "jdbc:mysql://localhost:3306/agenda_telefonica";
private static final String USUARIO = "root";
private static final String SENHA   = "sua_senha_aqui";
```

Ajuste os três valores conforme o seu ambiente MySQL:

- **URL:** contém três informações separadas:
  - `localhost` → endereço do servidor MySQL. Mantenha `localhost` se for esse,caso não, altere pelo configurado.
  - `3306` → porta padrão do MySQL. Altere somente se tiver configurado
    uma porta diferente durante a instalação
  - `agenda_telefonica` → nome do banco de dados. Mantenha como está,
    pois o script SQL já cria o banco com esse nome

- **USUARIO:** o nome de usuário do seu MySQL. Em instalações padrão
  é `root`, mas altere se tiver criado um usuário diferente

- **SENHA:** a senha que você definiu para o usuário do MySQL durante
  a instalação. Caso não tenha definido senha, deixe as aspas vazias: `""`

### 5. Executar a aplicação

1. Navegue pelo painel de arquivos até o pacote `src/view/` e abra o arquivo **`AgendaTeste.java`**.
2. Com a classe aberta, basta clicar no botão **Run** (Executar) que aparece na própria IDE.

Realizado todos esses passos corretamente, a interface principal da aplicação irá aparecer em sua tela. 

---
## Erros comuns e soluções

Caso encontre algum problema ao executar a aplicação, verifique as situações abaixo:


<details>
<summary><strong> "Access denied for user 'root'@'localhost'"</strong></summary>

Erro de autenticação com o banco de dados. Verifique:

- Se a senha definida em `ConexaoDB.java` é a mesma utilizada na instalação do MySQL
- Se o usuário digitado está correto (padrão: `root`)
- Se o MySQL está em execução — abra o **Gerenciador de Tarefas → Serviços** e
  verifique se o serviço `MySQL80` está com status **Em execução**

</details>


<details>
<summary><strong> "Communications link failure" ou "Could not connect to server"</strong></summary>

A aplicação não conseguiu se comunicar com o banco. Verifique:

- Se o MySQL está instalado e em execução na máquina
- Se a porta definida na URL é `3306` (padrão do MySQL)
- Se o nome do banco na URL está escrito corretamente: `agenda_telefonica`

</details>


<details>
<summary><strong> "No suitable driver found"</strong></summary>

O driver JDBC não foi reconhecido pela IDE. Verifique:

- Se o arquivo `mysql-connector-j-9.7.0.jar` foi adicionado corretamente
  como biblioteca do projeto (consulte o passo 3)
- No IntelliJ: confirme se o conector aparece em **External Libraries**
  no painel lateral

</details>


<details>
<summary><strong> "Table 'agenda_telefonica.contatos' doesn't exist"</strong></summary>

O banco de dados foi criado mas a tabela não. Verifique:

- Se o import do `dump_agenda.sql` foi concluído com sucesso
- Caso a importação tenha falhado, execute os comandos SQL manualmente
  conforme descrito no passo 2

</details>


<details>
<summary><strong> A janela da aplicação abre mas a tabela aparece vazia</strong></summary>

A conexão funcionou mas nenhum contato foi carregado. Verifique:

- Se o import do `dump_agenda.sql` foi realizado corretamente
- No MySQL Workbench, rode o comando abaixo para confirmar se os dados estão no banco:

```sql
USE agenda_telefonica;
SELECT * FROM contatos;
```

Se a consulta retornar vazio, execute novamente os comandos `INSERT` do passo 2.

</details>

---
## Autoria

**Aluno:** Felipe Oliveira Sant'Ana  
**Curso:** Análise e Desenvolvimento de Sistemas  
**Instituição:** Pontifícia Universidade Católica de Goiás (PUC Goiás)  
**Disciplina:** Projeto Integrador II-A  
**Professor Orientador:** Jose Ricardo Cosme Lérias Ribeiro
