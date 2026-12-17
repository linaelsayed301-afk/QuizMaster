const express = require('express');
const db = require('./database');

const router = express.Router();

// Create a new attempt
router.post('/start', (req, res) => {
    const { user_id, quiz_id } = req.body;

    if (!user_id || !quiz_id) {
        return res.status(400).json({
            message: 'user_id and quiz_id are required'
        });
    }

    db.query(
        'INSERT INTO Attempts (user_id, quiz_id) VALUES (?, ?)',
        [user_id, quiz_id],
        (err, result) => {
            if (err) {
                return res.status(500).json({
                    message: err.message
                });
            }

            res.status(201).json({
                message: 'Attempt started successfully',
                attempt_id: result.insertId
            });
        }
    );
});

module.exports = router;