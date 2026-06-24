-- ============================================================
--  University App — Seed Data
--  Run AFTER schema.sql
--  All passwords are "password" (bcrypt cost 10)
--  News editor password is "news123"
-- ============================================================

-- ── Groups ───────────────────────────────────────────────────
INSERT INTO groups (code, name) VALUES
    ('CS-101', 'Информатика, 1 курс, 1 группа'),
    ('CS-102', 'Информатика, 1 курс, 2 группа'),
    ('CS-201', 'Информатика, 2 курс, 1 группа');

-- ── Users ────────────────────────────────────────────────────
-- Students
INSERT INTO users (email, password_hash, name, base_role, group_code) VALUES
    ('alice@student.edu',
     crypt('password', gen_salt('bf', 10)),
     'Алиса Иванова',    'student', 'CS-101'),
    ('petr@student.edu',
     crypt('password', gen_salt('bf', 10)),
     'Петр Сидоров',     'student', 'CS-101'),
    ('maria@student.edu',
     crypt('password', gen_salt('bf', 10)),
     'Мария Смирнова',   'student', 'CS-102'),
    ('ivan@student.edu',
     crypt('password', gen_salt('bf', 10)),
     'Иван Кузнецов',    'student', 'CS-201');

-- Teachers (no group_code)
INSERT INTO users (email, password_hash, name, base_role) VALUES
    ('bob@teacher.edu',
     crypt('password', gen_salt('bf', 10)),
     'Петров Борис Алексеевич',    'teacher'),
    ('elena@teacher.edu',
     crypt('password', gen_salt('bf', 10)),
     'Соколова Елена Викторовна',  'teacher');

-- News editor (student role with special permission)
INSERT INTO users (email, password_hash, name, base_role) VALUES
    ('news@univ.edu',
     crypt('news123', gen_salt('bf', 10)),
     'Редактор новостей', 'student');

-- ── Teacher-Group assignments ─────────────────────────────────
-- bob teaches CS-101 and CS-102
INSERT INTO teacher_groups (teacher_id, group_code)
SELECT id, 'CS-101' FROM users WHERE email = 'bob@teacher.edu'
UNION ALL
SELECT id, 'CS-102' FROM users WHERE email = 'bob@teacher.edu';

-- elena teaches CS-201
INSERT INTO teacher_groups (teacher_id, group_code)
SELECT id, 'CS-201' FROM users WHERE email = 'elena@teacher.edu';

-- ── Permissions ──────────────────────────────────────────────
INSERT INTO user_permissions (user_id, permission)
SELECT id, 'MANAGE_NEWS' FROM users WHERE email = 'news@univ.edu';

-- ── Schedules ────────────────────────────────────────────────
INSERT INTO schedules (subject, time_slot, teacher_id, room, group_code)
SELECT 'Математика',           '09:00-10:30', id, '101', 'CS-101' FROM users WHERE email = 'bob@teacher.edu'
UNION ALL
SELECT 'Физика',               '10:40-12:10', id, '202', 'CS-101' FROM users WHERE email = 'bob@teacher.edu'
UNION ALL
SELECT 'Программирование',     '13:00-14:30', id, '303', 'CS-101' FROM users WHERE email = 'bob@teacher.edu'
UNION ALL
SELECT 'Алгоритмы',            '09:00-10:30', id, '305', 'CS-102' FROM users WHERE email = 'bob@teacher.edu'
UNION ALL
SELECT 'Базы данных',          '10:40-12:10', id, '306', 'CS-102' FROM users WHERE email = 'bob@teacher.edu'
UNION ALL
SELECT 'Дискретная математика','11:00-12:30', id, '207', 'CS-201' FROM users WHERE email = 'elena@teacher.edu'
UNION ALL
SELECT 'Компьютерные сети',    '13:00-14:30', id, '215', 'CS-201' FROM users WHERE email = 'elena@teacher.edu';

-- ── Grades ───────────────────────────────────────────────────
-- alice (CS-101)
INSERT INTO grades (student_id, teacher_id, subject, score)
SELECT s.id, t.id, subj.subject, subj.score
FROM users s, users t,
     (VALUES ('Математика', 5), ('Программирование', 4), ('Физика', 5)) AS subj(subject, score)
WHERE s.email = 'alice@student.edu' AND t.email = 'bob@teacher.edu';

-- petr (CS-101)
INSERT INTO grades (student_id, teacher_id, subject, score)
SELECT s.id, t.id, subj.subject, subj.score
FROM users s, users t,
     (VALUES ('Математика', 4), ('Программирование', 5), ('Физика', 4)) AS subj(subject, score)
WHERE s.email = 'petr@student.edu' AND t.email = 'bob@teacher.edu';

-- maria (CS-102)
INSERT INTO grades (student_id, teacher_id, subject, score)
SELECT s.id, t.id, subj.subject, subj.score
FROM users s, users t,
     (VALUES ('Алгоритмы', 5), ('Базы данных', 5), ('Английский язык', 4)) AS subj(subject, score)
WHERE s.email = 'maria@student.edu' AND t.email = 'bob@teacher.edu';

-- ivan (CS-201)
INSERT INTO grades (student_id, teacher_id, subject, score)
SELECT s.id, t.id, subj.subject, subj.score
FROM users s, users t,
     (VALUES ('Дискретная математика', 5), ('Компьютерные сети', 4), ('Операционные системы', 5)) AS subj(subject, score)
WHERE s.email = 'ivan@student.edu' AND t.email = 'elena@teacher.edu';

-- ── News ─────────────────────────────────────────────────────
INSERT INTO news (title, content, date, created_by)
SELECT
    n.title, n.content, n.date::DATE,
    (SELECT id FROM users WHERE email = 'news@univ.edu')
FROM (VALUES
    ('Начало семестра',
     'Семестр начинается 1 сентября. Проверьте расписание и список дисциплин.',
     '2026-09-01'),
    ('Научная конференция',
     'Конференция молодых исследователей пройдет 10 октября в главном корпусе.',
     '2026-10-10'),
    ('Олимпиада по программированию',
     'Регистрация на университетскую олимпиаду открыта до конца ноября.',
     '2026-11-15')
) AS n(title, content, date);

-- ── Attendance sessions ───────────────────────────────────────
-- Session 1: Математика CS-101 (closed)
INSERT INTO attendance_sessions
    (schedule_id, subject, group_code, teacher_id, lesson_date, started_at, closed_at, state)
SELECT
    sc.id, 'Математика', 'CS-101', t.id,
    '2026-04-01', '2026-04-01 09:00:00+00', '2026-04-01 10:30:00+00', 'CLOSED'
FROM schedules sc, users t
WHERE sc.subject = 'Математика' AND sc.group_code = 'CS-101'
  AND t.email = 'bob@teacher.edu';

-- Session 2: Программирование CS-101 (closed)
INSERT INTO attendance_sessions
    (schedule_id, subject, group_code, teacher_id, lesson_date, started_at, closed_at, state)
SELECT
    sc.id, 'Программирование', 'CS-101', t.id,
    '2026-04-03', '2026-04-03 13:00:00+00', '2026-04-03 14:30:00+00', 'CLOSED'
FROM schedules sc, users t
WHERE sc.subject = 'Программирование' AND sc.group_code = 'CS-101'
  AND t.email = 'bob@teacher.edu';

-- Session 3: Дискретная математика CS-201 (closed)
INSERT INTO attendance_sessions
    (schedule_id, subject, group_code, teacher_id, lesson_date, started_at, closed_at, state)
SELECT
    sc.id, 'Дискретная математика', 'CS-201', t.id,
    '2026-04-02', '2026-04-02 11:00:00+00', '2026-04-02 12:30:00+00', 'CLOSED'
FROM schedules sc, users t
WHERE sc.subject = 'Дискретная математика' AND sc.group_code = 'CS-201'
  AND t.email = 'elena@teacher.edu';

-- ── Attendance records ────────────────────────────────────────
-- Session 1 records
INSERT INTO attendance_records (session_id, student_id, status, source, marked_at)
SELECT s.id, u.id, 'PRESENT', 'MANUAL', '2026-04-01 09:03:00+00'
FROM attendance_sessions s, users u
WHERE s.subject = 'Математика' AND s.lesson_date = '2026-04-01'
  AND u.email = 'alice@student.edu';

INSERT INTO attendance_records (session_id, student_id, status, source, marked_at)
SELECT s.id, u.id, 'LATE', 'MANUAL', '2026-04-01 09:12:00+00'
FROM attendance_sessions s, users u
WHERE s.subject = 'Математика' AND s.lesson_date = '2026-04-01'
  AND u.email = 'petr@student.edu';

-- Session 2 records
INSERT INTO attendance_records (session_id, student_id, status, source, marked_at)
SELECT s.id, u.id, 'ABSENT', 'MANUAL', '2026-04-03 13:30:00+00'
FROM attendance_sessions s, users u
WHERE s.subject = 'Программирование' AND s.lesson_date = '2026-04-03'
  AND u.email = 'alice@student.edu';

INSERT INTO attendance_records (session_id, student_id, status, source, marked_at)
SELECT s.id, u.id, 'PRESENT', 'MANUAL', '2026-04-03 13:05:00+00'
FROM attendance_sessions s, users u
WHERE s.subject = 'Программирование' AND s.lesson_date = '2026-04-03'
  AND u.email = 'petr@student.edu';

-- Session 3 records
INSERT INTO attendance_records (session_id, student_id, status, source, marked_at)
SELECT s.id, u.id, 'PRESENT', 'MANUAL', '2026-04-02 11:02:00+00'
FROM attendance_sessions s, users u
WHERE s.subject = 'Дискретная математика' AND s.lesson_date = '2026-04-02'
  AND u.email = 'ivan@student.edu';
