package ma.jobconnect.core.delegation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import ma.jobconnect.core.offre.Entreprise;
import ma.jobconnect.core.offre.Formule;
import ma.jobconnect.core.offre.Offre;
import ma.jobconnect.core.offre.OffreStage;
import org.junit.jupiter.api.Test;

/** F-35 : délégation temporaire d'une offre, entre 1 et 30 jours, dans la même entreprise. */
class DelegationTest {

    private final LocalDateTime debut = LocalDateTime.of(2027, 2, 1, 9, 0);

    private final Entreprise acme = new Entreprise("Acme", Formule.PRO);
    private final Entreprise autre = new Entreprise("Autre", Formule.BASIC);
    private final Offre offre = new OffreStage(acme, "Stage Java", "Rabat", 3000, 6);
    private final Recruteur rachid = new Recruteur("Rachid", "rachid@acme.ma", acme);
    private final Recruteur salma = new Recruteur("Salma", "salma@acme.ma", acme);

    @Test
    void dureeDUnJourAcceptee() {
        Delegation d = new Delegation(offre, rachid, salma, debut, debut.plusDays(1));

        assertTrue(d.estActive(debut));
    }

    @Test
    void dureeDeTrentJoursAcceptee() {
        new Delegation(offre, rachid, salma, debut, debut.plusDays(30));
    }

    @Test
    void dureeNulleRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> new Delegation(offre, rachid, salma, debut, debut));
    }

    @Test
    void dureeSupATrentJoursRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> new Delegation(offre, rachid, salma, debut, debut.plusDays(31)));
    }

    @Test
    void autoDelegationRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> new Delegation(offre, rachid, rachid, debut, debut.plusDays(2)));
    }

    @Test
    void delegueDUneAutreEntrepriseRefuse() {
        Recruteur externe = new Recruteur("Karim", "karim@autre.ma", autre);

        assertThrows(IllegalArgumentException.class,
                () -> new Delegation(offre, rachid, externe, debut, debut.plusDays(2)));
    }

    @Test
    void estActiveNInclutPasLaFin() {
        Delegation d = new Delegation(offre, rachid, salma, debut, debut.plusDays(2));

        assertTrue(d.estActive(debut));
        assertTrue(d.estActive(debut.plusDays(1)));
        assertFalse(d.estActive(debut.plusDays(2)));
        assertFalse(d.estActive(debut.minusMinutes(1)));
    }
}
