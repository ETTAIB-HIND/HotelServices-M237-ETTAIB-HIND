package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import ma.est.hotelservices.modele.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NotificationServiceTest {
    private NotificationService service;

    @BeforeEach
    void preparer() {
        service = new NotificationService();
    }

    @Test
    @DisplayName("Un nouveau service ne contient aucune notification")
    void nouveauServiceDoitEtreVide() {
        assertTrue(service.getNotifications().isEmpty());
    }

    @Test
    @DisplayName("simuler() enregistre une notification avec le bon destinataire et message")
    void simulerDoitEnregistrerUneNotification() {
        service.simuler("C01", "Confirmation R01");

        List<Notification> notifications = service.getNotifications();

        assertEquals(1, notifications.size());
        assertAll("contenu de la notification",
                () -> assertEquals("C01", notifications.get(0).getDestinataire()),
                () -> assertEquals("Confirmation R01", notifications.get(0).getMessage()));
    }

    @Test
    @DisplayName("La liste retournee par getNotifications() est non modifiable")
    void listeDeNotificationsDoitEtreNonModifiable() {
        service.simuler("C01", "Confirmation R01");

        assertThrows(UnsupportedOperationException.class,
                () -> service.getNotifications().clear());
        assertEquals(1, service.getNotifications().size());
    }
}
