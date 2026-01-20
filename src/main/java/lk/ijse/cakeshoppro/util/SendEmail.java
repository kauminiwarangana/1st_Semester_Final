package lk.ijse.cakeshoppro.util;

import lk.ijse.cakeshoppro.DTO.TM.OrderDetailTM;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.ArrayList;
import java.util.Map;
import java.util.Properties;

public class SendEmail {

    public static void sendEmail(ArrayList<OrderDetailTM> orderTMS, Map<String, String> customerDetails) {
        final String senderEmail = "dreamscake2025@gmail.com";
        final String appPassword = "kiobfrpyziueaaug\n" +
                "\n";

        String toEmail = customerDetails.get("customerEmail");
        if (toEmail == null) toEmail = customerDetails.get("customerEmail");

        if (toEmail == null || toEmail.isEmpty()) {
            System.err.println("Error: Customer email is empty!");
            return;
        }

        Properties prop = new Properties();
        prop.put("mail.smtp.host", "smtp.gmail.com");
        prop.put("mail.smtp.port", "587");
        prop.put("mail.smtp.auth", "true");
        prop.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(prop, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, appPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail, "Dreams Cake 🎂"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("🍰 Your Sweet Order from Dreams Cake is Confirmed!");

            String tableData = "";
            double total = 0.0;
            for (OrderDetailTM orderTM : orderTMS) {
                total += orderTM.getTotal();
                tableData += "<tr>" +
                        "<td style='border:1px solid #ddd; padding:8px;'>" + orderTM.getName() + "</td>" +
                        "<td style='border:1px solid #ddd; padding:8px;'>" + orderTM.getQty() + "</td>" +
                        "<td style='border:1px solid #ddd; padding:8px;'>Rs. " + String.format("%.2f", orderTM.getPrice()) + "</td>" +
                        "</tr>";
            }

            String emailContent = "<html><body>" +
                    "<h2 style='color: #d63384;'>Dreams Cake Order Confirmation</h2>" +
                    "<p>Hi <b>" + customerDetails.getOrDefault("customerName", "Customer") + "</b>,</p>" +
                    "<p>Thank you for your order! Here are the details:</p>" +
                    "<table style='width:100%; border-collapse:collapse;'>" +
                    "<thead style='background-color:#f2f2f2;'><tr><th>Item</th><th>Qty</th><th>Price</th></tr></thead>" +
                    "<tbody>" + tableData + "</tbody>" +
                    "</table>" +
                    "<h3>Total Amount: Rs. " + String.format("%.2f", total) + "</h3>" +
                    "<p>We'll have your cakes ready soon!</p>" +
                    "</body></html>";

            message.setContent(emailContent, "text/html; charset=utf-8");

            System.out.println("Sending email to: " + toEmail);
            Transport.send(message);
            System.out.println("Email successfully sent via Gmail!");

        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
            e.printStackTrace();
        }
    }
}