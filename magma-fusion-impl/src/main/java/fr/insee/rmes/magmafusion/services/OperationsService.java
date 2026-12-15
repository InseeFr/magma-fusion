package fr.insee.rmes.magmafusion.services;

import fr.insee.rmes.magmafusion.model.*;
import fr.insee.rmes.magmafusion.utils.*;

import java.util.List;

public interface OperationsService {
    Serie convertSeriesDTOToSerieById(SeriesDTO seriesDTO);
    Operation convertOperationDTOToOperation(OperationDTO dto);
    List<SeriesForList> convertSeriesDTOsToSeriesForList(List<SeriesForListDTO> dtos);
    Indicateur convertIndicateurDTOToIndicateur(IndicateurDTO indicateurDTO);
    RapportQualite convertDTOToRapportQualite(RapportQualiteDTO rapportQualiteDTO);
    Document findDocumentByUri(String uri);
}