/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.email_notification_app;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollBar;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import javax.swing.JFileChooser;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JScrollPane;


/**
 *  This is a small desktop application for sending.
 * 1. Enter sender and recipient details
 * 2. Write a subject and message body
 * 3. Configure SMTP server settings
 * 4. Add File attachments
 * 5. Test the SMTP connection before sending

 * @author Leveno
 */

public class Email_Notification_App {

   // Main window of the application
    private final JFrame frame;
    
    // Input fields for email details and SMTP settings
    private final JTextField fromEmailField;
    private final JPasswordField passwordField;
    private final JTextField toEmailField;
    private final JTextField subjectField;
    private final JTextArea bodyArea;
    private final JTextField hostField;
    private final JTextField portField;
    
    //Checkboxes to choose email security options
    private final JCheckBox tlsCheck;
    private final JCheckBox sslCheck;
    
    // Label at the bottom used to show progress or errors
    private final JLabel statusLabel;
    
    //Model stores the actual list data, JList show that data on the screen
    private final DefaultListModel<File> attachmentListModel;
    private final JList<File> attachmentList;
    
    /**
     * Creates the window and all UI components used by the app
     */
    
    public Email_Notification_App(){
        frame = new JFrame("Email Notification App");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        
        fromEmailField = new JTextField(25);
        passwordField = new JPasswordField(25);
        toEmailField = new JTextField(25);
        subjectField = new JTextField(25);
        bodyArea = new JTextArea(8, 40);
        hostField = new JTextField("smtp.gmail.com", 18);
        portField = new JTextField("587", 6);
        tlsCheck = new JCheckBox("STARTTLS", true);
        sslCheck = new JCheckBox("SSL", false);
        statusLabel = new JLabel("Ready.");
        
        attachmentListModel = new DefaultListModel<>();
        attachmentList = new JList<>(attachmentListModel);
        attachmentList.setVisibleRowCount(5);
        
        frame.add(buildFormPanel(), BorderLayout.CENTER);
        frame.add(buildBottomPanel(), BorderLayout.SOUTH);
        
        frame.pack();
        frame.setLocationRelativeTo(null);
    }
    
    
    /**
     * Builds the main form shown in the center of the window
     * 
     * This form collects:
     * - sender email and password
     * - recipient email
     * - subject and message body
     * - SMTP host/port
     * - security options
     * - attachments
     */
    private JPanel buildFormPanel(){
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        
        //GridBagLayout uses GridBagConstraints to decide where each component goes.
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        addRow(panel, c, row++, "Your Email", fromEmailField);
        addRow(panel, c, row++, "App Password", passwordField);
        addRow(panel, c, row++, "Recipient Email", toEmailField);
        addRow(panel, c, row++, "Subject", subjectField);
        
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 1;
        panel.add(new JLabel("Body"), c);
        
        c.gridx = 1;
        c.gridy = row++;
        c.gridwidth = 2;
        JScrollPane bodyScroll = new JScrollPane(bodyArea);
        bodyScroll.setPreferredSize(new Dimension(420, 160));
        panel.add(bodyScroll, c);
        
        c.gridwidth = 1;
        addRow(panel, c, row++, "SMTP Host", hostField);
        addRow(panel, c, row++, "SMTP Port", portField);
        
        c.gridx = 0;
        c.gridy = row;
        panel.add(new JLabel("Security"), c);
        
        c.gridx = 1;
        JPanel securityPanel = new JPanel();
        securityPanel.add(tlsCheck);
        securityPanel.add(sslCheck);
        panel.add(securityPanel, c);
        row++;
        
        c.gridx = 0;
        c.gridy = row;
        panel.add(new JLabel("Attachments"), c);
        
        c.gridx = 1;
        c.gridwidth = 2;
        JPanel attachPanel = new JPanel(new BorderLayout(8, 8));
        attachPanel.add(new JScrollPane(attachmentList), BorderLayout.CENTER);
        attachPanel.add(buildAttachmentButtons(), BorderLayout.EAST);
        panel.add(attachPanel, c);
        row++;
        
        return panel;
    }
    
    
    /**
     * Creates the buttons for managing attachments
     * "Add" opens a file picker, and "Remove" deletes the selected items.
     * 
     */
    
    private JPanel buildAttachmentButtons(){
        JPanel panel = new JPanel();
        JButton addButton = new JButton("Add");
        JButton removeButton = new JButton("Remove");
        
        addButton.addActionListener(e -> onAddAttachment());
        removeButton.addActionListener(e -> onRemoveAttachment());
        
        panel.add(addButton);
        panel.add(removeButton);
        return panel;
    }
    
    
    /**
     * Builds the bottom part of the window
     * It contains the status label and the main action buttons
     */
    
    private JPanel buildBottomPanel(){
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        
        JButton sendButton = new JButton("Send Email");
        sendButton.addActionListener(e -> onSend(sendButton));
        
        JButton testButton = new JButton("Test SMPT");
        testButton.addActionListener(e -> onTest(testButton));
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(testButton);
        buttonPanel.add(sendButton);
        
        panel.add(statusLabel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.EAST);
        return panel;
    }
    
    
    /**
     * Adds one row to the form: a text label on the left and a field on the right.
     * 
     */
    private void addRow(JPanel panel, GridBagConstraints c, int row, String label, java.awt.Component field){
        c.gridx = 0;
        c.gridy = row;
        panel.add(new JLabel(label), c);
        
        c.gridx = 1;
        c.gridy = row;
        panel.add(field, c);
    }
    
    
    /**
     * Opens a file chooser so the user can select one or more attachments.
     * Files that are already in the list are not added again.
     */
    private void onAddAttachment(){
        JFileChooser chooser = new JFileChooser();
        chooser.setMultiSelectionEnabled(true);
        
        int result = chooser.showOpenDialog(frame);
        if(result != JFileChooser.APPROVE_OPTION){
            return;
        }
        
        // Store existing file paths so we can avoid adding duplicates.
        Set<String> existing = new HashSet<>();
        for(int i=0; i<attachmentListModel.size(); i++){
            existing.add(attachmentListModel.get(i).getAbsolutePath());
        }
        
        for(File file : chooser.getSelectedFiles()){
            if(!existing.contains(file.getAbsolutePath())){
                attachmentListModel.addElement(file);
            }
        }
    }
    
    
    /**
     * Removes the selected attachments from the list.
     */
    private void onRemoveAttachment(){
        int[] indices = attachmentList.getSelectedIndices();
        if(indices.length == 0){
            return ;
        }
        
        //Remove from the end so earlier indexes do not shift while removing
        for(int i = indices.length-1; i>=0; i--){
            attachmentListModel.remove(indices[i]);
        }
    }
    
    /**
     * Reads the values from the form, checks the required fields and send the email in the background
     * We use SwingWorker here because sending email can take time
     */
    
    private void onSend(JButton sendButton){
        String from = fromEmailField.getText().trim();
        String to = toEmailField.getText().trim();
        String subject = subjectField.getText().trim();
        String body = bodyArea.getText();
        String host = hostField.getText().trim();
        String port = portField.getText().trim();
        char[] password = passwordField.getPassword();
        
        if(from.isEmpty() || to.isEmpty() || host.isEmpty() || port.isEmpty()){
            JOptionPane.showMessageDialog(frame, "Please fill the email, recipient, host and port.",
                    "Missing Info.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        sendButton.setEnabled(false);
        statusLabel.setText("Sending...");
        
        // Run the email sending code on a background thread
        SwingWorker<Void, Void> worker = new SwingWorker<>(){
            @Override
            protected Void doInBackground() throws Exception{
                sendEmail(from, new String(password), to, subject, body, host, port);
                return null;
            }
            
            @Override
            protected void done(){
                sendButton.setEnabled(true);
                try{
                    //get() re-throws any exception that happened in doInBackground()
                    get();
                    statusLabel.setText("Sent Successfully");
                }catch(Exception ex){
                    statusLabel.setText("Failed to send");
                    JOptionPane.showMessageDialog(frame, 
                            "Failed to send email: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        
        worker.execute();
    }
    
    /**
     * Tests whether the SMTP server settings work
     * It only tries to connect and log in to the SMTP server using the entered details
     */
    
    private void onTest(JButton testButton){
        String from = fromEmailField.getText().trim();
        String host = hostField.getText().trim();
        String port = portField.getText().trim();
        char[] password = passwordField.getPassword();
        
        if(from.isEmpty() || host.isEmpty() || port.isEmpty()){
            JOptionPane.showMessageDialog( frame, "Please fill the email, host and port",
                    "Missing Info.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        testButton.setEnabled(false);
        statusLabel.setText("Testing SMTP...");
        
        // Run the SMTP test on a background thread
        SwingWorker<Void, Void> worker = new SwingWorker<>(){
            @Override
            protected Void doInBackground() throws Exception{
                testSmtp(from, new String(password), host, port);
                return null;
            }
            
            @Override
            protected void done(){
                testButton.setEnabled(true);
                try{
                    // get() tells us whether the background work succeeded or failed
                    get();
                    statusLabel.setText("SMTP test succeeded");
                }catch(Exception ex){
                    statusLabel.setText("SMTP test failed");
                    JOptionPane.showMessageDialog( frame,
                            "SMTP test failed: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        
        worker.execute();
    }
    
    
    /**
     * Creates and sends the actual email
     * 
     * Steps:
     * 1. Build SMTP settings
     * 2.  Create a mail session with login details
     * 3. Create the email message
     * 4. Add the text body
     * 5. Add any attachments
     * 6. Send the message
     */
    
    private void sendEmail(String from, String password, String to, String subject,
            String body, String host, String port) throws MessagingException{
        
        Properties props = new Properties();
        
        //Tell Jakarta Mail how to connect to the SMTP server
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);
        
        if(tlsCheck.isSelected()){
            props.put("mail.smtp.starttls.enable", "true");
        }
        if(sslCheck.isSelected()){
            props.put("mail.smtp.ssl.enable", "true");
        }
        
        //Session represents the mail configuration and authentication details.
        Session session = Session.getInstance(props, new Authenticator(){
            @Override
            protected PasswordAuthentication getPasswordAuthentication(){
                return new PasswordAuthentication(from, password);
            }
        });
        
        // create the mail message and fill in the basic fields
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject.isEmpty() ? "Notification" : subject);
        
        // Multipart lets us send text and attachements together in one email
        MimeMultipart multipart = new MimeMultipart();
        
        // First part : the plain text message body
        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(body == null ? "" : body);
        multipart.addBodyPart(textPart);
        
        //Add each selected file as an attachment
        for(int i=0; i<attachmentListModel.size(); i++){
            File file = attachmentListModel.get(i);
            MimeBodyPart attachPart = new MimeBodyPart();
            try{
                attachPart.attachFile(file);
            }catch(IOException ex){
                // Log the problem so it can be investigated if attachment loading fails
                Logger.getLogger(Email_Notification_App.class.getName()).log(Level.SEVERE, null, ex);
            }
            
            multipart.addBodyPart(attachPart);
        }
        
        message.setContent(multipart);
        
        //Send the message using the SMTP settings from the session
        Transport.send(message);
    }
    
    
    /**
     * Connects to the SMTP server to check whether login works.
     * It only verifies the server, port, email, and password
     */
    
    private void testSmtp(String from, String password, String host, String port) throws MessagingException{
        Properties props = new Properties();
        
        //Basic connection settings for the SMTP server
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);
        
        if(tlsCheck.isSelected()){
            props.put("mail.smtp.starttls.enable", "true");
        }
        
        if(sslCheck.isSelected()){
            props.put("mail.smtp.ssl.enable", "true");
        }
        
        
        //Create a session and then open a transport connection manually
        Session session = Session.getInstance(props);
        Transport transport = session.getTransport("smtp");
        try{
            transport.connect(host, Integer.parseInt(port), from, password);
        }finally{
            try{
                transport.close();
            }catch(MessagingException ignored){
                // if closing fails after the test, we safely ignore it here
            }
        }
    }
    
    
    /**
     * Makes the application window visible to the user
     */
    public void show(){
        frame.setVisible(true);
    }
    
    
    /**
     * SwingUtilities.invokeLater() makes sure the UI is created on Swing's UI thread
     */
    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> new Email_Notification_App().show());
    }
}
