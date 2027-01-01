package ma.jobconnect.core.entretien;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import ma.jobconnect.core.candidature.Candidature;
import ma.jobconnect.core.offre.Offre;

import java.time.LocalDateTime;

/**
 * Inscription d'une candidature sur la liste d'attente d'une offre (F-09).
 * Quand un créneau se libère, il est proposé au premier inscrit ; il a 6 h pour confirmer (RM-01).
 */
@Entity
@Table(name = "liste_attente")
public class ListeAttente {

    /** Délai accordé au candidat pour confirmer une proposition de créneau (RM-01). */
    public static final int DELAI_REPONSE_HEURES = 6;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private Offre offre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "candidature_id", nullable = false)
    private Candidature candidature;

    @Column(name = "inscrit_le", nullable = false)
    private LocalDateTime inscritLe;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutAttente statut;

    @ManyToOne
    @JoinColumn(name = "creneau_propose_id")
    private Creneau creneauPropose;

    @Column(name = "propose_le")
    private LocalDateTime proposeLe;

    protected ListeAttente() {
        // requis par JPA
    }

    public ListeAttente(Offre offre, Candidature candidature, LocalDateTime maintenant) {
        this.offre = offre;
        this.candidature = candidature;
        this.inscritLe = maintenant;
        this.statut = StatutAttente.EN_ATTENTE;
    }

    public void proposer(Creneau creneau, LocalDateTime maintenant) {
        this.statut = StatutAttente.PROPOSEE;
        this.creneauPropose = creneau;
        this.proposeLe = maintenant;
    }

    /** Vrai si la proposition est en cours et que le délai de réponse est dépassé. */
    public boolean estEchue(LocalDateTime maintenant) {
        return statut == StatutAttente.PROPOSEE
                && !maintenant.isBefore(proposeLe.plusHours(DELAI_REPONSE_HEURES));
    }

    public void expirer() {
        this.statut = StatutAttente.EXPIREE;
    }

    public void confirmer() {
        this.statut = StatutAttente.CONFIRMEE;
    }

    public Long getId() {
        return id;
    }

    public Offre getOffre() {
        return offre;
    }

    public Candidature getCandidature() {
        return candidature;
    }

    public StatutAttente getStatut() {
        return statut;
    }

    public Creneau getCreneauPropose() {
        return creneauPropose;
    }

    public LocalDateTime getProposeLe() {
        return proposeLe;
    }
}
