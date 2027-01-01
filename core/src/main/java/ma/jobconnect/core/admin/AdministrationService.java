package ma.jobconnect.core.admin;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.jobconnect.core.audit.Audited;
import ma.jobconnect.core.offre.Competence;
import ma.jobconnect.core.offre.Entreprise;
import ma.jobconnect.core.offre.Formule;

import java.util.Set;

/** Gestion des utilisateurs, des rôles, des entreprises et du référentiel (F-33). Réservé à ADMIN. */
@Stateless
@RolesAllowed("ADMIN")
public class AdministrationService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    @Audited
    public Utilisateur creerUtilisateur(Utilisateur acteur, String nom, String email,
                                        Set<Role> roles, Long entrepriseId) {
        AdminPolicy.verifierAdmin(acteur);
        if (blanc(nom) || blanc(email) || !email.contains("@")) {
            throw new IllegalArgumentException("Nom et email valide obligatoires");
        }
        Entreprise entreprise = entrepriseId == null ? null : em.find(Entreprise.class, entrepriseId);
        Utilisateur utilisateur = new Utilisateur(nom, email, roles, entreprise);
        em.persist(utilisateur);
        return utilisateur;
    }

    @Audited
    public void changerRoles(Utilisateur acteur, Long utilisateurId, Set<Role> nouveauxRoles) {
        AdminPolicy.verifierAdmin(acteur);
        trouverUtilisateur(utilisateurId).changerRoles(nouveauxRoles);
    }

    @Audited
    public void desactiver(Utilisateur acteur, Long utilisateurId) {
        AdminPolicy.verifierAdmin(acteur);
        trouverUtilisateur(utilisateurId).desactiver();
    }

    @Audited
    public Entreprise creerEntreprise(Utilisateur acteur, String nom, Formule formule) {
        AdminPolicy.verifierAdmin(acteur);
        if (blanc(nom) || formule == null) {
            throw new IllegalArgumentException("Nom et formule d'abonnement obligatoires");
        }
        Entreprise entreprise = new Entreprise(nom, formule);
        em.persist(entreprise);
        return entreprise;
    }

    @Audited
    public Competence ajouterCompetence(Utilisateur acteur, String nom) {
        AdminPolicy.verifierAdmin(acteur);
        if (blanc(nom)) {
            throw new IllegalArgumentException("Le nom de la compétence est obligatoire");
        }
        Competence competence = new Competence(nom);
        em.persist(competence);
        return competence;
    }

    private Utilisateur trouverUtilisateur(Long id) {
        Utilisateur utilisateur = em.find(Utilisateur.class, id);
        if (utilisateur == null) {
            throw new IllegalArgumentException("Utilisateur introuvable : " + id);
        }
        return utilisateur;
    }

    private static boolean blanc(String s) {
        return s == null || s.isBlank();
    }
}
