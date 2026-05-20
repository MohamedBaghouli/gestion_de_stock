package gestionstock;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StockMysql implements GestionStock {
    public StockMysql() {
        creerTableSiNecessaire();
    }

    @Override
    public void ajouterProduit(Produit p) {
        String sql = """
                INSERT INTO produits (id, nom, prix, quantite, categorie, detail)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = creerConnexion();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, p.getId());
            statement.setString(2, p.getNom());
            statement.setDouble(3, p.getPrix());
            statement.setInt(4, p.getQuantite());
            statement.setString(5, p.getCategorie().name());
            statement.setString(6, getDetailProduit(p));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible d'ajouter le produit dans MySQL.", e);
        }
    }

    @Override
    public boolean supprimerProduit(int id) {
        String sql = "DELETE FROM produits WHERE id = ?";

        try (Connection connection = creerConnexion();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible de supprimer le produit dans MySQL.", e);
        }
    }

    @Override
    public Produit rechercherProduit(int id) {
        String sql = "SELECT id, nom, prix, quantite, categorie, detail FROM produits WHERE id = ?";

        try (Connection connection = creerConnexion();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return creerProduit(resultSet);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible de rechercher le produit dans MySQL.", e);
        }
    }

    @Override
    public List<Produit> afficherProduits() {
        String sql = "SELECT id, nom, prix, quantite, categorie, detail FROM produits ORDER BY id";
        List<Produit> produits = new ArrayList<>();

        try (Connection connection = creerConnexion();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                produits.add(creerProduit(resultSet));
            }
            return produits;
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible de charger les produits depuis MySQL.", e);
        }
    }

    private void creerTableSiNecessaire() {
        String sql = """
                CREATE TABLE IF NOT EXISTS produits (
                    id INT PRIMARY KEY,
                    nom VARCHAR(100) NOT NULL,
                    prix DOUBLE NOT NULL,
                    quantite INT NOT NULL,
                    categorie VARCHAR(30) NOT NULL,
                    detail VARCHAR(100)
                )
                """;

        try (Connection connection = creerConnexion();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible de creer la table produits dans MySQL.", e);
        }
    }

    private Connection creerConnexion() throws SQLException {
        return DriverManager.getConnection(DbConfig.URL, DbConfig.USER, DbConfig.PASSWORD);
    }

    private Produit creerProduit(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String nom = resultSet.getString("nom");
        double prix = resultSet.getDouble("prix");
        int quantite = resultSet.getInt("quantite");
        Categorie categorie = Categorie.valueOf(resultSet.getString("categorie"));
        String detail = resultSet.getString("detail");

        if (categorie == Categorie.ALIMENTAIRE) {
            return new ProduitAlimentaire(id, nom, prix, quantite, detail);
        }
        if (categorie == Categorie.ELECTRONIQUE) {
            return new ProduitElectronique(id, nom, prix, quantite, Integer.parseInt(detail));
        }
        return new ProduitVetement(id, nom, prix, quantite, detail);
    }

    private String getDetailProduit(Produit produit) {
        if (produit instanceof ProduitAlimentaire) {
            return ((ProduitAlimentaire) produit).getDateExpiration();
        }
        if (produit instanceof ProduitElectronique) {
            return String.valueOf(((ProduitElectronique) produit).getGarantie());
        }
        if (produit instanceof ProduitVetement) {
            return ((ProduitVetement) produit).getTaille();
        }
        return "";
    }
}
