package fr.insee.rmes.magmafusion.services;

import fr.insee.rmes.magmafusion.api.requestprocessor.RequestProcessor;
import fr.insee.rmes.magmafusion.model.*;
import fr.insee.rmes.magmafusion.queries.parameters.ConceptsRequestParametizer;
import fr.insee.rmes.magmafusion.queries.parameters.DatasetsRequestParametizer;
import fr.insee.rmes.magmafusion.queries.parameters.DocumentRequestParametizer;
import fr.insee.rmes.magmafusion.queries.parameters.OperationsDocumentsRequestParametizer;
import fr.insee.rmes.magmafusion.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static fr.insee.rmes.magmafusion.utils.LocatingFieldsConverter.*;

@Slf4j
@Service
public class OperationsServiceImpl implements OperationsService {

    private static final String DOC_METHOD_CONCEPT = "http://ec.europa.eu/eurostat/simsv2/concept/DOC_METHOD";
    private static final String COLLECTION_DOCUMENTS_CONCEPT_PATH = "concepts/simsv2fr/COLLECTION_DOCUMENTS";

    private final String lg1;
    private final String lg2;
    private final String collectionDocumentsConcept;
    private final RequestProcessor requestProcessor;

    public OperationsServiceImpl(
            @Value("${fr.insee.rmes.magmafusion.lg1}") String lg1,
            @Value("${fr.insee.rmes.magmafusion.lg2}") String lg2,
            @Value("${fr.insee.rmes.magmafusion.gestion.baseURI:http://id.insee.fr/}") String baseUri,
            RequestProcessor requestProcessor
    ) {
        this.lg1 = lg1;
        this.lg2 = lg2;
        this.collectionDocumentsConcept = baseUri + COLLECTION_DOCUMENTS_CONCEPT_PATH;
        this.requestProcessor = requestProcessor;
    }



    @Override
    public Serie convertSeriesDTOToSerieById(SeriesDTO dto) {
        Serie serieById = new Serie();
        try {
            serieById.setSeriesId(dto.seriesId());
            serieById.setUri(dto.series());
            serieById.setDateCreation(dto.created() != null ? dto.created() : null);
            serieById.setDateMiseAJour(dto.modified() != null ? dto.modified() : null);
            serieById.setStatutValidation(dto.validationState());

            serieById.setLabel(buildLocalisedLabels(
                    dto.seriesLabelLg1(),
                    dto.seriesLabelLg2(),
                    lg1,lg2));

            serieById.setAltLabel(buildLocalisedLabels(
                    dto.seriesAltLabelLg1(),
                    dto.seriesAltLabelLg2(),
                    lg1,lg2));

            serieById.setResume(buildLocalisedLabels(
                    dto.seriesAbstractLg1(),
                    dto.seriesAbstractLg2(),
                    lg1,lg2));

            serieById.setNoteHistorique(buildLocalisedLabels(
                    dto.seriesHistoryNoteLg1(),
                    dto.seriesHistoryNoteLg2(),
                    lg1, lg2));

            if (StringUtils.hasText(dto.type())) {
                IdUriLabel type = new IdUriLabel();
                type.setId(dto.typeID());
                type.setUri(URI.create(dto.type()));
                type.setLabel(buildLocalisedLabels(
                        dto.typeLabelLg1(),
                        dto.typeLabelLg2(),
                        lg1,lg2));
                serieById.setType(type);
            }

            if (StringUtils.hasText(dto.periodicity())) {
                IdUriLabel frequence = new IdUriLabel();
                frequence.setId(dto.periodicityId());
                frequence.setUri(URI.create(dto.periodicity()));
                frequence.setLabel(buildLocalisedLabels(
                        dto.periodicityLabelLg1(),
                        dto.periodicityLabelLg2(),
                        lg1,lg2));
                serieById.setFrequenceCollecte(frequence);
            }

            if (StringUtils.hasText(dto.families())) {
                serieById.setFamille(parseFamille(dto.families()));
            }

            if (StringUtils.hasText(dto.sims())) {
                IdUri rapportQualite = new IdUri();
                rapportQualite.setId(dto.simsId());
                rapportQualite.setUri(URI.create(dto.sims()));
                serieById.setRapportQualite(rapportQualite);
            }

        serieById.setSeriesPrecedentes(parseIdUriLabelList(dto.previousSeries()));
        serieById.setSeriesSuivantes(parseIdUriLabelList(dto.nextSeries()));
        serieById.setSeriesLiees(parseIdUriLabelList(dto.seeAlsoSeries()));
        serieById.setOperations(parseIdUriLabelAltLabelMillesimeList(dto.operations()));
        serieById.setIndicateurs(parseIdUriLabelList(dto.indicators()));
        serieById.setProprietaires(parseIdUriLabelList(dto.creators()));
        serieById.setOrganismesResponsables(parseIdUriLabelList(dto.publishers()));
        serieById.setPartenaires(parseIdUriLabelList(dto.contributors()));
        serieById.setServicesCollecteurs(parseIdUriLabelList(dto.dataCollectors()));

            return serieById;
        } catch (Exception e) {
            log.error("Unexpected error while processing SeriesDTO id: {} ", dto.seriesId(), e);
            throw  e;
        }
    }

    @Override
    public Operation convertOperationDTOToOperation(OperationDTO dto) {
        Operation operation = new Operation();
        try {
            operation.setId(dto.operationId());
            operation.setUri(dto.operation());
            operation.setMillesime(dto.temporal());
            operation.setDateCreation(dto.created() != null ? dto.created() : null);
            operation.setDateMiseAJour(dto.modified() != null ? dto.modified() : null);
            operation.setStatutValidation(dto.validationState());

            operation.setLabel(buildLocalisedLabels(
                    dto.operationLabelLg1(),
                    dto.operationLabelLg2(),
                    lg1,lg2));

            operation.setAltLabel(buildLocalisedLabels(
                    dto.operationAltLabelLg1(),
                    dto.operationAltLabelLg2(),
                    lg1,lg2));

            if (StringUtils.hasText(dto.series())) {
                SerieRef serie = new SerieRef();
                serie.setId(dto.seriesId());
                serie.setUri(dto.series());
                serie.setLabel(buildLocalisedLabels(
                        dto.seriesLabelLg1(),
                        dto.seriesLabelLg2(),
                        lg1,lg2));
                operation.setSerie(serie);
            }

            if (StringUtils.hasText(dto.simsId())) {
                IdUri rapportQualite = new IdUri();
                rapportQualite.setId(dto.simsId());
                rapportQualite.setUri(URI.create(dto.sims()));
                operation.setRapportQualite(rapportQualite);
            }

            return operation;
        } catch (Exception e) {
            log.error("Unexpected error while converting operation DTO id: {} to operation ", dto.operationId(), e);
            throw e;
        }
    }

    @Override
    public List<SeriesForList> convertSeriesDTOsToSeriesForList(List<SeriesForListDTO> dtos) {
        return dtos.stream().map(this::convertSeriesDTOToSeriesItem).toList();
    }

    private SeriesForList convertSeriesDTOToSeriesItem(SeriesForListDTO dto) {
        SeriesForList serieById = new SeriesForList();
        serieById.theme(null);
        try {
            serieById.setSeriesId(dto.seriesId());
            serieById.setUri(dto.series());
            serieById.setLabel(buildLocalisedLabels(
                    dto.seriesLabelLg1(),
                    dto.seriesLabelLg2(),
                    lg1,lg2
            ));
            serieById.setAltLabel(buildLocalisedLabels(
                    dto.seriesAltLabelLg1(),
                    dto.seriesAltLabelLg2(),
                    lg1,lg2
            ));
            if (StringUtils.hasText(dto.type())) {
                IdUriLabel type = new IdUriLabel();
                type.setId(dto.typeID());
                type.setUri(URI.create(dto.type()));
                type.setLabel(buildLocalisedLabels(
                        dto.typeLabelLg1(),
                        dto.typeLabelLg2(),
                        lg1,lg2));
                serieById.setType(type);
            }
            if (StringUtils.hasText(dto.themes())) {
                List<String> urisThemes = List.of(dto.themes().split(","));
                List<Theme> themesList = getThemes(urisThemes);
                serieById.setTheme(themesList);
            }
            return serieById;
        } catch (Exception e){
            log.error("Unexpected error while converting series DTO id: {} for list", dto.seriesId(), e);
            throw  e;
        }

    }

    protected List<Theme> getThemes(List<String> urisThemes) {
        List<Theme> themes = new ArrayList<>();
        for (String uriConcept : urisThemes) {
            try {
                Theme themeLabel = new Theme();
                themeLabel.setUri(uriConcept);
                ThemeDTO themeDTO = this.requestProcessor.queryToFindThemes()
                        .with(ConceptsRequestParametizer.ofUri(uriConcept))
                        .executeQuery()
                        .singleResult(ThemeDTO.class)
                        .result();
                if (themeDTO != null) {
                    List<LocalisedContenu> themeTitles = buildLocalisedLabels(
                            themeDTO.labelThemeLg1(),
                            themeDTO.labelThemeLg2(),
                            lg1, lg2
                    );
                    themeLabel.setLabel(themeTitles);
                    themeLabel.setUri(themeDTO.uri());
                    themes.add(themeLabel);
                }
            } catch (Exception e){
                log.error("Failed to fetch themes for URI: {}. Error: {}", uriConcept, e.getMessage(), e);
            }
        }
        return themes;
    }

    private IdUriLabel parseFamille(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String[] parts = raw.split("\\$", -1);
        IdUriLabel famille = new IdUriLabel();
        famille.setId(parts.length > 0 ? parts[0] : null);
        String uriStr = parts.length > 1 ? parts[1] : null;
        famille.setUri(StringUtils.hasText(uriStr) ? URI.create(uriStr) : null);
        famille.setLabel(buildLocalisedLabels(
                parts.length > 2 ? parts[2] : null,
                parts.length > 3 ? parts[3] : null,
                lg1,lg2));
        return famille;
    }


    @Override
    public Indicateur convertIndicateurDTOToIndicateur(IndicateurDTO dto) {
        Indicateur indicateur = new Indicateur();
        try {
            indicateur.setRapportQualite(null);
            indicateur.setSeriesContributrices(null);
            indicateur.setSeriesLiees(null);
            indicateur.setIndicateursLies(null);
            indicateur.setDateCreation(null);
            indicateur.setDateMiseAJour(null);
            indicateur.setProprietaires(null);
            indicateur.setOrganismesResponsables(null);
            indicateur.setPartenaires(null);
            indicateur.setId(dto.indicatorId());
            indicateur.setUri(dto.indicator());
            indicateur.setDateCreation(dto.created() != null ? dto.created().toString() : null);
            indicateur.setDateMiseAJour(dto.modified() != null ? dto.modified().toString() : null);
            indicateur.setStatuValidation(dto.validationState());

            indicateur.setLabel(buildLocalisedLabels(
                    dto.indicatorLabelLg1(),
                    dto.indicatorLabelLg2(),
                    lg1,lg2));

            indicateur.setAltLabel(buildLocalisedLabels(
                    dto.indicatorAltLabelLg1(),
                    dto.indicatorAltLabelLg2(),
                    lg1,lg2));

            indicateur.setResume(buildLocalisedLabels(
                    dto.indicatorAbstractLg1(),
                    dto.indicatorAbstractLg2(),
                    lg1,lg2));

            indicateur.setNoteHistorique(buildLocalisedLabels(
                    dto.indicatorHistoryNoteLg1(),
                    dto.indicatorHistoryNoteLg2(),
                    lg1,lg2));

            if (dto.periodicity() != null && !dto.periodicity().isBlank()) {
                IdUriLabel frequence = new IdUriLabel(dto.periodicityId());
                frequence.setUri(toUri(dto.periodicity()));
                frequence.setLabel(buildLocalisedLabels(
                        dto.periodicityLabelLg1(),
                        dto.periodicityLabelLg2(),
                        lg1,lg2));
                indicateur.setFrequenceCollecte(frequence);
            }

            if (dto.simsId() != null && !dto.simsId().isBlank()) {
                IdUri rapportQualite = new IdUri();
                rapportQualite.setId(dto.simsId());
                rapportQualite.setUri(URI.create(dto.sims()));
                indicateur.setRapportQualite(rapportQualite);
            }

            indicateur.setSeriesContributrices(parseIdUriLabelList(dto.wasGeneratedBySeries()));
            indicateur.setSeriesLiees(parseIdUriLabelList(dto.seeAlsoSeries()));
            indicateur.setIndicateursLies(parseIdUriLabelList(dto.seeAlsoIndicators()));
            indicateur.setProprietaires(parseIdUriLabelList(dto.creators()));
            indicateur.setOrganismesResponsables(parseIdUriLabelList(dto.publishers()));
            indicateur.setPartenaires(parseIdUriLabelList(dto.contributors()));

            return indicateur;
        } catch (Exception e) {
            log.error("Unexpected error while converting indicateur DTO id: {} to indicateur", dto.indicatorId(), e);
            throw e;
        }

    }

    private List<IdUriLabel> parseIdUriLabelList(String raw) {
        List<IdUriLabel> list = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return null;
        }

        for (String item : raw.split("\\|")) {
            IdUriLabel ref = parseIdUriLabelItem(item);
            if (ref != null) {
                list.add(ref);
            }
        }
        return list;
    }

    private IdUriLabel parseIdUriLabelItem(String item) {
        String[] parts = item.split("\\$", -1);
        String id = parts.length > 0 ? parts[0] : null;

        if (id == null || id.isBlank()) {
            return null;
        }

        IdUriLabel ref = new IdUriLabel(id);

        setUriIfPresentForIdUriLabel(ref, parts);
        setLabelIfPresentForIdUriLabel(ref, parts);

        return ref;
    }

    private void setUriIfPresentForIdUriLabel(IdUriLabel ref, String[] parts) {
        if (parts.length > 1 && !parts[1].isBlank()) {
            ref.setUri(toUri(parts[1]));
        }
    }

    private void setLabelIfPresentForIdUriLabel(IdUriLabel ref, String[] parts) {
        ref.setLabel(buildLocalisedLabels(
                parts.length > 2 ? parts[2] : null,
                parts.length > 3 ? parts[3] : null,
                lg1, lg2));
    }


    private List<IdUriLabelAltLabelMillesime> parseIdUriLabelAltLabelMillesimeList(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }

        List<IdUriLabelAltLabelMillesime> list = new ArrayList<>();
        for (String item : raw.split("\\|")) {
            IdUriLabelAltLabelMillesime ref = parseItem(item);
            if (ref != null) {
                list.add(ref);
            }
        }
        return list;
    }

    private IdUriLabelAltLabelMillesime parseItem(String item) {
        String[] parts = item.split("\\$", -1);
        String id = parts.length > 0 ? parts[0] : null;

        if (id == null || id.isBlank()) {
            return null;
        }

        IdUriLabelAltLabelMillesime ref = new IdUriLabelAltLabelMillesime(id);

        setUriIfPresentForIdUriLabelMillesime(ref, parts);
        setLabelIfPresentForIdUriLabelMillesime(ref, parts);
        setAltLabelIfPresentForIdUriLabelMillesime(ref, parts);
        setMillesimeIfPresentForIdUriLabelMillesime(ref, parts);

        return ref;
    }

    private void setUriIfPresentForIdUriLabelMillesime(IdUriLabelAltLabelMillesime ref, String[] parts) {
        if (parts.length > 1 && !parts[1].isBlank()) {
            ref.setUri(toUri(parts[1]));
        }
    }

    private void setLabelIfPresentForIdUriLabelMillesime(IdUriLabelAltLabelMillesime ref, String[] parts) {
        ref.setLabel(buildLocalisedLabels(
                parts.length > 2 ? parts[2] : null,
                parts.length > 3 ? parts[3] : null,
                lg1, lg2));
    }

    private void setAltLabelIfPresentForIdUriLabelMillesime(IdUriLabelAltLabelMillesime ref, String[] parts) {
        ref.setAltLabel(buildLocalisedLabels(
                parts.length > 4 ? parts[4] : null,
                parts.length > 5 ? parts[5] : null,
                lg1, lg2));
    }

    private void setMillesimeIfPresentForIdUriLabelMillesime(IdUriLabelAltLabelMillesime ref, String[] parts) {
        if (parts.length > 6 && !parts[6].isBlank()) {
            ref.setMillesime(parts[6]);
        }
    }

    private URI toUri(String uriString) {
        if (uriString == null || uriString.isBlank()) {
            return null;
        }
        try {
            return URI.create(uriString);
        } catch (IllegalArgumentException _) {
            log.warn("Invalid URI string: '{}'", uriString);
            return null;
        }
    }


    @Override
    public RapportQualite convertDTOToRapportQualite(RapportQualiteDTO rapportQualiteDTO) {
        RapportQualite rapportQualite = new RapportQualite();
        try {
            rapportQualite.setId(rapportQualiteDTO.id());
            rapportQualite.setUri(URI.create(rapportQualiteDTO.uri()));
            List<LocalisedContenu> label = buildLocalisedLabels(
                    rapportQualiteDTO.labelLg1(),
                    rapportQualiteDTO.labelLg2(),
                    lg1,lg2);
            rapportQualite.setLabel(label);

            rapportQualite.setRubriques(null);

            if (rapportQualiteDTO.rubriqueDTOList() != null) {
                for (RubriqueDTO rubDTO : rapportQualiteDTO.rubriqueDTOList()) {
                    addRubriqueToRapportQualite(rapportQualiteDTO, rubDTO, rapportQualite);
                }
            }

            return rapportQualite;
        } catch (Exception e){
            log.error("Unexpected error while converting rapport qualite DTO id: {} ", rapportQualiteDTO.id(), e);
            throw e;
        }

    }

    private void addRubriqueToRapportQualite(RapportQualiteDTO rapportQualiteDTO, RubriqueDTO rubDTO, RapportQualite rapportQualite) {
        try {
            Rubrique rubrique = convertRubrique(rubDTO, rapportQualite);
            if (rubrique != null) {
                rapportQualite.addRubriquesItem(rubrique);
            }
        } catch (Exception e) {
            log.error("Failed to convert RubriqueDTO id: {} for rapport {}. Error : {}",
                    rubDTO != null ? rubDTO.id() : "null",
                    rapportQualiteDTO.id(), e.getMessage(), e);
        }
    }

    private Rubrique convertRubrique(RubriqueDTO rubriqueDTO, RapportQualite rapportQualite) {
        Rubrique rubrique = createRubrique(rubriqueDTO);

        List<LocalisedContenu> titre = buildLocalisedLabels(
                rubriqueDTO.titreLg1(),
                rubriqueDTO.titreLg2(),
                lg1,lg2);
        rubrique.setTitre(titre);


        switch (rubriqueDTO.type()) {
            case "DATE":
                rubrique.setDate(rubriqueDTO.valeurSimple());
                break;
            case "CODE_LIST":
                rubrique = addCodeList(rubriqueDTO, rubrique, rapportQualite);
                break;
            case "RICH_TEXT":
                addRichText(rubriqueDTO, rubrique, rapportQualite);
                break;
            case "TEXT":
                List<LocalisedContenu> label = buildLocalisedLabels(
                        rubriqueDTO.labelLg1(),
                        rubriqueDTO.labelLg2(),
                        lg1,lg2);
                rubrique.setLabel(label);
                break;
            case "GEOGRAPHY":
                rubrique.setTerritoire(createUriLabel(rubriqueDTO, rubriqueDTO.geoUri()));
                break;
            case "ORGANIZATION":
                rubrique.setOrganisme(createUriLabel(rubriqueDTO, rubriqueDTO.organisationUri()));
                break;
            default:
                log.warn("type of rubrique unknown or null : {}", rubriqueDTO.type());
                break;
        }
        return rubrique;
    }

    private static Rubrique createRubrique(RubriqueDTO rubriqueDTO) {
        Rubrique rubrique = new Rubrique();
        rubrique.setId(rubriqueDTO.id());
        rubrique.setUri(rubriqueDTO.uri());
        rubrique.setIdParent(rubriqueDTO.idParent());
        rubrique.setType(rubriqueDTO.type());
        rubrique.setLabel(null);
        rubrique.setContenus(null);
        rubrique.setCodes(null);
        return rubrique;
    }

    private IdUriLabel createUriLabel(RubriqueDTO rubriqueDTO, String uri) {
        IdUriLabel rubriqueWithIdUriLabel = new IdUriLabel();
        rubriqueWithIdUriLabel.setId(rubriqueDTO.valeurSimple());
        rubriqueWithIdUriLabel.setUri(URI.create(uri));
        List<LocalisedContenu> label = buildLocalisedLabels(
                rubriqueDTO.labelObjLg1(),
                rubriqueDTO.labelObjLg2(),
                lg1,lg2);
        rubriqueWithIdUriLabel.setLabel(label);
    return rubriqueWithIdUriLabel;
    }

    private void addRichText(RubriqueDTO rubriqueDTO, Rubrique rubrique, RapportQualite rapportQualite) {
        Contenu contenuLg1 = new Contenu();
        contenuLg1.setDocuments(null);
        if (StringUtils.hasText(rubriqueDTO.labelLg1())) {
            contenuLg1.setTexte(rubriqueDTO.labelLg1());
        } else {
            contenuLg1.setTexte("");
        }
        contenuLg1.setLangue(lg1);
        if (Boolean.TRUE.equals(rubriqueDTO.hasDocLg1())) {
            contenuLg1.setDocuments(findDocuments(rapportQualite.getId(), rubriqueDTO.id(), lg1));
        }
        rubrique.addContenusItem(contenuLg1);

        if (isConditionForContenuLg2(rubriqueDTO)) {
            Contenu contenuLg2 = new Contenu();
            contenuLg2.setDocuments(null);
            if (StringUtils.hasText(rubriqueDTO.labelLg2())) {
                contenuLg2.setTexte(rubriqueDTO.labelLg2());
            } else {
                contenuLg2.setTexte("");
            }
            contenuLg2.setLangue(lg2);
            if (Boolean.TRUE.equals(rubriqueDTO.hasDocLg2())) {
                contenuLg2.setDocuments(findDocuments(rapportQualite.getId(), rubriqueDTO.id(), lg2));
            }
            rubrique.addContenusItem(contenuLg2);
        }
    }

    private static boolean isConditionForContenuLg2(RubriqueDTO rubriqueDTO) {
        return rubriqueDTO.hasDocLg2() != null &&
                (StringUtils.hasText(rubriqueDTO.labelLg2()) || rubriqueDTO.hasDocLg2());
    }

    private List<Document> findDocuments(String rapportQualiteId, String rubriqueDTOId, String lang) {
        try {
            List<DocumentDTO> documentsDTO = this.requestProcessor.queryToFindDocuments()
                    .with(new OperationsDocumentsRequestParametizer(rapportQualiteId, rubriqueDTOId, lang))
                    .executeQuery()
                    .listResult(DocumentDTO.class)
                    .result();
            List<Document> documents = new ArrayList<>();
            for (DocumentDTO documentDTO : documentsDTO) {
                documents.add(convertDocumentDTOToDocument(documentDTO));
            }
            return documents;
        } catch (Exception e){
            log.error("Failed to find documents for rubrique id {} rapport Qualite id {}. Error: {}",
                    rubriqueDTOId, rapportQualiteId,
                    e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    @Override
    public Document findDocumentByUri(String uri) {
        DocumentDTO documentDTO = this.requestProcessor.queryToFindDocument()
                .with(new DocumentRequestParametizer(uri))
                .executeQuery()
                .singleResult(DocumentDTO.class)
                .result();
        return documentDTO == null ? null : convertDocumentDTOToDocument(documentDTO);
    }

    private Document convertDocumentDTOToDocument(DocumentDTO documentDTO) {
        Document document = new Document();
        document.setUri(documentDTO.uri());
        document.label(buildLocalisedLabels(
                documentDTO.labelLg1(),
                documentDTO.labelLg2(),
                lg1,lg2));
        document.commentaire(buildLocalisedLabels(
                documentDTO.commentLg1(),
                documentDTO.commentLg2(),
                lg1,lg2));
        document.setDateMiseAJour(documentDTO.dateMiseAJour());
        document.setLangue(documentDTO.langue());
        document.setTaille(FileSizeFormatter.humanReadable(documentDTO.taille()));
        document.setType(findDocumentType(documentDTO.uri()));
        document.setUrl(documentDTO.url());
        return document;
    }

    private Document.TypeEnum findDocumentType(String uri) {
        List<DocumentConceptDTO> concepts = this.requestProcessor.queryToFindDocumentRubricConcepts()
                .with(new DocumentRequestParametizer(uri))
                .executeQuery()
                .listResult(DocumentConceptDTO.class)
                .result();
        if (concepts == null || concepts.size() != 1) {
            return Document.TypeEnum.OTHER;
        }
        String concept = concepts.getFirst().concept();
        if (DOC_METHOD_CONCEPT.equals(concept)) {
            return Document.TypeEnum.DOC_METHOD;
        }
        if (collectionDocumentsConcept.equals(concept)) {
            return Document.TypeEnum.COLLECTION_DOCUMENTS;
        }
        return Document.TypeEnum.OTHER;
    }

    private Rubrique addCodeList(RubriqueDTO rubriqueDTO, Rubrique rubrique, RapportQualite rapportQualite) {
        IdUriLabel rubriqueCodeList = new IdUriLabel();
        rubriqueCodeList.setId(rubriqueDTO.valeurSimple());
        rubriqueCodeList.setUri(URI.create(rubriqueDTO.codeUri()));
        rubriqueCodeList.setLabel(buildLocalisedLabels(
                rubriqueDTO.labelObjLg1(),
                rubriqueDTO.labelObjLg2(),
                lg1,lg2));

        if (rapportQualite.getRubriques() != null) {
            boolean rubricExist = rapportQualite.getRubriques().stream()
                    .filter(Objects::nonNull)
                    .anyMatch(r -> r.getId().equals(rubriqueDTO.id()));

            if (rubricExist) {
                Rubrique existingRubric = rapportQualite.getRubriques().stream()
                        .filter(r -> r.getId().equals(rubriqueDTO.id()))
                        .findFirst()
                        .orElseThrow();
                existingRubric.addCodesItem(rubriqueCodeList);
                return null;
            }
        }
        rubrique.addCodesItem(rubriqueCodeList);
        return rubrique;
    }
}