package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Integration Recherche + Reservation avec les 4 vrais services. */
class RechercheIntegrationTest {
    private DisponibiliteService dispo;
    private NotificationService notif;
    private RechercheService recherche;
    private ReservationService reservationService;
    private List<Chambre> catalogue;

    @BeforeEach
    void preparer() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        recherche = new RechercheService();
        reservationService = new ReservationService(dispo, notif);
        catalogue = List.of(new Chambre("CH101", 2), new Chambre("CH102", 4),
                new Chambre("CH103", 2));
    }

    @Test
    @DisplayName("Scenario A : chambre reservee exclue, capacite filtree")
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        // Arrange
        Reservation reservation = reservationService.reserver(catalogue.get(0),
                demande(8, 1, 5, 2), "C01");
        assertNotNull(reservation);

        // Act
        List<Chambre> pour2 = recherche.rechercher(catalogue, demande(8, 2, 4, 2),
                reservationService.getReservations(), dispo);
        List<Chambre> pour3 = recherche.rechercher(catalogue, demande(8, 2, 4, 3),
                reservationService.getReservations(), dispo);

        // Assert
        assertAll(
                () -> assertEquals(List.of("CH102", "CH103"), numeros(pour2)),
                () -> assertEquals(List.of("CH102"), numeros(pour3)));
    }

    @Test
    @DisplayName("Scenario B : une chambre annulee reapparait dans la recherche")
    void annulationReintegreLaChambreDansLaRecherche() {
        // Arrange
        Reservation reservation = reservationService.reserver(catalogue.get(0),
                demande(8, 1, 5, 2), "C01");

        // Act
        boolean annulee = reservationService.annuler(reservation.getId(), "C01", false);
        List<Chambre> resultat = recherche.rechercher(catalogue, demande(8, 2, 4, 2),
                reservationService.getReservations(), dispo);

        // Assert
        assertTrue(annulee);
        assertEquals(List.of("CH101", "CH102", "CH103"), numeros(resultat));
    }

    private Demande demande(int mois, int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, mois, jourArrivee),
                LocalDate.of(2027, mois, jourDepart), personnes);
    }

    private List<String> numeros(List<Chambre> chambres) {
        return chambres.stream().map(Chambre::getNumero).toList();
    }
}
