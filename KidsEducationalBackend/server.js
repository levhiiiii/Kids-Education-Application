const express = require('express');
const mysql = require('mysql2');
const cors = require('cors');
const bodyParser = require('body-parser');
const app = express();
const PORT = 3000;
// Middleware
app.use(cors());
app.use(bodyParser.json());
app.use(bodyParser.urlencoded({ extended: true }));
// Database connection
const db = mysql.createConnection({
    host: 'localhost',
    user: 'root',
    password: 'Rahulshewale',
    database: 'kids_education_db'
});
db.connect((err) => {
    if (err) {
        console.log('Database connection failed: ' + err.message);
        return;
    }
    console.log('Connected to MySQL database');
});

// Routes
app.post('/api/save-child', (req, res) => {
    const { name } = req.body;
    const query = 'INSERT INTO children (name, created_at) VALUES (?, NOW())';
    
    db.query(query, [name], (err, result) => {
        if (err) {
            return res.status(500).json({ error: err.message });
        }
        res.json({ 
            success: true, 
            message: 'Child name saved successfully',
            childId: result.insertId 
        });
    });
});
app.get('/api/alphabets', (req, res) => {
    const query = 'SELECT * FROM alphabets ORDER BY letter';
    db.query(query, (err, results) => {
        if (err) {
            return res.status(500).json({ error: err.message });
        }
        res.json(results);
    });
});

app.post('/api/log-activity', (req, res) => {
    const { childId, activity, details } = req.body;
    const query = 'INSERT INTO activities (child_id, activity_type, details, timestamp) VALUES (?, ?, ?, NOW())';
    
    db.query(query, [childId, activity, details], (err) => {
        if (err) {
            return res.status(500).json({ error: err.message });
        }
        res.json({ success: true });
    });
});
app.listen(PORT, () => {
    console.log(`Server running on port ${PORT}`);
});