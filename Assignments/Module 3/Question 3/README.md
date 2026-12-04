## Task 3: Merge Conflict Creation and Resolution

### Objective
Simulate a real-world version control conflict by modifying the same line of a file independently across two branches, and manually resolve the resulting merge conflict.

### Implementation
Baseline File Setup (master):
Created ConflictDemo.txt on the master branch with the initial application state (09a8b53):

### Plaintext
Student Record Management System
Application Status: Inactive
Divergent Branch Changes:

Created and switched to a new feature branch feature/application-active:

### PowerShell
git switch -c feature/application-active
Updated line 2 in ConflictDemo.txt to Application Status: Active and committed (d849441).

Switched back to master, updated line 2 in ConflictDemo.txt to Application Status: Inactive, and committed (eefabe4).

### Triggering the Merge Conflict:
Attempted to merge feature/application-active into master:

### PowerShell
PS D:\StudentRecordApplication> git merge feature/application-active
Auto-merging ConflictDemo.txt
CONFLICT (content): Merge conflict in ConflictDemo.txt
Automatic merge failed; fix conflicts and then commit the result.
Manual Resolution & Merge Commit:

Opened ConflictDemo.txt and located Git's conflict markers (<<<<<<< HEAD, =======, and >>>>>>> feature/application-active).

Removed the conflict markers and kept the finalized status line.

Staged the resolved file and completed the merge commit:

### PowerShell
git add ConflictDemo.txt
git commit -m "Resolve application status merge conflict"
Merge Commit Hash: f78c10d

### Verification
Inspected the commit graph to confirm the two branches diverged and merged cleanly without leftover conflict markers:

### PowerShell
PS D:\StudentRecordApplication> git log --oneline --graph --all
*   f78c10d (HEAD -> master) Resolve application status merge conflict
|\
| * d849441 (feature/application-active) Set application status to Active
* | eefabe4 Set application status to Inactive
|/
