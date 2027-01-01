package ma.jobconnect.core.candidature;

import jakarta.ejb.EJB;
import jakarta.ejb.Remove;
import jakarta.ejb.Stateful;

import java.util.HashMap;
import java.util.Map;

/**
 * Candidature en plusieurs étapes (F-07) : offre, profil, questionnaire, validation.
 * Bean @Stateful : l'état est conservé entre les étapes d'une même session utilisateur.
 */
@Stateful
public class CandidatureWizard {

    @EJB
    CandidatureService service;

    private Long offreId;
    private Long profilId;
    private final Map<String, String> questionnaire = new HashMap<>();

    public void choisirOffre(Long offreId) {
        this.offreId = offreId;
    }

    public void choisirProfil(Long profilId) {
        this.profilId = profilId;
    }

    public void repondre(String question, String reponse) {
        questionnaire.put(question, reponse);
    }

    /** Dernière étape : dépose la candidature si les étapes précédentes sont complètes. */
    public Candidature valider(boolean forcer, String justification) {
        if (offreId == null || profilId == null) {
            throw new IllegalStateException("Choisissez une offre et un profil avant de valider");
        }
        return service.postuler(profilId, offreId, forcer, justification);
    }

    /** Abandonne l'assistant et libère l'instance @Stateful. */
    @Remove
    public void annuler() {
        // rien à faire de plus : le conteneur détruit l'instance
    }

    Map<String, String> getQuestionnaire() {
        return questionnaire;
    }
}
