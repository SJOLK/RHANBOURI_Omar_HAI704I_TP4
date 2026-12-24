package hai704i.agence.domaine;

public record PhotoAgence(
        byte[] contenu,
        String typeMedia
) {

    public PhotoAgence {
        contenu = contenu.clone();
    }

    @Override
    public byte[] contenu() {
        return contenu.clone();
    }
}
