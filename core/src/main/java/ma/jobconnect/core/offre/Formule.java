package ma.jobconnect.core.offre;

/**
 * Formules d'abonnement des entreprises clientes.
 * RM-06 : le nombre d'offres actives est limité par la formule.
 * TODO : remplacer ces valeurs par la table fournie par l'enseignant.
 */
public enum Formule {
    BASIC(2),
    PRO(5),
    ENTREPRISE(20);

    private final int maxOffresActives;

    Formule(int maxOffresActives) {
        this.maxOffresActives = maxOffresActives;
    }

    public int maxOffresActives() {
        return maxOffresActives;
    }
}
