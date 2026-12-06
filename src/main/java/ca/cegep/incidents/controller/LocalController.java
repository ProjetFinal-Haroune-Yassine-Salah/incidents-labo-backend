package ca.cegep.incidents.controller;

import ca.cegep.incidents.dto.LocalRequest;
import ca.cegep.incidents.dto.StatistiquesLocal;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.service.LocalService;
import ca.cegep.incidents.service.StatistiquesService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** CONTRÔLEUR REST : gestion des locaux. */
@RestController
@RequestMapping("/api/locaux")
public class LocalController {

    private final LocalService service;
    private final StatistiquesService statistiquesService;

    public LocalController(LocalService service, StatistiquesService statistiquesService) {
        this.service = service;
        this.statistiquesService = statistiquesService;
    }

    @GetMapping
    public List<Local> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public Local trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Local creer(@RequestBody LocalRequest requete) {
        return service.creer(requete.nom(), requete.batiment());
    }

    @PutMapping("/{id}")
    public Local modifier(@PathVariable Long id, @RequestBody LocalRequest requete) {
        return service.modifier(id, requete.nom(), requete.batiment());
    }

    @GetMapping("/{id}/statistiques")
    public StatistiquesLocal statistiques(@PathVariable Long id) {
        return statistiquesService.calculerPourLocal(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
