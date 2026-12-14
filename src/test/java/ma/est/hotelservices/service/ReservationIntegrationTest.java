package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Integration de 3 vrais services, sans aucun mock. */
class ReservationIntegrationTest {
    private DisponibiliteService dispo;
    private NotificationService notif;
    private ReservationService reservationService;

    @BeforeEach
    void preparer() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        reservationService = new ReservationService(dispo, notif);
    }

    @Test
    @DisplayName("Test de reference : un conflit bloque la seconde reservation")
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {
        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = demande(7, 10, 15);
        Demande demandeC02 = demande(7, 12, 14);

        // Act
        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        // Assert
        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    @DisplayName("Scenario A : l'annulation libere la chambre pour un autre client")
    void annulationLibereLaChambre_pourUnAutreClient() {
        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = demande(7, 10, 15);
        Demande demandeC02 = demande(7, 12, 14);
        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation refusee = reservationService.reserver(ch101, demandeC02, "C02");
        boolean annulee = reservationService.annuler(r1.getId(), "C01", false);

        // Act
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        // Assert
        assertAll(
                () -> assertNull(refusee),
                () -> assertTrue(annulee),
                () -> assertNotNull(r2),
                () -> assertTrue(reservationService.getReservations().contains(r2)),
                () -> assertEquals(3, notif.getNotifications().size()));
    }

    @Test
    @DisplayName("Scenario B : consultation client filtree, vue globale complete")
    void consultationClient_filtreUniquementSesReservations() {
        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 2);

        // Act
        Reservation r1 = reservationService.reserver(ch101, demande(7, 10, 12), "C01");
        Reservation r2 = reservationService.reserver(ch101, demande(7, 14, 16), "C01");
        Reservation r3 = reservationService.reserver(ch102, demande(7, 10, 12), "C02");
        List<Reservation> deC01 = reservationService.getReservations().stream()
                .filter(r -> r.appartientA("C01")).toList();
        List<Reservation> deC02 = reservationService.getReservations().stream()
                .filter(r -> r.appartientA("C02")).toList();

        // Assert
        assertAll(
                () -> assertEquals(List.of(r1, r2), deC01),
                () -> assertEquals(List.of(r3), deC02),
                () -> assertEquals(3, reservationService.getReservations().size()),
                () -> assertSame(r1, reservationService.consulter(r1.getId(), "C01", false)),
                () -> assertNull(reservationService.consulter(r3.getId(), "C01", false)),
                () -> assertSame(r3, reservationService.consulter(r3.getId(), "REC01", true)));
    }

    private Demande demande(int mois, int jourArrivee, int jourDepart) {
        return new Demande(LocalDate.of(2027, mois, jourArrivee),
                LocalDate.of(2027, mois, jourDepart), 2);
    }
}
