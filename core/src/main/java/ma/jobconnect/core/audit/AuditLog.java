package ma.jobconnect.core.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Entrée du journal d'audit (F-34, RM-08) : qui, quoi, quand, depuis quelle adresse.
 * Insertion seule : l'entité n'expose aucun setter et aucune méthode de modification.
 */
@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilisateur", nullable = false, length = 255)
    private String utilisateur;

    @Column(name = "action", nullable = false, length = 200)
    private String action;

    @Column(name = "date_action", nullable = false, updatable = false)
    private LocalDateTime dateAction;

    @Column(name = "adresse_ip", length = 64)
    private String adresseIp;

    protected AuditLog() {
        // requis par JPA
    }

    public AuditLog(String utilisateur, String action, LocalDateTime dateAction, String adresseIp) {
        this.utilisateur = utilisateur;
        this.action = action;
        this.dateAction = dateAction;
        this.adresseIp = adresseIp;
    }

    public Long getId() {
        return id;
    }

    public String getUtilisateur() {
        return utilisateur;
    }

    public String getAction() {
        return action;
    }

    public LocalDateTime getDateAction() {
        return dateAction;
    }

    public String getAdresseIp() {
        return adresseIp;
    }
}
