package models;

import enums.BugPriority;
import enums.BugStatus;
import enums.BugType;

import java.io.Serializable;
import java.util.Date;

// This class represents a Bug (an issue or error) in the system
public class Bug implements Serializable {

    // === Fields ===
    private int id; // Unique bug ID
    private String name; // Short title for the bug
    private BugType type; // Type of bug (e.g., UI, Logic, etc.)
    private BugPriority priority; // Priority (Low, Medium, High, Critical)
    private String description; // Detailed explanation of the bug
    private String stepsToReproduce; // How to reproduce the bug step-by-step
    private Date createdDate; // When the bug was reported
    private BugStatus status; // Current status (NEW, IN_PROGRESS, etc.)
    private int testerId; // ID of the tester who reported the bug
    private int developerId; // ID of the developer assigned to fix it
    private String projectName; // Project this bug belongs to

    // Optional: Just for showing names in UI (not required in DB)
    private String testerName; // Name of tester (display only)
    private String developerName; // Name of developer (display only)

    private String screenshotPath; // Path to the attached screenshot file

    // === Constructor ===
    // Creates a bug object with all required data
    public Bug(int id, String name, BugType type, BugPriority priority, String description,
               String stepsToReproduce, Date createdDate, BugStatus status,
               int testerId, int developerId, String projectName, String screenshotPath) {

        this.id = id; // Set bug ID
        this.name = name; // Set name/title
        this.type = type; // Set bug type
        this.priority = priority; // Set priority level
        this.description = description; // Set description
        this.stepsToReproduce = stepsToReproduce; // Set how to reproduce
        this.createdDate = createdDate; // Set the creation date
        this.status = status; // Set current status
        this.testerId = testerId; // Set tester ID
        this.developerId = developerId; // Set developer ID
        this.projectName = projectName; // Set project name
        this.screenshotPath = screenshotPath; // Set screenshot path
    }

    // === Getters and Setters ===
    // These allow reading and updating each field from outside this class

    public int getId() { return id; } // Return bug ID
    public void setId(int id) { this.id = id; } // Update bug ID

    public String getName() { return name; } // Return bug name
    public void setName(String name) { this.name = name; } // Update name

    public BugType getType() { return type; } // Return bug type
    public void setType(BugType type) { this.type = type; } // Update type

    public BugPriority getPriority() { return priority; } // Return priority
    public void setPriority(BugPriority priority) { this.priority = priority; } // Update priority

    public String getDescription() { return description; } // Return description
    public void setDescription(String description) { this.description = description; } // Update description

    public String getStepsToReproduce() { return stepsToReproduce; } // Return steps
    public void setStepsToReproduce(String stepsToReproduce) { this.stepsToReproduce = stepsToReproduce; } // Update steps

    public Date getCreatedDate() { return createdDate; } // Return date
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; } // Update date

    public BugStatus getStatus() { return status; } // Return bug status
    public void setStatus(BugStatus status) { this.status = status; } // Update status

    public int getTesterId() { return testerId; } // Return tester ID
    public void setTesterId(int testerId) { this.testerId = testerId; } // Update tester ID

    public int getDeveloperId() { return developerId; } // Return developer ID
    public void setDeveloperId(int developerId) { this.developerId = developerId; } // Update developer ID

    public String getProjectName() { return projectName; } // Return project name
    public void setProjectName(String projectName) { this.projectName = projectName; } // Update project name

    public String getTesterName() { return testerName; } // Return tester name (display only)
    public void setTesterName(String testerName) { this.testerName = testerName; } // Update tester name

    public String getDeveloperName() { return developerName; } // Return developer name (display only)
    public void setDeveloperName(String developerName) { this.developerName = developerName; } // Update developer name

    public String getScreenshotPath() { return screenshotPath; } // Return screenshot path
    public void setScreenshotPath(String screenshotPath) { this.screenshotPath = screenshotPath; } // Update screenshot path
}
