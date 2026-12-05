+--------------------+         +-------------------------+
|    departments     |         |         faculty         |
+--------------------+         +-------------------------+
| PK dept_code       |----<    | PK faculty_id           |
| UK dept_name       |  1   N  |    faculty_name         |
+--------------------+         |    faculty_office       |
         |                     | FK dept_code            |
         | 1                   +-------------------------+
         |                                  | 1
         | N                                |
+--------------------+                      | N
|      students      |         +-------------------------+
+--------------------+         |         courses         |
| PK student_id      |         +-------------------------+
|    student_name    |         | PK course_code          |
| UK student_email   |         | UK course_title         |
| FK dept_code       |         |    credits              |
+--------------------+         | FK faculty_id           |
         | 1                   +-------------------------+
         |                                  | 1
         | N                                |
+--------------------+                      | N
|   registrations    |         +-------------------------+
+--------------------+         |  registration_courses   |
| PK reg_id          |----<    +-------------------------+
| FK student_id      |  1   N  | PK,FK reg_id            |
|    semester        |         | PK,FK course_code       |
|    fee_amount      |         |       grade             |
|    payment_status  |         +-------------------------+
+--------------------+