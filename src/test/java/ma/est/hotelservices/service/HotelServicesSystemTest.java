package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests de systeme (parcours complets) et exigence de performance, sans mock. */
class HotelServicesSystemTest {
    private DisponibiliteService dispo;
    private NotificationService notif;
    private RechercheService recherche;
    private ReservationService reservationService;

    @BeforeEach
    void preparer() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        recherche = new RechercheService();
        reservationService = new ReservationService(dispo, notif);
    }

    @Test
    @DisplayName("Test de reference : parcours complet clients puis reception")
    void parcoursCompletClientEtReception() {
        // Arrange
        List<Chambre> catalogue = List.of(new Chambre("CH101", 2),
                new Chambre("CH102", 4));
        Demande sejour = demande(8, 10, 15, 2);

        // Act
        List<Chambre> dispoAvant = recherche.rechercher(catalogue, sejour,
                reservationService.getReservations(), dispo);
        Reservation r1 = reservationService.reserver(dispoAvant.get(0), sejour, "C01");
        Reservation r2 = reservationService.reserver(catalogue.get(0), sejour, "C02");
        boolean annulee = reservationService.annuler(r1.getId(), "REC01", true);
        List<Chambre> dispoApres = recherche.rechercher(catalogue, sejour,
                reservationService.getReservations(), dispo);

        // Assert
        assertAll(
                () -> assertEquals(2, dispoAvant.size()),
                () -> assertNotNull(r1),
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertEquals(2, dispoApres.size()),
                () -> assertEquals(2, notif.getNotifications().size()));
    }

    @Test
    @DisplayName("Scenario A : erreurs de saisie puis reservation alternative")
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {
        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        List<Chambre> catalogue = List.of(ch101, ch102);

        // Act
        List<Chambre> rechercheInvalide = recherche.rechercher(catalogue,
                demande(9, 15, 10, 4), reservationService.getReservations(), dispo);
        List<Chambre> rechercheCorrigee = recherche.rechercher(catalogue,
                demande(9, 10, 14, 4), reservationService.getReservations(), dispo);
        Reservation surCh101 = reservationService.reserver(ch101,
                demande(9, 10, 14, 4), "C03");
        Reservation surCh102 = reservationService.reserver(ch102,
                demande(9, 10, 14, 4), "C03");

        // Assert
        assertAll(
                () -> assertEquals(0, rechercheInvalide.size()),
                () -> assertEquals(List.of(ch102), rechercheCorrigee),
                () -> assertNull(surCh101),
                () -> assertNotNull(surCh102),
                () -> assertEquals(1, notif.getNotifications().size()),
                () -> assertTrue(notif.getNotifications().get(0).getMessage()
                        .contains("confirmée")));
    }

    @Test
    @DisplayName("Scenario B : recherche sur 500 chambres en moins de 100 ms")
    void performanceRechercheCatalogueVolumineux_moinsDe100ms() {
        // Arrange
        List<Chambre> catalogue = new ArrayList<>();
        for (int i = 1; i <= 500; i++) {
            catalogue.add(new Chambre(String.format("CH%03d", i), 2));
        }
        Demande periode = demande(10, 1, 5, 2);
        for (int i = 0; i < 200; i++) {
            reservationService.reserver(catalogue.get(i), periode, "CLI" + i);
        }

        // Act
        List<Chambre> resultat = assertTimeout(Duration.ofMillis(100),
                () -> recherche.rechercher(catalogue, periode,
                        reservationService.getReservations(), dispo));

        // Assert
        assertAll(
                () -> assertEquals(200, reservationService.getReservations().size()),
                () -> assertEquals(300, resultat.size()),
                () -> assertEquals("CH201", resultat.get(0).getNumero()));
    }

    private Demande demande(int mois, int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, mois, jourArrivee),
                LocalDate.of(2027, mois, jourDepart), personnes);
    }
}
