package lk.ijse.cakeshoppro.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;

import javafx.scene.layout.AnchorPane;
import lk.ijse.cakeshoppro.DTO.CustomerDTO;
import lk.ijse.cakeshoppro.DTO.ItemDTO;
import lk.ijse.cakeshoppro.Model.ItemModel;
import javafx.scene.input.KeyEvent;


import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ItemManageController implements Initializable {
    @FXML
    private AnchorPane Item;



    @FXML
    private TextField nameField;

    @FXML
    private TextField priceField;

    @FXML
    private TextField qtyField;

    @FXML
    private TableColumn<ItemDTO, Integer> ColumnId;

    @FXML
    private TableColumn<ItemDTO, String> ColumnName;

    @FXML
    private TableColumn<ItemDTO, Double> ColumnPrice;

    @FXML
    private TableColumn<ItemDTO, Integer> ColumnQty;
    @FXML
    private Label lblItemId;
    @FXML
    private TableView<ItemDTO> tblItem;

    @FXML
    private TextField searchField;


    private final ItemModel itemModel = new ItemModel();


    private final String ID_REGEX = "^[0-9]+$";
    private final String NAME_REGEX = "^[A-Za-z ]{3,}$";
    private final String PRICE_REGEX = "^[0-9]+(\\.[0-9]{1,2})?$";
    private final String QTY_REGEX = "^[0-9]+$";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        System.out.println("Item FXML is loaded!");

        ColumnId.setCellValueFactory(new PropertyValueFactory<>("itemId"));
        ColumnName.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        ColumnPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        ColumnQty.setCellValueFactory(new PropertyValueFactory<>("qty"));

    }

    @FXML
    void handleDeleteItem(ActionEvent event) {
        try {

            String id = lblItemId.getText();

            if(!id.matches(ID_REGEX)) {
                new Alert(Alert.AlertType.ERROR, "Invalid ID").show();
            } else {

                boolean result = itemModel.deleteItem(id);

                if(result) {
                    new Alert(Alert.AlertType.INFORMATION, "Item deleted successfully!").show();
                    cleanFields();
                    loadItemTable();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
                }

            }

        } catch(Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }


    }

    @FXML
    void handleSearchItem(KeyEvent event) {
        try {

            if (event.getCode() == KeyCode.ENTER) {

                String id = searchField.getText();

                if (!id.matches(ID_REGEX)) {
                    new Alert(Alert.AlertType.ERROR, "Invalid ID").show();
                } else {

                    ItemDTO itemDTO = itemModel.searchItem(id);

                    if (itemDTO != null) {
                        lblItemId.setText(String.valueOf(itemDTO.getItemId()));
                        nameField.setText(itemDTO.getItemName());
                        priceField.setText(String.valueOf(itemDTO.getPrice()));
                        qtyField.setText(String.valueOf(itemDTO.getQty()));
                    } else {
                        new Alert(Alert.AlertType.ERROR, "Item not found!").show();
                    }

                }

            }

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
    }


    @FXML
    void handleResetField(ActionEvent event) {
        cleanFields();

    }


    private void cleanFields() {
        try {
            lblItemId.setText(itemModel.getNextItemId());
        } catch (Exception e) {
            e.printStackTrace();
        }
        nameField.setText("");
        priceField.setText("");
        qtyField.setText("");
    }


    private void loadItemTable() {
        try {
            List<ItemDTO> itemList = this.itemModel.getItem();
            ObservableList<ItemDTO> obList = FXCollections.observableArrayList();

            for (ItemDTO itemDTO : itemList) {
                obList.add(itemDTO);
            }

            this.tblItem.setItems(obList);
            lblItemId.setText(itemModel.getNextItemId());


        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @FXML
    void handleUpdateItem(ActionEvent event) {
        try {

            String id = lblItemId.getText().trim();
            String name = nameField.getText().trim();
            String price = priceField.getText().trim();
            String qty = qtyField.getText().trim();


            if(!id.matches(ID_REGEX)) {
                new Alert(Alert.AlertType.ERROR, "Invalid item id").show();
            } else if(!name.matches(NAME_REGEX)) {
                new Alert(Alert.AlertType.ERROR, "Invalid item name").show();
            } else if(!price.matches(PRICE_REGEX)) {
                new Alert(Alert.AlertType.ERROR, "Invalid item price").show();
            } else if(!qty.matches(QTY_REGEX)) {
                new Alert(Alert.AlertType.ERROR, "Invalid item qty").show();

            } else {

                ItemDTO itemDTO = new ItemDTO(Integer.parseInt(id), name, Double.parseDouble(price), Integer.parseInt(qty));
                boolean result = itemModel.updateItem(itemDTO);

                if(result) {
                    new Alert(Alert.AlertType.INFORMATION, "Item updated successfully!").show();
                    cleanFields();
                    loadItemTable();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
                }

            }

        } catch(Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }

    }
    @FXML
    void goBack(ActionEvent event) throws IOException {
        Item.getChildren().clear();
        AnchorPane load = FXMLLoader.load(getClass().getResource("/view/DashboardPage.fxml"));
        Item.getChildren().add(load);

    }

    @FXML
    void saveItem(ActionEvent event) {

            String name = nameField.getText().trim();
            String price = priceField.getText().trim();
            String qty = qtyField.getText().trim();

            if(!name.matches(NAME_REGEX)) {
                new Alert(Alert.AlertType.ERROR, "Invalid item name").show();
                return;
            }
            if(!price.matches(PRICE_REGEX)) {
                new Alert(Alert.AlertType.ERROR, "Invalid price format").show();
                return;
            }
            if(!qty.matches(QTY_REGEX)) {
                new Alert(Alert.AlertType.ERROR, "Invalid quantity").show();
                return;
            }

            try {
                ItemDTO itemDTO = new ItemDTO(name, Double.parseDouble(price), Integer.parseInt(qty));

                boolean result = itemModel.saveItem(itemDTO);

                if(result) {
                    new Alert(Alert.AlertType.INFORMATION, "Item saved successfully!").show();
                    cleanFields();
                    loadItemTable();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Saving failed!").show();
                }

            } catch(Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Exception occurred!").show();
            }
        }



    }






