package ca.cegep.incidents.service;

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository repository;

    @Mock
    private PosteRepository posteRepository;

    @InjectMocks
    private IncidentService service;

    private Incident incidentOuvert;

    @BeforeEach
    void setUp() {
        incidentOuvert = new Incident(
                1L,
                "Écran noir au démarrage",
                "HAUTE",
                "OUVERT",
                3L,
                LocalDateTime.of(2026, 11, 20, 10, 0),
                null);
        lenient().when(posteRepository.findById(anyLong()))
                .thenReturn(Optional.of(new Poste(3L, "Poste 3", "FONCTIONNEL", 1L)));
    }

    @Test
    void lister_retourneTousLesIncidents() {
        when(repository.findAll()).thenReturn(List.of(incidentOuvert));

        List<Incident> resultat = service.lister();

        assertEquals(1, resultat.size());
        verify(repository).findAll();
    }

    @Test
    void trouver_idExistant_retourneIncident() {
        when(repository.findById(1L)).thenReturn(Optional.of(incidentOuvert));

        Incident resultat = service.trouver(1L);

        assertEquals(1L, resultat.getId());
    }

    @Test
    void trouver_idInexistant_lanceRessourceIntrouvableException() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class, () -> service.trouver(999L));
    }

    @Test
    void calculerDelaiCibleHeures_prioriteHaute_estPlafonneA4Heures() {
        // Arrange : service avec logique pure, sans interaction repository
        // Act
        int delai = service.calculerDelaiCibleHeures("HAUTE", 5);

        // Assert
        assertEquals(4, delai);
    }

    @ParameterizedTest
    @CsvSource({
        "HAUTE, 1, 2",
        "HAUTE, 3, 4",
        "MOYENNE, 10, 10",
        "MOYENNE, 30, 24",
        "BASSE, 10, 5",
        "BASSE, 200, 72",
        "HAUTE, 0, 0",
        "HAUTE, -2, 0"
    })
    void calculerDelaiCibleHeures_selonPrioriteEtHeures_respecteCalculEtPlafond(
            String priorite, int heuresEcoulees, int attendu) {
        int delai = service.calculerDelaiCibleHeures(priorite, heuresEcoulees);

        assertEquals(attendu, delai);
    }

    @Test
    void changerStatut_incidentDejaFerme_lanceIllegalStateException() {
        // Arrange
        Incident ferme = new Incident(1L, "Souris brisée", "BASSE", "FERME", 1L, LocalDateTime.now(), null);
        when(repository.findById(1L)).thenReturn(Optional.of(ferme));

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> service.changerStatut(1L, "EN_COURS"));
        verify(repository, never()).save(any());
    }

    @Test
    void changerStatut_incidentOuvert_metAJourEtSauvegarde() {
        when(repository.findById(1L)).thenReturn(Optional.of(incidentOuvert));
        when(repository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        Incident resultat = service.changerStatut(1L, "EN_COURS");

        assertEquals("EN_COURS", resultat.getStatut());
        verify(repository).save(incidentOuvert);
    }

    @Test
    void creer_incidentValide_estSauvegardeParLeRepository() {
        // Arrange
        when(repository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Incident resultat = service.creer("Clavier défectueux", "MOYENNE", 3L, "Alex");

        // Assert
        assertAll(
                () -> assertEquals("Clavier défectueux", resultat.getDescription()),
                () -> assertEquals("MOYENNE", resultat.getPriorite()),
                () -> assertEquals("OUVERT", resultat.getStatut()),
                () -> assertEquals(3L, resultat.getPosteId()),
                () -> assertEquals("Alex", resultat.getTechnicienAssigne()),
                () -> assertNotNull(resultat.getDateSignalement()));
        verify(repository).save(any(Incident.class));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void creer_descriptionInvalide_lanceIllegalArgumentException(String description) {
        assertThrows(IllegalArgumentException.class, () -> service.creer(description, "HAUTE", 3L, null));
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void creer_prioriteInvalide_lanceIllegalArgumentException(String priorite) {
        assertThrows(IllegalArgumentException.class, () -> service.creer("Écran noir", priorite, 3L, null));
        verify(repository, never()).save(any());
    }

    @Test
    void creer_posteIdNull_lanceIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> service.creer("Écran noir", "HAUTE", null, null));
        verify(repository, never()).save(any());
    }

    @Test
    void modifier_donneesValides_metAJourChampsEtSauvegarde() {
        when(repository.findById(1L)).thenReturn(Optional.of(incidentOuvert));
        when(repository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        Incident resultat = service.modifier(1L, "Écran remplacé", "BASSE", 2L, "Sam");

        assertAll(
                () -> assertEquals("Écran remplacé", resultat.getDescription()),
                () -> assertEquals("BASSE", resultat.getPriorite()),
                () -> assertEquals(2L, resultat.getPosteId()),
                () -> assertEquals("Sam", resultat.getTechnicienAssigne()));
        verify(repository).save(incidentOuvert);
    }

    @Test
    void modifier_incidentInexistant_lanceRessourceIntrouvableException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class,
                () -> service.modifier(99L, "Écran", "HAUTE", 1L, null));
        verify(repository, never()).save(any());
    }

    @Test
    void modifier_posteIdNull_lanceIllegalArgumentException() {
        when(repository.findById(1L)).thenReturn(Optional.of(incidentOuvert));

        assertThrows(IllegalArgumentException.class, () -> service.modifier(1L, "Écran", "HAUTE", null, null));
        verify(repository, never()).save(any());
    }

    @Test
    void assignerTechnicien_incidentOuvert_formateNomEtPasseAAssigne() {
        when(repository.findById(1L)).thenReturn(Optional.of(incidentOuvert));
        when(repository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        Incident resultat = service.assignerTechnicien(1L, "  aLiCe  ");

        assertAll(
                () -> assertEquals("Alice", resultat.getTechnicienAssigne()),
                () -> assertEquals("ASSIGNE", resultat.getStatut()));
        verify(repository).save(incidentOuvert);
    }

    @Test
    void assignerTechnicien_incidentEnCours_conserveStatutEnCours() {
        incidentOuvert.setStatut("EN_COURS");
        when(repository.findById(1L)).thenReturn(Optional.of(incidentOuvert));
        when(repository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        Incident resultat = service.assignerTechnicien(1L, "bob");

        assertEquals("EN_COURS", resultat.getStatut());
        assertEquals("Bob", resultat.getTechnicienAssigne());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void assignerTechnicien_nomInvalide_lanceIllegalArgumentException(String nom) {
        when(repository.findById(1L)).thenReturn(Optional.of(incidentOuvert));

        assertThrows(IllegalArgumentException.class, () -> service.assignerTechnicien(1L, nom));
        verify(repository, never()).save(any());
    }

    @Test
    void supprimer_idExistant_supprimeIncident() {
        when(repository.findById(1L)).thenReturn(Optional.of(incidentOuvert));

        service.supprimer(1L);

        verify(repository).deleteById(1L);
    }
}
