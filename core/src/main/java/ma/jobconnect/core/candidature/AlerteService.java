package ma.jobconnect.core.candidature;

import jakarta.ejb.Stateless;

import java.util.logging.Logger;

/**
 * Alertes vers le manager de l'entreprise (RM-02 : candidature forcée).
 * TODO : remplacer par un envoi JMS vers le topic d'événements métier.
 */
@Stateless
public class AlerteService {

    private static final Logger LOG = Logger.getLogger(AlerteService.class.getName());

    public void alerterManager(String entreprise, String message) {
        LOG.warning("[Alerte manager " + entreprise + "] " + message);
    }
}
