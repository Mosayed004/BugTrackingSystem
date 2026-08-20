package views;

import models.Bug;
import models.User;
import services.BugService;
import services.UserService;
import enums.BugStatus;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DeveloperFrame extends JFrame {
    private User currentUser;
    private BugService bugService;
    private UserService userService;
    private JTable bugsTable;
    private JComboBox<BugStatus> filterCombo;

    public DeveloperFrame(User user) {
        this.currentUser = user;
        this.bugService = new BugService();
        this.userService = new UserService();
        initializeUI();
        loadBugs(null);
    }

    private void initializeUI() {
        setTitle("Bug Tracking System - Developer Dashboard");
        setSize(1000, 600); // زيادة حجم النافذة
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // 1. فلتر حسب الحالة
        controlPanel.add(new JLabel("Filter by Status:"));
        filterCombo = new JComboBox<>(BugStatus.values());
        filterCombo.insertItemAt(null, 0); // لعرض جميع الحالات
        filterCombo.addActionListener(e -> {
            BugStatus selectedStatus = (BugStatus) filterCombo.getSelectedItem();
            loadBugs(selectedStatus);
        });
        controlPanel.add(filterCombo);

        // 2. جدول الأخطاء مع تفاصيل موسعة
        String[] columnNames = {"ID", "Name", "Type", "Priority", "Status", "Project", "Tester", "Created Date"};
        bugsTable = new JTable(new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        JScrollPane scrollPane = new JScrollPane(bugsTable);

        // 3. لوحة التحكم بالحالة
        JPanel statusPanel = new JPanel();
        JComboBox<BugStatus> statusComboBox = new JComboBox<>(BugStatus.values());
        JButton updateButton = new JButton("Update Status");
        JButton detailsButton = new JButton("View Details");

        updateButton.addActionListener(e -> updateBugStatus(statusComboBox));
        detailsButton.addActionListener(e -> showBugDetails());

        statusPanel.add(new JLabel("Update Status:"));
        statusPanel.add(statusComboBox);
        statusPanel.add(updateButton);
        statusPanel.add(detailsButton);

        // ترتيب المكونات
        mainPanel.add(controlPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(statusPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private void loadBugs(BugStatus statusFilter) {
        DefaultTableModel model = (DefaultTableModel) bugsTable.getModel();
        model.setRowCount(0);

        List<Bug> bugs = bugService.getBugsByDeveloper(currentUser.getId());
        for (Bug bug : bugs) {
            if (statusFilter != null && bug.getStatus() != statusFilter) {
                continue;
            }

            User tester = userService.getUserById(bug.getTesterId());
            model.addRow(new Object[]{
                bug.getId(),
                bug.getName(),
                bug.getType().toString(),
                bug.getPriority().toString(),
                bug.getStatus().toString(),
                bug.getProjectName(),
                tester != null ? tester.getUsername() : "Unknown",
                bug.getCreatedDate().toString()
            });
        }
    }

    private void updateBugStatus(JComboBox<BugStatus> statusComboBox) {
        int selectedRow = bugsTable.getSelectedRow();
        if (selectedRow >= 0) {
            int bugId = (int) bugsTable.getValueAt(selectedRow, 0);
            BugStatus newStatus = (BugStatus) statusComboBox.getSelectedItem();
            Bug bug = bugService.getBugById(bugId);

            if (bug == null) {
                JOptionPane.showMessageDialog(this, "Bug not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (bug.getStatus() == BugStatus.CLOSED) {
                JOptionPane.showMessageDialog(this,
                    "Cannot update status of a closed bug.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            bugService.updateBugStatus(bugId, newStatus, currentUser.getId());
            loadBugs((BugStatus) filterCombo.getSelectedItem());

            JOptionPane.showMessageDialog(this,
                String.format("Status updated to: %s\n\nBug ID: %d\nName: %s",
                    newStatus, bug.getId(), bug.getName()),
                "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                "Please select a bug first!",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showBugDetails() {
        int selectedRow = bugsTable.getSelectedRow();
        if (selectedRow >= 0) {
            int bugId = (int) bugsTable.getValueAt(selectedRow, 0);
            Bug bug = bugService.getBugById(bugId);

            if (bug != null) {
                String details = String.format(
                    "<html><b>Bug Details:</b><br><br>" +
                    "<b>ID:</b> %d<br>" +
                    "<b>Name:</b> %s<br>" +
                    "<b>Type:</b> %s<br>" +
                    "<b>Priority:</b> %s<br>" +
                    "<b>Status:</b> %s<br>" +
                    "<b>Project:</b> %s<br>" +
                    "<b>Tester:</b> %s<br>" +
                    "<b>Created Date:</b> %s<br><br>" +
                    "<b>Description:</b><br>%s<br><br>" +
                    "<b>Steps to Reproduce:</b><br>%s",
                    bug.getId(), bug.getName(), bug.getType(),
                    bug.getPriority(), bug.getStatus(), bug.getProjectName(),
                    bug.getTesterName(), bug.getCreatedDate(),
                    bug.getDescription(), bug.getStepsToReproduce()
                );

                JLabel label = new JLabel(details);
                label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                JOptionPane.showMessageDialog(this, label, "Bug Details", JOptionPane.PLAIN_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                "Please select a bug first!",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}