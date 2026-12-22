CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(190) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    failed_login_attempts INT NOT NULL DEFAULT 0,
    locked_until TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE refresh_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_rt_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    price_paise INT NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'INR',
    duration_days INT NOT NULL DEFAULT 365,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_subscriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    order_reference VARCHAR(100) NOT NULL UNIQUE,
    payment_reference VARCHAR(120),
    amount_paise INT NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'INR',
    start_date TIMESTAMP NULL,
    end_date TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_us_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_us_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    INDEX idx_us_user_course (user_id, course_id, status, end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE folders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    course_id BIGINT NOT NULL,
    parent_id BIGINT NULL,
    display_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_folder_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    CONSTRAINT fk_folder_parent FOREIGN KEY (parent_id) REFERENCES folders(id) ON DELETE CASCADE,
    INDEX idx_folder_parent (parent_id),
    INDEX idx_folder_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE content_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    folder_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    content_type VARCHAR(20) NOT NULL,  -- PDF, IMAGE, VIDEO, QUIZ
    access_level VARCHAR(20) NOT NULL,  -- FREE, SUBSCRIPTION
    stored_filename VARCHAR(255) NULL,
    original_filename VARCHAR(255) NULL,
    mime_type VARCHAR(120) NULL,
    file_size_bytes BIGINT NOT NULL DEFAULT 0,
    sha256_checksum VARCHAR(64) NULL,
    video_url VARCHAR(500) NULL,
    duration_minutes INT NULL,
    uploaded_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ci_folder FOREIGN KEY (folder_id) REFERENCES folders(id) ON DELETE CASCADE,
    CONSTRAINT fk_ci_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    CONSTRAINT fk_ci_uploader FOREIGN KEY (uploaded_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_ci_folder (folder_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE quiz_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content_item_id BIGINT NOT NULL,
    question_order INT NOT NULL DEFAULT 1,
    question_text TEXT NOT NULL,
    option_a VARCHAR(500) NOT NULL,
    option_b VARCHAR(500) NOT NULL,
    option_c VARCHAR(500) NOT NULL,
    option_d VARCHAR(500) NOT NULL,
    correct_option CHAR(1) NOT NULL,  -- A, B, C, D
    marks DECIMAL(6,2) NOT NULL DEFAULT 1.00,
    ai_explanation TEXT NULL,
    CONSTRAINT fk_qq_item FOREIGN KEY (content_item_id) REFERENCES content_items(id) ON DELETE CASCADE,
    INDEX idx_qq_item (content_item_id, question_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE quiz_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    content_item_id BIGINT NOT NULL,
    total_questions INT NOT NULL,
    correct_count INT NOT NULL,
    wrong_count INT NOT NULL,
    unanswered_count INT NOT NULL,
    total_marks DECIMAL(8,2) NOT NULL,
    max_marks DECIMAL(8,2) NOT NULL,
    attempted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_qa_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_qa_item FOREIGN KEY (content_item_id) REFERENCES content_items(id) ON DELETE CASCADE,
    INDEX idx_qa_user_item (user_id, content_item_id, attempted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE quiz_attempt_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_option VARCHAR(1) NULL,
    is_correct BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_qaa_attempt FOREIGN KEY (attempt_id) REFERENCES quiz_attempts(id) ON DELETE CASCADE,
    CONSTRAINT fk_qaa_question FOREIGN KEY (question_id) REFERENCES quiz_questions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Seed Courses (Exams)
INSERT INTO courses (id, code, name, description, price_paise, currency, duration_days) VALUES
(1, 'DSSSB', 'DSSSB Exam', 'Complete preparation for DSSSB PRT, TGT, PGT & LDC with notes, videos, and mock tests.', 49900, 'INR', 365),
(2, 'IBPS',  'IBPS Exam',  'Full course for IBPS PO, Clerk, and SO covering Quant, Reasoning, English & Banking.', 59900, 'INR', 365),
(3, 'RRB',   'RRB Exam',   'Complete RRB NTPC, Group D & ALP study material, practice PDFs, and test series.', 39900, 'INR', 365),
(4, 'SSC',   'SSC CGL',    'Structured tier-wise preparation for SSC CGL & CHSL with full mock quizzes.', 54900, 'INR', 365),
(5, 'CTET',  'CTET Exam',  'Child Development, Pedagogy, Maths & EVS notes and practice series for CTET.', 34900, 'INR', 365);

-- Seed Root Exam Folders
INSERT INTO folders (id, name, description, course_id, parent_id, display_order) VALUES
(1, 'DSSSB Exam', 'All DSSSB subjects, PDFs, videos & mock tests', 1, NULL, 1),
(2, 'IBPS Exam',  'Quantitative Aptitude, Reasoning & Banking',   2, NULL, 2),
(3, 'RRB Exam',   'NTPC, Group D & ALP preparation folders',      3, NULL, 3),
(4, 'SSC CGL',    'Tier 1 & Tier 2 structured folders',           4, NULL, 4),
(5, 'CTET Exam',  'Paper 1 & Paper 2 subject folders',            5, NULL, 5);

-- Seed Subfolders inside each Exam Folder
INSERT INTO folders (id, name, description, course_id, parent_id, display_order) VALUES
(10, 'Maths',             'Arithmetic, Algebra, Geometry & DI',     1, 1, 1),
(11, 'Reasoning',         'Verbal & Non-Verbal Reasoning',          1, 1, 2),
(12, 'General Awareness', 'Static GK & Current Affairs',            1, 1, 3),
(13, 'English',           'Grammar, Comprehension & Vocabulary',    1, 1, 4),
(20, 'Quantitative Aptitude', 'Number System, Percentage & DI',     2, 2, 1),
(21, 'Reasoning Ability',     'Puzzles, Syllogism & Seating',       2, 2, 2),
(22, 'Banking Awareness',     'RBI, Monetary Policy & Terms',       2, 2, 3),
(30, 'Mathematics',       'Speed Maths, Trigonometry & Mensuration',3, 3, 1),
(31, 'General Science',   'Physics, Chemistry & Biology Notes',     3, 3, 2),
(40, 'Quant & DI',        'SSC CGL Quantitative Aptitude',          4, 4, 1),
(50, 'Child Pedagogy',    'CDP Theories & Practice Sets',           5, 5, 1);

-- Seed Sample Free Question PDF & Subscription Quiz in DSSSB -> Maths
INSERT INTO content_items (id, folder_id, course_id, title, description, content_type, access_level, duration_minutes) VALUES
(1, 10, 1, 'Percentage & Ratio — Free Practice Sheet', 'Free Q&A practice sheet with all answers listed at the bottom.', 'PDF', 'FREE', NULL),
(2, 10, 1, 'DSSSB Maths Mock Test 01', 'Full interactive one-by-one quiz with instant scoring and step-by-step reasons.', 'QUIZ', 'SUBSCRIPTION', 15),
(3, 20, 2, 'IBPS PO Quant Speed Test 01', 'Subscription-based timed mock quiz with automatic score tracking.', 'QUIZ', 'SUBSCRIPTION', 15);

-- Free Practice Sheet Q&A (shows questions with options + all answers at the end)
INSERT INTO quiz_questions (content_item_id, question_order, question_text, option_a, option_b, option_c, option_d, correct_option, marks) VALUES
(1, 1, 'What is 25% of 480?', '100', '120', '140', '160', 'B', 1.00),
(1, 2, 'If A:B = 2:3 and B:C = 4:5, what is A:C?', '6:15', '8:15', '2:5', '8:12', 'B', 1.00),
(1, 3, 'A shirt priced at Rs. 800 is sold at a 15% discount. What is the selling price?', 'Rs. 660', 'Rs. 680', 'Rs. 700', 'Rs. 720', 'B', 1.00);

-- Subscription Quiz 1 (DSSSB Maths)
INSERT INTO quiz_questions (content_item_id, question_order, question_text, option_a, option_b, option_c, option_d, correct_option, marks) VALUES
(2, 1, 'A train 150m long passes a pole in 15 seconds. What is its speed in km/h?', '32 km/h', '36 km/h', '40 km/h', '45 km/h', 'B', 1.00),
(2, 2, 'The average of five consecutive odd numbers is 27. What is the largest number?', '29', '31', '33', '35', 'B', 1.00),
(2, 3, 'Find the simple interest on Rs. 5000 at 8% per annum for 3 years.', 'Rs. 1000', 'Rs. 1200', 'Rs. 1500', 'Rs. 1600', 'B', 1.00),
(2, 4, 'If 12 workers complete a job in 18 days, how many days will 9 workers take?', '20 days', '22 days', '24 days', '26 days', 'C', 1.00);

-- Subscription Quiz 2 (IBPS Quant)
INSERT INTO quiz_questions (content_item_id, question_order, question_text, option_a, option_b, option_c, option_d, correct_option, marks) VALUES
(3, 1, 'What is the next number in the series: 2, 6, 12, 20, 30, ?', '38', '40', '42', '44', 'C', 1.00),
(3, 2, 'A boat travels 24 km downstream in 2 hours and 16 km upstream in 2 hours. Find the speed of the stream.', '1 km/h', '2 km/h', '3 km/h', '4 km/h', 'B', 1.00),
(3, 3, 'Compound interest on Rs. 10000 at 10% p.a. compounded annually for 2 years is:', 'Rs. 2000', 'Rs. 2100', 'Rs. 2200', 'Rs. 2500', 'B', 1.00);
