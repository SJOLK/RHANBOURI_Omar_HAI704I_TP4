package hai704i.hotel.serveur.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class GestionPhotos {

    public record Photo(byte[] contenu, String typeMedia) {
    }

    public Photo obtenirPhoto(String chemin) throws IOException {

        if (chemin == null || chemin.isBlank()) {
            throw new IllegalArgumentException(
                    "Le chemin de la photo est obligatoire"
            );
        }

        Path fichier = Path.of(chemin);

        // Lecture du contenu de la photo
        byte[] contenu = Files.readAllBytes(fichier);

        // Identification du type de media
        String typeMedia = Files.probeContentType(fichier);

        if (typeMedia == null) {
            typeMedia = "application/octet-stream";
        }

        return new Photo(contenu, typeMedia);
    }
}