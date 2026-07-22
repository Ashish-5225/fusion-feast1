package com.fusionfeast.util;

import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class EmailService {

    private static final String API_KEY   = System.getenv("SENDGRID_API_KEY") != null ? System.getenv("SENDGRID_API_KEY") : "";
    private static final String FROM      = "ashish8951651@gmail.com";
    private static final String FROM_NAME = "Fusion Feast";

    public static boolean sendReservationConfirmation(
            String toEmail, String toName,
            String date, String time,
            String guests, String occasion,
            int reservationId) {

        String subject = "Reservation Confirmed #" + reservationId + " - Fusion Feast";
        String html = "<h2>Reservation Confirmed!</h2>"
            + "<p>Dear " + toName + ",</p>"
            + "<p>Your table is confirmed.</p>"
            + "<p><b>ID:</b> #" + reservationId + "</p>"
            + "<p><b>Date:</b> " + date + "</p>"
            + "<p><b>Time:</b> " + time + "</p>"
            + "<p><b>Guests:</b> " + guests + "</p>"
            + "<p><b>Occasion:</b> " + occasion + "</p>"
            + "<p>See you at Fusion Feast!</p>";

        return sendEmail(toEmail, toName, subject, html);
    }

    public static boolean sendPaymentConfirmation(
            String toEmail, String toName,
            String amount, String paymentId,
            int reservationId) {

        String subject = "Payment Received - Fusion Feast #" + reservationId;
        String html = "<h2>Payment Received!</h2>"
            + "<p>Dear " + toName + ",</p>"
            + "<p><b>Payment ID:</b> " + paymentId + "</p>"
            + "<p><b>Amount:</b> Rs." + amount + "</p>"
            + "<p><b>Reservation:</b> #" + reservationId + "</p>"
            + "<p>Thank you! See you at Fusion Feast!</p>";

        return sendEmail(toEmail, toName, subject, html);
    }

    private static boolean sendEmail(String toEmail, String toName,
                                      String subject, String html) {
        try {
            String jsonBody = "{\"personalizations\":[{\"to\":"
                + "[{\"email\":\"" + jsonEscape(toEmail) + "\",\"name\":\"" + jsonEscape(toName) + "\"}],"
                + "\"subject\":\"" + jsonEscape(subject) + "\"}],"
                + "\"from\":{\"email\":\"" + jsonEscape(FROM) + "\",\"name\":\"" + jsonEscape(FROM_NAME) + "\"},"
                + "\"content\":[{\"type\":\"text/html\",\"value\":\"" + jsonEscape(html) + "\"}]}";

            URL url = new URL("https://api.sendgrid.com/v3/mail/send");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }

            int status = conn.getResponseCode();
            System.out.println("SendGrid response: " + status);

            if (status != 202) {
                if (conn.getErrorStream() != null) {
                    try (BufferedReader err = new BufferedReader(
                            new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = err.readLine()) != null) sb.append(line);
                        System.err.println("SendGrid error: " + sb);
                    }
                } else {
                    System.err.println("SendGrid HTTP error status: " + status);
                }
                return false;
            }
            System.out.println("Email sent to: " + toEmail);
            return true;

        } catch (Exception e) {
            System.err.println("EmailService error: " + e.getMessage());
            return false;
        }
    }

    public static String jsonEscape(String str) {
        if (str == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            switch (c) {
                case '"'  -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < ' ') {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }
}
