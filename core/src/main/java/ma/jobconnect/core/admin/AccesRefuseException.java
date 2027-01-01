package ma.jobconnect.core.admin;

/** S-06 : l'acteur n'a pas le rôle requis côté serveur. */
public class AccesRefuseException extends RuntimeException {

    public AccesRefuseException(String message) {
        super(message);
    }
}
