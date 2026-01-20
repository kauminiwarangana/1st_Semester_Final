package lk.ijse.cakeshoppro.Model;

import lk.ijse.cakeshoppro.DTO.PaymentDTO;
import lk.ijse.cakeshoppro.util.CrudUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaymentModel {

    private static boolean isOrderExists(int orderId) throws SQLException {
        ResultSet rs = CrudUtil.execute(
                "SELECT orderId FROM Orders WHERE orderId = ?",
                orderId
        );
        return rs.next();
    }

    public static boolean savePayment(PaymentDTO paymentDTO) throws SQLException {

        if (!isOrderExists(paymentDTO.getOrderId())) {
            throw new SQLException("Order ID " + paymentDTO.getOrderId() + " does not exist in Orders table!");
        }

        return CrudUtil.execute(
                "INSERT INTO Payment (paymentId, orderId, customerName, date, amount, method) VALUES (?, ?, ?, ?, ?, ?)",
                paymentDTO.getPaymentId(),
                paymentDTO.getOrderId(),
                paymentDTO.getCustomerName(),
                paymentDTO.getDate(),
                paymentDTO.getAmount(),
                paymentDTO.getMethod()
        );
    }

    public List<PaymentDTO> getPayments() throws SQLException {
        ResultSet rst = CrudUtil.execute("SELECT * FROM Payment");
        ArrayList<PaymentDTO> paymentList = new ArrayList<>();

        while (rst.next()) {
            PaymentDTO paymentDto = new PaymentDTO(
                    rst.getInt(1),
                    rst.getInt(2),
                    rst.getString(3),
                    rst.getDate(4),
                    rst.getDouble(5),
                    rst.getString(6)
            );
            paymentList.add(paymentDto);
        }
        return paymentList;
    }

    public boolean updatePayment(PaymentDTO paymentDTO) throws SQLException {
        String sql = "UPDATE Payment SET orderId = ?, customerName = ?, date = ?, amount = ?, method = ? WHERE paymentId = ?";

        return CrudUtil.execute(
                sql,
                paymentDTO.getOrderId(),
                paymentDTO.getCustomerName(),
                paymentDTO.getDate(),
                paymentDTO.getAmount(),
                paymentDTO.getMethod(),
                paymentDTO.getPaymentId()
        );
    }

    public static PaymentDTO searchPayment(String pId) throws SQLException {
        String sql = "SELECT * FROM Payment WHERE paymentId = ?";
        ResultSet rst = CrudUtil.execute(sql, pId);

        if (rst.next()) {
            return new PaymentDTO(
                    rst.getInt(1),
                    rst.getInt(2),
                    rst.getString(3),
                    rst.getDate(4),
                    rst.getDouble(5),
                    rst.getString(6)
            );
        }
        return null;
    }
}
