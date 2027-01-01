package ma.jobconnect.core.candidature;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import ma.jobconnect.core.entretien.AvisJury;
import ma.jobconnect.core.entretien.Creneau;

/** Historique chronologique d'un candidat : candidatures, étapes, entretiens et décisions (F-03). */
@Stateless
public class HistoriqueService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    /** Une ligne de l'historique. */
    public record Evenement(LocalDateTime date, String type, String detail) {
    }

    /** Retourne les événements du profil, du plus ancien au plus récent. */
    public List<Evenement> historiquePourProfil(Long profilId) {
        List<Evenement> evenements = new ArrayList<>();

        List<Candidature> candidatures = em.createQuery(
                "SELECT c FROM Candidature c WHERE c.profil.id = :pid", Candidature.class)
                .setParameter("pid", profilId)
                .getResultList();
        for (Candidature c : candidatures) {
            evenements.add(new Evenement(c.getCreeLe(), "CANDIDATURE",
                    "Candidature à « " + c.getOffre().getPoste() + " » (étape " + c.getEtape() + ")"));
        }

        List<Creneau> creneaux = em.createQuery(
                "SELECT cr FROM Creneau cr WHERE cr.candidature.profil.id = :pid", Creneau.class)
                .setParameter("pid", profilId)
                .getResultList();
        for (Creneau cr : creneaux) {
            String statut = cr.isConfirme() ? "confirmé" : "proposé";
            evenements.add(new Evenement(cr.getDebut(), "ENTRETIEN",
                    "Entretien " + statut + " avec " + cr.getEvaluateur().getNom()));
        }

        List<AvisJury> avis = em.createQuery(
                "SELECT a FROM AvisJury a WHERE a.creneau.candidature.profil.id = :pid", AvisJury.class)
                .setParameter("pid", profilId)
                .getResultList();
        for (AvisJury a : avis) {
            evenements.add(new Evenement(a.getCreneau().getDebut(), "DECISION",
                    "Avis du jury : " + a.getDecision()));
        }

        evenements.sort(Comparator.comparing(Evenement::date, Comparator.nullsLast(Comparator.naturalOrder())));
        return evenements;
    }
}
