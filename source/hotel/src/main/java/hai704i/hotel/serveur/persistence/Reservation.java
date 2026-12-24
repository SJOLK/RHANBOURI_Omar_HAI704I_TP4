package hai704i.hotel.serveur.persistence;

import jakarta.persistence.*;
import java.time.LocalDate;

@   Entity
@Table(
        name = "reservations",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_reservation_agence_idempotence",
                columnNames = {"id_agence", "cle_idempotence"}
        )
)
public class Reservation {

    @Id
    @Column(nullable = false, updatable = false)
    private String reference;

    @Column(name = "id_agence", nullable = false)
    private String idAgence;

    @Column(nullable = false)
    private String idOffre;

    @Column(nullable = false)
    private String idChambre;

    @Column(nullable = false)
    private LocalDate dateArrivee;

    @Column(nullable = false)
    private LocalDate dateDepart;

    @Column(nullable = false)
    private int nombrePersonnes;

    @Column(nullable = false)
    private String nomClient;

    @Column(nullable = false)
    private String prenomClient;

    @Column(nullable = false)
    private long prixTotalCentimes;

    @Column(name = "cle_idempotence", nullable = false)
    private String cleIdempotence;

    protected Reservation() {
    }

    public Reservation(
            String reference,
            String idAgence,
            String idOffre,
            String idChambre,
            LocalDate dateArrivee,
            LocalDate dateDepart,
            int nombrePersonnes,
            String nomClient,
            String prenomClient,
            long prixTotalCentimes,
            String cleIdempotence
    ) {
        this.reference = reference;
        this.idAgence = idAgence;
        this.idOffre = idOffre;
        this.idChambre = idChambre;
        this.dateArrivee = dateArrivee;
        this.dateDepart = dateDepart;
        this.nombrePersonnes = nombrePersonnes;
        this.nomClient = nomClient;
        this.prenomClient = prenomClient;
        this.prixTotalCentimes = prixTotalCentimes;
        this.cleIdempotence = cleIdempotence;
    }

    public String getReference() {
        return reference;
    }

    public String getIdAgence() {
        return idAgence;
    }

    public String getIdOffre() {
        return idOffre;
    }

    public String getIdChambre() {
        return idChambre;
    }

    public LocalDate getDateArrivee() {
        return dateArrivee;
    }

    public LocalDate getDateDepart() {
        return dateDepart;
    }

    public int getNombrePersonnes() {
        return nombrePersonnes;
    }

    public String getNomClient() {
        return nomClient;
    }

    public String getPrenomClient() {
        return prenomClient;
    }

    public long getPrixTotalCentimes() {
        return prixTotalCentimes;
    }

    public String getCleIdempotence() {
        return cleIdempotence;
    }
}