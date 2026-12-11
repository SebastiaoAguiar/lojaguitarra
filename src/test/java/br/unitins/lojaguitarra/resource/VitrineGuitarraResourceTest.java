package br.unitins.lojaguitarra.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class VitrineGuitarraResourceTest {

    @Test
    void vitrineEPublicaERetornaSoOsCamposDoCard() {
        given().when().get("/vitrine/guitarras")
                .then().statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].id", notNullValue())
                .body("[0].marca", notNullValue())
                .body("[0].preco", notNullValue())
                .body("[0].tipo", notNullValue())
                .body("[0].especificacao", nullValue())
                .body("[0].captadores", nullValue());
    }

    @Test
    void filtrosCombinados() {
        given().queryParam("marca", "fender").when().get("/vitrine/guitarras")
                .then().statusCode(200)
                .body("marca", everyItem(equalTo("Fender")));

        given().queryParam("tipo", "ACUSTICA").when().get("/vitrine/guitarras")
                .then().statusCode(200)
                .body("size()", greaterThan(0))
                .body("tipo", everyItem(equalTo("ACUSTICA")));

        given().queryParam("precoMin", 5000).queryParam("precoMax", 20000).when().get("/vitrine/guitarras")
                .then().statusCode(200)
                .body("preco", everyItem(greaterThanOrEqualTo(5000f)));
    }

    @Test
    void tipoInvalidoRetorna400() {
        given().queryParam("tipo", "BAIXO").when().get("/vitrine/guitarras").then().statusCode(400);
    }

    @Test
    void detalhePorIdTrazEspecificacoes() {
        given().when().get("/vitrine/guitarras/1")
                .then().statusCode(200)
                .body("id", equalTo(1))
                .body("formatoCorpo", notNullValue())
                .body("madeiraCorpo", notNullValue())
                .body("numeroTrastes", notNullValue())
                .body("captadores", notNullValue());

        given().when().get("/vitrine/guitarras/999999").then().statusCode(404);
    }

    @Test
    void naoVazaDadosAdministrativosNoDetalhe() {
        given().when().get("/vitrine/guitarras/1")
                .then().statusCode(200)
                .body("especificacao", nullValue())
                .body("marca", not(hasItem("id")));
    }
}
