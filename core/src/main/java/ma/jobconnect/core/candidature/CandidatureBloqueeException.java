package ma.jobconnect.core.candidature;

import ma.jobconnect.core.offre.TypeCritere;

import java.util.List;

/** RM-02 : la candidature ne respecte pas un critère obligatoire et n'est pas forcée. */
public class CandidatureBloqueeException extends RuntimeException {

    private final List<TypeCritere> criteresManquants;

    public CandidatureBloqueeException(List<TypeCritere> criteresManquants) {
        super("Candidature bloquée, critères non remplis : " + criteresManquants);
        this.criteresManquants = List.copyOf(criteresManquants);
    }

    public List<TypeCritere> getCriteresManquants() {
        return criteresManquants;
    }
}
