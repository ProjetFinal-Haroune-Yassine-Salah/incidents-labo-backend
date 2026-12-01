package ca.cegep.incidents.model;

import java.util.Locale;

/** Niveau de priorité d'un incident et règle associée pour le délai cible de résolution. */
public enum Priorite {

    HAUTE(2, 1, 4),
    MOYENNE(1, 1, 24),
    BASSE(1, 2, 72);

    private final int multiplicateur;
    private final int diviseur;
    private final int plafondHeures;

    Priorite(int multiplicateur, int diviseur, int plafondHeures) {
        this.multiplicateur = multiplicateur;
        this.diviseur = diviseur;
        this.plafondHeures = plafondHeures;
    }

    public int getPlafondHeures() {
        return plafondHeures;
    }

    public int calculerDelaiCibleHeures(int heuresEcoulees) {
        if (heuresEcoulees <= 0) {
            return 0;
        }
        int delai = (heuresEcoulees * multiplicateur) / diviseur;
        return Math.min(delai, plafondHeures);
    }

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
