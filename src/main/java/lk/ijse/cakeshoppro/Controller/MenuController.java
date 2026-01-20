package lk.ijse.cakeshoppro.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import lk.ijse.cakeshoppro.App;

import java.io.IOException;

public class MenuController {

    @FXML
    void btnCupCake(ActionEvent event) {

    }

    @FXML
    void btnDash(ActionEvent event) throws IOException {
        App.setRoot("DashboardPage");

    }



    @FXML
    void btnOrder(ActionEvent event) throws IOException {
        App.setRoot("OrderManagement");


    }

}
