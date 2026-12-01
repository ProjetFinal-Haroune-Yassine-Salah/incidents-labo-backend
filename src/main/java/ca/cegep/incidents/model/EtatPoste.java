package ca.cegep.incidents.model;

import java.util.Locale;

/** État opérationnel d'un poste informatique. */
public enum EtatPoste {

    FONCTIONNEL,
    HORS_SERVICE;

    public static EtatPoste depuisChaine(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("L'état du poste est obligatoire");
        }
        try {
            return EtatPoste.valueOf(valeur.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("État de poste invalide : " + valeur);
        }
    }
}
