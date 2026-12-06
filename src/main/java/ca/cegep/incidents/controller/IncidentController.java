package ca.cegep.incidents.controller;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ca.cegep.incidents.dto.AssignationRequest;
import ca.cegep.incidents.dto.IncidentRequest;
import ca.cegep.incidents.dto.StatutRequest;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.service.FiltreIncidents;
import ca.cegep.incidents.service.IncidentCsvExporter;
import ca.cegep.incidents.service.IncidentService;
/** CONTRÔLEUR REST : signalement et suivi des incidents. */
@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService service;

    public IncidentController(IncidentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Incident> lister(
            @RequestParam(required = false) Long localId,
            @RequestParam(required = false) String priorite,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(required = false) String recherche){
                return listerSelonFiltre(new FiltreIncidents(localId, priorite, statut, dateDebut, dateFin, recherche));
    }

     @GetMapping("/export")
    public ResponseEntity<byte[]> exporterCsv(
            @RequestParam(required = false) Long localId,
            @RequestParam(required = false) String priorite,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(required = false) String recherche) {
        List<Incident> incidents = listerSelonFiltre(
                new FiltreIncidents(localId, priorite, statut, dateDebut, dateFin, recherche));
        // Le BOM UTF-8 permet à Excel d'afficher correctement les accents
        String csv = "\uFEFF" + IncidentCsvExporter.exporter(incidents);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"incidents.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    private List<Incident> listerSelonFiltre(FiltreIncidents filtre) {
        if (filtre.estVide()) {
            return service.lister();
        }
        return service.rechercher(filtre);
    }

    @GetMapping("/{id}")
    public Incident trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Incident creer(@RequestBody IncidentRequest requete) {
        Priorite priorite = Priorite.depuisChaine(requete.priorite());
        return service.creer(requete.description(), priorite, requete.posteId(), requete.technicienAssigne());
    }

    @PutMapping("/{id}")
    public Incident modifier(@PathVariable Long id, @RequestBody IncidentRequest requete) {
        Priorite priorite = Priorite.depuisChaine(requete.priorite());
        return service.modifier(id, requete.description(), priorite, requete.posteId(), requete.technicienAssigne());
    }

    @PatchMapping("/{id}/statut")
    public Incident changerStatut(@PathVariable Long id, @RequestBody StatutRequest requete) {
        return service.changerStatut(id, Statut.depuisChaine(requete.statut()));
    }

    @PatchMapping("/{id}/assigner")
    public Incident assignerTechnicien(@PathVariable Long id, @RequestBody AssignationRequest requete) {
        return service.assignerTechnicien(id, requete.technicien());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @GetMapping("/{id}/historique")
    public List<ChangementStatut> historique(@PathVariable Long id) {
        return service.listerHistorique(id);
    }

    @GetMapping("/{id}/delai-cible")
    public Map<String, Integer> delaiCible(@PathVariable Long id, @RequestParam int heuresEcoulees) {
        Incident incident = service.trouver(id);
        return Map.of("delaiCibleHeures", service.calculerDelaiCibleHeures(incident.getPriorite(), heuresEcoulees));
    }
}
