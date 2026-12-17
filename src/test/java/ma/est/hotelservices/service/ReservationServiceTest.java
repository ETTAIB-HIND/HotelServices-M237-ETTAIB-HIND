package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {
    private ReservationService service;
    private NotificationService notificationService;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        DisponibiliteService disponibiliteService = new DisponibiliteService();
        notificationService = new NotificationService();
        service = new ReservationService(disponibiliteService, notificationService);
        chambre = new Chambre("CH101", 2);
    }

    // ---------------------------------------------------------------- reserver()

    @Test
    @DisplayName("Reservation disponible doit etre confirmee et notifiee localement")
    void reservationDisponibleDoitEtreConfirmeeEtNotifieeLocalement() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        assertNotNull(reservation);
        assertAll("etat de la reservation creee",
                () -> assertEquals("R01", reservation.getId()),
                () -> assertEquals("C01", reservation.getIdClient()),
                () -> assertEquals("CH101", reservation.getNumeroChambre()),
                () -> assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut()));
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
        assertEquals("C01", notificationService.getNotifications().get(0)
                .getDestinataire());
    }

    @Test
    @DisplayName("Reservation en conflit ne doit pas etre ajoutee")
    void reservationEnConflitNeDoitPasEtreAjoutee() {
        service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.reserver(chambre, demande(8, 12, 2), "C02");

        assertNull(resultat);
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Identifiant client vide doit etre refuse")
    void identifiantClientVideDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), " "));
        assertEquals(0, service.getReservations().size());
    }

    @Test
    @DisplayName("Identifiant client nul doit etre refuse")
    void identifiantClientNulDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), null));
        assertEquals(0, service.getReservations().size());
        assertEquals(0, notificationService.getNotifications().size());
    }

    // --------------------------------------------------------------- consulter()

    @Test
    @DisplayName("Proprietaire doit pouvoir consulter sa reservation")
    void proprietaireDoitPouvoirConsulterSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "C01", false);

        assertSame(reservation, resultat);
    }

    @Test
    @DisplayName("Autre client ne doit pas pouvoir consulter la reservation")
    void autreClientNeDoitPasPouvoirConsulterLaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "C02", false);

        assertNull(resultat);
    }

    @Test
    @DisplayName("Reception doit pouvoir consulter la reservation d’un client")
    void receptionDoitPouvoirConsulterLaReservationDunClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "REC01", true);

        assertSame(reservation, resultat);
    }

    @Test
    @DisplayName("Consultation d’un identifiant inexistant sur liste vide doit retourner null")
    void consultationDunIdentifiantInexistantSurListeVideDoitRetournerNull() {
        assertNull(service.consulter("R99", "C01", false));
    }

    @Test
    @DisplayName("Consultation d’un identifiant inexistant sur liste non vide doit retourner null")
    void consultationDunIdentifiantInexistantSurListeNonVideDoitRetournerNull() {
        service.reserver(chambre, demande(5, 10, 2), "C01");

        assertNull(service.consulter("R99", "C01", false));
    }

    // ----------------------------------------------------------------- annuler()

    @Test
    @DisplayName("Client ne doit pas annuler la reservation d’un autre client")
    void clientNeDoitPasAnnulerLaReservationDunAutreClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "C02", false);

        assertFalse(resultat);
        assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Proprietaire doit pouvoir annuler sa reservation")
    void proprietaireDoitPouvoirAnnulerSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        assertAll("annulation par le proprietaire",
                () -> assertTrue(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size()));
    }

    @Test
    @DisplayName("Reception doit pouvoir annuler la reservation d’un client")
    void receptionDoitPouvoirAnnulerLaReservationDunClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "REC01", true);

        assertAll("annulation par la reception",
                () -> assertTrue(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size()));
    }

    @Test
    @DisplayName("Double annulation doit etre refusee sans nouvelle notification")
    void doubleAnnulationDoitEtreRefuseeSansNouvelleNotification() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        service.annuler(reservation.getId(), "C01", false);

        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        assertFalse(resultat);
        assertEquals(StatutReservation.ANNULEE, reservation.getStatut());
        assertEquals(2, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Annulation d’un identifiant inexistant doit retourner false")
    void annulationDunIdentifiantInexistantDoitRetournerFalse() {
        service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler("R99", "C01", false);

        assertFalse(resultat);
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Annulation sur liste vide doit retourner false")
    void annulationSurListeVideDoitRetournerFalse() {
        assertFalse(service.annuler("R99", "C01", false));
    }

    @Test
    @DisplayName("Un identifiant reconstruit retrouve la reservation")
    void identifiantReconstruitDoitRetrouverLaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        assertSame(reservation,
                service.consulter(new String(reservation.getId()), "C01", false));
    }

    @Test
    @DisplayName("Une chambre sans numero ou de capacite nulle est refusee")
    void chambreInvalideDoitEtreRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new Chambre(null, 2));
        assertThrows(IllegalArgumentException.class, () -> new Chambre("CH102", 0));
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }
}
