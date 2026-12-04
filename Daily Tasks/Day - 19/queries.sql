CREATE DATABASE company_crud_db;
USE company_crud_db;

CREATE TABLE departments (
    dept_id INT PRIMARY KEY AUTO_INCREMENT,
    dept_name VARCHAR(50) NOT NULL UNIQUE,
    location VARCHAR(50) NOT NULL,
    budget DECIMAL(12, 2) NOT NULL CHECK (budget > 0)
);

CREATE TABLE employees (
    emp_id INT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(40) NOT NULL,
    last_name VARCHAR(40) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    job_title VARCHAR(60) NOT NULL,
    salary DECIMAL(10, 2) NOT NULL CHECK (salary > 0),
    hire_date DATE NOT NULL,
    status ENUM('ACTIVE', 'ON_LEAVE', 'PROBATION') DEFAULT 'ACTIVE',
    dept_id INT,
    CONSTRAINT fk_emp_dept FOREIGN KEY (dept_id)
        REFERENCES departments(dept_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

-- ----------------------------------------------------------------------------
-- 2. SEED DATA (30 ROWS TOTAL: 5 DEPARTMENTS + 25 EMPLOYEES)
-- ----------------------------------------------------------------------------
INSERT INTO departments (dept_id, dept_name, location, budget) VALUES
(10, 'Engineering', 'Bengaluru', 8500000.00),
(20, 'Product', 'Chennai', 3200000.00),
(30, 'Human Resources', 'Hyderabad', 1500000.00),
(40, 'Finance', 'Mumbai', 2800000.00),
(50, 'DevOps & Cloud', 'Pune', 4100000.00);

INSERT INTO employees (emp_id, first_name, last_name, email, job_title, salary, hire_date, status, dept_id) VALUES
(101, 'Aarav', 'Sharma', 'aarav.sharma@corp.in', 'Principal Java Architect', 185000.00, '2021-03-15', 'ACTIVE', 10),
(102, 'Ananya', 'Iyer', 'ananya.iyer@corp.in', 'Senior Backend Developer', 135000.00, '2022-06-01', 'ACTIVE', 10),
(103, 'Arjun', 'Menon', 'arjun.menon@corp.in', 'Product Manager', 142000.00, '2022-01-20', 'ACTIVE', 20),
(104, 'Aditi', 'Rao', 'aditi.rao@corp.in', 'HR Business Partner', 78000.00, '2023-04-10', 'ACTIVE', 30),
(105, 'Karthik', 'Subramanian', 'karthik.s@corp.in', 'Full Stack Engineer', 112000.00, '2023-07-18', 'ACTIVE', 10),
(106, 'Meera', 'Nair', 'meera.nair@corp.in', 'Financial Analyst', 88000.00, '2022-11-05', 'ACTIVE', 40),
(107, 'Vikram', 'Desai', 'vikram.desai@corp.in', 'Site Reliability Engineer', 148000.00, '2021-09-12', 'ACTIVE', 50),
(108, 'Sneha', 'Patel', 'sneha.patel@corp.in', 'QA Automation Lead', 96000.00, '2023-02-14', 'ON_LEAVE', 10),
(109, 'Rohan', 'Verma', 'rohan.verma@corp.in', 'Associate Product Manager', 84000.00, '2024-08-01', 'PROBATION', 20),
(110, 'Divya', 'Krishnan', 'divya.k@corp.in', 'Senior Accountant', 92000.00, '2021-12-03', 'ACTIVE', 40),
(111, 'Siddharth', 'Joshi', 'siddharth.j@corp.in', 'Cloud Security Engineer', 152000.00, '2022-05-19', 'ACTIVE', 50),
(112, 'Kavya', 'Reddy', 'kavya.reddy@corp.in', 'Talent Acquisition Lead', 72000.00, '2023-09-25', 'ACTIVE', 30),
(113, 'Nikhil', 'Bhat', 'nikhil.bhat@corp.in', 'Junior Java Developer', 62000.00, '2025-01-10', 'PROBATION', 10),
(114, 'Priya', 'Sundaram', 'priya.s@corp.in', 'UX Researcher', 91000.00, '2023-03-22', 'ACTIVE', 20),
(115, 'Abhishek', 'Kulkarni', 'abhishek.k@corp.in', 'Database Administrator', 128000.00, '2021-07-30', 'ACTIVE', 10),
(116, 'Deepika', 'Pillai', 'deepika.p@corp.in', 'Payroll Specialist', 65000.00, '2024-02-11', 'ACTIVE', 30),
(117, 'Harish', 'Natarajan', 'harish.n@corp.in', 'Kubernetes Engineer', 139000.00, '2022-10-17', 'ACTIVE', 50),
(118, 'Shruti', 'Agarwal', 'shruti.a@corp.in', 'Tax & Compliance Lead', 115000.00, '2021-04-08', 'ON_LEAVE', 40),
(119, 'Manoj', 'Tiwari', 'manoj.tiwari@corp.in', 'Frontend React Developer', 98000.00, '2023-11-14', 'ACTIVE', 10),
(120, 'Lakshmi', 'Venkatesh', 'lakshmi.v@corp.in', 'Technical Product Owner', 156000.00, '2020-08-24', 'ACTIVE', 20),
(121, 'Varun', 'Malhotra', 'varun.m@corp.in', 'DevOps Trainee', 54000.00, '2025-02-03', 'PROBATION', 50),
(122, 'Nandini', 'Gopal', 'nandini.g@corp.in', 'Finance Controller', 168000.00, '2020-05-11', 'ACTIVE', 40),
(123, 'Pranav', 'Shetty', 'pranav.shetty@corp.in', 'Spring Boot Microservices Dev', 124000.00, '2022-08-29', 'ACTIVE', 10),
(124, 'Swathi', 'Balaji', 'swathi.b@corp.in', 'People Operations Analyst', 69000.00, '2024-06-15', 'ACTIVE', 30),
(125, 'Tarun', 'Choudhury', 'tarun.c@corp.in', 'Contractor / Unassigned', 75000.00, '2025-01-20', 'PROBATION', NULL);

-- Verify total row count (5 + 25 = 30 rows)
SELECT
    (SELECT COUNT(*) FROM departments) AS dept_rows,
    (SELECT COUNT(*) FROM employees) AS emp_rows,
    (SELECT COUNT(*) FROM departments) + (SELECT COUNT(*) FROM employees) AS total_rows;


-- ----------------------------------------------------------------------------
-- 3. 12 FILTERING & SORTING QUESTIONS
-- ----------------------------------------------------------------------------

-- Q1: Find all employees earning a mid-to-senior salary between 90,000 and 145,000,
--     sorted from highest to lowest salary.
SELECT emp_id, first_name, last_name, job_title, salary
FROM employees
WHERE salary BETWEEN 90000.00 AND 145000.00
ORDER BY salary DESC;

-- Q2: List all employees whose first name starts with 'A', ordered alphabetically
--     by last name, then first name.
SELECT emp_id, first_name, last_name, email, dept_id
FROM employees
WHERE first_name LIKE 'A%'
ORDER BY last_name ASC, first_name ASC;

-- Q3: Retrieve active employees working in Engineering (10), Product (20),
--     or DevOps & Cloud (50), sorted by department ID and then salary descending.
SELECT emp_id, first_name, last_name, dept_id, salary, status
FROM employees
WHERE dept_id IN (10, 20, 50)
  AND status = 'ACTIVE'
ORDER BY dept_id ASC, salary DESC;

-- Q4: Find all employees hired during the calendar year 2022 or 2023,
--     sorted chronologically by hire date.
SELECT emp_id, first_name, last_name, job_title, hire_date
FROM employees
WHERE hire_date BETWEEN '2022-01-01' AND '2023-12-31'
ORDER BY hire_date ASC;

-- Q5: Identify employees who have not yet been assigned to any department (NULL check).
SELECT emp_id, first_name, last_name, job_title, status
FROM employees
WHERE dept_id IS NULL;

-- Q6: Find all employees whose job title contains 'Engineer' or 'Developer',
--     sorted by job title alphabetically.
SELECT emp_id, first_name, last_name, job_title, salary
FROM employees
WHERE job_title LIKE '%Engineer%'
   OR job_title LIKE '%Developer%'
ORDER BY job_title ASC;

-- Q7: Get the top 5 highest-paid employees across the entire company.
SELECT emp_id, first_name, last_name, job_title, salary
FROM employees
ORDER BY salary DESC
LIMIT 5;

-- Q8: Paginate employee results: fetch page 2 (rows 6 to 10) sorted by emp_id.
SELECT emp_id, first_name, last_name, email, salary
FROM employees
ORDER BY emp_id ASC
LIMIT 5 OFFSET 5;

-- Q9: List all employees who are NOT currently 'ACTIVE' (i.e., ON_LEAVE or PROBATION),
--     sorted by status and hire date.
SELECT emp_id, first_name, last_name, status, hire_date
FROM employees
WHERE status NOT IN ('ACTIVE')
ORDER BY status ASC, hire_date DESC;

-- Q10: Find departments located in South Indian cities ('Bengaluru', 'Chennai', 'Hyderabad')
--      with a budget greater than 2,000,000, sorted by budget descending.
SELECT dept_id, dept_name, location, budget
FROM departments
WHERE location IN ('Bengaluru', 'Chennai', 'Hyderabad')
  AND budget > 2000000.00
ORDER BY budget DESC;

-- Q11: Find employees whose last name is exactly 4 characters long (using '_' wildcard)
--      or ends with 'an', sorted by last name.
SELECT emp_id, first_name, last_name, email
FROM employees
WHERE last_name LIKE '____'
   OR last_name LIKE '%an'
ORDER BY last_name ASC;

-- Q12: Join employees and departments to list all Engineering and Finance staff
--      earning over 100,000, showing department location and sorted by salary.
SELECT e.emp_id,
       CONCAT(e.first_name, ' ', e.last_name) AS full_name,
       d.dept_name,
       d.location,
       e.salary
FROM employees e
INNER JOIN departments d ON e.dept_id = d.dept_id
WHERE d.dept_name IN ('Engineering', 'Finance')
  AND e.salary > 100000.00
ORDER BY e.salary DESC;


-- ----------------------------------------------------------------------------
-- 4. SAFE UPDATES & DELETES IN A TRANSACTION
-- ----------------------------------------------------------------------------

-- Disable autocommit for the session so changes are explicit
SET autocommit = 0;

-- Start an explicit transaction
START TRANSACTION;

-- Step A: Preview rows before updating (Safe SELECT-before-UPDATE pattern)
SELECT emp_id, first_name, last_name, status, salary
FROM employees
WHERE status = 'PROBATION';

-- Step B: Promote Nikhil Bhat (emp_id = 113) from PROBATION to ACTIVE with a 10% raise
UPDATE employees
SET status = 'ACTIVE',
    salary = ROUND(salary * 1.10, 2)
WHERE emp_id = 113
  AND status = 'PROBATION';

-- Create a savepoint after the valid promotion
SAVEPOINT sp_after_nikhil_promotion;

-- Step C: Simulate an accidental broad update (forgot specific ID, hit all PROBATION staff)
UPDATE employees
SET salary = 50000.00
WHERE status = 'PROBATION';

-- Verify the unintended change
SELECT emp_id, first_name, status, salary
FROM employees
WHERE status = 'PROBATION';

-- Step D: Roll back ONLY to the savepoint, undoing the mistake while keeping Nikhil's promotion
ROLLBACK TO SAVEPOINT sp_after_nikhil_promotion;

-- Step E: Assign the unassigned contractor (emp_id = 125) to DevOps & Cloud (dept_id = 50)
UPDATE employees
SET dept_id = 50
WHERE emp_id = 125
  AND dept_id IS NULL;

-- Step F: Final verification before committing
SELECT emp_id, first_name, last_name, status, salary, dept_id
FROM employees
WHERE emp_id IN (113, 125);

-- Permanently commit the verified changes
COMMIT;

-- Restore default autocommit behavior
SET autocommit = 1;