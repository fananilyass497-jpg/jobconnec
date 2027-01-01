package ma.jobconnect.core.embauche;

import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import ma.jobconnect.core.candidat.Identite;
import ma.jobconnect.core.candidature.Candidature;
import ma.jobconnect.core.candidature.PipelineEtape;

/** Génère la proposition d'embauche en PDF, une fois la candidature à l'étape PROPOSITION (F-14). */
@Stateless
public class PropositionEmbaucheService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    public byte[] generer(Long candidatureId) {
        Candidature candidature = em.find(Candidature.class, candidatureId);
        if (candidature == null) {
            throw new IllegalArgumentException("Candidature introuvable : " + candidatureId);
        }
        if (candidature.getEtape() != PipelineEtape.PROPOSITION
                && candidature.getEtape() != PipelineEtape.EMBAUCHE) {
            throw new IllegalStateException("Proposition disponible seulement à l'étape PROPOSITION");
        }
        return rendrePdf(candidature);
    }

    byte[] rendrePdf(Candidature candidature) {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        com.lowagie.text.Document pdf = new com.lowagie.text.Document();
        try {
            PdfWriter.getInstance(pdf, sortie);
            pdf.open();

            Font titre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font corps = FontFactory.getFont(FontFactory.HELVETICA, 12);
            Identite identite = candidature.getProfil().getIdentite();
            Integer salaire = candidature.getOffre().getSalaire();

            pdf.add(new Paragraph("Proposition d'embauche", titre));
            pdf.add(new Paragraph(" "));
            pdf.add(new Paragraph("Candidat : " + identite.getPrenom() + " " + identite.getNom(), corps));
            pdf.add(new Paragraph("Entreprise : " + candidature.getOffre().getEntreprise().getNom(), corps));
            pdf.add(new Paragraph("Poste : " + candidature.getOffre().getPoste(), corps));
            pdf.add(new Paragraph("Lieu : " + candidature.getOffre().getLieu(), corps));
            pdf.add(new Paragraph("Contrat : " + candidature.getOffre().getContrat(), corps));
            pdf.add(new Paragraph("Salaire proposé : "
                    + (salaire == null ? "à négocier" : salaire + " MAD"), corps));
            pdf.add(new Paragraph("Date : " + LocalDate.now(), corps));
            pdf.close();
        } catch (DocumentException e) {
            throw new IllegalStateException("Génération du PDF impossible", e);
        }
        return sortie.toByteArray();
    }
}
