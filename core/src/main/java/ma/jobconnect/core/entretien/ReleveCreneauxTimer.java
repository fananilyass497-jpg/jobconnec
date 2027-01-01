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

    @Schedule(hour = "*", minute = "*/15", persistent = false)
    public void relever() {
        relance.traiter(LocalDateTime.now());
    }
}
