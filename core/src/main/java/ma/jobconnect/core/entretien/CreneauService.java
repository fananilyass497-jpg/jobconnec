package ma.jobconnect.core.entretien;

import jakarta.ejb.Stateless;
import ma.jobconnect.core.audit.Audited;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import ma.jobconnect.core.candidature.Candidature;
import ma.jobconnect.core.offre.Offre;

import java.time.LocalDateTime;

/** Créneaux d'entretien, réservations et liste d'attente (F-09, F-11, F-12, RM-06, RM-07). */
@Stateless
public class CreneauService {

    /** RM-06 : nombre maximum d'entretiens par évaluateur et par jour. */
    static final int MAX_ENTRETIENS_PAR_JOUR = 6;

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    /** Crée un créneau. F-12 : refuse un créneau qui chevauche un autre créneau du même évaluateur. */
    public Creneau creer(Long evaluateurId, Long offreId, LocalDateTime debut, LocalDateTime fin) {
        Evaluateur evaluateur = em.find(Evaluateur.class, evaluateurId);
        if (evaluateur == null) {
            throw new IllegalArgumentException("Évaluateur introuvable : " + evaluateurId);
        }
        Offre offre = em.find(Offre.class, offreId);
        if (offre == null) {
            throw new IllegalArgumentException("Offre introuvable : " + offreId);
        }
        Creneau creneau = new Creneau(evaluateur, offre, debut, fin);
        long chevauchements = compter(
                "select count(c) from Creneau c where c.evaluateur.id = :id and c.debut < :fin and c.fin > :debut",
                "id", evaluateurId, "debut", debut, "fin", fin);
        if (chevauchements > 0) {
            throw new ConflitEntretienException("L'évaluateur a déjà un créneau qui chevauche celui-ci");
        }
        em.persist(creneau);
        return creneau;
    }

    /** Réserve un créneau libre pour une candidature. */
    @Audited
    public void reserver(Long creneauId, Long candidatureId, LocalDateTime maintenant) {
        Creneau creneau = trouverCreneau(creneauId);
        Candidature candidature = em.find(Candidature.class, candidatureId);
        if (candidature == null) {
            throw new IllegalArgumentException("Candidature introuvable : " + candidatureId);
        }
        affecter(creneau, candidature, maintenant);
    }

    /** F-09 : inscrit une candidature sur la liste d'attente de son offre. */
    public ListeAttente inscrireListeAttente(Long candidatureId, LocalDateTime maintenant) {
        Candidature candidature = em.find(Candidature.class, candidatureId);
        if (candidature == null) {
            throw new IllegalArgumentException("Candidature introuvable : " + candidatureId);
        }
        ListeAttente attente = new ListeAttente(candidature.getOffre(), candidature, maintenant);
        em.persist(attente);
        return attente;
    }

    /** Le candidat accepte le créneau qui lui a été proposé, dans le délai de 6 h (RM-01). */
    @Audited
    public void confirmerProposition(Long attenteId, LocalDateTime maintenant) {
        ListeAttente attente = em.find(ListeAttente.class, attenteId);
        if (attente == null || attente.getStatut() != StatutAttente.PROPOSEE || attente.estEchue(maintenant)) {
            throw new IllegalStateException("Proposition expirée ou inexistante");
        }
        affecter(attente.getCreneauPropose(), attente.getCandidature(), maintenant);
        attente.confirmer();
    }

    /**
     * Affecte un créneau à une candidature.
     * F-12 : pas de chevauchement pour le candidat. RM-06 : limite journalière de l'évaluateur.
     * RM-07 : verrou optimiste (@Version) ; si un autre utilisateur a réservé entre-temps,
     * le flush échoue et l'utilisateur reçoit un message clair.
     */
    private void affecter(Creneau creneau, Candidature candidature, LocalDateTime maintenant) {
        if (creneau.estReserve()) {
            throw new CreneauIndisponibleException(creneau.getId());
        }
        long chevauchements = compter(
                "select count(c) from Creneau c where c.candidature.profil.id = :profil"
                        + " and c.debut < :fin and c.fin > :debut",
                "profil", candidature.getProfil().getId(),
                "debut", creneau.getDebut(), "fin", creneau.getFin());
        if (chevauchements > 0) {
            throw new ConflitEntretienException("Le candidat a déjà un entretien qui chevauche ce créneau");
        }
        LocalDateTime debutJour = creneau.getDebut().toLocalDate().atStartOfDay();
        long entretiensDuJour = compter(
                "select count(c) from Creneau c where c.evaluateur.id = :evaluateur"
                        + " and c.candidature is not null and c.debut >= :debutJour and c.debut < :finJour",
                "evaluateur", creneau.getEvaluateur().getId(),
                "debutJour", debutJour, "finJour", debutJour.plusDays(1));
        if (entretiensDuJour >= MAX_ENTRETIENS_PAR_JOUR) {
            throw new IllegalStateException("L'évaluateur a atteint la limite de "
                    + MAX_ENTRETIENS_PAR_JOUR + " entretiens pour ce jour");
        }

        creneau.reserver(candidature, maintenant);
        try {
            em.flush();
        } catch (OptimisticLockException e) {
            throw new CreneauIndisponibleException(creneau.getId());
        }
    }

    private Creneau trouverCreneau(Long creneauId) {
        Creneau creneau = em.find(Creneau.class, creneauId);
        if (creneau == null) {
            throw new IllegalArgumentException("Créneau introuvable : " + creneauId);
        }
        return creneau;
    }

    /** Exécute une requête de comptage, paramètres passés par paires nom, valeur. */
    private long compter(String jpql, Object... nomsEtValeurs) {
        TypedQuery<Long> requete = em.createQuery(jpql, Long.class);
        for (int i = 0; i < nomsEtValeurs.length; i += 2) {
            requete.setParameter((String) nomsEtValeurs[i], nomsEtValeurs[i + 1]);
        }
        return requete.getSingleResult();
    }
}
