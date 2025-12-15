package controller;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import controller.InventoryController;
import logik.Inventory;
import model.*;
import exception.*;

public class InventoryApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/UI.fxml"));
            Parent root = loader.load();

            // Create test inventory with player
            Player player = new Player();
            Inventory inventory = new Inventory(player);

            // Add some test items
            addTestItems(inventory);

            // Get controller and set inventory
            InventoryController controller = loader.getController();
            controller.setInventory(inventory);

            // Setup scene and stage
            Scene scene = new Scene(root);
            primaryStage.setTitle("RPG Inventory Manager");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addTestItems(Inventory inventory) {
        try {
            // Add weapons with different rarities
            inventory.addWeapon(WeaponType.SWORD, ItemRarity.RARE);
            inventory.addWeapon(WeaponType.BOW, ItemRarity.COMMON);
            inventory.addWeapon(WeaponType.DAGGER, ItemRarity.EPIC);

            // Add armor
            inventory.addArmor(ArmorType.HELMET, ItemRarity.COMMON);
            inventory.addArmor(ArmorType.CHESTPLATE, ItemRarity.RARE);
            inventory.addArmor(ArmorType.BOOTS, ItemRarity.COMMON);

            // Add consumables
            inventory.addConsumable(ConsumableType.POTION, "Health Potion", 5, ItemRarity.COMMON);
            inventory.addConsumable(ConsumableType.FOOD, "Bread", 10, ItemRarity.COMMON);
            inventory.addConsumable(ConsumableType.POTION, "Mana Potion", 3, ItemRarity.COMMON);

        } catch (InventoryFullException | WeightLimitException e) {
            System.err.println("Error adding test items: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}