module lk.ijse.cakeshoppro {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires javafx.graphics;
    requires javafx.base;
    requires resend.java;
    requires java.mail;
    requires net.sf.jasperreports.core;




    opens lk.ijse.cakeshoppro to javafx.fxml;
    exports lk.ijse.cakeshoppro;
    exports  lk.ijse.cakeshoppro.DTO;
    opens  lk.ijse.cakeshoppro.DTO to javafx.fxml;
    exports lk.ijse.cakeshoppro.Controller to javafx.fxml;
    opens lk.ijse.cakeshoppro.Controller;
    opens lk.ijse.cakeshoppro.DTO.TM to javafx.base;
}