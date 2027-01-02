package ma.jobconnect.core.securite;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * S-11 : aucune requête construite par concaténation de texte.
 * Les valeurs doivent passer en paramètres nommés (:nom), jamais dans la chaîne JPQL.
 */
class S11Test {

    /**
     * Repère createQuery("...texte" + valeur ...). La concaténation de deux littéraux
     * (constantes) est permise : le "+" doit être suivi d'autre chose qu'un guillemet.
     */
    private static final Pattern CONCATENATION =
            Pattern.compile("createQuery\\(\\s*\"[^\"]*\"\\s*\\+\\s*[^\"\\s]");

    @Test
    void aucuneRequeteConstruiteParConcatenation() throws IOException {
        List<String> fautifs = new ArrayList<>();
        try (Stream<Path> fichiers = Files.walk(Path.of("src/main/java"))) {
            for (Path fichier : fichiers.filter(p -> p.toString().endsWith(".java")).toList()) {
                if (CONCATENATION.matcher(Files.readString(fichier)).find()) {
                    fautifs.add(fichier.toString());
                }
            }
        }
        assertTrue(fautifs.isEmpty(), "Requêtes JPQL concaténées : " + fautifs);
    }
}
