package ma.jobconnect.core.candidat;

/** Levée lorsqu'on tente de modifier un profil archivé. */
public class ProfilArchiveException extends RuntimeException {

    public ProfilArchiveException(Long id) {
        super("Le profil " + id + " est archivé et ne peut plus être modifié");
    }
}
