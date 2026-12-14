package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DisponibiliteServiceTest {
    private DisponibiliteService service;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        service = new DisponibiliteService();
        chambre = new Chambre("CH101", 2);
    }

    @Test
    void chambreNulleDoitEtreRefusee() {
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(null, demande, List.of()));
    }

    @Test
    void demandeNulleDoitEtreRefusee() {
        assertFalse(service.disponible(chambre, null, List.of()));
    }

    @Test
    void listeVideDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);

        assertTrue(service.disponible(chambre, demande, List.of()));
    }

    @Test
    void departEtArriveeLeMemeJourNeDoiventPasEntrerEnConflit() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(10, 12, 2);

        assertTrue(service.disponible(chambre, demande, List.of(reservation)));
    }

    @Test
    void deuxNuitsCommunesDoiventProvoquerUnRefus() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(chambre, demande, List.of(reservation)));
    }

    // ---- Ajouts TP2 : capacite (valeurs limites 0, -1, 3 pour une capacite de 2)

    @DisplayName("Capacite invalide (<= 0 ou > capacite de la chambre) refusee")
    @ParameterizedTest(name = "{0} personne(s) -> false")
    @ValueSource(ints = {0, -1, 3})
    void capaciteInvalideDoitEtreRefusee(int nbPersonnes) {
        Demande demande = demande(8, 12, nbPersonnes);

        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    @DisplayName("Capacite valide (1 et 2 = capacite max) acceptee")
    @ParameterizedTest(name = "{0} personne(s) -> true")
    @ValueSource(ints = {1, 2})
    void capaciteValideDoitEtreAcceptee(int nbPersonnes) {
        Demande demande = demande(8, 12, nbPersonnes);

        assertTrue(service.disponible(chambre, demande, List.of()));
    }

    // ---- Ajouts TP2 : dates invalides

    @DisplayName("Dates invalides (arrivee == depart ou arrivee > depart) refusees")
    @ParameterizedTest(name = "arrivee={0}, depart={1} -> false")
    @CsvSource({"10, 10", "12, 10"})
    void datesInvalidesDoiventEtreRefusees(int jourArrivee, int jourDepart) {
        Demande demande = demande(jourArrivee, jourDepart, 2);

        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    @Test
    void arriveeNulleDoitEtreRefusee() {
        Demande demande = new Demande(null, LocalDate.of(2027, 6, 10), 2);

        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    @Test
    void departNulDoitEtreRefuse() {
        Demande demande = new Demande(LocalDate.of(2027, 6, 8), null, 2);

        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    // ---- Ajouts TP2 : bornes face a une reservation existante R01 (5 -> 10 juin)

    @DisplayName("Bornes du sejour face a R01 (5 -> 10 juin)")
    @ParameterizedTest(name = "sejour {0} -> {1} : disponible = {2}")
    @CsvSource({
        "2, 5, true",
        "10, 12, true",
        "8, 12, false",
        "4, 11, false"
    })
    void bornesDeSejourFaceAUneReservationExistante(int jourArrivee,
            int jourDepart, boolean attendu) {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(jourArrivee, jourDepart, 2);

        boolean resultat = service.disponible(chambre, demande,
                List.of(reservation));

        if (attendu) {
            assertTrue(resultat);
        } else {
            assertFalse(resultat);
        }
    }

    // ---- Ajout TP2 : reservations == null

    @Test
    void listeDeReservationsNulleDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);

        assertTrue(service.disponible(chambre, demande, null));
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }

    private Reservation reservation(int jourArrivee, int jourDepart) {
        return new Reservation("R01", "C01", "CH101",
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart));
    }
}
