package ma.est.hotelservices.modele;

/** Une notification simulée, sans envoi vers un service externe. */
public class Notification {
    private final String destinataire;
    private final String message;

    /** Construit un objet Notification. */
    public Notification(String destinataire, String message) {
        this.destinataire = destinataire;
        this.message = message;
    }

    /** Retourne la valeur de la propriété destinataire. */
    public String getDestinataire() {
        return destinataire;
    }

    /** Retourne la valeur de la propriété message. */
    public String getMessage() {
        return message;
    }
}
