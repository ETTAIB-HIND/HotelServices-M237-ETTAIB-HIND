package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Recherche les chambres qui satisfont une demande. */
public class RechercheService {
    private static final Logger LOGGER = Logger.getLogger(RechercheService.class.getName());

    /** Retourne les chambres disponibles pour la demande. */
    public List<Chambre> rechercher(List<Chambre> chambres, Demande demande,
                                    List<Reservation> reservations,
                                    DisponibiliteService disponibiliteService) {
        List<Chambre> resultat = new ArrayList<>();
        // Une entrée invalide ne sollicite pas le service de disponibilité.
        if (!entreesValides(chambres, demande, disponibiliteService)) {
            return resultat;
        }
        for (Chambre chambre : chambres) {
            if (disponibiliteService.disponible(chambre, demande, reservations)) {
                resultat.add(chambre);
            }
        }
        return resultat;
    }

    private boolean entreesValides(List<Chambre> chambres, Demande demande,
                                   DisponibiliteService disponibiliteService) {
        return chambres != null && disponibiliteService != null
                && demande != null && demande.datesValides();
    }

    /** Convertit un texte en capacité, ou retourne 0 si invalide. */
    public int convertirCapacite(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            LOGGER.warning("Capacité invalide : une valeur entière est attendue.");
            return 0;
        }
    }
}
