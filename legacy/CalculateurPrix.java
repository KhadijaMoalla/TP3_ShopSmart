
public class CalculateurPrix {

    // Méthode commune : une seule formule pour toutes les catégories
    public TotalCommande calculer(
            int quantite,
            double prixUnitaire,
            int seuilRemise,
            double tauxRemise,
            double tauxTVA) {

        // 1. Calcul du total HT initial
        double totalHT = quantite * prixUnitaire;

        // 2. Calcul de la remise
        double remise = 0;

        if (quantite >= seuilRemise) {
            remise = totalHT * tauxRemise;
        }

        // 3. Application de la remise
        double apresRemise = totalHT - remise;

        // 4. Calcul de la TVA
        double tva = apresRemise * tauxTVA;

        // 5. Calcul du total TTC
        double totalTTC = apresRemise + tva;

        return new TotalCommande(totalHT, totalTTC);
    }

    // Choisir les paramètres selon la catégorie
    public TotalCommande calculerPourCategorie(
            int quantite,
            double prixUnitaire,
            String categorie) {

        switch (categorie) {

            case "ELECTRONIQUE":
                return calculer(
                        quantite, prixUnitaire,
                        3, 0.05, 0.20);

            case "VETEMENT":
                return calculer(
                        quantite, prixUnitaire,
                        2, 0.10, 0.20);

            case "ALIMENTAIRE":
                return calculer(
                        quantite, prixUnitaire,
                        5, 0.02, 0.055);

            default:
                throw new IllegalArgumentException(
                        "Catégorie inconnue : " + categorie);
        }
    }
}
