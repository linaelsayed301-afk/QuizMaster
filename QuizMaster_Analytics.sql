-- 1. Overall Statistics

SELECT
    COUNT(*) AS Total_Attempts,
    ROUND(AVG(score / total_score * 100), 2) AS Average_Score,
    ROUND(MAX(score / total_score * 100), 2) AS Highest_Score,
    ROUND(MIN(score / total_score * 100), 2) AS Lowest_Score
FROM Results R
JOIN Attempts A
    ON R.attempt_id = A.attempt_id
WHERE A.quiz_id = 1;
-- 2. Question Statistics

SELECT
    Q.question_id,
    Q.question_text,
    COUNT(AA.answer_id) AS Total_Answers,
    SUM(
        CASE
            WHEN O.is_correct = TRUE THEN 1
            ELSE 0
        END
    ) AS Correct_Answers,
    ROUND(
        SUM(
            CASE
                WHEN O.is_correct = TRUE THEN 1
                ELSE 0
            END
        ) * 100.0 / COUNT(AA.answer_id),
        2
    ) AS Correct_Rate
FROM Questions Q
JOIN Attempt_Answers AA
    ON Q.question_id = AA.question_id
JOIN Options O
    ON AA.selected_option_id = O.option_id
WHERE Q.quiz_id = 1
GROUP BY Q.question_id, Q.question_text;
-- 3. Student Score Comparison

SELECT
    U.name AS Student_Name,
    R.score AS Score,
    R.total_score AS Total_Score,
    ROUND(
        R.score / NULLIF(R.total_score, 0) * 100,
        2
    ) AS Percentage
FROM Users U
JOIN Attempts A
    ON U.user_id = A.user_id
JOIN Results R
    ON A.attempt_id = R.attempt_id
WHERE A.quiz_id = 1
ORDER BY Percentage DESC;