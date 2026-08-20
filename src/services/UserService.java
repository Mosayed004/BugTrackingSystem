package services; // This file belongs to the 'services' package, used for logic and data handling

import models.User; // Imports the User class that represents a user
import enums.UserRole; // Imports the UserRole enum (ADMIN, DEVELOPER, etc.)
import java.io.File; // Used to check and create files
import java.io.IOException; // To handle errors when reading/writing files
import java.util.ArrayList; // A dynamic array that resizes as needed
import java.util.List; // A list interface to store multiple User objects
import java.util.stream.Collectors; // Used for filtering lists (like finding users by role)

// ❓ What does this class do?
// ✅ It handles creating, updating, deleting, authenticating, and retrieving users
public class UserService {
    private static final String USERS_FILE = "data/users.dat"; // File where user data is stored
    private FileService fileService; // Used to handle reading/writing user data
    private int lastUserId; // Keeps track of the last used user ID so new users get unique IDs

    // Constructor runs when we create UserService. It prepares everything
    public UserService() {
        this.fileService = new FileService(); // Initializes file handling service
        initializeFile(); // Makes sure the user file exists and has data
        initializeLastUserId(); // Finds the highest ID already used
    }

    // This method makes sure the users file exists, and creates it with default users if not
    private void initializeFile() {
        File file = new File(USERS_FILE); // Check if the file exists
        if (!file.exists()) {
            try {
                new File("data").mkdirs(); // Create folder if it doesn't exist
                file.createNewFile(); // Create the users.dat file
                System.out.println("✅ File users.dat created successfully.");
                createDefaultUsers(); // Add some default users
            } catch (IOException e) {
                System.err.println("An error occurred while creating the file: " + e.getMessage());
            }
        } else if (file.length() == 0) { // If file exists but is empty
            createDefaultUsers();
        }
    }

    // This method finds the highest ID used in the user list
    private void initializeLastUserId() {
        List<User> users = getAllUsers();
        lastUserId = users.stream()
                        .mapToInt(User::getId) // extract user IDs
                        .max() // find the maximum
                        .orElse(0); // default to 0 if list is empty
    }

    // ❓ What does authenticate do?
    // ✅ It checks if the username and password are correct
    public User authenticate(String username, String password) {
        List<User> users = getAllUsers(); // Load users from file
        String hashedPassword = SecurityUtil.hashPassword(password); // Encrypt password
        return users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username)
                        && u.getPassword().equals(hashedPassword)) // Match user
                .findFirst()
                .orElse(null); // Return null if not found
    }

    // ❓ What does addUser do?
    // ✅ It adds a new user after checking that the username and email are unique
    public boolean addUser(User user) {
        List<User> users = getAllUsers();
        if (usernameExists(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (emailExists(user.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        user.setId(++lastUserId); // Assign a new unique ID
        user.setPassword(SecurityUtil.hashPassword(user.getPassword())); // Encrypt the password
        users.add(user); // Add user to the list
        fileService.writeToFile(USERS_FILE, users); // Save to file
        return true;
    }

    // ❓ What does updateUser do?
    // ✅ It updates user information (username, email, password) by ID
    public boolean updateUser(User updatedUser) {
        List<User> users = getAllUsers();
        for (int i = 0; i < users.size(); i++) {
            User existing = users.get(i);
            if (existing.getId() == updatedUser.getId()) {

                // Check if another user already has the new username/email
                for (User u : users) {
                    if (u.getId() != updatedUser.getId()) {
                        if (u.getUsername().equalsIgnoreCase(updatedUser.getUsername())) {
                            throw new IllegalArgumentException("Username already exists");
                        }
                        if (u.getEmail().equalsIgnoreCase(updatedUser.getEmail())) {
                            throw new IllegalArgumentException("Email already registered");
                        }
                    }
                }

                // If no new password, keep old one
                if (updatedUser.getPassword() == null || updatedUser.getPassword().isEmpty()) {
                    updatedUser.setPassword(existing.getPassword());
                } else {
                    updatedUser.setPassword(SecurityUtil.hashPassword(updatedUser.getPassword()));
                }

                // If no new email, keep old one
                if (updatedUser.getEmail() == null || updatedUser.getEmail().isEmpty()) {
                    updatedUser.setEmail(existing.getEmail());
                }

                users.set(i, updatedUser); // Replace user in the list
                fileService.writeToFile(USERS_FILE, users); // Save changes
                return true;
            }
        }
        return false; // User not found
    }

    // ❓ What does deleteUser do?
    // ✅ It removes a user by their ID
    public boolean deleteUser(int userId) {
        List<User> users = getAllUsers();
        boolean removed = users.removeIf(u -> u.getId() == userId); // Remove matching user
        if (removed) {
            fileService.writeToFile(USERS_FILE, users); // Save changes
            return true;
        }
        return false; // No user found to delete
    }

    // ❓ What does getAllUsers do?
    // ✅ It returns the list of all users from the file
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>(); // empty list to store users
        try {
            Object data = fileService.readFromFile(USERS_FILE); // read from file
            if (data instanceof List<?>) {
                List<?> list = (List<?>) data; // convert to list
                if (list.isEmpty() || list.get(0) instanceof User) {
                    users = (List<User>) list; // cast to user list
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading users from file: " + e.getMessage());
        }

        if (users.isEmpty()) {
            createDefaultUsers(); // Add default users if list is empty
        }

        return users; // return result
    }

    // ❓ What are default users?
    // ✅ These are built-in users like admin, added the first time the app runs
    private void createDefaultUsers() {
        List<User> users = new ArrayList<>();
        users.add(new User(1, "admin", SecurityUtil.hashPassword("admin123"), "admin@example.com", UserRole.ADMIN));
        users.add(new User(2, "tester", SecurityUtil.hashPassword("tester123"), "tester@example.com", UserRole.TESTER));
        users.add(new User(3, "dev", SecurityUtil.hashPassword("dev123"), "dev@example.com", UserRole.DEVELOPER));
        users.add(new User(4, "pm", SecurityUtil.hashPassword("pm123"), "pm@example.com", UserRole.PROJECT_MANAGER));

        fileService.writeToFile(USERS_FILE, users); // Save to file
        System.out.println("✅ Default users created successfully.");

        // Update the last ID used
        lastUserId = users.stream().mapToInt(User::getId).max().orElse(0);
    }

    // ❓ What does getUserById do?
    // ✅ It finds one user by ID
    public User getUserById(int id) {
        return getAllUsers().stream()
                .filter(u -> u.getId() == id)
                .findFirst()
                .orElse(null);
    }

    // ❓ What does getUsersByRole do?
    // ✅ Returns all users with a specific role (like all testers)
    public List<User> getUsersByRole(UserRole role) {
        return getAllUsers().stream()
                .filter(u -> u.getRole() == role)
                .collect(Collectors.toList());
    }

    // Helper to check if username is already used
    private boolean usernameExists(String username) {
        return getAllUsers().stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(username));
    }

    // Helper to check if email is already used
    private boolean emailExists(String email) {
        return getAllUsers().stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }

    // ❓ What is SecurityUtil?
    // ✅ A helper class to hash passwords using SHA-256 for security
    private static class SecurityUtil {
        public static String hashPassword(String password) {
            try {
                java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256"); // use SHA-256 algorithm
                byte[] hashedBytes = md.digest(password.getBytes()); // create hash
                StringBuilder sb = new StringBuilder();
                for (byte b : hashedBytes) {
                    sb.append(String.format("%02x", b)); // convert byte to hex string
                }
                return sb.toString(); // return final hashed password
            } catch (java.security.NoSuchAlgorithmException e) {
                throw new RuntimeException("Failed to hash password", e);
            }
        }
    }
}
