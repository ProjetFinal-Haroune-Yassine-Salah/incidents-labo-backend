package ca.cegep.incidents.service;

import ca.cegep.incidents.model.EtatPoste;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentFiltrageServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private PosteRepository posteRepository;

    @InjectMocks
    private IncidentService service;

    private Incident incident1;
    private Incident incident2;
    private Incident incident3;

    @BeforeEach
    void setUp() {
        incident1 = new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 3L,
                LocalDateTime.of(2026, 11, 20, 9, 0), "Alice");
        incident2 = new Incident(2L, "Souris lente", Priorite.BASSE, Statut.EN_COURS, 4L,
                LocalDateTime.of(2026, 11, 25, 14, 0), "Bob");
        incident3 = new Incident(3L, "Clavier bloqué", Priorite.MOYENNE, Statut.RESOLU, 1L,
                LocalDateTime.of(2026, 11, 28, 16, 0), null);
    }

    @Test
    void rechercher_sansCritere_delegueALister() {
        when(incidentRepository.findAll()).thenReturn(List.of(incident1, incident2));

        List<Incident> resultat = service.rechercher(new FiltreIncidents(null, null, null, null, null, "  "));

        assertEquals(2, resultat.size());
        verify(posteRepository, never()).findByLocalId(anyLong());
    }

    @Test
    void rechercher_parLocalId_retourneSeulementIncidentsDuLocal() {
        when(posteRepository.findByLocalId(1L)).thenReturn(List.of(
                new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, 1L),
                new Poste(3L, "Poste 3", EtatPoste.HORS_SERVICE, 1L)));
        when(incidentRepository.findAll()).thenReturn(List.of(incident1, incident2, incident3));

        List<Incident> resultat = service.rechercher(new FiltreIncidents(1L, null, null, null, null, null));

        assertEquals(List.of(1L, 3L), resultat.stream().map(Incident::getId).toList());
    }

    @Test
    void rechercher_parPrioriteEtStatut_filtreCorrectement() {
        when(incidentRepository.findAll()).thenReturn(List.of(incident1, incident2, incident3));

        List<Incident> resultat = service.rechercher(
                new FiltreIncidents(null, "basse", "en_cours", null, null, null));

        assertEquals(1, resultat.size());
        assertEquals(2L, resultat.get(0).getId());
    }

    @Test
    void rechercher_parPlageDeDates_inclutBornes() {
        when(incidentRepository.findAll()).thenReturn(List.of(incident1, incident2, incident3));

        List<Incident> resultat = service.rechercher(new FiltreIncidents(
                null, null, null, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 25), null));

        assertEquals(List.of(1L, 2L), resultat.stream().map(Incident::getId).toList());
    }

    @Test
    void rechercher_plageDatesInvalide_lanceIllegalArgumentException() {
        FiltreIncidents filtre = new FiltreIncidents(
                null, null, null, LocalDate.of(2026, 11, 28), LocalDate.of(2026, 11, 20), null);

        assertThrows(IllegalArgumentException.class, () -> service.rechercher(filtre));
        verify(incidentRepository, never()).findAll();
    }

    @Test
    void rechercher_parTexteLibre_chercheDansDescriptionEtTechnicien() {
        when(incidentRepository.findAll()).thenReturn(List.of(incident1, incident2, incident3));

        List<Incident> parDescription = service.rechercher(
                new FiltreIncidents(null, null, null, null, null, "clavier"));
        List<Incident> parTechnicien = service.rechercher(
                new FiltreIncidents(null, null, null, null, null, "ALI"));

        assertAll(
                () -> assertEquals(List.of(3L), parDescription.stream().map(Incident::getId).toList()),
                () -> assertEquals(List.of(1L), parTechnicien.stream().map(Incident::getId).toList()));
    }
}
