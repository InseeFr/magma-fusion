package fr.insee.rmes.magmafusion.api.testcontainers;

import fr.insee.rmes.magmafusion.api.testcontainers.config.GraphDBTestContainerConfig;
import fr.insee.rmes.magmafusion.api.testcontainers.utils.TestsIntegration;
import org.junit.jupiter.api.*;
import org.skyscreamer.jsonassert.JSONAssert;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureRestTestClient
@TestPropertySource(properties = {
        "fr.insee.rmes.magmafusion.baseURI=http://id.insee.fr"
})
@Tag("integration")
class TestOperationsQueries extends TestsIntegration {

    @BeforeAll
    static void installContainer() {
        GraphDBTestContainerConfig.startContainer();
    }

    @DynamicPropertySource
    static void overrideSpringProperties(DynamicPropertyRegistry registry) {
        GraphDBTestContainerConfig.overrideSpringProperties(registry);
    }

    private static final String SERIE_ID = "idSeriePrincipaleTest";
    private static final String OPERATION_ID = "idOperationTest";

    @Nested
    @DisplayName("operations/serie/{id}")
    class GetSerieById {

        @Test
        @DisplayName("When getSerieById (/operations/serie/{id} end-point), returns full serie")
        void should_return_serieById_idSeriePrincipaleTest_when_getSerieById_idSeriePrincipaleTest() throws Exception {
            byte[] body = restTestClient.get()
                    .uri("/operations/serie/{id}", SERIE_ID)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .returnResult()
                    .getResponseBody();

            JSONAssert.assertEquals(
                    loadExpectedJson("serie-idSeriePrincipaleTest-expected.json"),
                    bodyAsString(body),
                    true
            );
        }

        @Test
        @DisplayName("When getSerieById (/operations/serie/{id} end-point) with unknown id, returns 404")
        void should_return_404_when_getSerieById_unknown_id() {
            restTestClient.get()
                    .uri("/operations/serie/{id}", "serieInconnue")
                    .exchange()
                    .expectStatus().isNotFound();
        }
    }

    @Nested
    @DisplayName("operations/operation/{id}")
    class GetOperationById {

        @Test
        @DisplayName("When getOperationByCode (/operations/operation/{id} end-point), returns full operation")
        void should_return_operationById_idOperationTest_when_getOperationByCode_idOperationTest() throws Exception {
            byte[] body = restTestClient.get()
                    .uri("/operations/operation/{id}", OPERATION_ID)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .returnResult()
                    .getResponseBody();

            JSONAssert.assertEquals(
                    loadExpectedJson("operation-idOperationTest-expected.json"),
                    bodyAsString(body),
                    true
            );
        }

        @Test
        @DisplayName("When getOperationByCode (/operations/serie/{id} end-point) with unknown id, returns 404")
        void should_return_404_when_getOperationById_unknown_id() {
            restTestClient.get()
                    .uri("/operations/operation/{id}", "serieInconnue")
                    .exchange()
                    .expectStatus().isNotFound();
        }
    }

    @Nested
    @DisplayName("operations/series")
    class GetSeries {

        @Test
        @DisplayName("When getAllSeries (/operations/series end-point), returns 200")
        void should_return_200_when_getAllSeries() {
            restTestClient.get()
                    .uri("/operations/series")
                    .exchange()
                    .expectStatus().isOk();
        }

        @Test
        @DisplayName("When getAllSeries (/operations/series end-point) without date filter, returns all series")
        void should_return_all_series_when_getAllSeries_without_dateFilter_without_groupeFilter() throws Exception {
            byte[] body = restTestClient.get()
                    .uri("/operations/series")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .returnResult()
                    .getResponseBody();

            JSONAssert.assertEquals(
                    loadExpectedJson("serie-list-expected.json"),
                    bodyAsString(body),
                    true
            );
        }

        @Test
        @DisplayName("When getAllSeries (/operations/series end-point) with date 2025-01-01, returns 1 filtered serie")
        void should_return_filtered_series_when_getAllSeries_with_dateFilter_2025_01_01() {
            restTestClient.get()
                    .uri("/operations/series?dateMiseAJour={dateMiseAJour}", "2025-01-01")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.length()").isEqualTo(1)
                    .jsonPath("$[0].seriesId").isEqualTo("idSerieTest")
                    .jsonPath("$[0].uri").isEqualTo("http://bauhaus/operations/serie/idSerieTest");
        }

        @Test
        @DisplayName("When getAllSeries (/operations/series end-point) with date 2024-01-01, returns 2 filtered series")
        void should_return_filtered_series_when_getAllSeries_with_dateFilter_2024_01_01() {
            restTestClient.get()
                    .uri("/operations/series?dateMiseAJour={dateMiseAJour}", "2024-01-01")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.length()").isEqualTo(2)
                    .jsonPath("$[0].seriesId").isEqualTo("idSeriePrincipaleTest")
                    .jsonPath("$[1].seriesId").isEqualTo("idSerieTest");
        }

        @Test
        @DisplayName("When getAllSeries (/operations/series end-point) with groupe g1, returns 1 filtered series : idSeriePrincipaleTest")
        void should_return_filtered_series_when_getAllSeries_with_groupeFilter_g1() {
            restTestClient.get()
                    .uri("/operations/series?groupe={groupe}", "g1")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.length()").isEqualTo(1)
                    .jsonPath("$[0].seriesId").isEqualTo("idSeriePrincipaleTest");
        }

        @Test
        @DisplayName("When getAllSeries (/operations/series end-point) with groupe g2, returns the same series as for group g1 : idSeriePrincipaleTest")
        void should_return_filtered_series_when_getAllSeries_with_groupeFilter_g2() {
            restTestClient.get()
                    .uri("/operations/series?groupe={groupe}", "g2")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.length()").isEqualTo(1)
                    .jsonPath("$[0].seriesId").isEqualTo("idSeriePrincipaleTest");
        }

    }

    @Nested
    @DisplayName("operations/indicateur/{id}")
    class GetIndicateurById {

        @Test
        @DisplayName("When getIndicatorById, returns full indicator")
        void should_return_full_indicateur_when_getIndicatorById_idIndicateurTest() throws Exception {
            byte[] body = restTestClient.get()
                    .uri("/operations/indicateur/{id}", "idIndicateurTest")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .returnResult()
                    .getResponseBody();

            JSONAssert.assertEquals(
                    loadExpectedJson("indicateur-idIndicateurTest-expected.json"),
                    bodyAsString(body),
                    true
            );
        }

        @Test
        @DisplayName("When getIndicatorById with unknown id, returns 404")
        void should_return_404_when_getIndicatorById_unknown_id() {
            restTestClient.get()
                    .uri("/operations/indicateur/{id}", "indicateurInconnu")
                    .exchange()
                    .expectStatus().isNotFound();
        }
    }

    @Nested
    @DisplayName("operations/rapportQualite/{id}")
    class GetOperation {

        @Test
        @DisplayName("When getRapportQualiteByCode, returns rapport with all rubrique types (TEXT, DATE, RICH_TEXT, GEOGRAPHY, ORGANIZATION, CODE_LIST)")
        void should_return_rapportQualite_with_all_rubrique_types() throws Exception {
            byte[] body = restTestClient.get()
                    .uri("/operations/rapportQualite/{id}", "9999")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .returnResult()
                    .getResponseBody();

            JSONAssert.assertEquals(
                    loadExpectedJson("rapportQualite-9999-expected.json"),
                    bodyAsString(body),
                    true
            );
        }

        @Test
        @DisplayName("When getRapportQualiteByCode for rapport without rubriques, returns rapport without rubriques")
        void should_return_rapportQualite_without_rubriques() throws Exception {
            byte[] body = restTestClient.get()
                    .uri("/operations/rapportQualite/{id}", "9998")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .returnResult()
                    .getResponseBody();

            JSONAssert.assertEquals(
                    loadExpectedJson("rapportQualite-9998-expected.json"),
                    bodyAsString(body),
                    true
            );
        }

        @Test
        @DisplayName("When getRapportQualiteByCode with unknown id, returns 404")
        void should_return_404_when_rapportQualite_inexistant() {
            restTestClient.get()
                    .uri("/operations/rapportQualite/{id}", "0000")
                    .exchange()
                    .expectStatus().isNotFound();
        }
    }

    @Nested
    @DisplayName("operations/documents/{id} et operations/liens/{id}")
    class GetDocument {

        @Test
        void should_describe_a_document_with_every_field() throws Exception {
            byte[] body = restTestClient.get()
                    .uri("/operations/documents/{id}", "9101")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .returnResult()
                    .getResponseBody();

            JSONAssert.assertEquals(
                    loadExpectedJson("document-9101-expected.json"),
                    bodyAsString(body),
                    true
            );
        }

        @Test
        void should_describe_a_link_and_not_the_document_sharing_its_identifier() throws Exception {
            byte[] body = restTestClient.get()
                    .uri("/operations/liens/{id}", "9101")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .returnResult()
                    .getResponseBody();

            JSONAssert.assertEquals(
                    loadExpectedJson("lien-9101-expected.json"),
                    bodyAsString(body),
                    true
            );
        }

        @Test
        void should_omit_the_fields_that_are_not_stored() throws Exception {
            byte[] body = restTestClient.get()
                    .uri("/operations/documents/{id}", "9102")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .returnResult()
                    .getResponseBody();

            JSONAssert.assertEquals(
                    loadExpectedJson("document-9102-expected.json"),
                    bodyAsString(body),
                    true
            );
        }

        @Test
        void should_be_of_type_other_when_cited_in_rubrics_of_several_concepts() throws Exception {
            byte[] body = restTestClient.get()
                    .uri("/operations/documents/{id}", "9103")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .returnResult()
                    .getResponseBody();

            JSONAssert.assertEquals("""
                    {"type": "OTHER"}
                    """, bodyAsString(body), false);
        }

        @Test
        void should_return_404_for_an_unknown_document() {
            restTestClient.get()
                    .uri("/operations/documents/{id}", "404404")
                    .exchange()
                    .expectStatus().isNotFound();
        }

        @Test
        void should_return_400_for_an_identifier_that_is_not_a_number() {
            restTestClient.get()
                    .uri("/operations/documents/{id}", "abc")
                    .exchange()
                    .expectStatus().isBadRequest();
        }
    }
}