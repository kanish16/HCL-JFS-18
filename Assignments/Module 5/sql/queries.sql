-- Assignment 5 — standalone SELECT query examples.
-- Run after creating and populating the Student, Course, and Enrollment tables.

-- WHERE: students with IDs no greater than 3.
SELECT student_id, first_name, last_name
FROM Student
WHERE student_id <= 3
ORDER BY student_id;

-- IN: enrollments in CS101 or WEB150.
SELECT s.first_name, s.last_name, c.course_code, e.grade
FROM Enrollment AS e
INNER JOIN Student AS s ON s.student_id = e.student_id
INNER JOIN Course AS c ON c.course_id = e.course_id
WHERE c.course_code IN ('CS101', 'WEB150')
ORDER BY c.course_code, s.student_id;

-- BETWEEN: grades in the inclusive range 85 through 95.
SELECT s.first_name, c.course_code, e.grade
FROM Enrollment AS e
INNER JOIN Student AS s ON s.student_id = e.student_id
INNER JOIN Course AS c ON c.course_id = e.course_id
WHERE e.grade BETWEEN 85 AND 95
ORDER BY e.grade, s.student_id;

-- LIKE: first names containing the letter "a".
SELECT student_id, first_name, last_name
FROM Student
WHERE first_name LIKE '%a%'
ORDER BY student_id;

-- INNER JOIN: students with their enrolled courses and grades.
SELECT s.student_id, s.first_name, s.last_name, c.course_code, c.course_name, e.grade
FROM Student AS s
INNER JOIN Enrollment AS e ON e.student_id = s.student_id
INNER JOIN Course AS c ON c.course_id = e.course_id
ORDER BY s.student_id, c.course_id;

-- LEFT JOIN: all students, including students without any enrollment.
SELECT s.student_id, s.first_name, s.last_name, c.course_code, c.course_name, e.grade
FROM Student AS s
LEFT JOIN Enrollment AS e ON e.student_id = s.student_id
LEFT JOIN Course AS c ON c.course_id = e.course_id
ORDER BY s.student_id, c.course_id;

-- Course-wise report: GROUP BY, HAVING, COUNT, and AVG.
SELECT c.course_code,
       c.course_name,
       COUNT(e.enrollment_id) AS enrollment_count,
       ROUND(AVG(e.grade), 2) AS average_grade
FROM Course AS c
INNER JOIN Enrollment AS e ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_code, c.course_name
HAVING COUNT(e.enrollment_id) >= 3
ORDER BY c.course_id;
