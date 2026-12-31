## Task 2: Feature Branch Development & Fast-Forward Merge
### Objective
Develop the student search feature using Java Optional on a dedicated feature branch and merge it back into master.

### Implementation
Created and switched to feature/student-search:

### PowerShell
git switch -c feature/student-search
Implemented src/StudentManagement.java, compiled, and verified output (Student Found: Charan | Marks: 67.0).

Staged, committed, and merged into master:

### PowerShell
git add src/StudentManagement.java
git commit -m "Add student search feature using Optional"
git switch master
git merge feature/student-search
Feature Commit Hash: 607eb16
