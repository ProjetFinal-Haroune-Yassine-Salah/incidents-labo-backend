package ca.cegep.incidents.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.repository.LocalRepository;

@ExtendWith(MockitoExtension.class)
public class LocalServiceTest {

    @Mock
    private LocalRepository repository;

    @InjectMocks
    private LocalService service;

    @Test
    void lister_retourneLesLocauxDuRepository() {
        // Arrange
        List<Local> locaux = List.of(new Local(1L, "S-021", "S"));
        when(repository.findAll()).thenReturn(locaux);

        // Act
        List<Local> resultat = service.lister();

        // Assert
        assertEquals(locaux, resultat);
    }

    @Test
    void trouver_idInconnu_lanceRessourceIntrouvableException() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.trouver(99L));
    }

    @Test
    void creer_nomValide_sauvegardeLeLocal() {
        // Arrange
        when(repository.save(any(Local.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Local cree = service.creer("S-100", "S");

        // Assert
        assertEquals("S-100", cree.getNom());
        verify(repository).save(any(Local.class));
    }

    @Test
    void creer_nomVide_lanceIllegalArgumentExceptionSansSauvegarder() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> service.creer("  ", "S"));
        verify(repository, never()).save(any());
    }

    @Test
    void modifier_localExistant_metAJourLeNom() {
        // Arrange
        Local local = new Local(1L, "S-021", "S");
        when(repository.findById(1L)).thenReturn(Optional.of(local));
        when(repository.save(local)).thenReturn(local);

        // Act
        Local modifie = service.modifier(1L, "R-200", "R");

        // Assert
        assertEquals("R-200", modifie.getNom());
    }

    @Test
    void modifier_localInexistant_lanceRessourceIntrouvableException() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.modifier(99L, "R-200", "R"));
        verify(repository, never()).save(any());
    }

    @Test
    void supprimer_localExistant_appelleDeleteById() {
        // Arrange
        when(repository.findById(1L)).thenReturn(Optional.of(new Local(1L, "S-021", "S")));

        // Act
        service.supprimer(1L);

        // Assert
        verify(repository).deleteById(1L);
    }

    @Test
    void supprimer_localInexistant_lanceExceptionSansSupprimer() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.supprimer(99L));
        verify(repository, never()).deleteById(any());
    }
    

    
}
