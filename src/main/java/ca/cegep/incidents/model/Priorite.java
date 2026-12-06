package ca.cegep.incidents.model;

import java.util.Locale;

/** Niveau de priorité d'un incident et délai cible maximal de résolution (en heures). */
public enum Priorite {

    HAUTE(4),
    MOYENNE(24),
    BASSE(72);

    private static final int FACTEUR_HAUTE = 2;
    private static final int DIVISEUR_BASSE = 2;

    private final int plafondHeures;

    Priorite(int plafondHeures) {
        this.plafondHeures = plafondHeures;
    }

    public int getPlafondHeures() {
        return plafondHeures;
    }

    /** Calcule le délai cible selon la priorité sans jamais dépasser son plafond. */
    public int calculerDelaiCibleHeures(int heuresEcoulees) {
        if (heuresEcoulees <= 0) {
            return 0;
        }
        int delaiBrut = switch (this) {
            case HAUTE -> heuresEcoulees * FACTEUR_HAUTE;
            case MOYENNE -> heuresEcoulees;
            case BASSE -> heuresEcoulees / DIVISEUR_BASSE;
        };
        return Math.min(delaiBrut, plafondHeures);
    }

    /** Convertit une chaîne (insensible à la casse) en Priorite, sinon lève une erreur 400. */
    public static Priorite depuisChaine(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("La priorité est obligatoire");
        }
        try {
            return Priorite.valueOf(valeur.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Priorité invalide : " + valeur);
        }
    }
}
