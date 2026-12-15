package ma.est.hotelservices.modele;

import java.time.LocalDate;

/** Une réservation conservée uniquement en mémoire. */
public class Reservation {
    private final String id;
    private final String idClient;
    private final String numeroChambre;
    private final LocalDate arrivee;
    private final LocalDate depart;
    private StatutReservation statut;

    /** Construit un objet Reservation. */
    public Reservation(String id, String idClient, String numeroChambre,
                       LocalDate arrivee, LocalDate depart) {
        this.id = id;
        this.idClient = idClient;
        this.numeroChambre = numeroChambre;
        this.arrivee = arrivee;
        this.depart = depart;
        this.statut = StatutReservation.CONFIRMEE;
    }

    /** Retourne la valeur de la propriété id. */
    public String getId() {
        return id;
    }

    /** Retourne la valeur de la propriété idClient. */
    public String getIdClient() {
        return idClient;
    }

    /** Retourne la valeur de la propriété numeroChambre. */
    public String getNumeroChambre() {
        return numeroChambre;
    }

    /** Retourne la valeur de la propriété arrivee. */
    public LocalDate getArrivee() {
        return arrivee;
    }

    /** Retourne la valeur de la propriété depart. */
    public LocalDate getDepart() {
        return depart;
    }

    /** Retourne la valeur de la propriété statut. */
    public StatutReservation getStatut() {
        return statut;
    }

    /** Annule la réservation. */
    public void annuler() {
        this.statut = StatutReservation.ANNULEE;
    }

    /** Indique si la réservation appartient au client. */
    public boolean appartientA(String idClient) {
        return this.idClient.equals(idClient);
    }

    /** Les intervalles utilisés sont de la forme [arrivée, départ[. */
    public boolean chevauche(Demande demande) {
        return arrivee.isBefore(demande.getDepart())
                && demande.getArrivee().isBefore(depart);
    }

    /** Indique si la réservation bloque la demande. */
    public boolean estEnConflit(Chambre chambre, Demande demande) {
        if (statut == StatutReservation.ANNULEE) {
            return false;
        }
        if (!numeroChambre.equals(chambre.getNumero())) {
            return false;
        }
        return chevauche(demande);
    }
}
