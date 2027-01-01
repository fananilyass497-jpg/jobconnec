package ma.jobconnect.core.entretien;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.util.List;

/**
 * RM-01 : libère les créneaux non confirmés 24 h avant l'entretien, propose le créneau
 * au premier de la liste d'attente, et passe au suivant si le délai de 6 h est dépassé.
 */
@Stateless
public class RelanceService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    public void traiter(LocalDateTime maintenant) {
        List<Creneau> reserves = em.createQuery(
                        "select c from Creneau c where c.candidature is not null and c.confirme = false",
                        Creneau.class)
                .getResultList();
        for (Creneau creneau : reserves) {
            if (creneau.doitEtreLibere(maintenant)) {
                creneau.liberer();
                proposerAuSuivant(creneau, maintenant);
            }
        }

        List<ListeAttente> propositions = em.createQuery(
                        "select a from ListeAttente a where a.statut = :statut", ListeAttente.class)
                .setParameter("statut", StatutAttente.PROPOSEE)
                .getResultList();
        for (ListeAttente attente : propositions) {
            if (attente.estEchue(maintenant)) {
                Creneau creneau = attente.getCreneauPropose();
                attente.expirer();
                if (creneau != null && !creneau.estReserve()) {
                    proposerAuSuivant(creneau, maintenant);
                }
            }
        }
    }

    private void proposerAuSuivant(Creneau creneau, LocalDateTime maintenant) {
        List<ListeAttente> suivants = em.createQuery(
                        "select a from ListeAttente a where a.offre.id = :offre and a.statut = :statut"
                                + " order by a.inscritLe",
                        ListeAttente.class)
                .setParameter("offre", creneau.getOffre().getId())
                .setParameter("statut", StatutAttente.EN_ATTENTE)
                .setMaxResults(1)
                .getResultList();
        if (!suivants.isEmpty()) {
            suivants.get(0).proposer(creneau, maintenant);
        }
    }
}
