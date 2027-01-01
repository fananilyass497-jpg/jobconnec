package ma.jobconnect.core.offre;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.ArrayList;
import java.util.List;

/**
 * Offre d'emploi, de stage ou de mission (F-02).
 * Héritage SINGLE_TABLE : OffreEmploi, OffreStage, Mission.
 */
@Entity
@Table(name = "offre")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type_offre", discriminatorType = DiscriminatorType.STRING)
public abstract class Offre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @ManyToOne(optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    @Column(name = "poste", nullable = false, length = 150)
    private String poste;

    @Column(name = "lieu", length = 150)
    private String lieu;

    @Enumerated(EnumType.STRING)
    @Column(name = "contrat", nullable = false, length = 20)
    private TypeContrat contrat;

    @Column(name = "salaire")
    private Integer salaire;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutOffre statut;

    @ManyToMany
    @JoinTable(
            name = "offre_competence",
            joinColumns = @JoinColumn(name = "offre_id"),
            inverseJoinColumns = @JoinColumn(name = "competence_id"))
    private List<Competence> competencesExigees = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "offre_critere", joinColumns = @JoinColumn(name = "offre_id"))
    private List<CritereObligatoire> criteres = new ArrayList<>();

    protected Offre() {
        // requis par JPA
    }

    protected Offre(Entreprise entreprise, String poste, String lieu, TypeContrat contrat, Integer salaire) {
        this.entreprise = entreprise;
        this.poste = poste;
        this.lieu = lieu;
        this.contrat = contrat;
        this.salaire = salaire;
        this.statut = StatutOffre.BROUILLON;
    }

    public void publier() {
        this.statut = StatutOffre.PUBLIEE;
    }

    public void archiver() {
        this.statut = StatutOffre.ARCHIVEE;
    }

    public void ajouterCompetence(Competence competence) {
        competencesExigees.add(competence);
    }

    public void ajouterCritere(CritereObligatoire critere) {
        criteres.add(critere);
    }

    public Long getId() {
        return id;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public String getPoste() {
        return poste;
    }

    public String getLieu() {
        return lieu;
    }

    public TypeContrat getContrat() {
        return contrat;
    }

    public Integer getSalaire() {
        return salaire;
    }

    public StatutOffre getStatut() {
        return statut;
    }

    public List<Competence> getCompetencesExigees() {
        return competencesExigees;
    }

    public List<CritereObligatoire> getCriteres() {
        return criteres;
    }
}
