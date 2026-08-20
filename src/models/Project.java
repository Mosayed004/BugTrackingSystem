package models; // defines the package name

import java.io.Serializable; // to allow saving/loading the object as a file
import java.time.LocalDate; // used to store start and end dates
import java.time.format.DateTimeFormatter; // to format dates in readable way
import java.util.ArrayList; // used to create lists
import java.util.List; // interface for lists
import java.util.Objects; // utility class for null checks and comparison

// This class represents a project in the system
// ❓ Why do we implement Serializable?
// ✅ So we can save Project objects to a file or send them over a network.
public class Project implements Serializable {

    private static final long serialVersionUID = 1L; // required for Serializable interface
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // ❓ Why use DateTimeFormatter?
    // ✅ To format LocalDate into readable strings like 2023-12-15. // format for showing dates

    // Project properties
    private int id; // unique ID for the project
    private String name; // project name
    // ❓ Why make name required in constructor?
    // ✅ Every project must have a name. We use requireNonNull to ensure that.
    private String description; // project description
    private LocalDate startDate; // when the project starts
    private LocalDate endDate; // when the project is expected to end
    private List<Integer> teamMembers; // IDs of users assigned to this project
    // ❓ Why store user IDs not User objects?
    // ✅ It's simpler and avoids deep object nesting or circular references.
    private ProjectStatus status; // current status of the project
    private String clientName; // who the project is for
    private List<String> tags; // custom tags like "urgent", "external"

    // Constructor to create a new Project object
    public Project(int id, String name, String description, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "Project name cannot be null"); // ❓ Why requireNonNull here?
        // ✅ To avoid NullPointerException and enforce that name is always provided. // name must not be null
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.teamMembers = new ArrayList<>(); // create empty list
        this.status = ProjectStatus.ACTIVE; // default status is active
        this.tags = new ArrayList<>(); // create empty tag list
    }

    // Check if the project is overdue (after end date and not completed)
    public boolean isOverdue() {
        return endDate != null && LocalDate.now().isAfter(endDate) && !isCompleted(); // ❓ What does isOverdue() check?
        // ✅ It checks if today is past endDate and project is not completed.
    }

    // Check if status is ACTIVE
    public boolean isActive() {
        return status == ProjectStatus.ACTIVE;
    }

    // Check if status is COMPLETED
    public boolean isCompleted() {
        return status == ProjectStatus.COMPLETED;
    }

    // Add a user to team if not already in the list
    public boolean addTeamMember(int userId) {
        if (!teamMembers.contains(userId)) {
            return teamMembers.add(userId);
        }
        return false;
    }

    // Remove user from team
    public boolean removeTeamMember(int userId) {
        return teamMembers.remove((Integer) userId); // cast to avoid index-based removal
    }

    // Check if a user is in the team
    public boolean hasTeamMember(int userId) {
        return teamMembers.contains(userId);
    }

    // Add a tag if not already in the list
    public void addTag(String tag) {
        if (!tags.contains(tag)) {
            tags.add(tag);
        }
    }

    // Remove a tag from list
    public boolean removeTag(String tag) {
        return tags.remove(tag);
    }

    // Check if a tag exists
    public boolean hasTag(String tag) {
        return tags.contains(tag);
    }

    // Getters and setters for fields
    public int getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "Project name cannot be null");
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public List<Integer> getTeamMembers() { return new ArrayList<>(teamMembers); } // return a copy for safety

    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public List<String> getTags() { return new ArrayList<>(tags); }

    // toString for printing project info clearly
    @Override
    // ❓ Why override toString()?
    // ✅ To make Project objects readable when printed in logs or tables.
    public String toString() {
        return String.format("%s (ID: %d, Status: %s)", name, id, status);
    }

    // Format start date for display
    public String getFormattedStartDate() {
        return startDate != null ? startDate.format(DATE_FORMATTER) : "N/A";
    }

    // Format end date for display
    public String getFormattedEndDate() {
        return endDate != null ? endDate.format(DATE_FORMATTER) : "N/A";
    }

    // Get duration between start and end in days or months (as string)
    public String getDuration() {
        if (startDate != null && endDate != null) {
            return startDate.until(endDate).toString();
        }
        return "N/A";
    }

    // Check equality based on id, name, and startDate
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Project project = (Project) o;
        return id == project.id && Objects.equals(name, project.name) && Objects.equals(startDate, project.startDate);
    }

    // Generate hash code from key fields
    @Override
    public int hashCode() {
        return Objects.hash(id, name, startDate);
    }

    // Builder class to create Project objects step-by-step
    // ❓ What is the Builder pattern used for?
    // ✅ To build complex objects step-by-step instead of long constructors.
    public static class Builder {
        private int id;
        private String name;
        private String description;
        private LocalDate startDate;
        private LocalDate endDate;
        private String clientName;

        public Builder(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder startDate(LocalDate startDate) {
            this.startDate = startDate;
            return this;
        }

        public Builder endDate(LocalDate endDate) {
            this.endDate = endDate;
            return this;
        }

        public Builder clientName(String clientName) {
            this.clientName = clientName;
            return this;
        }

        public Project build() {
            Project project = new Project(id, name, description, startDate, endDate);
            project.setClientName(clientName);
            return project;
        }
    }

    // Enum for project status
    // ❓ Why use enum for status?
    // ✅ It limits status values to specific options and avoids typos.
    public enum ProjectStatus {
        PLANNING,
        ACTIVE,
        ON_HOLD,
        COMPLETED,
        CANCELLED
    }
}
