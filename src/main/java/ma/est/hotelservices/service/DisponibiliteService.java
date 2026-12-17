package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    /** Indique si la chambre peut accepter la demande. */
    public boolean disponible(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {
        if (!demandeAcceptable(chambre, demande)) {
            return false;
        }
        return reservations == null || reservations.stream()
                .noneMatch(reservation -> reservation.estEnConflit(chambre, demande));
    }

    private boolean demandeAcceptable(Chambre chambre, Demande demande) {
        return chambre != null && demande != null && demande.datesValides()
                && demande.getNombrePersonnes() > 0
                && demande.getNombrePersonnes() <= chambre.getCapacite();
    }
}
