package ca.cegep.incidents.service;

import ca.cegep.incidents.model.EtatPoste;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentAutoHorsServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private PosteRepository posteRepository;

    @Test
    void creer_sousLeSeuil_laisseLePosteFonctionnel() {
        Poste poste = new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, 1L);
        IncidentService service = new IncidentService(incidentRepository, posteRepository);
        when(posteRepository.findById(1L)).thenReturn(Optional.of(poste));
        when(incidentRepository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));
        when(incidentRepository.findAll()).thenReturn(List.of(
                new Incident(1L, "Panne 1", Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now(), null),
                new Incident(2L, "Panne 2", Priorite.HAUTE, Statut.EN_COURS, 1L, LocalDateTime.now(), null)));

        service.creer("Panne 2", Priorite.HAUTE, 1L, null);

        assertEquals(EtatPoste.FONCTIONNEL, poste.getEtat());
        verify(posteRepository, never()).save(any());
    }

    @Test
    void creer_auSeuilAtteint_passeLePosteHorsService() {
        Poste poste = new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, 1L);
        IncidentService service = new IncidentService(incidentRepository, posteRepository);
        when(posteRepository.findById(1L)).thenReturn(Optional.of(poste));
        when(incidentRepository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));
        when(incidentRepository.findAll()).thenReturn(List.of(
                new Incident(1L, "Panne 1", Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now(), null),
                new Incident(2L, "Panne 2", Priorite.HAUTE, Statut.ASSIGNE, 1L, LocalDateTime.now(), null),
                new Incident(3L, "Panne 3", Priorite.HAUTE, Statut.EN_COURS, 1L, LocalDateTime.now(), null)));

        service.creer("Panne 3", Priorite.HAUTE, 1L, null);

        assertEquals(EtatPoste.HORS_SERVICE, poste.getEtat());
        verify(posteRepository).save(poste);
    }

    @Test
    void creer_ignoreIncidentsResolusFermesOuNonHaute() {
        Poste poste = new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, 1L);
        IncidentService service = new IncidentService(incidentRepository, posteRepository);
        service.setSeuilHorsService(2);
        when(posteRepository.findById(1L)).thenReturn(Optional.of(poste));
        when(incidentRepository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));
        when(incidentRepository.findAll()).thenReturn(List.of(
                new Incident(1L, "Actif HAUTE", Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now(), null),
                new Incident(2L, "Résolu HAUTE", Priorite.HAUTE, Statut.RESOLU, 1L, LocalDateTime.now(), null),
                new Incident(3L, "Fermé HAUTE", Priorite.HAUTE, Statut.FERME, 1L, LocalDateTime.now(), null),
                new Incident(4L, "Actif MOYENNE", Priorite.MOYENNE, Statut.OUVERT, 1L, LocalDateTime.now(), null)));

        service.creer("Actif HAUTE", Priorite.HAUTE, 1L, null);

        assertEquals(EtatPoste.FONCTIONNEL, poste.getEtat());
        verify(posteRepository, never()).save(any());
    }

    @Test
    void creer_seuilConfigurableA2_declencheDesDeuxIncidentsHaute() {
        Poste poste = new Poste(2L, "Poste 2", EtatPoste.FONCTIONNEL, 1L);
        IncidentService service = new IncidentService(incidentRepository, posteRepository);
        service.setSeuilHorsService(2);
        when(posteRepository.findById(2L)).thenReturn(Optional.of(poste));
        when(incidentRepository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));
        when(incidentRepository.findAll()).thenReturn(List.of(
                new Incident(1L, "Panne A", Priorite.HAUTE, Statut.OUVERT, 2L, LocalDateTime.now(), null),
                new Incident(2L, "Panne B", Priorite.HAUTE, Statut.OUVERT, 2L, LocalDateTime.now(), null)));

        service.creer("Panne B", Priorite.HAUTE, 2L, null);

        assertEquals(EtatPoste.HORS_SERVICE, poste.getEtat());
        verify(posteRepository).save(poste);
    }
}
