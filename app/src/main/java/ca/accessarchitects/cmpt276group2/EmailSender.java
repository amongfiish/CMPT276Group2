package ca.accessarchitects.cmpt276group2;

import android.content.Context;
import android.util.Log;
import android.util.Patterns;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

// Helper for sending async email notifications
public class EmailSender
{
    private static final String TAG = "EmailSender";
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final int SMTP_TIMEOUT_MS = 15000;

    private static final String SENDER_EMAIL = BuildConfig.SMTP_EMAIL;
    private static final String SENDER_PASSWORD = BuildConfig.SMTP_PASSWORD;
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final int SMTP_PORT = 465;

    // Callback interface for email sending results
    public interface EmailCallback
    {
        // Gets called when the email is sent
        void onComplete(boolean success, String message);
    }

    // Gets list of the contact(s) email address(es)
    public static List<String> getContactEmails(Context context)
    {
        DataHandler handler = DataHandler.getInstance();

        Set<String> uniqueEmails = new LinkedHashSet<>();
        if (handler.contacts != null)
        {
            for (Contact contact : handler.contacts)
            {
                if (contact != null && contact.getEmail() != null)
                {
                    String email = contact.getEmail().trim();
                    if (Patterns.EMAIL_ADDRESS.matcher(email).matches())
                    {
                        uniqueEmails.add(email);
                    }
                }
            }
        }
        return new ArrayList<>(uniqueEmails);
    }

    // Checks if there are any contacts
    public static boolean hasContactEmails(Context context)
    {
        return !getContactEmails(context).isEmpty();
    }

    // Makes the subject line for the email
    public static String buildSubject(String medName)
    {
        String safeName = (medName != null && !medName.trim().isEmpty()) ? medName.trim() : "Medication";
        return "Medication Reminder: " + sanitizeHeader(safeName);
    }

    // Makes the body for the email
    public static String buildBody(String medName, String dosage)
    {
        String safeName = (medName != null && !medName.trim().isEmpty()) ? medName.trim() : "Medication";
        StringBuilder body = new StringBuilder();
        body.append("Hello,\n\n");
        body.append("This is an automated medication notification");

        try
        {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null && user.getEmail() != null && !user.getEmail().trim().isEmpty())
            {
                body.append(" for ").append(user.getEmail().trim());
            }
        }
        catch (Exception ignored)
        {
        }

        body.append(".\n\n");
        body.append("Medication: ").append(safeName).append("\n");
        if (dosage != null && !dosage.trim().isEmpty())
        {
            body.append("Dosage: ").append(dosage.trim()).append("\n");
        }
        body.append("\nPlease check in to make sure they have taken their dose.");
        return body.toString();
    }

    // Sends email notification
    public static void sendBackgroundEmailAsync(
            Context context,
            String medName,
            String dosage,
            EmailCallback callback)
    {
        Context appContext = context.getApplicationContext();
        List<String> recipients = getContactEmails(appContext);
        if (recipients.isEmpty())
        {
            if (callback != null)
            {
                callback.onComplete(false, "No contacts with valid email addresses.");
            }
            return;
        }

        final String subject = buildSubject(medName);
        final String body = buildBody(medName, dosage);

        EXECUTOR.execute(() -> {
            try
            {
                sendSmtpEmail(SMTP_HOST, SMTP_PORT, SENDER_EMAIL, SENDER_PASSWORD, recipients, subject, body);
                Log.i(TAG, "Sent medication email notification to " + recipients.size() + " contact(s).");
                if (callback != null)
                {
                    callback.onComplete(true, "Email sent to " + recipients.size() + " contact(s).");
                }
            }
            catch (Exception e)
            {
                Log.e(TAG, "Failed to send email notification", e);
                if (callback != null)
                {
                    callback.onComplete(false, e.getMessage() != null ? e.getMessage() : "Email failed");
                }
            }
        });
    }

    // Configures SMTP session and sends it to contacts
    private static void sendSmtpEmail(
            String host,
            int port,
            String username,
            String password,
            List<String> recipients,
            String subject,
            String body) throws MessagingException
    {
        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.connectiontimeout", String.valueOf(SMTP_TIMEOUT_MS));
        props.put("mail.smtp.timeout", String.valueOf(SMTP_TIMEOUT_MS));
        props.put("mail.smtp.writetimeout", String.valueOf(SMTP_TIMEOUT_MS));

        if (port == 465)
        {
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.socketFactory.port", "465");
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        }
        else
        {
            props.put("mail.smtp.starttls.enable", "true");
        }

        Session session = Session.getInstance(props, new Authenticator()
        {
            @Override
            protected PasswordAuthentication getPasswordAuthentication()
            {
                return new PasswordAuthentication(username, password);
            }
        });

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(sanitizeHeader(username)));

        InternetAddress[] addresses = new InternetAddress[recipients.size()];
        for (int i = 0; i < recipients.size(); i++)
        {
            addresses[i] = new InternetAddress(sanitizeHeader(recipients.get(i)));
        }
        message.setRecipients(Message.RecipientType.TO, addresses);
        message.setSubject(sanitizeHeader(subject), "UTF-8");
        message.setSentDate(new Date());
        message.setText(body, "UTF-8");

        Transport.send(message);
    }

    // Prevents header injection attacks
    private static String sanitizeHeader(String value)
    {
        if (value == null)
        {
            return "";
        }
        return value.replace("\r", "").replace("\n", " ").trim();
    }
}