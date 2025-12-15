package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import logik.Inventory;
import model.*;
import exception.*;

public class InventoryController {

    @FXML
    private TableView<ItemTableData> itemTable;

    @FXML
    private TableColumn<ItemTableData, String> typeColumn;

    @FXML
    private TableColumn<ItemTableData, String> rarityColumn;

    @FXML
    private TableColumn<ItemTableData, String> nameColumn;

    @FXML
    private TableColumn<ItemTableData, Double> weightColumn;

    @FXML
    private TableColumn<ItemTableData, String> extraColumn;

    @FXML
    private Label slotsLabel;

    @FXML
    private Label weightLabel;

    @FXML
    private Label levelLabel;

    @FXML
    private ProgressBar weightProgressBar;

    @FXML
    private Button removeButton;

    private Inventory inventory;
    private ObservableList<ItemTableData> tableData;

    @FXML
    public void initialize() {
        // Initialize table columns
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        rarityColumn.setCellValueFactory(new PropertyValueFactory<>("rarity"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        weightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        extraColumn.setCellValueFactory(new PropertyValueFactory<>("extra"));

        // Initialize observable list
        tableData = FXCollections.observableArrayList();
        itemTable.setItems(tableData);

        // Disable remove button initially
        removeButton.setDisable(true);

        // Enable remove button when item is selected
        itemTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    removeButton.setDisable(newSelection == null);
                }
        );
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
        refreshDisplay();
    }

    public void refreshDisplay() {
        if (inventory == null) return;

        // Clear and repopulate table
        tableData.clear();
        for (Item item : inventory.getItems()) {
            tableData.add(new ItemTableData(item));
        }

        // Update labels
        Player player = inventory.getPlayer();
        levelLabel.setText("Level: " + player.getLevel());
        slotsLabel.setText("Slots: " + inventory.getUsedSlots() + " / " + player.getMaxInventorySlots());

        double currentWeight = inventory.getCurrentWeight();
        double maxWeight = inventory.getMaxWeight();
        weightLabel.setText(String.format("Weight: %.1f / %.1f kg", currentWeight, maxWeight));

        // Update progress bar
        weightProgressBar.setProgress(currentWeight / maxWeight);

        // Change progress bar color based on weight
        if (currentWeight / maxWeight > 0.9) {
            weightProgressBar.setStyle("-fx-accent: red;");
        } else if (currentWeight / maxWeight > 0.7) {
            weightProgressBar.setStyle("-fx-accent: orange;");
        } else {
            weightProgressBar.setStyle("-fx-accent: green;");
        }
    }

    @FXML
    private void handleRemoveItem() {
        int selectedIndex = itemTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            try {
                inventory.removeItem(selectedIndex);
                refreshDisplay();
            } catch (InvalidItemException e) {
                showError("Error", e.getMessage());
            }
        }
    }

    @FXML
    private void handleLevelUp() {
        if (inventory != null) {
            inventory.getPlayer().levelUp();
            refreshDisplay();
        }
    }

    @FXML
    private void handleClearInventory() {
        if (inventory != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Clear Inventory");
            alert.setHeaderText("Are you sure?");
            alert.setContentText("This will remove all items from your inventory.");

            if (alert.showAndWait().get() == ButtonType.OK) {
                inventory.clear();
                refreshDisplay();
            }
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Inner class to represent table data
    public static class ItemTableData {
        private String type;
        private String rarity;
        private String name;
        private double weight;
        private String extra;

        public ItemTableData(Item item) {
            this.type = item.getType();
            this.rarity = item.getItemRarity().toString();
            this.name = item.getItemName();
            this.weight = item.getWeight();

            // Set extra info based on item type
            if (item instanceof Consumable) {
                Consumable cons = (Consumable) item;
                this.extra = "Quantity: " + cons.getQuantity();
            } else {
                this.extra = "-";
            }
        }

        public String getType() { return type; }
        public String getRarity() { return rarity; }
        public String getName() { return name; }
        public double getWeight() { return weight; }
        public String getExtra() { return extra; }
    }
}