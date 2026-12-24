package hai704i.comparateur.service;

import hai704i.comparateur.domaine.OffreComparateur;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class ClassementOffres {

    public List<OffreComparateur> classer(
            List<OffreComparateur> offres
    ) {

        return offres.stream()
                .sorted(
                        Comparator.comparingLong(
                                        OffreComparateur::prixTotalCentimes
                                )
                                .thenComparing(
                                        offre -> offre.identifiant().idAgence()
                                )
                                .thenComparing(
                                        offre -> offre.identifiant().idOffre()
                                )
                )
                .toList();
    }
}