package lk.ijse.cakeshoppro.Model;

import lk.ijse.cakeshoppro.DB.DBConnection;
import lk.ijse.cakeshoppro.DTO.OrderDetailDTO;
import lk.ijse.cakeshoppro.DTO.PaymentDTO;
import lk.ijse.cakeshoppro.DTO.PlaceOrderDTO;
import lk.ijse.cakeshoppro.DTO.TM.ItemStockTM;
import lk.ijse.cakeshoppro.DTO.TM.OrderDetailTM;
import lk.ijse.cakeshoppro.util.CrudUtil;
import net.sf.jasperreports.engine.*;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class OrderDetailModel {


    public int generateOrderId() throws SQLException {

        ResultSet rst = CrudUtil.execute(
                "SELECT IFNULL(MAX(orderId), 0) + 1 FROM Orders"
        );
        if (rst.next()) {
            return rst.getInt(1);
        }
        return 1;
    }

    public ArrayList<String> getItemIds() {
        ArrayList<String> itemIds = new ArrayList<>();
        try {
            ResultSet rst = CrudUtil.execute("SELECT itemId FROM Item");
            while (rst.next()) {
                itemIds.add(rst.getString(1));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return itemIds;
    }

    public ArrayList<String> getCustomerIds() {
            ArrayList<String> customerIds = new ArrayList<>();
            try {
                ResultSet rst = CrudUtil.execute("SELECT customerId FROM Customer");
                while (rst.next()) {
                    customerIds.add(rst.getString(1));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return customerIds;

    }

    public int getQty(String itemId) {
        try {
            ResultSet rst = CrudUtil.execute("SELECT qty FROM Item WHERE itemId=?", itemId);
            if (rst.next()) {
                return rst.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }


    public Boolean placeOrderTransaction(PlaceOrderDTO pDto) throws SQLException {
        Connection connection = null;

        String orderSql = "INSERT INTO Orders ( orderId,customerId, orderDate,amount) VALUES (?, ?,?, ?)";
        String orderDetailSql = "INSERT INTO Order_Item (orderId, itemId, name, qty, price, total) VALUES (?, ?, ?, ?, ?, ?)";
        String updateItemSql = "UPDATE Item SET qty = qty - ? WHERE itemId = ?";
        String paymentSql = "INSERT INTO Payment (paymentId, orderId, customerName, date, amount, method) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            connection = DBConnection.getInstance().getConnection();

            connection.setAutoCommit(false);

            boolean isOrderSaved = CrudUtil.execute(
                    orderSql, pDto.getOrderId(), pDto.getCustomerId(), pDto.getDate(), pDto.getTotalAmount()
            );

            if (isOrderSaved) {

                for (OrderDetailTM detail : pDto.getOrderDetails()) {

                    boolean isDetailSaved = CrudUtil.execute(
                            orderDetailSql,
                            pDto.getOrderId(),
                            Integer.parseInt(detail.getItemId()),
                            detail.getName(), detail.getQty(), detail.getPrice(), detail.getTotal()
                    );

                    boolean isStockUpdated = CrudUtil.execute(
                            updateItemSql, detail.getQty(), detail.getItemId()
                    );

                    if (!isDetailSaved || !isStockUpdated) {
                        connection.rollback();
                        return false;
                    }
                }



                PaymentDTO payment = pDto.getPaymentDetails();
                boolean isPaymentSaved = CrudUtil.execute(
                        paymentSql,
                        payment.getPaymentId(),
                        payment.getOrderId(),
                        payment.getCustomerName(),
                        payment.getDate(),
                        payment.getAmount(),
                        payment.getMethod()
                );

                if (isPaymentSaved) {
                    connection.commit();
                    return true;
                }
            }

            connection.rollback();
            return false;

        } catch (SQLException e) {
            if (connection != null) connection.rollback();
            e.printStackTrace();
            throw e;
        } catch (Exception e) {
            if (connection != null) connection.rollback();
            e.printStackTrace();
            return false;
        } finally {
            if (connection != null) connection.setAutoCommit(true);
        }
    }

    public static ArrayList<ItemStockTM> getAllItemsStock() throws SQLException {
        ResultSet rst = lk.ijse.cakeshoppro.util.CrudUtil.execute("SELECT itemId, itemName, qty FROM Item");
        ArrayList<ItemStockTM> stockList = new ArrayList<>();

        while (rst.next()) {
            stockList.add(new ItemStockTM(
                    rst.getString("itemId"),
                    rst.getString("itemName"),
                    rst.getInt("qty")
            ));
        }
        return stockList;
    }

    public String getCustomerName(String customerId) {
        try {
            ResultSet rst = CrudUtil.execute("SELECT customerName FROM Customer WHERE customerId=?", customerId);
            if (rst.next()) {
                return rst.getString(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public HashMap<String, String> getItemDetails(String itemId) {
        HashMap<String, String> itemDetails = new HashMap<>();
        try {
            ResultSet rst = CrudUtil.execute("SELECT itemName,price,qty FROM Item WHERE itemId=?", itemId);
            if (rst.next()) {
                itemDetails.put("itemName", rst.getString(1));
                itemDetails.put("price", rst.getString(2));
                itemDetails.put("qty", rst.getString(3));
                return itemDetails;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Map<String, String> getCustomerEmail(String customerId) {
        Map<String,String> customer = new HashMap<>();
        try {
            ResultSet rst = CrudUtil.execute("SELECT customerName,customerEmail FROM Customer WHERE customerId=?", customerId);
            if (rst.next()) {
                customer.put("customerName",rst.getString(1));
                customer.put("customerEmail",rst.getString(2));
                return customer;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return customer;
    }
    public void printBill(int orderId) {
        try {
            System.out.println("Starting Report Generation");
            Connection connection = DBConnection.getInstance().getConnection();

            InputStream inputStream = getClass().getResourceAsStream("/Reports/Bill.jrxml");
            if (inputStream == null) {
                System.err.println("Bill.jrxml file was not found!");
                return;
            }

            Map<String, Object> params = new HashMap<>();
            params.put("orderId", orderId);

            System.out.println(" Compiling Report");
            JasperReport jasperReport = JasperCompileManager.compileReport(inputStream);

            System.out.println(" Filling Report ");
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, connection);

            if (jasperPrint.getPages().isEmpty()) {
                System.err.println("Report is empty data.");
                return;
            }

            System.out.println("Exporting to PDF");
            String outputPath = System.getProperty("user.home") + "/bill_" + orderId + ".pdf";
            JasperExportManager.exportReportToPdfFile(jasperPrint, outputPath);

            System.out.println(" PDF saved to: " + outputPath);

            ProcessBuilder pb = new ProcessBuilder("xdg-open", outputPath);
            pb.start();

        } catch (Exception e) {
            System.err.println("❌ Jasper Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public int generateNextPaymentIdInt() throws SQLException {
        Connection connection = DBConnection.getInstance().getConnection();
        String sql = "SELECT MAX(paymentId) FROM Payment";

        try (PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            if (rs.next()) {
                int maxId = rs.getInt(1);
                return maxId + 1;
            } else {return 1;
            }
        }
    }


}
