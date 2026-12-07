package ca.cegep.incidents.repository;

import ca.cegep.incidents.model.EtatPoste;
import ca.cegep.incidents.model.Poste;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PosteRepositoryTest {
    private final PosteRepository repository = new PosteRepository();

    @Test
    void findAll_auDemarrage_retourneLesSixPostesInitiaux() {
        // Act
        var postes = repository.findAll();

        // Assert
        assertEquals(6, postes.size());
    }

    @Test
    void findByLocalId_localAvecPostes_retourneSeulementSesPostes() {
        // Act
        var postes = repository.findByLocalId(1L);

        // Assert
        assertEquals(3, postes.size());
        assertTrue(postes.stream().allMatch(poste -> poste.getLocalId().equals(1L)));
    }

    @Test
    void findByLocalId_localSansPoste_retourneListeVide() {
        // Act
        var postes = repository.findByLocalId(3L);

        // Assert
        assertTrue(postes.isEmpty());
    }

    @Test
    void findById_idInconnu_retourneVide() {
        // Act
        var resultat = repository.findById(999L);

        // Assert
        assertTrue(resultat.isEmpty());
    }

    @Test
    void save_sansId_assigneLeProchainId() {
        // Arrange
        Poste nouveau = new Poste(null, "Poste 9", EtatPoste.FONCTIONNEL, 3L);

        // Act
        Poste sauvegarde = repository.save(nouveau);

        // Assert
        assertEquals(7L, sauvegarde.getId());
    }

    @Test
    void save_avecIdExistant_remplaceLePoste() {
        // Arrange
        Poste modifie = new Poste(1L, "Poste 1", EtatPoste.HORS_SERVICE, 1L);

        // Act
        repository.save(modifie);

        // Assert
        assertEquals(EtatPoste.HORS_SERVICE, repository.findById(1L).orElseThrow().getEtat());
    }

    @Test
    void deleteById_idConnu_retireLePoste() {
        // Act
        repository.deleteById(3L);

        // Assert
        assertTrue(repository.findById(3L).isEmpty());
    }
    
}
