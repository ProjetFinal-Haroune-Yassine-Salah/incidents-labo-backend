package ca.cegep.incidents.service;

import ca.cegep.incidents.controller.IncidentController;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentBugFixTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private PosteRepository posteRepository;

    @InjectMocks
    private IncidentService incidentService;

    @Test
    void creer_avecPosteInexistant_lanceRessourceIntrouvableException() {
        when(posteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class,
                () -> incidentService.creer("Clavier brisé", "HAUTE", 99L, null));

        verify(incidentRepository, never()).save(any());
    }

    @Test
    void creer_avecPosteExistant_enregistreLIncident() {
        when(posteRepository.findById(1L)).thenReturn(Optional.of(new Poste(1L, "Poste 1", "FONCTIONNEL", 1L)));
        when(incidentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Incident resultat = incidentService.creer("Écran noir", "MOYENNE", 1L, "Alex");

        assertEquals("OUVERT", resultat.getStatut());
        assertEquals(1L, resultat.getPosteId());
        verify(incidentRepository).save(any(Incident.class));
    }

    @Test
    void modifier_avecPosteInexistant_lanceRessourceIntrouvableException() {
        Incident existant = new Incident(1L, "Écran", "BASSE", "OUVERT", 1L, LocalDateTime.now(), null);
        when(incidentRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(posteRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class,
                () -> incidentService.modifier(1L, "Écran", "HAUTE", 404L, null));

        verify(incidentRepository, never()).save(any());
    }

    @Test
    void changerStatut_incidentDejaFerme_lanceIllegalStateException() {
        Incident ferme = new Incident(1L, "Souris", "BASSE", "FERME", 1L, LocalDateTime.now(), null);
        when(incidentRepository.findById(1L)).thenReturn(Optional.of(ferme));

        assertThrows(IllegalStateException.class, () -> incidentService.changerStatut(1L, "OUVERT"));

        verify(incidentRepository, never()).save(any());
    }

    @Test
    void assignerTechnicien_incidentDejaFerme_lanceIllegalStateException() {
        Incident ferme = new Incident(1L, "Souris", "BASSE", "FERME", 1L, LocalDateTime.now(), null);
        when(incidentRepository.findById(1L)).thenReturn(Optional.of(ferme));

        assertThrows(IllegalStateException.class, () -> incidentService.assignerTechnicien(1L, "Sophie"));

        verify(incidentRepository, never()).save(any());
    }

    @Test
    void controllerCreer_sansPosteId_lanceIllegalArgumentException() {
        IncidentController controller = new IncidentController(incidentService);
        Map<String, Object> corps = new HashMap<>();
        corps.put("description", "Problème réseau");
        corps.put("priorite", "HAUTE");

        assertThrows(IllegalArgumentException.class, () -> controller.creer(corps));
    }
}
