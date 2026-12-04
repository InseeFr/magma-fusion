package fr.insee.rmes.magmafusion.utils;

public record SeriesForListDTO(
        String seriesId,
        String series,
        String seriesLabelLg1,
        String seriesLabelLg2,
        String seriesAltLabelLg1,
        String seriesAltLabelLg2,
        String type,
        String typeID,
        String typeLabelLg1,
        String typeLabelLg2,
        String themes
) {
}
