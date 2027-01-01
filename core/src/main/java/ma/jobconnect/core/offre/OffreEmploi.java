package ma.jobconnect.core.offre;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Offre d'emploi (CDI / CDD). */
@Entity
@DiscriminatorValue("EMPLOI")
public class OffreEmploi extends Offre {

    @Column(name = "teletravail")
    private Boolean teletravail;

    protected OffreEmploi() {
        // requis par JPA
    }

    public OffreEmploi(Entreprise entreprise, String poste, String lieu, TypeContrat contrat,
                       Integer salaire, Boolean teletravail) {
        super(entreprise, poste, lieu, contrat, salaire);
        this.teletravail = teletravail;
    }

    public Boolean getTeletravail() {
        return teletravail;
    }
}
