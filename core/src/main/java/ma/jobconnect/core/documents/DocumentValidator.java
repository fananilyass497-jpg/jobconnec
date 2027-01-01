package ma.jobconnect.core.documents;

/**
 * Contrôle le type RÉEL d'un fichier d'après sa signature (magic bytes), jamais d'après
 * son extension ou le Content-Type déclaré par le client (S-15).
 */
public final class DocumentValidator {

    /** 10 Mo maximum (F-04). */
    public static final long TAILLE_MAX = 10L * 1024 * 1024;

    private DocumentValidator() {
        // utilitaire
    }

    /** Formats acceptés, avec le type MIME et l'extension utilisés au stockage. */
    public enum Format {
        PDF("application/pdf", "pdf", 0x25, 0x50, 0x44, 0x46),
        JPEG("image/jpeg", "jpg", 0xFF, 0xD8, 0xFF),
        PNG("image/png", "png", 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A);

        private final String mime;
        private final String extension;
        private final int[] signature;

        Format(String mime, String extension, int... signature) {
            this.mime = mime;
            this.extension = extension;
            this.signature = signature;
        }

        public String mime() {
            return mime;
        }

        public String extension() {
            return extension;
        }

        boolean correspond(byte[] contenu) {
            if (contenu.length < signature.length) {
                return false;
            }
            for (int i = 0; i < signature.length; i++) {
                if ((contenu[i] & 0xFF) != signature[i]) {
                    return false;
                }
            }
            return true;
        }
    }

    /** Retourne le format réel du contenu, ou lève DocumentRejeteException. */
    public static Format verifier(byte[] contenu) {
        if (contenu == null || contenu.length == 0) {
            throw new DocumentRejeteException("Fichier vide");
        }
        if (contenu.length > TAILLE_MAX) {
            throw new DocumentRejeteException("Fichier trop grand (10 Mo maximum)");
        }
        for (Format format : Format.values()) {
            if (format.correspond(contenu)) {
                return format;
            }
        }
        throw new DocumentRejeteException("Type de fichier non autorisé (PDF, JPG ou PNG seulement)");
    }
}
