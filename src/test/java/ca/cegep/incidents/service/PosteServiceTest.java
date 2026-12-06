package ca.cegep.incidents.service;

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.EtatPoste;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PosteServiceTest {
     private static final Local LOCAL_S021 = new Local(1L, "S-021", "S");

    @Mock
    private PosteRepository repository;

    @Mock
    private LocalRepository localRepository;

    @InjectMocks
    private PosteService service;

    @Test
    void listerParLocal_localExistant_retourneSesPostes() {
        // Arrange
        List<Poste> postes = List.of(new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, 1L));
        when(localRepository.findById(1L)).thenReturn(Optional.of(LOCAL_S021));
        when(repository.findByLocalId(1L)).thenReturn(postes);

        // Act
        List<Poste> resultat = service.listerParLocal(1L);

        // Assert
        assertEquals(postes, resultat);
    }

    @Test
    void listerParLocal_localInexistant_lanceExceptionSansChercherLesPostes() {
        // Arrange
        when(localRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.listerParLocal(99L));
        verify(repository, never()).findByLocalId(anyLong());
    }

    @Test
    void trouver_idInconnu_lanceRessourceIntrouvableException() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.trouver(99L));
    }

    @Test
    void creer_posteValide_sauvegardeLePoste() {
        // Arrange
        when(localRepository.findById(1L)).thenReturn(Optional.of(LOCAL_S021));
        when(repository.save(any(Poste.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Poste cree = service.creer("Poste 4", EtatPoste.HORS_SERVICE, 1L);

        // Assert
        assertEquals("Poste 4", cree.getNumero());
        assertEquals(EtatPoste.HORS_SERVICE, cree.getEtat());
        assertEquals(1L, cree.getLocalId());
    }

    @Test
    void creer_etatNull_utiliseFonctionnelParDefaut() {
        // Arrange
        when(localRepository.findById(1L)).thenReturn(Optional.of(LOCAL_S021));
        when(repository.save(any(Poste.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Poste cree = service.creer("Poste 4", null, 1L);

        // Assert
        assertEquals(EtatPoste.FONCTIONNEL, cree.getEtat());
    }

    @Test
    void creer_numeroVide_lanceIllegalArgumentExceptionSansSauvegarder() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> service.creer(" ", EtatPoste.FONCTIONNEL, 1L));
        verify(repository, never()).save(any());
    }

    @Test
    void creer_localIdNull_lanceIllegalArgumentExceptionSansSauvegarder() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> service.creer("Poste 4", EtatPoste.FONCTIONNEL, null));
        verify(repository, never()).save(any());
    }

    @Test
    void creer_localInexistant_lanceExceptionSansSauvegarder() {
        // Arrange
        when(localRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class,
                () -> service.creer("Poste 4", EtatPoste.FONCTIONNEL, 99L));
        verify(repository, never()).save(any());
    }

    @Test
    void changerEtat_posteExistant_metAJourLEtat() {
        // Arrange
        Poste poste = new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, 1L);
        when(repository.findById(1L)).thenReturn(Optional.of(poste));
        when(repository.save(poste)).thenReturn(poste);

        // Act
        Poste modifie = service.changerEtat(1L, EtatPoste.HORS_SERVICE);

        // Assert
        assertEquals(EtatPoste.HORS_SERVICE, modifie.getEtat());
    }

    @Test
    void changerEtat_etatNull_lanceIllegalArgumentExceptionSansSauvegarder() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> service.changerEtat(1L, null));
        verify(repository, never()).save(any());
    }

    @Test
    void supprimer_posteExistant_appelleDeleteById() {
        // Arrange
        when(repository.findById(1L)).thenReturn(Optional.of(new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, 1L)));

        // Act
        service.supprimer(1L);

        // Assert
        verify(repository).deleteById(1L);
    }

    @Test
    void supprimer_posteInexistant_lanceExceptionSansSupprimer() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.supprimer(99L));
        verify(repository, never()).deleteById(any());
    }
    
    
    
}
