package gestionstock;

public class ProduitAlimentaire extends Produit {
    private String dateExpiration;

    public ProduitAlimentaire(int id, String nom, double prix, String dateExpiration) {
        this(id, nom, prix, 0, dateExpiration);
    }

    public ProduitAlimentaire(int id, String nom, double prix, int quantite, String dateExpiration) {
        super(id, nom, prix, quantite, Categorie.ALIMENTAIRE);
        this.dateExpiration = dateExpiration;
    }

    public String getDateExpiration() {
        return dateExpiration;
    }

    @Override
    public String toString() {
        return super.toString() + ", Expiration: " + dateExpiration;
    }
}
