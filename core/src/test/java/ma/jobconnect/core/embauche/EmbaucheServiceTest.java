package ma.jobconnect.core.embauche;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.candidat.Identite;
import ma.jobconnect.core.candidature.Candidature;
import ma.jobconnect.core.candidature.PipelineEtape;
import ma.jobconnect.core.messaging.EvenementPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Validation d'embauche : transition EMBAUCHE puis publication JMS. */
@ExtendWith(MockitoExtension.class)
class EmbaucheServiceTest {

    @Mock
    EntityManager em;

    @Mock
    EvenementPublisher publisher;

    @InjectMocks
    EmbaucheService service;

    @Test
    void validationPublieLEvenementEmbauche() {
        Candidature candidature = mock(Candidature.class);
        when(candidature.getId()).thenReturn(8L);
        when(candidature.getProfil()).thenReturn(
                new CandidatProfil(new Identite("Alami", "Youssef", "youssef@x.ma", null, null), null));
        when(em.find(Candidature.class, 8L)).thenReturn(candidature);

        service.valider(8L);

        verify(candidature).avancerVers(PipelineEtape.EMBAUCHE);
        verify(publisher).publierEmbauche(8L, "youssef@x.ma");
    }

    @Test
    void transitionInterditeNePublieRien() {
        Candidature candidature = mock(Candidature.class);
        doThrow(new IllegalStateException("Transition interdite")).when(candidature)
                .avancerVers(PipelineEtape.EMBAUCHE);
        when(em.find(Candidature.class, 9L)).thenReturn(candidature);

        assertThrows(IllegalStateException.class, () -> service.valider(9L));
        verifyNoInteractions(publisher);
        verify(candidature, never()).getId();
    }
}
