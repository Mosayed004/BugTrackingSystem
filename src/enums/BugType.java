package enums; // defines the package where this enum is stored

// This enum defines all types of bugs that can be reported in the system
// ❓ What is an enum?
// ✅ An enum is a fixed list of constants used instead of strings to avoid typos and ensure consistency.

public enum BugType {

    // Each line here defines a type of bug and a display name
    FUNCTIONAL("Functional"),         // Functionality doesn't work
                                       // ❓ What is a FUNCTIONAL bug?
                                       // ✅ A feature is supposed to work but it doesn't.

    PERFORMANCE("Performance"),       // App is slow or uses too many resources
                                       // ❓ Why is PERFORMANCE a bug?
                                       // ✅ It affects user experience and efficiency.

    USABILITY("Usability"),           // Hard to use or confusing features
                                       // ❓ How is usability different from functional?
                                       // ✅ Feature works, but it’s hard to use or confusing.

    COMPATIBILITY("Compatibility"),   // Doesn't work on all devices/systems
                                       // ❓ What is a compatibility bug?
                                       // ✅ App works on one device but fails on another.

    SECURITY("Security"),             // Can be exploited or leaks user data
                                       // ❓ Why include SECURITY?
                                       // ✅ To catch bugs that allow unauthorized access.

    SYNTAX("Syntax"),                 // Code written incorrectly
                                       // ❓ What is a syntax bug?
                                       // ✅ Code doesn't compile due to typing errors.

    LOGIC("Logic"),                   // Code runs but gives wrong results
                                       // ❓ Difference between SYNTAX and LOGIC?
                                       // ✅ SYNTAX = won’t run; LOGIC = runs but gives wrong output.

    UI("User Interface"),             // Visual problems in layout or design
                                       // ❓ What is a UI bug?
                                       // ✅ Misaligned elements, bad colors, broken buttons.

    DATABASE("Database"),             // Issues with data storage/retrieval
                                       // ❓ Why separate DATABASE bugs?
                                       // ✅ To highlight problems related to data, not code logic.

    NETWORK("Network");              // Bugs when connecting to the internet or servers
                                       // ❓ When do NETWORK bugs happen?
                                       // ✅ When the app can’t connect due to timeout, no signal, etc.

    // This stores the display name that users will see in UI
    private final String displayName; // e.g., "User Interface" instead of just UI

    // Constructor assigns the user-friendly name to each bug type
    // ❓ Why do we have a constructor in enum?
    // ✅ To store a custom display name for each enum constant.
    BugType(String displayName) {
        this.displayName = displayName;
    }

    // Converts enum to its display name when printed or shown in UI
    // ❓ Why override toString()?
    // ✅ So the ComboBox or UI displays readable names like "Security" instead of "SECURITY"
    @Override
    public String toString() {
        return displayName;
    }
}
