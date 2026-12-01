package ca.cegep.incidents.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnumsTest {

    @Test
    void prioriteDepuisChaine_accepteCasseEtEspaces() {
        assertEquals(Priorite.HAUTE, Priorite.depuisChaine("  haute "));
        assertEquals(Priorite.MOYENNE, Priorite.depuisChaine("MOYENNE"));
        assertEquals(Priorite.BASSE, Priorite.depuisChaine("basse"));
    }

    @Test
    void prioriteDepuisChaine_valeurInvalide_lanceIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Priorite.depuisChaine(null));
        assertThrows(IllegalArgumentException.class, () -> Priorite.depuisChaine("   "));
        assertThrows(IllegalArgumentException.class, () -> Priorite.depuisChaine("CRITIQUE"));
    }

    @Test
    void statutDepuisChaine_valideEtInvalide() {
        assertEquals(Statut.EN_COURS, Statut.depuisChaine("en_cours"));
        assertThrows(IllegalArgumentException.class, () -> Statut.depuisChaine(""));
        assertThrows(IllegalArgumentException.class, () -> Statut.depuisChaine("INCONNU"));
    }

    @Test
    void etatPosteDepuisChaine_valideEtInvalide() {
        assertEquals(EtatPoste.HORS_SERVICE, EtatPoste.depuisChaine("hors_service"));
        assertThrows(IllegalArgumentException.class, () -> EtatPoste.depuisChaine(null));
        assertThrows(IllegalArgumentException.class, () -> EtatPoste.depuisChaine("CASSE"));
    }
}
