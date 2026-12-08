package fr.insee.rmes.magmafusion.services;

import fr.insee.rmes.magmafusion.api.requestprocessor.RequestProcessor;
import fr.insee.rmes.magmafusion.model.*;
import fr.insee.rmes.magmafusion.queries.parameters.ConceptsRequestParametizer;
import fr.insee.rmes.magmafusion.utils.ConceptDTO;
import fr.insee.rmes.magmafusion.utils.ThemeDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static fr.insee.rmes.magmafusion.utils.DatesUtils.tryParseDateToLocalDate;
import static fr.insee.rmes.magmafusion.utils.LocatingFieldsConverter.buildLocalisedLabels;
import static fr.insee.rmes.magmafusion.utils.LocatingFieldsConverter.createLangField;

@Service
@Slf4j
public class ConceptServiceImpl implements ConceptService{

    private final String lg1;
    private final String lg2;
    private final RequestProcessor requestProcessor;

    public ConceptServiceImpl(
            @Value("${fr.insee.rmes.magmafusion.lg1}") String lg1,
            @Value("${fr.insee.rmes.magmafusion.lg2}") String lg2,
            RequestProcessor requestProcessor
    ) {
        this.lg1 = lg1;
        this.lg2 = lg2;
        this.requestProcessor = requestProcessor;
    }

    public Concept convertConceptDTOToConcept(ConceptDTO conceptDTO) {
        try{
            Concept concept = new Concept();
            concept.setId(conceptDTO.id());
            concept.setUri(URI.create(conceptDTO.uri()));
            concept.setIntitule(buildLocalisedLabels(conceptDTO.intituleLg1(),conceptDTO.intituleLg2(), lg1, lg2));
            concept.setDefinition(buildLocalisedLabels(conceptDTO.definitionLg1(), conceptDTO.definitionLg2(),lg1, lg2));
            concept.setDefinitionCourte(buildLocalisedLabels(conceptDTO.scopeNoteLg1(), conceptDTO.scopeNoteLg2(),lg1, lg2));
            concept.setNoteEditoriale(buildLocalisedLabels(conceptDTO.noteEditorialeLg1(), conceptDTO.noteEditorialeLg2(),lg1, lg2));

            if (Boolean.TRUE.equals(conceptDTO.hasIntitulesAlternatifs())) {
                addIntitulesAlternatifs(conceptDTO,concept);
            }
            else concept.setIntitulesAlternatifs(null);

            addNearByConcepts(conceptDTO,concept);

            //Dates
            concept.setDateMiseAJour(tryParseDateToLocalDate(conceptDTO.dateMiseAJour()));
            concept.setDateCreation(tryParseDateToLocalDate(conceptDTO.dateCreation()));
            concept.setDateFinDeValidite(tryParseDateToLocalDate(conceptDTO.dateFinDeValidite()));

            return concept;
        } catch (Exception e) {
            log.error("Unexpected error while processing ConceptDTO id: {}", conceptDTO.id(), e);
            throw e;
        }
    }


    private void addNearByConcepts(ConceptDTO conceptDTO, Concept concept) {
        concept.setConceptsSuivants(null);
        concept.setConceptsPrecedents(null);
        concept.setConceptsLies(null);
        concept.setConceptsProches(null);
        concept.setConceptsPlusGeneriques(null);
        concept.setConceptsPlusSpecifiques(null);
        concept.setConceptsReferences(null);
        if (conceptDTO.nearbyConcepts() != null) {
            conceptDTO.nearbyConcepts().forEach(nearbyConcept -> {
                switch (nearbyConcept.getTypeOfLink()) {
                    case "isReplacedBy" -> concept.setConceptsSuivants(addToList(nearbyConcept, concept.getConceptsSuivants()));
                    case "replaces"     -> concept.setConceptsPrecedents(addToList(nearbyConcept, concept.getConceptsPrecedents()));
                    case "related"      -> concept.setConceptsLies(addToList(nearbyConcept, concept.getConceptsLies()));
                    case "closeMatch"   -> concept.setConceptsProches(addToList(nearbyConcept, concept.getConceptsProches()));
                    case "broader"      -> concept.setConceptsPlusGeneriques(addToList(nearbyConcept, concept.getConceptsPlusGeneriques()));
                    case "narrower"     -> concept.setConceptsPlusSpecifiques(addToList(nearbyConcept, concept.getConceptsPlusSpecifiques()));
                    case "references"   -> concept.setConceptsReferences(addToList(nearbyConcept, concept.getConceptsReferences()));
                    case null, default  -> log.warn("Unknown or null typeOfLink '{}' for nearby concept in DTO id: {}.",
                                nearbyConcept.getTypeOfLink(), conceptDTO.id());
                }
            });
        }
    }

        private List<NearbyConcept> addToList(NearbyConcept nearbyConcept, List<NearbyConcept> conceptsList) {
            ArrayList<NearbyConcept> result = conceptsList == null ? new ArrayList<>() : new ArrayList<>(conceptsList);
            result.add(nearbyConcept);
            return result;
        }

        private void addNearByConcepts(ConceptDTO conceptDTO, ConceptForList concept) {
            concept.setConceptsSuivants(null);
            concept.setConceptsPrecedents(null);
            concept.setConceptsLies(null);
            concept.setConceptsProches(null);
            concept.setConceptsPlusGeneriques(null);
            concept.setConceptsPlusSpecifiques(null);
            concept.setConceptsReferences(null);
            if (conceptDTO.nearbyConcepts() != null) {
                conceptDTO.nearbyConcepts().forEach(nearbyConcept -> {
                    switch (nearbyConcept.getTypeOfLink()) {
                        case "isReplacedBy" -> concept.setConceptsSuivants(addToList(nearbyConcept, concept.getConceptsSuivants()));
                        case "replaces"     -> concept.setConceptsPrecedents(addToList(nearbyConcept, concept.getConceptsPrecedents()));
                        case "related"      -> concept.setConceptsLies(addToList(nearbyConcept, concept.getConceptsLies()));
                        case "closeMatch"   -> concept.setConceptsProches(addToList(nearbyConcept, concept.getConceptsProches()));
                        case "broader"      -> concept.setConceptsPlusGeneriques(addToList(nearbyConcept, concept.getConceptsPlusGeneriques()));
                        case "narrower"     -> concept.setConceptsPlusSpecifiques(addToList(nearbyConcept, concept.getConceptsPlusSpecifiques()));
                        case "references"   -> concept.setConceptsReferences(addToList(nearbyConcept, concept.getConceptsReferences()));
                        case null, default  -> log.warn("typeOfLink unknown or null : {}", nearbyConcept.getTypeOfLink());
                    }
                });
            }
        }


        private void addIntitulesAlternatifs(ConceptDTO conceptDTO, Concept concept) {
            for (LocalisedContenu item : conceptDTO.intitulesAlternatifs()) {
                LocalisedContenu newIntitule = createLangField(item.getContenu(), item.getLangue());
                concept.addIntitulesAlternatifsItem(newIntitule);
            }
        }


        public ConceptForList convertConceptDTOToDefinition(ConceptDTO conceptDTO) {
            try {
                ConceptForList concept = new ConceptForList();
                concept.setId(conceptDTO.id());
                concept.setUri(URI.create(conceptDTO.uri()));
                concept.setIntitule(conceptDTO.intituleLg1());
                addNearByConcepts(conceptDTO, concept);
                return concept;
            } catch (Exception e) {
                log.error("Unexpected error while processing ConceptDTO id: {} for list", conceptDTO.id(), e);
                throw e;
            }

        }

    @Override
    public List<Theme> getThemes(List<String> urisThemesDTO) {
        List<Theme> themes = new ArrayList<>();
        for (String uriConcept : urisThemesDTO) {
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
            } catch (Exception e) {
                log.error("Failed to fetch themes for URI: {}. Error: {}", uriConcept, e.getMessage(), e);
            }
        }
        return themes;
    }


}
