package ma.jobconnect.core.offre;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/** Publication et gestion des offres (F-02, RM-06). */
@Stateless
@RolesAllowed("RECRUTEUR")
public class OffreService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    public void creer(Offre offre) {
        em.persist(offre);
    }

    /**
     * Publie une offre. RM-06 : refuse la publication si la formule de l'entreprise
     * ne permet pas une offre active supplémentaire.
     */
    public void publier(Long offreId) {
        Offre offre = em.find(Offre.class, offreId);
        if (offre == null) {
            throw new IllegalArgumentException("Offre introuvable : " + offreId);
        }
        Entreprise entreprise = offre.getEntreprise();
        long actives = compterOffresPubliees(entreprise.getId());
        int maximum = entreprise.getFormule().maxOffresActives();
        if (actives >= maximum) {
            throw new LimiteOffresDepasseeException(entreprise.getNom(), maximum);
        }
        offre.publier();
    }

    long compterOffresPubliees(Long entrepriseId) {
        return em.createQuery(
                        "select count(o) from Offre o where o.entreprise.id = :entrepriseId and o.statut = :statut",
                        Long.class)
                .setParameter("entrepriseId", entrepriseId)
                .setParameter("statut", StatutOffre.PUBLIEE)
                .getSingleResult();
    }
}
