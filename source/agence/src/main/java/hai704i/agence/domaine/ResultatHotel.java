package hai704i.agence.domaine;

import java.util.List;

public record ResultatHotel(
        List<OffreAgence> offres,
        List<EchecHotel> echecs
) {

    public ResultatHotel {
        offres = List.copyOf(offres);
        echecs = List.copyOf(echecs);
    }

    public static ResultatHotel succes(
            List<OffreAgence> offres
    ) {
        return new ResultatHotel(
                offres,
                List.of()
        );
    }

    public static ResultatHotel echec(
            EchecHotel echec
    ) {
        return new ResultatHotel(
                List.of(),
                List.of(echec)
        );
    }
}
