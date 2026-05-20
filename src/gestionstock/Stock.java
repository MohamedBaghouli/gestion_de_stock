package gestionstock;
import java.util.ArrayList;
import java.util.List;

public class Stock implements GestionStock {

    //  Encapsulation
    private ArrayList<Produit> produits;

    // constructeur
    public Stock() {
        produits = new ArrayList<>();
    }

    //  ajouter
    @Override
    public void ajouterProduit(Produit p) {
        produits.add(p);
    }

    //  supprimer par ID
    @Override
    public boolean supprimerProduit(int id) {
        for (Produit p : produits) {
            if (p.getId() == id) {
                produits.remove(p);
                return true;
            }
        }
        return false;
    }

    //  rechercher
    @Override
    public Produit rechercherProduit(int id) {
        for (Produit p : produits) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    //  afficher
    @Override
    public List<Produit> afficherProduits() {
        return produits;
    }
}