package ma.jobconnect.core.candidat;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/** Gestion du cycle de vie d'un profil candidat (F-01). */
@Stateless
public class CandidatProfilService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    public CandidatProfilDto creer(CandidatProfilDto dto) {
        valider(dto);
        CandidatProfil profil = new CandidatProfil(versIdentite(dto), dto.salaireSouhaite());
        em.persist(profil);
        return CandidatProfilDto.depuis(profil);
    }

    public CandidatProfilDto modifier(Long id, CandidatProfilDto dto) {
        valider(dto);
        CandidatProfil profil = trouver(id);
        profil.modifier(versIdentite(dto), dto.salaireSouhaite());
        return CandidatProfilDto.depuis(profil);
    }

    public void archiver(Long id) {
        trouver(id).archiver();
    }

    public CandidatProfilDto consulter(Long id) {
        return CandidatProfilDto.depuis(trouver(id));
    }

    private CandidatProfil trouver(Long id) {
        CandidatProfil profil = em.find(CandidatProfil.class, id);
        if (profil == null) {
            throw new IllegalArgumentException("Profil introuvable : " + id);
        }
        return profil;
    }

    private static void valider(CandidatProfilDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Le profil est obligatoire");
        }
        if (blanc(dto.nom()) || blanc(dto.prenom())) {
            throw new IllegalArgumentException("Le nom et le prénom sont obligatoires");
        }
        if (blanc(dto.email()) || !dto.email().contains("@")) {
            throw new IllegalArgumentException("Email invalide");
        }
        if (dto.salaireSouhaite() != null && dto.salaireSouhaite() < 0) {
            throw new IllegalArgumentException("Le salaire souhaité ne peut pas être négatif");
        }
    }

    private static Identite versIdentite(CandidatProfilDto dto) {
        return new Identite(dto.nom(), dto.prenom(), dto.email(), dto.telephone(), dto.ville());
    }

    private static boolean blanc(String s) {
        return s == null || s.isBlank();
    }
}
