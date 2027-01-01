package ma.jobconnect.core.offre;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/** Un critère obligatoire d'une offre (ex. : ANNEES_EXPERIENCE = "3"). */
@Embeddable
public class CritereObligatoire {

    @Enumerated(EnumType.STRING)
    @Column(name = "type_critere", nullable = false, length = 30)
    private TypeCritere type;

    @Column(name = "valeur", nullable = false, length = 100)
    private String valeur;

    protected CritereObligatoire() {
        // requis par JPA
    }

    public CritereObligatoire(TypeCritere type, String valeur) {
        this.type = type;
        this.valeur = valeur;
    }

    public TypeCritere getType() {
        return type;
    }

    public String getValeur() {
        return valeur;
    }
}
