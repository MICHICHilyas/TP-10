/**
 * Client Retrofit pour la configuration des appels HTTP
 * Gère les convertisseurs JSON et XML pour l'API REST
 * 
 * @author Ilyas MICHICH
 * @version 1.0.0
 */
package ma.projet.restclient.config;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.simplexml.SimpleXmlConverterFactory;

/**
 * Singleton pour la création et gestion du client Retrofit
 * @author Ilyas MICHICH
 */
public class ClientRetrofit {
    /** Instance unique du client Retrofit */
    private static Retrofit instanceRetrofit = null;
    /** Format de données actuellement configuré */
    private static String formatActuel = null;
    /** URL de base de l'API bancaire */
    private static final String URL_BASE_API = "http://192.168.1.107:8082/";

    /**
     * Obtient ou crée une instance Retrofit avec le convertisseur approprié
     * @param typeConvertisseur Type de conversion souhaité (JSON ou XML)
     * @return Instance Retrofit configurée
     */
    public static Retrofit obtenirClient(String typeConvertisseur) {
        /* Vérifier si l'instance existante peut être réutilisée */
        if (instanceRetrofit == null || !typeConvertisseur.equals(formatActuel)) {
            formatActuel = typeConvertisseur;
            Retrofit.Builder constructeur = new Retrofit.Builder()
                    .baseUrl(URL_BASE_API);

            /* Ajouter le convertisseur selon le format demandé */
            if ("JSON".equals(typeConvertisseur)) {
                constructeur.addConverterFactory(GsonConverterFactory.create());
            } else if ("XML".equals(typeConvertisseur)) {
                constructeur.addConverterFactory(SimpleXmlConverterFactory.createNonStrict());
            }

            instanceRetrofit = constructeur.build();
        }
        return instanceRetrofit;
    }
}