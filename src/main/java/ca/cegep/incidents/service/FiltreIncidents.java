package ca.cegep.incidents.service;

import java.time.LocalDate;

/** Critères optionnels de filtrage et de recherche des incidents. */
public record FiltreIncidents(
        Long localId,
        String priorite,
        String statut,
        LocalDate dateDebut,
        LocalDate dateFin,
        String recherche) {

    public boolean estVide() {
        return localId == null
                && (priorite == null || priorite.isBlank())
                && (statut == null || statut.isBlank())
                && dateDebut == null
                && dateFin == null
                && (recherche == null || recherche.isBlank());
    }
}
