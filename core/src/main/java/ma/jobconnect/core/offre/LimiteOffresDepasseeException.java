package ma.jobconnect.core.offre;

/** RM-06 : la formule d'abonnement ne permet pas une offre active de plus. */
public class LimiteOffresDepasseeException extends RuntimeException {

    public LimiteOffresDepasseeException(String entreprise, int maximum) {
        super("L'entreprise " + entreprise + " a atteint la limite de " + maximum + " offres actives");
    }
}
