package views;

import models.Bug;
import models.User;
import services.BugService;
import services.UserService;
import enums.BugStatus;
import enums.UserRole;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class ProjectManagerFrame extends JFrame {
    private JTable bugsTable;
    private JTable performanceTable;
    private BugService bugService;
    private UserService userService;

    public ProjectManagerFrame(User user) {
        this.bugService = new BugService();
        this.userService = new UserService();
        initializeUI();
        loadBugs();
        loadPerformanceData();
    }

    private void initializeUI() {
        setTitle("Bug Tracking System - Project Manager Dashboard");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        // Bugs Tab
        JPanel bugsPanel = new JPanel(new BorderLayout());
        
        // Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Filter by Status:"));
        
        JComboBox<BugStatus> statusFilter = new JComboBox<>(BugStatus.values());
        statusFilter.insertItemAt(null, 0);
        statusFilter.setSelectedIndex(0);
        filterPanel.add(statusFilter);
        
        JButton filterButton = new JButton("Filter");
        filterButton.addActionListener(e -> loadBugs((BugStatus)statusFilter.getSelectedItem()));
        filterPanel.add(filterButton);
        
        bugsPanel.add(filterPanel, BorderLayout.NORTH);

        // Bugs Table
        String[] bugColumns = {"ID", "Name", "Type", "Priority", "Status", "Project", "Tester", "Developer", "Created Date"};
        bugsTable = new JTable(new DefaultTableModel(bugColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        bugsPanel.add(new JScrollPane(bugsTable), BorderLayout.CENTER);
        tabbedPane.addTab("All Bugs", bugsPanel);

        // Performance Tab
        JPanel perfPanel = new JPanel(new BorderLayout());
        
        String[] perfColumns = {"User", "Role", "Open Bugs", "Closed Bugs", "Reopened Bugs", "Fixed Bugs", "Performance", "Avg Resolution Time"};
        performanceTable = new JTable(new DefaultTableModel(perfColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 6 ? String.class : Object.class;
            }
        });
        
        // Set custom renderer for performance table
        performanceTable.setDefaultRenderer(Object.class, new PerformanceTableCellRenderer());
        
        JButton refreshButton = new JButton("Refresh Data");
        refreshButton.addActionListener(e -> loadPerformanceData());
        
        perfPanel.add(new JScrollPane(performanceTable), BorderLayout.CENTER);
        perfPanel.add(refreshButton, BorderLayout.SOUTH);
        tabbedPane.addTab("Performance", perfPanel);

        add(tabbedPane);
    }

    private void loadBugs() {
        loadBugs(null);
    }

    private void loadBugs(BugStatus statusFilter) {
        DefaultTableModel model = (DefaultTableModel) bugsTable.getModel();
        model.setRowCount(0); // Clear existing data

        List<Bug> bugs = bugService.getAllBugs();
        for (Bug bug : bugs) {
            if (statusFilter != null && bug.getStatus() != statusFilter) {
                continue;
            }

            User tester = userService.getUserById(bug.getTesterId());
            User developer = userService.getUserById(bug.getDeveloperId());

            model.addRow(new Object[]{
                bug.getId(),
                bug.getName(),
                bug.getType().toString(),
                bug.getPriority().toString(),
                bug.getStatus().toString(),
                bug.getProjectName(),
                tester != null ? tester.getUsername() : "Unknown",
                developer != null ? developer.getUsername() : "Unknown",
                bug.getCreatedDate().toString()
            });
        }
    }

    private void loadPerformanceData() {
        DefaultTableModel model = (DefaultTableModel) performanceTable.getModel();
        model.setRowCount(0); // Clear existing data

        List<User> users = userService.getAllUsers();
        users.removeIf(u -> u.getRole() != UserRole.DEVELOPER && u.getRole() != UserRole.TESTER);

        for (User user : users) {
            int openBugs = bugService.countBugsByUserAndStatus(user.getId(), BugStatus.OPEN);
            int closedBugs = bugService.countBugsByUserAndStatus(user.getId(), BugStatus.CLOSED);
            int reopenedBugs = bugService.countBugsByUserAndStatus(user.getId(), BugStatus.REOPENED);
            int fixedBugs = bugService.countBugsByUserAndStatus(user.getId(), BugStatus.FIXED);
            
            double totalBugs = openBugs + closedBugs + reopenedBugs + fixedBugs;
            double performance = totalBugs > 0 ? 
                (closedBugs + fixedBugs) / totalBugs : 0.0;

            model.addRow(new Object[]{
                user.getUsername(),
                user.getRole().toString(),
                openBugs,
                closedBugs,
                reopenedBugs,
                fixedBugs,
                String.format("%.2f%%", performance * 100),
                calculateAvgResolutionTime(user.getId())
            });
        }
    }

    private String calculateAvgResolutionTime(int userId) {
        // Implementation would go here
        return "N/A";
    }

    // Custom cell renderer for performance table
    private static class PerformanceTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected && column == 6) { // Performance column
                try {
                    String perfStr = value.toString().replace("%", "");
                    double perf = Double.parseDouble(perfStr);
                    
                    if (perf > 70) {
                        c.setBackground(new Color(200, 255, 200)); // Light green
                    } else if (perf > 40) {
                        c.setBackground(new Color(255, 255, 200)); // Light yellow
                    } else {
                        c.setBackground(new Color(255, 200, 200)); // Light red
                    }
                } catch (NumberFormatException e) {
                    c.setBackground(table.getBackground());
                }
            } else {
                c.setBackground(table.getBackground());
            }
            
            setHorizontalAlignment(SwingConstants.CENTER);
            return c;
        }
    }
}