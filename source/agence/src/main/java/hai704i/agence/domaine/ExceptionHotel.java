
package hai704i.agence.domaine;

public class ExceptionHotel extends RuntimeException {

    private final EchecHotel echec;

    public ExceptionHotel(EchecHotel echec) {
        super(echec.message());
        this.echec = echec;
    }

    public EchecHotel getEchec() {
        return echec;
    }
}
