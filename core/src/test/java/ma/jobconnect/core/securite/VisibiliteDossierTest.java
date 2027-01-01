package ma.jobconnect.core.securite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import ma.jobconnect.core.admin.Role;
import ma.jobconnect.core.admin.Utilisateur;
import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.candidat.Identite;
import ma.jobconnect.core.documents.Document;
import ma.jobconnect.core.documents.TypeDocument;
import ma.jobconnect.core.entretien.CritereNote;
import org.junit.jupiter.api.Test;

/** S-08 : un comptable ne reçoit jamais les CV ni les notes d'évaluation. */
class VisibiliteDossierTest {

    private final CandidatProfil profil =
            new CandidatProfil(new Identite("Alami", "Youssef", "a@b.ma", null, null), null);
    private final List<Document> documents = List.of(
            new Document(profil, TypeDocument.CV, "cv.pdf", "a.pdf", "application/pdf", 10),
            new Document(profil, TypeDocument.DIPLOME, "diplome.pdf", "b.pdf", "application/pdf", 10));
    private final List<CritereNote> notes = List.of(new CritereNote("Technique", 4));

    @Test
    void comptableNeRecoitNiCvNiNotes() {
        Utilisateur comptable = new Utilisateur("Hanane", "h@x.ma", Set.of(Role.COMPTABLE), null);

        VisibiliteDossier.DossierCandidat dossier = VisibiliteDossier.filtrer(comptable, profil, documents, notes);

        assertTrue(dossier.cvs().isEmpty());
        assertTrue(dossier.notes().isEmpty());
        assertEquals("Alami", dossier.nom());
    }

    @Test
    void comptableAvecRoleRecruteurNeRecoitPasLesCvNiLesNotes() {
        Utilisateur mixte = new Utilisateur("Hanane", "h@x.ma", Set.of(Role.COMPTABLE, Role.RECRUTEUR), null);

        assertFalse(VisibiliteDossier.peutVoirCvEtNotes(mixte));
    }

    @Test
    void recruteurRecoitLesCvEtLesNotes() {
        Utilisateur recruteur = new Utilisateur("Sara", "s@x.ma", Set.of(Role.RECRUTEUR), null);

        VisibiliteDossier.DossierCandidat dossier = VisibiliteDossier.filtrer(recruteur, profil, documents, notes);

        assertEquals(List.of("cv.pdf"), dossier.cvs());
        assertEquals(1, dossier.notes().size());
    }
}
