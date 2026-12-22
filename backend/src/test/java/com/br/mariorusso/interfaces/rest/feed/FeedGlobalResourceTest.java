package com.br.mariorusso.interfaces.rest.feed;

import com.br.mariorusso.PostgresManagerTest;
import com.br.mariorusso.adapter.out.persistence.entity.UsuarioEntity;
import com.br.mariorusso.application.auth.JwtService;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@QuarkusTestResource(PostgresManagerTest.class)
class FeedGlobalResourceTest {

    @Inject
    JwtService jwt;

    @Inject
    SessionFactory sessionFactory;

    @Test
    @DisplayName("GET /feed/global sem autenticação retorna resumo paginado sem N+1")
    void buscaFeedResumidoAnonimoSemNPlusOne() {
        Statistics stats = sessionFactory.getStatistics();
        stats.setStatisticsEnabled(true);
        stats.clear();

        given()
                .queryParam("pagina", 0)
                .queryParam("tamanho", 20)
                .when()
                .get("/feed/global")
                .then()
                .statusCode(200)
                .body("size()", is(3))
                .body("[0].publicacao_id", equalTo(3))
                .body("[0].totalLikes", equalTo(1))
                .body("[0].totalComentarios", equalTo(1))
                .body("[0].curtidoPeloUsuario", equalTo(false))
                .body("[2].publicacao_id", equalTo(1));

        long queries = stats.getPrepareStatementCount();
        assertTrue(queries <= 3, "Esperado no máximo 3 queries SQL no feed anônimo, executou: " + queries);
    }

    @Test
    @DisplayName("GET /feed/global autenticado marca curtidoPeloUsuario corretamente sem N+1")
    void buscaFeedResumidoAutenticadoSemNPlusOne() {
        UsuarioEntity mario = UsuarioEntity.findById(1L);
        String token = jwt.generateToken(mario.toDomain());

        Statistics stats = sessionFactory.getStatistics();
        stats.setStatisticsEnabled(true);
        stats.clear();

        given()
                .header("Authorization", "Bearer " + token)
                .queryParam("pagina", 0)
                .queryParam("tamanho", 20)
                .when()
                .get("/feed/global")
                .then()
                .statusCode(200)
                .body("size()", is(3))
                .body("[0].publicacao_id", equalTo(3))
                .body("[0].curtidoPeloUsuario", equalTo(false))
                .body("[2].publicacao_id", equalTo(1))
                .body("[2].curtidoPeloUsuario", equalTo(true));

        long queries = stats.getPrepareStatementCount();
        assertTrue(queries <= 4, "Esperado no máximo 4 queries SQL no feed autenticado, executou: " + queries);
    }

    @Test
    @DisplayName("GET /feed/global/completo retorna feed completo sem N+1 e sem produto cartesiano")
    void buscaFeedCompletoSemNPlusOne() {
        Statistics stats = sessionFactory.getStatistics();
        stats.setStatisticsEnabled(true);
        stats.clear();

        given()
                .queryParam("pagina", 0)
                .queryParam("tamanho", 20)
                .when()
                .get("/feed/global/completo")
                .then()
                .statusCode(200)
                .body("size()", is(3))
                .body("[2].publicacao_id", equalTo(1))
                .body("[2].likes.size()", is(1))
                .body("[2].comentarios.size()", is(1))
                .body("[2].comentarios[0].publicacao", nullValue());

        long queries = stats.getPrepareStatementCount();
        assertTrue(queries <= 3, "Esperado no máximo 3 queries SQL no feed completo, executou: " + queries);
    }

    @Test
    @DisplayName("GET /comentarios/publicacao/{id} retorna comentários paginados em 1 query")
    void buscaComentariosPaginadosPorPublicacao() {
        Statistics stats = sessionFactory.getStatistics();
        stats.setStatisticsEnabled(true);
        stats.clear();

        given()
                .pathParam("publicacaoId", 1L)
                .queryParam("pagina", 0)
                .queryParam("tamanho", 10)
                .when()
                .get("/comentarios/publicacao/{publicacaoId}")
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].conteudo", equalTo("Comentario Mario"))
                .body("[0].usuario.nome", equalTo("Mario Russo"))
                .body("[0].publicacao", nullValue());

        long queries = stats.getPrepareStatementCount();
        assertTrue(queries <= 1, "Esperado 1 query SQL para comentários paginados, executou: " + queries);
    }
}
