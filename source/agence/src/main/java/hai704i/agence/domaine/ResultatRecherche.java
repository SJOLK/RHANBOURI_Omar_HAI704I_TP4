package hai704i.agence.domaine;

import java.util.List;

public record ResultatRecherche(
        List<OffreAgence> offres,
        List<EchecHotel> echecs
) {
    public ResultatRecherche {
        offres = List.copyOf(offres);
        echecs = List.copyOf(echecs);
    }
}
