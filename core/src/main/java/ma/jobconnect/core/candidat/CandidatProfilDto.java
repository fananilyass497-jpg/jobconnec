package ma.jobconnect.core.candidat;

/**
 * DTO exposé hors de la couche métier (règle d'architecture : aucune entité JPA exposée).
 */
public record CandidatProfilDto(
        Long id,
        String nom,
        String prenom,
        String email,
        String telephone,
        String ville,
        Integer salaireSouhaite,
        boolean archive) {

    static CandidatProfilDto depuis(CandidatProfil profil) {
        Identite i = profil.getIdentite();
        return new CandidatProfilDto(
                profil.getId(),
                i.getNom(),
                i.getPrenom(),
                i.getEmail(),
                i.getTelephone(),
                i.getVille(),
                profil.getSalaireSouhaite(),
                profil.isArchive());
    }
}
