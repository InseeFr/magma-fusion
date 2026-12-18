package fr.insee.rmes.magmafusion.queries;

public class QueryPathList {

    private QueryPathList() {
    }

    public static final String SERIE_BY_ID = "seriesOperations/getSerieById.ftlh";
    public static final String OPERATION_BY_CODE = "seriesOperations/getOperationByCode.ftlh";
    public static final String ALL_SERIES = "seriesOperations/getAllSeries.ftlh";
    public static final String INDICATOR_BY_ID = "seriesOperations/getIndicatorById.ftlh";
    public static final String RAPPORT_QUALITE = "seriesOperations/getDocumentationTitleByIdSims.ftlh";
    public static final String RUBRIQUES = "seriesOperations/getDocumentationRubricsByIdSims.ftlh";
    public static final String DOCUMENTS = "seriesOperations/getDocumentsQueryByIdSimsIdRubric.ftlh";
    public static final String DOCUMENT = "seriesOperations/getDocumentByUri.ftlh";
    public static final String DOCUMENT_RUBRIC_CONCEPTS = "seriesOperations/getDocumentRubricConcepts.ftlh";

    public static final String ALL_DATASETS = "datasets/getListDatasets.ftlh";
    public static final String DATASET_BY_ID = "datasets/getDatasetById.ftlh";
    public static final String DATASET_TEMPORAL_RESOLUTION = "datasets/getDatasetByIdTemporalResolution.ftlh";
    public static final String DATASET_SPATIAL_RESOLUTION = "datasets/getDatasetByIdSpatialResolution.ftlh";
    public static final String DATASET_STATISTICAL = "datasets/getDatasetByIdStatisticalUnit.ftlh";

    public static final String DATASET_A_ETE_GENERE_PAR = "datasets/getDatasetByIdAEteGenerePar.ftlh";
    public static final String DISTRIBUTIONS_BY_DATASET_ID = "datasets/getDistributionsById.ftlh";

    public static final String ASCENDANTS_OR_DESCENDANTS = "geographie/getAscendantsOrDescendantsByCodeTypeDate.ftlh";
    public static final String CONCEPT = "concepts/getConceptByCode.ftlh";
    public static final String CONCEPTS = "concepts/getConceptsByLabelOrCollection.ftlh";
    public static final String NEARBY_CONCEPTS = "concepts/getLinkedConceptsQuery.ftlh";
    public static final String THEMES = "concepts/getTheme.ftlh";

    public static final String INTITULES_ALTERNATIFS = "concepts/getConceptIntitulesAlternatifs.ftlh";
    public static final String TERRITOIRE = "geographie/getTerritoireByCodeDateNomCommune.ftlh";
    public static final String COMMUNE_CANTONS = "geographie/getCommuneCantonsByCodeDate.ftlh";
    public static final String CANTON_COMMUNES = "geographie/getCantonCommunesByCodeDate.ftlh";
    public static final String PRECEDENTS = "geographie/getPreviousOrNextByCodeTypeDate.ftlh";
    public static final String PROJETES = "geographie/getProjectionByCodeTypeDate.ftlh";
    public static final String IRIS_FAUX_IRIS = "geographie/getIrisByCodeDate.ftlh";
    public static final String IRIS_LIST = "geographie/getIrisList.ftlh";
    public static final String ASCENDANTS_FAUX_IRIS = "geographie/getAscendantsFauxIrisByCodeTypeDate.ftlh";
    public static final String LIEN_COMMUNE_IRIS = "geographie/hasIrisDescendant.ftlh";
    public static final String LIEN_PAYS = "geographie/getPays.ftlh";
    public static final String DESCENDANTS_PAYS = "geographie/getPaysDescendants.ftlh";
    public static final String PAYS_PRECEDENTS = "geographie/getPaysPrecedents.ftlh";
    public static final String PAYS_SUIVANTS = "geographie/getPaysSuivants.ftlh";
    public static final String TERRITOIRES_LIES = "geographie/getTerritoiresLies.ftlh";

    public static final String NOMENCLATURE = "classifications/getClassification.ftlh";
    public static final String NOMENCLATURE_NIVEAUX = "classifications/getLevelsClassification.ftlh";
    public static final String NOMENCLATURE_BY_NIVEAU = "classifications/getClassificationByNiveau.ftlh";
    public static final String NOMENCLATURE_BY_CODE = "classifications/getClassificationByCode.ftlh";
    public static final String NOMENCLATURES = "classifications/getListNomenclatures.ftlh";
}
