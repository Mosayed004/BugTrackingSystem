package views;

import enums.UserRole;
import models.Bug;
import models.User;
import services.BugService;
import services.UserService;
import services.EmailService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminFrame extends JFrame {
    private UserService userService;
    private BugService bugService;
    private EmailService emailService;
    private JTable usersTable;
    private JTable bugsTable;

    public AdminFrame(User user) {
        this.userService = new UserService();
        this.bugService = new BugService();
        this.emailService = new EmailService();
        initializeUI();
        loadUsers();
        loadBugs();
    }

    private void initializeUI() {
        setTitle("Bug Tracking System - Admin Dashboard");
        setSize(1200, 700); // زيادة حجم النافذة
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        // User Management Tab - مع تحسينات
        JPanel userPanel = new JPanel(new BorderLayout());
        usersTable = new JTable();
        JScrollPane userScroll = new JScrollPane(usersTable);

        // إضافة فلتر للأدوار
        JComboBox<UserRole> roleFilter = new JComboBox<>(UserRole.values());
        roleFilter.insertItemAt(null, 0); // إضافة خيار "All"
        roleFilter.setSelectedIndex(0);
        
        JButton filterUserBtn = new JButton("Filter Users");
        filterUserBtn.addActionListener(e -> loadUsers((UserRole) roleFilter.getSelectedItem()));

        JPanel userFilterPanel = new JPanel();
        userFilterPanel.add(new JLabel("Filter by Role:"));
        userFilterPanel.add(roleFilter);
        userFilterPanel.add(filterUserBtn);

        JPanel userControlPanel = new JPanel();
        JButton addUserBtn = new JButton("Add User");
        JButton editUserBtn = new JButton("Edit User");
        JButton deleteUserBtn = new JButton("Delete User");
        JButton resetPasswordBtn = new JButton("Reset Password");

        addUserBtn.addActionListener(e -> showUserForm(null));
        editUserBtn.addActionListener(e -> editSelectedUser());
        deleteUserBtn.addActionListener(e -> deleteSelectedUser());
        resetPasswordBtn.addActionListener(e -> resetPassword());

        userControlPanel.add(addUserBtn);
        userControlPanel.add(editUserBtn);
        userControlPanel.add(deleteUserBtn);
        userControlPanel.add(resetPasswordBtn);

        userPanel.add(userFilterPanel, BorderLayout.NORTH);
        userPanel.add(userScroll, BorderLayout.CENTER);
        userPanel.add(userControlPanel, BorderLayout.SOUTH);
        tabbedPane.addTab("Users", userPanel);

        // Bug Management Tab - مع تحسينات
        JPanel bugPanel = new JPanel(new BorderLayout());
        bugsTable = new JTable();
        JScrollPane bugScroll = new JScrollPane(bugsTable);

        // إضافة فلتر للأخطاء
        JComboBox<String> bugFilter = new JComboBox<>(new String[]{"All", "Open", "Closed", "High Priority"});
        JButton filterBugBtn = new JButton("Filter Bugs");
        filterBugBtn.addActionListener(e -> filterBugs(bugFilter.getSelectedIndex()));

        JPanel bugFilterPanel = new JPanel();
        bugFilterPanel.add(new JLabel("Filter Bugs:"));
        bugFilterPanel.add(bugFilter);
        bugFilterPanel.add(filterBugBtn);

        JPanel bugControlPanel = new JPanel();
        JButton deleteBugBtn = new JButton("Delete Bug");
        JButton viewBugBtn = new JButton("View Details");
        JButton assignBugBtn = new JButton("Reassign Bug");

        viewBugBtn.addActionListener(e -> viewBugDetails());
        deleteBugBtn.addActionListener(e -> deleteSelectedBug());
        assignBugBtn.addActionListener(e -> reassignBug());

        bugControlPanel.add(viewBugBtn);
        bugControlPanel.add(deleteBugBtn);
        bugControlPanel.add(assignBugBtn);

        bugPanel.add(bugFilterPanel, BorderLayout.NORTH);
        bugPanel.add(bugScroll, BorderLayout.CENTER);
        bugPanel.add(bugControlPanel, BorderLayout.SOUTH);
        tabbedPane.addTab("Bugs", bugPanel);

        add(tabbedPane);
    }

    private void loadUsers() {
        loadUsers(null);
    }

    private void loadUsers(UserRole roleFilter) {
        List<User> users = userService.getAllUsers();
        String[] columns = {"ID", "Username", "Email", "Role", "Last Login", "Status"};
        Object[][] rows = new Object[users.size()][6];
        
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (roleFilter != null && u.getRole() != roleFilter) {
                continue;
            }
            
            rows[i][0] = u.getId();
            rows[i][1] = u.getUsername();
            rows[i][2] = u.getEmail();
            rows[i][3] = u.getRole().toString();
            rows[i][4] = "N/A"; // يمكن استبدالها بقيمة حقيقية
            rows[i][5] = "Active"; // يمكن استبدالها بقيمة حقيقية
        }

        usersTable.setModel(new DefaultTableModel(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    private void loadBugs() {
        List<Bug> bugs = bugService.getAllBugs();
        String[] columns = {"ID", "Name", "Status", "Priority", "Project", "Tester", "Developer", "Created Date"};
        Object[][] rows = new Object[bugs.size()][8];
        
        for (int i = 0; i < bugs.size(); i++) {
            Bug b = bugs.get(i);
            rows[i][0] = b.getId();
            rows[i][1] = b.getName();
            rows[i][2] = b.getStatus().toString();
            rows[i][3] = b.getPriority().toString();
            rows[i][4] = b.getProjectName();
            
            User tester = userService.getUserById(b.getTesterId());
            User developer = userService.getUserById(b.getDeveloperId());
            
            rows[i][5] = tester != null ? tester.getUsername() : "Unknown";
            rows[i][6] = developer != null ? developer.getUsername() : "Unknown";
            rows[i][7] = b.getCreatedDate().toString();
        }

        bugsTable.setModel(new DefaultTableModel(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    private void filterBugs(int filterType) {
        // تنفيذ الفلترة حسب النوع المحدد
        // يمكن تطوير هذا الجزء حسب الحاجة
        loadBugs(); // حالياً يتم تحميل جميع الأخطاء
    }

    private void editSelectedUser() {
        int row = usersTable.getSelectedRow();
        if (row >= 0) {
            int userId = (int) usersTable.getValueAt(row, 0);
            User u = userService.getUserById(userId);
            showUserForm(u);
        } else {
            JOptionPane.showMessageDialog(this, "Please select a user to edit",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedUser() {
        int row = usersTable.getSelectedRow();
        if (row >= 0) {
            int userId = (int) usersTable.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this user?",
                    "Confirm Deletion", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (userService.deleteUser(userId)) {
                    loadUsers();
                    JOptionPane.showMessageDialog(this, "User deleted successfully.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a user to delete",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetPassword() {
        int row = usersTable.getSelectedRow();
        if (row >= 0) {
            int userId = (int) usersTable.getValueAt(row, 0);
            User user = userService.getUserById(userId);
            
            String newPassword = JOptionPane.showInputDialog(this,
                    "Enter new password for " + user.getUsername(),
                    "Reset Password", JOptionPane.PLAIN_MESSAGE);
            
            if (newPassword != null && !newPassword.isEmpty()) {
                user.setPassword(newPassword);
                if (userService.updateUser(user)) {
                    JOptionPane.showMessageDialog(this, "Password reset successfully!");
                    emailService.sendPasswordResetEmail(user.getEmail(), user.getUsername(), newPassword);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a user to reset password",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewBugDetails() {
        int row = bugsTable.getSelectedRow();
        if (row >= 0) {
            int bugId = (int) bugsTable.getValueAt(row, 0);
            Bug bug = bugService.getBugById(bugId);
            
            if (bug != null) {
                String details = String.format(
                    "Bug Details:\n\n" +
                    "ID: %d\nName: %s\nStatus: %s\nPriority: %s\n" +
                    "Project: %s\nTester: %s\nDeveloper: %s\n" +
                    "Created: %s\nDescription: %s",
                    bug.getId(), bug.getName(), bug.getStatus(), bug.getPriority(),
                    bug.getProjectName(), bug.getTesterName(), bug.getDeveloperName(),
                    bug.getCreatedDate(), bug.getDescription()
                );
                
                JOptionPane.showMessageDialog(this, details, "Bug Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a bug to view",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedBug() {
        int row = bugsTable.getSelectedRow();
        if (row >= 0) {
            int bugId = (int) bugsTable.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this bug?",
                    "Confirm Deletion", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (bugService.deleteBug(bugId)) {
                    loadBugs();
                    JOptionPane.showMessageDialog(this, "Bug deleted successfully.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a bug to delete",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reassignBug() {
        int row = bugsTable.getSelectedRow();
        if (row >= 0) {
            int bugId = (int) bugsTable.getValueAt(row, 0);
            Bug bug = bugService.getBugById(bugId);
            
            if (bug != null) {
                // عرض قائمة المطورين للاختيار
                List<User> developers = userService.getUsersByRole(UserRole.DEVELOPER);
                JComboBox<User> developerCombo = new JComboBox<>();
                developers.forEach(developerCombo::addItem);
                
                int result = JOptionPane.showConfirmDialog(this,
                        developerCombo, "Select Developer to Assign",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                
                if (result == JOptionPane.OK_OPTION) {
                    User selectedDev = (User) developerCombo.getSelectedItem();
                    bug.setDeveloperId(selectedDev.getId());
                    if (bugService.updateBug(bug)) {
                        JOptionPane.showMessageDialog(this, 
                                "Bug reassigned to " + selectedDev.getUsername());
                        loadBugs();
                        emailService.sendBugAssignmentEmail(selectedDev.getEmail(), bug);
                    }
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a bug to reassign",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showUserForm(User user) {
        JDialog dialog = new JDialog(this, user == null ? "Add User" : "Edit User", true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField usernameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();
        JComboBox<UserRole> roleBox = new JComboBox<>(UserRole.values());

        if (user != null) {
            usernameField.setText(user.getUsername());
            emailField.setText(user.getEmail());
            roleBox.setSelectedItem(user.getRole());
        }

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmPasswordField);
        panel.add(new JLabel("Role:"));
        panel.add(roleBox);

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            UserRole role = (UserRole) roleBox.getSelectedItem();

            if (username.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Username and email are required", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (user == null && (password.isEmpty() || !password.equals(confirmPassword))) {
                JOptionPane.showMessageDialog(dialog, "Passwords do not match or are empty", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (user == null) {
                User newUser = new User(0, username, password, email, role);
                if (userService.addUser(newUser)) {
                    loadUsers();
                    dialog.dispose();
                    emailService.sendWelcomeEmail(email, username, password);
                } else {
                    JOptionPane.showMessageDialog(dialog, 
                            "Username or email already exists", 
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                user.setUsername(username);
                user.setEmail(email);
                if (!password.isEmpty() && password.equals(confirmPassword)) {
                    user.setPassword(password);
                }
                user.setRole(role);
                if (userService.updateUser(user)) {
                    loadUsers();
                    dialog.dispose();
                }
            }
        });

        panel.add(new JLabel());
        panel.add(saveBtn);
        dialog.add(panel);
        dialog.setVisible(true);
    }
}