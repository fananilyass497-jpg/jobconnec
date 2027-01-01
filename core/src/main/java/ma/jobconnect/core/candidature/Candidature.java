package ma.jobconnect.core.candidature;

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
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.offre.Offre;

import java.time.LocalDateTime;

/** Candidature d'un profil à une offre (F-06, F-08). */
@Entity
@Table(name = "candidature",
        uniqueConstraints = @UniqueConstraint(columnNames = {"profil_id", "offre_id"}))
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @ManyToOne(optional = false)
    @JoinColumn(name = "profil_id", nullable = false)
    private CandidatProfil profil;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private Offre offre;

    @Enumerated(EnumType.STRING)
    @Column(name = "etape", nullable = false, length = 30)
    private PipelineEtape etape;

    /** Renseignée seulement si le recruteur a forcé la candidature malgré un critère non rempli. */
    @Column(name = "justification_forcage", length = 500)
    private String justificationForcage;

    @Column(name = "cree_le", nullable = false, updatable = false)
    private LocalDateTime creeLe;

    protected Candidature() {
        // requis par JPA
    }

    public Candidature(CandidatProfil profil, Offre offre, String justificationForcage) {
        this.profil = profil;
        this.offre = offre;
        this.etape = PipelineEtape.RECUE;
        this.justificationForcage = justificationForcage;
    }

    @jakarta.persistence.PrePersist
    void initialiserDateCreation() {
        this.creeLe = LocalDateTime.now();
    }

    /** Fait avancer la candidature dans le pipeline ; refuse une transition interdite. */
    public void avancerVers(PipelineEtape cible) {
        if (!etape.peutAller(cible)) {
            throw new IllegalStateException("Transition interdite : " + etape + " -> " + cible);
        }
        this.etape = cible;
    }

    public Long getId() {
        return id;
    }

    public CandidatProfil getProfil() {
        return profil;
    }

    public Offre getOffre() {
        return offre;
    }

    public PipelineEtape getEtape() {
        return etape;
    }

    public LocalDateTime getCreeLe() {
        return creeLe;
    }

    public String getJustificationForcage() {
        return justificationForcage;
    }
}
