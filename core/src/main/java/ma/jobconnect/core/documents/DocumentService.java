package ma.jobconnect.core.documents;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import ma.jobconnect.core.candidat.CandidatProfil;

/**
 * Enregistre les documents d'un candidat (F-04, S-15).
 * Le fichier est écrit hors de la racine web, sous un nom aléatoire ; la base ne garde que les métadonnées.
 */
@Stateless
public class DocumentService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    /** Dossier de stockage, hors webapp. Configurable par -Djobconnect.documents.dir. */
    Path racine = Path.of(System.getProperty("jobconnect.documents.dir", "/var/lib/jobconnect/documents"));

    public Document enregistrer(Long profilId, TypeDocument type, String nomOriginal, byte[] contenu) {
        DocumentValidator.Format format = DocumentValidator.verifier(contenu);

        CandidatProfil profil = em.find(CandidatProfil.class, profilId);
        if (profil == null) {
            throw new IllegalArgumentException("Profil introuvable : " + profilId);
        }

        String nomStocke = UUID.randomUUID() + "." + format.extension();
        try {
            Files.createDirectories(racine);
            Files.write(racine.resolve(nomStocke), contenu);
        } catch (IOException e) {
            throw new UncheckedIOException("Écriture du document impossible", e);
        }

        Document document = new Document(profil, type, nettoyerNom(nomOriginal), nomStocke,
                format.mime(), contenu.length);
        em.persist(document);
        return document;
    }

    /** Garde le nom de base seulement, sans chemin, et remplace les caractères non sûrs. */
    static String nettoyerNom(String nom) {
        String base = (nom == null || nom.isBlank()) ? "document" : nom.replaceAll(".*[\\\\/]", "");
        String propre = base.replaceAll("[^A-Za-z0-9._-]", "_");
        return propre.length() > 255 ? propre.substring(0, 255) : propre;
    }
}
