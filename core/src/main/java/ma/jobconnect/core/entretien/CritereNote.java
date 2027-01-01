package ma.jobconnect.core.entretien;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Une ligne de la grille d'entretien : un critère noté de 0 à 5 (F-13). */
@Embeddable
public class CritereNote {

    static final int NOTE_MINIMALE = 0;
    static final int NOTE_MAXIMALE = 5;

    @Column(name = "critere", nullable = false, length = 100)
    private String critere;

    @Column(name = "note", nullable = false)
    private int note;

    protected CritereNote() {
        // requis par JPA
    }

    public CritereNote(String critere, int note) {
        if (note < NOTE_MINIMALE || note > NOTE_MAXIMALE) {
            throw new IllegalArgumentException("La note doit être entre 0 et 5 : " + note);
        }
        this.critere = critere;
        this.note = note;
    }

    public String getCritere() {
        return critere;
    }

    public int getNote() {
        return note;
    }
}
