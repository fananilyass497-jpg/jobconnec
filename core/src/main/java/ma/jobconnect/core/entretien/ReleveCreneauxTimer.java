package ma.jobconnect.core.entretien;

import jakarta.ejb.EJB;
import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

import java.time.LocalDateTime;

/** Minuteur EJB qui applique la règle RM-01 toutes les 15 minutes. */
@Singleton
@Startup
public class ReleveCreneauxTimer {

    @EJB
    RelanceService relance;

    @EJB
    RappelService rappels;

    @Schedule(hour = "*", minute = "*/15", persistent = false)
    public void relever() {
        relance.traiter(LocalDateTime.now());
    }

    /** F-10 : rappels à J-1 des entretiens réservés. */
    @Schedule(hour = "*", minute = "*/15", persistent = false)
    public void rappelsJ1() {
        rappels.envoyerRappels(LocalDateTime.now());
    }
}
