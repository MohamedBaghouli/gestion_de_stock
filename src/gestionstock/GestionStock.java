package gestionstock;
import gestionstock.Produit;
import java.util.List;

public interface GestionStock {

    void ajouterProduit(Produit p);

    boolean supprimerProduit(int id);

    Produit rechercherProduit(int id);

    List<Produit> afficherProduits();
}