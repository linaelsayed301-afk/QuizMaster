require("dotenv").config();

const express = require("express");
const pool = require("./database");

const app = express();

app.use(express.json());

// 1. Home Route
app.get("/", (req, res) => {
    res.send("QuizMaster Analytics Backend is Running!");
});

// 2. Test Database Connection
app.get("/test-db", async (req, res) => {
    try {
        const [rows] = await pool.query("SELECT 1 AS result");

        res.json({
            message: "MySQL Connected Successfully!",
            data: rows
        });
    } catch (error) {
        console.error("Database Error:", error.message);

        res.status(500).json({
            message: "Database Connection Failed"
        });
    }
});

// 3. Analytics Summary API
app.get("/analytics/summary", async (req, res) => {
    try {
        const [rows] = await pool.query(`
            SELECT
                COUNT(*) AS total_attempts,
                ROUND(AVG(score), 2) AS average_score,
                MAX(score) AS highest_score,
                MIN(score) AS lowest_score
            FROM attempts
        `);

        res.json({
            message: "Analytics Summary Retrieved Successfully",
            data: rows[0]
        });
    } catch (error) {
        console.error("Summary Error:", error.message);

        res.status(500).json({
            message: "Failed to retrieve analytics"
        });
    }
});

// 4. Student Performance API
app.get("/analytics/students", async (req, res) => {
    try {
        const [rows] = await pool.query(`
            SELECT
                s.student_id,
                s.student_name,
                COUNT(a.attempt_id) AS total_attempts,
                ROUND(AVG(a.score), 2) AS average_score,
                MAX(a.score) AS highest_score,
                MIN(a.score) AS lowest_score
            FROM students s
            LEFT JOIN attempts a
                ON s.student_id = a.student_id
            GROUP BY s.student_id, s.student_name
        `);

        res.json({
            message: "Student Performance Retrieved Successfully",
            data: rows
        });
    } catch (error) {
        console.error("Student Performance Error:", error.message);

        res.status(500).json({
            message: "Failed to retrieve student performance"
        });
    }
});

// 5. Quiz Analytics API
app.get("/analytics/quizzes", async (req, res) => {
    try {
        const [rows] = await pool.query(`
            SELECT
                q.quiz_id,
                q.quiz_title,
                q.total_questions,
                COUNT(a.attempt_id) AS total_attempts,
                ROUND(AVG(a.score), 2) AS average_score,
                MAX(a.score) AS highest_score,
                MIN(a.score) AS lowest_score
            FROM quizzes q
            LEFT JOIN attempts a
                ON q.quiz_id = a.quiz_id
            GROUP BY
                q.quiz_id,
                q.quiz_title,
                q.total_questions
        `);

        res.json({
            message: "Quiz Analytics Retrieved Successfully",
            data: rows
        });
    } catch (error) {
        console.error("Quiz Analytics Error:", error.message);

        res.status(500).json({
            message: "Failed to retrieve quiz analytics"
        });
    }
});

// 6. Question Correctness Statistics API
app.get("/analytics/questions", async (req, res) => {
    try {
        const [rows] = await pool.query(`
            SELECT
                q.question_id,
                q.question_text,
                COUNT(aa.answer_id) AS total_answers,

                SUM(
                    CASE
                        WHEN aa.is_correct = 1 THEN 1
                        ELSE 0
                    END
                ) AS correct_answers,

                SUM(
                    CASE
                        WHEN aa.is_correct = 0 THEN 1
                        ELSE 0
                    END
                ) AS incorrect_answers,

                ROUND(
                    100.0 * SUM(
                        CASE
                            WHEN aa.is_correct = 1 THEN 1
                            ELSE 0
                        END
                    ) / NULLIF(COUNT(aa.answer_id), 0),
                    2
                ) AS correctness_percentage

            FROM questions q
            LEFT JOIN attempt_answers aa
                ON q.question_id = aa.question_id

            GROUP BY
                q.question_id,
                q.question_text
        `);

        res.json({
            message: "Question Statistics Retrieved Successfully",
            data: rows
        });
    } catch (error) {
        console.error("Question Statistics Error:", error.message);

        res.status(500).json({
            message: "Failed to retrieve question statistics"
        });
    }
});

// 7. CSV Export API
app.get("/analytics/export", async (req, res) => {
    try {
        const [rows] = await pool.query(`
            SELECT
                a.attempt_id,
                s.student_name,
                q.quiz_title,
                a.score,
                a.attempt_date
            FROM attempts a
            JOIN students s
                ON a.student_id = s.student_id
            JOIN quizzes q
                ON a.quiz_id = q.quiz_id
            ORDER BY a.attempt_id
        `);

        const headers = [
            "Attempt ID",
            "Student Name",
            "Quiz Title",
            "Score",
            "Attempt Date"
        ];

        const escapeCSV = (value) => {
            if (value === null || value === undefined) {
                return '""';
            }

            const text = String(value).replace(/"/g, '""');
            return `"${text}"`;
        };

        const csvRows = [
            headers.map(escapeCSV).join(","),
            ...rows.map(row => [
                row.attempt_id,
                row.student_name,
                row.quiz_title,
                row.score,
                row.attempt_date
            ].map(escapeCSV).join(","))
        ];

        const csvContent = "\uFEFF" + csvRows.join("\r\n");

        res.setHeader(
            "Content-Type",
            "text/csv; charset=utf-8"
        );

        res.setHeader(
            "Content-Disposition",
            'attachment; filename="quizmaster_analytics.csv"'
        );

        res.send(csvContent);

    } catch (error) {
        console.error("CSV Export Error:", error.message);

        res.status(500).json({
            message: "Failed to export analytics data"
        });
    }
});

// Start Server
const PORT = 3000;

const server = app.listen(PORT, "0.0.0.0", () => {
    console.log(`Server is running on port ${PORT}`);
});

server.on("close", () => {
    console.log("Server was closed!");
});

server.on("error", (error) => {
    console.log("Server Error:", error.message);
});