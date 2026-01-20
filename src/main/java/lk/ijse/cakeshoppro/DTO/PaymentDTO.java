package lk.ijse.cakeshoppro.DTO;

import java.util.Date;

public class PaymentDTO {
    private int paymentId;
    private int orderId;
    private String customerName;
    private Date date;
    private double amount;
    private String method;

    public PaymentDTO() {
    }

    public PaymentDTO(int orderId, String customerName, Date date, double amount, String method) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.date = date;
        this.amount = amount;
        this.method = method;
    }

    public PaymentDTO(int paymentId, int orderId, String customerName, Date date, double amount, String method) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.customerName = customerName;
        this.date = date;
        this.amount = amount;
        this.method = method;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    @Override
    public String toString() {
        return "PaymentDTO{" +
                "paymentId=" + paymentId +
                ", orderId=" + orderId +
                ", customerName='" + customerName + '\'' +
                ", date=" + date +
                ", amount=" + amount +
                ", method='" + method + '\'' +
                '}';
    }
}