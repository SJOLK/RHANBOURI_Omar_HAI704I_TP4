package hai704i.hotel.serveur.configuration;

import hai704i.hotel.serveur.domaine.Adresse;
import hai704i.hotel.serveur.domaine.AgencePartenaire;
import hai704i.hotel.serveur.domaine.Chambre;
import hai704i.hotel.serveur.domaine.Hotel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@EnableConfigurationProperties(HotelProperties.class)
public class HotelConfiguration {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(HotelConfiguration.class);

    @Bean
    public Hotel hotel(HotelProperties properties) {

        Adresse adresse = new Adresse(
                properties.pays(),
                properties.ville(),
                properties.rue(),
                properties.numero()
        );

        List<Chambre> chambres = properties.chambres()
                .stream()
                .map(c -> new Chambre(
                        c.id(),
                        c.type(),
                        c.nombreLits(),
                        c.prixNuitCentimes(),
                        c.photo()
                ))
                .toList();

        Hotel hotel = new Hotel(
                properties.id(),
                properties.nom(),
                adresse,
                properties.etoiles(),
                chambres
        );

        LOGGER.info("Hotel {} initialise : {} - {} chambres",
                hotel.id(),
                hotel.nom(),
                hotel.chambres().size());

        return hotel;
    }

    @Bean
    public List<AgencePartenaire> agencesPartenaires(
            HotelProperties properties) {

        List<AgencePartenaire> agences = properties.agences()
                .stream()
                .map(a -> new AgencePartenaire(
                        a.id(),
                        a.secret(),
                        a.reductionPourcentage(),
                        a.reservationAutorisee()
                ))
                .toList();

        LOGGER.info("Hotel {} : {} agences partenaires initialisees",
                properties.id(),
                agences.size());

        return agences;
    }
}