-- ==========================================
-- DAY 18: NORMALISATION WORKSHOP
-- Final database design: 3NF
-- ==========================================
CREATE DATABASE college_db;

USE college_db;

CREATE TABLE Student (
                         student_id VARCHAR(10) PRIMARY KEY,
                         student_name VARCHAR(100) NOT NULL
);

CREATE TABLE Faculty (
                         faculty_id VARCHAR(10) PRIMARY KEY,
                         faculty_name VARCHAR(100) NOT NULL
);

CREATE TABLE Course (
                        course_id VARCHAR(10) PRIMARY KEY,
                        course_name VARCHAR(100) NOT NULL,
                        faculty_id VARCHAR(10) NOT NULL,
                        fee DECIMAL(10, 2) NOT NULL,

                        FOREIGN KEY (faculty_id)
                            REFERENCES Faculty(faculty_id),

                        CHECK (fee >= 0)
);


CREATE TABLE Registration (
                              student_id VARCHAR(10),
                              course_id VARCHAR(10),

                              PRIMARY KEY (student_id, course_id),

                              FOREIGN KEY (student_id)
                                  REFERENCES Student(student_id),

                              FOREIGN KEY (course_id)
                                  REFERENCES Course(course_id)
);

INSERT INTO Student VALUES
                        ('S101', 'Arun'),
                        ('S102', 'Bala'),
                        ('S103', 'Charan');

INSERT INTO Faculty VALUES
                        ('F01', 'Kumar'),
                        ('F02', 'Priya'),
                        ('F03', 'Ravi');
INSERT INTO Course VALUES
                       ('C101', 'Java', 'F01', 5000),
                       ('C102', 'SQL', 'F02', 3000),
                       ('C103', 'Python', 'F03', 4500);

INSERT INTO Registration VALUES
                             ('S101', 'C101'),
                             ('S101', 'C102'),
                             ('S102', 'C101'),
                             ('S103', 'C103'),
                             ('S102', 'C102');

SELECT * FROM Student;
SELECT * FROM Faculty;
SELECT * FROM Course;
SELECT * FROM Registration;

SELECT
    s.student_id,
    s.student_name,
    c.course_id,
    c.course_name,
    f.faculty_name,
    c.fee
FROM Registration r
         JOIN Student s
              ON r.student_id = s.student_id
         JOIN Course c
              ON r.course_id = c.course_id
         JOIN Faculty f
              ON c.faculty_id = f.faculty_id
ORDER BY s.student_id, c.course_id;

