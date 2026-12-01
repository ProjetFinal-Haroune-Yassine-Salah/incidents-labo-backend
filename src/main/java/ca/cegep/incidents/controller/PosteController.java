package ca.cegep.incidents.controller;

import ca.cegep.incidents.dto.EtatPosteRequest;
import ca.cegep.incidents.dto.PosteRequest;
import ca.cegep.incidents.model.EtatPoste;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.service.PosteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** CONTRÔLEUR REST : gestion des postes informatiques. */
@RestController
@RequestMapping("/api/postes")
public class PosteController {

    private final PosteService service;

    public PosteController(PosteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Poste> lister(@RequestParam(required = false) Long localId) {
        if (localId != null) {
            return service.listerParLocal(localId);
        }
        return service.lister();
    }

    @GetMapping("/{id}")
    public Poste trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Poste creer(@RequestBody PosteRequest requete) {
        EtatPoste etat = (requete.etat() == null || requete.etat().isBlank())
                ? EtatPoste.FONCTIONNEL
                : EtatPoste.depuisChaine(requete.etat());
        return service.creer(requete.numero(), etat, requete.localId());
    }

    @PatchMapping("/{id}/etat")
    public Poste changerEtat(@PathVariable Long id, @RequestBody EtatPosteRequest requete) {
        return service.changerEtat(id, EtatPoste.depuisChaine(requete.etat()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
