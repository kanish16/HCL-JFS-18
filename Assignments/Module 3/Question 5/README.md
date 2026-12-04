
##  Task 5: Remote Repository Connection, Push, and Pull Operations
### Objective
Connect the local StudentRecordApplication Git repository to a remote GitHub repository and demonstrate bidirectional synchronization using git push and git pull.

### Implementation
- Remote Repository Linking:
- Added the GitHub repository as the origin remote and verified the fetch/push endpoints:

### PowerShell
- git remote add origin [https://github.com/](https://github.com/)<your-username>/StudentRecordApplication.git
- git remote -v
- Pushing Local History (git push):
- Uploaded all local commits and tracked files from the master branch to GitHub and set upstream tracking:

### PowerShell
- git push -u origin master
- Pulling Remote Changes (git pull):
- Created a commit directly on GitHub via the web interface, then fetched and merged those changes into the local repository:

### PowerShell
- git pull origin master
- Verification
- Verified that the remote commit was cleanly integrated into the local branch history:

### PowerShell
- git log --oneline -3