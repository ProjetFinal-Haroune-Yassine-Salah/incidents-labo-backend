package ca.cegep.incidents.controller;

import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.service.FiltreIncidents;
import ca.cegep.incidents.service.IncidentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class IncidentFiltrageControllerTest {

    @Mock
    private IncidentService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new IncidentController(service))
                .setControllerAdvice(new GestionnaireErreurs())
                .build();
    }

    @Test
    void lister_sansParametres_appelleListerClassique() throws Exception {
        Incident incident = new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 3L,
                LocalDateTime.of(2026, 11, 20, 10, 0), null);
        when(service.lister()).thenReturn(List.of(incident));

        mockMvc.perform(get("/api/incidents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(service).lister();
        verify(service, never()).rechercher(any());
    }

    @Test
    void lister_avecParametres_transmetFiltresAuService() throws Exception {
        Incident incident = new Incident(2L, "Souris HS", Priorite.HAUTE, Statut.OUVERT, 3L,
                LocalDateTime.of(2026, 11, 22, 11, 0), "Alice");
        when(service.rechercher(any(FiltreIncidents.class))).thenReturn(List.of(incident));

        mockMvc.perform(get("/api/incidents")
                        .param("localId", "1")
                        .param("priorite", "HAUTE")
                        .param("statut", "OUVERT")
                        .param("dateDebut", "2026-11-20")
                        .param("dateFin", "2026-11-25")
                        .param("recherche", "souris"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2));

        verify(service).rechercher(new FiltreIncidents(
                1L,
                "HAUTE",
                "OUVERT",
                LocalDate.of(2026, 11, 20),
                LocalDate.of(2026, 11, 25),
                "souris"));
        verify(service, never()).lister();
    }

    @Test
    void lister_plageDatesInvalide_retourne400() throws Exception {
        when(service.rechercher(any(FiltreIncidents.class)))
                .thenThrow(new IllegalArgumentException("La date de début ne peut pas dépasser la date de fin"));

        mockMvc.perform(get("/api/incidents")
                        .param("dateDebut", "2026-11-28")
                        .param("dateFin", "2026-11-20"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("La date de début ne peut pas dépasser la date de fin"));
    }
}
