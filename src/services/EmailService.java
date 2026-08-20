package services; // EmailService belongs to the 'services' package

import models.Bug; // import Bug model class to use bug info in emails
import enums.BugStatus; // import BugStatus enum for bug status info

import javax.mail.*; // for sending emails
import javax.mail.internet.*; // for formatting emails
import java.util.Properties; // for email config

// ❓ What does this class do?
// ✅ Sends various types of emails in the bug tracking system
public class EmailService {

    // Mail server settings
    private static final String SMTP_HOST = "smtp.gmail.com"; // Gmail's SMTP server
    private static final String SMTP_PORT = "587"; // TLS port
    private static final String EMAIL_USERNAME = "Trackingsystembug@gmail.com"; // sender email
    private static final String EMAIL_PASSWORD = "cuce twvr pvck xpfy"; // app password from Gmail (not real password)

    // ❓ When is this method called?
    // ✅ When a new bug is assigned to a developer
    public void sendBugAssignmentEmail(String toEmail, Bug bug) {
        String subject = "New Bug Assigned: " + bug.getName();
        String body = "You have been assigned a new bug:\n\n" +
                "Bug ID: " + bug.getId() + "\n" +
                "Name: " + bug.getName() + "\n" +
                "Priority: " + bug.getPriority() + "\n" +
                "Status: " + bug.getStatus() + "\n\n" +
                "Please address this issue promptly.";

        sendEmail(toEmail, subject, body);
    }

    // ❓ When is this method used?
    // ✅ When a bug's status changes (e.g., from OPEN to FIXED)
    public void sendBugStatusUpdateEmail(String toEmail, Bug bug, BugStatus oldStatus) {
        String subject = "Bug Status Updated: " + bug.getName();
        String body = "Bug #" + bug.getId() + " status changed from " + oldStatus + 
                     " to " + bug.getStatus() + ".\n\n" +
                     "Name: " + bug.getName() + "\n" +
                     "Developer: " + bug.getDeveloperId() + "\n" +
                     "Project: " + bug.getProjectName() + "\n\n" +
                     "Please verify the changes.";

        sendEmail(toEmail, subject, body);
    }

    // ❓ Why send reassignment emails?
    // ✅ To notify a developer that a bug has been reassigned to them
    public void sendBugReassignmentEmail(String toEmail, Bug oldBug, Bug newBug) {
        String subject = "Bug Reassigned: " + oldBug.getName();
        String body = "Bug #" + oldBug.getId() + " has been reassigned:\n\n" +
                     "From Developer: " + oldBug.getDeveloperId() + "\n" +
                     "To Developer: " + newBug.getDeveloperId() + "\n\n" +
                     "Bug Details:\n" +
                     "Name: " + oldBug.getName() + "\n" +
                     "Priority: " + oldBug.getPriority() + "\n" +
                     "Status: " + oldBug.getStatus() + "\n\n" +
                     "Please acknowledge this assignment.";

        sendEmail(toEmail, subject, body);
    }

    // ❓ What does this do?
    // ✅ Confirms to a tester that their bug report was received
    public void sendBugReportConfirmationEmail(String toEmail, Bug bug) {
        String subject = "Bug Report Received: " + bug.getName();
        String body = "Thank you for submitting bug report:\n\n" +
                     "ID: " + bug.getId() + "\n" +
                     "Name: " + bug.getName() + "\n" +
                     "Status: " + bug.getStatus() + "\n" +
                     "Assigned to: " + bug.getDeveloperId() + "\n\n" +
                     "We will notify you of any updates.";

        sendEmail(toEmail, subject, body);
    }

    // ❓ Why send password reset email?
    // ✅ To give the user their new password when reset
    public void sendPasswordResetEmail(String toEmail, String username, String newPassword) {
        String subject = "Password Reset Notification";
        String body = "Hello " + username + ",\n\n" +
                     "Your password has been reset to:\n" +
                     newPassword + "\n\n" +
                     "Please change it after your next login.\n\n" +
                     "This is an automated message - do not reply.";

        sendEmail(toEmail, subject, body);
    }

    // ❓ When is this sent?
    // ✅ After creating a user account (like welcome message)
    public void sendWelcomeEmail(String toEmail, String username, String tempPassword) {
        String subject = "Welcome to Bug Tracking System";
        String body = "Hello " + username + ",\n\n" +
                     "Your account has been created.\n\n" +
                     "Temporary password: " + tempPassword + "\n" +
                     "Please change it after first login.\n\n" +
                     "You can login at: http://your-system-url.com/login";

        sendEmail(toEmail, subject, body);
    }

    // ❓ What does this private method do?
    // ✅ It builds and sends the email message using SMTP config
    private void sendEmail(String toEmail, String subject, String body) {
        Properties props = new Properties(); // settings for email server
        props.put("mail.smtp.auth", "true"); // enable authentication
        props.put("mail.smtp.starttls.enable", "true"); // enable TLS
        props.put("mail.smtp.host", SMTP_HOST); // set host
        props.put("mail.smtp.port", SMTP_PORT); // set port

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_USERNAME, EMAIL_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session); // create email object
            message.setFrom(new InternetAddress(EMAIL_USERNAME)); // from address
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail)); // to address
            message.setSubject(subject); // subject line
            message.setText(body); // email body

            Transport.send(message); // send it
            System.out.println("Email sent successfully to " + toEmail);
        } catch (MessagingException e) {
            System.err.println("Error sending email to " + toEmail + ": " + e.getMessage());
        }
    }
}
