package ma.jobconnect.core.candidature;

/** Étapes du pipeline de recrutement d'une candidature (F-06). */
public enum PipelineEtape {
    RECUE,
    PRESELECTIONNEE,
    TEST,
    ENTRETIEN,
    PROPOSITION,
    EMBAUCHE,
    REFUSEE;

    /** Transitions autorisées. EMBAUCHE et REFUSEE sont des états finaux. */
    public boolean peutAller(PipelineEtape cible) {
        return switch (this) {
            case RECUE -> cible == PRESELECTIONNEE || cible == REFUSEE;
            case PRESELECTIONNEE -> cible == TEST || cible == ENTRETIEN || cible == REFUSEE;
            case TEST -> cible == ENTRETIEN || cible == REFUSEE;
            case ENTRETIEN -> cible == PROPOSITION || cible == REFUSEE;
            case PROPOSITION -> cible == EMBAUCHE || cible == REFUSEE;
            case EMBAUCHE, REFUSEE -> false;
        };
    }
}
