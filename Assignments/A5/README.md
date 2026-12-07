# Assignment 5: SQL and Database — Student Course Enrollment System

## Problem Statement

1. Design normalized `Student`, `Course`, and `Enrollment` tables with primary keys (`PK`), foreign keys (`FK`), and integrity constraints.
2. Insert at least ten student records and five course records.
3. Write `SELECT` queries utilizing `WHERE`, `IN`, `BETWEEN`, and `LIKE`.
4. Write `INNER JOIN` and `LEFT JOIN` queries to display student-course enrollment data.
5. Produce a course-wise summary report using `GROUP BY`, `HAVING`, `COUNT`, and `AVG`.
6. Demonstrate atomic transaction control using `COMMIT` and `ROLLBACK`.

---

## Entity-Relationship (Schema) Diagram

```text
+-------------------------+       +-----------------------------+       +-------------------------+
|         Student         |       |         Enrollment          |       |         Course          |
+-------------------------+       +-----------------------------+       +-------------------------+
| PK student_id (INT)     |<------| PK enrollment_id (INT)      |------>| PK course_id (INT)      |
|    full_name (VARCHAR)  |       | FK student_id (INT)         |       |    course_code (VARCHAR)|
|    email (VARCHAR)      |       | FK course_id (INT)          |       |    course_name (VARCHAR)|
|    department (VARCHAR) |       |    marks (DECIMAL(5,2))     |       |    credits (INT)        |
|    enrollment_year (INT)|       |    enrolled_on (DATE)       |       +-------------------------+
+-------------------------+       +-----------------------------+
```

---

## How to Execute

1. Open **MySQL Workbench**, **pgAdmin**, or your terminal SQL client (`mysql -u root -p`).
2. Execute `schema_and_data.sql` to create `student_management_db` and populate 10 students, 5 courses, and 14 enrollments.
3. Execute `queries.sql` section by section to verify filtering, join behaviors, aggregations, and transaction rollbacks.

---

## Query Highlights & Expected Results

- **Filtering (`WHERE`, `IN`, `BETWEEN`, `LIKE`):**
  - `WHERE department IN ('IT', 'CSE')` retrieves the 7 students enrolled in IT and CSE departments.
  - `WHERE marks BETWEEN 75.00 AND 95.00` filters high-scoring enrollments sorted descending.
  - `WHERE full_name LIKE 'A%' OR full_name LIKE 'K%'` matches students whose names begin with `A` or `K` (`Aarav Sharma`, `Ananya Menon`, `Karthik Raja`, `Kavya Krishnan`).
- **`INNER JOIN` vs. `LEFT JOIN`:**
  - `INNER JOIN` lists only the 14 active student-course enrollments.
  - `LEFT JOIN` starting from `Course` includes `CS305 (Cloud & DevOps Essentials)` with `NULL` student details, proving that courses without enrollments are preserved.
- **Course-Wise Report (`GROUP BY`, `HAVING`, `COUNT`, `AVG`):**
  - Aggregates student count and rounded average marks per course, filtering with `HAVING COUNT(e.student_id) >= 2` to display active courses with multiple enrollments.

---

## Normalization & Transaction Explanations

### 1. Database Normalization (1NF, 2NF, 3NF)

- **First Normal Form (1NF):** Every attribute holds atomic, single values (no comma-separated course lists inside `Student`) and every table defines a unique primary key.
- **Second Normal Form (2NF):** All non-key columns depend on the entire primary key. Moving student details to `Student` and course metadata to `Course` eliminates partial dependencies and duplicate data inside `Enrollment`.
- **Third Normal Form (3NF):** No transitive dependencies exist among non-key attributes. Student attributes (`email`, `department`) depend strictly on `student_id`, course attributes (`course_code`, `credits`) depend strictly on `course_id`, and `Enrollment` stores only the foreign keys (`student_id`, `course_id`) along with relationship-specific attributes (`marks`, `enrolled_on`).

### 2. Transaction Behavior (`COMMIT` vs. `ROLLBACK`)

- Transactions guarantee **ACID** properties (Atomicity, Consistency, Isolation, Durability).
- Inside a `START TRANSACTION` block, an `INSERT` into `Enrollment` remains tentative and isolated from other sessions until finalized.
- Executing **`ROLLBACK`** undoes all uncommitted changes within the transaction, restoring the table to its prior consistent state.
- Executing **`COMMIT`** permanently persists the changes to disk, making the new enrollment record durable and visible across all database connections.

---

## Learning Reflection

- Reinforced how junction tables (`Enrollment`) cleanly resolve many-to-many relationships with `FOREIGN KEY` and `UNIQUE (student_id, course_id)` constraints.
- Practiced distinguishing `WHERE` (row-level filtering prior to aggregation) from `HAVING` (group-level filtering after `COUNT`/`AVG`), as well as verifying atomic state changes using `ROLLBACK` and `COMMIT`.
