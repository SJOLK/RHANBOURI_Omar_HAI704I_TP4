package hai704i.comparateur.grpc;

import hai704i.agence.contrat.v1.*;
import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.StreamObserver;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class AgenceGrpcTest {

    private Server serveur;
    private ManagedChannel canal;
    private AgenceServiceGrpc.AgenceServiceBlockingStub stub;

    private static final String ID_OFFRE =
            "H1:C2:2028-01-01:2028-01-05:2";

    @BeforeEach
    void initialiser() throws IOException {
        String nomServeur = InProcessServerBuilder.generateName();

        serveur = InProcessServerBuilder
                .forName(nomServeur)
                .directExecutor()
                .addService(new AgenceTest())
                .build()
                .start();

        canal = InProcessChannelBuilder
                .forName(nomServeur)
                .directExecutor()
                .build();

        stub = AgenceServiceGrpc.newBlockingStub(canal);
    }

    @AfterEach
    void fermer() throws InterruptedException {
        if (canal != null) {
            canal.shutdownNow();
            canal.awaitTermination(5, TimeUnit.SECONDS);
        }

        if (serveur != null) {
            serveur.shutdownNow();
            serveur.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    private static Offre creerOffre() {
        return Offre.newBuilder()
                .setIdOffre(ID_OFFRE)
                .setIdAgence("A1")
                .setIdHotel("H1")
                .setNomHotel("Hotel Mediterranee")
                .setVille("Montpellier")
                .setNombreEtoiles(4)
                .setIdChambre("C2")
                .setTypeChambre("Double")
                .setNombreLits(2)
                .setSejour(Sejour.newBuilder()
                        .setDateArrivee("2028-01-01")
                        .setDateDepart("2028-01-05")
                        .setNombrePersonnes(2)
                        .build())
                .setPrixTotalCentimes(32400)
                .build();
    }

    private static class AgenceTest
            extends AgenceServiceGrpc.AgenceServiceImplBase {

        @Override
        public void consulterOffre(
                ConsulterOffreRequest request,
                StreamObserver<ConsulterOffreResponse> observer) {

            if (!ID_OFFRE.equals(request.getIdOffre())) {
                observer.onError(Status.NOT_FOUND
                        .withDescription("Offre introuvable")
                        .asRuntimeException());
                return;
            }

            observer.onNext(ConsulterOffreResponse.newBuilder()
                    .setOffre(creerOffre())
                    .build());

            observer.onCompleted();
        }

        @Override
        public void rechercherOffres(
                RechercherOffresRequest request,
                StreamObserver<EvenementRecherche> observer) {

            observer.onNext(EvenementRecherche.newBuilder()
                    .setOffre(creerOffre())
                    .build());

            observer.onNext(EvenementRecherche.newBuilder()
                    .setEchec(EchecHotel.newBuilder()
                            .setIdHotel("H3")
                            .setCause(CauseEchec.HOTEL_INJOIGNABLE)
                            .setMessage("Hotel indisponible")
                            .build())
                    .build());

            observer.onCompleted();
        }
    }

    @Test
    void consulteUneOffreViaLeStub() {
        ConsulterOffreRequest request =
                ConsulterOffreRequest.newBuilder()
                        .setIdOffre(ID_OFFRE)
                        .build();

        ConsulterOffreResponse response = stub
                .withDeadlineAfter(2, TimeUnit.SECONDS)
                .consulterOffre(request);

        assertEquals(ID_OFFRE, response.getOffre().getIdOffre());
        assertEquals("A1", response.getOffre().getIdAgence());
        assertEquals("H1", response.getOffre().getIdHotel());
        assertEquals(32400L,
                response.getOffre().getPrixTotalCentimes());
    }

    @Test
    void recoitUnStatutNotFound() {
        ConsulterOffreRequest request =
                ConsulterOffreRequest.newBuilder()
                        .setIdOffre("OFFRE-INCONNUE")
                        .build();

        StatusRuntimeException exception = assertThrows(
                StatusRuntimeException.class,
                () -> stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                        .consulterOffre(request)
        );

        assertEquals(Status.Code.NOT_FOUND,
                exception.getStatus().getCode());

        assertEquals("Offre introuvable",
                exception.getStatus().getDescription());
    }

    @Test
    void recoitUneOffreEtUnEchecDansLeFlux() {
        RechercherOffresRequest request =
                RechercherOffresRequest.newBuilder()
                        .setSejour(Sejour.newBuilder()
                                .setDateArrivee("2028-01-01")
                                .setDateDepart("2028-01-05")
                                .setNombrePersonnes(2)
                                .build())
                        .build();

        Iterator<EvenementRecherche> flux = stub
                .withDeadlineAfter(2, TimeUnit.SECONDS)
                .rechercherOffres(request);

        assertTrue(flux.hasNext());

        EvenementRecherche premier = flux.next();

        assertTrue(premier.hasOffre());
        assertEquals(32400L,
                premier.getOffre().getPrixTotalCentimes());

        assertTrue(flux.hasNext());

        EvenementRecherche second = flux.next();

        assertTrue(second.hasEchec());
        assertEquals("H3", second.getEchec().getIdHotel());
        assertEquals(CauseEchec.HOTEL_INJOIGNABLE,
                second.getEchec().getCause());

        assertFalse(flux.hasNext());
    }
}