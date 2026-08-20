package main; // This file belongs to the 'main' package (the entry point of the app)

import models.User; // User class that holds user information
import enums.UserRole; // Enum for different user roles
import views.LoginFrame; // GUI frame for user login
import services.UserService; // Logic to manage users (add, check, authenticate)

// ❓ Why do we need a Main class?
// ✅ It's the starting point of any Java application. JVM looks for 'main' method to start execution.
public class Main {

    // ❓ What does 'public static void main(String[] args)' mean?
    // ✅ It's the main method where Java starts the program.
    public static void main(String[] args) {

        UserService userService = new UserService(); // create user service object to manage users

        // ❓ What is this block doing?
        // ✅ It checks if there are no users yet, and creates default ones (admin, tester, etc.)
        if (userService.getAllUsers().isEmpty()) {
            // Create default admin user
            User admin = new User(1, "admin", "admin123", "admin@example.com", UserRole.ADMIN);
            User tester = new User(2, "tester", "tester123", "tester@example.com", UserRole.TESTER);
            User dev = new User(3, "dev", "dev123", "dev@example.com", UserRole.DEVELOPER);
            User pm = new User(4, "pm", "pm123", "pm@example.com", UserRole.PROJECT_MANAGER);

            // Add all users to system
            userService.addUser(admin);
            userService.addUser(tester);
            userService.addUser(dev);
            userService.addUser(pm);

            System.out.println("✅ Default users created successfully.");
        }

        // ❓ What does this line do?
        // ✅ It opens the Login screen (GUI) so user can log in
        new LoginFrame().setVisible(true);
    }
}


