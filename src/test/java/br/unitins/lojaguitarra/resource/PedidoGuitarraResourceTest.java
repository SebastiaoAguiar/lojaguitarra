package br.unitins.lojaguitarra.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

@QuarkusTest
class PedidoGuitarraResourceTest {

    private Integer comprar(String token, Integer idEndereco, List<Map<String, Object>> itens) {
        return given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON)
                .body(Map.of("idEndereco", idEndereco, "itens", itens))
                .when().post("/pedidos-guitarra")
                .then().statusCode(201)
                .extract().path("id");
    }

    @Test
    void exigeAutenticacao() {
        given().when().get("/pedidos-guitarra/me").then().statusCode(401);
        given().contentType(ContentType.JSON).body(Map.of()).when().post("/pedidos-guitarra").then().statusCode(401);
    }

    @Test
    void comprarCalculaTotalComPrecoDoMomentoEAparecenoHistorico() {
        String token = ContaTestHelper.clienteComEnderecoEToken();
        Integer idEndereco = ContaTestHelper.idDoPrimeiroEndereco(token);

        Integer id = given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON)
                .body(Map.of("idEndereco", idEndereco, "itens", List.of(
                        Map.of("idGuitarra", 1, "quantidade", 2),
                        Map.of("idGuitarra", 1, "quantidade", 1),
                        Map.of("idGuitarra", 9, "quantidade", 1))))
                .when().post("/pedidos-guitarra")
                .then().statusCode(201)
                .body("status", equalTo("PENDENTE"))
                .body("itens", hasSize(2))
                .body("itens[0].quantidade", equalTo(3))
                .body("total", notNullValue())
                .body("enderecoEntrega.id", equalTo(idEndereco))
                .extract().path("id");

        given().header("Authorization", "Bearer " + token)
                .when().get("/pedidos-guitarra/me")
                .then().statusCode(200)
                .body("$", hasSize(1))
                .body("[0].id", equalTo(id));

        given().header("Authorization", "Bearer " + token)
                .when().get("/pedidos-guitarra/" + id)
                .then().statusCode(200)
                .body("id", equalTo(id));
    }

    @Test
    void enderecoDeOutroClienteERecusado() {
        String tokenA = ContaTestHelper.clienteComEnderecoEToken();
        String tokenB = ContaTestHelper.clienteComEnderecoEToken();
        Integer enderecoDoA = ContaTestHelper.idDoPrimeiroEndereco(tokenA);

        given().header("Authorization", "Bearer " + tokenB).contentType(ContentType.JSON)
                .body(Map.of("idEndereco", enderecoDoA, "itens", List.of(Map.of("idGuitarra", 1, "quantidade", 1))))
                .when().post("/pedidos-guitarra")
                .then().statusCode(404);
    }

    @Test
    void pedidoDeOutroClienteNaoEVisivel() {
        String tokenA = ContaTestHelper.clienteComEnderecoEToken();
        String tokenB = ContaTestHelper.clienteComEnderecoEToken();
        Integer id = comprar(tokenA, ContaTestHelper.idDoPrimeiroEndereco(tokenA),
                List.of(Map.of("idGuitarra", 2, "quantidade", 1)));

        given().header("Authorization", "Bearer " + tokenB)
                .when().get("/pedidos-guitarra/" + id).then().statusCode(404);
        given().header("Authorization", "Bearer " + tokenB)
                .when().get("/pedidos-guitarra/me").then().statusCode(200).body("$", hasSize(0));
    }

    @Test
    void validacoesDoPedido() {
        String token = ContaTestHelper.clienteComEnderecoEToken();
        Integer idEndereco = ContaTestHelper.idDoPrimeiroEndereco(token);

        given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON)
                .body(Map.of("idEndereco", idEndereco, "itens", List.of()))
                .when().post("/pedidos-guitarra").then().statusCode(400);
        given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON)
                .body(Map.of("idEndereco", idEndereco, "itens", List.of(Map.of("idGuitarra", 1, "quantidade", 0))))
                .when().post("/pedidos-guitarra").then().statusCode(400);
        given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON)
                .body(Map.of("idEndereco", idEndereco, "itens", List.of(Map.of("idGuitarra", 999999, "quantidade", 1))))
                .when().post("/pedidos-guitarra").then().statusCode(404);
    }

    @Test
    void adminNaoCompra() {
        String token = ContaTestHelper.login("admin", "admin123");
        given().header("Authorization", "Bearer " + token)
                .when().get("/pedidos-guitarra/me").then().statusCode(403);
    }
}
