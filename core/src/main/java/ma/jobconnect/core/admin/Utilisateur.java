package ma.jobconnect.core.admin;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.OneToOne;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.offre.Entreprise;

import java.util.HashSet;
import java.util.Set;

/** Compte utilisateur de la plateforme, avec ses rôles (F-33). */
@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "utilisateur_role", joinColumns = @JoinColumn(name = "utilisateur_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    private Set<Role> roles = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "entreprise_id")
    private Entreprise entreprise;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    /** Relation 1-1 : un compte candidat est lié à un seul profil, et un profil à un seul compte. */
    @OneToOne
    @JoinColumn(name = "profil_id", unique = true)
    private CandidatProfil profil;

    protected Utilisateur() {
        // requis par JPA
    }

    public Utilisateur(String nom, String email, Set<Role> roles, Entreprise entreprise) {
        if (roles == null || roles.isEmpty()) {
            throw new IllegalArgumentException("Un utilisateur doit avoir au moins un rôle");
        }
        this.nom = nom;
        this.email = email;
        this.roles = new HashSet<>(roles);
        this.entreprise = entreprise;
        this.actif = true;
    }

    public void changerRoles(Set<Role> nouveaux) {
        if (nouveaux == null || nouveaux.isEmpty()) {
            throw new IllegalArgumentException("Un utilisateur doit avoir au moins un rôle");
        }
        this.roles = new HashSet<>(nouveaux);
    }

    public void desactiver() {
        this.actif = false;
    }

    public boolean possede(Role role) {
        return roles.contains(role);
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public boolean isActif() {
        return actif;
    }

    /** Lie le profil au compte ; réservé aux comptes ayant le rôle CANDIDAT. */
    public void lierProfil(CandidatProfil nouveau) {
        if (nouveau == null) {
            throw new IllegalArgumentException("Le profil est obligatoire");
        }
        if (!possede(Role.CANDIDAT)) {
            throw new IllegalStateException("Seul un compte CANDIDAT peut avoir un profil");
        }
        this.profil = nouveau;
    }

    public CandidatProfil getProfil() {
        return profil;
    }
}
