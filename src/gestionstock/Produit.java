package gestionstock;

public class Produit {
    protected int id;
    protected String nom;
    protected double prix;
    protected int quantite;
    protected Categorie categorie;

    public Produit(int id, String nom, double prix) {
        this(id, nom, prix, 0, null);
    }

    public Produit(int id, String nom, double prix, int quantite, Categorie categorie) {
        this.id = id;
        this.nom = nom;
        this.prix = prix;
        this.quantite = quantite;
        this.categorie = categorie;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public double getPrix() {
        return prix;
    }

    public int getQuantite() {
        return quantite;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public String toString() {
        String categorieTexte = categorie == null ? "Non definie" : categorie.name();
        return "ID: " + id + ", Nom: " + nom + ", Prix: " + prix
                + ", Quantite: " + quantite + ", Categorie: " + categorieTexte;
    }
}
