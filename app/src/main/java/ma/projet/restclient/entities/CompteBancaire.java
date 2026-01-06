/**
 * Entité représentant un compte bancaire
 * Compatible avec la sérialisation XML et JSON
 * 
 * @author Ilyas MICHICH
 * @version 1.0.0
 */
package ma.projet.restclient.entities;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;
import javax.xml.bind.annotation.XmlElement;

/**
 * Modèle de données pour un compte bancaire
 * @author Ilyas MICHICH
 */
@Root(name = "item", strict = false)
public class CompteBancaire {
    /** Identifiant unique du compte */
    @Element(name = "id")
    private Long identifiant;

    /** Montant disponible sur le compte */
    @Element(name = "solde")
    private double montant;

    /** Catégorie du compte (COURANT ou EPARGNE) */
    @Element(name = "type")
    private String categorie;

    /** Date d'ouverture du compte */
    @Element(name = "dateCreation")
    private String dateOuverture;

    /**
     * Constructeur par défaut requis pour la désérialisation
     */
    public CompteBancaire() {}

    /**
     * Constructeur avec tous les paramètres
     * @param identifiant Identifiant du compte
     * @param montant Solde initial
     * @param categorie Type de compte
     * @param dateOuverture Date de création
     */
    public CompteBancaire(Long identifiant, double montant, String categorie, String dateOuverture) {
        this.identifiant = identifiant;
        this.montant = montant;
        this.categorie = categorie;
        this.dateOuverture = dateOuverture;
    }

    /* Mutateurs - Ilyas MICHICH */
    public void setId(Long identifiant) {
        this.identifiant = identifiant;
    }

    public void setSolde(double montant) {
        this.montant = montant;
    }

    public void setType(String categorie) {
        this.categorie = categorie;
    }

    public void setDateCreation(String dateOuverture) {
        this.dateOuverture = dateOuverture;
    }

    /* Accesseurs - Ilyas MICHICH */
    @XmlElement(name = "id")
    public Long getId() { return identifiant; }

    @XmlElement(name = "solde")
    public double getSolde() { return montant; }

    @XmlElement(name = "type")
    public String getType() { return categorie; }

    @XmlElement(name = "dateCreation")
    public String getDateCreation() { return dateOuverture; }

    /**
     * Représentation textuelle du compte pour le débogage
     * @return Chaîne décrivant le compte
     */
    @Override
    public String toString() {
        return "CompteBancaire{" +
                "identifiant=" + identifiant +
                ", montant=" + montant +
                ", categorie='" + categorie + '\'' +
                ", dateOuverture='" + dateOuverture + '\'' +
                '}';
    }
}