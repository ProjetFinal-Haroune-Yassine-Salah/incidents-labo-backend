package ca.cegep.incidents.service;

import ca.cegep.incidents.dto.StatistiquesLocal;
import ca.cegep.incidents.dto.StatistiquesLocal.PostePlusSignale;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Calcul des statistiques d'incidents par local. */
@Service
public class StatistiquesService {

    private final LocalRepository localRepository;
    private final PosteRepository posteRepository;
    private final IncidentRepository incidentRepository;

    public StatistiquesService(
            LocalRepository localRepository,
            PosteRepository posteRepository,
            IncidentRepository incidentRepository) {
        this.localRepository = localRepository;
        this.posteRepository = posteRepository;
        this.incidentRepository = incidentRepository;
    }

    /** Calcule les indicateurs d'incidents pour un local donné. */
    public StatistiquesLocal calculerPourLocal(Long localId) {
        localRepository.findById(localId)
                .orElseThrow(() -> new RessourceIntrouvableException("Local", localId));

        List<Poste> postes = posteRepository.findByLocalId(localId);
        if (postes.isEmpty()) {
            return new StatistiquesLocal(0, null, null);
        }

        Map<Long, Poste> postesParId = postes.stream()
                .collect(Collectors.toMap(Poste::getId, Function.identity()));

        List<Incident> incidentsDuLocal = incidentRepository.findAll().stream()
                .filter(incident -> incident.getPosteId() != null && postesParId.containsKey(incident.getPosteId()))
                .toList();

        if (incidentsDuLocal.isEmpty()) {
            return new StatistiquesLocal(0, null, null);
        }

        long incidentsOuverts = incidentsDuLocal.stream()
                .filter(incident -> incident.getStatut() != Statut.RESOLU && incident.getStatut() != Statut.FERME)
                .count();

        Double tempsMoyen = calculerTempsMoyenResolutionHeures(incidentsDuLocal);
        PostePlusSignale posteLePlusSignale = trouverPosteLePlusSignale(incidentsDuLocal, postesParId);

        return new StatistiquesLocal(incidentsOuverts, tempsMoyen, posteLePlusSignale);
    }

    private Double calculerTempsMoyenResolutionHeures(List<Incident> incidents) {
        OptionalDouble moyenne = incidents.stream()
                .map(this::dureeResolutionHeures)
                .flatMap(Optional::stream)
                .mapToDouble(Double::doubleValue)
                .average();

        if (moyenne.isEmpty()) {
            return null;
        }
        return Math.round(moyenne.getAsDouble() * 100.0) / 100.0;
    }

    private Optional<Double> dureeResolutionHeures(Incident incident) {
        if (incident.getDateSignalement() == null) {
            return Optional.empty();
        }
        Optional<LocalDateTime> dateResolution = trouverDateTransition(incident, Statut.RESOLU)
                .or(() -> trouverDateTransition(incident, Statut.FERME));

        return dateResolution.map(fin -> {
            ZoneId zone = ZoneId.systemDefault();
            long secondes = Math.max(0L, Duration.between(
                    incident.getDateSignalement().atZone(zone),
                    fin.atZone(zone)).toSeconds());
            return secondes / 3600.0;
        });
    }

    private Optional<LocalDateTime> trouverDateTransition(Incident incident, Statut statutCible) {
        return incident.getHistoriqueStatuts().stream()
                .filter(changement -> changement.nouveauStatut() == statutCible)
                .map(ChangementStatut::dateChangement)
                .findFirst();
    }

    private PostePlusSignale trouverPosteLePlusSignale(List<Incident> incidents, Map<Long, Poste> postesParId) {
        Map<Long, Long> comptesParPoste = incidents.stream()
                .collect(Collectors.groupingBy(Incident::getPosteId, Collectors.counting()));

        return comptesParPoste.entrySet().stream()
                .max(Comparator.comparingLong(Map.Entry<Long, Long>::getValue)
                        .thenComparing(Map.Entry::getKey, Comparator.reverseOrder()))
                .map(entree -> new PostePlusSignale(postesParId.get(entree.getKey()).getNumero(), entree.getValue()))
                .orElse(null);
    }
}
