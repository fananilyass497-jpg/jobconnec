package ma.jobconnect.core.admin;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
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
}
