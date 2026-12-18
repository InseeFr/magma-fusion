SELECT DISTINCT ?nomenclature ?niveau ?level ?prefLabelLevelLg1 ?prefLabelLevelLg2 ?depth ?notationPattern
WHERE {
	BIND('${LG1}' AS ?lg1)
	BIND('${LG2}' AS ?lg2)
	BIND('${nomenclature}' AS ?nomenclature)
	BIND('${niveau}' AS ?niveau)
	BIND('${BASE_URI}' AS ?baseUri)

	?classification a skos:ConceptScheme ; xkos:levels/rdf:rest*/rdf:first ?level .
	BIND(REPLACE(STR(?classification), CONCAT('^', STR(?baseUri), '/codes/([^/]+).*$'),'$1') AS ?id)
	FILTER (?id=?nomenclature)
	BIND(REPLACE( STR(?level), '^.+/([^/]+)$','$1' ) AS ?idLevel )
	FILTER (?idLevel = ?niveau)
	?classification dcterms:issued ?issued
	{
		SELECT ?id (MAX(?issued) AS ?maxIssued) 
		WHERE { 
			?classification a skos:ConceptScheme ; xkos:levels/rdf:rest*/rdf:first ?level .
			BIND(REPLACE(STR(?classification), CONCAT('^', STR(?baseUri), '/codes/([^/]+).*$'),'$1') AS ?id)
			?classification dcterms:issued ?issued
		}
		GROUP BY ?id
	}
	FILTER(STR(?issued) = STR(?maxIssued))
	
	OPTIONAL {?level skos:prefLabel ?prefLabelLevelLg1. FILTER(LANG(?prefLabelLevelLg1) = ?lg1) }
	OPTIONAL {?level skos:prefLabel ?prefLabelLevelLg2. FILTER(LANG(?prefLabelLevelLg2) = ?lg2) }
	
	OPTIONAL {?level xkos:depth ?depth. }
	OPTIONAL {?level xkos:notationPattern ?notationPattern. }
}