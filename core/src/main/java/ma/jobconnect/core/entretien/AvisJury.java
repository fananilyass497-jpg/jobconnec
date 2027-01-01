package ma.jobconnect.core.entretien;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** Avis du jury sur un entretien : grille notée et décision finale (F-13). */
@Entity
@Table(name = "avis_jury")
public class AvisJury {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "creneau_id", nullable = false)
    private Creneau creneau;

    @ElementCollection
    @CollectionTable(name = "avis_jury_critere", joinColumns = @JoinColumn(name = "avis_id"))
    private List<CritereNote> grille = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "decision", nullable = false, length = 20)
    private DecisionFinale decision;

    protected AvisJury() {
        // requis par JPA
    }

    public AvisJury(Creneau creneau, List<CritereNote> grille, DecisionFinale decision) {
        if (grille == null || grille.isEmpty()) {
            throw new IllegalArgumentException("La grille d'entretien ne peut pas être vide");
        }
        if (decision == null) {
            throw new IllegalArgumentException("La décision finale est obligatoire");
        }
        this.creneau = creneau;
        this.grille = new ArrayList<>(grille);
        this.decision = decision;
    }

    public Creneau getCreneau() {
        return creneau;
    }

    public List<CritereNote> getGrille() {
        return grille;
    }

    public DecisionFinale getDecision() {
        return decision;
    }
}
