package ma.jobconnect.core.documents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.candidat.Identite;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** F-04 : type réel contrôlé par signature, taille max 10 Mo, nom aléatoire hors base (S-15). */
@ExtendWith(MockitoExtension.class)
class F04Test {

    @Mock
    EntityManager em;

    @InjectMocks
    DocumentService service;

    @TempDir
    Path dossier;

    @BeforeEach
    void stockageTemporaire() {
        service.racine = dossier;
    }

    @Test
    void signaturesPdfPngJpegSontAcceptees() {
        assertEquals(DocumentValidator.Format.PDF,
                DocumentValidator.verifier("%PDF-1.7 contenu".getBytes(StandardCharsets.US_ASCII)));
        assertEquals(DocumentValidator.Format.JPEG,
                DocumentValidator.verifier(new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00}));
        assertEquals(DocumentValidator.Format.PNG,
                DocumentValidator.verifier(new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00}));
    }

    @Test
    void fichierSansSignatureConnueEstRefuse() {
        // un exécutable Windows renommé en .pdf : extension trompeuse, signature MZ
        byte[] exe = "MZ\u0090\u0000".getBytes(StandardCharsets.ISO_8859_1);
        assertThrows(DocumentRejeteException.class, () -> DocumentValidator.verifier(exe));
    }

    @Test
    void fichierVideOuTropGrandEstRefuse() {
        assertThrows(DocumentRejeteException.class, () -> DocumentValidator.verifier(new byte[0]));
        byte[] tropGrand = new byte[(int) DocumentValidator.TAILLE_MAX + 1];
        assertThrows(DocumentRejeteException.class, () -> DocumentValidator.verifier(tropGrand));
    }

    @Test
    void enregistrementEcritNomAleatoireEtPersisteLesMetadonnees() {
        CandidatProfil profil = new CandidatProfil(new Identite("Alami", "Youssef", "a@b.ma", null, null), null);
        when(em.find(CandidatProfil.class, 7L)).thenReturn(profil);

        byte[] pdf = "%PDF-1.7 contenu".getBytes(StandardCharsets.US_ASCII);
        Document doc = service.enregistrer(7L, TypeDocument.CV, "../../mon cv.pdf", pdf);

        assertEquals("application/pdf", doc.getTypeMime());
        assertEquals("mon_cv.pdf", doc.getNomOriginal());
        assertTrue(doc.getNomStocke().endsWith(".pdf"));
        assertFalse(doc.getNomStocke().contains("mon"));
        assertTrue(Files.exists(dossier.resolve(doc.getNomStocke())));
        verify(em).persist(doc);
    }

    @Test
    void fichierRefuseNiEcritNiPersiste() throws Exception {
        byte[] faux = "pas un pdf".getBytes(StandardCharsets.US_ASCII);
        assertThrows(DocumentRejeteException.class,
                () -> service.enregistrer(7L, TypeDocument.CV, "virus.pdf", faux));

        verify(em, never()).persist(any());
        try (Stream<Path> fichiers = Files.list(dossier)) {
            assertEquals(0, fichiers.count());
        }
    }
}
