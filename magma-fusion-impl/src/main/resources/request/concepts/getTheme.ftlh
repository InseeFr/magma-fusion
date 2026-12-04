SELECT DISTINCT ?uri ?labelThemeLg1 ?labelThemeLg2 ?themeTaxonomy
FROM <${CONCEPTS_GRAPH}>
WHERE {
    VALUES ?uri {<${uriConcept}>}
   	<${uriConcept}> skos:prefLabel ?labelThemeLg1 .
    FILTER (lang(?labelThemeLg1) = '${LG1}')
	OPTIONAL{
    	<${uriConcept}> skos:prefLabel ?labelThemeLg2 .
        FILTER (lang(?labelThemeLg2) = '${LG2}')
    }
	OPTIONAL{
		<${uriConcept}> skos:inScheme ?themeDetail .
		?themeDetail skos:notation ?themeTaxonomy
    }
}