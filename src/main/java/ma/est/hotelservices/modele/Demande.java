package ma.est.hotelservices.modele;

import java.time.LocalDate;

/** Les informations d'une demande de séjour. */
public class Demande {
    private final LocalDate arrivee;
    private final LocalDate depart;
    private final int nombrePersonnes;

    /** Construit un objet Demande. */
    public Demande(LocalDate arrivee, LocalDate depart, int nombrePersonnes) {
        this.arrivee = arrivee;
        this.depart = depart;
        this.nombrePersonnes = nombrePersonnes;
    }

    /** Retourne la valeur de la propriété arrivee. */
    public LocalDate getArrivee() {
        return arrivee;
    }

    /** Retourne la valeur de la propriété depart. */
    public LocalDate getDepart() {
        return depart;
    }

    /** Retourne la valeur de la propriété nombrePersonnes. */
    public int getNombrePersonnes() {
        return nombrePersonnes;
    }

    /** Une arrivée doit être strictement antérieure au départ. */
    public boolean datesValides() {
        return arrivee != null && depart != null && arrivee.isBefore(depart);
    }
}
