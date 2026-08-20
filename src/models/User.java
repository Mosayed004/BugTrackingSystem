package models; // defines the package this class belongs to

import enums.UserRole; // import the enum for user roles (ADMIN, TESTER, etc.)
import java.io.Serializable; // allows object to be saved/loaded

// This class represents a user in the system with all their info
// ❓ Why does this class implement Serializable?
// ✅ So we can save/load user objects to/from files (like users.dat)
public class User implements Serializable {

    private int id; // unique ID for each user
    private String username; // the user's login name
    private String password; // the user's password (usually encrypted)
    private String email; // email address
    private UserRole role; // role of the user (enum: ADMIN, DEVELOPER, etc.)

    // Constructor to create a new User object with all needed fields
    // ❓ Why use constructor?
    // ✅ So we can initialize all fields when creating a new user
    public User(int id, String username, String password, String email, UserRole role) {
        this.id = id; // set user ID
        this.username = username; // set username
        this.password = password; // set password
        this.email = email; // set email
        this.role = role; // set role
    }

    // Getters and setters to access/update user information from outside the class

    public int getId() { return id; } // return user's ID
    public void setId(int id) { this.id = id; } // update user's ID

    public String getUsername() { return username; } // return username
    public void setUsername(String username) { this.username = username; } // update username

    public String getPassword() { return password; } // return password
    public void setPassword(String password) { this.password = password; } // update password

    public String getEmail() { return email; } // return email
    public void setEmail(String email) { this.email = email; } // update email

    public UserRole getRole() { return role; } // return user's role
    public void setRole(UserRole role) { this.role = role; } // update user's role

    // Override toString so the user info prints nicely instead of showing object reference
    // ❓ Why override toString()?
    // ✅ To print useful info like "User: John (TESTER)" instead of just memory reference
    @Override
    public String toString() {
        return "User: " + username + " (" + role + ")";
    }

    // This method is not implemented and throws an exception
    // ❓ What does getName() do?
    // ✅ Nothing yet. It’s just a placeholder. It throws an exception if called.
    String getName() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    // ❓ Why do we store password?
    // ✅ To verify the user during login (but it should be stored encrypted!)

    // ❓ What is UserRole?
    // ✅ It is an enum that defines the user's permission type in the system (ADMIN, TESTER, etc.)
}