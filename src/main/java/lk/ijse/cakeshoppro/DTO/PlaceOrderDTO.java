package lk.ijse.cakeshoppro.DTO;

import lk.ijse.cakeshoppro.DTO.TM.OrderDetailTM;

import java.util.ArrayList;

public class PlaceOrderDTO {

    private int orderId;
    private String customerId;
    private String date;
    private double totalAmount;

    private ArrayList<OrderDetailTM> orderDetails;
    private PaymentDTO paymentDetails;

    public PlaceOrderDTO(int orderId, String customerId, String date, double totalAmount,
                         ArrayList<OrderDetailTM> orderDetails, PaymentDTO paymentDetails) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.date = date;
        this.totalAmount = totalAmount;
        this.orderDetails = orderDetails;
        this.paymentDetails = paymentDetails;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public ArrayList<OrderDetailTM> getOrderDetails() {
        return orderDetails;
    }

    public void setOrderDetails(ArrayList<OrderDetailTM> orderDetails) {
        this.orderDetails = orderDetails;
    }

    public PaymentDTO getPaymentDetails() {
        return paymentDetails;
    }

    public void setPaymentDetails(PaymentDTO paymentDetails) {
        this.paymentDetails = paymentDetails;
    }

    @Override
    public String toString() {
        return "PlaceOrderDTO{" +
                "orderId=" + orderId +
                ", customerId='" + customerId + '\'' +
                ", date='" + date + '\'' +
                ", totalAmount=" + totalAmount +
                ", orderDetails=" + orderDetails +
                ", paymentDetails=" + paymentDetails +
                '}';
    }
}

