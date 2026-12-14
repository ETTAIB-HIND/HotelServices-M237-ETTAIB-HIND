package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Couverture des branches de la condition composee
 * {@code arrivee != null && depart != null && arrivee.isBefore(depart)}.
 */
class DemandeTest {

    @Test
    @DisplayName("Cas 1 : arrivee == null -> dates invalides")
    void arriveeNulleDoitEtreInvalide() {
        Demande demande = new Demande(null, LocalDate.of(2027, 6, 10), 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas 2 : depart == null -> dates invalides")
    void departNulDoitEtreInvalide() {
        Demande demande = new Demande(LocalDate.of(2027, 6, 8), null, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas 3 : arrivee == depart (0 nuit) -> invalide, isBefore est strict")
    void arriveeEgaleAuDepartDoitEtreInvalide() {
        Demande demande = demande(10, 10, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas 4 : arrivee > depart (dates inversees) -> invalide")
    void datesInverseesDoiventEtreInvalides() {
        Demande demande = demande(12, 10, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas nominal : arrivee < depart -> valide")
    void arriveeAvantDepartDoitEtreValide() {
        Demande demande = demande(8, 10, 2);

        assertTrue(demande.datesValides());
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }
}
