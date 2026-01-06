/**
 * Dépôt pour la gestion des opérations sur les comptes bancaires
 * Encapsule les appels au service REST via Retrofit
 * 
 * @author Ilyas MICHICH
 * @version 1.0.0
 */
package ma.projet.restclient.repository;

import ma.projet.restclient.api.*;
import ma.projet.restclient.entities.*;
import ma.projet.restclient.config.*;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Couche d'accès aux données pour les comptes bancaires
 * @author Ilyas MICHICH
 */
public class DepotCompte {
    /** Service d'API pour les comptes */
    private ServiceCompte serviceCompte;
    /** Format de données utilisé (JSON ou XML) */
    private String formatDonnees;

    /**
     * Constructeur initialisant le service avec le convertisseur approprié
     * @param typeConvertisseur Type de format de données (JSON ou XML)
     */
    public DepotCompte(String typeConvertisseur) {
        serviceCompte = ClientRetrofit.obtenirClient(typeConvertisseur).create(ServiceCompte.class);
        this.formatDonnees = typeConvertisseur;
    }

    /**
     * Récupère tous les comptes bancaires
     * @param rappelResultat Callback pour recevoir la liste des comptes
     */
    public void obtenirTousComptes(Callback<List<CompteBancaire>> rappelResultat) {
        if ("JSON".equals(formatDonnees)) {
            Call<List<CompteBancaire>> appel = serviceCompte.obtenirTousComptesJson();
            appel.enqueue(rappelResultat);
        } else {
            Call<ListeComptes> appel = serviceCompte.obtenirTousComptesXml();
            appel.enqueue(new Callback<ListeComptes>() {
                @Override
                public void onResponse(Call<ListeComptes> appel, Response<ListeComptes> reponse) {
                    if (reponse.isSuccessful() && reponse.body() != null) {
                        /* Convertir ListeComptes en List<CompteBancaire> */
                        List<CompteBancaire> listeComptes = reponse.body().getComptes();
                        rappelResultat.onResponse(null, Response.success(listeComptes));
                    }
                }

                @Override
                public void onFailure(Call<ListeComptes> appel, Throwable erreur) {
                    /* Gestion des erreurs réseau - Ilyas MICHICH */
                }
            });
        }
    }

    /**
     * Récupère un compte par son identifiant
     * @param identifiant ID du compte recherché
     * @param rappelResultat Callback pour recevoir le compte
     */
    public void obtenirCompteParId(Long identifiant, Callback<CompteBancaire> rappelResultat) {
        Call<CompteBancaire> appel = serviceCompte.obtenirCompteParId(identifiant);
        appel.enqueue(rappelResultat);
    }

    /**
     * Crée un nouveau compte bancaire
     * @param compteBancaire Compte à créer
     * @param rappelResultat Callback pour recevoir le compte créé
     */
    public void ajouterCompte(CompteBancaire compteBancaire, Callback<CompteBancaire> rappelResultat) {
        Call<CompteBancaire> appel = serviceCompte.ajouterCompte(compteBancaire);
        appel.enqueue(rappelResultat);
    }

    /**
     * Met à jour un compte existant
     * @param identifiant ID du compte à modifier
     * @param compteBancaire Nouvelles données du compte
     * @param rappelResultat Callback pour recevoir le compte modifié
     */
    public void mettreAJourCompte(Long identifiant, CompteBancaire compteBancaire, Callback<CompteBancaire> rappelResultat) {
        Call<CompteBancaire> appel = serviceCompte.mettreAJourCompte(identifiant, compteBancaire);
        appel.enqueue(rappelResultat);
    }

    /**
     * Supprime un compte bancaire
     * @param identifiant ID du compte à supprimer
     * @param rappelResultat Callback pour confirmer la suppression
     */
    public void supprimerCompte(Long identifiant, Callback<Void> rappelResultat) {
        Call<Void> appel = serviceCompte.supprimerCompte(identifiant);
        appel.enqueue(rappelResultat);
    }
}