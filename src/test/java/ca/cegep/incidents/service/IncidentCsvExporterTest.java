package ca.cegep.incidents.service;

import static org.junit.jupiter.api.Assertions.*;


import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import java.util.List;

public class IncidentCsvExporterTest {

    private static final String ENTETE = "id;description;priorite;statut;posteId;dateSignalement;technicienAssigne";

    private Incident incident(String description, String technicien) {
        return new Incident(1L, description, Priorite.HAUTE, Statut.OUVERT, 3L,
                LocalDateTime.of(2026, 11, 20, 10, 30), technicien);


    }

    @Test
    void exporter_listeVide_retourneSeulementLEntete() {
        // Act
        String csv = IncidentCsvExporter.exporter(List.of());

        // Assert
        assertEquals(ENTETE + "\n", csv);
    
    }

    @Test
    void exporter_unIncident_ecritUneLigneAvecTousLesChamps() {
        // Arrange
        Incident incident = incident("Clavier brise", "Alice");

        // Act
        String csv = IncidentCsvExporter.exporter(List.of(incident));

        // Assert
        assertEquals(ENTETE + "\n" + "1;Clavier brise;HAUTE;OUVERT;3;2026-11-20 10:30;Alice\n", csv);
    
    }

    @Test
    void exporter_technicienNull_laisseLaColonneVide() {
        // Arrange
        Incident incident = incident("Clavier brise", null);

        // Act
        String csv = IncidentCsvExporter.exporter(List.of(incident));

        // Assert
        assertTrue(csv.endsWith("2026-11-20 10:30;\n"));
    
    }

    @Test
    void exporter_descriptionAvecPointVirgule_metLaValeurEntreGuillemets() {
        // Arrange
        Incident incident = incident("Ecran noir; ne demarre plus", "Alice");

        // Act
        String csv = IncidentCsvExporter.exporter(List.of(incident));

        // Assert
        assertTrue(csv.contains(";\"Ecran noir; ne demarre plus\";"));
    
    }

    @Test
    void exporter_descriptionAvecGuillemets_doubleLesGuillemets() {
        // Arrange
        Incident incident = incident("Message \"disque plein\"", "Alice");

        // Act
        String csv = IncidentCsvExporter.exporter(List.of(incident));

        // Assert
        assertTrue(csv.contains(";\"Message \"\"disque plein\"\"\";"));

    }
    
}
