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
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import lk.ijse.cakeshoppro.DTO.CustomerDTO;
import lk.ijse.cakeshoppro.DTO.PaymentDTO;
import lk.ijse.cakeshoppro.Model.CustomerModel;
import lk.ijse.cakeshoppro.Model.PaymentModel;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class PaymentManageController implements Initializable {

    @FXML
    private Button Delete;

    @FXML
    private Button Reset;

    @FXML
    private Button Save;

    @FXML
    private Button Update;

    @FXML
    private TableColumn colAmount;

    @FXML
    private TableColumn colCustName;

    @FXML
    private TableColumn colDate;

    @FXML
    private TableColumn colMethod;

    @FXML
    private TableColumn colOrderId;

    @FXML
    private TableColumn colPaymentId;

    @FXML
    private TextField dateField;

    @FXML
    private TextField idField;

    @FXML
    private TextField methodField;

    @FXML
    private TextField nameField;

    @FXML
    private TextField orderID;

    @FXML
    private TextField priceField;

    @FXML
    private TextField searchField;

    @FXML
    private TableView tblPyment;


    @FXML
    private AnchorPane Payment;

    private final PaymentModel paymentModel = new PaymentModel();
    private final String PAYMENT_ID_REGEX = "^[0-9]+$";


    @Override
    public void initialize(URL url, ResourceBundle rb) {
        System.out.println("Payment FXML is loaded!");

        colPaymentId.setCellValueFactory(new PropertyValueFactory<>("paymentId"));
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        colCustName.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colMethod.setCellValueFactory(new PropertyValueFactory<>("method"));

        loadPaymentTable();
    }

    private void loadPaymentTable() {
        try {

            List<PaymentDTO> paymentList = paymentModel.getPayments();

            ObservableList<PaymentDTO> obList = FXCollections.observableArrayList();

            for (PaymentDTO paymentDTO : paymentList) {
                obList.add(paymentDTO);
            }

            tblPyment.setItems(obList);
        } catch(Exception e) {
            e.printStackTrace();
        }

    }




    @FXML
    void btnReset(ActionEvent event) {

        cleanFields();
    }

    private void cleanFields() {
        idField.setText("");
        orderID.setText("");
        nameField.setText("");
        methodField.setText("");
        priceField.setText("");
        dateField.setText("");
    }

    @FXML
    void btnSave(ActionEvent event) {

        try {
            if (idField.getText().isEmpty() ||
                    orderID.getText().isEmpty() ||
                    nameField.getText().isEmpty() ||
                    priceField.getText().isEmpty() ||
                    methodField.getText().isEmpty() ||
                    dateField.getText().isEmpty()) {

                new Alert(Alert.AlertType.WARNING, "Please fill all fields!").show();
                return;
            }

            int paymentId;
            int orderId;
            double amount;

            try {
                paymentId = Integer.parseInt(idField.getText());
                orderId   = Integer.parseInt(orderID.getText());
                amount    = Double.parseDouble(priceField.getText());
            } catch (NumberFormatException e) {
                new Alert(Alert.AlertType.ERROR, "Invalid number format!").show();
                return;
            }

            String method = methodField.getText();

            PaymentDTO paymentDTO = new PaymentDTO(
                    paymentId,
                    orderId,
                    nameField.getText(),
                    Date.valueOf(dateField.getText()),
                    amount,
                    method
            );

            boolean isSaved = PaymentModel.savePayment(paymentDTO);

            if (isSaved) {
                new Alert(Alert.AlertType.INFORMATION, "Payment saved successfully!").show();
                cleanFields();
                loadPaymentTable();
            } else {
                new Alert(Alert.AlertType.ERROR, "Failed to save payment!").show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error: " + e.getMessage()).show();
        }
    }



    @FXML
    void btnUpdate(ActionEvent event) {
        if (idField.getText().isEmpty() || orderID.getText().isEmpty() || priceField.getText().isEmpty() || dateField.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please fill all required fields before updating!").show();
            return;
        }

        try {
            String pId = idField.getText();
            String oId = orderID.getText();
            String name = nameField.getText();
            String method = methodField.getText();

            Date date = Date.valueOf(dateField.getText());
            double amount = Double.parseDouble(priceField.getText());

            boolean isUpdated = paymentModel.updatePayment(new PaymentDTO(
                    Integer.parseInt(pId),
                    Integer.parseInt(oId),
                    name,
                    date,
                    amount,
                    method
            ));

            if (isUpdated) {
                new Alert(Alert.AlertType.INFORMATION, "Payment Updated Successfully!").show();
                loadPaymentTable();
                cleanFields();
            }

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Please enter valid numeric values for ID and Amount!").show();
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.ERROR, "Invalid Date format! Please use YYYY-MM-DD").show();
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Database Error: " + e.getMessage()).show();
        }
    }
    @FXML
    void handleSearchPayment(KeyEvent event) {
        try {

            if(event.getCode() == KeyCode.ENTER) {

                String paymentId = searchField.getText();

                if(!paymentId.matches(PAYMENT_ID_REGEX)) {
                    new Alert(Alert.AlertType.ERROR, "Invalid ID").show();
                } else {

                    PaymentDTO paymentDTO = PaymentModel.searchPayment(paymentId);

                    if(paymentDTO!=null) {
                        idField.setText(String.valueOf(paymentDTO.getPaymentId()));
                        orderID.setText(String.valueOf(paymentDTO.getOrderId()));
                        nameField.setText(paymentDTO.getCustomerName());
                        dateField.setText(String.valueOf(paymentDTO.getDate()));
                        priceField.setText(String.valueOf(paymentDTO.getAmount()));
                        methodField.setText(String.valueOf(paymentDTO.getMethod()));
                    } else {
                        new Alert(Alert.AlertType.ERROR, "Payment not found!").show();
                    }

                }

            }

        } catch(Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }

    }


@FXML
    void onClickTable(MouseEvent event) {

    }

    public void goBack(ActionEvent actionEvent) throws IOException {
        Payment.getChildren().clear();
        AnchorPane load = FXMLLoader.load(getClass().getResource("/view/DashboardPage.fxml"));
        Payment.getChildren().add(load);
    }
}
