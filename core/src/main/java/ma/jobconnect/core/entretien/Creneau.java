package ma.jobconnect.core.entretien;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import ma.jobconnect.core.candidature.Candidature;
import ma.jobconnect.core.offre.Offre;

import java.time.LocalDateTime;

/**
 * Créneau d'entretien d'un évaluateur (F-11).
 * Réservé par une candidature ; @Version sert de verrou optimiste (RM-07).
 */
@Entity
@Table(name = "creneau")
public class Creneau {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @ManyToOne(optional = false)
    @JoinColumn(name = "evaluateur_id", nullable = false)
    private Evaluateur evaluateur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private Offre offre;

    @Column(name = "debut", nullable = false)
    private LocalDateTime debut;

    @Column(name = "fin", nullable = false)
    private LocalDateTime fin;

    @ManyToOne
    @JoinColumn(name = "candidature_id")
    private Candidature candidature;

    @Column(name = "confirme", nullable = false)
    private boolean confirme;

    @Column(name = "reserve_le")
    private LocalDateTime reserveLe;

    /** Vrai une fois le rappel J-1 envoyé (F-10), pour ne pas le renvoyer. */
    @Column(name = "rappel_envoye", nullable = false)
    private boolean rappelEnvoye;

    @Column(name = "cree_le", nullable = false, updatable = false)
    private LocalDateTime creeLe;

    protected Creneau() {
        // requis par JPA
    }

    public Creneau(Evaluateur evaluateur, Offre offre, LocalDateTime debut, LocalDateTime fin) {
        if (!fin.isAfter(debut)) {
            throw new IllegalArgumentException("La fin du créneau doit être après son début");
        }
        this.evaluateur = evaluateur;
        this.offre = offre;
        this.debut = debut;
        this.fin = fin;
        this.confirme = false;
    }

    @PrePersist
    void initialiserDateCreation() {
        this.creeLe = LocalDateTime.now();
    }

    public boolean estReserve() {
        return candidature != null;
    }

    public void reserver(Candidature candidature, LocalDateTime maintenant) {
        if (estReserve()) {
            throw new IllegalStateException("Créneau déjà réservé");
        }
        this.candidature = candidature;
        this.confirme = false;
        this.reserveLe = maintenant;
    }

    /** Le candidat confirme son créneau. */
    public void confirmer() {
        if (!estReserve()) {
            throw new IllegalStateException("Impossible de confirmer un créneau non réservé");
        }
        this.confirme = true;
    }

    public void liberer() {
        this.candidature = null;
        this.confirme = false;
        this.reserveLe = null;
    }

    /** RM-01 : un créneau réservé et non confirmé 24 h avant l'entretien est libéré. */
    public boolean doitEtreLibere(LocalDateTime maintenant) {
        return estReserve() && !confirme && !maintenant.isBefore(debut.minusHours(24));
    }

    /**
     * F-10 : rappel à J-1. Vrai si le créneau réservé commence entre 23 h et 25 h,
     * et que le rappel n'a pas encore été envoyé.
     */
    public boolean doitEtreRappele(LocalDateTime maintenant) {
        return estReserve()
                && !rappelEnvoye
                && !debut.isBefore(maintenant.plusHours(23))
                && debut.isBefore(maintenant.plusHours(25));
    }

    public void marquerRappelEnvoye() {
        this.rappelEnvoye = true;
    }

    public Long getId() {
        return id;
    }

    public Evaluateur getEvaluateur() {
        return evaluateur;
    }

    public Offre getOffre() {
        return offre;
    }

    public LocalDateTime getDebut() {
        return debut;
    }

    public LocalDateTime getFin() {
        return fin;
    }

    public Candidature getCandidature() {
        return candidature;
    }

    public boolean isConfirme() {
        return confirme;
    }
}
