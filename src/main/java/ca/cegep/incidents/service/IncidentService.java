package ca.cegep.incidents.service;

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.model.EtatPoste;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** Logique métier des incidents. */
@Service
public class IncidentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(IncidentService.class);
    private static final int SEUIL_HORS_SERVICE_DEFAUT = 3;

    private final IncidentRepository repository;
    private final PosteRepository posteRepository;

    @Value("${incidents.seuil-hors-service:3}")
    private int seuilHorsService = SEUIL_HORS_SERVICE_DEFAUT;

    public IncidentService(IncidentRepository repository, PosteRepository posteRepository) {
        this.repository = repository;
        this.posteRepository = posteRepository;
    }

    public void setSeuilHorsService(int seuilHorsService) {
        this.seuilHorsService = seuilHorsService;
    }

    public List<Incident> lister() {
        return repository.findAll();
    }

    public List<Incident> rechercher(FiltreIncidents filtre) {
        if (filtre == null || filtre.estVide()) {
            return lister();
        }
        if (filtre.dateDebut() != null && filtre.dateFin() != null
                && filtre.dateDebut().isAfter(filtre.dateFin())) {
            throw new IllegalArgumentException("La date de début ne peut pas dépasser la date de fin");
        }

        Set<Long> postesDuLocal = filtre.localId() == null
                ? null
                : posteRepository.findByLocalId(filtre.localId()).stream()
                        .map(Poste::getId)
                        .collect(Collectors.toSet());

        String terme = (filtre.recherche() == null || filtre.recherche().isBlank())
                ? null
                : filtre.recherche().trim().toLowerCase(Locale.ROOT);

        return repository.findAll().stream()
                .filter(incident -> correspondAuFiltre(incident, filtre, postesDuLocal, terme))
                .toList();
    }

    private boolean correspondAuFiltre(
            Incident incident,
            FiltreIncidents filtre,
            Set<Long> postesDuLocal,
            String terme) {
        if (postesDuLocal != null && !postesDuLocal.contains(incident.getPosteId())) {
            return false;
        }
        if (filtre.priorite() != null && !filtre.priorite().isBlank()
                && (incident.getPriorite() == null
                        || !filtre.priorite().equalsIgnoreCase(incident.getPriorite().name()))) {
            return false;
        }
        if (filtre.statut() != null && !filtre.statut().isBlank()
                && (incident.getStatut() == null
                        || !filtre.statut().equalsIgnoreCase(incident.getStatut().name()))) {
            return false;
        }
        if (filtre.dateDebut() != null || filtre.dateFin() != null) {
            if (incident.getDateSignalement() == null) {
                return false;
            }
            LocalDate dateIncident = incident.getDateSignalement().toLocalDate();
            if (filtre.dateDebut() != null && dateIncident.isBefore(filtre.dateDebut())) {
                return false;
            }
            if (filtre.dateFin() != null && dateIncident.isAfter(filtre.dateFin())) {
                return false;
            }
        }
        if (terme != null) {
            return contientTerme(incident.getDescription(), terme)
                    || contientTerme(incident.getTechnicienAssigne(), terme);
        }
        return true;
    }

    private boolean contientTerme(String valeur, String terme) {
        return valeur != null && valeur.toLowerCase(Locale.ROOT).contains(terme);
    }

    public Incident trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Incident", id));
    }

    public Incident creer(String description, Priorite priorite, Long posteId, String technicienAssigne) {
        validerChampsIncident(description, priorite, posteId);
        Incident incident = new Incident(null, description, priorite, Statut.OUVERT, posteId,
                LocalDateTime.now(), technicienAssigne);
        Incident sauvegarde = repository.save(incident);
        verifierMiseHorsServiceAutomatique(posteId);
        return sauvegarde;
    }

    public Incident modifier(Long id, String description, Priorite priorite, Long posteId, String technicienAssigne) {
        Incident incident = trouver(id);
        validerChampsIncident(description, priorite, posteId);
        incident.setDescription(description);
        incident.setPriorite(priorite);
        incident.setPosteId(posteId);
        incident.setTechnicienAssigne(technicienAssigne);
        Incident sauvegarde = repository.save(incident);
        verifierMiseHorsServiceAutomatique(posteId);
        return sauvegarde;
    }

    public void supprimer(Long id) {
        trouver(id);
        repository.deleteById(id);
    }

    public Incident changerStatut(Long id, Statut nouveauStatut) {
        if (nouveauStatut == null) {
            throw new IllegalArgumentException("Le statut est obligatoire");
        }
        Incident incident = trouver(id);
        if (incident.getStatut() == Statut.FERME) {
            throw new IllegalStateException("Impossible de changer le statut d'un incident déjà fermé");
        }
        appliquerNouveauStatut(incident, nouveauStatut);
        return repository.save(incident);
    }

    /** Retourne la chronologie des changements de statut d'un incident. */
    public List<ChangementStatut> listerHistorique(Long id) {
        return trouver(id).getHistoriqueStatuts();
    }

    /** Assigne un technicien à un incident et met à jour son statut si nécessaire. */
    public Incident assignerTechnicien(Long id, String technicien) {
        Incident incident = trouver(id);
        if (incident.getStatut() == Statut.FERME) {
            throw new IllegalStateException("Impossible d'assigner un technicien à un incident déjà fermé");
        }

        validerNomTechnicien(technicien);
        String nomFormate = formaterNomTechnicien(technicien);

        incident.setTechnicienAssigne(nomFormate);
        appliquerNouveauStatut(incident, determinerStatutApresAssignation(incident.getStatut()));

        LOGGER.info("Technicien {} assigné à l'incident #{}", nomFormate, incident.getId());
        return repository.save(incident);
    }

    private void appliquerNouveauStatut(Incident incident, Statut nouveauStatut) {
        Statut ancienStatut = incident.getStatut();
        incident.setStatut(nouveauStatut);
        incident.enregistrerChangementStatut(ancienStatut, nouveauStatut);
    }

    /** Calcule le délai cible de résolution (en heures) selon la priorité. */
    public int calculerDelaiCibleHeures(Priorite priorite, int heuresEcoulees) {
        if (priorite == null) {
            throw new IllegalArgumentException("La priorité est obligatoire");
        }
        return priorite.calculerDelaiCibleHeures(heuresEcoulees);
    }

    /** Vérifie les champs obligatoires et l'existence du poste visé. */
    private void validerChampsIncident(String description, Priorite priorite, Long posteId) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La description est obligatoire");
        }
        if (priorite == null) {
            throw new IllegalArgumentException("La priorité est obligatoire");
        }
        if (posteId == null) {
            throw new IllegalArgumentException("Le posteId est obligatoire");
        }
        posteRepository.findById(posteId)
                .orElseThrow(() -> new RessourceIntrouvableException("Poste", posteId));
    }

    /** Refuse un nom de technicien vide ou uniquement composé d'espaces. */
    private void validerNomTechnicien(String technicien) {
        if (technicien == null || technicien.isBlank()) {
            throw new IllegalArgumentException("Le nom du technicien est obligatoire");
        }
    }

    /** Met la première lettre en majuscule et le reste en minuscules (ex. "aLiCe" -> "Alice"). */
    private String formaterNomTechnicien(String technicien) {
        String nettoye = technicien.trim();
        return Character.toUpperCase(nettoye.charAt(0))
                + nettoye.substring(1).toLowerCase(Locale.ROOT);
    }

    /** Un incident déjà EN_COURS le reste ; sinon il passe à ASSIGNE. */
    private Statut determinerStatutApresAssignation(Statut statutActuel) {
        return statutActuel == Statut.EN_COURS ? Statut.EN_COURS : Statut.ASSIGNE;
    }

    /** Met le poste HORS_SERVICE si le seuil d'incidents HAUTE actifs (application.properties / ConfigMap) est atteint. */
    private void verifierMiseHorsServiceAutomatique(Long posteId) {
        if (seuilHorsService <= 0) {
            return;
        }
        long incidentsHauteActifs = repository.findAll().stream()
                .filter(incident -> estIncidentHauteActif(incident, posteId))
                .count();

        if (incidentsHauteActifs < seuilHorsService) {
            return;
        }

        posteRepository.findById(posteId).ifPresent(poste -> {
            if (poste.getEtat() != EtatPoste.HORS_SERVICE) {
                poste.setEtat(EtatPoste.HORS_SERVICE);
                posteRepository.save(poste);
                LOGGER.warn("Poste #{} mis HORS_SERVICE automatiquement ({} incidents HAUTE non résolus)",
                        posteId, incidentsHauteActifs);
            }
        });
    }

    private boolean estIncidentHauteActif(Incident incident, Long posteId) {
        return posteId.equals(incident.getPosteId())
                && incident.getPriorite() == Priorite.HAUTE
                && incident.getStatut() != Statut.RESOLU
                && incident.getStatut() != Statut.FERME;
    }
}
