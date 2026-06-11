package com.ems.util;

import com.ems.model.Employee;

import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public final class EmailUtil {
    private static final Logger LOGGER = Logger.getLogger(EmailUtil.class.getName());

    // Single background thread — keeps emails off the request thread
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "email-sender");
        t.setDaemon(true);
        return t;
    });

    private EmailUtil() {}

    // ──────────────────────────────────────────────
    //  Public helpers called from servlets
    // ──────────────────────────────────────────────

    /** Sends a "welcome / account created" email to a new employee. */
    public static void sendWelcomeEmail(Employee emp, String username, String password) {
        String subject = "Welcome to the Team – Your EMS Account is Ready";
        String body = buildWelcomeBody(emp, username, password);
        sendAsync(emp.getEmail(), subject, body);
    }

    /** Sends an "your profile was updated" email to an existing employee. */
    public static void sendUpdateEmail(Employee emp) {
        String subject = "Your Employee Profile Has Been Updated";
        String body = buildUpdateBody(emp);
        sendAsync(emp.getEmail(), subject, body);
    }

    // ──────────────────────────────────────────────
    //  Internal helpers
    // ──────────────────────────────────────────────

    private static void sendAsync(String to, String subject, String htmlBody) {
        EXECUTOR.submit(() -> sendEmail(to, subject, htmlBody));
    }

    private static void sendEmail(String to, String subject, String htmlBody) {
        Properties props = loadMailProperties();
        if (props == null) return;

        String user     = props.getProperty("mail.user");
        String password = props.getProperty("mail.password");
        String from     = props.getProperty("mail.from");

        if (isUnconfigured(user) || isUnconfigured(password) || isUnconfigured(from)) {
            LOGGER.warning("Email not sent – mail.properties is not configured with real credentials.");
            return;
        }

        try {
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(user, password);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setContent(htmlBody, "text/html; charset=UTF-8");

            Transport.send(message);
            LOGGER.info("Email sent to " + to);
        } catch (MessagingException e) {
            LOGGER.log(Level.SEVERE, "Failed to send email to " + to, e);
        }
    }

    private static Properties loadMailProperties() {
        Properties props = new Properties();
        try (InputStream in = EmailUtil.class.getClassLoader()
                .getResourceAsStream("mail.properties")) {
            if (in == null) {
                LOGGER.warning("mail.properties not found on classpath.");
                return null;
            }
            props.load(in);
            return props;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Could not load mail.properties", e);
            return null;
        }
    }

    private static boolean isUnconfigured(String value) {
        return value == null || value.isBlank()
                || value.startsWith("your-") || value.contains("your-app-password");
    }

    // ──────────────────────────────────────────────
    //  Email body templates
    // ──────────────────────────────────────────────

    private static String buildWelcomeBody(Employee emp, String username, String password) {
        return "<!DOCTYPE html><html><body style='font-family:sans-serif;color:#2d3748;'>"
            + "<div style='max-width:560px;margin:0 auto;border:1px solid #e2e8f0;"
            +      "border-radius:12px;overflow:hidden;'>"
            + "<div style='background:linear-gradient(135deg,#667eea,#764ba2);"
            +      "padding:28px 32px;'>"
            + "<h2 style='color:white;margin:0;'>Welcome to the Team!</h2></div>"
            + "<div style='padding:28px 32px;'>"
            + "<p>Hi <strong>" + escape(emp.getName()) + "</strong>,</p>"
            + "<p>Your employee account has been created. Here are your details:</p>"
            + "<table style='width:100%;border-collapse:collapse;margin:16px 0;'>"
            + row("Employee ID",  String.valueOf(emp.getId()))
            + row("Name",         emp.getName())
            + row("Department",   emp.getDepartment())
            + row("Email",        emp.getEmail())
            + row("Phone",        emp.getPhone())
            + "</table>"
            + "<div style='background:#f7fafc;border-radius:8px;padding:16px;margin:20px 0;'>"
            + "<p style='margin:0 0 8px;font-weight:600;'>Your Login Credentials</p>"
            + "<p style='margin:0;'>Username: <strong>" + escape(username) + "</strong></p>"
            + "<p style='margin:4px 0 0;'>Password: <strong>" + escape(password) + "</strong></p>"
            + "</div>"
            + "<p style='color:#718096;font-size:13px;'>Please log in and keep your credentials safe.</p>"
            + "</div></div></body></html>";
    }

    private static String buildUpdateBody(Employee emp) {
        return "<!DOCTYPE html><html><body style='font-family:sans-serif;color:#2d3748;'>"
            + "<div style='max-width:560px;margin:0 auto;border:1px solid #e2e8f0;"
            +      "border-radius:12px;overflow:hidden;'>"
            + "<div style='background:linear-gradient(135deg,#667eea,#764ba2);"
            +      "padding:28px 32px;'>"
            + "<h2 style='color:white;margin:0;'>Profile Updated</h2></div>"
            + "<div style='padding:28px 32px;'>"
            + "<p>Hi <strong>" + escape(emp.getName()) + "</strong>,</p>"
            + "<p>Your employee profile was updated by an administrator. "
            +    "Here are your current details:</p>"
            + "<table style='width:100%;border-collapse:collapse;margin:16px 0;'>"
            + row("Employee ID",  String.valueOf(emp.getId()))
            + row("Name",         emp.getName())
            + row("Department",   emp.getDepartment())
            + row("Email",        emp.getEmail())
            + row("Phone",        emp.getPhone())
            + row("Address",      emp.getAddress())
            + "</table>"
            + "<p style='color:#718096;font-size:13px;'>If you did not expect this change, "
            +    "please contact HR immediately.</p>"
            + "</div></div></body></html>";
    }

    private static String row(String label, String value) {
        return "<tr>"
            + "<td style='padding:8px 12px;background:#f7fafc;font-weight:600;"
            +      "border:1px solid #e2e8f0;width:140px;'>" + escape(label) + "</td>"
            + "<td style='padding:8px 12px;border:1px solid #e2e8f0;'>"
            +      escape(value == null ? "" : value) + "</td>"
            + "</tr>";
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
