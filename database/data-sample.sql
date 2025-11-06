-- Sample Data for Organization Data Export Service
USE org_db;

-- Insert root organizational unit (parent_id = 0)
INSERT INTO org_unit (org_unit_id, org_unit_code, org_unit_name, parent_id) VALUES
(1, 'ORG-ROOT', 'ABC Corporation', 0);

-- Insert level 2 organizational units (departments under root)
INSERT INTO org_unit (org_unit_id, org_unit_code, org_unit_name, parent_id) VALUES
(2, 'IT-DEPT', 'Information Technology', 1),
(3, 'HR-DEPT', 'Human Resources', 1),
(4, 'FIN-DEPT', 'Finance', 1);

-- Insert level 3 organizational units (teams/divisions under departments)
INSERT INTO org_unit (org_unit_id, org_unit_code, org_unit_name, parent_id) VALUES
(5, 'IT-DEV', 'Development Team', 2),
(6, 'IT-OPS', 'Operations Team', 2),
(7, 'IT-QA', 'Quality Assurance', 2),
(8, 'HR-REC', 'Recruitment', 3),
(9, 'HR-PAY', 'Payroll', 3),
(10, 'FIN-ACC', 'Accounting', 4);

-- Insert sample employees
INSERT INTO employee (employee_code, first_name, last_name, email, phone, job_title, org_unit_id, hire_date, salary) VALUES
('EMP001', 'John', 'Smith', 'john.smith@abc.com', '555-0101', 'CEO', 1, '2015-01-15', 150000.00),
('EMP002', 'Sarah', 'Johnson', 'sarah.johnson@abc.com', '555-0102', 'CTO', 2, '2016-03-20', 130000.00),
('EMP003', 'Michael', 'Brown', 'michael.brown@abc.com', '555-0103', 'Senior Developer', 5, '2018-06-10', 95000.00),
('EMP004', 'Emily', 'Davis', 'emily.davis@abc.com', '555-0104', 'Developer', 5, '2019-08-15', 75000.00),
('EMP005', 'David', 'Wilson', 'david.wilson@abc.com', '555-0105', 'DevOps Engineer', 6, '2017-11-05', 85000.00),
('EMP006', 'Lisa', 'Anderson', 'lisa.anderson@abc.com', '555-0106', 'QA Lead', 7, '2018-02-28', 80000.00),
('EMP007', 'James', 'Taylor', 'james.taylor@abc.com', '555-0107', 'QA Engineer', 7, '2020-04-12', 65000.00),
('EMP008', 'Jennifer', 'Martinez', 'jennifer.martinez@abc.com', '555-0108', 'HR Manager', 3, '2016-09-01', 90000.00),
('EMP009', 'Robert', 'Garcia', 'robert.garcia@abc.com', '555-0109', 'Recruiter', 8, '2019-01-20', 60000.00),
('EMP010', 'Maria', 'Rodriguez', 'maria.rodriguez@abc.com', '555-0110', 'Payroll Specialist', 9, '2018-07-15', 55000.00),
('EMP011', 'William', 'Hernandez', 'william.hernandez@abc.com', '555-0111', 'CFO', 4, '2015-05-10', 140000.00),
('EMP012', 'Patricia', 'Lopez', 'patricia.lopez@abc.com', '555-0112', 'Senior Accountant', 10, '2017-12-01', 75000.00),
('EMP013', 'Thomas', 'Lee', 'thomas.lee@abc.com', '555-0113', 'Junior Developer', 5, '2021-03-15', 60000.00),
('EMP014', 'Linda', 'Walker', 'linda.walker@abc.com', '555-0114', 'System Administrator', 6, '2019-06-20', 70000.00),
('EMP015', 'Christopher', 'Hall', 'christopher.hall@abc.com', '555-0115', 'Accountant', 10, '2020-09-10', 65000.00);



