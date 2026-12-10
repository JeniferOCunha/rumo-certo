# Rumo Certo

Plataforma para adultos em transição de carreira que precisam identificar habilidades e planejar sua qualificação. O projeto contribui para o **ODS 8 — Trabalho Decente e Crescimento Econômico**. O impacto esperado é facilitar decisões de carreira e organizar o desenvolvimento profissional.

## Abrir no Eclipse

1. Extraia o ZIP. No Eclipse, use **File → Import → Maven → Existing Maven Projects** e selecione a pasta `rumocerto`, que contém o `pom.xml`. Se o Eclipse já tiver um projeto chamado rumocerto, use **File → Switch Workspace → Other** e abra um workspace novo para importar esta cópia.
2. Abra **Run → Run Configurations** e selecione a configuração Java da classe `com.rumocerto.RumocertoApplication`. Se ainda não existir, clique duas vezes em **Java Application**, selecione o projeto e a classe principal.
3. Na aba **Environment**, adicione `RUMOCERTO_DB_PASSWORD` com a senha do seu MySQL e `RUMOCERTO_ADMIN_EMAIL` com o e-mail da sua conta administradora. O usuário padrão do MySQL é `root`. Para outro usuário, adicione `RUMOCERTO_DB_USER`. O banco esperado é `rumocerto` na porta 3306.
4. Clique em **Apply → Run** e abra <http://localhost:8080/app/index.html>. Entre com sua conta administradora. Se o banco estiver vazio, crie a conta em <http://localhost:8080/cadastro> usando o e-mail configurado no passo 3.

## Conferir para a entrega

| Tela React | Conta | Verificações |
| --- | --- | --- |
| Meu perfil | Conta de teste | Criar, visualizar na lista, editar e excluir o próprio perfil |
| Cursos | Administrador | Criar, listar, editar e excluir um curso |
| Vagas | Administrador | Criar, listar, editar e excluir uma vaga |

Confira também a abertura de **Meu plano** depois de criar um perfil, o botão **Sair** e a ausência dos menus Cursos e Vagas na conta comum. A exclusão do perfil remove os dados usados para gerar o plano.

O painel, os formulários e as listagens usam React com componentes reutilizáveis. O backend usa Java 21 e Spring Boot, com persistência MySQL. Login, cadastro, recuperação e o plano detalhado usam as páginas Spring/Thymeleaf existentes. O frontend React já está compilado em `src/main/resources/static/app`. Para editar, use os arquivos em `frontend/src` e execute `npm ci` seguido de `npm run build -- --emptyOutDir` dentro de `frontend`.

## Publicar o código

Inclua `frontend`, `src`, `pom.xml` e este README no repositório. Não envie `target`, `node_modules` ou credenciais. O navegador usa a mesma origem para o Spring e o React. O link público requer uma hospedagem Java com MySQL acessível pelo backend.
