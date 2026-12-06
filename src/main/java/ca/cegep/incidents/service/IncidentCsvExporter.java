package ca.cegep.incidents.service;

import java.time.format.DateTimeFormatter;
import java.util.List;

import ca.cegep.incidents.model.Incident;

public final class IncidentCsvExporter {

     static final String SEPARATEUR = ";";

    private static final String ENTETE = String.join(SEPARATEUR,
            "id", "description", "priorite", "statut", "posteId", "dateSignalement", "technicienAssigne");

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private IncidentCsvExporter() {
    }

    public static String exporter(List<Incident> incidents) {
        StringBuilder csv = new StringBuilder(ENTETE).append("\n");
        for (Incident incident : incidents) {
            csv.append(String.join(SEPARATEUR,
                            valeur(incident.getId()),
                            valeur(incident.getDescription()),
                            valeur(incident.getPriorite()),
                            valeur(incident.getStatut()),
                            valeur(incident.getPosteId()),
                            incident.getDateSignalement() == null ? "" : incident.getDateSignalement().format(FORMAT_DATE),
                            valeur(incident.getTechnicienAssigne())))
                    .append("\n");
        }
        return csv.toString();
    }

    
    private static String valeur(Object valeur) {
        if (valeur == null) {
            return "";
        }
        String texte = valeur.toString();
        if (texte.contains(SEPARATEUR) || texte.contains("\"") || texte.contains("\n") || texte.contains("\r")) {
            return "\"" + texte.replace("\"", "\"\"") + "\"";
        }
        return texte;
    }
    
}
