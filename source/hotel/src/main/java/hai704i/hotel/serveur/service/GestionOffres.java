package hai704i.hotel.serveur.service;

import hai704i.hotel.serveur.domaine.AgencePartenaire;
import hai704i.hotel.serveur.domaine.Chambre;
import hai704i.hotel.serveur.domaine.Hotel;
import hai704i.hotel.serveur.domaine.Offre;
import hai704i.hotel.serveur.domaine.Sejour;

import hai704i.hotel.serveur.persistence.ReservationRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class GestionOffres {

    private final Hotel hotel;
    private final ReservationRepository reservationRepository;

    public GestionOffres(
            Hotel hotel,
            ReservationRepository reservationRepository
    ) {
        this.hotel = hotel;
        this.reservationRepository = reservationRepository;
    }

    public List<Offre> rechercher(
            Sejour sejour,
            Long prixMaxCentimes,
            AgencePartenaire agence
    ) {
        return construireOffres(
                sejour,
                prixMaxCentimes,
                agence,
                true
        );
    }

    private List<Offre> construireOffres(
            Sejour sejour,
            Long prixMaxCentimes,
            AgencePartenaire agence,
            boolean verifierDisponibilite
    ) {

        if (prixMaxCentimes != null && prixMaxCentimes < 0) {
            throw new IllegalArgumentException(
                    "Le prix maximal ne peut pas etre negatif"
            );
        }

        List<Offre> offres = new ArrayList<>();

        for (Chambre chambre : hotel.chambres()) {

            // Filtrage selon la capacite de la chambre
            if (chambre.nombreLits() < sejour.nombrePersonnes()) {
                continue;
            }

            // Filtrage selon la disponibilite de la chambre
            if (verifierDisponibilite
                    && !estDisponible(chambre.id(), sejour)) {
                continue;
            }

            // Calcul du prix de base du sejour
            long prixBase = Math.multiplyExact(
                    chambre.prixNuitCentimes(),
                    sejour.nombreNuits()
            );

            // Application du tarif partenaire
            long prixTotal = Math.multiplyExact(
                    prixBase,
                    100L - agence.reductionPourcentage()
            ) / 100;

            // Filtrage selon le budget maximal
            if (prixMaxCentimes != null
                    && prixTotal > prixMaxCentimes) {
                continue;
            }

            String idOffre = chambre.id()
                    + ":" + sejour.arrivee()
                    + ":" + sejour.depart()
                    + ":" + sejour.nombrePersonnes();

            offres.add(new Offre(
                    idOffre,
                    hotel,
                    chambre,
                    sejour,
                    prixTotal
            ));
        }

        offres.sort(
                Comparator.comparingLong(Offre::prixTotalCentimes)
        );

        return offres;
    }

    public boolean estDisponible(
            String idChambre,
            Sejour sejour
    ) {

        return !reservationRepository
                .existsByIdChambreAndDateArriveeLessThanAndDateDepartGreaterThan(
                        idChambre,
                        sejour.depart(),
                        sejour.arrivee()
                );
    }

    public Optional<Offre> consulter(
            String idOffre,
            AgencePartenaire agence
    ) {

        if (idOffre == null || idOffre.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'offre est obligatoire"
            );
        }

        String[] parties = idOffre.split(":", -1);

        if (parties.length != 4) {
            return Optional.empty();
        }

        try {

            Sejour sejour = new Sejour(
                    LocalDate.parse(parties[1]),
                    LocalDate.parse(parties[2]),
                    Integer.parseInt(parties[3])
            );

            return construireOffres(sejour, null, agence, false)
                    .stream()
                    .filter(offre -> offre.id().equals(idOffre))
                    .findFirst();

        } catch (IllegalArgumentException | java.time.DateTimeException e) {
            return Optional.empty();
        }
    }
}