package hai704i.comparateur.domaine;

public record PhotoChambre(
        byte[] contenu,
        String typeMedia
) {

    public PhotoChambre {
        contenu = contenu.clone();
    }

    @Override
    public byte[] contenu() {
        return contenu.clone();
    }
}