const express = require("express");

module.exports = (db) => {
    const router = express.Router();

    // Get all questions of a quiz with their options
    router.get("/:quizId/questions", (req, res) => {
        const sql = `
            SELECT q.question_id, q.quiz_id, q.question_text,
                   o.option_id, o.option_text, o.is_correct
            FROM questions q
            LEFT JOIN options o ON q.question_id = o.question_id
            WHERE q.quiz_id = ?
        `;

        db.query(sql, [req.params.quizId], (err, rows) => {
            if (err) return res.status(500).json({ error: err.message });

            const questions = {};

            rows.forEach(row => {
                if (!questions[row.question_id]) {
                    questions[row.question_id] = {
                        question_id: row.question_id,
                        quiz_id: row.quiz_id,
                        question_text: row.question_text,
                        options: []
                    };
                }

                if (row.option_id) {
                    questions[row.question_id].options.push({
                        option_id: row.option_id,
                        option_text: row.option_text,
                        is_correct: row.is_correct
                    });
                }
            });

            res.json(Object.values(questions));
        });
    });

    // Add a question with its options
    router.post("/:quizId/questions", (req, res) => {
        const { question_text, options } = req.body;
        const quizId = req.params.quizId;

        if (!question_text || !Array.isArray(options) ||
            options.length === 0 ||
            !options.some(option => option.is_correct)) {
            return res.status(400).json({
                message: "Question text and at least one correct option are required"
            });
        }

        db.beginTransaction(err => {
            if (err) return res.status(500).json({ error: err.message });

            db.query(
                "INSERT INTO questions (quiz_id, question_text) VALUES (?, ?)",
                [quizId, question_text],
                (err, result) => {
                    if (err) {
                        return db.rollback(() =>
                            res.status(500).json({ error: err.message })
                        );
                    }

                    const questionId = result.insertId;

                    const optionValues = options.map(option => [
                        questionId,
                        option.option_text,
                        option.is_correct ? 1 : 0
                    ]);

                    if (options.some(option => !option.option_text)) {
                        return db.rollback(() =>
                            res.status(400).json({
                                message: "Every option must have text"
                            })
                        );
                    }

                    db.query(
                        "INSERT INTO options (question_id, option_text, is_correct) VALUES ?",
                        [optionValues],
                        err => {
                            if (err) {
                                return db.rollback(() =>
                                    res.status(500).json({ error: err.message })
                                );
                            }

                            db.query(
                                "UPDATE quizzes SET total_questions = (SELECT COUNT(*) FROM questions WHERE quiz_id = ?) WHERE quiz_id = ?",
                                [quizId, quizId],
                                err => {
                                    if (err) {
                                        return db.rollback(() =>
                                            res.status(500).json({ error: err.message })
                                        );
                                    }

                                    db.commit(err => {
                                        if (err) {
                                            return db.rollback(() =>
                                                res.status(500).json({ error: err.message })
                                            );
                                        }

                                        res.status(201).json({
                                            message: "Question added successfully",
                                            question_id: questionId
                                        });
                                    });
                                }
                            );
                        }
                    );
                }
            );
        });
    });

    // Update a question and replace its options
    router.put("/:quizId/questions/:questionId", (req, res) => {
        const { question_text, options } = req.body;
        const { quizId, questionId } = req.params;

        if (!question_text || !Array.isArray(options) ||
            options.length === 0 ||
            !options.some(option => option.is_correct) ||
            options.some(option => !option.option_text)) {
            return res.status(400).json({
                message: "Question text and valid options with at least one correct answer are required"
            });
        }

        db.beginTransaction(err => {
            if (err) return res.status(500).json({ error: err.message });

            db.query(
                "UPDATE questions SET question_text = ? WHERE question_id = ? AND quiz_id = ?",
                [question_text, questionId, quizId],
                (err, result) => {
                    if (err || result.affectedRows === 0) {
                        return db.rollback(() =>
                            res.status(err ? 500 : 404).json({
                                message: err ? err.message : "Question not found"
                            })
                        );
                    }

                    db.query(
                        "DELETE FROM options WHERE question_id = ?",
                        [questionId],
                        err => {
                            if (err) {
                                return db.rollback(() =>
                                    res.status(500).json({ error: err.message })
                                );
                            }

                            const values = options.map(option => [
                                questionId,
                                option.option_text,
                                option.is_correct ? 1 : 0
                            ]);

                            db.query(
                                "INSERT INTO options (question_id, option_text, is_correct) VALUES ?",
                                [values],
                                err => {
                                    if (err) {
                                        return db.rollback(() =>
                                            res.status(500).json({ error: err.message })
                                        );
                                    }

                                    db.commit(err => {
                                        if (err) {
                                            return db.rollback(() =>
                                                res.status(500).json({ error: err.message })
                                            );
                                        }

                                        res.json({
                                            message: "Question updated successfully"
                                        });
                                    });
                                }
                            );
                        }
                    );
                }
            );
        });
    });

    // Delete a question and its options
    router.delete("/:quizId/questions/:questionId", (req, res) => {
        const { quizId, questionId } = req.params;

        db.beginTransaction(err => {
            if (err) return res.status(500).json({ error: err.message });

            db.query(
                "DELETE FROM options WHERE question_id = ?",
                [questionId],
                err => {
                    if (err) {
                        return db.rollback(() =>
                            res.status(500).json({ error: err.message })
                        );
                    }

                    db.query(
                        "DELETE FROM questions WHERE question_id = ? AND quiz_id = ?",
                        [questionId, quizId],
                        (err, result) => {
                            if (err || result.affectedRows === 0) {
                                return db.rollback(() =>
                                    res.status(err ? 500 : 404).json({
                                        message: err ? err.message : "Question not found"
                                    })
                                );
                            }

                            db.query(
                                "UPDATE quizzes SET total_questions = (SELECT COUNT(*) FROM questions WHERE quiz_id = ?) WHERE quiz_id = ?",
                                [quizId, quizId],
                                err => {
                                    if (err) {
                                        return db.rollback(() =>
                                            res.status(500).json({ error: err.message })
                                        );
                                    }

                                    db.commit(err => {
                                        if (err) {
                                            return db.rollback(() =>
                                                res.status(500).json({ error: err.message })
                                            );
                                        }

                                        res.json({
                                            message: "Question deleted successfully"
                                        });
                                    });
                                }
                            );
                        }
                    );
                }
            );
        });
    });

    return router;
};