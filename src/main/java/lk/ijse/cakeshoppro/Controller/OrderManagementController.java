package lk.ijse.cakeshoppro.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import lk.ijse.cakeshoppro.DB.DBConnection;
import lk.ijse.cakeshoppro.DTO.PaymentDTO;
import lk.ijse.cakeshoppro.DTO.PlaceOrderDTO;
import lk.ijse.cakeshoppro.DTO.TM.OrderDetailTM;
import lk.ijse.cakeshoppro.Model.OrderDetailModel;
import lk.ijse.cakeshoppro.util.SendEmail;
import net.sf.jasperreports.engine.*;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class OrderManagementController implements Initializable {

    @FXML
    private Button ButtonPlaceOrder;
    @FXML
    private Button ButtonReset;
    @FXML
    private ComboBox<String> cmbCustomerId;
    @FXML
    private ComboBox<String> cmbItemId;
    @FXML
    private AnchorPane Order;

    @FXML
    private TableView<OrderDetailTM> tblCart;
    @FXML
    private TableColumn<OrderDetailTM, String> colItemId;
    @FXML
    private TableColumn<OrderDetailTM, String> colName;
    @FXML
    private TableColumn<OrderDetailTM, Double> colPrice;
    @FXML
    private TableColumn<OrderDetailTM, Integer> colQuantity;
    @FXML
    private TableColumn<OrderDetailTM, Double> colTotal;

    @FXML
    private Label lblCustomerName, lblItemName, lblTotalValue, lblItemPrice, lblItemQty, lblOrderId, orderDate;
    @FXML
    private ComboBox<String> paymentMethodCombo;
    @FXML
    private TextField txtAddToCartQty;

    OrderDetailModel orderDetailModel = new OrderDetailModel();
    private ObservableList<OrderDetailTM> cart = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colItemId.setCellValueFactory(new PropertyValueFactory<>("itemId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("qty"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        tblCart.setItems(cart);
        paymentMethodCombo.getItems().addAll("Cash", "Card");
        orderDate.setText(LocalDate.now().toString());

        tblCart.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && !tblCart.getSelectionModel().isEmpty()) {
                OrderDetailTM selectedItem = tblCart.getSelectionModel().getSelectedItem();
                cart.remove(selectedItem);
                calculateTotal();
            }
        });

        loadInitialData();
    }

    private void loadInitialData() {
        try {
            lblOrderId.setText(String.valueOf(orderDetailModel.generateOrderId()));
            loadCustomers();
            loadItems();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadItems() {
        cmbItemId.getItems().clear();
        cmbItemId.getItems().addAll(orderDetailModel.getItemIds());
    }

    private void loadCustomers() {
        cmbCustomerId.getItems().clear();
        cmbCustomerId.getItems().addAll(orderDetailModel.getCustomerIds());
    }

    @FXML
    void btnAddToCartOnAction(ActionEvent event) {
        String itemId = cmbItemId.getValue();
        String itemName = lblItemName.getText();

        if (itemId == null || txtAddToCartQty.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please fill all fields.").show();
            return;
        }

        try {
            int qty = Integer.parseInt(txtAddToCartQty.getText());
            double price = Double.parseDouble(lblItemPrice.getText());
            int stockQty = Integer.parseInt(lblItemQty.getText());

            if (qty <= 0 || qty > stockQty) {
                new Alert(Alert.AlertType.ERROR, "Invalid Quantity or Insufficient Stock.").show();
                return;
            }

            for (OrderDetailTM tm : cart) {
                if (tm.getItemId().equals(itemId)) {
                    int newQty = tm.getQty() + qty;
                    if (newQty > stockQty) {
                        new Alert(Alert.AlertType.ERROR, "Stock Exceeded!").show();
                        return;
                    }
                    tm.setQty(newQty);
                    tm.setTotal(newQty * price);
                    tblCart.refresh();
                    calculateTotal();
                    clearFields();
                    return;
                }
            }

            cart.add(new OrderDetailTM(itemId, itemName, qty, price, (qty * price)));
            calculateTotal();
            clearFields();

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Please enter a valid number.").show();
        }
    }

    private void calculateTotal() {
        double total = 0;
        for (OrderDetailTM tm : cart) {
            total += tm.getTotal();
        }
        lblTotalValue.setText(String.format("%.2f", total));
    }

    @FXML
    void btnPlaceOrder(ActionEvent event) {
        String customerIdStr = cmbCustomerId.getValue();
        String paymentMethod = paymentMethodCombo.getValue();

        if (customerIdStr == null || paymentMethod == null || cart.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please complete the order details.").show();
            return;
        }

        try {
            int orderId = Integer.parseInt(lblOrderId.getText().replaceAll("[^0-9]", ""));
            double finalTotalAmount = Double.parseDouble(lblTotalValue.getText());
            int paymentId = orderDetailModel.generateNextPaymentIdInt();

            PaymentDTO paymentDTO = new PaymentDTO(paymentId, orderId, lblCustomerName.getText(), Date.valueOf(orderDate.getText()), finalTotalAmount, paymentMethod);

            ArrayList<OrderDetailTM> itemsForEmail = new ArrayList<>(cart);
            PlaceOrderDTO pDto = new PlaceOrderDTO(orderId, customerIdStr, orderDate.getText(), finalTotalAmount, itemsForEmail, paymentDTO);

            if (orderDetailModel.placeOrderTransaction(pDto)) {
                new Alert(Alert.AlertType.CONFIRMATION, "Order Successful!").show();

                System.out.println("Printing Bill for ID: " + orderId);
                orderDetailModel.printBill(orderId);


                new Thread(() -> {
                    try {
                        Map<String, String> cus = orderDetailModel.getCustomerEmail(customerIdStr);
                        if (cus != null) {
                            SendEmail.sendEmail(itemsForEmail, cus);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();

                btnReset(null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void btnReset(ActionEvent event) {
        cart.clear();
        lblTotalValue.setText("0.00");
        lblCustomerName.setText("");
        cmbCustomerId.getSelectionModel().clearSelection();
        paymentMethodCombo.getSelectionModel().clearSelection();
        clearFields();
        loadInitialData();
    }

    @FXML
    void cmbCustomerOnAction(ActionEvent event) {
        String id = cmbCustomerId.getValue();
        if (id != null) lblCustomerName.setText(orderDetailModel.getCustomerName(id));
    }

    @FXML
    void cmbItemOnAction(ActionEvent event) {
        String id = cmbItemId.getValue();
        if (id != null) {
            HashMap<String, String> details = orderDetailModel.getItemDetails(id);
            if (details != null) {
                lblItemName.setText(details.get("itemName"));
                lblItemPrice.setText(details.get("price"));
                lblItemQty.setText(details.get("qty"));
            }
        }
    }

    @FXML
    void goBack(ActionEvent event) throws IOException {

        Order.getChildren().clear();
        AnchorPane load = FXMLLoader.load(getClass().getResource("/view/DashboardPage.fxml"));
        Order.getChildren().add(load);


    }


    private void clearFields() {
        cmbItemId.getSelectionModel().clearSelection();
        lblItemName.setText("");
        lblItemPrice.setText("");
        lblItemQty.setText("");
        txtAddToCartQty.clear();
    }


}