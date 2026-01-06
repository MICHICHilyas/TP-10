/**
 * Application Android de gestion des comptes bancaires
 * Client REST utilisant Retrofit pour la communication avec l'API
 * 
 * @author Ilyas MICHICH
 * @version 1.0.0
 */
package ma.projet;

import static android.content.ContentValues.TAG;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import ma.projet.restclient.adapter.*;
import ma.projet.restclient.entities.*;
import ma.projet.restclient.repository.*;
import ma.projet.restclient.api.*;
import ma.projet.restclient.config.*;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activité principale de l'application bancaire Android
 * Gère l'affichage, l'ajout, la modification et la suppression des comptes
 * @author Ilyas MICHICH
 */
public class MainActivity extends AppCompatActivity implements AdaptateurCompte.EcouteurSuppressionCompte, AdaptateurCompte.EcouteurModificationCompte {
    /** Vue de liste recyclable pour afficher les comptes */
    private RecyclerView vueListeComptes;
    /** Adaptateur pour la gestion des éléments de la liste */
    private AdaptateurCompte adaptateurListe;
    /** Groupe de boutons radio pour sélectionner le format (JSON/XML) */
    private RadioGroup groupeSelectionFormat;
    /** Bouton flottant pour ajouter un nouveau compte */
    private FloatingActionButton boutonAjouterCompte;

    /**
     * Méthode appelée à la création de l'activité
     * @param etatSauvegarde État sauvegardé de l'activité
     */
    @Override
    protected void onCreate(Bundle etatSauvegarde) {
        super.onCreate(etatSauvegarde);
        setContentView(R.layout.activity_main);

        initialiserVues();
        configurerListeRecyclable();
        configurerSelectionFormat();
        configurerBoutonAjout();

        chargerDonnees("JSON");
    }

    /**
     * Initialise les références aux vues de l'interface
     */
    private void initialiserVues() {
        vueListeComptes = findViewById(R.id.recyclerView);
        groupeSelectionFormat = findViewById(R.id.formatGroup);
        boutonAjouterCompte = findViewById(R.id.fabAdd);
    }

    /**
     * Configure le RecyclerView avec son gestionnaire de disposition
     */
    private void configurerListeRecyclable() {
        vueListeComptes.setLayoutManager(new LinearLayoutManager(this));
        adaptateurListe = new AdaptateurCompte(this, this);
        vueListeComptes.setAdapter(adaptateurListe);
    }

    /**
     * Configure l'écouteur pour le changement de format de données
     */
    private void configurerSelectionFormat() {
        groupeSelectionFormat.setOnCheckedChangeListener((groupe, idSelectionne) -> {
            String formatChoisi = idSelectionne == R.id.radioJson ? "JSON" : "XML";
            chargerDonnees(formatChoisi);
        });
    }

    /**
     * Configure le bouton flottant d'ajout de compte
     */
    private void configurerBoutonAjout() {
        boutonAjouterCompte.setOnClickListener(v -> afficherDialogueAjoutCompte());
    }

    /**
     * Affiche la boîte de dialogue pour créer un nouveau compte
     */
    private void afficherDialogueAjoutCompte() {
        AlertDialog.Builder constructeur = new AlertDialog.Builder(MainActivity.this);
        View vueDialogue = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);

        EditText champMontant = vueDialogue.findViewById(R.id.etSolde);
        RadioGroup groupeTypeCompte = vueDialogue.findViewById(R.id.typeGroup);

        constructeur.setView(vueDialogue)
                .setTitle("Créer un nouveau compte bancaire")
                .setPositiveButton("Valider", (dialogue, bouton) -> {
                    String montantSaisi = champMontant.getText().toString();
                    String typeSelectionne = groupeTypeCompte.getCheckedRadioButtonId() == R.id.radioCourant
                            ? "COURANT" : "EPARGNE";

                    String dateFormatee = obtenirDateFormatee();
                    CompteBancaire nouveauCompte = new CompteBancaire(null, Double.parseDouble(montantSaisi), typeSelectionne, dateFormatee);
                    enregistrerCompte(nouveauCompte);
                })
                .setNegativeButton("Annuler", null);

        AlertDialog dialogue = constructeur.create();
        dialogue.show();
    }

    /**
     * Retourne la date actuelle au format yyyy-MM-dd
     * @return Date formatée en chaîne de caractères
     */
    private String obtenirDateFormatee() {
        Calendar calendrier = Calendar.getInstance();
        SimpleDateFormat formateur = new SimpleDateFormat("yyyy-MM-dd");
        return formateur.format(calendrier.getTime());
    }

    /**
     * Enregistre un nouveau compte via l'API REST
     * @param compteBancaire Compte à enregistrer
     */
    private void enregistrerCompte(CompteBancaire compteBancaire) {
        DepotCompte depotCompte = new DepotCompte("JSON");
        depotCompte.ajouterCompte(compteBancaire, new Callback<CompteBancaire>() {
            @Override
            public void onResponse(Call<CompteBancaire> appel, Response<CompteBancaire> reponse) {
                if (reponse.isSuccessful()) {
                    afficherNotification("Compte bancaire créé avec succès !");
                    chargerDonnees("JSON");
                }
            }

            @Override
            public void onFailure(Call<CompteBancaire> appel, Throwable erreur) {
                afficherNotification("Échec de la création du compte");
            }
        });
    }

    /**
     * Charge les comptes depuis le serveur selon le format spécifié
     * @param formatDonnees Format de données (JSON ou XML)
     */
    private void chargerDonnees(String formatDonnees) {
    if ("XML".equalsIgnoreCase(formatDonnees)) {
        ServiceCompte service = ClientRetrofit.obtenirClient("XML").create(ServiceCompte.class);
        service.obtenirTousComptesXml().enqueue(new Callback<ListeComptes>() {
            @Override
            public void onResponse(Call<ListeComptes> appel, Response<ListeComptes> reponse) {
                if (reponse.isSuccessful() && reponse.body() != null) {
                    List<CompteBancaire> listeComptes = reponse.body().getComptes();
                    runOnUiThread(() -> {
                        adaptateurListe.mettreAJourDonnees(listeComptes);
                        if (listeComptes == null || listeComptes.isEmpty()) afficherNotification("Aucun compte bancaire trouvé");
                    });
                } else {
                    try {
                        String messageErreur = reponse.errorBody() != null ? reponse.errorBody().string() : "vide";
                        Log.e(TAG, "Erreur API code=" + reponse.code() + " corps=" + messageErreur);
                    } catch (Exception e) {
                        Log.e(TAG, "Erreur lecture corps erreur", e);
                    }
                    afficherNotification("Erreur serveur: " + reponse.code());
                }
            }

            @Override
            public void onFailure(Call<ListeComptes> appel, Throwable erreur) {
                Log.e(TAG, "Échec connexion réseau", erreur);
                afficherNotification("Erreur réseau: " + (erreur.getMessage() != null ? erreur.getMessage() : "connexion impossible"));
            }
        });
    } else {
        /* Chemin JSON existant utilisant le dépôt - Ilyas MICHICH */
        DepotCompte depotCompte = new DepotCompte(formatDonnees);
        depotCompte.obtenirTousComptes(new Callback<List<CompteBancaire>>() {
            @Override
            public void onResponse(Call<List<CompteBancaire>> appel, Response<List<CompteBancaire>> reponse) {
                if (reponse.isSuccessful() && reponse.body() != null) {
                    List<CompteBancaire> listeComptes = reponse.body();
                    runOnUiThread(() -> adaptateurListe.mettreAJourDonnees(listeComptes));
                }
            }

            @Override
            public void onFailure(Call<List<CompteBancaire>> appel, Throwable erreur) {
                afficherNotification("Erreur: " + erreur.getMessage());
            }
        });
    }
}
    /**
     * Gère le clic sur le bouton de modification d'un compte
     * @param compteBancaire Compte à modifier
     */
    @Override
    public void surClicModification(CompteBancaire compteBancaire) {
        afficherDialogueModificationCompte(compteBancaire);
    }

    /**
     * Affiche la boîte de dialogue de modification d'un compte
     * @param compteBancaire Compte à modifier
     */
    private void afficherDialogueModificationCompte(CompteBancaire compteBancaire) {
        AlertDialog.Builder constructeur = new AlertDialog.Builder(MainActivity.this);
        View vueDialogue = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);

        EditText champMontant = vueDialogue.findViewById(R.id.etSolde);
        RadioGroup groupeTypeCompte = vueDialogue.findViewById(R.id.typeGroup);
        champMontant.setText(String.valueOf(compteBancaire.getSolde()));
        if (compteBancaire.getType().equalsIgnoreCase("COURANT")) {
            groupeTypeCompte.check(R.id.radioCourant);
        } else if (compteBancaire.getType().equalsIgnoreCase("EPARGNE")) {
            groupeTypeCompte.check(R.id.radioEpargne);
        }

        constructeur.setView(vueDialogue)
                .setTitle("Modifier le compte bancaire")
                .setPositiveButton("Enregistrer", (dialogue, bouton) -> {
                    String montantSaisi = champMontant.getText().toString();
                    String typeSelectionne = groupeTypeCompte.getCheckedRadioButtonId() == R.id.radioCourant
                            ? "COURANT" : "EPARGNE";
                    compteBancaire.setSolde(Double.parseDouble(montantSaisi));
                    compteBancaire.setType(typeSelectionne);
                    modifierCompte(compteBancaire);
                })
                .setNegativeButton("Annuler", null);

        AlertDialog dialogue = constructeur.create();
        dialogue.show();
    }

    /**
     * Met à jour un compte existant via l'API REST
     * @param compteBancaire Compte avec les nouvelles données
     */
    private void modifierCompte(CompteBancaire compteBancaire) {
        DepotCompte depotCompte = new DepotCompte("JSON");
        depotCompte.mettreAJourCompte(compteBancaire.getId(), compteBancaire, new Callback<CompteBancaire>() {
            @Override
            public void onResponse(Call<CompteBancaire> appel, Response<CompteBancaire> reponse) {
                if (reponse.isSuccessful()) {
                    afficherNotification("Compte modifié avec succès !");
                    chargerDonnees("JSON");
                }
            }

            @Override
            public void onFailure(Call<CompteBancaire> appel, Throwable erreur) {
                afficherNotification("Échec de la modification du compte");
            }
        });
    }

    /**
     * Gère le clic sur le bouton de suppression d'un compte
     * @param compteBancaire Compte à supprimer
     */
    @Override
    public void surClicSuppression(CompteBancaire compteBancaire) {
        afficherDialogueConfirmationSuppression(compteBancaire);
    }

    /**
     * Affiche la boîte de dialogue de confirmation de suppression
     * @param compteBancaire Compte à supprimer
     */
    private void afficherDialogueConfirmationSuppression(CompteBancaire compteBancaire) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation de suppression")
                .setMessage("Êtes-vous sûr de vouloir supprimer ce compte bancaire ?")
                .setPositiveButton("Confirmer", (dialogue, bouton) -> supprimerCompte(compteBancaire))
                .setNegativeButton("Annuler", null)
                .show();
    }

    /**
     * Supprime un compte via l'API REST
     * @param compteBancaire Compte à supprimer
     */
    private void supprimerCompte(CompteBancaire compteBancaire) {
        DepotCompte depotCompte = new DepotCompte("JSON");
        depotCompte.supprimerCompte(compteBancaire.getId(), new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> appel, Response<Void> reponse) {
                if (reponse.isSuccessful()) {
                    afficherNotification("Compte supprimé avec succès !");
                    chargerDonnees("JSON");
                }
            }

            @Override
            public void onFailure(Call<Void> appel, Throwable erreur) {
                afficherNotification("Échec de la suppression du compte");
            }
        });
    }

    /**
     * Affiche une notification Toast à l'utilisateur
     * @param message Message à afficher
     */
    private void afficherNotification(final String message) {
        runOnUiThread(() -> Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show());
    }
}