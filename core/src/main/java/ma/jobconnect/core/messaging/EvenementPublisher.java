package ma.jobconnect.core.messaging;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.DeliveryMode;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSProducer;
import jakarta.jms.Queue;
import jakarta.jms.Topic;
import java.util.Map;

/**
 * Publie les événements métier et les demandes de vérification (JMS, messages persistants).
 * Contrat avec notification-service et assessment-service : voir le dossier d'architecture.
 */
@Stateless
public class EvenementPublisher {

    @Resource(lookup = "java:comp/DefaultJMSConnectionFactory")
    ConnectionFactory connexion;

    /** Topic : une embauche a été validée (notification-service s'y abonne). */
    @Resource(lookup = "jms/EmbaucheValidee")
    Topic embauchesValidees;

    /** Queue : demande de vérification (assessment-service la consomme). */
    @Resource(lookup = "jms/TestDemande")
    Queue testsDemandes;

    public void publierEmbauche(Long candidatureId, String emailCandidat) {
        Map<String, Object> corps = Map.of("candidatureId", candidatureId, "email", emailCandidat);
        try (JMSContext contexte = connexion.createContext()) {
            JMSProducer producteur = contexte.createProducer();
            producteur.setDeliveryMode(DeliveryMode.PERSISTENT);
            producteur.send(embauchesValidees, corps);
        }
    }

    public void demanderTest(Long candidatureId, String typeTest) {
        Map<String, Object> corps = Map.of("candidatureId", candidatureId, "type", typeTest);
        try (JMSContext contexte = connexion.createContext()) {
            JMSProducer producteur = contexte.createProducer();
            producteur.setDeliveryMode(DeliveryMode.PERSISTENT);
            producteur.send(testsDemandes, corps);
        }
    }
}
