PRAGMA foreign_keys = OFF;

DROP TABLE IF EXISTS grades;
DROP TABLE IF EXISTS group_subjects;
DROP TABLE IF EXISTS teacher_subjects;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS teachers;
DROP TABLE IF EXISTS subjects;
DROP TABLE IF EXISTS groups;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS sqlite_sequence;

PRAGMA foreign_keys = ON;


CREATE TABLE users (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name  TEXT NOT NULL,
    last_name   TEXT NOT NULL,
    username    TEXT NOT NULL UNIQUE,
    password    TEXT NOT NULL,
    role        TEXT NOT NULL CHECK (role IN ('ADMIN', 'TEACHER', 'STUDENT'))
);


CREATE TABLE groups (
    id      INTEGER PRIMARY KEY AUTOINCREMENT,
    name    TEXT NOT NULL UNIQUE
);

CREATE TABLE subjects (
    id      INTEGER PRIMARY KEY AUTOINCREMENT,
    name    TEXT NOT NULL UNIQUE
);

CREATE TABLE teachers (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id     INTEGER NOT NULL UNIQUE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE students (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id     INTEGER,
    group_id    INTEGER,
    first_name  TEXT NOT NULL,
    last_name   TEXT NOT NULL,
    email       TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE SET NULL
);

CREATE TABLE group_subjects (
    group_id    INTEGER NOT NULL,
    subject_id  INTEGER NOT NULL,
    PRIMARY KEY (group_id, subject_id),
    FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE
);


CREATE TABLE teacher_subjects (
    teacher_id  INTEGER NOT NULL,
    subject_id  INTEGER NOT NULL,
    PRIMARY KEY (teacher_id, subject_id),
    FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE
);

CREATE TABLE grades (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id  INTEGER NOT NULL,
    subject_id  INTEGER NOT NULL,
    teacher_id  INTEGER NOT NULL,
    value       INTEGER NOT NULL CHECK (value BETWEEN 1 AND 10),
    grade_date  TEXT NOT NULL,
    comment     TEXT DEFAULT NULL,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE,
    FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE CASCADE
);



INSERT INTO users (first_name, last_name, username, password, role)
VALUES ('Admin', 'Admin', 'admin', 'admin', 'ADMIN');

INSERT INTO users (first_name, last_name, username, password, role)
VALUES ('John', 'Teacher', 'john', 'teacher', 'TEACHER');

INSERT INTO users (first_name, last_name, username, password, role)
VALUES ('Anna', 'Student', 'anna', 'student', 'STUDENT');

INSERT INTO groups (name) VALUES ('IF-1');
INSERT INTO groups (name) VALUES ('IF-2');

INSERT INTO subjects (name) VALUES ('Programming');
INSERT INTO subjects (name) VALUES ('Mathematics');
INSERT INTO subjects (name) VALUES ('Databases');

INSERT INTO teachers (user_id) VALUES (2);

INSERT INTO students (user_id, group_id, first_name, last_name, email)
VALUES (3, 1, 'Anna', 'Student', 'anna@example.com');

INSERT INTO group_subjects (group_id, subject_id) VALUES (1, 1);
INSERT INTO group_subjects (group_id, subject_id) VALUES (1, 2);

INSERT INTO teacher_subjects (teacher_id, subject_id) VALUES (1, 1);

INSERT INTO grades (student_id, subject_id, teacher_id, value, grade_date, comment)
VALUES (1, 1, 1, 8, '2024-12-10', 'Good work on the assignment!');

INSERT INTO grades (student_id, subject_id, teacher_id, value, grade_date, comment)
VALUES (1, 2, 1, 9, '2024-12-09', 'Excellent understanding of algorithms');

INSERT INTO grades (student_id, subject_id, teacher_id, value, grade_date, comment)
VALUES (1, 1, 1, 7, '2024-12-08', 'Needs improvement on code structure');