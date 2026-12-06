# Duas Rodas Racing — Sistema de Ordens de Serviço

<img width="640" height="640" alt="948fcdf9-c350-4a4c-b8fb-0af49961f664" src="https://github.com/user-attachments/assets/9161a24c-bca9-4cb5-9f2b-370dd8c9d47e" />

Sistema desktop (Java Swing + MySQL) para controle de ordens de serviço de uma oficina de motos.
Projeto acadêmico em grupo — Unirios.

## Funcionalidades

- Login com perfis **ADMIN** e **FUNCIONÁRIO**
- Cadastro de clientes e motos
- Abertura e acompanhamento de ordens de serviço (peças e mão de obra)
- Histórico de ordens de serviço
- Relatórios

## Tecnologias

- Java 17+
- Java Swing (interface)
- MySQL 5.7 / 8.x
- JDBC (`mysql-connector-j-8.3.0`)
- Arquitetura em camadas: `model`, `dao`, `controller`, `view`, `util`

## Como rodar (Windows)

**Requisitos:** Java 17 ou superior (JDK, se precisar compilar) e um MySQL instalado
(MySQL 5.7/8.x, XAMPP, Laragon, WAMP...).

1. Baixe/clone o repositório.
2. Dê dois cliques em **`executar_sistema.bat`**. Ele:
   - procura o MySQL e inicia o servidor na porta 3306;
   - cria o banco `oficina_motos` (tabelas + dados de teste) na primeira execução;
   - compila o sistema, se necessário, e abre a tela de login.

**Logins de teste**

| Usuário       | Senha      | Perfil      |
|---------------|------------|-------------|
| `admin`       | `admin123` | ADMIN       |
| `funcionario` | `func123`  | FUNCIONÁRIO |

### Usando o `OficinaMotos.jar`

O `.jar` contém só o sistema e o driver JDBC — **ele não liga o MySQL**.
Antes de abrir o `.jar`, deixe o banco rodando:

1. Dê dois cliques em `database\iniciar_mysql.bat` e **mantenha a janela aberta**.
2. Abra o `OficinaMotos.jar`.

Se aparecer *"Communications link failure"*, o MySQL não está rodando na porta 3306.

### O MySQL está em outra pasta?

Crie o arquivo `database\mysql_path.txt` com **uma linha** contendo a pasta do MySQL
(a que tem a subpasta `bin`), por exemplo:

```
C:\Program Files\MySQL\MySQL Server 8.0
```

### O MySQL do seu computador tem senha no `root`?

Ajuste `USUARIO`/`SENHA` em `src/main/java/br/com/oficina/util/ConnectionFactory.java`
e gere o sistema de novo (apague a pasta `target` ou rode `gerar_jar.bat`).

## Gerar o `.jar`

Rode `gerar_jar.bat` (precisa do JDK 17+). Ele gera `OficinaMotos.jar` na raiz do projeto.
Também é possível usar Maven: `mvn package` (gera o jar em `target/`).

## Estrutura

```
src/main/java/br/com/oficina/
  model/       entidades (Cliente, Moto, OrdemServico, ItemOS, Usuario)
  dao/         acesso ao banco (JDBC)
  controller/  regras de negócio
  view/        telas Swing (LoginView, MenuPrincipalView, ...)
  util/        conexão, tema visual, ícones
src/main/resources/   imagens e fontes
database/
  01_schema.sql, 02_seed.sql, 03_consultas.sql   criação, dados de teste e consultas
  *.bat                                          scripts para iniciar o MySQL local
executar_sistema.bat   inicia tudo (MySQL + banco + sistema)
gerar_jar.bat          gera o OficinaMotos.jar
```

## Observações

- A pasta `database/data` (dados do MySQL local) **não** vai para o repositório; cada máquina cria a sua.
- As senhas de teste acima são apenas para demonstração acadêmica.
- A porta 3306 não pode estar ocupada por outro programa que não seja o MySQL.
