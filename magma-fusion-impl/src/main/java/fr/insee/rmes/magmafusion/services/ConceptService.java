package fr.insee.rmes.magmafusion.services;


import fr.insee.rmes.magmafusion.model.Concept;
import fr.insee.rmes.magmafusion.model.ConceptForList;
import fr.insee.rmes.magmafusion.model.Theme;
import fr.insee.rmes.magmafusion.utils.ConceptDTO;

import java.util.List;

public interface ConceptService {
    Concept convertConceptDTOToConcept(ConceptDTO conceptDTO);
    ConceptForList convertConceptDTOToDefinition(ConceptDTO conceptDTO);
    List<Theme> getThemes(List<String> urisThemesDTO);
}