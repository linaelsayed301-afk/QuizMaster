const express = require('express');
const db = require('./database');

const router = express.Router();

// Get Leaderboard
router.get('/', (req, res) => {
    db.query(
        'SELECT * FROM Leaderboard ORDER BY best_percentage DESC',
        (err, results) => {
            if (err) {
                return res.status(500).json({
                    message: err.message
                });
            }

            res.json(results);
        }
    );
});

module.exports = router;