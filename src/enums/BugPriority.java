package enums; // This enum is stored in the enums package

// This enum defines how urgent or severe a bug is
// ❓ What is an enum?
// ✅ It's a fixed list of constants. We use it to avoid using Strings that may be misspelled.

// ❓ Why use BugPriority?
// ✅ To classify bugs based on importance: LOW (minor), CRITICAL (urgent), etc.

// ❓ Where is it used?
// ✅ In the Bug class, and GUI to select/display priority.

public enum BugPriority {
    LOW,       // Minor bug - doesn't affect functionality much
               // ❓ Example? A small UI misalignment.

    MEDIUM,    // Moderate bug - noticeable but not critical
               // ❓ Example? A feature that works but has visual issues.

    HIGH,      // Serious bug - affects major features
               // ❓ Example? A button that does nothing when clicked.

    CRITICAL   // Urgent bug - breaks the system or exposes security issues
               // ❓ Example? App crashes or data is leaked
}
