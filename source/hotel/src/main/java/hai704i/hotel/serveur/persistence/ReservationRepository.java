package hai704i.hotel.serveur.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ReservationRepository
        extends JpaRepository<Reservation, String> {

    // Recherche d'une reservation deja enregistree
    Optional<Reservation> findByIdAgenceAndCleIdempotence(
            String idAgence,
            String cleIdempotence
    );

    // Verification de la disponibilite d'une chambre
    boolean existsByIdChambreAndDateArriveeLessThanAndDateDepartGreaterThan(
            String idChambre,
            LocalDate dateDepart,
            LocalDate dateArrivee
    );
}