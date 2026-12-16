# MySQL pelo console

Pré-requisito: MySQL Community Server 8.4 em execução em `127.0.0.1:3306`. Não é necessário Workbench.

## Preparar o banco compartilhado

Conecte como administrador:

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p
```

No cliente MySQL, execute:

```sql
CREATE DATABASE IF NOT EXISTS commerce;
USE commerce;

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    perfil VARCHAR(20) NOT NULL,
    CONSTRAINT uk_usuarios_email UNIQUE (email),
    CONSTRAINT ck_usuarios_perfil CHECK (perfil IN ('CLIENTE', 'ADMINISTRADOR'))
);
```

O mesmo script está em src/main/resources/schema.sql na branch JDBC.

Se o usuário commerce ainda não existir, crie-o com uma senha local exclusiva:

```sql
CREATE USER IF NOT EXISTS 'commerce'@'127.0.0.1'
IDENTIFIED BY 'ESCOLHA_SUA_SENHA';
GRANT SELECT, INSERT, UPDATE, DELETE ON commerce.*
TO 'commerce'@'127.0.0.1';
```

Caso o usuário já exista, mantenha a senha existente e execute somente o GRANT. Nenhum banco anterior precisa ser excluído. A aplicação usa a tabela existente; o Hibernate valida o schema sem recriá-lo.

## Configurar a aplicação

Na branch JDBC, preencha o atributo senha em src/main/java/br/com/commerce/config/DatabaseConfig.java.

Na branch JPA, preencha o valor da propriedade jakarta.persistence.jdbc.password em src/main/resources/META-INF/persistence.xml (escape caracteres especiais de XML, se necessário).

O usuário e a URL já estão configurados. A senha permanece vazia no Git. Não faça commit da senha, não a exiba na gravação e restaure o valor vazio antes de trocar de branch. Execute clean e compile no Maven após a troca de branch.

## Consultar dados

```powershell
mysql -h 127.0.0.1 -P 3306 -u commerce -p commerce
```

```sql
SELECT * FROM usuarios ORDER BY id;
```

O servidor aceita conexões simultâneas do Java e do terminal. Os registros permanecem quando o programa Java é encerrado e podem ser lidos pelas duas implementações.
