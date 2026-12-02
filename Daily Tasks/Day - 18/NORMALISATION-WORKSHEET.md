# Day 18 – Normalisation Workshop

## Objective
Transform the flat `college_registrations` spreadsheet into a relational database that satisfies Third Normal Form (3NF).

## Original Table
`college_registrations`

Columns:
- student_id
- student_name
- course_id
- course_name
- faculty_id
- faculty_name
- fee

## First Normal Form (1NF)
- Every column contains atomic values.
- No multiple courses in a single cell.
- Each row represents one student-course registration.

**Result:** The original sample satisfies 1NF.

## Second Normal Form (2NF)
The composite key is `(student_id, course_id)`.

Partial dependencies identified:
- student_id → student_name
- course_id → course_name, faculty_id, fee

**Changes made:**
- Created Student table.
- Created Course table.
- Created Registration table.

## Third Normal Form (3NF)
Transitive dependency identified:
- course_id → faculty_id
- faculty_id → faculty_name

**Change made:**
- Created a separate Faculty table.
- Removed faculty_name from Course.

## Final 3NF Tables

1. Student(student_id PK, student_name)
2. Faculty(faculty_id PK, faculty_name)
3. Course(course_id PK, course_name, faculty_id FK, fee)
4. Registration(student_id PK/FK, course_id PK/FK)

## Key Justification
- student_id uniquely identifies a student.
- faculty_id uniquely identifies a faculty member.
- course_id uniquely identifies a course.
- The composite key (student_id, course_id) uniquely identifies a registration.

## Benefits of Normalisation
- Reduces duplicate data.
- Prevents update anomalies.
- Prevents insertion anomalies.
- Prevents deletion anomalies.
- Improves data consistency and maintainability.

## Conclusion
The original college registration spreadsheet was decomposed into four related tables. The final schema satisfies 3NF under the stated business assumptions because each non-key attribute depends on the key, the whole key, and nothing but the key.

## SQL Execution and Verification

**Database:** college_db  
**Tool:** MySQL Workbench

| Table        | Records inserted | Execution result |
|--------------|-----------------:|------------------|
| Student      |                3 | Successful       |
| Faculty      |                3 | Successful       |
| Course       |                3 | Successful       |
| Registration |                5 | Successful       |
| Final JOIN   |                5 | Successful       |

**Verification:** All four tables were created successfully. The final JOIN returned five registration records with the corresponding student, course, faculty, and fee information.

**Conclusion:** The SQL implementation and sample relationships were verified successfully in MySQL Workbench.