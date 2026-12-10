# Rumo Certo

Projeto final do Programa Transforma Futuros. A aplicação usa Java 21, Spring Boot, Thymeleaf e MySQL para orientar a transição de carreira.

## Executar

Crie um banco MySQL e defina as variáveis de ambiente abaixo. Execute `mvnw.cmd spring-boot:run` no Windows ou `./mvnw spring-boot:run` no Linux. Abra http://localhost:8080.

| Variável | Valor esperado |
| --- | --- |
| RUMOCERTO_DB_URL | URL JDBC do banco, como `jdbc:mysql://localhost:3306/rumocerto` |
| RUMOCERTO_DB_USER | Usuário do MySQL |
| RUMOCERTO_DB_PASSWORD | Senha do MySQL |
| RUMOCERTO_BASE_URL | URL pública da aplicação, quando publicada |
| PORT | Porta fornecida pela hospedagem, com padrão 8080 |

O Dockerfile empacota o aplicativo. Na hospedagem, conecte a aplicação ao serviço MySQL pelas três variáveis de banco. Configure um domínio público e use o mesmo endereço em `RUMOCERTO_BASE_URL`. O envio de e-mails depende de configuração SMTP e deve ser validado separadamente. Para a entrega pública, mantenha o e-mail de administrador vazio até configurar uma conta de maneira controlada.

## Demonstração

Crie uma conta de teste. Em Minha Jornada, selecione Analista de Dados, informe Excel e Power BI como habilidades e Excel Básico como curso concluído. Salve, confira o plano e reabra o perfil para verificar o histórico.
