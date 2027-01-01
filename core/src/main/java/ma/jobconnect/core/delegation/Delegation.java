package ma.jobconnect.core.delegation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import ma.jobconnect.core.offre.Offre;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Délégation temporaire de la gestion d'une offre entre recruteurs (F-35).
 * Durée entre 1 et 30 jours ; le délégué doit appartenir à la même entreprise que l'offre.
 */
@Entity
@Table(name = "delegation")
public class Delegation {

    static final Duration DUREE_MINIMALE = Duration.ofDays(1);
    static final Duration DUREE_MAXIMALE = Duration.ofDays(30);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private Offre offre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "delegant_id", nullable = false)
    private Recruteur delegant;

    @ManyToOne(optional = false)
    @JoinColumn(name = "delegue_id", nullable = false)
    private Recruteur delegue;

    @Column(name = "debut", nullable = false)
    private LocalDateTime debut;

    @Column(name = "fin", nullable = false)
    private LocalDateTime fin;

    protected Delegation() {
        // requis par JPA
    }

    public Delegation(Offre offre, Recruteur delegant, Recruteur delegue,
                      LocalDateTime debut, LocalDateTime fin) {
        if (delegant == delegue) {
            throw new IllegalArgumentException("Un recruteur ne peut pas se déléguer à lui-même");
        }
        if (delegant.getEntreprise() != offre.getEntreprise()
                || delegue.getEntreprise() != offre.getEntreprise()) {
            throw new IllegalArgumentException("La délégation doit rester dans l'entreprise de l'offre");
        }
        Duration duree = Duration.between(debut, fin);
        if (duree.compareTo(DUREE_MINIMALE) < 0 || duree.compareTo(DUREE_MAXIMALE) > 0) {
            throw new IllegalArgumentException("La délégation doit durer entre 1 et 30 jours");
        }
        this.offre = offre;
        this.delegant = delegant;
        this.delegue = delegue;
        this.debut = debut;
        this.fin = fin;
    }

    /** Vrai si l'instant est dans la période (début inclus, fin exclue). */
    public boolean estActive(LocalDateTime maintenant) {
        return !maintenant.isBefore(debut) && maintenant.isBefore(fin);
    }

    public Offre getOffre() {
        return offre;
    }

    public Recruteur getDelegue() {
        return delegue;
    }

    public LocalDateTime getDebut() {
        return debut;
    }

    public LocalDateTime getFin() {
        return fin;
    }
}
