package lk.ijse.cakeshoppro.Controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import net.sf.jasperreports.engine.*;
import java.io.InputStream;
import java.io.File;
import java.awt.Desktop;
import java.util.HashMap;
import java.sql.Connection;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lk.ijse.cakeshoppro.App;
import lk.ijse.cakeshoppro.DB.DBConnection;
import lk.ijse.cakeshoppro.DTO.TM.ItemStockTM;
import lk.ijse.cakeshoppro.Model.OrderDetailModel;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class DashboardPageController implements Initializable {

    @FXML
    private AnchorPane Dashboard;

    @FXML
    private TableColumn  ColumnAddress;

    @FXML
    private TableColumn  ColumnEmail;

    @FXML
    private TableColumn ColumnId;

    @FXML
    private TableColumn  ColumnName;

    @FXML
    private Button Delete;

    @FXML
    private Button Reports;

    @FXML
    private Button Reset;

    @FXML
    private Button Save;

    @FXML
    private TableView TableCustomer;

    @FXML
    private Button Update;

    @FXML
    private Label lblCustId;

    @FXML
    private TableColumn phone;

    @FXML
    private TextField txtAddress;

    @FXML
    private TextField txtContact;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtName;


    @Override
    public void initialize(URL url, ResourceBundle rb) {
        System.out.println("Layout is loaded!");
    }

    @FXML
    void btnCustomer(ActionEvent event) throws IOException {
        App.setRoot("Customer");

    }

    @FXML
    void btnItem(ActionEvent event) throws IOException {
        App.setRoot("ItemManage");
    }

    @FXML
    void btnLogout(ActionEvent event) throws IOException {
        App.setRoot("WelcomePage");
    }

    @FXML
    void btnOrder(ActionEvent event) throws IOException {
        App.setRoot("OrderManagement");
    }
    @FXML
    void btnNext(ActionEvent event) throws IOException {
        App.setRoot("MenuPage");
    }
    @FXML
    void btnReport(ActionEvent event) {
        new Thread(() -> {
            try {
                Connection connection = DBConnection.getInstance().getConnection();
                InputStream is = getClass().getResourceAsStream("/Reports/SalesSummary.jrxml");


                JasperReport jr = JasperCompileManager.compileReport(is);

                JasperPrint jp = JasperFillManager.fillReport(jr, new HashMap<>(), connection);
                String pdfPath = System.getProperty("user.home") + "/Report_" + System.currentTimeMillis() + ".pdf";
                JasperExportManager.exportReportToPdfFile(jp, pdfPath);

                File file = new File(pdfPath);
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    @FXML
    void btnPayment(ActionEvent event) throws IOException {
        App.setRoot("PaymentManage");

    }
    @FXML
    void btnStockOnAction(ActionEvent event) {
        try {
            TableView<ItemStockTM> stockTable = new TableView<>();

            TableColumn<ItemStockTM, String> colId = new TableColumn<>("Item ID");
            colId.setCellValueFactory(new PropertyValueFactory<>("itemId"));

            TableColumn<ItemStockTM, String> colName = new TableColumn<>("Cake Name");
            colName.setCellValueFactory(new PropertyValueFactory<>("itemName"));

            TableColumn<ItemStockTM, Integer> colQty = new TableColumn<>("Available Qty");
            colQty.setCellValueFactory(new PropertyValueFactory<>("qty"));

            stockTable.getColumns().addAll(colId, colName, colQty);
            stockTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            ArrayList<ItemStockTM> stockData = OrderDetailModel.getAllItemsStock();
            stockTable.setItems(FXCollections.observableArrayList(stockData));

            VBox vBox = new VBox(stockTable);
            vBox.setPadding(new javafx.geometry.Insets(10));
            Scene scene = new Scene(vBox, 450, 400);

            Stage stage = new Stage();
            stage.setTitle("Dreams Cake - Inventory Stock Status 🎂");

            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.show();

        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "(Failed to load stock data!").show();
            e.printStackTrace();
        }
    }


    }