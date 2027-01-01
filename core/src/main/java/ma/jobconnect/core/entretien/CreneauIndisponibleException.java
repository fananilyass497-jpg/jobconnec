package ma.jobconnect.core.entretien;

/** RM-07 : le créneau vient d'être réservé par une autre candidature. */
public class CreneauIndisponibleException extends RuntimeException {

    public CreneauIndisponibleException(Long creneauId) {
        super("Ce créneau (" + creneauId + ") vient d'être réservé, veuillez en choisir un autre");
    }
}
