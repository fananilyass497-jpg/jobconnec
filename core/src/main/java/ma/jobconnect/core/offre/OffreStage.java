package ma.jobconnect.core.offre;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Offre de stage. */
@Entity
@DiscriminatorValue("STAGE")
public class OffreStage extends Offre {

    @Column(name = "duree_mois")
    private Integer dureeMois;

    protected OffreStage() {
        // requis par JPA
    }

    public OffreStage(Entreprise entreprise, String poste, String lieu, Integer salaire, Integer dureeMois) {
        super(entreprise, poste, lieu, TypeContrat.STAGE, salaire);
        this.dureeMois = dureeMois;
    }

    public Integer getDureeMois() {
        return dureeMois;
    }
}
