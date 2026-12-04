## Task 4: Java & Maven `.gitignore` Configuration

### Objective
Configure a `.gitignore` file tailored for a Java and Maven development environment to prevent compiled bytecode, build artifacts, and IDE-specific metadata from being tracked in version control.

### Implementation
1. Created a 35-line `.gitignore` file in the project root directory (`D:\StudentRecordApplication`) covering:
   - Compiled Java bytecode (`*.class`)
   - Java archive and package files (`*.jar`, `*.war`, `*.ear`)
   - Maven build output (`target/`) and release backup files
   - IDE configuration folders and OS metadata (`.idea/`, `*.iml`, `.classpath`, `.project`, `.settings/`, `.DS_Store`, `Thumbs.db`)
2. Staged and committed the file to the `master` branch:
   ```powershell
   git add .gitignore
   git commit -m "Add Java and Maven gitignore configuration"