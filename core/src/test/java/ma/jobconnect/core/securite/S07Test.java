package ma.jobconnect.core.securite;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import java.util.Set;
import ma.jobconnect.core.admin.AccesRefuseException;
import ma.jobconnect.core.admin.Role;
import ma.jobconnect.core.admin.Utilisateur;
import ma.jobconnect.core.candidature.Candidature;
import ma.jobconnect.core.offre.Entreprise;
import ma.jobconnect.core.offre.Offre;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** S-07 : un recruteur n'accède qu'aux candidatures des offres de son entreprise ; le refus est journalisé. */
@ExtendWith(MockitoExtension.class)
class S07Test {

    @Mock
    EntityManager em;

    @Mock
    JournalAccesService journal;

    @InjectMocks
    ControleAccesService service;

    @Test
    void candidatSansRoleRecruteurEstRefuseEtJournalise() {
        Utilisateur candidat = new Utilisateur("Youssef", "youssef@x.ma", Set.of(Role.CANDIDAT), null);

        assertThrows(AccesRefuseException.class, () -> service.verifierAccesCandidature(candidat, 3L));
        verify(journal).refus("youssef@x.ma", "candidature 3");
    }

    @Test
    void recruteurDeLaMemeEntrepriseAccede() {
        Entreprise entreprise = mock(Entreprise.class);
        when(entreprise.getId()).thenReturn(1L);
        Utilisateur recruteur = new Utilisateur("Sara", "sara@x.ma", Set.of(Role.RECRUTEUR), entreprise);

        Offre offre = mock(Offre.class);
        when(offre.getEntreprise()).thenReturn(entreprise);
        Candidature candidature = mock(Candidature.class);
        when(candidature.getOffre()).thenReturn(offre);
        when(em.find(Candidature.class, 3L)).thenReturn(candidature);

        assertSame(candidature, service.verifierAccesCandidature(recruteur, 3L));
        verifyNoInteractions(journal);
    }

    @Test
    void recruteurAutreEntrepriseEstRefuseEtJournalise() {
        Entreprise monEntreprise = mock(Entreprise.class);
        when(monEntreprise.getId()).thenReturn(1L);
        Entreprise autre = mock(Entreprise.class);
        when(autre.getId()).thenReturn(2L);
        Utilisateur recruteur = new Utilisateur("Sara", "sara@x.ma", Set.of(Role.RECRUTEUR), monEntreprise);

        Offre offre = mock(Offre.class);
        when(offre.getEntreprise()).thenReturn(autre);
        Candidature candidature = mock(Candidature.class);
        when(candidature.getOffre()).thenReturn(offre);
        when(em.find(Candidature.class, 3L)).thenReturn(candidature);

        assertThrows(AccesRefuseException.class, () -> service.verifierAccesCandidature(recruteur, 3L));
        verify(journal).refus("sara@x.ma", "candidature 3");
    }
}
