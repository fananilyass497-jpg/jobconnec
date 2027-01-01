package ma.jobconnect.core.documents;

/** Fichier refusé : type réel non autorisé, taille dépassée ou contenu vide (F-04, S-15). */
public class DocumentRejeteException extends IllegalArgumentException {

    public DocumentRejeteException(String message) {
        super(message);
    }
}
