
import java.sql.SQLException;
import java.util.Map;
import java.util.HashMap;

public class GestionnaireCommandeShopSmart {

    public void traiterCommande(String client, String produit, String categorie,
            int quantite, double prixUnitaire,
            String modePaiement) throws SQLException {

        // 1. Calcul du prix
        CalculateurPrix calculateur = new CalculateurPrix();

        TotalCommande resultat = calculateur.calculerPourCategorie(
                quantite, prixUnitaire, categorie);

        double totalHT = resultat.getTotalHT();
        double totalTTC = resultat.getTotalTTC();

        // 2. Traitement du paiement
        Map<String, ModePaiement> modesPaiement = new HashMap<>();

        modesPaiement.put("CB", new PaiementCB());
        modesPaiement.put("PAYPAL", new PaiementPayPal());
        modesPaiement.put("VIREMENT", new PaiementVirement());

        ModePaiement paiement = modesPaiement.get(modePaiement);

        if (paiement == null) {
            throw new IllegalArgumentException(
                    "Mode de paiement inconnu : " + modePaiement);
        }

        paiement.payer(totalTTC);

        // 3. Enregistrement dans MySQL
        CommandeRepository repository = new CommandeRepository();

        repository.enregistrerCommande(
                client, produit, categorie, quantite,
                prixUnitaire, modePaiement, totalHT, totalTTC);

        // 4. Affichage de la facture
        FactureService factureService = new FactureService();

        factureService.afficherFacture(
                client, produit, categorie, quantite,
                totalHT, totalTTC);

        // 5. Notification par email
        NotificationService notificationService = new NotificationService();

        notificationService.envoyerConfirmation(
                client, produit, totalTTC);

        // 6. Journalisation
        JournalService journalService = new JournalService();

        journalService.enregistrerLog(
                client, produit, modePaiement);
    }

    public static void main(String[] args) throws SQLException {

        GestionnaireCommandeShopSmart gestionnaire = new GestionnaireCommandeShopSmart();

        gestionnaire.traiterCommande(
                "Amina", "Casque Bluetooth",
                "ELECTRONIQUE", 3, 40.0, "CB");

        gestionnaire.traiterCommande(
                "Karim", "T-shirt ShopSmart",
                "VETEMENT", 2, 15.0, "PAYPAL");

        gestionnaire.traiterCommande(
                "Sofia", "Panier de fruits",
                "ALIMENTAIRE", 6, 8.0, "VIREMENT");
    }
}
