package ca.cegep.incidents.model;

import java.time.LocalDateTime;

/** Représente une transition de statut horodatée pour un incident. */
public record ChangementStatut(
        Statut statutPrecedent,
        Statut nouveauStatut,
        LocalDateTime dateChangement) {
}
