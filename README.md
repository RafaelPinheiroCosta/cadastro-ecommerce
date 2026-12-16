# Cadastro E-commerce

Projeto prático da disciplina de Domain-Driven Design (DDD) com Java 21, Maven e Swing. O cadastro de usuários é o primeiro passo para a evolução de um e-commerce. Aplicamos orientação a objetos, encapsulamento, interfaces, coleções, exceções e persistência. A arquitetura será aprofundada progressivamente.

| Branch | Conteúdo |
| --- | --- |
| `main` | CRUD completo em memória com ArrayList. |
| `feature/identity-jdbc` | Cadastro e listagem com JDBC e MySQL. |
| `feature/identity-jpa` | Cadastro e listagem com Hibernate via JPA e MySQL. |

As branches relacionais são independentes e utilizam a mesma tabela `commerce.usuarios`. A interface gráfica, as validações e o contrato de armazenamento são preservados.

## Executar

Abra o `pom.xml` no IntelliJ com JDK 21 e Maven Bundled. Execute `br.com.commerce.Main`. Encerre a aplicação antes de trocar de branch e recarregue o Maven (clean, compile).

Na main não é necessário configurar o MySQL. Nas branches relacionais, prepare o banco conforme o [guia MySQL](docs/mysql.md). Preencha a senha localmente em DatabaseConfig.java (JDBC) ou persistence.xml (JPA). Nunca publique a senha nem a exiba na gravação.

## Desafio

Implemente `atualizar` e `excluir` na branch escolhida. Preserve o ID na edição, impeça e-mails duplicados, retorne false para IDs inexistentes e mantenha as validações e a confirmação de exclusão.

## Validação funcional

1. Cadastre um usuário e confira a listagem.
2. Tente cadastrar nome e e-mail inválidos e e-mail duplicado.
3. Na main, edite e exclua registros, verificando também o cancelamento.
4. Na main, reinicie a aplicação e observe a perda dos dados.
5. No JDBC, consulte os registros pelo console MySQL e reinicie a aplicação.
6. Troque para JPA e confirme a recuperação dos mesmos registros. Cadastre outro usuário e confira o SQL gerado e o resultado no console.
7. Nas branches relacionais, conclua o desafio para habilitar atualização e exclusão.
