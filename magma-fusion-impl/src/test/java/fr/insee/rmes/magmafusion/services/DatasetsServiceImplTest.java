package fr.insee.rmes.magmafusion.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.insee.rmes.magmafusion.api.requestprocessor.RequestProcessor;
import fr.insee.rmes.magmafusion.model.IdLabel;
import fr.insee.rmes.magmafusion.model.Label;
import fr.insee.rmes.magmafusion.model.LocalisedContenu;
import fr.insee.rmes.magmafusion.model.Theme;
import fr.insee.rmes.magmafusion.queries.parameters.DatasetsRequestParametizer;
import fr.insee.rmes.magmafusion.utils.*;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import static fr.insee.rmes.magmafusion.services.utils.TestsResourceLoaderService.loadResource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DatasetsServiceImplTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private RequestProcessor requestProcessor;

    @InjectMocks
    DatasetsServiceImpl service;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private ConceptService conceptService;

    @BeforeEach
    void setUp() {
        conceptService = mock(ConceptService.class);
        service = new DatasetsServiceImpl("fr", "en", requestProcessor,conceptService);
    }

    // =========================================================
    //   convertDatasetDTOsToDataSets
    // =========================================================

    @Test
    void should_map_list_of_dtos_to_datasets() throws IOException, JSONException {
        var dtos = List.of(
                new DatasetForListDTO("id1", "http://bauhaus/ds/id1", "Titre 1 FR", "Title 1 EN",
                        LocalDate.of(2024, 1, 10), "Publiée", LocalDate.of(2023, 6, 1)),
                new DatasetForListDTO("id2", "http://bauhaus/ds/id2", "Titre 2 FR", "Title 2 EN",
                        null, "Provisoire, jamais publiée", null)
        );

        var result = service.convertDatasetDTOsToDataSets(dtos);

        assertNotNull(result, "Result should not be null");
        String data = objectMapper.writeValueAsString(result);
        String expected = new String(loadResource("datasets-list-expected.json"));
        JSONAssert.assertEquals(expected, data, JSONCompareMode.LENIENT);
    }

    // =========================================================
    //   convertDatasetByIdDTOToDataSet
    // =========================================================

    @Test
    void should_map_basic_fields() throws IOException, JSONException {

        List<String> themesDTO = List.of("http://uri/theme1","http://uri/theme2");

        Theme theme1 = new Theme();
        theme1.setUri("http://uri/theme1");
        theme1.setLabel(List.of(
                new LocalisedContenu().langue("fr").contenu("Label theme1 FR"),
                new LocalisedContenu().langue("en").contenu("Label theme1 EN")
        ));

        Theme theme2 = new Theme();
        theme2.setUri("http://uri/theme2");
        theme2.setLabel(List.of(
                new LocalisedContenu().langue("fr").contenu("Label theme2 FR"),
                new LocalisedContenu().langue("en").contenu("Label theme2 EN")
        ));

        when(conceptService.getThemes(themesDTO)).thenReturn(List.of(theme1, theme2));

        var result = service.convertDatasetByIdDTOToDataSet(fullDatasetByIdDTO());
        assertNotNull(result, "Result should not be null");

        String data = objectMapper.writeValueAsString(result);
        String expected = new String(
                Objects.requireNonNull(getClass().getClassLoader()
                                .getResourceAsStream("services/full-dataset-expected.json"))
                        .readAllBytes(),
                StandardCharsets.UTF_8
        );
        JSONAssert.assertEquals(expected, data,true);
    }


    @Test
    void should_map_landingPage_when_present() {
        var result = service.convertDatasetByIdDTOToDataSet(fullDatasetByIdDTO());

        assertAll(
                () -> assertNotNull(result.getPageAccueil()),
                () -> assertEquals(2, result.getPageAccueil().size()),
                () -> assertEquals("fr", result.getPageAccueil().getFirst().getLangue()),
                () -> assertEquals("https://example.fr/page", result.getPageAccueil().getFirst().getUrl()),
                () -> assertEquals("en", result.getPageAccueil().get(1).getLangue()),
                () -> assertEquals("https://example.en/page", result.getPageAccueil().get(1).getUrl())
        );
    }

    @Test
    void should_not_set_landingPage_when_null() {
        assertNull(service.convertDatasetByIdDTOToDataSet(minimalDatasetByIdDTO()).getPageAccueil());
    }

    @Test
    void should_map_publisher_when_idPublisher_present() {
        var result = service.convertDatasetByIdDTOToDataSet(fullDatasetByIdDTO());

        assertAll(
                () -> assertNotNull(result.getEditeur()),
                () -> assertEquals("DG75-F001", result.getEditeur().getId()),
                () -> assertEquals(2, result.getEditeur().getLabel().size()),
                () -> assertEquals("Éditeur FR", result.getEditeur().getLabel().getFirst().getContenu()),
                () -> assertEquals("Publisher EN", result.getEditeur().getLabel().get(1).getContenu())
        );
    }

    @Test
    void should_not_set_publisher_when_idPublisher_is_null() {
        assertNull(service.convertDatasetByIdDTOToDataSet(minimalDatasetByIdDTO()).getEditeur());
    }

    @Test
    void should_map_spatial_when_spatialId_present() {
        var result = service.convertDatasetByIdDTOToDataSet(fullDatasetByIdDTO());

        assertAll(
                () -> assertNotNull(result.getCouvertureSpatiale()),
                () -> assertEquals("France", result.getCouvertureSpatiale().getId()),
                () -> assertEquals("France métropolitaine", result.getCouvertureSpatiale().getLabel().getFirst().getContenu()),
                () -> assertEquals("Metropolitan France", result.getCouvertureSpatiale().getLabel().get(1).getContenu())
        );
    }

    @Test
    void should_not_set_spatial_when_spatialId_is_null() {
        assertNull(service.convertDatasetByIdDTOToDataSet(minimalDatasetByIdDTO()).getCouvertureSpatiale());
    }

    @Test
    void should_map_temporal_when_startPeriod_present() {
        var result = service.convertDatasetByIdDTOToDataSet(fullDatasetByIdDTO());

        assertAll(
                () -> assertNotNull(result.getPeriodeTemporelle()),
                () -> assertEquals("2010", result.getPeriodeTemporelle().getDebutPeriode()),
                () -> assertEquals("2024", result.getPeriodeTemporelle().getFinPeriode())
        );
    }

    @Test
    void should_not_set_temporal_when_startPeriod_is_null() {
        assertNull(service.convertDatasetByIdDTOToDataSet(minimalDatasetByIdDTO()).getPeriodeTemporelle());
    }

    @Test
    void should_map_structure_when_structureUri_present() {
        var result = service.convertDatasetByIdDTOToDataSet(fullDatasetByIdDTO());

        assertAll(
                () -> assertNotNull(result.getStructure()),
                () -> assertEquals("http://bauhaus/dsd/dsd1000", result.getStructure().getUri()),
                () -> assertEquals("dsd1000", result.getStructure().getId()),
                () -> assertEquals("DSD_1000", result.getStructure().getStructureDonnees())
        );
    }

    @Test
    void should_not_set_structure_when_structureUri_is_null() {
        assertNull(service.convertDatasetByIdDTOToDataSet(minimalDatasetByIdDTO()).getStructure());
    }

    @Test
    void should_parse_numObservations_and_numSeries_as_integers() {
        var result = service.convertDatasetByIdDTOToDataSet(fullDatasetByIdDTO());

        assertAll(
                () -> assertEquals(42000, result.getNumObservations()),
                () -> assertEquals(12, result.getNumSeries())
        );
    }

    @Test
    void should_not_set_numObservations_when_null() {
        var result = service.convertDatasetByIdDTOToDataSet(minimalDatasetByIdDTO());
        assertNull(result.getNumObservations());
        assertNull(result.getNumSeries());
    }

    @Test
    void should_parse_single_creator_from_pipe_dollar_format() {
        var result = service.convertDatasetByIdDTOToDataSet(fullDatasetByIdDTO());

        assertAll(
                () -> assertEquals(1, result.getCreateur().size()),
                () -> assertEquals("DG75-E330", result.getCreateur().getFirst().getId()),
                () -> assertEquals(2, result.getCreateur().getFirst().getLabel().size()),
                () -> assertEquals("fr", result.getCreateur().getFirst().getLabel().getFirst().getLangue()),
                () -> assertEquals("Division ESPRI", result.getCreateur().getFirst().getLabel().getFirst().getContenu()),
                () -> assertEquals("en", result.getCreateur().getFirst().getLabel().get(1).getLangue()),
                () -> assertEquals("ESPRI Division", result.getCreateur().getFirst().getLabel().get(1).getContenu())
        );
    }

    @Test
    void should_parse_multiple_creators_separated_by_pipe() {
        var dto = datasetByIdDTOWithCreators("DG75-A$Label A FR$Label A EN|DG75-B$Label B FR$Label B EN");
        var result = service.convertDatasetByIdDTOToDataSet(dto);

        assertAll(
                () -> assertEquals(2, result.getCreateur().size()),
                () -> assertEquals("DG75-A", result.getCreateur().get(0).getId()),
                () -> assertEquals("Label A FR", result.getCreateur().get(0).getLabel().getFirst().getContenu()),
                () -> assertEquals("Label A EN", result.getCreateur().get(0).getLabel().get(1).getContenu()),
                () -> assertEquals("DG75-B", result.getCreateur().get(1).getId()),
                () -> assertEquals("Label B FR", result.getCreateur().get(1).getLabel().getFirst().getContenu())
        );
    }

    @Test
    void should_not_set_creator_when_creators_is_null() {
        var result = service.convertDatasetByIdDTOToDataSet(minimalDatasetByIdDTO());
        assertNull(result.getCreateur());
    }

    @Test
    void should_parse_operationStat_as_uri_list() {
        var result = service.convertDatasetByIdDTOToDataSet(fullDatasetByIdDTO());

        assertAll(
                () -> assertEquals(1, result.getaEteGenerePar().size()),
                () -> assertEquals(URI.create("http://bauhaus/operations/serie/serieGeneratrice"), result.getaEteGenerePar().getFirst().getUri())
        );
    }

    @Test
    void should_return_null_wasGeneratedBy_when_operationStat_is_null() {
        assertNull(service.convertDatasetByIdDTOToDataSet(minimalDatasetByIdDTO()).getaEteGenerePar());
    }


    @Test
    void should_parse_themes(){
        // Given
        Theme theme1 = new Theme();
        theme1.setUri("http://uri/theme1");
        theme1.setLabel(List.of(
                new LocalisedContenu().langue("fr").contenu("Label theme1 FR"),
                new LocalisedContenu().langue("en").contenu("Label theme1 EN")
        ));

        List<String> themesDTO = List.of("http://uri/theme1");
        when(conceptService.getThemes(themesDTO)).thenReturn(List.of(theme1));

        // When
        List<Theme> themes = conceptService.getThemes(themesDTO);

        assertEquals(1, themes.size());
        assertEquals("http://uri/theme1", themes.get(0).getUri());
        assertEquals("Label theme1 FR", themes.getFirst().getLabel().getFirst().getContenu());
        assertEquals("fr", themes.getFirst().getLabel().getFirst().getLangue());
        assertEquals("Label theme1 EN", themes.getFirst().getLabel().get(1).getContenu());
        assertEquals("en", themes.getFirst().getLabel().get(1).getLangue());
    }

    @Test
    void getThemes_with_several_Uri() {
        // Given
        List<String> themesDTO = List.of("http://uri/theme1", "http://uri/theme2");

        Theme theme1 = new Theme();
        theme1.setUri("http://uri/theme1");
        theme1.setLabel(List.of(
                new LocalisedContenu().langue("fr").contenu("Label theme1 FR"),
                new LocalisedContenu().langue("en").contenu("Label theme1 EN")
        ));

        Theme theme2 = new Theme();
        theme2.setUri("http://uri/theme2");
        theme2.setLabel(List.of(
                new LocalisedContenu().langue("fr").contenu("Label theme2 FR"),
                new LocalisedContenu().langue("en").contenu("Label theme2 EN")
        ));

        when(conceptService.getThemes(themesDTO)).thenReturn(List.of(theme1, theme2));

        // When
        List<Theme> themes = conceptService.getThemes(themesDTO);

        // Then

        assertEquals(2, themes.size());
        assertEquals("http://uri/theme1", themes.get(0).getUri());
        assertEquals("Label theme1 FR", themes.getFirst().getLabel().getFirst().getContenu());
        assertEquals("fr", themes.getFirst().getLabel().getFirst().getLangue());
        assertEquals("Label theme1 EN", themes.getFirst().getLabel().get(1).getContenu());
        assertEquals("en", themes.getFirst().getLabel().get(1).getLangue());
        assertEquals("http://uri/theme2", themes.get(1).getUri());
        assertEquals("Label theme2 FR", themes.get(1).getLabel().getFirst().getContenu());
        assertEquals("fr", themes.get(1).getLabel().getFirst().getLangue());
        assertEquals("Label theme2 EN", themes.get(1).getLabel().get(1).getContenu());
        assertEquals("en", themes.get(1).getLabel().get(1).getLangue());
    }

    @Test
    void should_parse_keywords_lg1_and_lg2() {
        var result = service.convertDatasetByIdDTOToDataSet(fullDatasetByIdDTO());

        assertAll(
                () -> assertEquals(2, result.getKeyword().size()),
                () -> assertEquals("fr", result.getKeyword().get(0).getLangue()),
                () -> assertEquals("keyWord FR", result.getKeyword().get(0).getContenu()),
                () -> assertEquals("fr", result.getKeyword().get(0).getLangue()),
                () -> assertEquals("keyWord EN", result.getKeyword().get(1).getContenu()),
                () -> assertEquals("en", result.getKeyword().get(1).getLangue())
        );
    }

    @Test
    void should_parse_relations() {
        var result = service.convertDatasetByIdDTOToDataSet(fullDatasetByIdDTO());

        assertAll(
                () -> assertEquals(2, result.getRelations().size()),
                () -> assertEquals("http://ds/related1", result.getRelations().get(0)),
                () -> assertEquals("http://ds/related2", result.getRelations().get(1))
        );
    }

    @Test
    void should_parse_archiveUnits() {
        var result = service.convertDatasetByIdDTOToDataSet(fullDatasetByIdDTO());

        assertAll(
                () -> assertEquals(1, result.getArchiveUnit().size()),
                () -> assertEquals("http://archive/unit1", result.getArchiveUnit().getFirst().getId())
        );
    }




    // =========================================================
    //   getTemporalResolution
    // =========================================================

    @Test
    void getTemporalResolution_shouldReturnLabelsWithLocalisedTitles() {
        // Given
        TemporalResolutionDTO annualDto = new TemporalResolutionDTO(
                "Annuelle",
                "Annual"
        );

        TemporalResolutionDTO monthlyDto = new TemporalResolutionDTO(
                "Mensuelle",
                "Monthly"
        );

        when(requestProcessor.queryToFindTemporalResolutionContenu()
                .with(any(DatasetsRequestParametizer.class))
                .executeQuery()
                .singleResult(TemporalResolutionDTO.class)
                .result())
                .thenReturn(annualDto)  // Premier appel (pour "http://bauhaus/codes/frequence/A")
                .thenReturn(monthlyDto); // Second appel (pour "http://bauhaus/codes/frequence/M")

        List<String> uris = List.of(
                "http://bauhaus/codes/frequence/A",
                "http://bauhaus/codes/frequence/M"
        );

        // When
        List<Label> result = service.getTemporalResolution(uris);

        // Then
        assertThat(result).hasSize(2);

        Label annualResolution = result.get(0);
        assertThat(annualResolution.getLabel()).hasSize(2);
        assertThat(annualResolution.getLabel().get(0).getLangue()).isEqualTo("fr");
        assertThat(annualResolution.getLabel().get(0).getContenu()).isEqualTo("Annuelle");
        assertThat(annualResolution.getLabel().get(1).getLangue()).isEqualTo("en");
        assertThat(annualResolution.getLabel().get(1).getContenu()).isEqualTo("Annual");

        Label monthlyResolution = result.get(1);
        assertThat(monthlyResolution.getLabel()).hasSize(2);
        assertThat(monthlyResolution.getLabel().get(0).getLangue()).isEqualTo("fr");
        assertThat(monthlyResolution.getLabel().get(0).getContenu()).isEqualTo("Mensuelle");
        assertThat(monthlyResolution.getLabel().get(1).getLangue()).isEqualTo("en");
        assertThat(monthlyResolution.getLabel().get(1).getContenu()).isEqualTo("Monthly");
    }

    @Test
    void getTemporalResolution_shouldReturnEmptyListForEmptyInput() {
        // Given
        List<String> uris = List.of();

        // When
        List<Label> result = service.getTemporalResolution(uris);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void getTemporalResolution_shouldHandleNullLabelsInDTO() {
        // Given
        TemporalResolutionDTO dtoWithNullLabels = new TemporalResolutionDTO(
                null,  // labeltemporalResolutionLg1 = null
                null   // labeltemporalResolutionLg2 = null
        );

          when(requestProcessor.queryToFindTemporalResolutionContenu()
                .with(any(DatasetsRequestParametizer.class))
                .executeQuery()
                .singleResult(TemporalResolutionDTO.class)
                .result())
                .thenReturn(dtoWithNullLabels);

        List<String> uris = List.of("http://bauhaus/codes/frequence/A");

        // When
        List<Label> result = service.getTemporalResolution(uris);

        // Then
        assertThat(result).hasSize(1);
        Label resolution = result.get(0);
        assertThat(resolution.getLabel()).isNull();
    }

    @Test
    void getTemporalResolution_shouldHandleMissingLabelsInDTO() {
        // Given
        TemporalResolutionDTO dtoWithMissingLabels = new TemporalResolutionDTO(
                "",    // labeltemporalResolutionLg1 = vide
                null   // labeltemporalResolutionLg2 = null
        );

        when(requestProcessor.queryToFindTemporalResolutionContenu()
                .with(any(DatasetsRequestParametizer.class))
                .executeQuery()
                .singleResult(TemporalResolutionDTO.class)
                .result())
                .thenReturn(dtoWithMissingLabels);

        List<String> uris = List.of("http://bauhaus/codes/frequence/A");

        // When
        List<Label> result = service.getTemporalResolution(uris);

        // Then
        assertThat(result).hasSize(1);
        Label resolution = result.get(0);

        assertNull(resolution.getLabel());
    }


    // =========================================================
    //   getSpatialResolution
    // =========================================================

    @Test
    void getSpatialResolution_shouldReturnIdLabelsWithLocalisedTitles() {
        // Given
        SpatialResolutionDTO spatialResolution1Dto = new SpatialResolutionDTO(
                "SpatialResolution1Id" ,
                "labelSpatialResolution1Lg1",
                "labelSpatialResolution1Lg2"
        );

        SpatialResolutionDTO spatialResolution2Dto = new SpatialResolutionDTO(
                "SpatialResolution2Id",
                "labelSpatialResolution2Lg1",
                "labelSpatialResolution2Lg2"
        );

        when(requestProcessor.queryToFindSpatialResolutionContenu()
                .with(any(DatasetsRequestParametizer.class))
                .executeQuery()
                .singleResult(SpatialResolutionDTO.class)
                .result())
                .thenReturn(spatialResolution1Dto)
                .thenReturn(spatialResolution2Dto);

        List<String> uris = List.of(
                "http://bauhaus/codes/frequence/A",
                "http://bauhaus/codes/frequence/M"
        );

        // When
        List<IdLabel> result = service.getSpatialResolution(uris);

        // Then
        assertThat(result).hasSize(2);

        IdLabel firstResolution = result.get(0);
        assertThat(firstResolution.getLabel()).hasSize(2);
        assertThat(firstResolution.getLabel().get(0).getLangue()).isEqualTo("fr");
        assertThat(firstResolution.getLabel().get(0).getContenu()).isEqualTo("labelSpatialResolution1Lg1");
        assertThat(firstResolution.getLabel().get(1).getLangue()).isEqualTo("en");
        assertThat(firstResolution.getLabel().get(1).getContenu()).isEqualTo("labelSpatialResolution1Lg2");

        IdLabel secondResolution = result.get(1);
        assertThat(secondResolution.getLabel()).hasSize(2);
        assertThat(secondResolution.getLabel().get(0).getLangue()).isEqualTo("fr");
        assertThat(secondResolution.getLabel().get(0).getContenu()).isEqualTo("labelSpatialResolution2Lg1");
        assertThat(secondResolution.getLabel().get(1).getLangue()).isEqualTo("en");
        assertThat(secondResolution.getLabel().get(1).getContenu()).isEqualTo("labelSpatialResolution2Lg2");
    }

    // =========================================================
    //   getStatistiaclUnits
    // =========================================================

    @Test
    void getStaitsticalUnits_shouldReturnIdLabelsWithLocalisedTitles() {
        // Given
        StatisticalUnitDTO statisticalUnit1DTO = new StatisticalUnitDTO(
                "statisticalUnit1Id" ,
                "labelStatisticalUnit1Lg1",
                "labelStatisticalUnit1Lg2"
        );

        StatisticalUnitDTO statisticalUnit2DTO = new StatisticalUnitDTO(
                "statisticalUnit2DTO",
                "labelStatisticalUnit2Lg1",
                "labelStatisticalUnit2Lg2"
        );

        when(requestProcessor.queryToFindStatisticalUnits()
                .with(any(DatasetsRequestParametizer.class))
                .executeQuery()
                .singleResult(StatisticalUnitDTO.class)
                .result())
                .thenReturn(statisticalUnit1DTO)
                .thenReturn(statisticalUnit2DTO);

        List<String> uris = List.of(
                "http://uriStatisticalUnit1",
                "http://uriStatisticalUnit2"
        );

        // When
        List<IdLabel> result = service.getStatisticalUnits(uris);

        // Then
        assertThat(result).hasSize(2);

        IdLabel firstStatiticalUnit = result.get(0);
        assertThat(firstStatiticalUnit.getLabel()).hasSize(2);
        assertThat(firstStatiticalUnit.getLabel().get(0).getLangue()).isEqualTo("fr");
        assertThat(firstStatiticalUnit.getLabel().get(0).getContenu()).isEqualTo("labelStatisticalUnit1Lg1");
        assertThat(firstStatiticalUnit.getLabel().get(1).getLangue()).isEqualTo("en");
        assertThat(firstStatiticalUnit.getLabel().get(1).getContenu()).isEqualTo("labelStatisticalUnit1Lg2");

        IdLabel secondStatiticalUnit = result.get(1);
        assertThat(secondStatiticalUnit.getLabel()).hasSize(2);
        assertThat(secondStatiticalUnit.getLabel().get(0).getLangue()).isEqualTo("fr");
        assertThat(secondStatiticalUnit.getLabel().get(0).getContenu()).isEqualTo("labelStatisticalUnit2Lg1");
        assertThat(secondStatiticalUnit.getLabel().get(1).getLangue()).isEqualTo("en");
        assertThat(secondStatiticalUnit.getLabel().get(1).getContenu()).isEqualTo("labelStatisticalUnit2Lg2");
    }


    // =========================================================
    //   Fixtures
    // =========================================================

    private DatasetByIdDTO fullDatasetByIdDTO() {
        return new DatasetByIdDTO(
                "http://bauhaus/ds/25baaf1f",
                "25baaf1f",
                "Provisoire, jamais publiée",
                "Titre FR", "Title EN",
                "Sous-titre FR", "Subtitle EN",
                "Résumé FR", "Abstract EN",
                "Description FR", "Description EN",
                "Note FR",
                "Note EN",
                "https://example.fr/page",
                "https://example.en/page",
                "id catalogRecordCreator",
                "catalogRecordCreatorLabelLg1",
                "catalogRecordCreatorLabelLg2",
                "id catalogRecordContributor",
                "catalogRecordContributorLabelLg1",
                "catalogRecordContributorLabelLg2",
                "2024-12-09T12:00:00",
                "2024-12-09T12:00:00",
                "2024-11-01",
                "2023-05-15",
                "2.0",
                "2025-01-01",
                "2010",
                "2024",
                "Dérivé de FR", "Derived from EN",
                "DG75-F001", "Éditeur FR", "Publisher EN",
                "label Type FR", "label Type EN",
                "label Access Rights FR", "label Access Rights EN",
                "label Condidentiality Status FR", "label Condidentiality Status EN",
                "http://bauhaus/uriAccrualperiodicity",
                "idAccrualPeriodicity",
                "label Accrual Periodicity FR", "label Accrual Periodicity EN",
                "France", "France métropolitaine", "Metropolitan France",
                "code process",
                "dissemination status",
                "DD_EEC_SERIES",
                "http://bauhaus/dsd/dsd1000",
                "dsd1000",
                "DSD_1000",
                null,
                "42000",
                "12",
                "DG75-E330$Division ESPRI$ESPRI Division",
                "http://bauhaus/operations/serie/serieGeneratrice",
                "ds-source-1",
                "http://ds/related1,http://ds/related2",
                "keyWord FR", "keyWord EN",
                "http://archive/unit1",
                "temporalResolution FR, temporalResolution EN",
                null,
                null,
                "http://uri/theme1,http://uri/theme2"
        );
    }

    /** DTO avec tous les champs optionnels à null */
    private DatasetByIdDTO minimalDatasetByIdDTO() {
        return new DatasetByIdDTO(
                "http://bauhaus/ds/min", "min-id", null,
                "Titre FR", "Title EN",
                null, null,
                null, null,
                null, null,
                null, null,
                null, null,
                null, null, null, null,
                null, null, null, null,
                null, null,
                null, null,
                null, null, null,
                null, null,
                null, null,
                null, null,
                null, null,
                null, null,
                null,null,
                null, null,
                null, null,
                null, null, null, null,
                null, null,
                null, null, null, null,
                null, null,
                null, null, null,
                null,
                null,
                null, null, null, null
        );
    }

    private DatasetByIdDTO datasetByIdDTOWithCreators(String creators) {
        return new DatasetByIdDTO(
                "http://bauhaus/ds/min", "min-id", null,
                "Titre FR", "Title EN",
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null, null, creators, null,
                null,null, null, null, null, null, null, null, null
        );
    }
}