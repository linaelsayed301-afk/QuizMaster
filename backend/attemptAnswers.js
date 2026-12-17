const express = require('express');
const db = require('./database');

const router = express.Router();

// Save student answer
router.post('/save', (req, res) => {
    const { attempt_id, question_id, selected_option_id } = req.body;

    if (!attempt_id || !question_id) {
        return res.status(400).json({
            message: 'attempt_id and question_id are required'
        });
    }

    db.query(
        `INSERT INTO Attempt_Answers
        (attempt_id, question_id, selected_option_id)
        VALUES (?, ?, ?)
        ON DUPLICATE KEY UPDATE
        selected_option_id = VALUES(selected_option_id)`,
        [attempt_id, question_id, selected_option_id || null],
        (err, result) => {
            if (err) {
                return res.status(500).json({
                    message: err.message
                });
            }

            res.status(200).json({
                message: 'Answer saved successfully'
            });
        }
    );
});

module.exports = router;