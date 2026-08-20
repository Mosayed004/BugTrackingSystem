package enums; // This line tells Java this enum belongs to the 'enums' package

// This enum defines the roles a user can have in the system
// ❓ What is an enum?
// ✅ An enum is a list of constant values. We use it instead of writing strings to avoid typos.

// ❓ Why create an enum called UserRole?
// ✅ To clearly define user roles like ADMIN, DEVELOPER, etc., each with different permissions.

// ❓ Where is this enum used?
// ✅ It is used in the User class to set and check a user's role.

// ❓ What if you want to add a new role like CLIENT?
// ✅ Just add it here like: CLIENT,

public enum UserRole {
    ADMIN,             // System administrator - manages everything
    PROJECT_MANAGER,   // Follows up on projects and bugs
    DEVELOPER,         // Fixes bugs and implements features
    TESTER             // Reports and tests bugs
}