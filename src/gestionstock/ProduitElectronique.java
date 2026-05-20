package gestionstock;

public class ProduitElectronique extends Produit {
    private int garantie;

    public ProduitElectronique(int id, String nom, double prix, int garantie) {
        this(id, nom, prix, 0, garantie);
    }

    public ProduitElectronique(int id, String nom, double prix, int quantite, int garantie) {
        super(id, nom, prix, quantite, Categorie.ELECTRONIQUE);
        this.garantie = garantie;
    }

    public int getGarantie() {
        return garantie;
    }

    @Override
    public String toString() {
        return super.toString() + ", Garantie: " + garantie + " mois";
    }
}
