package ma.jobconnect.core.candidat;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Identité d'un candidat (embarquée dans CandidatProfil). */
@Embeddable
public class Identite {

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "prenom", nullable = false, length = 100)
    private String prenom;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "telephone", length = 30)
    private String telephone;

    @Column(name = "ville", length = 100)
    private String ville;

    protected Identite() {
        // requis par JPA
    }

    public Identite(String nom, String prenom, String email, String telephone, String ville) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.ville = ville;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getEmail() {
        return email;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getVille() {
        return ville;
    }
}
