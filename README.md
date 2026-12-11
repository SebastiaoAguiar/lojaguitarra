# Loja de Guitarras

## Como rodar

**Precisa de:** JDK 25 e Docker.

1. Subir o banco (Postgres na porta **5434**):

   ```shell
   docker run -d --name lojaguitarra-db -e POSTGRES_USER=topicos1 -e POSTGRES_PASSWORD=123456 -e POSTGRES_DB=topicos1db -p 5434:5432 postgres:16
   ```

2. Gerar a chave privada do JWT (uma vez; o arquivo **não** é versionado). A chave pública já está em `src/main/resources/jwt-public.pem`:

   ```shell
   openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out jwt-private.pem
   openssl pkey -in jwt-private.pem -pubout -out src/main/resources/jwt-public.pem
   ```

   > Se gerar uma chave nova, regenere também a pública com o segundo comando (as duas precisam ser do mesmo par).

3. Rodar a aplicação:

   ```shell
   .\mvnw.cmd quarkus:dev
   ```

4. Abrir o Swagger: <http://localhost:8080/q/swagger-ui>

As tabelas e os dados de exemplo são criados automaticamente.

> Se aparecer `release version 25 not supported`, o `JAVA_HOME` está apontando para um JDK mais antigo. Aponte para o JDK 25 antes do passo 2, por exemplo no PowerShell:
> `$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"`

## Autenticação

- Login: `POST /auth/login` devolve um token JWT (RS256, 1 hora). Enviar como `Authorization: Bearer <token>`.
- Usuário ADM inicial (seed): login `admin`, senha `admin123`.
- Perfis: `ADM` (CRUDs administrativos), `CLIENTE` (lista de desejos, pedidos, endereços), `LUTHIER`.
- Cadastro público de cliente: `POST /auth/cadastro` e `POST /auth/cadastro-completo`.
- Em produção, informe o caminho da chave privada em `JWT_PRIVATE_KEY_LOCATION`.
- Recuperação de senha: em `dev` o token aparece no log (nível DEBUG); em prod nunca é registrado.

Explicação detalhada das funcionalidades do e-commerce: `EXPLICACAO_ETAPAS_5_A_9.md`.
