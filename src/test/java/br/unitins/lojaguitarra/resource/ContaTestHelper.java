package br.unitins.lojaguitarra.resource;

import static io.restassured.RestAssured.given;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import io.restassured.http.ContentType;

final class ContaTestHelper {

    private ContaTestHelper() {
    }

    static String clienteComEnderecoEToken() {
        String email = "cli." + UUID.randomUUID() + "@email.com";
        String cpf = String.valueOf(10_000_000_000L + (Math.abs(UUID.randomUUID().getMostSignificantBits()) % 80_000_000_000L));
        Map<String, Object> endereco = Map.of("logradouro", "Rua Teste", "numero", "10", "bairro", "Centro",
                "cep", "77000000", "idMunicipio", 1);

        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Cliente Teste", "cpf", cpf, "email", email, "telefone", "63999999999",
                        "senha", "senha123", "enderecos", List.of(endereco)))
                .when().post("/auth/cadastro-completo").then().statusCode(201);

        return login(email, "senha123");
    }

    static String login(String login, String senha) {
        return given().contentType(ContentType.JSON)
                .body(Map.of("login", login, "senha", senha))
                .when().post("/auth/login")
                .then().statusCode(200).extract().path("token");
    }

    static Integer idDoPrimeiroEndereco(String token) {
        return given().header("Authorization", "Bearer " + token)
                .when().get("/clientes/me/enderecos")
                .then().statusCode(200).extract().path("[0].id");
    }
}
