package ca.cegep.incidents.dto;

/** Corps de requête pour créer un poste informatique. */
public record PosteRequest(String numero, String etat, Long localId) {
}
