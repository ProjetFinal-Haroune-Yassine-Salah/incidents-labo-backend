package ca.cegep.incidents.service;

import ca.cegep.incidents.dto.StatistiquesLocal;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.EtatPoste;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatistiquesServiceTest {

    private static final Local LOCAL_S021 = new Local(1L, "S-021", "S");

    @Mock
    private LocalRepository localRepository;

    @Mock
    private PosteRepository posteRepository;

    @Mock
    private IncidentRepository incidentRepository;

    @InjectMocks
    private StatistiquesService service;

    @Test
    void calculerPourLocal_localInexistant_lanceRessourceIntrouvableException() {
        when(localRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class, () -> service.calculerPourLocal(99L));
    }

    @Test
    void calculerPourLocal_localSansPostes_retourneStatistiquesVides() {
        when(localRepository.findById(1L)).thenReturn(Optional.of(LOCAL_S021));
        when(posteRepository.findByLocalId(1L)).thenReturn(List.of());

        StatistiquesLocal stats = service.calculerPourLocal(1L);

        assertEquals(0, stats.incidentsOuverts());
        assertNull(stats.tempsMoyenResolutionHeures());
        assertNull(stats.posteLePlusSignale());
    }

    @Test
    void calculerPourLocal_localSansIncidents_retourneStatistiquesVides() {
        when(localRepository.findById(1L)).thenReturn(Optional.of(LOCAL_S021));
        when(posteRepository.findByLocalId(1L)).thenReturn(
                List.of(new Poste(10L, "Poste 1", EtatPoste.FONCTIONNEL, 1L)));
        when(incidentRepository.findAll()).thenReturn(List.of(
                new Incident(1L, "Autre local", Priorite.HAUTE, Statut.OUVERT, 99L, LocalDateTime.now(), null)));

        StatistiquesLocal stats = service.calculerPourLocal(1L);

        assertEquals(0, stats.incidentsOuverts());
        assertNull(stats.tempsMoyenResolutionHeures());
        assertNull(stats.posteLePlusSignale());
    }

    @Test
    void calculerPourLocal_incidentsMixtes_calculeOuvertsMoyenneEtPostePlusSignale() {
        Poste poste1 = new Poste(10L, "Poste 1", EtatPoste.FONCTIONNEL, 1L);
        Poste poste2 = new Poste(11L, "Poste 2", EtatPoste.HORS_SERVICE, 1L);
        when(localRepository.findById(1L)).thenReturn(Optional.of(LOCAL_S021));
        when(posteRepository.findByLocalId(1L)).thenReturn(List.of(poste1, poste2));

        // 2 incidents ouverts (OUVERT + EN_COURS) et 2 résolus/fermés
        Incident ouvert = new Incident(1L, "Écran", Priorite.HAUTE, Statut.OUVERT, 10L,
                LocalDateTime.now().minusHours(2), null);
        Incident enCours = new Incident(2L, "Clavier", Priorite.MOYENNE, Statut.EN_COURS, 11L,
                LocalDateTime.now().minusHours(1), "Alice");
        Incident resolu = new Incident(3L, "Souris", Priorite.BASSE, Statut.OUVERT, 11L,
                LocalDateTime.now().minusHours(4), "Bob");
        resolu.setStatut(Statut.RESOLU);
        resolu.enregistrerChangementStatut(Statut.OUVERT, Statut.RESOLU);

        // Incident d'un autre local ignoré
        Incident autreLocal = new Incident(4L, "Autre", Priorite.HAUTE, Statut.OUVERT, 99L,
                LocalDateTime.now().minusHours(5), null);

        when(incidentRepository.findAll()).thenReturn(List.of(ouvert, enCours, resolu, autreLocal));

        StatistiquesLocal stats = service.calculerPourLocal(1L);

        assertEquals(2, stats.incidentsOuverts());
        assertNotNull(stats.tempsMoyenResolutionHeures());
        assertEquals(4.0, stats.tempsMoyenResolutionHeures(), 0.05);
        assertNotNull(stats.posteLePlusSignale());
        assertEquals("Poste 2", stats.posteLePlusSignale().numero());
        assertEquals(2, stats.posteLePlusSignale().nombreIncidents());
    }
}
