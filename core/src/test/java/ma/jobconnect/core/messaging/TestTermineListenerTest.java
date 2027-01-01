package ma.jobconnect.core.messaging;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.jms.JMSException;
import jakarta.jms.MapMessage;
import jakarta.persistence.EntityManager;
import ma.jobconnect.core.audit.AuditLog;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** MDB TestTermine : chaque résultat reçu est journalisé. */
@ExtendWith(MockitoExtension.class)
class TestTermineListenerTest {

    @Mock
    EntityManager em;

    @Mock
    MapMessage message;

    @InjectMocks
    TestTermineListener listener;

    @Test
    void resultatRecuEstJournalise() throws JMSException {
        when(message.getLong("candidatureId")).thenReturn(4L);
        when(message.getString("resultat")).thenReturn("REUSSI");

        listener.onMessage(message);

        verify(em).persist(any(AuditLog.class));
    }
}
