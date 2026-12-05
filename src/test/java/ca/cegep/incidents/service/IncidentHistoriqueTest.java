package ca.cegep.incidents.service;

import ca.cegep.incidents.controller.IncidentController;
import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.ChangementStatut;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class IncidentHistoriqueTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private PosteRepository posteRepository;

    @InjectMocks
    private IncidentService service;

    private Incident incident;

    @BeforeEach
    void setUp() {
        incident = new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 1L,
                LocalDateTime.of(2026, 12, 1, 9, 0), null);
    }

    @Test
    void creer_enregistreEntreeInitialeOuvertDansHistorique() {
        when(posteRepository.findById(1L))
                .thenReturn(Optional.of(new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, 1L)));
        when(incidentRepository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        Incident cree = service.creer("Clavier brisé", Priorite.MOYENNE, 1L, null);

        assertEquals(1, cree.getHistoriqueStatuts().size());
        ChangementStatut initial = cree.getHistoriqueStatuts().get(0);
        assertNull(initial.statutPrecedent());
        assertEquals(Statut.OUVERT, initial.nouveauStatut());
        assertNotNull(initial.dateChangement());
    }

    @Test
    void changerStatutEtAssigner_enregistrentTransitionsDansLOrdre() {
        when(incidentRepository.findById(1L)).thenReturn(Optional.of(incident));
        when(incidentRepository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        service.assignerTechnicien(1L, "alice");
        service.changerStatut(1L, Statut.EN_COURS);
        service.changerStatut(1L, Statut.RESOLU);

        List<ChangementStatut> historique = service.listerHistorique(1L);
        assertEquals(4, historique.size());
        assertEquals(Statut.OUVERT, historique.get(0).nouveauStatut());
        assertEquals(Statut.OUVERT, historique.get(1).statutPrecedent());
        assertEquals(Statut.ASSIGNE, historique.get(1).nouveauStatut());
        assertEquals(Statut.ASSIGNE, historique.get(2).statutPrecedent());
        assertEquals(Statut.EN_COURS, historique.get(2).nouveauStatut());
        assertEquals(Statut.EN_COURS, historique.get(3).statutPrecedent());
        assertEquals(Statut.RESOLU, historique.get(3).nouveauStatut());
    }

    @Test
    void endpointHistorique_retourne200EtTransitions() throws Exception {
        IncidentService serviceMock = mock(IncidentService.class);
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new IncidentController(serviceMock))
                .setControllerAdvice(new GestionnaireErreurs())
                .build();

        List<ChangementStatut> transitions = List.of(
                new ChangementStatut(null, Statut.OUVERT, LocalDateTime.of(2026, 12, 1, 9, 0)),
                new ChangementStatut(Statut.OUVERT, Statut.EN_COURS, LocalDateTime.of(2026, 12, 1, 10, 0)));
        when(serviceMock.listerHistorique(1L)).thenReturn(transitions);

        mockMvc.perform(get("/api/incidents/1/historique"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nouveauStatut").value("OUVERT"))
                .andExpect(jsonPath("$[1].statutPrecedent").value("OUVERT"))
                .andExpect(jsonPath("$[1].nouveauStatut").value("EN_COURS"));
    }

    @Test
    void endpointHistorique_incidentInexistant_retourne404() throws Exception {
        IncidentService serviceMock = mock(IncidentService.class);
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new IncidentController(serviceMock))
                .setControllerAdvice(new GestionnaireErreurs())
                .build();

        when(serviceMock.listerHistorique(99L)).thenThrow(new RessourceIntrouvableException("Incident", 99L));

        mockMvc.perform(get("/api/incidents/99/historique"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erreur").value("Incident introuvable avec l'id 99"));
    }
}
