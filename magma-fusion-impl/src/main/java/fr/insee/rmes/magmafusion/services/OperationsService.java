package fr.insee.rmes.magmafusion.services;

import fr.insee.rmes.magmafusion.model.*;
import fr.insee.rmes.magmafusion.utils.IndicateurDTO;
import fr.insee.rmes.magmafusion.utils.OperationDTO;
import fr.insee.rmes.magmafusion.utils.RapportQualiteDTO;
import fr.insee.rmes.magmafusion.utils.SeriesDTO;

import java.util.List;

public interface OperationsService {
    Serie convertSeriesDTOToSerieById(SeriesDTO seriesDTO);
    Operation convertOperationDTOToOperation(OperationDTO dto);
    List<SerieForList> convertSeriesDTOsToSeries(List<SeriesDTO> dtos);
    Indicateur convertIndicateurDTOToIndicateur(IndicateurDTO indicateurDTO);
    RapportQualite convertDTOToRapportQualite(RapportQualiteDTO rapportQualiteDTO);
    Document findDocumentByUri(String uri);
}