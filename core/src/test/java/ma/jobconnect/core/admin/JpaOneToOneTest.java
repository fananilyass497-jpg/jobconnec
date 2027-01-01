package ma.jobconnect.core.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;
import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.candidat.Identite;
import org.junit.jupiter.api.Test;

/** Relation 1-1 entre un compte candidat et son profil. */
class JpaOneToOneTest {

    private CandidatProfil profil() {
        return new CandidatProfil(new Identite("Alami", "Youssef", "a@b.ma", null, null), null);
    }

    @Test
    void compteCandidatPeutLierSonProfil() {
        Utilisateur candidat = new Utilisateur("Youssef", "a@b.ma", Set.of(Role.CANDIDAT), null);
        CandidatProfil profil = profil();

        candidat.lierProfil(profil);

        assertSame(profil, candidat.getProfil());
    }

    @Test
    void recruteurNePeutPasAvoirDeProfil() {
        Utilisateur recruteur = new Utilisateur("Sara", "s@x.ma", Set.of(Role.RECRUTEUR), null);

        assertThrows(IllegalStateException.class, () -> recruteur.lierProfil(profil()));
        assertEquals(null, recruteur.getProfil());
    }

    @Test
    void profilObligatoire() {
        Utilisateur candidat = new Utilisateur("Youssef", "a@b.ma", Set.of(Role.CANDIDAT), null);

        assertThrows(IllegalArgumentException.class, () -> candidat.lierProfil(null));
    }
}
