package ca.cegep.incidents.controller;

import ca.cegep.incidents.dto.AssignationRequest;
import ca.cegep.incidents.dto.IncidentRequest;
import ca.cegep.incidents.dto.StatutRequest;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.service.FiltreIncidents;
import ca.cegep.incidents.service.IncidentService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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
            @RequestParam(required = false) String recherche) {
        FiltreIncidents filtre = new FiltreIncidents(localId, priorite, statut, dateDebut, dateFin, recherche);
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
