package ma.jobconnect.core.candidat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CandidatProfilServiceTest {

    @Mock
    EntityManager em;

    @InjectMocks
    CandidatProfilService service;

    private CandidatProfilDto dtoValide() {
        return new CandidatProfilDto(null, "Alami", "Youssef", "youssef@mail.ma", "0600000000", "Fès", 12000, false);
    }

    @Test
    void creerPersisteLeProfilEtRenvoieUnDto() {
        CandidatProfilDto resultat = service.creer(dtoValide());

        verify(em).persist(any(CandidatProfil.class));
        assertEquals("Alami", resultat.nom());
        assertEquals("Youssef", resultat.prenom());
        assertEquals(12000, resultat.salaireSouhaite());
        assertFalse(resultat.archive());
    }

    @Test
    void creerRefuseUnNomVide() {
        CandidatProfilDto invalide = new CandidatProfilDto(null, " ", "Youssef", "a@b.ma", null, null, null, false);

        assertThrows(IllegalArgumentException.class, () -> service.creer(invalide));
        verify(em, never()).persist(any());
    }

    @Test
    void creerRefuseUnEmailSansArobase() {
        CandidatProfilDto invalide = new CandidatProfilDto(null, "Alami", "Youssef", "mauvais", null, null, null, false);

        assertThrows(IllegalArgumentException.class, () -> service.creer(invalide));
    }

    @Test
    void creerRefuseUnSalaireNegatif() {
        CandidatProfilDto invalide = new CandidatProfilDto(null, "Alami", "Youssef", "a@b.ma", null, null, -1, false);

        assertThrows(IllegalArgumentException.class, () -> service.creer(invalide));
    }

    @Test
    void modifierMetAJourLIdentiteEtLeSalaire() {
        CandidatProfil existant = new CandidatProfil(new Identite("Ancien", "Nom", "a@b.ma", null, null), 8000);
        when(em.find(CandidatProfil.class, 1L)).thenReturn(existant);

        CandidatProfilDto modifie = new CandidatProfilDto(1L, "Alami", "Youssef", "new@mail.ma", null, "Rabat", 15000, false);
        CandidatProfilDto resultat = service.modifier(1L, modifie);

        assertEquals("Alami", resultat.nom());
        assertEquals("Rabat", resultat.ville());
        assertEquals(15000, resultat.salaireSouhaite());
    }

    @Test
    void modifierUnProfilInexistantEchoue() {
        when(em.find(CandidatProfil.class, 99L)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> service.modifier(99L, dtoValide()));
    }

    @Test
    void archiverMarqueLeProfilCommeArchive() {
        CandidatProfil existant = new CandidatProfil(new Identite("Alami", "Youssef", "a@b.ma", null, null), null);
        when(em.find(CandidatProfil.class, 2L)).thenReturn(existant);

        service.archiver(2L);

        assertTrue(existant.isArchive());
    }

    @Test
    void modifierUnProfilArchiveEstRefuse() {
        CandidatProfil archive = new CandidatProfil(new Identite("Alami", "Youssef", "a@b.ma", null, null), null);
        archive.archiver();
        when(em.find(CandidatProfil.class, 3L)).thenReturn(archive);

        assertThrows(ProfilArchiveException.class, () -> service.modifier(3L, dtoValide()));
    }

    @Test
    void consulterRenvoieLesDonnees() {
        CandidatProfil existant = new CandidatProfil(new Identite("Alami", "Youssef", "a@b.ma", "0611", "Casa"), 9000);
        when(em.find(CandidatProfil.class, 4L)).thenReturn(existant);

        CandidatProfilDto dto = service.consulter(4L);

        assertEquals("Casa", dto.ville());
        assertEquals("0611", dto.telephone());
    }
}
