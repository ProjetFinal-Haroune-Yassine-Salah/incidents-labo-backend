package ca.cegep.incidents.dto;

/** Statistiques d'incidents agrégées pour un local. */
public record StatistiquesLocal(
        long incidentsOuverts,
        Double tempsMoyenResolutionHeures,
        PostePlusSignale posteLePlusSignale) {

    /** Poste ayant reçu le plus grand nombre d'incidents dans le local. */
    public record PostePlusSignale(String numero, long nombreIncidents) {
    }
}
