package ca.cegep.incidents.model;

import java.util.Locale;

/** États possibles du cycle de vie d'un incident. */
public enum Statut {

    OUVERT,
    ASSIGNE,
    EN_COURS,
    RESOLU,
    FERME;

    public static Statut depuisChaine(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("Le statut est obligatoire");
        }
        try {
            return Statut.valueOf(valeur.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Statut invalide : " + valeur);
        }
    }
}
