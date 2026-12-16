# MySQL pelo console

Pré-requisito: MySQL Community Server 8.4 em execução em `127.0.0.1:3306`. Não é necessário Workbench.

## Preparar os bancos

Conecte como administrador:

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p
```

Execute os comandos abaixo no cliente MySQL. Se você já criou o usuário, mantenha a senha existente e pule o CREATE USER.

```sql
CREATE DATABASE IF NOT EXISTS commerce_jdbc;
CREATE DATABASE IF NOT EXISTS commerce_jpa;
CREATE USER IF NOT EXISTS 'commerce'@'127.0.0.1' IDENTIFIED BY 'ESCOLHA_SUA_SENHA';
GRANT SELECT, INSERT, UPDATE, DELETE ON commerce_jdbc.* TO 'commerce'@'127.0.0.1';
GRANT ALL PRIVILEGES ON commerce_jpa.* TO 'commerce'@'127.0.0.1';
USE commerce_jdbc;
CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    perfil VARCHAR(20) NOT NULL,
    CONSTRAINT uk_usuarios_email UNIQUE (email),
    CONSTRAINT ck_usuarios_perfil CHECK (perfil IN ('CLIENTE', 'ADMINISTRADOR'))
);
```

Não crie manualmente a tabela em `commerce_jpa`: o Hibernate irá criá-la. Na branch JDBC o arquivo `src/main/resources/schema.sql` também contém o DDL para execução manual.

## Configurar a aplicação

As URLs e o usuário `commerce` já estão definidos em `application.properties`. Defina a variável `COMMERCE_DB_PASSWORD` na configuração de execução do IntelliJ (**Run > Edit Configurations > Environment variables**). A variável tem prioridade sobre a propriedade de senha, que permanece vazia no Git. Não salve senhas em configurações compartilhadas.

No terminal PowerShell, para executar via Maven, você pode definir a variável apenas na sessão:

```powershell
$cred = Read-Host 'Senha do usuario commerce' -AsSecureString
$env:COMMERCE_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $cred).Password
mvn compile exec:java
```

## Consultar dados

```powershell
mysql -h 127.0.0.1 -P 3306 -u commerce -p
```

```sql
SELECT * FROM commerce_jdbc.usuarios ORDER BY id;
SELECT * FROM commerce_jpa.usuarios ORDER BY id;
```

A segunda consulta somente funciona após a primeira execução da branch JPA. O servidor aceita conexões simultâneas do Java e do terminal. Os dados permanecem quando o programa Java é encerrado.

## Testes de integração (opcional)

Os testes usam bancos exclusivos e removem registros de teste entre cenários. Nunca utilize esses bancos para dados reais. Como administrador, prepare:

```sql
CREATE DATABASE IF NOT EXISTS commerce_jdbc_test;
CREATE DATABASE IF NOT EXISTS commerce_jpa_test;
CREATE USER IF NOT EXISTS 'commerce_test'@'127.0.0.1' IDENTIFIED BY 'ESCOLHA_SUA_SENHA_DE_TESTE';
GRANT ALL PRIVILEGES ON commerce_jdbc_test.* TO 'commerce_test'@'127.0.0.1';
GRANT ALL PRIVILEGES ON commerce_jpa_test.* TO 'commerce_test'@'127.0.0.1';
USE commerce_jdbc_test;
CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    perfil VARCHAR(20) NOT NULL,
    CONSTRAINT uk_usuarios_email UNIQUE (email),
    CONSTRAINT ck_usuarios_perfil CHECK (perfil IN ('CLIENTE', 'ADMINISTRADOR'))
);
```

Defina `COMMERCE_TEST_PASSWORD` com a senha do usuário `commerce_test` na sessão ou configuração Maven. Execute `mvn test` ou `mvn -Pdesafio test`. O Hibernate cria a tabela JPA de teste automaticamente. Não há operação de limpeza nos bancos da aplicação.
