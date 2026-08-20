package services; // defines this file belongs to the 'services' package (handles business logic)

import models.Bug; // import the Bug model class
import models.User; // import the User model class
import enums.BugStatus; // import status enum like OPEN, CLOSED
import enums.BugPriority; // import priority enum like LOW, CRITICAL

import java.util.*; // imports List, ArrayList, etc.
import java.util.stream.Collectors; // used for filtering lists with conditions

// ❓ What does BugService do?
// ✅ It handles all logic related to bugs: creating, updating, deleting, querying, and notifying users
public class BugService {

    private static final String BUGS_FILE = "data/bugs.dat"; // path to save/load all bugs
    private FileService fileService; // handles file operations (read/write)
    private EmailService emailService; // handles sending emails
    private UserService userService; // used to get user info like email
    private ProjectService projectService; // used if bug belongs to a project

    // ❓ Why initialize all services in the constructor?
    // ✅ So they are ready to be used in all the methods
    public BugService() {
        this.fileService = new FileService(); // create file service
        this.emailService = new EmailService(); // create email service
        this.userService = new UserService(); // create user service
        this.projectService = new ProjectService(); // create project service
    }

    // ========== CRUD Operations ==========
    // ❓ What is CRUD?
    // ✅ CRUD stands for Create, Read, Update, Delete — standard operations in any app

    // ❓ What is createBug()?
    // ✅ This method adds a new bug, assigns ID, saves it to file, and sends notification emails
    public boolean createBug(Bug bug) {
        try {
            List<Bug> bugs = getAllBugs(); // load all existing bugs from file
            bug.setId(generateBugId()); // assign a unique ID to this bug
            bugs.add(bug); // add bug to list
            saveBugs(bugs); // save updated list to file

            sendBugAssignmentNotifications(bug); // email developer & tester
            logBugCreation(bug); // print in console for tracking
            return true; // operation successful
        } catch (Exception e) {
            e.printStackTrace(); // print error details
            return false; // failed to create bug
        }
    }

    // ❓ What is updateBug()?
    // ✅ Updates bug details and reassigns developer if needed
    public boolean updateBug(Bug updatedBug) {
        try {
            List<Bug> bugs = getAllBugs(); // get all bugs
            for (int i = 0; i < bugs.size(); i++) {
                if (bugs.get(i).getId() == updatedBug.getId()) { // match bug by ID
                    Bug oldBug = bugs.get(i); // get current version

                    // ❓ Why send email when developer changes?
                    // ✅ So the new developer knows they were assigned
                    if (oldBug.getDeveloperId() != updatedBug.getDeveloperId()) {
                        User newDeveloper = userService.getUserById(updatedBug.getDeveloperId());
                        if (newDeveloper != null) {
                            emailService.sendBugReassignmentEmail(
                                newDeveloper.getEmail(), // send to new dev
                                oldBug, // send old bug info
                                updatedBug // send updated bug info
                            );
                        }
                    }

                    bugs.set(i, updatedBug); // replace old bug with new version
                    saveBugs(bugs); // save updated list
                    return true; // success
                }
            }
            return false; // if bug with ID not found
        } catch (Exception e) {
            e.printStackTrace(); // log error
            return false; // failed
        }
    }

    // ❓ What is deleteBug()?
    // ✅ Removes a bug by its ID from the list and file
    public boolean deleteBug(int bugId) {
        try {
            List<Bug> bugs = getAllBugs(); // get list from file
            boolean removed = bugs.removeIf(b -> b.getId() == bugId); // remove matching bug
            if (removed) {
                saveBugs(bugs); // update file
            }
            return removed; // true if removed, false if not found
        } catch (Exception e) {
            e.printStackTrace();
            return false; // failure
        }
    }

    // ========== Query Methods ==========

    // ❓ What does getAllBugs() do?
    // ✅ Reads all bugs from the file and returns them as a list
    public List<Bug> getAllBugs() {
        try {
            Object data = fileService.readFromFile(BUGS_FILE); // load raw data
            return data != null ? (List<Bug>) data : new ArrayList<>(); // return list or empty
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>(); // return empty on error
        }
    }

    // ❓ What does getAllBugsCount() do?
    // ✅ Returns total number of bugs
    public int getAllBugsCount() {
        return getAllBugs().size();
    }

    // ❓ What does saveBugs() do?
    // ✅ Writes the list of bugs to the file
    private void saveBugs(List<Bug> bugs) {
        fileService.writeToFile(BUGS_FILE, bugs);
    }

    // ❓ Why generateBugId()?
    // ✅ Ensures every new bug has a unique ID by finding the max and adding 1
    private int generateBugId() {
        return getAllBugs().stream().mapToInt(Bug::getId).max().orElse(0) + 1;
    }

    // ❓ What does sendBugAssignmentNotifications() do?
    // ✅ Sends email to the developer and tester about the new bug
    private void sendBugAssignmentNotifications(Bug bug) {
        User developer = userService.getUserById(bug.getDeveloperId()); // get developer
        if (developer != null) {
            emailService.sendBugAssignmentEmail(developer.getEmail(), bug); // notify developer
        }
        User tester = userService.getUserById(bug.getTesterId()); // get tester
        if (tester != null) {
            emailService.sendBugReportConfirmationEmail(tester.getEmail(), bug); // confirm to tester
        }
    }

    // ❓ What does logBugCreation() do?
    // ✅ Logs bug creation message to console
    private void logBugCreation(Bug bug) {
        System.out.println("🪲 Bug created: " + bug.getName()); // print bug name
    }

    public List<Bug> getBugsByTester(int id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public int countBugsByUserAndStatus(int id, BugStatus bugStatus) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public List<Bug> getBugsByDeveloper(int id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public Bug getBugById(int bugId) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public void updateBugStatus(int bugId, BugStatus newStatus, int id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
