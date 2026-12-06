package ca.cegep.incidents.controller;

import ca.cegep.incidents.dto.StatistiquesLocal;
import ca.cegep.incidents.dto.StatistiquesLocal.PostePlusSignale;
import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.service.LocalService;
import ca.cegep.incidents.service.StatistiquesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class LocalStatistiquesControllerTest {

    @Mock
    private LocalService localService;

    @Mock
    private StatistiquesService statistiquesService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new LocalController(localService, statistiquesService))
                .setControllerAdvice(new GestionnaireErreurs())
                .build();
    }

    @Test
    void statistiques_localExistant_retourne200EtJson() throws Exception {
        StatistiquesLocal stats = new StatistiquesLocal(
                3, 1.5, new PostePlusSignale("Poste 2", 4));
        when(statistiquesService.calculerPourLocal(1L)).thenReturn(stats);

        mockMvc.perform(get("/api/locaux/1/statistiques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.incidentsOuverts").value(3))
                .andExpect(jsonPath("$.tempsMoyenResolutionHeures").value(1.5))
                .andExpect(jsonPath("$.posteLePlusSignale.numero").value("Poste 2"))
                .andExpect(jsonPath("$.posteLePlusSignale.nombreIncidents").value(4));
    }

    @Test
    void statistiques_localInexistant_retourne404() throws Exception {
        when(statistiquesService.calculerPourLocal(99L))
                .thenThrow(new RessourceIntrouvableException("Local", 99L));

        mockMvc.perform(get("/api/locaux/99/statistiques"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erreur").value("Local introuvable avec l'id 99"));
    }
}
