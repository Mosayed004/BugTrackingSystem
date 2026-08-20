package services; // This class belongs to the 'services' package

import models.Project; // Import the Project model
import services.FileService; // Import file utility service to read/write project data

import java.util.ArrayList; // Import list that can grow as needed
import java.util.List; // Interface for working with lists

// ❓ What does this class do?
// ✅ Manages project data: creating, updating, deleting, and getting project details
public class ProjectService {

    private static final String PROJECTS_FILE = "data/projects.dat"; // File where project data is stored
    private FileService fileService; // Service to read/write data from/to file

    // Constructor initializes the file service
    public ProjectService() {
        this.fileService = new FileService(); // Create a file service instance
    }

    // ❓ What does createProject do?
    // ✅ Adds a new project to the system and saves it to file
    public void createProject(Project project) {
        List<Project> projects = getAllProjects(); // Load all existing projects
        projects.add(project); // Add the new project
        fileService.writeToFile(PROJECTS_FILE, projects); // Save updated list
    }

    // ❓ What does getAllProjects do?
    // ✅ Loads and returns all stored projects from file
    public List<Project> getAllProjects() {
        Object data = fileService.readFromFile(PROJECTS_FILE); // Load data from file
        return data != null ? (List<Project>) data : new ArrayList<>(); // Return data or empty list
    }

    // ❓ What does getProjectById do?
    // ✅ Finds a project using its unique ID
    public Project getProjectById(int id) {
        return getAllProjects().stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null); // return first match or null
    }

    // ❓ What does getProjectByName do?
    // ✅ Finds a project using its name (case insensitive)
    public Project getProjectByName(String name) {
        return getAllProjects().stream()
                .filter(p -> p.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    // ❓ What does updateProject do?
    // ✅ Finds the existing project and updates it with new data
    public void updateProject(Project updatedProject) {
        List<Project> projects = getAllProjects();
        for (int i = 0; i < projects.size(); i++) {
            if (projects.get(i).getId() == updatedProject.getId()) { // Find by ID
                projects.set(i, updatedProject); // Replace the old project
                break;
            }
        }
        fileService.writeToFile(PROJECTS_FILE, projects); // Save updated list
    }

    // ❓ What does deleteProject do?
    // ✅ Deletes a project by its ID and returns true if deleted
    public boolean deleteProject(int projectId) {
        List<Project> projects = getAllProjects();
        boolean removed = projects.removeIf(p -> p.getId() == projectId); // Remove matching project
        if (removed) {
            fileService.writeToFile(PROJECTS_FILE, projects); // Save updated list
        }
        return removed;
    }

    // ❓ What does addTeamMemberToProject do?
    // ✅ Adds a user ID to the project’s team member list
    public void addTeamMemberToProject(int projectId, int userId) {
        Project project = getProjectById(projectId); // Find the project
        if (project != null) {
            project.addTeamMember(userId); // Add the user
            updateProject(project); // Save the updated project
        }
    }

    // ❓ What does removeTeamMemberFromProject do?
    // ✅ Removes a user ID from the project’s team list
    public void removeTeamMemberFromProject(int projectId, int userId) {
        Project project = getProjectById(projectId); // Find the project
        if (project != null) {
            project.removeTeamMember(userId); // Remove the user
            updateProject(project); // Save the updated project
        }
    }
}
