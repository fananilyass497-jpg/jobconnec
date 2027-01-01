package ma.jobconnect.core.recherche;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.offre.Offre;
import ma.jobconnect.core.offre.StatutOffre;
import ma.jobconnect.core.offre.TypeContrat;

/**
 * Recherche multicritère paginée (F-05).
 * Les valeurs saisies sont toujours passées en paramètres JPQL nommés (S-11), jamais concaténées.
 */
@Stateless
public class RechercheService {

    /** Taille maximale d'une page. */
    public static final int TAILLE_MAX = 50;

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    /** Critères pour les offres publiées. Les champs null ne filtrent pas. */
    public record CriteresOffre(String competence, String ville, TypeContrat contrat, Integer salaireMin) {
    }

    /** Critères pour les profils candidats non archivés. Les champs null ne filtrent pas. */
    public record CriteresCandidat(String ville, Integer experienceMin, Integer salaireMax) {
    }

    /** Une page de résultats. */
    public record PageResultat<T>(List<T> contenu, long total, int page, int taille) {
    }

    public PageResultat<Offre> rechercherOffres(CriteresOffre c, int page, int taille) {
        verifierPagination(page, taille);
        StringBuilder where = new StringBuilder(" WHERE o.statut = :statut");
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("statut", StatutOffre.PUBLIEE);

        if (c.competence() != null && !c.competence().isBlank()) {
            where.append(" AND EXISTS (SELECT cp FROM o.competencesExigees cp WHERE LOWER(cp.nom) = LOWER(:competence))");
            params.put("competence", c.competence().trim());
        }
        if (c.ville() != null && !c.ville().isBlank()) {
            where.append(" AND LOWER(o.lieu) LIKE LOWER(:ville)");
            params.put("ville", "%" + c.ville().trim() + "%");
        }
        if (c.contrat() != null) {
            where.append(" AND o.contrat = :contrat");
            params.put("contrat", c.contrat());
        }
        if (c.salaireMin() != null) {
            where.append(" AND o.salaire >= :salaireMin");
            params.put("salaireMin", c.salaireMin());
        }

        return executer("SELECT o FROM Offre o" + where + " ORDER BY o.id",
                "SELECT COUNT(o) FROM Offre o" + where,
                Offre.class, params, page, taille);
    }

    public PageResultat<CandidatProfil> rechercherCandidats(CriteresCandidat c, int page, int taille) {
        verifierPagination(page, taille);
        StringBuilder where = new StringBuilder(" WHERE p.archive = :archive");
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("archive", false);

        if (c.ville() != null && !c.ville().isBlank()) {
            where.append(" AND LOWER(p.identite.ville) LIKE LOWER(:ville)");
            params.put("ville", "%" + c.ville().trim() + "%");
        }
        if (c.experienceMin() != null) {
            where.append(" AND p.anneesExperience >= :experienceMin");
            params.put("experienceMin", c.experienceMin());
        }
        if (c.salaireMax() != null) {
            where.append(" AND p.salaireSouhaite <= :salaireMax");
            params.put("salaireMax", c.salaireMax());
        }

        return executer("SELECT p FROM CandidatProfil p" + where + " ORDER BY p.id",
                "SELECT COUNT(p) FROM CandidatProfil p" + where,
                CandidatProfil.class, params, page, taille);
    }

    private <T> PageResultat<T> executer(String select, String count, Class<T> type,
                                         Map<String, Object> params, int page, int taille) {
        TypedQuery<T> requete = em.createQuery(select, type);
        for (Map.Entry<String, Object> p : params.entrySet()) {
            requete.setParameter(p.getKey(), p.getValue());
        }
        requete.setFirstResult(page * taille);
        requete.setMaxResults(taille);
        List<T> contenu = new ArrayList<>(requete.getResultList());

        TypedQuery<Long> requeteCount = em.createQuery(count, Long.class);
        for (Map.Entry<String, Object> p : params.entrySet()) {
            requeteCount.setParameter(p.getKey(), p.getValue());
        }
        long total = requeteCount.getSingleResult();
        return new PageResultat<>(contenu, total, page, taille);
    }

    private static void verifierPagination(int page, int taille) {
        if (page < 0) {
            throw new IllegalArgumentException("Numéro de page négatif");
        }
        if (taille < 1 || taille > TAILLE_MAX) {
            throw new IllegalArgumentException("Taille de page entre 1 et " + TAILLE_MAX);
        }
    }
}
