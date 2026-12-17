const express = require("express");
const mysql = require("mysql2");
const cors = require("cors");
require("dotenv").config();

const quizzesRouter = require("./routes/quizzes");
const questionsRouter = require("./routes/questions");

const app = express();

app.use(cors());
app.use(express.json());

// Request Logger
app.use((req, res, next) => {
    console.log("REQUEST RECEIVED:", req.method, req.url);
    next();
});

app.get("/", (req, res) => {
    res.send("QuizMaster Backend is running!");
});

// Database Connection
const db = mysql.createConnection({
    host: "localhost",
    user: "quizmaster_app",
    password: "Lm2026@Quiz",
    database: "quizmaster",
    port: 3306
});

db.connect((err) => {
    if (err) {
        console.log("Database connection failed:", err.message);
        return;
    }

    console.log("Connected to QuizMaster Database!");
});

// Quiz Routes
app.use("/api/quizzes", quizzesRouter(db));

// Question Routes
app.use("/api/quizzes", questionsRouter(db));

// Start Server
app.listen(3000, "0.0.0.0", () => {
    console.log("Server running on port 3000");
});