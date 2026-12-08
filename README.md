# InvenTI

Sistema web para controlar os ativos de TI de uma empresa. A ideia é ter num só lugar o cadastro dos equipamentos (notebooks, impressoras, switches, monitores e por aí vai), saber em que setor cada um está e em que situação, e deixar os funcionários pedirem equipamentos pelo próprio sistema, sem depender de e-mail ou mensagem avulsa para a TI.

O projeto foi feito em etapas, e o histórico de cada uma está mais abaixo.

## O que o sistema faz

Existem dois perfis de acesso.

**Administrador (equipe de TI)**

- Vê um painel inicial com o total de equipamentos e de usuários, quantos estão em manutenção ou inativos, gráficos por tipo e por setor e os últimos cadastros.
- Cadastra equipamentos (código de patrimônio, tipo, setor, marca, modelo e status) e usuários do sistema.
- Consulta a lista de equipamentos, com busca por nome.
- Edita usuários, muda perfil e senha, e inativa ou reativa em vez de excluir, para não perder o histórico das solicitações.
- Acompanha as solicitações, filtra por status e atualiza o andamento: pendente, aprovado, em atendimento, concluído ou recusado.

**Solicitante (demais funcionários)**

- Abre uma solicitação informando o tipo de equipamento, o setor, a urgência e uma justificativa de até 500 caracteres.
- Acompanha o andamento dos próprios pedidos.

Quem não está logado cai na tela de login, e o solicitante não enxerga as telas administrativas.

## Tecnologias

- Java 21
- Spring Boot 4.1 (Web MVC e Data JPA)
- Thymeleaf, HTML e CSS
- MySQL
- Maven (o wrapper `mvnw` já vem no projeto)

As senhas são guardadas com PBKDF2 e salt (classe `SenhaUtil`), nunca em texto puro.

## Como rodar

Você precisa de JDK 21 e de um MySQL rodando na sua máquina.

**1. Criar o banco e um usuário para a aplicação**

```sql
CREATE DATABASE inventi CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'inventi'@'localhost' IDENTIFIED BY 'escolha_uma_senha';
GRANT ALL PRIVILEGES ON inventi.* TO 'inventi'@'localhost';
```

**2. Passar os dados de acesso por variáveis de ambiente**

A senha do banco não fica no repositório.

```bash
# Linux / macOS
export DB_USER=inventi
export DB_PASSWORD=escolha_uma_senha

# Windows (PowerShell)
$env:DB_USER="inventi"
$env:DB_PASSWORD="escolha_uma_senha"
```

**3. Subir a aplicação**

```bash
./mvnw spring-boot:run
```

No Windows: `mvnw.cmd spring-boot:run`. Depois é só abrir http://localhost:8080.

Na primeira execução o Hibernate cria as tabelas sozinho e a classe `DataInitializer` insere os setores, os tipos de equipamento e dois usuários de teste.

### Script SQL com dados de exemplo (opcional)

O arquivo `bd_inventi.sql` cria as tabelas já com equipamentos e solicitações de exemplo, o que ajuda a ver o painel com algo preenchido. Rode o script no MySQL antes de subir a aplicação.

Atenção: o script começa com `DROP TABLE`, então ele apaga as tabelas que já existirem. Não use em um banco com dados que importam.

## Usuários de teste

São contas de demonstração. Ao subir a aplicação, só as duas primeiras são criadas (se o banco estiver sem usuários e `INVENTI_DEMO_USERS` não for `false`). O script `bd_inventi.sql` cria todas.

| E-mail | Senha | Perfil |
| --- | --- | --- |
| admin@inventi.com | admin123 | Administrador |
| solicitante@inventi.com | user123 | Solicitante |
| eduardo.alcantara@inventi.com | admin123 | Administrador |
| henrique.espindola@inventi.com | user123 | Administrador |
| laiane.santos@inventi.com | user123 | Solicitante |
| flavio.silva@inventi.com | user123 | Administrador (inativo, não consegue entrar) |


## Banco de dados

![Diagrama do banco de dados](docs/diagrama_bd.png)

O diagrama mostra as tabelas que a aplicação usa. O script `bd_inventi.sql` também cria `emprestimos` e `historico`, que ainda não têm código.

## Estrutura do projeto

```
src/main/java/com/inventi/inventidemo
├── config/        interceptor de login, carga inicial, sessão
├── controller/    telas e rotas (login, painel, cadastro, equipamentos, usuários, solicitações)
├── model/         entidades JPA e enums de status
├── repository/    acesso ao banco (Spring Data)
├── dto/           objetos usados nos gráficos do painel
└── util/          hash de senha
src/main/resources
├── templates/     páginas Thymeleaf
└── static/        CSS e imagens
bd_inventi.sql     script do banco com dados de exemplo
docs/diagrama_bd.png    diagrama do banco
```

## Etapas do projeto

**Etapa 01 (22/10):** configuração do projeto Spring Boot e primeiro CRUD, com cadastro, edição e exclusão.

**Etapa 02 (29/10):** criação do banco de dados e do diagrama (usuários, categorias, setores, equipamentos, empréstimos e histórico). Início da tela de login em HTML e CSS.

**Etapa 03 (05/11):** tela de login finalizada e tela de equipamentos.

**Etapa 04 (12/11 e 15/11):** telas em HTML e CSS finalizadas, e depois o back-end inserido.

**Etapa 05 (15/11):** pequenos ajustes no HTML.

**Etapa 06 (19/11):** banco de dados integrado ao back-end.

**Etapa 07 (23/11):** configuração do MySQL.

## O que ainda falta

- Empréstimos e histórico de movimentação. As tabelas existem no script, mas o código ainda não usa.
- Ligar uma solicitação concluída ao equipamento entregue.
- Spring Security (proteção contra CSRF e controle de acesso mais completo) e limite de tentativas de login.
- Validação dos formulários com Bean Validation e paginação das listas.
- Testes automatizados. Hoje só existe o teste de carregamento do contexto, e ele precisa do MySQL rodando.
- Atualizar o diagrama do banco para refletir as tabelas atuais.

## Equipe

- Henrique Espíndola
- Flavio da Silva Batista
- Eduardo Alcantara
