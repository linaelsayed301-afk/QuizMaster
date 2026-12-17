const express = require('express');
const cors = require('cors');
require('dotenv').config();

const db = require('./database');

const authRoutes = require('./auth');
const attemptRoutes = require('./attempts');
const attemptAnswersRoutes = require('./attemptAnswers');
const resultsRoutes = require('./results');
const leaderboardRoutes = require('./leaderboard');

const app = express();

app.use(cors());
app.use(express.json());

// Home
app.get('/', (req, res) => {
    res.send('QuizMaster Backend is Running!');
});

// Database Test
app.get('/test-db', (req, res) => {
    db.query('SELECT 1', (err, result) => {
        if (err) {
            return res.status(500).json({
                message: 'Database connection failed',
                error: err.message
            });
        }

        res.json({
            message: 'Connected to QuizMaster Database!',
            result
        });
    });
});

// Authentication
app.use('/api/auth', authRoutes);

// Attempts
app.use('/api/attempts', attemptRoutes);

// Attempt Answers
app.use('/api/attempt-answers', attemptAnswersRoutes);

// Results
app.use('/api/results', resultsRoutes);

// Leaderboard
app.use('/api/leaderboard', leaderboardRoutes);

const PORT = 3000;

app.listen(PORT, () => {
    console.log(`Server running on port ${PORT}`);
});