package ca.cegep.incidents.dto;

/** Corps de requête pour créer ou modifier un incident. */
public record IncidentRequest(
        String description,
        String priorite,
        Long posteId,
        String technicienAssigne) {
}
