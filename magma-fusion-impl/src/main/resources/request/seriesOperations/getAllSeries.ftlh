SELECT ?uri ?seriesId ?seriesLabelLg1 ?seriesLabelLg2 ?seriesAltLabelLg1 ?seriesAltLabelLg2
    ?type ?typeID ?typeLabelLg1 ?typeLabelLg2
    (GROUP_CONCAT(DISTINCT STR(?theme); separator=",") AS ?themes)
    (GROUP_CONCAT(DISTINCT STR(?seriesMemberOf); separator=",") AS ?seriesMemberOf)

WHERE {
	BIND('${LG1}' AS ?lg1)
	BIND('${LG2}' AS ?lg2)

	?uri a insee:StatisticalOperationSeries .
	#Id
	BIND(STRAFTER(STR(?uri),'/operations/serie/') AS ?seriesId ) .
	#Labels
	OPTIONAL {?uri skos:prefLabel ?seriesLabelLg1 . FILTER (lang(?seriesLabelLg1) = ?lg1)}
	OPTIONAL {?uri skos:prefLabel ?seriesLabelLg2 . FILTER (lang(?seriesLabelLg2) = ?lg2)}

	#AltLabels
    OPTIONAL {?uri skos:altLabel ?seriesAltLabelLg1 . FILTER (lang(?seriesAltLabelLg1) = ?lg1)}
    OPTIONAL {?uri skos:altLabel ?seriesAltLabelLg2 . FILTER (lang(?seriesAltLabelLg2) = ?lg2)}

	#Type
	OPTIONAL {
		?uri dcterms:type ?type .
		OPTIONAL {?type skos:notation ?typeID}
		OPTIONAL {?type skos:prefLabel ?typeLabelLg1 . FILTER (LANG(?typeLabelLg1) = ?lg1)}
		OPTIONAL {?type skos:prefLabel ?typeLabelLg2 . FILTER (LANG(?typeLabelLg2) = ?lg2)}
	}

	#Theme
    OPTIONAL {
        ?uri dcterms:subject ?theme
    }

	#Filtre sur typeId
	<#if type != "">
      FILTER (?typeID= '${type}')
    </#if>

	#Filtre sur le groupe d'appartenance
    <#if groupe != "">
        ?seriesMemberOf rdfs:member ?uri ;
        dcterms:identifier "${groupe}" .
    <#else>
        OPTIONAL { ?seriesMemberOf rdfs:member ?uri . }
    </#if>


	#Filtre sur la date de la série ou de tout objet lié :
	#Pour gagner en performance, ne calculer la date que si nécessaire
	<#if date != "none">
	#hasPart et isPartOf pour les opérations, wasGeneratedBy pour les indicateurs, target pour les rapports qualité
	OPTIONAL {
		SELECT ?uri (MAX(?allDates) AS ?lastUpdate)
		WHERE {
			?uri (dcterms:hasPart|^dcterms:isPartOf|^prov:wasGeneratedBy)?/(^sdmx-mm:target)?/dcterms:modified ?allDates.
		}
		GROUP BY ?uri
	}
	FILTER(?lastUpdate >= '${date}'^^xsd:date)
	</#if>
}

GROUP BY ?uri ?seriesId ?seriesLabelLg1 ?seriesLabelLg2 ?seriesAltLabelLg1 ?seriesAltLabelLg2
         ?type ?typeID ?typeLabelLg1 ?typeLabelLg2
ORDER BY ?seriesId