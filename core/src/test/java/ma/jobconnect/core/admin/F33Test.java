package ma.jobconnect.core.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import jakarta.persistence.EntityManager;
import java.util.Set;
import ma.jobconnect.core.offre.Entreprise;
import ma.jobconnect.core.offre.Formule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** F-33 : administration réservée à ADMIN, contrôlée côté serveur (S-06). */
@ExtendWith(MockitoExtension.class)
class F33Test {

    @Mock
    EntityManager em;

    @InjectMocks
    AdministrationService service;

    private final Utilisateur admin = new Utilisateur("Admin", "admin@jobconnect.ma",
            Set.of(Role.ADMIN), null);
    private final Utilisateur recruteur = new Utilisateur("Rachid", "rachid@acme.ma",
            Set.of(Role.RECRUTEUR), null);

    @Test
    void seulUnAdminActifPasseLaPolitique() {
        AdminPolicy.verifierAdmin(admin);
        assertThrows(AccesRefuseException.class, () -> AdminPolicy.verifierAdmin(recruteur));
        assertThrows(AccesRefuseException.class, () -> AdminPolicy.verifierAdmin(null));
    }

    @Test
    void adminDesactiveNePassePlus() {
        Utilisateur desactive = new Utilisateur("Vieux", "vieux@jobconnect.ma", Set.of(Role.ADMIN), null);
        desactive.desactiver();

        assertFalse(desactive.isActif());
        assertThrows(AccesRefuseException.class, () -> AdminPolicy.verifierAdmin(desactive));
    }

    @Test
    void utilisateurSansRoleEstRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> new Utilisateur("Sans", "sans@jobconnect.ma", Set.of(), null));
    }

    @Test
    void recruteurNePeutPasCreerUnUtilisateur() {
        assertThrows(AccesRefuseException.class,
                () -> service.creerUtilisateur(recruteur, "Nouveau", "n@jobconnect.ma",
                        Set.of(Role.CANDIDAT), null));
        verify(em, never()).persist(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void adminCreeUnUtilisateurAvecSesRoles() {
        Utilisateur cree = service.creerUtilisateur(admin, "Sara", "sara@jobconnect.ma",
                Set.of(Role.EVALUATEUR, Role.CHARGE_CONFORMITE), null);

        assertTrue(cree.possede(Role.EVALUATEUR));
        assertTrue(cree.possede(Role.CHARGE_CONFORMITE));
        assertFalse(cree.possede(Role.ADMIN));
        assertEquals(2, cree.getRoles().size());
    }

    @Test
    void adminCreeUneEntreprise() {
        Entreprise e = service.creerEntreprise(admin, "Acme", Formule.PRO);

        assertEquals("Acme", e.getNom());
        assertEquals(Formule.PRO, e.getFormule());
    }
}
