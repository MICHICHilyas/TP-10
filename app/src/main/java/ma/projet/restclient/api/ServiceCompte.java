/**
 * Interface de service pour les opérations REST sur les comptes bancaires
 * Définit les endpoints de l'API avec Retrofit
 * 
 * @author Ilyas MICHICH
 * @version 1.0.0
 */
package ma.projet.restclient.api;

import java.util.List;

import ma.projet.restclient.entities.*;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Service Retrofit pour la gestion des comptes bancaires
 * @author Ilyas MICHICH
 */
public interface ServiceCompte {
    
    /**
     * Récupère la liste de tous les comptes au format JSON
     * @return Appel contenant la liste des comptes
     */
    @GET("banque/comptes")
    @Headers("Accept: application/json")
    Call<List<CompteBancaire>> obtenirTousComptesJson();

    /**
     * Récupère la liste de tous les comptes au format XML
     * @return Appel contenant la liste des comptes encapsulée
     */
    @GET("banque/comptes")
    @Headers("Accept: application/xml")
    Call<ListeComptes> obtenirTousComptesXml();

    /**
     * Récupère un compte par son identifiant
     * @param identifiant Identifiant du compte recherché
     * @return Appel contenant le compte trouvé
     */
    @GET("banque/comptes/{id}")
    Call<CompteBancaire> obtenirCompteParId(@Path("id") Long identifiant);

    /**
     * Crée un nouveau compte bancaire
     * @param compteBancaire Compte à créer
     * @return Appel contenant le compte créé
     */
    @POST("banque/comptes")
    Call<CompteBancaire> ajouterCompte(@Body CompteBancaire compteBancaire);

    /**
     * Met à jour un compte existant
     * @param identifiant Identifiant du compte à modifier
     * @param compteBancaire Nouvelles données du compte
     * @return Appel contenant le compte modifié
     */
    @PUT("banque/comptes/{id}")
    Call<CompteBancaire> mettreAJourCompte(@Path("id") Long identifiant, @Body CompteBancaire compteBancaire);

    /**
     * Supprime un compte bancaire
     * @param identifiant Identifiant du compte à supprimer
     * @return Appel vide confirmant la suppression
     */
    @DELETE("banque/comptes/{id}")
    Call<Void> supprimerCompte(@Path("id") Long identifiant);
}