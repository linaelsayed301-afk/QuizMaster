const express = require("express");

module.exports = (db) => {
    const router = express.Router();

    // Get all quizzes
    router.get("/", (req, res) => {
        db.query("SELECT * FROM quizzes", (err, results) => {
            if (err) {
                return res.status(500).json({ error: err.message });
            }
            res.json(results);
        });
    });

    // Get quiz by ID
    router.get("/:id", (req, res) => {
        db.query(
            "SELECT * FROM quizzes WHERE quiz_id = ?",
            [req.params.id],
            (err, results) => {
                if (err) {
                    return res.status(500).json({ error: err.message });
                }

                if (results.length === 0) {
                    return res.status(404).json({ message: "Quiz not found" });
                }

                res.json(results[0]);
            }
        );
    });

    // Create quiz
    router.post("/", (req, res) => {
        const { user_id, title, description, duration, total_questions } = req.body;

        if (!user_id || !title || !duration || total_questions == null) {
            return res.status(400).json({ message: "Missing required fields" });
        }

        const sql = `
            INSERT INTO quizzes
            (user_id, title, description, duration, total_questions)
            VALUES (?, ?, ?, ?, ?)
        `;

        db.query(
            sql,
            [user_id, title, description || null, duration, total_questions],
            (err, result) => {
                if (err) {
                    return res.status(500).json({ error: err.message });
                }

                res.status(201).json({
                    message: "Quiz created successfully",
                    quiz_id: result.insertId
                });
            }
        );
    });

    // Update quiz
    router.put("/:id", (req, res) => {
        const { title, description, duration, total_questions } = req.body;

        const sql = `
            UPDATE quizzes
            SET title = ?, description = ?, duration = ?, total_questions = ?
            WHERE quiz_id = ?
        `;

        db.query(
            sql,
            [title, description || null, duration, total_questions, req.params.id],
            (err, result) => {
                if (err) {
                    return res.status(500).json({ error: err.message });
                }

                if (result.affectedRows === 0) {
                    return res.status(404).json({ message: "Quiz not found" });
                }

                res.json({ message: "Quiz updated successfully" });
            }
        );
    });

    // Delete quiz
    router.delete("/:id", (req, res) => {
        db.query(
            "DELETE FROM quizzes WHERE quiz_id = ?",
            [req.params.id],
            (err, result) => {
                if (err) {
                    return res.status(500).json({ error: err.message });
                }

                if (result.affectedRows === 0) {
                    return res.status(404).json({ message: "Quiz not found" });
                }

                res.json({ message: "Quiz deleted successfully" });
            }
        );
    });

    return router;
};