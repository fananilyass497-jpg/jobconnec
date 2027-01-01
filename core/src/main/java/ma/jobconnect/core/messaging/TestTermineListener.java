package ma.jobconnect.core.messaging;

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.jms.JMSException;
import jakarta.jms.MapMessage;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import ma.jobconnect.core.audit.AuditLog;

/**
 * Consommateur MDB du topic jms/TestTermine (résultats de test renvoyés par assessment-service).
 * Une exception fait rejeter le message : après les tentatives du broker, il part dans la DLQ.
 */
@MessageDriven(activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Topic"),
        @ActivationConfigProperty(propertyName = "destination", propertyValue = "jms/TestTermine"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "jobconnect-core"),
        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "jobconnect-core-test-termine")
})
public class TestTermineListener implements MessageListener {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    @Override
    public void onMessage(Message message) {
        try {
            MapMessage resultat = (MapMessage) message;
            long candidatureId = resultat.getLong("candidatureId");
            String issue = resultat.getString("resultat");
            em.persist(new AuditLog("jms:TestTermine",
                    "TEST_TERMINE candidature " + candidatureId + " " + issue, LocalDateTime.now(), null));
        } catch (JMSException e) {
            throw new IllegalStateException("Message TestTermine illisible", e);
        }
    }
}
