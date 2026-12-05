package ca.cegep.incidents.dto;

/** Corps de requête pour créer ou modifier un local. */
public record LocalRequest(String nom, String batiment) {
}
