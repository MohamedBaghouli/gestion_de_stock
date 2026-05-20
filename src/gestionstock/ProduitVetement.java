package gestionstock;

public class ProduitVetement extends Produit {
    private String taille;

    public ProduitVetement(int id, String nom, double prix, int quantite, String taille) {
        super(id, nom, prix, quantite, Categorie.VETEMENT);
        this.taille = taille;
    }

    public String getTaille() {
        return taille;
    }

    @Override
    public String toString() {
        return super.toString() + ", Taille: " + taille;
    }
}
