package ma.jobconnect.core.documents;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;

/** Formulaire d'upload multipart des documents candidat (F-04). */
@WebServlet("/candidat/documents")
@MultipartConfig(
        maxFileSize = DocumentValidator.TAILLE_MAX,
        maxRequestSize = DocumentValidator.TAILLE_MAX + 1024 * 1024)
public class DocumentUploadServlet extends HttpServlet {

    @EJB
    DocumentService documents;

    // TODO S-07 : vérifier que le profil appartient à l'utilisateur connecté (branche sécurité).
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Long profilId = Long.valueOf(req.getParameter("profilId"));
            TypeDocument type = TypeDocument.valueOf(req.getParameter("type"));
            Part fichier = req.getPart("fichier");
            if (fichier == null) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Fichier manquant");
                return;
            }
            byte[] contenu;
            try (InputStream in = fichier.getInputStream()) {
                contenu = in.readNBytes((int) DocumentValidator.TAILLE_MAX + 1);
            }
            Document document = documents.enregistrer(profilId, type, fichier.getSubmittedFileName(), contenu);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.setContentType("text/plain;charset=UTF-8");
            resp.getWriter().write("id=" + document.getId());
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }
}
