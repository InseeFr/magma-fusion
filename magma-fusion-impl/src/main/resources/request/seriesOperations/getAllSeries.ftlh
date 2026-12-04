SELECT ?series ?seriesId ?seriesLabelLg1 ?seriesLabelLg2 ?seriesAltLabelLg1 ?seriesAltLabelLg2
    ?type ?typeID ?typeLabelLg1 ?typeLabelLg2
    (GROUP_CONCAT(DISTINCT STR(?theme); separator=",") AS ?themes)

WHERE {
	BIND('${LG1}' AS ?lg1)
	BIND('${LG2}' AS ?lg2)

	?series a insee:StatisticalOperationSeries .
	#Id
	BIND(STRAFTER(STR(?series),'/operations/serie/') AS ?seriesId ) .
	#Labels
	OPTIONAL {?series skos:prefLabel ?seriesLabelLg1 . FILTER (lang(?seriesLabelLg1) = ?lg1)}
	OPTIONAL {?series skos:prefLabel ?seriesLabelLg2 . FILTER (lang(?seriesLabelLg2) = ?lg2)}

	#AltLabels
    OPTIONAL {?series skos:altLabel ?seriesAltLabelLg1 . FILTER (lang(?seriesAltLabelLg1) = ?lg1)}
    OPTIONAL {?series skos:altLabel ?seriesAltLabelLg2 . FILTER (lang(?seriesAltLabelLg2) = ?lg2)}

	#Type
	OPTIONAL {
		?series dcterms:type ?type .
		OPTIONAL {?type skos:notation ?typeID}
		OPTIONAL {?type skos:prefLabel ?typeLabelLg1 . FILTER (LANG(?typeLabelLg1) = ?lg1)}
		OPTIONAL {?type skos:prefLabel ?typeLabelLg2 . FILTER (LANG(?typeLabelLg2) = ?lg2)}
	}

	#Theme
    OPTIONAL {
        ?series dcterms:subject ?theme
    }

	#Filtre sur typeId
	<#if type != "">
      FILTER (?typeID= '${type}')
    </#if>

	#Filtre sur la date de la série ou de tout objet lié :
	#Pour gagner en performance, ne calculer la date que si nécessaire
	<#if date != "none">
	#hasPart et isPartOf pour les opérations, wasGeneratedBy pour les indicateurs, target pour les rapports qualité
	OPTIONAL {
		SELECT ?series (MAX(?allDates) AS ?lastUpdate)
		WHERE {
			?series (dcterms:hasPart|^dcterms:isPartOf|^prov:wasGeneratedBy)?/(^sdmx-mm:target)?/dcterms:modified ?allDates.
		}
		GROUP BY ?series
	}
	FILTER(?lastUpdate >= '${date}'^^xsd:date)
	</#if>
}

GROUP BY ?series ?seriesId ?seriesLabelLg1 ?seriesLabelLg2 ?seriesAltLabelLg1 ?seriesAltLabelLg2
         ?type ?typeID ?typeLabelLg1 ?typeLabelLg2
ORDER BY ?seriesId