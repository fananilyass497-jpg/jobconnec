package ma.jobconnect.core.delegation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import ma.jobconnect.core.offre.Entreprise;

/** Recruteur rattaché à une entreprise cliente. */
@Entity
@Table(name = "recruteur")
public class Recruteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @ManyToOne(optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    protected Recruteur() {
        // requis par JPA
    }

    public Recruteur(String nom, String email, Entreprise entreprise) {
        this.nom = nom;
        this.email = email;
        this.entreprise = entreprise;
    }

    public String getEmail() {
        return email;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }
}
