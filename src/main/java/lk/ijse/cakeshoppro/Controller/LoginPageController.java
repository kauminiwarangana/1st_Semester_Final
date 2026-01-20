package lk.ijse.cakeshoppro.Controller;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import lk.ijse.cakeshoppro.App;
import lk.ijse.cakeshoppro.Model.UserModel;

import java.io.IOException;
import java.sql.SQLException;

public class LoginPageController {

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField usernameField;

    @FXML
    void btnLogin(ActionEvent event) throws IOException {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please fill all fields!").show();
            return;
        }

        try {
            UserModel userModel = new UserModel();
            boolean isValid = userModel.checkLogin(username, password);

            if (isValid) {
                System.out.println("Logged-in successfully!");
                App.setRoot("DashboardPage");
            } else {
                new Alert(Alert.AlertType.ERROR, "Invalid username or password!").show();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Database connection error!").show();
        }
    }
}