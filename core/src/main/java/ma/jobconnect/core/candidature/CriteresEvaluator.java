package ma.jobconnect.core.candidature;

import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.offre.CritereObligatoire;
import ma.jobconnect.core.offre.Offre;
import ma.jobconnect.core.offre.TypeCritere;

import java.util.ArrayList;
import java.util.List;

/**
 * Évalue les critères obligatoires d'une offre par rapport à un profil (RM-02).
 * Classe sans état : testable sans conteneur.
 */
public final class CriteresEvaluator {

    /** Ordre croissant des diplômes. Le critère DIPLOME_MINIMAL compare selon cet ordre. */
    static final List<String> DIPLOMES = List.of("BAC", "BAC+2", "LICENCE", "MASTER", "DOCTORAT");

    private CriteresEvaluator() {
    }

    /** Renvoie les types de critères que le profil ne remplit pas. Liste vide = candidature recevable. */
    public static List<TypeCritere> manquants(CandidatProfil profil, Offre offre) {
        List<TypeCritere> manquants = new ArrayList<>();
        for (CritereObligatoire critere : offre.getCriteres()) {
            if (!satisfait(profil, critere)) {
                manquants.add(critere.getType());
            }
        }
        return manquants;
    }

    static boolean satisfait(CandidatProfil profil, CritereObligatoire critere) {
        return switch (critere.getType()) {
            case DIPLOME_MINIMAL -> rangDiplome(profil.getDiplome()) >= rangDiplome(critere.getValeur());
            case ANNEES_EXPERIENCE -> profil.getAnneesExperience() >= Integer.parseInt(critere.getValeur());
            case AUTORISATION_TRAVAIL -> !"OUI".equalsIgnoreCase(critere.getValeur())
                    || profil.isAutorisationTravail();
        };
    }

    static int rangDiplome(String diplome) {
        if (diplome == null) {
            return -1;
        }
        return DIPLOMES.indexOf(diplome.toUpperCase());
    }
}
