package ma.jobconnect.core.offre;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** Entreprise cliente du cabinet de recrutement. */
@Entity
@Table(name = "entreprise")
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(name = "nom", nullable = false, unique = true, length = 150)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(name = "formule", nullable = false, length = 20)
    private Formule formule;

    protected Entreprise() {
        // requis par JPA
    }

    public Entreprise(String nom, Formule formule) {
        this.nom = nom;
        this.formule = formule;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public Formule getFormule() {
        return formule;
    }
}
