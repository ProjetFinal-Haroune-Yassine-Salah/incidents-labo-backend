package ca.cegep.incidents.controller;

import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.service.PosteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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
    public Poste creer(@RequestBody Map<String, Object> corps) {
        String numero = (String) corps.get("numero");
        String etat = corps.get("etat") != null ? corps.get("etat").toString() : "FONCTIONNEL";
        Long localId = extraireId(corps.get("localId"), "localId");
        return service.creer(numero, etat, localId);
    }

    private Long extraireId(Object valeur, String nomChamp) {
        if (valeur == null || valeur.toString().isBlank()) {
            throw new IllegalArgumentException("Le champ " + nomChamp + " est obligatoire");
        }
        try {
            return Long.valueOf(valeur.toString().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Le champ " + nomChamp + " doit être un entier valide");
        }
    }

    @PatchMapping("/{id}/etat")
    public Poste changerEtat(@PathVariable Long id, @RequestBody Map<String, String> corps) {
        return service.changerEtat(id, corps.get("etat"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
