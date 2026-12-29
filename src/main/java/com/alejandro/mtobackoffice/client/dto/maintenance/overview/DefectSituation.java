package com.alejandro.mtobackoffice.client.dto.maintenance.overview;

/** Lo que se busca en el mapa por sus defectos. Solo viaja en la peticion. */
public enum DefectSituation {
    ANY("Con algun defecto"),
    OPEN("Con defectos abiertos"),
    RESOLVED("Con defectos resueltos");

    private final String label;

    DefectSituation(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
