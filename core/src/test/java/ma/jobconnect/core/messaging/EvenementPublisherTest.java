package ma.jobconnect.core.messaging;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.DeliveryMode;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSProducer;
import jakarta.jms.Queue;
import jakarta.jms.Topic;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** JMS : messages persistants, sur le bon topic ou la bonne queue. */
@ExtendWith(MockitoExtension.class)
class EvenementPublisherTest {

    @Mock
    ConnectionFactory connexion;

    @Mock
    JMSContext contexte;

    @Mock
    JMSProducer producteur;

    @Mock
    Topic embauches;

    @Mock
    Queue tests;

    @InjectMocks
    EvenementPublisher publisher;

    @Test
    void embauchePublieeSurLeTopicEnPersistant() {
        when(connexion.createContext()).thenReturn(contexte);
        when(contexte.createProducer()).thenReturn(producteur);

        publisher.publierEmbauche(5L, "youssef@x.ma");

        verify(producteur).setDeliveryMode(DeliveryMode.PERSISTENT);
        verify(producteur).send(eq(embauches), eq(Map.of("candidatureId", 5L, "email", "youssef@x.ma")));
        verify(contexte).close();
    }

    @Test
    void demandeDeTestEnvoyeeDansLaQueuePersistante() {
        when(connexion.createContext()).thenReturn(contexte);
        when(contexte.createProducer()).thenReturn(producteur);

        publisher.demanderTest(5L, "TECHNIQUE");

        verify(producteur).setDeliveryMode(DeliveryMode.PERSISTENT);
        verify(producteur).send(eq(tests), eq(Map.of("candidatureId", 5L, "type", "TECHNIQUE")));
    }
}
