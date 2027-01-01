package ma.jobconnect.core.candidat;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDateTime;

/** Profil candidat (F-01) : identité, prétentions, archivage. */
@Entity
@Table(name = "candidat_profil")
public class CandidatProfil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Embedded
    private Identite identite;

    @Column(name = "salaire_souhaite")
    private Integer salaireSouhaite;

    @Column(name = "archive", nullable = false)
    private boolean archive;

    @Column(name = "cree_le", nullable = false, updatable = false)
    private LocalDateTime creeLe;

    protected CandidatProfil() {
        // requis par JPA
    }

    public CandidatProfil(Identite identite, Integer salaireSouhaite) {
        this.identite = identite;
        this.salaireSouhaite = salaireSouhaite;
        this.archive = false;
    }

    @PrePersist
    void initialiserDateCreation() {
        this.creeLe = LocalDateTime.now();
    }

    /** Modifie l'identité et les prétentions. Un profil archivé ne se modifie plus. */
    public void modifier(Identite nouvelleIdentite, Integer nouveauSalaire) {
        if (archive) {
            throw new ProfilArchiveException(id);
        }
        this.identite = nouvelleIdentite;
        this.salaireSouhaite = nouveauSalaire;
    }

    /** Archive le profil. Opération idempotente. */
    public void archiver() {
        this.archive = true;
    }

    public Long getId() {
        return id;
    }

    public Identite getIdentite() {
        return identite;
    }

    public Integer getSalaireSouhaite() {
        return salaireSouhaite;
    }

    public boolean isArchive() {
        return archive;
    }

    public LocalDateTime getCreeLe() {
        return creeLe;
    }
}
