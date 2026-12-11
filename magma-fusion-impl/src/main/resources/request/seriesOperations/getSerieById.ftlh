SELECT ?seriesId  ?uri
?seriesLabelLg1 ?seriesLabelLg2 ?seriesAltLabelLg1 ?seriesAltLabelLg2 ?temporal
?seriesAbstractLg1 ?seriesAbstractLg2 ?seriesHistoryNoteLg1 ?seriesHistoryNoteLg2
?type ?typeID ?typeLabelLg1 ?typeLabelLg2
?periodicity ?periodicityId ?periodicityLabelLg1 ?periodicityLabelLg2
?families
?seeAlsoSeries ?previousSeries ?nextSeries
?operations ?indicators
?sims ?simsId
?created ?modified
?creators ?publishers ?contributors ?dataCollectors
?validationState
?themes
WHERE {
	BIND('${idSeries}' AS ?seriesId)
	# NB: pour l'instant, les variables de langue ne sont pas reportées dans les sous-requêtes
	BIND('${LG1}' AS ?lg1)
	BIND('${LG2}' AS ?lg2)

	# Une série est une StatisticalOperationSeries
	?uri a insee:StatisticalOperationSeries .
	# Pas de notation, donc utilisation de ce filtre pour sélectionner la bonne série
	FILTER(STRAFTER(STR(?uri),'/operations/serie/') = ?seriesId)

	#Infos sur la série elle-même (tout en OPTIONAL pour éviter les problèmes)
	#Labels
	OPTIONAL {?uri skos:prefLabel ?seriesLabelLg1 . FILTER (lang(?seriesLabelLg1) = ?lg1)}
	OPTIONAL {?uri skos:prefLabel ?seriesLabelLg2 . FILTER (lang(?seriesLabelLg2) = ?lg2)}
	#Alt labels
	OPTIONAL {?uri skos:altLabel ?seriesAltLabelLg1 . FILTER (lang(?seriesAltLabelLg1) = ?lg1)}
	OPTIONAL {?uri skos:altLabel ?seriesAltLabelLg2 . FILTER (lang(?seriesAltLabelLg2) = ?lg2)}
	#Abstract
	OPTIONAL {?uri dcterms:abstract ?seriesAbstractLg1 . FILTER (lang(?seriesAbstractLg1) = ?lg1)}
	OPTIONAL {?uri dcterms:abstract ?seriesAbstractLg2 . FILTER (lang(?seriesAbstractLg2) = ?lg2)}
	#HistoryNote
	OPTIONAL {?uri skos:historyNote ?seriesHistoryNoteLg1 . FILTER (lang(?seriesHistoryNoteLg1) = ?lg1)}
	OPTIONAL {?uri skos:historyNote ?seriesHistoryNoteLg2 . FILTER (lang(?seriesHistoryNoteLg2) = ?lg2)}
	#Type
	OPTIONAL {
		?uri dcterms:type ?type .
		OPTIONAL {?type skos:notation ?typeID}
		OPTIONAL {?type skos:prefLabel ?typeLabelLg1 . FILTER (LANG(?typeLabelLg1) = ?lg1)}
		OPTIONAL {?type skos:prefLabel ?typeLabelLg2 . FILTER (LANG(?typeLabelLg2) = ?lg2)}
	}
	#Periodicity
	OPTIONAL {
		?uri dcterms:accrualPeriodicity ?periodicity .
		OPTIONAL {?periodicity skos:notation ?periodicityId}
		OPTIONAL{?periodicity skos:prefLabel ?periodicityLabelLg1 . FILTER (lang(?periodicityLabelLg1) = ?lg1)}
		OPTIONAL{?periodicity skos:prefLabel ?periodicityLabelLg2 . FILTER (lang(?periodicityLabelLg2) = ?lg2)}
	}

	# Autres objets liés à la série
	#Famille
	OPTIONAL {
		SELECT DISTINCT ?uri (CONCAT(STR(?familyId), '$', STR(?family), '$', COALESCE(?familyLabelLg1, ''), '$', COALESCE(?familyLabelLg2, '')) AS ?families)
		WHERE {
			?family a insee:StatisticalOperationFamily ; (dcterms:hasPart|^dcterms:isPartOf) ?uri .
			BIND(STRAFTER(STR(?family),'/operations/famille/') AS ?familyId ) .
			OPTIONAL {?family skos:prefLabel ?familyLabelLg1 . FILTER (lang(?familyLabelLg1) = '${LG1}')}
			OPTIONAL {?family skos:prefLabel ?familyLabelLg2 . FILTER (lang(?familyLabelLg2) = '${LG2}')}
		}
	}
	#Séries voir aussi
	OPTIONAL {
		SELECT ?uri (GROUP_CONCAT(DISTINCT CONCAT(STR(?seeAlsoSerieId), '$', STR(?seeAlsoSerie), '$', COALESCE(?seeAlsoSerieLabelLg1, ''), '$', COALESCE(?seeAlsoSerieLabelLg2, '')) ; SEPARATOR='|') AS ?seeAlsoSeries)
		WHERE {
			?seeAlsoSerie a insee:StatisticalOperationSeries ; (^rdfs:seeAlso|rdfs:seeAlso) ?uri .
			BIND(STRAFTER(STR(?seeAlsoSerie),'/operations/serie/') AS ?seeAlsoSerieId ) .
			OPTIONAL {?seeAlsoSerie skos:prefLabel ?seeAlsoSerieLabelLg1 . FILTER (lang(?seeAlsoSerieLabelLg1) = '${LG1}')}
			OPTIONAL {?seeAlsoSerie skos:prefLabel ?seeAlsoSerieLabelLg2 . FILTER (lang(?seeAlsoSerieLabelLg2) = '${LG2}')}
		}
		GROUP BY ?uri
	}
	#Séries précédentes
	OPTIONAL {
		SELECT ?uri (GROUP_CONCAT(DISTINCT CONCAT(STR(?previousSerieId), '$', STR(?previousSerie), '$', COALESCE(?previousSerieLabelLg1, ''), '$', COALESCE(?previousSerieLabelLg2, '')) ; SEPARATOR='|') AS ?previousSeries)
		WHERE {
			?previousSerie a insee:StatisticalOperationSeries ; (^dcterms:replaces|dcterms:isReplacedBy) ?uri .
			BIND(STRAFTER(STR(?previousSerie),'/operations/serie/') AS ?previousSerieId ) .
			OPTIONAL {?previousSerie skos:prefLabel ?previousSerieLabelLg1 . FILTER (lang(?previousSerieLabelLg1) = '${LG1}')}
			OPTIONAL {?previousSerie skos:prefLabel ?previousSerieLabelLg2 . FILTER (lang(?previousSerieLabelLg2) = '${LG2}')}
		}
		GROUP BY ?uri
	}
	#Séries suivantes
	OPTIONAL {
		SELECT ?uri (GROUP_CONCAT(DISTINCT CONCAT(STR(?nextSerieId), '$', STR(?nextSerie), '$', COALESCE(?nextSerieLabelLg1, ''), '$', COALESCE(?nextSerieLabelLg2, '')) ; SEPARATOR='|') AS ?nextSeries)
		WHERE {
			?nextSerie a insee:StatisticalOperationSeries ; (dcterms:replaces|^dcterms:isReplacedBy) ?uri .
			BIND(STRAFTER(STR(?nextSerie),'/operations/serie/') AS ?nextSerieId ) .
			OPTIONAL {?nextSerie skos:prefLabel ?nextSerieLabelLg1 . FILTER (lang(?nextSerieLabelLg1) = '${LG1}')}
			OPTIONAL {?nextSerie skos:prefLabel ?nextSerieLabelLg2 . FILTER (lang(?nextSerieLabelLg2) = '${LG2}')}
		}
		GROUP BY ?uri
	}
	#Opérations
	OPTIONAL {
		SELECT ?uri (GROUP_CONCAT(DISTINCT CONCAT(STR(?operationId), '$', STR(?operation), '$', COALESCE(?operationLabelLg1, ''), '$', COALESCE(?operationLabelLg2, ''), '$', COALESCE(?operationAltLabelLg1, ''), '$', COALESCE(?operationAltLabelLg2, ''), '$', COALESCE(STR(?temporal), '')) ; SEPARATOR='|') AS ?operations)
		WHERE {
			?operation a insee:StatisticalOperation ; (^dcterms:hasPart|dcterms:isPartOf) ?uri .
			BIND(STRAFTER(STR(?operation),'/operations/operation/') AS ?operationId ) .
			OPTIONAL {?operation skos:prefLabel ?operationLabelLg1 . FILTER (lang(?operationLabelLg1) = '${LG1}')}
			OPTIONAL {?operation skos:prefLabel ?operationLabelLg2 . FILTER (lang(?operationLabelLg2) = '${LG2}')}
        	OPTIONAL {?operation skos:altLabel ?operationAltLabelLg1 . FILTER (lang(?operationAltLabelLg1) = '${LG1}')}
        	OPTIONAL {?operation skos:altLabel ?operationAltLabelLg2 . FILTER (lang(?operationAltLabelLg2) = '${LG2}')}
            OPTIONAL {?operation dcterms:temporal ?temporal}
		}
		GROUP BY ?uri
	}
	#Indicateurs
	OPTIONAL {
		SELECT ?uri (GROUP_CONCAT(DISTINCT CONCAT(STR(?indicatorId), '$', STR(?indicator), '$', COALESCE(?indicatorLabelLg1, ''), '$', COALESCE(?indicatorLabelLg2, '')) ; SEPARATOR='|') AS ?indicators)
		WHERE {
			?indicator a insee:StatisticalIndicator ; prov:wasGeneratedBy ?uri .
			BIND(STRAFTER(STR(?indicator),'/produits/indicateur/') AS ?indicatorId ) .
			OPTIONAL {?indicator skos:prefLabel ?indicatorLabelLg1 . FILTER (lang(?indicatorLabelLg1) = '${LG1}')}
			OPTIONAL {?indicator skos:prefLabel ?indicatorLabelLg2 . FILTER (lang(?indicatorLabelLg2) = '${LG2}')}
		}
		GROUP BY ?uri
	}
	#Sims
	OPTIONAL {
		?sims a sdmx-mm:MetadataReport; sdmx-mm:target ?uri .
		BIND(STRAFTER(STR(?sims),'/qualite/rapport/') AS ?simsId)
	}


	# Informations de gestion
	# Dates
	OPTIONAL {?uri dcterms:created ?created}
	OPTIONAL {?uri dcterms:modified ?modified}

	# Agents
	# Creator
	OPTIONAL {
		SELECT ?uri (GROUP_CONCAT(DISTINCT CONCAT(COALESCE(?creatorId, ''), '$', STR(?creator), '$', COALESCE(?creatorLabelLg1, ''), '$', COALESCE(?creatorLabelLg2, '')) ; SEPARATOR='|') AS ?creators)		WHERE {
			?creator ^dc:creator ?uri .
			OPTIONAL{?creator dcterms:identifier ?creatorId}
			OPTIONAL {?creator skos:prefLabel ?creatorLabelLg1 . FILTER (lang(?creatorLabelLg1) = '${LG1}')}
			OPTIONAL {?creator skos:prefLabel ?creatorLabelLg2 . FILTER (lang(?creatorLabelLg2) = '${LG2}')}
		}
		GROUP BY ?uri
	}
	# Publisher
	OPTIONAL {
		SELECT ?uri (GROUP_CONCAT(DISTINCT CONCAT(COALESCE(?publisherId, ''), '$', STR(?publisher), '$', COALESCE(?publisherLabelLg1, ''), '$', COALESCE(?publisherLabelLg2, '')) ; SEPARATOR='|') AS ?publishers)
		WHERE {
			?publisher a org:Organization ; ^dcterms:publisher ?uri .
			OPTIONAL{?publisher dcterms:identifier ?publisherId}
			OPTIONAL {?publisher skos:prefLabel ?publisherLabelLg1 . FILTER (lang(?publisherLabelLg1) = '${LG1}')}
			OPTIONAL {?publisher skos:prefLabel ?publisherLabelLg2 . FILTER (lang(?publisherLabelLg2) = '${LG2}')}
		}
		GROUP BY ?uri
	}
	# Contributor
	OPTIONAL {
		SELECT ?uri (GROUP_CONCAT(DISTINCT CONCAT(COALESCE(?contributorId, ''), '$', STR(?contributor), '$', COALESCE(?contributorLabelLg1, ''), '$', COALESCE(?contributorLabelLg2, '')) ; SEPARATOR='|') AS ?contributors)
		WHERE {
			?contributor a org:Organization ; ^dcterms:contributor ?uri .
			OPTIONAL{?contributor dcterms:identifier ?contributorId}
			OPTIONAL {?contributor skos:prefLabel ?contributorLabelLg1 . FILTER (lang(?contributorLabelLg1) = '${LG1}')}
			OPTIONAL {?contributor skos:prefLabel ?contributorLabelLg2 . FILTER (lang(?contributorLabelLg2) = '${LG2}')}
		}
		GROUP BY ?uri
	}
	# Data collector
	OPTIONAL {
		SELECT ?uri (GROUP_CONCAT(DISTINCT CONCAT(COALESCE(?dataCollectorId, ''), '$', STR(?dataCollector), '$', COALESCE(?dataCollectorLabelLg1, ''), '$', COALESCE(?dataCollectorLabelLg2, '')) ; SEPARATOR='|') AS ?dataCollectors)
		WHERE {
			?dataCollector a org:Organization ; ^insee:dataCollector ?uri .
			OPTIONAL{?dataCollector dcterms:identifier ?dataCollectorId}
			OPTIONAL {?dataCollector skos:prefLabel ?dataCollectorLabelLg1 . FILTER (lang(?dataCollectorLabelLg1) = '${LG1}')}
			OPTIONAL {?dataCollector skos:prefLabel ?dataCollectorLabelLg2 . FILTER (lang(?dataCollectorLabelLg2) = '${LG2}')}
		}
		GROUP BY ?uri
	}

    # Theme
    OPTIONAL {
        SELECT ?uri (GROUP_CONCAT(DISTINCT STR(?theme); separator=",") AS ?themes)
        WHERE {
            ?uri dcterms:subject ?theme
        }
        GROUP BY ?uri
    }

	# Statut
	OPTIONAL {?uri insee:validationState ?validationState}
}