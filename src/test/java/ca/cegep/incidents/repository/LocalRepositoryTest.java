package ca.cegep.incidents.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import ca.cegep.incidents.model.Local;

public class LocalRepositoryTest {

    private final LocalRepository repository = new LocalRepository();

    @Test
    void findAll_auDemarrage_retourneLesCinqLocauxInitiaux(){

        // Act
        var locaux = repository.findAll();

        // Assert 
        assertEquals(5, locaux.size());

    }

    @Test
    void findById_idConnu_retourneLeLocal(){

        //Act
        var resultat = repository.findById(1L);

        // Assert
        assertTrue(resultat.isPresent());
        assertEquals("S-021", resultat.get().getNom());

    }

    @Test
    void findById_idInconnu_retourneVide() {

        //Act
        var resultat = repository.findById(999L);

        // Assert
        assertTrue(resultat.isEmpty());
    }

    @Test
    void save_sansId_assigneLeProchainId(){

        //Arrange
        Local nouveau = new Local(null, "S-100", "S");

        // Act 
        Local sauvegarde = repository.save(nouveau);

        //Assert
        assertEquals(6L, sauvegarde.getId());

    }

    @Test
    void save_avecIdExistant_remplaceLeLocal(){

        //Arrange
        Local modifie = new Local(1L, "S-021-Renove", "S");

        //Act
        repository.save(modifie);

        //Assert
        assertEquals("S-021-Renove", repository.findById(1L).orElseThrow().getNom());
        assertEquals(5, repository.findAll().size());

    }

    @Test 
    void deleteById_idConnu_retireLeLocal(){

        //Act
        repository.deleteById(2L);

        // Assert
        assertTrue(repository.findById(2L).isEmpty());
        
    }


    
}
