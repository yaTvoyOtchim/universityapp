-- ============================================================
--  University App — PostgreSQL Schema
--  Database: university_db
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";  -- for crypt() in seed data

-- ── Enum types ───────────────────────────────────────────────
CREATE TYPE user_role          AS ENUM ('student', 'teacher');
CREATE TYPE attendance_status  AS ENUM ('PRESENT', 'LATE', 'ABSENT', 'EXCUSED');
CREATE TYPE attendance_source  AS ENUM ('MANUAL', 'QR');
CREATE TYPE session_state      AS ENUM ('OPEN', 'CLOSED');

-- ── Groups ───────────────────────────────────────────────────
CREATE TABLE groups (
    code  VARCHAR(20)  PRIMARY KEY,
    name  VARCHAR(255) NOT NULL
);

COMMENT ON TABLE  groups       IS 'Academic groups (e.g. CS-101)';
COMMENT ON COLUMN groups.code  IS 'Short mnemonic used as FK in other tables';

-- ── Users ────────────────────────────────────────────────────
CREATE TABLE users (
    id             SERIAL       PRIMARY KEY,
    email          VARCHAR(255) NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,
    name           VARCHAR(255) NOT NULL,
    base_role      user_role    NOT NULL,
    -- students only; NULL for teachers
    group_code     VARCHAR(20)  REFERENCES groups(code) ON DELETE SET NULL,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_student_has_group
        CHECK (base_role <> 'student' OR group_code IS NOT NULL)
);

COMMENT ON COLUMN users.password_hash IS 'bcrypt hash (cost 10)';

-- ── Teacher ↔ Group assignments ──────────────────────────────
CREATE TABLE teacher_groups (
    teacher_id  INTEGER     NOT NULL REFERENCES users(id)   ON DELETE CASCADE,
    group_code  VARCHAR(20) NOT NULL REFERENCES groups(code) ON DELETE CASCADE,
    PRIMARY KEY (teacher_id, group_code)
);

-- ── Per-user permission flags ────────────────────────────────
CREATE TABLE user_permissions (
    user_id     INTEGER      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    permission  VARCHAR(100) NOT NULL,
    PRIMARY KEY (user_id, permission)
);

COMMENT ON TABLE user_permissions IS 'Stores extra flags like MANAGE_NEWS';

-- ── News ─────────────────────────────────────────────────────
CREATE TABLE news (
    id          SERIAL        PRIMARY KEY,
    title       VARCHAR(500)  NOT NULL,
    content     TEXT          NOT NULL,
    date        DATE          NOT NULL DEFAULT CURRENT_DATE,
    created_by  INTEGER       REFERENCES users(id) ON DELETE SET NULL,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- ── Schedules ────────────────────────────────────────────────
CREATE TABLE schedules (
    id          SERIAL       PRIMARY KEY,
    subject     VARCHAR(255) NOT NULL,
    -- "HH:MM-HH:MM" e.g. "09:00-10:30"
    time_slot   VARCHAR(20)  NOT NULL
                    CHECK (time_slot ~ '^\d{2}:\d{2}-\d{2}:\d{2}$'),
    teacher_id  INTEGER      REFERENCES users(id) ON DELETE SET NULL,
    room        VARCHAR(50)  NOT NULL,
    group_code  VARCHAR(20)  NOT NULL REFERENCES groups(code) ON DELETE CASCADE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ── Grades ───────────────────────────────────────────────────
CREATE TABLE grades (
    id          SERIAL      PRIMARY KEY,
    student_id  INTEGER     NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    teacher_id  INTEGER     REFERENCES users(id) ON DELETE SET NULL,
    subject     VARCHAR(255) NOT NULL,
    score       SMALLINT    NOT NULL CHECK (score BETWEEN 1 AND 5),
    graded_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

COMMENT ON COLUMN grades.score IS 'Russian 5-point scale: 1 (fail) – 5 (excellent)';

-- ── Attendance sessions ──────────────────────────────────────
CREATE TABLE attendance_sessions (
    id           SERIAL       PRIMARY KEY,
    schedule_id  INTEGER      REFERENCES schedules(id) ON DELETE SET NULL,
    subject      VARCHAR(255) NOT NULL,
    group_code   VARCHAR(20)  NOT NULL REFERENCES groups(code),
    teacher_id   INTEGER      NOT NULL REFERENCES users(id),
    lesson_date  DATE         NOT NULL,
    started_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    closed_at    TIMESTAMPTZ,
    state        session_state NOT NULL DEFAULT 'OPEN',

    -- one session per schedule per day
    UNIQUE (schedule_id, lesson_date),

    CONSTRAINT chk_closed_at_when_closed
        CHECK (state <> 'CLOSED' OR closed_at IS NOT NULL)
);

-- ── Attendance records ───────────────────────────────────────
CREATE TABLE attendance_records (
    id          SERIAL            PRIMARY KEY,
    session_id  INTEGER           NOT NULL REFERENCES attendance_sessions(id) ON DELETE CASCADE,
    student_id  INTEGER           NOT NULL REFERENCES users(id),
    status      attendance_status NOT NULL,
    source      attendance_source NOT NULL DEFAULT 'MANUAL',
    marked_at   TIMESTAMPTZ       NOT NULL DEFAULT NOW(),
    comment     TEXT,

    -- one record per student per session
    UNIQUE (session_id, student_id)
);

-- ── Refresh tokens (JWT) ─────────────────────────────────────
CREATE TABLE refresh_tokens (
    id          SERIAL       PRIMARY KEY,
    user_id     INTEGER      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash  VARCHAR(255) NOT NULL UNIQUE,
    issued_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    expires_at  TIMESTAMPTZ  NOT NULL,
    revoked_at  TIMESTAMPTZ,

    CONSTRAINT chk_expires_after_issued
        CHECK (expires_at > issued_at)
);

-- ── Indexes ──────────────────────────────────────────────────
CREATE INDEX idx_users_email        ON users(email);
CREATE INDEX idx_users_group        ON users(group_code);
CREATE INDEX idx_teacher_groups_tch ON teacher_groups(teacher_id);
CREATE INDEX idx_schedules_group    ON schedules(group_code);
CREATE INDEX idx_schedules_teacher  ON schedules(teacher_id);
CREATE INDEX idx_grades_student     ON grades(student_id);
CREATE INDEX idx_grades_teacher     ON grades(teacher_id);
CREATE INDEX idx_att_sess_group_dt  ON attendance_sessions(group_code, lesson_date);
CREATE INDEX idx_att_sess_teacher   ON attendance_sessions(teacher_id);
CREATE INDEX idx_att_rec_session    ON attendance_records(session_id);
CREATE INDEX idx_att_rec_student    ON attendance_records(student_id);
CREATE INDEX idx_refresh_tokens_usr ON refresh_tokens(user_id);

-- ── Trigger: auto-update updated_at ──────────────────────────
CREATE OR REPLACE FUNCTION fn_set_updated_at()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_news_updated_at
    BEFORE UPDATE ON news
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE TRIGGER trg_schedules_updated_at
    BEFORE UPDATE ON schedules
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE TRIGGER trg_grades_updated_at
    BEFORE UPDATE ON grades
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- ── View: attendance summary per student ─────────────────────
CREATE VIEW v_attendance_summary AS
SELECT
    ar.student_id,
    COUNT(*)                                                    AS total_sessions,
    COUNT(*) FILTER (WHERE ar.status = 'PRESENT')               AS present_count,
    COUNT(*) FILTER (WHERE ar.status = 'LATE')                  AS late_count,
    COUNT(*) FILTER (WHERE ar.status = 'ABSENT')                AS absent_count,
    COUNT(*) FILTER (WHERE ar.status = 'EXCUSED')               AS excused_count,
    COALESCE(
        ROUND(
            (COUNT(*) FILTER (WHERE ar.status = 'PRESENT') * 100.0
             + COUNT(*) FILTER (WHERE ar.status = 'LATE') * 50.0)
            / NULLIF(
                COUNT(*) - COUNT(*) FILTER (WHERE ar.status = 'EXCUSED'),
                0
            )
        )::INT,
        0
    )                                                           AS attendance_percent,
    CASE
        WHEN COUNT(*) FILTER (WHERE ar.status <> 'EXCUSED') = 0 THEN 'LOW'
        WHEN COALESCE(
            ROUND(
                (COUNT(*) FILTER (WHERE ar.status = 'PRESENT') * 100.0
                 + COUNT(*) FILTER (WHERE ar.status = 'LATE') * 50.0)
                / NULLIF(
                    COUNT(*) - COUNT(*) FILTER (WHERE ar.status = 'EXCUSED'),
                    0
                )
            )::INT, 0) < 70  THEN 'HIGH'
        WHEN COALESCE(
            ROUND(
                (COUNT(*) FILTER (WHERE ar.status = 'PRESENT') * 100.0
                 + COUNT(*) FILTER (WHERE ar.status = 'LATE') * 50.0)
                / NULLIF(
                    COUNT(*) - COUNT(*) FILTER (WHERE ar.status = 'EXCUSED'),
                    0
                )
            )::INT, 0) < 85  THEN 'MEDIUM'
        ELSE 'LOW'
    END                                                         AS risk_level
FROM attendance_records ar
JOIN attendance_sessions s ON s.id = ar.session_id
GROUP BY ar.student_id;

COMMENT ON VIEW v_attendance_summary IS
    'Precomputes per-student attendance stats; mirrors AttendanceSummary domain model';

-- ── View: group attendance summary ───────────────────────────
CREATE VIEW v_group_attendance_summary AS
SELECT
    u.group_code                                        AS group_code,
    COUNT(DISTINCT u.id)                                AS total_students,
    COALESCE(ROUND(AVG(vas.attendance_percent))::INT, 0) AS average_attendance_percent,
    COUNT(*) FILTER (WHERE vas.risk_level = 'HIGH')     AS high_risk_count,
    COUNT(*) FILTER (WHERE vas.risk_level = 'MEDIUM')   AS medium_risk_count,
    COUNT(*) FILTER (WHERE vas.risk_level = 'LOW')      AS low_risk_count
FROM users u
LEFT JOIN v_attendance_summary vas ON vas.student_id = u.id
WHERE u.base_role = 'student'
GROUP BY u.group_code;

COMMENT ON VIEW v_group_attendance_summary IS
    'Group-level attendance analytics; mirrors GroupAttendanceSummary domain model';
