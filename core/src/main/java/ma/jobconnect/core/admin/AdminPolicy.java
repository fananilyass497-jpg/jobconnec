package ma.jobconnect.core.admin;

/**
 * Contrôle côté serveur des droits d'administration (S-06).
 * Seul un utilisateur actif ayant le rôle ADMIN peut gérer utilisateurs, rôles,
 * entreprises et référentiel de compétences (cahier, section 4).
 */
public final class AdminPolicy {

    private AdminPolicy() {
    }

    public static void verifierAdmin(Utilisateur acteur) {
        if (acteur == null || !acteur.isActif() || !acteur.possede(Role.ADMIN)) {
            throw new AccesRefuseException("Action réservée à l'administrateur");
        }
    }
}
