package enums; // declares this file as part of the enums package

// This enum defines the current state of a bug in the system
// ❓ What is an enum?
// ✅ It's a fixed list of values. It helps avoid using Strings that might be misspelled.

// ❓ Why use BugStatus?
// ✅ To standardize how we track a bug's progress: OPEN, IN_PROGRESS, etc.

// ❓ Where is BugStatus used?
// ✅ It’s used in the Bug class and in UI forms to update or display the bug's status.

public enum BugStatus {
    OPEN,         // Bug has been reported but not yet worked on
                  // ❓ When is a bug marked OPEN?
                  // ✅ When a tester first submits it.

    IN_PROGRESS,  // A developer is currently fixing the bug
                  // ❓ What does IN_PROGRESS mean?
                  // ✅ A developer is actively working on this bug.

    FIXED,        // The bug has been fixed by a developer
                  // ❓ What does FIXED mean?
                  // ✅ The bug is solved but not yet confirmed or closed.

    CLOSED,       // Bug is fixed and confirmed by tester or team
                  // ❓ When is a bug marked CLOSED?
                  // ✅ After the tester checks and confirms it is resolved.

    REOPENED      // Bug was marked as fixed/closed but issue happened again
                  // ❓ Why REOPENED?
                  // ✅ Sometimes the fix doesn’t work or the issue returns.
}