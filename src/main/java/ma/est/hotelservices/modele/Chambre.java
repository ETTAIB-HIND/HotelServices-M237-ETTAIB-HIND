package ma.est.hotelservices.modele;

/** Une chambre identifiée par son numéro et sa capacité. */
public class Chambre {
    private final String numero;
    private final int capacite;

    /** Construit un objet Chambre. */
    public Chambre(String numero, int capacite) {
        if (numero == null || capacite <= 0) {
            throw new IllegalArgumentException("Numéro obligatoire et capacité positive.");
        }
        this.numero = numero;
        this.capacite = capacite;
    }

    /** Retourne la valeur de la propriété numero. */
    public String getNumero() {
        return numero;
    }

    /** Retourne la valeur de la propriété capacite. */
    public int getCapacite() {
        return capacite;
    }
}
