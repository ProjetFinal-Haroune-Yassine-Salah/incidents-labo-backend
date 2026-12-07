package ca.cegep.incidents.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** MODÈLE : un incident signalé par un étudiant sur un {@link Poste} d'un local. */
public class Incident {

    private Long id;
    private String description;
    private Priorite priorite;
    private Statut statut;
    private Long posteId;
    private LocalDateTime dateSignalement;
    private String technicienAssigne;
    private final List<ChangementStatut> historiqueStatuts = new ArrayList<>();

    public Incident() {
    }

    public Incident(Long id, String description, Priorite priorite, Statut statut, Long posteId,
            LocalDateTime dateSignalement, String technicienAssigne) {
        this.id = id;
        this.description = description;
        this.priorite = priorite;
        this.statut = statut;
        this.posteId = posteId;
        this.dateSignalement = dateSignalement;
        this.technicienAssigne = technicienAssigne;
        // Enregistre le statut initial (ex. OUVERT) dès la création de l'incident.
        if (statut != null) {
            LocalDateTime horodatage = dateSignalement != null ? dateSignalement : LocalDateTime.now();
            this.historiqueStatuts.add(new ChangementStatut(null, statut, horodatage));
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public void setPriorite(Priorite priorite) {
        this.priorite = priorite;
    }

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
    }

    public Long getPosteId() {
        return posteId;
    }

    public void setPosteId(Long posteId) {
        this.posteId = posteId;
    }

    public LocalDateTime getDateSignalement() {
        return dateSignalement;
    }

    public void setDateSignalement(LocalDateTime dateSignalement) {
        this.dateSignalement = dateSignalement;
    }

    public String getTechnicienAssigne() {
        return technicienAssigne;
    }

    public void setTechnicienAssigne(String technicienAssigne) {
        this.technicienAssigne = technicienAssigne;
    }

    public List<ChangementStatut> getHistoriqueStatuts() {
        return Collections.unmodifiableList(historiqueStatuts);
    }

    /** Ajoute une transition horodatée si le statut change réellement. */
    public void enregistrerChangementStatut(Statut statutPrecedent, Statut nouveauStatut) {
        if (statutPrecedent != nouveauStatut) {
            this.historiqueStatuts.add(new ChangementStatut(statutPrecedent, nouveauStatut, LocalDateTime.now()));
        }
    }
}
