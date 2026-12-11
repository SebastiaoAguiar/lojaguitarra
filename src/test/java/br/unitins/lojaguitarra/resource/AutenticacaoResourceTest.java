package br.unitins.lojaguitarra.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.unitins.lojaguitarra.service.RecuperacaoSenhaService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import io.restassured.http.ContentType;

@QuarkusTest
class AutenticacaoResourceTest {

    @Inject
    RecuperacaoSenhaService recuperacaoSenhaService;

    @Test
    void loginDoAdminRetornaTokenEAcessaRotaProtegida() {
        String token = given().contentType(ContentType.JSON)
                .body(Map.of("login", "admin", "senha", "admin123"))
                .when().post("/auth/login")
                .then().statusCode(200)
                .body("token", notNullValue())
                .extract().path("token");

        given().header("Authorization", "Bearer " + token)
                .when().get("/estados")
                .then().statusCode(200)
                .body("sigla", hasItem("TO"));
    }

    @Test
    void senhaErradaRetorna401() {
        given().contentType(ContentType.JSON)
                .body(Map.of("login", "admin", "senha", "errada"))
                .when().post("/auth/login")
                .then().statusCode(401);
    }

    @Test
    void semTokenRetorna401() {
        given().when().get("/estados").then().statusCode(401);
    }

    @Test
    void cadastroSimplesCriaClienteQueConsegueLogar() {
        String email = "simples." + UUID.randomUUID() + "@email.com";

        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Cliente Simples", "email", email, "senha", "senha123"))
                .when().post("/auth/cadastro")
                .then().statusCode(201)
                .body("login", org.hamcrest.Matchers.equalTo(email))
                .body("perfis.nome", hasItem("Cliente"));

        given().contentType(ContentType.JSON)
                .body(Map.of("login", email, "senha", "senha123"))
                .when().post("/auth/login")
                .then().statusCode(200)
                .body("token", notNullValue());
    }

    @Test
    void cadastroComEmailDuplicadoRetorna409() {
        String email = "dup." + UUID.randomUUID() + "@email.com";
        Map<String, Object> body = Map.of("nome", "Cliente Dup", "email", email, "senha", "senha123");

        given().contentType(ContentType.JSON).body(body)
                .when().post("/auth/cadastro").then().statusCode(201);
        given().contentType(ContentType.JSON).body(body)
                .when().post("/auth/cadastro").then().statusCode(409);
    }

    @Test
    void cadastroCompletoComCpfDuplicadoRetorna409() {
        String cpf = String.valueOf(10_000_000_000L + (System.nanoTime() % 80_000_000_000L));
        Map<String, Object> endereco = Map.of("logradouro", "Rua Teste", "numero", "10", "bairro", "Centro",
                "cep", "77000000", "idMunicipio", 1);

        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Cliente Completo", "cpf", cpf, "email", "c1." + UUID.randomUUID() + "@email.com",
                        "telefone", "63999999999", "senha", "senha123", "enderecos", List.of(endereco)))
                .when().post("/auth/cadastro-completo")
                .then().statusCode(201);

        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Outro", "cpf", cpf, "email", "c2." + UUID.randomUUID() + "@email.com",
                        "telefone", "63999999999", "senha", "senha123", "enderecos", List.of(endereco)))
                .when().post("/auth/cadastro-completo")
                .then().statusCode(409);
    }

    @Test
    void cadastroComDadosInvalidosRetorna400() {
        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "X", "email", "invalido", "senha", "123"))
                .when().post("/auth/cadastro")
                .then().statusCode(400);
    }

    private String novoClienteComToken(String email) {
        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Cliente Conta", "email", email, "senha", "senha123"))
                .when().post("/auth/cadastro").then().statusCode(201);
        return given().contentType(ContentType.JSON)
                .body(Map.of("login", email, "senha", "senha123"))
                .when().post("/auth/login")
                .then().statusCode(200).extract().path("token");
    }

    @Test
    void meRetornaOUsuarioDoToken() {
        String email = "me." + UUID.randomUUID() + "@email.com";
        String token = novoClienteComToken(email);

        given().header("Authorization", "Bearer " + token)
                .when().get("/auth/me")
                .then().statusCode(200)
                .body("login", org.hamcrest.Matchers.equalTo(email));

        given().when().get("/auth/me").then().statusCode(401);
    }

    @Test
    void atualizarMeusDadosAlteraNomeEEmailELogin() {
        String email = "edit." + UUID.randomUUID() + "@email.com";
        String novoEmail = "novo." + UUID.randomUUID() + "@email.com";
        String token = novoClienteComToken(email);

        given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON)
                .body(Map.of("nome", "Nome Novo", "email", novoEmail))
                .when().put("/auth/me")
                .then().statusCode(200)
                .body("nome", org.hamcrest.Matchers.equalTo("Nome Novo"))
                .body("login", org.hamcrest.Matchers.equalTo(novoEmail));

        given().contentType(ContentType.JSON)
                .body(Map.of("login", novoEmail, "senha", "senha123"))
                .when().post("/auth/login").then().statusCode(200);
    }

    @Test
    void atualizarMeusDadosComEmailDeOutroRetorna409() {
        String emailA = "a." + UUID.randomUUID() + "@email.com";
        String emailB = "b." + UUID.randomUUID() + "@email.com";
        novoClienteComToken(emailA);
        String tokenB = novoClienteComToken(emailB);

        given().header("Authorization", "Bearer " + tokenB).contentType(ContentType.JSON)
                .body(Map.of("nome", "Bia", "email", emailA))
                .when().put("/auth/me")
                .then().statusCode(409);
    }

    @Test
    void alterarSenhaExigeSenhaAtualEPermiteLoginComANova() {
        String email = "senha." + UUID.randomUUID() + "@email.com";
        String token = novoClienteComToken(email);

        given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON)
                .body(Map.of("senhaAtual", "errada", "novaSenha", "novaSenha1"))
                .when().put("/auth/alterar-senha").then().statusCode(400);

        given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON)
                .body(Map.of("senhaAtual", "senha123", "novaSenha", "novaSenha1"))
                .when().put("/auth/alterar-senha").then().statusCode(204);

        given().contentType(ContentType.JSON)
                .body(Map.of("login", email, "senha", "novaSenha1"))
                .when().post("/auth/login").then().statusCode(200);
        given().contentType(ContentType.JSON)
                .body(Map.of("login", email, "senha", "senha123"))
                .when().post("/auth/login").then().statusCode(401);
    }

    @Test
    void enderecosDoClienteLogadoSoRetornamOsDele() {
        String email = "end." + UUID.randomUUID() + "@email.com";
        String cpf = String.valueOf(10_000_000_000L + (System.nanoTime() % 80_000_000_000L));
        Map<String, Object> endereco = Map.of("logradouro", "Rua Meu Endereco", "numero", "10",
                "bairro", "Centro", "cep", "77000000", "idMunicipio", 1);

        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Cliente End", "cpf", cpf, "email", email, "telefone", "63999999999",
                        "senha", "senha123", "enderecos", List.of(endereco)))
                .when().post("/auth/cadastro-completo").then().statusCode(201);
        String token = given().contentType(ContentType.JSON)
                .body(Map.of("login", email, "senha", "senha123"))
                .when().post("/auth/login").then().extract().path("token");

        given().header("Authorization", "Bearer " + token)
                .when().get("/clientes/me/enderecos")
                .then().statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(1))
                .body("logradouro", hasItem("Rua Meu Endereco"));

        String tokenOutro = novoClienteComToken("sem." + UUID.randomUUID() + "@email.com");
        given().header("Authorization", "Bearer " + tokenOutro)
                .when().get("/clientes/me/enderecos")
                .then().statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(0));

        given().when().get("/clientes/me/enderecos").then().statusCode(401);
    }

    @Test
    void enderecosDoClienteNegadosParaAdmin() {
        String token = given().contentType(ContentType.JSON)
                .body(Map.of("login", "admin", "senha", "admin123"))
                .when().post("/auth/login").then().extract().path("token");

        given().header("Authorization", "Bearer " + token)
                .when().get("/clientes/me/enderecos")
                .then().statusCode(403);
    }

    @Test
    void esqueciSenhaRespondeIgualParaEmailExistenteEInexistente() {
        String email = "rec." + UUID.randomUUID() + "@email.com";
        novoClienteComToken(email);

        String msgExistente = given().contentType(ContentType.JSON).body(Map.of("email", email))
                .when().post("/auth/esqueci-senha").then().statusCode(200).extract().asString();
        String msgInexistente = given().contentType(ContentType.JSON)
                .body(Map.of("email", "naoexiste." + UUID.randomUUID() + "@email.com"))
                .when().post("/auth/esqueci-senha").then().statusCode(200).extract().asString();

        org.junit.jupiter.api.Assertions.assertEquals(msgExistente, msgInexistente);
    }

    @Test
    void redefinirSenhaComTokenValidoFuncionaUmaUnicaVez() {
        String email = "redef." + UUID.randomUUID() + "@email.com";
        novoClienteComToken(email);
        String token = recuperacaoSenhaService.solicitar(email).orElseThrow();

        given().contentType(ContentType.JSON).body(Map.of("token", token, "novaSenha", "outraSenha1"))
                .when().post("/auth/redefinir-senha").then().statusCode(204);

        given().contentType(ContentType.JSON).body(Map.of("login", email, "senha", "outraSenha1"))
                .when().post("/auth/login").then().statusCode(200);

        given().contentType(ContentType.JSON).body(Map.of("token", token, "novaSenha", "terceiraSenha"))
                .when().post("/auth/redefinir-senha").then().statusCode(400);
    }

    @Test
    void novoTokenInvalidaOAnteriorETokenInventadoERecusado() {
        String email = "inv." + UUID.randomUUID() + "@email.com";
        novoClienteComToken(email);
        String antigo = recuperacaoSenhaService.solicitar(email).orElseThrow();
        recuperacaoSenhaService.solicitar(email).orElseThrow();

        given().contentType(ContentType.JSON).body(Map.of("token", antigo, "novaSenha", "outraSenha1"))
                .when().post("/auth/redefinir-senha").then().statusCode(400);
        given().contentType(ContentType.JSON).body(Map.of("token", "token-inventado", "novaSenha", "outraSenha1"))
                .when().post("/auth/redefinir-senha").then().statusCode(400);
    }
}
