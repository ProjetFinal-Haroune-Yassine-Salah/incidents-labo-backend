package ca.cegep.incidents.controller;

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

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@ExtendWith(MockitoExtension.class)
public class IncidentExportControllerTest {
     @Mock
    private IncidentService service;

    private MockMvc mockMvc;

    private final Incident incident = new Incident(1L, "Clavier brise", Priorite.HAUTE, Statut.OUVERT, 3L,
            LocalDateTime.of(2026, 11, 20, 10, 30), null);

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new IncidentController(service)).build();
    }

    @Test
    void exporterCsv_sansFiltre_retourneUnFichierCsvATelecharger() throws Exception {
        // Arrange
        when(service.lister()).thenReturn(List.of(incident));

        // Act
        String contenu = mockMvc.perform(get("/api/incidents/export"))
                // Assert
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"incidents.csv\""))
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertTrue(contenu.contains("1;Clavier brise;HAUTE;OUVERT;3;2026-11-20 10:30;"));
    }

    @Test
    void exporterCsv_avecFiltre_utiliseLaRecherche() throws Exception {
        // Arrange
        when(service.rechercher(any(FiltreIncidents.class))).thenReturn(List.of(incident));

        // Act
        mockMvc.perform(get("/api/incidents/export").param("priorite", "HAUTE"))
                // Assert
                .andExpect(status().isOk());

        verify(service).rechercher(any(FiltreIncidents.class));
        verify(service, never()).lister();
    }
    
    
}
