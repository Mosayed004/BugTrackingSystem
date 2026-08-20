package views;

import models.Bug;
import models.User;
import services.BugService;
import services.UserService;
import services.FileService;
import enums.*;
import javax.swing.*;
import javax.swing.filechooser.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.io.IOException;

public class TesterFrame extends JFrame {
    private User currentUser;
    private BugService bugService;
    private UserService userService;
    private FileService fileService;
    
    // Components
    private JTable bugsTable;
    private JComboBox<BugType> typeComboBox;
    private JComboBox<BugPriority> priorityComboBox;
    private JTextField nameField, projectField, descriptionField, stepsField;
    private JButton attachScreenshotButton;
    private String screenshotPath;

    public TesterFrame(User user) {
        this.currentUser = user;
        this.bugService = new BugService();
        this.userService = new UserService();
        this.fileService = new FileService();
        setupUI();
        loadBugsData();
        loadDevelopersList();
    }

    private void setupUI() {
        setTitle("Bug Tracking System - Tester Dashboard");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main Panel with Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Tab 1: Report Bug
        JPanel reportPanel = createReportPanel();
        tabbedPane.addTab("Report Bug", reportPanel);
        
        // Tab 2: View Bugs
        JPanel viewPanel = createViewPanel();
        tabbedPane.addTab("View Bugs", viewPanel);

        add(tabbedPane);
    }

    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Form Fields
        addFormField(panel, gbc, "Bug Name:", nameField = new JTextField(20));
        addFormField(panel, gbc, "Bug Type:", typeComboBox = new JComboBox<>(BugType.values()));
        addFormField(panel, gbc, "Priority:", priorityComboBox = new JComboBox<>(BugPriority.values()));
        addFormField(panel, gbc, "Description:", descriptionField = new JTextField(20));
        addFormField(panel, gbc, "Steps to Reproduce:", stepsField = new JTextField(20));
        addFormField(panel, gbc, "Project Name:", projectField = new JTextField(20));
        
        // Screenshot Button
        attachScreenshotButton = new JButton("Attach Screenshot");
        attachScreenshotButton.addActionListener(e -> attachScreenshot());
        gbc.gridx = 1;
        panel.add(attachScreenshotButton, gbc);

        // Submit Button
        JButton submitButton = new JButton("Submit Bug");
        submitButton.addActionListener(e -> submitBug());
        gbc.gridy++;
        panel.add(submitButton, gbc);

        return panel;
    }

    private JPanel createViewPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"ID", "Name", "Type", "Priority", "Status", "Project", "Assigned To"};
        bugsTable = new JTable(new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        panel.add(new JScrollPane(bugsTable), BorderLayout.CENTER);
        return panel;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, String label, JComponent field) {
        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void loadBugsData() {
        DefaultTableModel model = (DefaultTableModel) bugsTable.getModel();
        model.setRowCount(0);
        
        List<Bug> bugs = bugService.getBugsByTester(currentUser.getId());
        for (Bug bug : bugs) {
            model.addRow(new Object[]{
                bug.getId(),
                bug.getName(),
                bug.getType(),
                bug.getPriority(),
                bug.getStatus(),
                bug.getProjectName(),
                userService.getUserById(bug.getDeveloperId()).getUsername()
            });
        }
    }

    private void loadDevelopersList() {
        // Implementation for developer combo box
    }

    private void attachScreenshot() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter(
            "Image Files", "jpg", "jpeg", "png", "gif"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fileChooser.getSelectedFile();
                screenshotPath = "data/screenshots/" + file.getName();
                Files.createDirectories(Paths.get("data/screenshots/"));
                Files.copy(file.toPath(), Paths.get(screenshotPath), StandardCopyOption.REPLACE_EXISTING);
                attachScreenshotButton.setText("Screenshot Attached");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving screenshot: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void submitBug() {
        if (validateBugForm()) {
            Bug bug = createBugObject();
            if (bugService.createBug(bug)) {  // التعديل هنا: استخدام bugService بدلاً من BugService
                JOptionPane.showMessageDialog(this, "Bug reported successfully!");
                resetForm();
                loadBugsData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to report bug!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean validateBugForm() {
        // Add validation logic
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Bug name is required!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private Bug createBugObject() {
        return new Bug(
            bugService.getAllBugs().size() + 1,
            nameField.getText(),
            (BugType) typeComboBox.getSelectedItem(),
            (BugPriority) priorityComboBox.getSelectedItem(),
            descriptionField.getText(),
            stepsField.getText(),
            new Date(),
            BugStatus.OPEN,
            currentUser.getId(),
            getSelectedDeveloperId(),
            projectField.getText(),
            screenshotPath
        );
    }

    private int getSelectedDeveloperId() {
        // Implementation to get selected developer ID
        return 1; // placeholder
    }

    private void resetForm() {
        nameField.setText("");
        descriptionField.setText("");
        stepsField.setText("");
        projectField.setText("");
        screenshotPath = null;
        attachScreenshotButton.setText("Attach Screenshot");
    }
}