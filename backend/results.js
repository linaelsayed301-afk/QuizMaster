const express = require('express');
const db = require('./database');

const router = express.Router();

// Calculate Quiz Result
router.post('/calculate/:attempt_id', (req, res) => {
    const { attempt_id } = req.params;

    const query = `
        SELECT
            COUNT(q.question_id) AS total_score,
            SUM(
                CASE
                    WHEN o.is_correct = 1 THEN 1
                    ELSE 0
                END
            ) AS score
        FROM Attempts a
        JOIN Questions q ON q.quiz_id = a.quiz_id
        LEFT JOIN Attempt_Answers aa
            ON aa.attempt_id = a.attempt_id
            AND aa.question_id = q.question_id
        LEFT JOIN Options o
            ON o.option_id = aa.selected_option_id
            AND o.question_id = q.question_id
        WHERE a.attempt_id = ?
    `;

    db.query(query, [attempt_id], (err, results) => {
        if (err) {
            return res.status(500).json({
                message: err.message
            });
        }

        const { score, total_score } = results[0];

        if (!total_score) {
            return res.status(404).json({
                message: 'Attempt or questions not found'
            });
        }

        db.query(
            `INSERT INTO Results (attempt_id, score, total_score)
             VALUES (?, ?, ?)
             ON DUPLICATE KEY UPDATE
             score = VALUES(score),
             total_score = VALUES(total_score)`,
            [attempt_id, score || 0, total_score],
            (err) => {
                if (err) {
                    return res.status(500).json({
                        message: err.message
                    });
                }

                db.query(
                    `UPDATE Attempts
                     SET submitted_at = NOW()
                     WHERE attempt_id = ?`,
                    [attempt_id],
                    (err) => {
                        if (err) {
                            return res.status(500).json({
                                message: err.message
                            });
                        }

                        res.json({
                            message: 'Result calculated successfully',
                            attempt_id,
                            score: score || 0,
                            total_score
                        });
                    }
                );
            }
        );
    });
});

module.exports = router;