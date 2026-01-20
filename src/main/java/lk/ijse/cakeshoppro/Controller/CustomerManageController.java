package lk.ijse.cakeshoppro.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import lk.ijse.cakeshoppro.DTO.CustomerDTO;
import lk.ijse.cakeshoppro.Model.CustomerModel;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class CustomerManageController implements Initializable {
    private final String CUSTOMER_ID_REGEX = "^[0-9]+$";
    private final String CUSTOMER_NAME_REGEX = "^[A-Za-z ]{3,}$";
    private final String CUSTOMER_ADDRESS_REGEX = "^[A-Za-z0-9 ,./-]{5,}$";
    private final String CUSTOMER_PHONE_REGEX = "^[0-9]{7,10}$";
    private final String CUSTOMER_EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private final CustomerModel customerModel = new CustomerModel();
    @FXML
    private AnchorPane Dashboard;
    @FXML
    private Label lblCustId;
    @FXML
    private TableColumn ColumnAddress;
    @FXML
    private AnchorPane Customer;
    @FXML
    private TableColumn ColumnEmail;
    @FXML
    private TableColumn ColumnId;
    @FXML
    private TableColumn ColumnName;
    @FXML
    private TableColumn ColumnPhone;
    @FXML
    private Button Reports;
    @FXML
    private TextField addressField;
    @FXML
    private TextField contactField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField searchField;
    @FXML
    private TextField nameField;
    @FXML
    private TableView tblCustomer;

    public void initialize(URL url, ResourceBundle rb) {
        System.out.println("Customer FXML is loaded!");
        this.ColumnId.setCellValueFactory(new PropertyValueFactory("customerId"));
        this.ColumnName.setCellValueFactory(new PropertyValueFactory("customerName"));
        this.ColumnAddress.setCellValueFactory(new PropertyValueFactory("customerAddress"));
        this.ColumnPhone.setCellValueFactory(new PropertyValueFactory("customerPhone"));
        this.ColumnEmail.setCellValueFactory(new PropertyValueFactory("customerEmail"));
        this.loadCustomerTable();
    }

    @FXML
    void goBack(ActionEvent event) throws IOException {
        this.Customer.getChildren().clear();
        AnchorPane load = FXMLLoader.load(this.getClass().getResource("/view/DashboardPage.fxml"));
        this.Customer.getChildren().add(load);
    }

    @FXML
    void handleDeleteCustomer(ActionEvent event) {
        try {
            String id = this.lblCustId.getText();
            if (!id.matches("^[0-9]+$")) {
                (new Alert(AlertType.ERROR, "Invalid ID", new ButtonType[0])).show();
                return;
            }

            Alert confirmAlert = new Alert(AlertType.CONFIRMATION);
            confirmAlert.setTitle("Delete Confirmation");
            confirmAlert.setHeaderText(null);
            confirmAlert.setContentText("Are you sure you want to delete this customer?");
            Optional<ButtonType> action = confirmAlert.showAndWait();
            if (action.isPresent() && action.get() == ButtonType.OK) {
                boolean result = this.customerModel.deleteCustomer(id);
                if (result) {
                    (new Alert(AlertType.INFORMATION, "Customer deleted successfully!", new ButtonType[0])).show();
                    this.cleanFields();
                    this.loadCustomerTable();
                } else {
                    (new Alert(AlertType.ERROR, "Something went wrong!", new ButtonType[0])).show();
                }
            } else {
                (new Alert(AlertType.INFORMATION, "Deletion cancelled!", new ButtonType[0])).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            (new Alert(AlertType.ERROR, "Something went wrong!", new ButtonType[0])).show();
        }

    }

    @FXML
    void handleResetField(ActionEvent event) {
        this.cleanFields();
    }

    @FXML
    void handleUpdateCustomer(ActionEvent event) {
        try {
            String id = this.lblCustId.getText().trim();
            String name = this.nameField.getText().trim();
            String address = this.addressField.getText().trim();
            String phone = this.contactField.getText().trim();
            String email = this.emailField.getText().trim();
            if (!id.matches("^[0-9]+$")) {
                (new Alert(AlertType.ERROR, "Invalid customer id", new ButtonType[0])).show();
            } else if (!name.matches("^[A-Za-z ]{3,}$")) {
                (new Alert(AlertType.ERROR, "Invalid customer name", new ButtonType[0])).show();
            } else if (!address.matches("^[A-Za-z0-9 ,./-]{5,}$")) {
                (new Alert(AlertType.ERROR, "Invalid customer address", new ButtonType[0])).show();
            } else if (!phone.matches("^[0-9]{7,10}$")) {
                (new Alert(AlertType.ERROR, "Invalid customer contact", new ButtonType[0])).show();
            } else if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                (new Alert(AlertType.ERROR, "Invalid customer email", new ButtonType[0])).show();
            } else {
                CustomerDTO customerDTO = new CustomerDTO(id, name, address, phone, email);
                boolean result = this.customerModel.updateCustomer(customerDTO);
                if (result) {
                    (new Alert(AlertType.INFORMATION, "Customer updated successfully!", new ButtonType[0])).show();
                    this.cleanFields();
                    this.loadCustomerTable();
                } else {
                    (new Alert(AlertType.ERROR, "Something went wrong!", new ButtonType[0])).show();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            (new Alert(AlertType.ERROR, "Something went wrong!", new ButtonType[0])).show();
        }

    }

    @FXML
    void saveCustomer(ActionEvent event) {
        String name = this.nameField.getText().trim();
        String address = this.addressField.getText().trim();
        String phone = this.contactField.getText().trim();
        String email = this.emailField.getText().trim();
        if (!name.matches("^[A-Za-z ]{3,}$")) {
            (new Alert(AlertType.ERROR, "Invalid customer name", new ButtonType[0])).show();
        } else if (!address.matches("^[A-Za-z0-9 ,./-]{5,}$")) {
            (new Alert(AlertType.ERROR, "Invalid customer address", new ButtonType[0])).show();
        } else if (!phone.matches("^[0-9]{7,10}$")) {
            (new Alert(AlertType.ERROR, "Invalid customer phone", new ButtonType[0])).show();
        } else if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            (new Alert(AlertType.ERROR, "Invalid customer email", new ButtonType[0])).show();
        } else {
            try {
                CustomerDTO customerDTO = new CustomerDTO(name, address, phone, email);
                boolean result = this.customerModel.saveCustomer(customerDTO);
                if (result) {
                    (new Alert(AlertType.INFORMATION, "Customer saved successfully!", new ButtonType[0])).show();
                    this.cleanFields();
                    this.loadCustomerTable();
                } else {
                    (new Alert(AlertType.ERROR, "Something went wrong!", new ButtonType[0])).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                (new Alert(AlertType.ERROR, "Something went wrong!", new ButtonType[0])).show();
            }
        }

    }

    @FXML
    private void handleReset() {
        this.cleanFields();
    }

    private void cleanFields() {

        try {
            lblCustId.setText(customerModel.getNextCustId());
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.nameField.setText("");
        this.addressField.setText("");
        this.contactField.setText("");
        this.emailField.setText("");
    }

    private void loadCustomerTable() {
        try {
            List<CustomerDTO> customerList = this.customerModel.getCustomers();
            ObservableList<CustomerDTO> obList = FXCollections.observableArrayList();

            for (CustomerDTO customerDTO : customerList) {
                obList.add(customerDTO);
            }

            this.tblCustomer.setItems(obList);
            lblCustId.setText(customerModel.getNextCustId());


        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @FXML
    void handleSearchCustomer(KeyEvent event) {
        try {

            if (event.getCode() == KeyCode.ENTER) {

                String customerId = searchField.getText();

                if (!customerId.matches(CUSTOMER_ID_REGEX)) {
                    new Alert(Alert.AlertType.ERROR, "Invalid ID").show();
                } else {

                    CustomerDTO customerDTO = CustomerModel.searchCustomer(customerId);

                    if (customerDTO != null) {
                        lblCustId.setText(String.valueOf(customerDTO.getCustomerId()));
                        nameField.setText(customerDTO.getCustomerName());
                        addressField.setText(String.valueOf(customerDTO.getCustomerAddress()));
                        contactField.setText(String.valueOf(customerDTO.getCustomerPhone()));
                        emailField.setText(String.valueOf(customerDTO.getCustomerEmail()));
                    } else {
                        new Alert(Alert.AlertType.ERROR, "Payment not found!").show();
                    }

                }

            }

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }

    }
}
