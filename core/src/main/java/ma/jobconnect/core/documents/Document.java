package ma.jobconnect.core.documents;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import ma.jobconnect.core.candidat.CandidatProfil;

/**
 * Métadonnées d'un document candidat (F-04). Le contenu est stocké hors base,
 * sous un nom aléatoire ; seul ce nom est conservé ici.
 */
@Entity
@Table(name = "document")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "profil_id", nullable = false)
    private CandidatProfil profil;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_document", nullable = false, length = 20)
    private TypeDocument type;

    @Column(name = "nom_original", nullable = false, length = 255)
    private String nomOriginal;

    @Column(name = "nom_stocke", nullable = false, unique = true, length = 80)
    private String nomStocke;

    @Column(name = "type_mime", nullable = false, length = 50)
    private String typeMime;

    @Column(name = "taille", nullable = false)
    private long taille;

    @Column(name = "cree_le", nullable = false, updatable = false)
    private LocalDateTime creeLe;

    protected Document() {
        // requis par JPA
    }

    public Document(CandidatProfil profil, TypeDocument type, String nomOriginal,
                    String nomStocke, String typeMime, long taille) {
        this.profil = profil;
        this.type = type;
        this.nomOriginal = nomOriginal;
        this.nomStocke = nomStocke;
        this.typeMime = typeMime;
        this.taille = taille;
    }

    @PrePersist
    void initialiserDateCreation() {
        this.creeLe = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public CandidatProfil getProfil() {
        return profil;
    }

    public TypeDocument getType() {
        return type;
    }

    public String getNomOriginal() {
        return nomOriginal;
    }

    public String getNomStocke() {
        return nomStocke;
    }

    public String getTypeMime() {
        return typeMime;
    }

    public long getTaille() {
        return taille;
    }
}
