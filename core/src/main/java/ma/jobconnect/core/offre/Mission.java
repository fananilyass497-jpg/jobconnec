package ma.jobconnect.core.offre;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Mission freelance, facturée au tarif journalier. */
@Entity
@DiscriminatorValue("MISSION")
public class Mission extends Offre {

    @Column(name = "tjm")
    private Integer tarifJournalier;

    protected Mission() {
        // requis par JPA
    }

    public Mission(Entreprise entreprise, String poste, String lieu, Integer tarifJournalier) {
        super(entreprise, poste, lieu, TypeContrat.FREELANCE, null);
        this.tarifJournalier = tarifJournalier;
    }

    public Integer getTarifJournalier() {
        return tarifJournalier;
    }
}
