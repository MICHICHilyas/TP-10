/**
 * Conteneur pour une liste de comptes bancaires (format XML)
 * Utilisé pour la désérialisation des réponses XML de l'API
 * 
 * @author Ilyas MICHICH
 * @version 1.0.0
 */
package ma.projet.restclient.entities;

import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;
import java.util.List;

/**
 * Encapsulation d'une liste de comptes pour le format XML
 * @author Ilyas MICHICH
 */
@Root(name = "List", strict = false)
public class ListeComptes {
    /** Liste des comptes bancaires */
    @ElementList(inline = true, entry = "item")
    private List<CompteBancaire> listeComptesBancaires;

    /**
     * Récupère la liste des comptes
     * @return Liste des comptes bancaires
     */
    public List<CompteBancaire> getComptes() {
        return listeComptesBancaires;
    }

    /**
     * Définit la liste des comptes
     * @param listeComptesBancaires Nouvelle liste de comptes
     */
    public void setComptes(List<CompteBancaire> listeComptesBancaires) {
        this.listeComptesBancaires = listeComptesBancaires;
    }
}
