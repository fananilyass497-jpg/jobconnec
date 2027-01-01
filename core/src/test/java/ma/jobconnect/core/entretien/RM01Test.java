package ma.jobconnect.core.entretien;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.candidat.Identite;
import ma.jobconnect.core.candidature.Candidature;
import ma.jobconnect.core.offre.Entreprise;
import ma.jobconnect.core.offre.Formule;
import ma.jobconnect.core.offre.Offre;
import ma.jobconnect.core.offre.OffreStage;
import org.junit.jupiter.api.Test;

/**
 * RM-01 : libération d'un créneau non confirmé 24 h avant ; proposition à la liste d'attente
 * avec 6 h pour répondre.
 */
class RM01Test {

    private static final LocalDateTime T0 = LocalDateTime.of(2027, 1, 10, 9, 0);

    private Creneau creneauReserve(LocalDateTime debut) {
        Evaluateur ev = new Evaluateur("Sara", "sara@jobconnect.ma");
        Offre offre = new OffreStage(new Entreprise("Acme", Formule.BASIC), "Stage", "Rabat", 3000, 6);
        Creneau c = new Creneau(ev, offre, debut, debut.plusHours(1));
        CandidatProfil p = new CandidatProfil(new Identite("Alami", "Youssef", "a@b.ma", null, null), null);
        c.reserver(new Candidature(p, offre, null), T0);
        return c;
    }

    @Test
    void creneauNonConfirmeDansLes24hEstLibere() {
        Creneau c = creneauReserve(T0.plusHours(23));

        assertTrue(c.doitEtreLibere(T0));
    }

    @Test
    void creneauLointainNEstPasLibere() {
        Creneau c = creneauReserve(T0.plusHours(48));

        assertFalse(c.doitEtreLibere(T0));
    }

    @Test
    void creneauConfirmeNEstPasLibere() {
        Creneau c = creneauReserve(T0.plusHours(2));
        c.confirmer();

        assertFalse(c.doitEtreLibere(T0));
    }

    @Test
    void propositionEchueApresSixHeures() {
        Creneau c = creneauReserve(T0.plusDays(3));
        ListeAttente attente = new ListeAttente(c.getOffre(), c.getCandidature(), T0);
        attente.proposer(c, T0);

        assertFalse(attente.estEchue(T0.plusHours(5)));
        assertTrue(attente.estEchue(T0.plusHours(6)));
    }
}
