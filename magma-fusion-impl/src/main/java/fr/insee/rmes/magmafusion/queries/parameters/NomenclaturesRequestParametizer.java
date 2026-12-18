package fr.insee.rmes.magmafusion.queries.parameters;

public record NomenclaturesRequestParametizer(String nomenclature,
                                              String niveau,
                                              String code) implements ParametersForQuery<NomenclaturesRequestParametizer> {

    public NomenclaturesRequestParametizer() {
        this("none", "none", "none");
    }

    public NomenclaturesRequestParametizer(String nomenclature, String niveau) {
        this(nomenclature, niveau, "none");
    }

    public NomenclaturesRequestParametizer(String nomenclature) {
        this(nomenclature, "none", "none");
    }

}
