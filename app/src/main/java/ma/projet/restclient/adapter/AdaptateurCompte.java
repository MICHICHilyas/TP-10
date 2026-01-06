/**
 * Adaptateur pour l'affichage des comptes bancaires dans un RecyclerView
 * Gère les interactions utilisateur pour la modification et suppression
 * 
 * @author Ilyas MICHICH
 * @version 1.0.0
 */
package ma.projet.restclient.adapter;

import ma.projet.R;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ma.projet.restclient.entities.CompteBancaire;

/**
 * Adaptateur personnalisé pour afficher la liste des comptes bancaires
 * @author Ilyas MICHICH
 */
public class AdaptateurCompte extends RecyclerView.Adapter<AdaptateurCompte.VueElementCompte> {
    
    /**
     * Interface d'écoute pour les actions de suppression
     */
    public interface EcouteurSuppressionCompte {
        void surClicSuppression(CompteBancaire compteBancaire);
        void surClicModification(CompteBancaire compteBancaire);
    }
    
    /**
     * Interface d'écoute pour les actions de modification
     */
    public interface EcouteurModificationCompte {
        void surClicModification(CompteBancaire compteBancaire);
    }

    /** Liste des comptes bancaires à afficher */
    private List<CompteBancaire> listeComptes;
    /** Écouteur pour les événements de suppression */
    private EcouteurSuppressionCompte ecouteurSuppression;
    /** Écouteur pour les événements de modification */
    private EcouteurModificationCompte ecouteurModification;

    /**
     * Constructeur de l'adaptateur
     * @param ecouteurSuppression Écouteur pour les suppressions
     * @param ecouteurModification Écouteur pour les modifications
     */
    public AdaptateurCompte(EcouteurSuppressionCompte ecouteurSuppression, EcouteurModificationCompte ecouteurModification) {
        this.listeComptes = new ArrayList<>();
        this.ecouteurSuppression = ecouteurSuppression;
        this.ecouteurModification = ecouteurModification;
    }

    @NonNull
    @Override
    public VueElementCompte onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_compte, parent, false);
        return new VueElementCompte(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull VueElementCompte holder, int position) {
        CompteBancaire compteBancaire = listeComptes.get(position);
        holder.afficherDonnees(compteBancaire);
    }

    @Override
    public int getItemCount() {
        return listeComptes.size();
    }

    /**
     * Met à jour les données de l'adaptateur avec une nouvelle liste
     * @param nouveauxComptes Nouvelle liste de comptes
     */
    public void mettreAJourDonnees(List<CompteBancaire> nouveauxComptes) {
        this.listeComptes.clear();
        this.listeComptes.addAll(nouveauxComptes);
        notifyDataSetChanged();
    }

    /**
     * ViewHolder pour un élément de compte bancaire
     * @author Ilyas MICHICH
     */
    class VueElementCompte extends RecyclerView.ViewHolder {
        private TextView texteIdentifiant, texteMontant, texteCategorie, texteDateOuverture;
        private View boutonSupprimer, boutonModifier;

        public VueElementCompte(@NonNull View itemView) {
            super(itemView);
            texteIdentifiant = itemView.findViewById(R.id.tvId);
            texteMontant = itemView.findViewById(R.id.tvSolde);
            texteCategorie = itemView.findViewById(R.id.tvType);
            texteDateOuverture = itemView.findViewById(R.id.tvDate);
            boutonSupprimer = itemView.findViewById(R.id.btnDelete);
            boutonModifier = itemView.findViewById(R.id.btnEdit);
        }

        /**
         * Affiche les données d'un compte dans les vues
         * @param compteBancaire Compte à afficher
         */
        public void afficherDonnees(CompteBancaire compteBancaire) {
            texteIdentifiant.setText("N°: " + compteBancaire.getId());
            texteMontant.setText(String.format("Montant: %.2f DH", compteBancaire.getSolde()));
            texteCategorie.setText("Catégorie: " + compteBancaire.getType());
            texteDateOuverture.setText("Ouvert le: " + compteBancaire.getDateCreation());

            boutonSupprimer.setOnClickListener(v -> {
                if (ecouteurSuppression != null) ecouteurSuppression.surClicSuppression(compteBancaire);
            });
            boutonModifier.setOnClickListener(v -> {
                if (ecouteurModification != null) ecouteurModification.surClicModification(compteBancaire);
            });
        }
    }
}