package hai704i.comparateur.domaine;

public class ExceptionDistante extends RuntimeException {

    private final EchecDistant echec;

    public ExceptionDistante(EchecDistant echec) {
        super(echec.message());
        this.echec = echec;
    }

    public EchecDistant getEchec() {
        return echec;
    }
}