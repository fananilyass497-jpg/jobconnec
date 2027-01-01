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

/** F-10 : rappel envoyé à J-1 (entre 23 h et 25 h avant), une seule fois. */
class F10Test {

    private static final LocalDateTime MAINTENANT = LocalDateTime.of(2027, 2, 2, 9, 0);

    private Creneau creneauReserve(LocalDateTime debut) {
        Offre offre = new OffreStage(new Entreprise("Acme", Formule.PRO), "Stage", "Rabat", 3000, 6);
        Creneau c = new Creneau(new Evaluateur("Sara", "sara@jobconnect.ma"), offre, debut, debut.plusHours(1));
        CandidatProfil p = new CandidatProfil(new Identite("Alami", "Youssef", "a@b.ma", null, null), null);
        c.reserver(new Candidature(p, offre, null), MAINTENANT.minusDays(1));
        return c;
    }

    @Test
    void rappelEnvoyeAVingtQuatreHeuresAvant() {
        Creneau c = creneauReserve(MAINTENANT.plusHours(24));

        assertTrue(c.doitEtreRappele(MAINTENANT));
    }

    @Test
    void pasDeRappelLoinOuDejaEnvoye() {
        Creneau loin = creneauReserve(MAINTENANT.plusHours(30));
        assertFalse(loin.doitEtreRappele(MAINTENANT));

        Creneau dejaEnvoye = creneauReserve(MAINTENANT.plusHours(24));
        dejaEnvoye.marquerRappelEnvoye();
        assertFalse(dejaEnvoye.doitEtreRappele(MAINTENANT));
    }

    @Test
    void creneauNonReserveNAPasDeRappel() {
        Offre offre = new OffreStage(new Entreprise("Acme", Formule.PRO), "Stage", "Rabat", 3000, 6);
        Creneau libre = new Creneau(new Evaluateur("Sara", "s@j.ma"), offre,
                MAINTENANT.plusHours(24), MAINTENANT.plusHours(25));

        assertFalse(libre.doitEtreRappele(MAINTENANT));
    }
}
