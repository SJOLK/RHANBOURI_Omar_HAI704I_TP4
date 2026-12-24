package hai704i.comparateur.domaine;

import java.util.List;

public record ResultatRecherche(
        List<OffreComparateur> offres,
        List<EchecDistant> echecs
) {

    public ResultatRecherche {
        offres = List.copyOf(offres);
        echecs = List.copyOf(echecs);
    }
}