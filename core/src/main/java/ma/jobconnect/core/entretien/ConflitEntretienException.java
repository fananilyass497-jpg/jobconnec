package ma.jobconnect.core.entretien;

/** F-12 : un évaluateur ou un candidat aurait deux entretiens qui se chevauchent. */
public class ConflitEntretienException extends RuntimeException {

    public ConflitEntretienException(String message) {
        super(message);
    }
}
