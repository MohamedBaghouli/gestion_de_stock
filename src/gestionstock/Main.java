package gestionstock;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Main extends Application {
    private GestionStock stock;
    private final ObservableList<Produit> produitsAffiches = FXCollections.observableArrayList();
    private final TableView<Produit> tableProduits = new TableView<>();

    private TextField idField;
    private TextField nomField;
    private TextField prixField;
    private TextField quantiteField;
    private ComboBox<Categorie> categorieBox;
    private TextField detailField;
    private Label detailLabel;
    private TextField rechercheField;
    private Label statutLabel;
    private Label totalLabel;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");

        root.setTop(creerEntete(stage));
        root.setLeft(creerFormulaire());
        root.setCenter(creerTableau());
        root.setBottom(creerBarreStatut());

        Scene scene = new Scene(root, 1060, 650);
        chargerStyle(scene);

        stage.setMinWidth(940);
        stage.setMinHeight(560);
        stage.setTitle("Gestion de stock");
        stage.getIcons().add(creerIconeApplication());
        stage.setScene(scene);
        stage.show();

        initialiserStock();
        actualiserListe();
    }

    private VBox creerEntete(Stage stage) {
        Label titre = new Label("Gestion de stock");
        titre.getStyleClass().add("title");

        Label sousTitre = new Label("Ajouter, rechercher et gerer les produits du stock");
        sousTitre.getStyleClass().add("subtitle");

        totalLabel = new Label("0 produit");
        totalLabel.getStyleClass().add("pill");

        Button afficherButton = new Button("Afficher produits");
        Button quitterButton = new Button("Quitter");

        afficherButton.getStyleClass().add("secondary-button");
        quitterButton.getStyleClass().add("ghost-button");

        afficherButton.setOnAction(event -> actualiserListe());
        quitterButton.setOnAction(event -> stage.close());

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        HBox ligneTitre = new HBox(12, new VBox(2, titre, sousTitre), espace, totalLabel);
        ligneTitre.setAlignment(Pos.CENTER_LEFT);

        HBox menu = new HBox(10, afficherButton, quitterButton);
        menu.setAlignment(Pos.CENTER_LEFT);

        VBox entete = new VBox(16, ligneTitre, menu);
        entete.getStyleClass().add("header");
        return entete;
    }

    private VBox creerFormulaire() {
        Label titreFormulaire = new Label("Nouveau produit");
        titreFormulaire.getStyleClass().add("section-title");

        idField = creerChamp("ex: 1");
        nomField = creerChamp("ex: Lait");
        prixField = creerChamp("ex: 2.5");
        quantiteField = creerChamp("ex: 20");
        categorieBox = new ComboBox<>(FXCollections.observableArrayList(Categorie.values()));
        detailField = creerChamp("ex: 2026-05-01");
        detailLabel = new Label("Date expiration");

        categorieBox.setValue(Categorie.ALIMENTAIRE);
        categorieBox.setMaxWidth(Double.MAX_VALUE);
        categorieBox.getStyleClass().add("input");
        categorieBox.setOnAction(event -> mettreAJourDetailCategorie());

        GridPane formulaire = new GridPane();
        formulaire.setHgap(12);
        formulaire.setVgap(10);
        formulaire.add(creerLabelChamp("ID"), 0, 0);
        formulaire.add(idField, 1, 0);
        formulaire.add(creerLabelChamp("Nom"), 0, 1);
        formulaire.add(nomField, 1, 1);
        formulaire.add(creerLabelChamp("Prix"), 0, 2);
        formulaire.add(prixField, 1, 2);
        formulaire.add(creerLabelChamp("Quantite"), 0, 3);
        formulaire.add(quantiteField, 1, 3);
        formulaire.add(creerLabelChamp("Categorie"), 0, 4);
        formulaire.add(categorieBox, 1, 4);
        formulaire.add(detailLabel, 0, 5);
        formulaire.add(detailField, 1, 5);

        Button ajouterButton = new Button("Ajouter produit");
        Button viderButton = new Button("Vider");
        ajouterButton.getStyleClass().add("primary-button");
        viderButton.getStyleClass().add("ghost-button");
        ajouterButton.setMaxWidth(Double.MAX_VALUE);
        viderButton.setMaxWidth(Double.MAX_VALUE);
        ajouterButton.setOnAction(event -> ajouterProduit());
        viderButton.setOnAction(event -> viderFormulaire());

        HBox actions = new HBox(10, ajouterButton, viderButton);
        actions.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(ajouterButton, Priority.ALWAYS);
        HBox.setHgrow(viderButton, Priority.ALWAYS);

        VBox panneau = new VBox(16, titreFormulaire, formulaire, actions);
        panneau.getStyleClass().add("side-panel");
        panneau.setPrefWidth(360);
        return panneau;
    }

    private VBox creerTableau() {
        Label titreTableau = new Label("Produits en stock");
        titreTableau.getStyleClass().add("section-title");

        rechercheField = creerChamp("Entrer ID pour rechercher ou supprimer");
        Button rechercherButton = new Button("Rechercher");
        Button supprimerButton = new Button("Supprimer");
        Button reinitialiserButton = new Button("Reinitialiser");
        rechercherButton.getStyleClass().add("secondary-button");
        supprimerButton.getStyleClass().add("danger-button");
        reinitialiserButton.getStyleClass().add("ghost-button");
        rechercherButton.setOnAction(event -> rechercherProduit());
        supprimerButton.setOnAction(event -> supprimerProduit());
        reinitialiserButton.setOnAction(event -> reinitialiserRecherche());

        HBox recherche = new HBox(10, rechercheField, rechercherButton, supprimerButton, reinitialiserButton);
        recherche.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(rechercheField, Priority.ALWAYS);

        configurerTableau();
        tableProduits.setItems(produitsAffiches);
        tableProduits.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tableProduits.getStyleClass().add("products-table");
        VBox.setVgrow(tableProduits, Priority.ALWAYS);

        VBox panneau = new VBox(14, titreTableau, recherche, tableProduits);
        panneau.getStyleClass().add("content-panel");
        return panneau;
    }

    private HBox creerBarreStatut() {
        statutLabel = new Label("Pret.");
        statutLabel.getStyleClass().add("status-text");

        HBox barre = new HBox(statutLabel);
        barre.getStyleClass().add("status-bar");
        barre.setAlignment(Pos.CENTER_LEFT);
        return barre;
    }

    private void configurerTableau() {
        TableColumn<Produit, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));

        TableColumn<Produit, String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getNom()));

        TableColumn<Produit, Number> prixCol = new TableColumn<>("Prix");
        prixCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getPrix()));

        TableColumn<Produit, Number> quantiteCol = new TableColumn<>("Quantite");
        quantiteCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getQuantite()));

        TableColumn<Produit, String> categorieCol = new TableColumn<>("Categorie");
        categorieCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getCategorie().name()));

        TableColumn<Produit, String> detailCol = new TableColumn<>("Detail");
        detailCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(getDetailProduit(data.getValue())));

        List<TableColumn<Produit, ?>> colonnes = List.of(idCol, nomCol, prixCol, quantiteCol, categorieCol, detailCol);
        tableProduits.getColumns().setAll(colonnes);
        tableProduits.getSelectionModel().selectedItemProperty().addListener((obs, ancien, produit) -> {
            if (produit != null) {
                rechercheField.setText(String.valueOf(produit.getId()));
            }
        });
    }

    private void initialiserStock() {
        try {
            stock = new StockMysql();
            changerStatut("Connecte a MySQL.");
        } catch (IllegalStateException e) {
            stock = new Stock();
            afficherErreurBase(new IllegalStateException(
                    "Connexion MySQL impossible. L'application continue temporairement en memoire.",
                    e
            ));
        }
    }

    private String getDetailProduit(Produit produit) {
        if (produit instanceof ProduitAlimentaire) {
            return "Expiration: " + ((ProduitAlimentaire) produit).getDateExpiration();
        }
        if (produit instanceof ProduitElectronique) {
            return "Garantie: " + ((ProduitElectronique) produit).getGarantie() + " mois";
        }
        if (produit instanceof ProduitVetement) {
            return "Taille: " + ((ProduitVetement) produit).getTaille();
        }
        return "";
    }

    private TextField creerChamp(String prompt) {
        TextField champ = new TextField();
        champ.setPromptText(prompt);
        champ.getStyleClass().add("input");
        champ.setMaxWidth(Double.MAX_VALUE);
        return champ;
    }

    private Label creerLabelChamp(String texte) {
        Label label = new Label(texte);
        label.getStyleClass().add("field-label");
        return label;
    }

    private void mettreAJourDetailCategorie() {
        Categorie categorie = categorieBox.getValue();

        if (categorie == Categorie.ALIMENTAIRE) {
            detailLabel.setText("Date expiration");
            detailField.setPromptText("ex: 2026-05-01");
        } else if (categorie == Categorie.ELECTRONIQUE) {
            detailLabel.setText("Garantie (mois)");
            detailField.setPromptText("ex: 12");
        } else {
            detailLabel.setText("Taille");
            detailField.setPromptText("ex: M");
        }
    }

    private void ajouterProduit() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String nom = nomField.getText().trim();
            double prix = Double.parseDouble(prixField.getText().trim());
            int quantite = Integer.parseInt(quantiteField.getText().trim());
            Categorie categorie = categorieBox.getValue();

            if (nom.isEmpty()) {
                afficherMessage(Alert.AlertType.ERROR, "Le nom est obligatoire.");
                return;
            }

            if (stock.rechercherProduit(id) != null) {
                afficherMessage(Alert.AlertType.ERROR, "Un produit avec cet ID existe deja.");
                return;
            }

            Produit p;
            if (categorie == Categorie.ALIMENTAIRE) {
                p = new ProduitAlimentaire(id, nom, prix, quantite, detailField.getText().trim());
            } else if (categorie == Categorie.ELECTRONIQUE) {
                int garantie = Integer.parseInt(detailField.getText().trim());
                p = new ProduitElectronique(id, nom, prix, quantite, garantie);
            } else {
                p = new ProduitVetement(id, nom, prix, quantite, detailField.getText().trim());
            }

            stock.ajouterProduit(p);
            viderFormulaire();
            actualiserListe();
            changerStatut("Produit ajoute avec succes.");
        } catch (NumberFormatException e) {
            afficherMessage(Alert.AlertType.ERROR, "ID, prix, quantite et garantie doivent etre numeriques.");
        } catch (IllegalStateException e) {
            afficherErreurBase(e);
        }
    }

    private void supprimerProduit() {
        try {
            int id = lireIdAction();
            boolean supprime = stock.supprimerProduit(id);
            actualiserListe();

            if (supprime) {
                changerStatut("Produit supprime.");
            } else {
                afficherMessage(Alert.AlertType.WARNING, "Produit introuvable.");
            }
        } catch (NumberFormatException e) {
            afficherMessage(Alert.AlertType.ERROR, "Entrez un ID valide.");
        } catch (IllegalStateException e) {
            afficherErreurBase(e);
        }
    }

    private void rechercherProduit() {
        try {
            int id = lireIdAction();
            Produit produit = stock.rechercherProduit(id);

            if (produit == null) {
                afficherMessage(Alert.AlertType.WARNING, "Produit introuvable.");
                return;
            }

            produitsAffiches.setAll(produit);
            tableProduits.getSelectionModel().select(produit);
            tableProduits.scrollTo(produit);
            changerStatut("Produit trouve: " + produit.getNom());
        } catch (NumberFormatException e) {
            afficherMessage(Alert.AlertType.ERROR, "Entrez un ID valide.");
        } catch (IllegalStateException e) {
            afficherErreurBase(e);
        }
    }

    private void reinitialiserRecherche() {
        rechercheField.clear();
        tableProduits.getSelectionModel().clearSelection();
        actualiserListe();
        changerStatut("Recherche reinitialisee.");
    }

    private int lireIdAction() {
        String idTexte = rechercheField.getText().trim();
        if (idTexte.isEmpty()) {
            idTexte = idField.getText().trim();
        }
        return Integer.parseInt(idTexte);
    }

    private void actualiserListe() {
        try {
            produitsAffiches.setAll(stock.afficherProduits());
            int total = produitsAffiches.size();
            totalLabel.setText(total + (total > 1 ? " produits" : " produit"));
            changerStatut("Liste des produits.");
        } catch (IllegalStateException e) {
            afficherErreurBase(e);
        }
    }

    private void viderFormulaire() {
        idField.clear();
        nomField.clear();
        prixField.clear();
        quantiteField.clear();
        detailField.clear();
        categorieBox.setValue(Categorie.ALIMENTAIRE);
        mettreAJourDetailCategorie();
        changerStatut("Formulaire vide.");
    }

    private void changerStatut(String message) {
        if (statutLabel != null) {
            statutLabel.setText(message);
        }
    }

    private void afficherMessage(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setTitle("Gestion de stock");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        changerStatut(message);
    }

    private void afficherErreurBase(IllegalStateException e) {
        String message = e.getMessage();
        if (e.getCause() != null) {
            message += "\n\nDetail: " + e.getCause().getMessage();
        }
        afficherMessage(Alert.AlertType.ERROR, message);
    }

    private void chargerStyle(Scene scene) {
        Path style = Path.of("src", "gestionstock", "style.css");
        if (Files.exists(style)) {
            scene.getStylesheets().add(style.toUri().toString());
        }
    }

    private Image creerIconeApplication() {
        int taille = 32;
        WritableImage image = new WritableImage(taille, taille);
        var pixels = image.getPixelWriter();

        Color fond = Color.web("#2563eb");
        Color fondClair = Color.web("#38bdf8");
        Color caisse = Color.web("#f8fafc");
        Color contour = Color.web("#1e3a8a");
        Color bande = Color.web("#facc15");

        for (int y = 0; y < taille; y++) {
            for (int x = 0; x < taille; x++) {
                pixels.setColor(x, y, fond);
            }
        }

        for (int y = 4; y < 28; y++) {
            for (int x = 4; x < 28; x++) {
                if ((x + y) % 6 == 0) {
                    pixels.setColor(x, y, fondClair);
                }
            }
        }

        remplirRectangle(pixels, 7, 10, 25, 24, caisse);
        dessinerContour(pixels, 7, 10, 25, 24, contour);
        remplirRectangle(pixels, 15, 10, 17, 24, bande);
        remplirRectangle(pixels, 10, 7, 22, 12, caisse);
        dessinerContour(pixels, 10, 7, 22, 12, contour);

        return image;
    }

    private void remplirRectangle(javafx.scene.image.PixelWriter pixels, int x1, int y1, int x2, int y2, Color couleur) {
        for (int y = y1; y <= y2; y++) {
            for (int x = x1; x <= x2; x++) {
                pixels.setColor(x, y, couleur);
            }
        }
    }

    private void dessinerContour(javafx.scene.image.PixelWriter pixels, int x1, int y1, int x2, int y2, Color couleur) {
        for (int x = x1; x <= x2; x++) {
            pixels.setColor(x, y1, couleur);
            pixels.setColor(x, y2, couleur);
        }
        for (int y = y1; y <= y2; y++) {
            pixels.setColor(x1, y, couleur);
            pixels.setColor(x2, y, couleur);
        }
    }
}
