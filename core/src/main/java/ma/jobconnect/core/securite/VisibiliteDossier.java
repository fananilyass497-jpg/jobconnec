package ma.jobconnect.core.securite;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import ma.jobconnect.core.admin.Role;
import ma.jobconnect.core.admin.Utilisateur;
import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.documents.Document;
import ma.jobconnect.core.documents.TypeDocument;
import ma.jobconnect.core.entretien.CritereNote;

/**
 * Filtre les champs d'un dossier candidat selon le rôle (S-08).
 * Un comptable ne reçoit jamais les CV ni les notes d'évaluation, même s'il a un autre rôle en plus.
 */
public final class VisibiliteDossier {

    private static final Set<Role> ROLES_VOYANT_CV_ET_NOTES =
            EnumSet.of(Role.RECRUTEUR, Role.MANAGER_ENTREPRISE, Role.EVALUATEUR, Role.ADMIN);

    private VisibiliteDossier() {
        // utilitaire
    }

    /** Dossier restreint renvoyé par l'API. */
    public record DossierCandidat(Long profilId, String nom, String prenom,
                                  List<String> cvs, List<CritereNote> notes) {
    }

    public static boolean peutVoirCvEtNotes(Utilisateur acteur) {
        if (acteur == null || !acteur.isActif() || acteur.possede(Role.COMPTABLE)) {
            return false;
        }
        return ROLES_VOYANT_CV_ET_NOTES.stream().anyMatch(acteur::possede);
    }

    public static DossierCandidat filtrer(Utilisateur acteur, CandidatProfil profil,
                                          List<Document> documents, List<CritereNote> notes) {
        boolean voir = peutVoirCvEtNotes(acteur);
        List<String> cvs = voir
                ? documents.stream()
                        .filter(d -> d.getType() == TypeDocument.CV)
                        .map(Document::getNomOriginal)
                        .toList()
                : List.of();
        return new DossierCandidat(
                profil.getId(),
                profil.getIdentite().getNom(),
                profil.getIdentite().getPrenom(),
                cvs,
                voir ? List.copyOf(notes) : List.of());
    }
}
