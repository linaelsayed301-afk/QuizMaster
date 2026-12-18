const express = require("express");
const mysql = require("mysql2/promise");
const cors = require("cors");
const bcrypt = require("bcryptjs");
const jwt = require("jsonwebtoken");
const multer = require("multer");
const path = require("path");
const fs = require("fs");
require("dotenv").config();

const app = express();
app.use(cors());
app.use(express.json());
app.use((req, res, next) => { console.log(req.method, req.url); next(); });

const db = mysql.createPool({
  host: process.env.DB_HOST || "localhost",
  user: process.env.DB_USER || "root",
  password: process.env.DB_PASSWORD || "",
  database: process.env.DB_NAME || "quizmaster",
  port: Number(process.env.DB_PORT || 3306),
  waitForConnections: true,
  connectionLimit: 10
});

const uploads = path.join(__dirname, "uploads");
if (!fs.existsSync(uploads)) fs.mkdirSync(uploads, { recursive: true });
app.use("/uploads", express.static(uploads));
const storage = multer.diskStorage({
  destination: (_req, _file, cb) => cb(null, uploads),
  filename: (req, file, cb) => cb(null, `profile-${req.user?.id || "user"}-${Date.now()}${path.extname(file.originalname)}`)
});
const upload = multer({
  storage, limits: { fileSize: 5 * 1024 * 1024 },
  fileFilter: (_req, file, cb) => file.mimetype.startsWith("image/") ? cb(null, true) : cb(new Error("Only image files are allowed"))
});
const imageUrl = (req, p) => p ? `${req.protocol}://${req.get("host")}${p}` : null;
const asyncRoute = fn => (req, res, next) => Promise.resolve(fn(req, res, next)).catch(next);

function auth(req, res, next) {
  const token = req.headers.authorization?.startsWith("Bearer ") ? req.headers.authorization.slice(7) : null;
  if (!token) return res.status(401).json({ message: "Access token required" });
  jwt.verify(token, process.env.JWT_SECRET || "quizmaster_dev_secret_change_me", (err, user) => {
    if (err) return res.status(403).json({ message: "Invalid or expired token" });
    req.user = user; next();
  });
}

app.get("/", (_req, res) => res.json({ message: "QuizMaster API is running" }));
app.get("/test-db", asyncRoute(async (_req, res) => {
  await db.query("SELECT 1"); res.json({ connected: true });
}));

// MEMBER 1 - AUTH
app.post("/auth/register", asyncRoute(async (req, res) => {
  const { name, email, password, gender } = req.body;
  const role = req.body.role || "Student";
  if (!name || !email || !password) return res.status(400).json({ message: "Name, email and password are required" });
  if (password.length < 8) return res.status(400).json({ message: "Password must be at least 8 characters" });
  if (gender && !["Male", "Female"].includes(gender)) return res.status(400).json({ message: "Invalid gender" });
  if (!["Student", "Instructor"].includes(role)) return res.status(400).json({ message: "Invalid role" });
  const [exists] = await db.execute("SELECT id FROM users WHERE email=?", [email]);
  if (exists.length) return res.status(409).json({ message: "Email already exists" });
  const hash = await bcrypt.hash(password, 10);
  const [r] = await db.execute("INSERT INTO users(name,email,password_hash,gender,role) VALUES(?,?,?,?,?)", [name,email,hash,gender || null,role]);
  res.status(201).json({ message: "Registration successful", userId: r.insertId, role });
}));

app.post("/auth/login", asyncRoute(async (req, res) => {
  const { email, password } = req.body;
  if (!email || !password) return res.status(400).json({ message: "Email and password are required" });
  const [rows] = await db.execute("SELECT id,name,email,password_hash,gender,profile_picture,language,role FROM users WHERE email=?", [email]);
  if (!rows.length || !(await bcrypt.compare(password, rows[0].password_hash))) return res.status(401).json({ message: "Invalid email or password" });
  const u = rows[0];
  const token = jwt.sign({ id:u.id, role:u.role }, process.env.JWT_SECRET || "quizmaster_dev_secret_change_me", { expiresIn:"7d" });
  res.json({ message:"Login successful", token, user:{ id:u.id,name:u.name,email:u.email,gender:u.gender,profile_picture:imageUrl(req,u.profile_picture),language:u.language,role:u.role } });
}));

app.get("/users/me", auth, asyncRoute(async (req,res) => {
  const [rows] = await db.execute("SELECT id,name,email,gender,profile_picture,language,role,created_at FROM users WHERE id=?", [req.user.id]);
  if (!rows.length) return res.status(404).json({ message:"User not found" });
  rows[0].profile_picture = imageUrl(req, rows[0].profile_picture); res.json({ user:rows[0] });
}));
app.put("/users/me", auth, asyncRoute(async (req,res) => {
  const {name,email,language} = req.body;
  if (!name || !email) return res.status(400).json({message:"Name and email are required"});
  if (language && !["en","ar"].includes(language)) return res.status(400).json({message:"Language must be en or ar"});
  const [other] = await db.execute("SELECT id FROM users WHERE email=? AND id<>?", [email,req.user.id]);
  if (other.length) return res.status(409).json({message:"Email already exists"});
  await db.execute("UPDATE users SET name=?,email=?,language=COALESCE(?,language) WHERE id=?", [name,email,language || null,req.user.id]);
  res.json({message:"Profile updated successfully"});
}));
app.put("/users/me/password", auth, asyncRoute(async (req,res) => {
  const {currentPassword,newPassword} = req.body;
  if (!currentPassword || !newPassword || newPassword.length<8) return res.status(400).json({message:"Current and new passwords are required; new password must be at least 8 characters"});
  const [rows] = await db.execute("SELECT password_hash FROM users WHERE id=?", [req.user.id]);
  if (!rows.length || !(await bcrypt.compare(currentPassword,rows[0].password_hash))) return res.status(400).json({message:"Current password is incorrect"});
  await db.execute("UPDATE users SET password_hash=? WHERE id=?", [await bcrypt.hash(newPassword,10),req.user.id]);
  res.json({message:"Password changed successfully"});
}));
app.post("/users/me/profile-picture", auth, upload.single("image"), asyncRoute(async (req,res) => {
  if (!req.file) return res.status(400).json({message:"Please select an image"});
  const [rows] = await db.execute("SELECT profile_picture FROM users WHERE id=?", [req.user.id]);
  if (!rows.length) return res.status(404).json({message:"User not found"});
  const p=`/uploads/${req.file.filename}`;
  await db.execute("UPDATE users SET profile_picture=? WHERE id=?", [p,req.user.id]);
  if (rows[0].profile_picture?.startsWith("/uploads/")) {
    const old=path.join(uploads,path.basename(rows[0].profile_picture)); if(fs.existsSync(old)) fs.unlinkSync(old);
  }
  res.json({message:"Profile picture uploaded successfully",profile_picture:imageUrl(req,p)});
}));

// MEMBER 1 - ADDRESSES
app.get("/addresses", auth, asyncRoute(async (req,res) => {
  const [rows]=await db.execute("SELECT id,title,address_line,is_default FROM addresses WHERE user_id=? ORDER BY is_default DESC,id DESC",[req.user.id]);
  res.json({addresses:rows});
}));
app.post("/addresses", auth, asyncRoute(async (req,res) => {
  const {title,address_line,is_default=false}=req.body;
  if(!title||!address_line) return res.status(400).json({message:"Title and address are required"});
  const c=await db.getConnection();
  try { await c.beginTransaction(); if(is_default) await c.execute("UPDATE addresses SET is_default=0 WHERE user_id=?",[req.user.id]);
    const [r]=await c.execute("INSERT INTO addresses(user_id,title,address_line,is_default) VALUES(?,?,?,?)",[req.user.id,title,address_line,!!is_default]);
    await c.commit(); res.status(201).json({message:"Address added successfully",addressId:r.insertId});
  } catch(e){await c.rollback();throw e;} finally{c.release();}
}));
app.put("/addresses/:id", auth, asyncRoute(async (req,res) => {
  const {title,address_line,is_default}=req.body;
  if(!title||!address_line||typeof is_default!=="boolean") return res.status(400).json({message:"Invalid address data"});
  const c=await db.getConnection();
  try {await c.beginTransaction(); const [f]=await c.execute("SELECT id FROM addresses WHERE id=? AND user_id=?",[req.params.id,req.user.id]);
    if(!f.length){await c.rollback();return res.status(404).json({message:"Address not found"});}
    if(is_default) await c.execute("UPDATE addresses SET is_default=0 WHERE user_id=?",[req.user.id]);
    await c.execute("UPDATE addresses SET title=?,address_line=?,is_default=? WHERE id=? AND user_id=?",[title,address_line,is_default,req.params.id,req.user.id]);
    await c.commit();res.json({message:"Address updated successfully"});
  }catch(e){await c.rollback();throw e;}finally{c.release();}
}));
app.delete("/addresses/:id", auth, asyncRoute(async(req,res)=>{
  const [r]=await db.execute("DELETE FROM addresses WHERE id=? AND user_id=?",[req.params.id,req.user.id]);
  if(!r.affectedRows)return res.status(404).json({message:"Address not found"});
  res.json({message:"Address deleted successfully"});
}));

// MEMBER 2 - QUIZZES
app.get("/api/quizzes", asyncRoute(async(_req,res)=>{
  const [rows]=await db.execute("SELECT quiz_id,title,description,duration,total_questions FROM quizzes ORDER BY quiz_id DESC");res.json(rows);
}));
app.get("/api/quizzes/:id", asyncRoute(async(req,res)=>{
  const [rows]=await db.execute("SELECT quiz_id,user_id,title,description,duration,total_questions FROM quizzes WHERE quiz_id=?",[req.params.id]);
  if(!rows.length)return res.status(404).json({message:"Quiz not found"});res.json(rows[0]);
}));
app.post("/api/quizzes", asyncRoute(async (req, res) => {
    const { title, description, duration } = req.body;
    const userId = Number(req.body.user_id || req.body.userId || 1);

    if (!title || !Number.isInteger(Number(duration)) || Number(duration) <= 0) {
        return res.status(400).json({
            message: "Title and positive duration are required"
        });
    }

    const [u] = await db.execute(
        "SELECT id FROM users WHERE id = ?",
        [userId]
    );

    if (!u.length) {
        return res.status(400).json({
            message: "User does not exist"
        });
    }

    // Create the quiz
    const [r] = await db.execute(
        `INSERT INTO quizzes
        (user_id, title, description, duration, total_questions)
        VALUES (?, ?, ?, ?, 0)`,
        [userId, title, description || null, Number(duration)]
    );

    const quizId = r.insertId;

    // Notify all students about the new quiz
    await db.execute(
        `INSERT INTO notifications (user_id, quiz_id)
         SELECT id, ? FROM users
         WHERE role = 'Student'`,
        [quizId]
    );

    res.status(201).json({
        message: "Quiz created successfully",
        quiz_id: quizId
    });
}));
app.put("/api/quizzes/:id", asyncRoute(async(req,res)=>{
  const {title,description,duration}=req.body;
  if(!title||!Number.isInteger(Number(duration))||Number(duration)<=0)return res.status(400).json({message:"Invalid quiz data"});
  const [r]=await db.execute("UPDATE quizzes SET title=?,description=?,duration=? WHERE quiz_id=?",[title,description||null,Number(duration),req.params.id]);
  if(!r.affectedRows)return res.status(404).json({message:"Quiz not found"});res.json({message:"Quiz updated successfully"});
}));
app.delete("/api/quizzes/:id", asyncRoute(async(req,res)=>{
  const [r]=await db.execute("DELETE FROM quizzes WHERE quiz_id=?",[req.params.id]);
  if(!r.affectedRows)return res.status(404).json({message:"Quiz not found"});res.json({message:"Quiz deleted successfully"});
}));

// MEMBER 2 - QUESTIONS & OPTIONS
app.get("/api/quizzes/:quizId/questions", asyncRoute(async(req,res)=>{
  const [rows]=await db.execute(`SELECT q.question_id,q.quiz_id,q.question_text,o.option_id,o.option_text,o.is_correct
    FROM questions q LEFT JOIN options o ON o.question_id=q.question_id WHERE q.quiz_id=? ORDER BY q.question_id,o.option_id`,[req.params.quizId]);
  const m=new Map(); for(const x of rows){if(!m.has(x.question_id))m.set(x.question_id,{question_id:x.question_id,quiz_id:x.quiz_id,question_text:x.question_text,options:[]});
    if(x.option_id!==null)m.get(x.question_id).options.push({option_id:x.option_id,option_text:x.option_text,is_correct:x.is_correct});}
  res.json([...m.values()]);
}));
async function writeQuestion(req,res,editing){
  const quizId=Number(req.params.quizId), qid=Number(req.params.questionId);
  const {question_text,options}=req.body;
  if(!question_text||!Array.isArray(options)||options.length<2||options.some(o=>!o.option_text)||!options.some(o=>Number(o.is_correct)===1||o.is_correct===true))
    return res.status(400).json({message:"Question text, at least two options and one correct answer are required"});
  const c=await db.getConnection();
  try{await c.beginTransaction();let id=qid;
    if(editing){const [r]=await c.execute("UPDATE questions SET question_text=? WHERE question_id=? AND quiz_id=?",[question_text,qid,quizId]);
      if(!r.affectedRows){await c.rollback();return res.status(404).json({message:"Question not found"});}
      await c.execute("DELETE FROM options WHERE question_id=?",[qid]);
    }else{const [r]=await c.execute("INSERT INTO questions(quiz_id,question_text) VALUES(?,?)",[quizId,question_text]);id=r.insertId;}
    const values=options.map(o=>[id,o.option_text,(Number(o.is_correct)===1||o.is_correct===true)?1:0]);
    await c.query("INSERT INTO options(question_id,option_text,is_correct) VALUES ?",[values]);
    await c.execute("UPDATE quizzes SET total_questions=(SELECT COUNT(*) FROM questions WHERE quiz_id=?) WHERE quiz_id=?",[quizId,quizId]);
    await c.commit();res.status(editing?200:201).json({message:editing?"Question updated successfully":"Question added successfully",question_id:id});
  }catch(e){await c.rollback();throw e;}finally{c.release();}
}
app.post("/api/quizzes/:quizId/questions",asyncRoute((req,res)=>writeQuestion(req,res,false)));
app.put("/api/quizzes/:quizId/questions/:questionId",asyncRoute((req,res)=>writeQuestion(req,res,true)));
app.delete("/api/quizzes/:quizId/questions/:questionId",asyncRoute(async(req,res)=>{
  const c=await db.getConnection();try{await c.beginTransaction();
    const [r]=await c.execute("DELETE FROM questions WHERE question_id=? AND quiz_id=?",[req.params.questionId,req.params.quizId]);
    if(!r.affectedRows){await c.rollback();return res.status(404).json({message:"Question not found"});}
    await c.execute("UPDATE quizzes SET total_questions=(SELECT COUNT(*) FROM questions WHERE quiz_id=?) WHERE quiz_id=?",[req.params.quizId,req.params.quizId]);
    await c.commit();res.json({message:"Question deleted successfully"});
  }catch(e){await c.rollback();throw e;}finally{c.release();}
}));

// MEMBERS 3/4 - SUBMISSION, SERVER GRADING, RESULTS
// POST /api/quizzes/:quizId/attempts body: { user_id, answers:[{question_id,option_id}] }
app.post("/api/quizzes/:quizId/attempts",asyncRoute(async(req,res)=>{
  const quizId=Number(req.params.quizId),userId=Number(req.body.user_id||1),answers=Array.isArray(req.body.answers)?req.body.answers:[];
  const [qz]=await db.execute("SELECT quiz_id FROM quizzes WHERE quiz_id=?",[quizId]);if(!qz.length)return res.status(404).json({message:"Quiz not found"});
  const [us]=await db.execute("SELECT id FROM users WHERE id=?",[userId]);if(!us.length)return res.status(400).json({message:"User not found"});
  const c=await db.getConnection();try{await c.beginTransaction();
    const [a]=await c.execute("INSERT INTO attempts(user_id,quiz_id,started_at,submitted_at) VALUES(?,?,NOW(),NOW())",[userId,quizId]);
    const attemptId=a.insertId,[qs]=await c.execute("SELECT question_id FROM questions WHERE quiz_id=?",[quizId]);let score=0;
    for(const ans of answers){const qid=Number(ans.question_id),oid=ans.option_id==null?null:Number(ans.option_id);
      const [validQ]=await c.execute("SELECT question_id FROM questions WHERE question_id=? AND quiz_id=?",[qid,quizId]);
      if(!validQ.length)continue;
      const [op]=oid?await c.execute("SELECT is_correct FROM options WHERE option_id=? AND question_id=?",[oid,qid]):[[]];
      const correct=!!op.length&&Number(op[0].is_correct)===1;if(correct)score++;
      await c.execute("INSERT INTO attempt_answers(attempt_id,question_id,selected_option_id,is_correct) VALUES(?,?,?,?)",[attemptId,qid,oid,correct?1:0]);
    }
    await c.execute("INSERT INTO results(attempt_id,score,total_score) VALUES(?,?,?)",[attemptId,score,qs.length]);
    await c.commit();res.status(201).json({message:"Attempt submitted and graded",attempt_id:attemptId,score,total_score:qs.length,percentage:qs.length?Number((score/qs.length*100).toFixed(2)):0});
  }catch(e){await c.rollback();throw e;}finally{c.release();}
}));
app.get("/api/results/me",auth,asyncRoute(async(req,res)=>{
  const [rows]=await db.execute(`SELECT r.result_id,r.score,r.total_score,a.attempt_id,a.quiz_id,q.title AS quiz_title,a.submitted_at
    FROM results r JOIN attempts a ON a.attempt_id=r.attempt_id JOIN quizzes q ON q.quiz_id=a.quiz_id
    WHERE a.user_id=? ORDER BY a.submitted_at DESC`,[req.user.id]);res.json(rows);
}));
app.get("/api/quizzes/:quizId/results",asyncRoute(async(req,res)=>{
  const [rows]=await db.execute(`SELECT u.id AS user_id,u.name,r.score,r.total_score,
    ROUND(r.score/NULLIF(r.total_score,0)*100,2) AS percentage,a.attempt_id,a.submitted_at
    FROM results r JOIN attempts a ON a.attempt_id=r.attempt_id JOIN users u ON u.id=a.user_id
    WHERE a.quiz_id=? ORDER BY percentage DESC`,[req.params.quizId]);res.json(rows);
}));

// MEMBER 5 - ANALYTICS (uses the actual QuizMaster schema: users.id, quizzes.title, results.score)
app.get("/analytics/summary",asyncRoute(async(_req,res)=>{
  const [r]=await db.execute(`SELECT COUNT(*) total_attempts,ROUND(AVG(score/NULLIF(total_score,0)*100),2) average_score,
    ROUND(MAX(score/NULLIF(total_score,0)*100),2) highest_score,ROUND(MIN(score/NULLIF(total_score,0)*100),2) lowest_score FROM results`);
  res.json({message:"Analytics summary retrieved successfully",data:r[0]});
}));
app.get("/analytics/students",asyncRoute(async(_req,res)=>{
  const [r]=await db.execute(`SELECT u.id student_id,u.name student_name,COUNT(a.attempt_id) total_attempts,
    ROUND(AVG(res.score/NULLIF(res.total_score,0)*100),2) average_score,MAX(res.score) highest_score,MIN(res.score) lowest_score
    FROM users u LEFT JOIN attempts a ON a.user_id=u.id LEFT JOIN results res ON res.attempt_id=a.attempt_id
    WHERE u.role='Student' GROUP BY u.id,u.name ORDER BY u.name`);res.json({message:"Student performance retrieved successfully",data:r});
}));
app.get("/analytics/quizzes",asyncRoute(async(_req,res)=>{
  const [r]=await db.execute(`SELECT q.quiz_id,q.title quiz_title,q.total_questions,COUNT(a.attempt_id) total_attempts,
    ROUND(AVG(res.score/NULLIF(res.total_score,0)*100),2) average_score,MAX(res.score) highest_score,MIN(res.score) lowest_score
    FROM quizzes q LEFT JOIN attempts a ON a.quiz_id=q.quiz_id LEFT JOIN results res ON res.attempt_id=a.attempt_id
    GROUP BY q.quiz_id,q.title,q.total_questions ORDER BY q.quiz_id`);res.json({message:"Quiz analytics retrieved successfully",data:r});
}));
app.get("/analytics/questions",asyncRoute(async(_req,res)=>{
  const [r]=await db.execute(`SELECT q.question_id,q.question_text,COUNT(aa.answer_id) total_answers,
    SUM(CASE WHEN aa.is_correct=1 THEN 1 ELSE 0 END) correct_answers,SUM(CASE WHEN aa.is_correct=0 THEN 1 ELSE 0 END) incorrect_answers,
    ROUND(100*SUM(CASE WHEN aa.is_correct=1 THEN 1 ELSE 0 END)/NULLIF(COUNT(aa.answer_id),0),2) correctness_percentage
    FROM questions q LEFT JOIN attempt_answers aa ON aa.question_id=q.question_id GROUP BY q.question_id,q.question_text`);res.json({message:"Question statistics retrieved successfully",data:r});
}));
app.get("/analytics/export",asyncRoute(async(_req,res)=>{
  const [rows]=await db.execute(`SELECT a.attempt_id,u.name student_name,q.title quiz_title,r.score,r.total_score,a.submitted_at
    FROM attempts a JOIN users u ON u.id=a.user_id JOIN quizzes q ON q.quiz_id=a.quiz_id JOIN results r ON r.attempt_id=a.attempt_id ORDER BY a.attempt_id`);
  const esc=v=>`"${String(v??"").replace(/"/g,'""')}"`;
  const csv=["Attempt ID,Student Name,Quiz Title,Score,Total Score,Submitted At",...rows.map(x=>[x.attempt_id,x.student_name,x.quiz_title,x.score,x.total_score,x.submitted_at].map(esc).join(","))].join("\r\n");
  res.setHeader("Content-Type","text/csv; charset=utf-8");res.setHeader("Content-Disposition",'attachment; filename="quizmaster_analytics.csv"');res.send("\uFEFF"+csv);
}));

app.use((err,_req,res,_next)=>{
  console.error("SERVER ERROR:",err);
  if(err instanceof multer.MulterError&&err.code==="LIMIT_FILE_SIZE")return res.status(400).json({message:"Image size must not exceed 5 MB"});
  if(err.message==="Only image files are allowed")return res.status(400).json({message:err.message});
  res.status(500).json({message:err.message||"Something went wrong"});
});
// STUDENT NOTIFICATIONS

// Get student notifications
app.get("/api/users/:userId/notifications", asyncRoute(async (req, res) => {
    const userId = Number(req.params.userId);

    const [rows] = await db.execute(
        `SELECT n.notification_id, n.quiz_id, n.is_read,
                n.created_at, q.title
         FROM notifications n
         JOIN quizzes q ON n.quiz_id = q.quiz_id
         WHERE n.user_id = ?
         ORDER BY n.created_at DESC`,
        [userId]
    );

    const unreadCount = rows.filter(item => !item.is_read).length;

    res.json({
        notifications: rows,
        unread_count: unreadCount
    });
}));

// Mark notification as read
app.put("/api/notifications/:id/read", asyncRoute(async (req, res) => {
    const [result] = await db.execute(
        "UPDATE notifications SET is_read = TRUE WHERE notification_id = ?",
        [req.params.id]
    );

    res.json({ message: "Notification marked as read" });
}));
const PORT=Number(process.env.PORT||3000);
db.getConnection().then(c=>{c.release();app.listen(PORT,"0.0.0.0",()=>console.log(`QuizMaster server running on port ${PORT}`));})
.catch(e=>{console.error("MySQL connection failed:",e.message);process.exit(1);}); 