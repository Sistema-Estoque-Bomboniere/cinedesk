# 🎬 CineDesk

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Interface-Swing-5382A1)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
![Status](https://img.shields.io/badge/status-concluído-2E7D32)

Sistema desktop para **cadastro de clientes** e **controle de estoque** da bomboniere de um cinema.

Projeto acadêmico do curso técnico em **Desenvolvimento de Sistemas** da **Etec Uirapuru**, desenvolvido pela **Equipe 03** em 2026.

<p align="center">
  <img src="docs/imagens/inicio.png" alt="Tela inicial do CineDesk" width="850">
</p>

---

## Sumário

- [Sobre o projeto](#sobre-o-projeto)
- [Funcionalidades](#funcionalidades)
- [Telas](#telas)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Banco de dados](#banco-de-dados)
- [Como executar](#como-executar)
- [Estrutura de pastas](#estrutura-de-pastas)
- [Segurança e dados pessoais](#segurança-e-dados-pessoais)
- [Organização da equipe](#organização-da-equipe)
- [Equipe](#equipe)

---

## Sobre o projeto

A bomboniere de um cinema precisa saber, a qualquer momento, quais produtos tem em estoque, quais estão acabando e quem são os seus clientes. Sem um sistema, esses controles ficam em planilhas ou papel, com cadastros duplicados e estoque que não bate com a realidade.

O **CineDesk** resolve isso com:

- um cadastro único de **produtos** e **clientes**, sem duplicidade de nome, CPF ou e-mail;
- o registro de cada **entrada de estoque**, com data, hora e funcionário responsável;
- um **painel inicial** que mostra a situação do estoque assim que o sistema abre;
- **relatórios em PDF** para apoiar a tomada de decisão.

> O sistema controla apenas as **entradas** de estoque. A saída de produtos (vendas) está fora do escopo do projeto.

---

## Funcionalidades

### 🔐 Acesso
- **Primeiro acesso:** quando o banco ainda não tem funcionários, o sistema abre a tela de cadastro do administrador.
- **Login** com usuário e senha. A senha nunca é salva em texto puro (veja [Segurança](#segurança-e-dados-pessoais)).
- **Sair** pelo menu lateral ou pelo menu *Sistema*, com confirmação.

### 🏠 Início
- Cards com os números do sistema, atualizados sempre que se volta ao Início:
  - **Total de Produtos** ativos;
  - **Estoque Baixo**: produtos com quantidade abaixo do estoque mínimo;
  - **Entradas Recentes**: entradas de estoque dos últimos 7 dias;
  - **Total de Clientes** ativos.
- Tabela com os produtos em estoque e a situação de cada um (**Normal** ou **Crítico**).
- Pesquisa por texto e filtro por situação (*Todos*, *Normal*, *Crítico*).

### 🍿 Produtos
- Cadastrar, editar, excluir e pesquisar produtos.
- Categorias **Alimento**, **Bebida** e **Doce**.
- Preço de venda, quantidade inicial e estoque mínimo.
- Não permite dois produtos com o mesmo nome.
- Um produto que já tem entradas de estoque não pode ser excluído, para preservar o histórico.

### 👥 Clientes
- Cadastrar, editar, excluir e pesquisar clientes.
- **CPF** validado pelos dígitos verificadores.
- **Telefone** com DDD (10 ou 11 dígitos) e **e-mail** com formato válido.
- Não permite dois clientes com o mesmo CPF ou e-mail.

### 📦 Estoque
- Registrar entradas de produtos, com observação opcional.
- Cada entrada guarda a data, a hora e o funcionário logado.
- A quantidade do produto é atualizada **na mesma transação** que a entrada: ou grava as duas coisas, ou não grava nenhuma.
- Editar ou excluir uma entrada corrige o estoque automaticamente. O sistema não permite que essas correções deixem um produto com estoque negativo.

### 📄 Relatórios em PDF
| Relatório | Conteúdo |
|-----------|----------|
| **Estoque** | Produtos ativos com quantidade, estoque mínimo, valor em estoque e situação. Traz no rodapé o total de produtos abaixo do mínimo e o valor total do estoque. |
| **Produtos** | Todos os produtos, com categoria, preço, quantidade e status. |
| **Clientes** | Todos os clientes, com CPF e telefone formatados, e-mail e status. |

Todo relatório traz a data, a hora e o nome de quem o gerou. Depois de salvar, o sistema oferece abrir o arquivo.

### 🧭 Barra de menus
| Menu | Itens |
|------|-------|
| **Sistema** | Versão do sistema · Sair |
| **Cadastros** | Produtos · Clientes |
| **Estoque** | Movimentações |
| **Relatórios** | Relatório de Estoque · de Produtos · de Clientes |
| **Ajuda** | Como usar o CineDesk |

---

## Telas

> As imagens usam apenas dados fictícios.

| Login | Início |
|:-----:|:------:|
| <img src="docs/imagens/login.png" alt="Tela de login" width="400"> | <img src="docs/imagens/inicio.png" alt="Tela inicial" width="400"> |
| **Produtos** | **Clientes** |
| <img src="docs/imagens/produtos.png" alt="Tela de produtos" width="400"> | <img src="docs/imagens/clientes.png" alt="Tela de clientes" width="400"> |
| **Estoque** | **Relatório de Estoque (PDF)** |
| <img src="docs/imagens/estoque.png" alt="Tela de estoque" width="400"> | <img src="docs/imagens/relatorio-estoque.png" alt="Relatório de estoque em PDF" width="400"> |

---

## Tecnologias

| Tecnologia | Uso |
|------------|-----|
| **Java 17** | Linguagem do sistema |
| **Swing** | Interface gráfica desktop |
| **MySQL 8** | Banco de dados |
| **JDBC** + MySQL Connector/J 8.4 | Acesso ao banco |
| **OpenPDF 2.0** | Geração dos relatórios em PDF |
| **Maven** | Build e dependências |

---

## Arquitetura

O projeto segue uma **arquitetura em três camadas** com o padrão **DAO**:

```
┌──────────────────────────────┐
│  view      (Apresentação)    │  Telas Swing: recebem as ações do usuário
└──────────────┬───────────────┘
               ▼
┌──────────────────────────────┐
│  service   (Negócio)         │  Validações e regras de negócio
└──────────────┬───────────────┘
               ▼
┌──────────────────────────────┐
│  dao       (Persistência)    │  SQL via JDBC
└──────────────┬───────────────┘
               ▼
          🗄️ MySQL
```

Pacotes de apoio:

- **`model`**: entidades do sistema (`Produto`, `Cliente`, `Funcionario`, `MovimentacaoEstoque`...).
- **`exception`**:
  - `NegocioException` para regras de negócio violadas, mostrada ao usuário como aviso;
  - `PersistenciaException` para falhas de acesso ao banco.
- **`util`**:
  - conexão com o banco;
  - validação de CPF, telefone e e-mail;
  - formatação de moeda, CPF e telefone;
  - hash de senha;
  - sessão do funcionário logado.

---

## Banco de dados

O script [`database/cinedesk.sql`](database/cinedesk.sql) cria o banco `cinedesk` com as tabelas:

| Tabela | Descrição |
|--------|-----------|
| `funcionario` | Usuários do sistema (login e hash da senha) |
| `categoria_produto` | Categorias fixas: Alimento, Bebida e Doce |
| `produto` | Produtos da bomboniere, com quantidade em estoque e estoque mínimo |
| `cliente` | Clientes, com CPF e e-mail únicos |
| `movimentacao_estoque` | Histórico das entradas: produto, funcionário, quantidade e data/hora |

---

## Como executar

### Pré-requisitos
- [JDK 17](https://adoptium.net/) ou superior
- [MySQL 8](https://dev.mysql.com/downloads/mysql/)
- [Maven](https://maven.apache.org/), ou uma IDE com Maven integrado (IntelliJ IDEA, NetBeans, Eclipse)

### 1. Clonar o repositório
```bash
git clone https://github.com/Sistema-Estoque-Bomboniere/cinedesk.git
cd cinedesk
```

### 2. Criar o banco de dados
```bash
mysql -u root -p < database/cinedesk.sql
```
> ⚠️ O script **apaga** um banco `cinedesk` que já exista antes de criá-lo de novo.

### 3. Configurar a conexão
Faça uma cópia de `src/main/resources/db.properties.example` com o nome `db.properties`, na mesma pasta, e coloque a senha do seu MySQL:

```properties
db.url=jdbc:mysql://localhost:3306/cinedesk?serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true&useSSL=false
db.usuario=root
db.senha=SUA_SENHA_AQUI
```
> O `db.properties` está no `.gitignore`, então a sua senha nunca vai para o repositório.

### 4. Executar
Pela IDE, rode a classe **`br.com.cinedesk.Main`**.

Pelo terminal:
```bash
mvn compile exec:java
```

### 5. Primeiro acesso
Na primeira execução, o sistema pede o cadastro do **administrador**: nome, usuário e senha com pelo menos 4 caracteres. Depois disso, a tela de login passa a abrir normalmente.

---

## Estrutura de pastas

```
cinedesk/
├── database/
│   └── cinedesk.sql            # criação do banco e das tabelas
├── docs/
│   ├── imagens/                # capturas de tela usadas neste README
│   └── Equipe_03_documentacao.pdf
├── src/main/
│   ├── java/br/com/cinedesk/
│   │   ├── Main.java           # ponto de entrada
│   │   ├── dao/                # persistência (JDBC)
│   │   ├── exception/          # exceções do sistema
│   │   ├── model/              # entidades
│   │   ├── service/            # regras de negócio e relatórios
│   │   ├── util/               # conexão, validação, formatação, senha e sessão
│   │   └── view/               # telas Swing
│   └── resources/
│       └── db.properties.example
└── pom.xml
```

---

## Segurança e dados pessoais

- **Senhas com hash:**
  - as senhas são protegidas com **PBKDF2-HmacSHA256**, com 210.000 iterações e um *salt* aleatório para cada senha;
  - o banco guarda apenas o hash, nunca a senha;
  - a verificação no login usa comparação em tempo constante.
- **Mensagem de login genérica:** a tela de login mostra a mesma mensagem para usuário inexistente e para senha errada, o que dificulta descobrir logins válidos.
- **Credenciais fora do código:** os dados de conexão ficam em `db.properties`, que não é versionado.
- **Consultas parametrizadas:** todo SQL usa `PreparedStatement`, o que evita *SQL injection*.
- **Dados mínimos de clientes:** o sistema guarda só o necessário (nome, CPF, e-mail e telefone), alinhado ao princípio de minimização da LGPD.

---

## Organização da equipe

- **Metodologia:** Scrumban, com backlog no Notion
- **Comunicação:** Microsoft Teams
- **Versionamento:**
  - Git e GitHub;
  - uma branch por funcionalidade;
  - Pull Requests revisados antes do merge;
  - mensagens no padrão [Conventional Commits](https://www.conventionalcommits.org/).
- **Documentação:** [`docs/Equipe_03_documentacao.pdf`](docs/Equipe_03_documentacao.pdf)

---

## Equipe

| Nome                        | GitHub |
|-----------------------------|--------|
| Anderson Melo do Nascimento | [@andynnnfw](https://github.com/andynnnfw) |
| Luiz Quadros                | [@luizgquadros](https://github.com/luizgquadros) |
| Matheus dos Santos          | [@matthew200809](https://github.com/matthew200809) |
| Fabricio Nunes              | [@DevFcodes](https://github.com/DevFcodes) |
| Arthur Augusto              | [@AS-Santana](https://github.com/AS-Santana) |

---

<p align="center">Equipe 03 · Etec Uirapuru · 2026</p>
