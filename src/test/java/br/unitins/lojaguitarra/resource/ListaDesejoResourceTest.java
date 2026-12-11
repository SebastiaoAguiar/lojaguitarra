package br.unitins.lojaguitarra.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class ListaDesejoResourceTest {

    @Test
    void exigeAutenticacao() {
        given().when().get("/lista-desejos").then().statusCode(401);
        given().when().post("/lista-desejos/1").then().statusCode(401);
    }

    @Test
    void adicionarListarERemover() {
        String token = ContaTestHelper.clienteComEnderecoEToken();

        given().header("Authorization", "Bearer " + token)
                .when().get("/lista-desejos").then().statusCode(200).body("$", empty());

        given().header("Authorization", "Bearer " + token)
                .when().post("/lista-desejos/1").then().statusCode(201);
        given().header("Authorization", "Bearer " + token)
                .when().post("/lista-desejos/9").then().statusCode(201);

        given().header("Authorization", "Bearer " + token)
                .when().get("/lista-desejos").then().statusCode(200)
                .body("$", hasSize(2))
                .body("id", hasItem(1));

        given().header("Authorization", "Bearer " + token)
                .when().delete("/lista-desejos/1").then().statusCode(204);
        given().header("Authorization", "Bearer " + token)
                .when().get("/lista-desejos").then().statusCode(200)
                .body("id", contains(9));
    }

    @Test
    void duplicadaInexistenteEItemNaoListado() {
        String token = ContaTestHelper.clienteComEnderecoEToken();

        given().header("Authorization", "Bearer " + token)
                .when().post("/lista-desejos/2").then().statusCode(201);
        given().header("Authorization", "Bearer " + token)
                .when().post("/lista-desejos/2").then().statusCode(409);
        given().header("Authorization", "Bearer " + token)
                .when().post("/lista-desejos/999999").then().statusCode(404);
        given().header("Authorization", "Bearer " + token)
                .when().delete("/lista-desejos/3").then().statusCode(404);
    }

    @Test
    void cadaClienteSoVeASuaLista() {
        String tokenA = ContaTestHelper.clienteComEnderecoEToken();
        String tokenB = ContaTestHelper.clienteComEnderecoEToken();

        given().header("Authorization", "Bearer " + tokenA)
                .when().post("/lista-desejos/4").then().statusCode(201);

        given().header("Authorization", "Bearer " + tokenB)
                .when().get("/lista-desejos").then().statusCode(200).body("$", empty());
        given().header("Authorization", "Bearer " + tokenB)
                .when().delete("/lista-desejos/4").then().statusCode(404);
    }

    @Test
    void adminNaoTemListaDeDesejos() {
        String token = ContaTestHelper.login("admin", "admin123");
        given().header("Authorization", "Bearer " + token)
                .when().get("/lista-desejos").then().statusCode(403);
    }
}
