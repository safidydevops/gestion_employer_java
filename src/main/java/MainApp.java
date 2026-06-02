import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    private final PersonnelDAO dao = new PersonnelDAO();

    // Une ObservableList permet à JavaFX de mettre à jour le tableau visuel automatiquement dès que les données changent
    private final ObservableList<Personnel> listePersonnel = FXCollections.observableArrayList();
    private final TableView<Personnel> table = new TableView<>();

    // Champs de saisie
    private final TextField txtNom = new TextField();
    private final TextField txtPrenom = new TextField();
    private final TextField txtPoste = new TextField();
    private final TextField txtSalaire = new TextField();

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Gestion du Personnel - JPA / Hibernate & Oracle");

        // --- 1. CONFIGURATION DU FORMULAIRE (À GAUCHE) ---
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(15));
        grid.setVgap(10);
        grid.setHgap(10);

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(txtNom, 1, 0);
        grid.add(new Label("Prénom:"), 0, 1);
        grid.add(txtPrenom, 1, 1);
        grid.add(new Label("Poste:"), 0, 2);
        grid.add(txtPoste, 1, 2);
        grid.add(new Label("Salaire:"), 0, 3);
        grid.add(txtSalaire, 1, 3);

        Button btnAjouter = new Button("Ajouter");
        Button btnModifier = new Button("Modifier");
        Button btnSupprimer = new Button("Supprimer");
        HBox hbBoutons = new HBox(10, btnAjouter, btnModifier, btnSupprimer);
        grid.add(hbBoutons, 0, 4, 2, 1);

        // --- 2. CONFIGURATION DES COLONNES DU TABLEAU (AU CENTRE) ---
        TableColumn<Personnel, Long> colId = new TableColumn<>("ID");
        // "id" doit correspondre exactement au nom de la variable dans votre classe Personnel.java
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Personnel, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));

        TableColumn<Personnel, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));

        TableColumn<Personnel, String> colPoste = new TableColumn<>("Poste");
        colPoste.setCellValueFactory(new PropertyValueFactory<>("poste"));

        TableColumn<Personnel, Double> colSalaire = new TableColumn<>("Salaire");
        colSalaire.setCellValueFactory(new PropertyValueFactory<>("salaire"));

        table.getColumns().addAll(colId, colNom, colPrenom, colPoste, colSalaire);

        // On lie l'ObservableList au tableau
        table.setItems(listePersonnel);

        // Charger les données de la base Oracle dès l'ouverture
        rafraichirTableau();

        // --- 3. COMPORTEMENT DES BOUTONS (LOGIQUE CRUD) ---

        // Action AJOUTER
        btnAjouter.setOnAction(e -> {
            Personnel p = new Personnel(
                    txtNom.getText(),
                    txtPrenom.getText(),
                    txtPoste.getText(),
                    Double.parseDouble(txtSalaire.getText())
            );
            dao.create(p); // Sauvegarde via Hibernate
            rafraichirTableau(); // Recharge le tableau
            viderFormulaire();
        });

        // Action SELECTION d'une ligne (Remplit le formulaire quand on clique sur un employé dans le tableau)
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                txtNom.setText(newSelection.getNom());
                txtPrenom.setText(newSelection.getPrenom());
                txtPoste.setText(newSelection.getPoste());
                txtSalaire.setText(String.valueOf(newSelection.getSalaire()));
            }
        });

        // Action MODIFIER
        btnModifier.setOnAction(e -> {
            Personnel selection = table.getSelectionModel().getSelectedItem();
            if (selection != null) {
                selection.setNom(txtNom.getText());
                selection.setPrenom(txtPrenom.getText());
                selection.setPoste(txtPoste.getText());
                selection.setSalaire(Double.parseDouble(txtSalaire.getText()));

                dao.update(selection); // Mise à jour Hibernate
                rafraichirTableau();
                viderFormulaire();
            }
        });

        // Action SUPPRIMER
        btnSupprimer.setOnAction(e -> {
            Personnel selection = table.getSelectionModel().getSelectedItem();
            if (selection != null) {
                dao.delete(selection.getId()); // Suppression Hibernate
                rafraichirTableau();
                viderFormulaire();
            }
        });

        // --- 4. DISPOSITION GLOBALE ---
        BorderPane root = new BorderPane();
        root.setLeft(grid);
        root.setCenter(table);

        Scene scene = new Scene(root, 850, 450);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Fonction pour charger/recharger les données depuis Oracle
    private void rafraichirTableau() {
        listePersonnel.clear();
        listePersonnel.addAll(dao.readAll());
    }

    // Nettoyer les champs de texte
    private void viderFormulaire() {
        txtNom.clear();
        txtPrenom.clear();
        txtPoste.clear();
        txtSalaire.clear();
        table.getSelectionModel().clearSelection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}