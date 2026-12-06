package ca.cegep.incidents.controller;

import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.service.IncidentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class IncidentControllerTest {

    @Mock
    private IncidentService service;

    private MockMvc mockMvc;

    private Incident incidentExemple;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new IncidentController(service))
                .setControllerAdvice(new GestionnaireErreurs())
                .build();
        incidentExemple = new Incident(
                1L,
                "Écran noir",
                Priorite.HAUTE,
                Statut.OUVERT,
                3L,
                LocalDateTime.of(2026, 11, 20, 10, 0),
                null);
    }

    @Test
    void lister_retourne200EtListeIncidents() throws Exception {
        when(service.lister()).thenReturn(List.of(incidentExemple));

        mockMvc.perform(get("/api/incidents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].description").value("Écran noir"))
                .andExpect(jsonPath("$[0].priorite").value("HAUTE"));
    }

    @Test
    void trouver_idExistant_retourne200() throws Exception {
        when(service.trouver(1L)).thenReturn(incidentExemple);

        mockMvc.perform(get("/api/incidents/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.statut").value("OUVERT"));
    }

    @Test
    void trouver_idInexistant_retourne404AvecMessageErreur() throws Exception {
        when(service.trouver(999L)).thenThrow(new RessourceIntrouvableException("Incident", 999L));

        mockMvc.perform(get("/api/incidents/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erreur").value("Incident introuvable avec l'id 999"));
    }

    @Test
    void creer_requeteValide_retourne201() throws Exception {
        when(service.creer("Clavier HS", Priorite.MOYENNE, 2L, "Alex")).thenReturn(incidentExemple);

        mockMvc.perform(post("/api/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Clavier HS",
                                  "priorite": "MOYENNE",
                                  "posteId": 2,
                                  "technicienAssigne": "Alex"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).creer("Clavier HS", Priorite.MOYENNE, 2L, "Alex");
    }

    @Test
    void creer_argumentInvalide_retourne400AvecMessageErreur() throws Exception {
        when(service.creer(any(), any(), anyLong(), any()))
                .thenThrow(new IllegalArgumentException("La description est obligatoire"));

        mockMvc.perform(post("/api/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "",
                                  "priorite": "HAUTE",
                                  "posteId": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("La description est obligatoire"));
    }

    @Test
    void creer_prioriteInvalide_retourne400() throws Exception {
        mockMvc.perform(post("/api/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Écran noir",
                                  "priorite": "URGENTE",
                                  "posteId": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("Priorité invalide : URGENTE"));
    }

    @Test
    void modifier_requeteValide_retourne200() throws Exception {
        when(service.modifier(1L, "Mise à jour", Priorite.BASSE, 2L, "Sam")).thenReturn(incidentExemple);

        mockMvc.perform(put("/api/incidents/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Mise à jour",
                                  "priorite": "BASSE",
                                  "posteId": 2,
                                  "technicienAssigne": "Sam"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).modifier(1L, "Mise à jour", Priorite.BASSE, 2L, "Sam");
    }

    @Test
    void changerStatut_incidentFerme_retourne409AvecMessageErreur() throws Exception {
        when(service.changerStatut(1L, Statut.EN_COURS))
                .thenThrow(new IllegalStateException("Impossible de changer le statut d'un incident déjà fermé"));

        mockMvc.perform(patch("/api/incidents/1/statut")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\": \"EN_COURS\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erreur").value("Impossible de changer le statut d'un incident déjà fermé"));
    }

    @Test
    void assignerTechnicien_requeteValide_retourne200() throws Exception {
        incidentExemple.setTechnicienAssigne("Alice");
        incidentExemple.setStatut(Statut.ASSIGNE);
        when(service.assignerTechnicien(1L, "alice")).thenReturn(incidentExemple);

        mockMvc.perform(patch("/api/incidents/1/assigner")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"technicien\": \"alice\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.technicienAssigne").value("Alice"))
                .andExpect(jsonPath("$.statut").value("ASSIGNE"));

        verify(service).assignerTechnicien(1L, "alice");
    }

    @Test
    void supprimer_idExistant_retourne204() throws Exception {
        mockMvc.perform(delete("/api/incidents/1"))
                .andExpect(status().isNoContent());

        verify(service).supprimer(1L);
    }

    @Test
    void delaiCible_retourne200EtDelaiCalcule() throws Exception {
        when(service.trouver(1L)).thenReturn(incidentExemple);
        when(service.calculerDelaiCibleHeures(Priorite.HAUTE, 3)).thenReturn(4);

        mockMvc.perform(get("/api/incidents/1/delai-cible").param("heuresEcoulees", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.delaiCibleHeures").value(4));

        verify(service).calculerDelaiCibleHeures(Priorite.HAUTE, 3);
    }
}
