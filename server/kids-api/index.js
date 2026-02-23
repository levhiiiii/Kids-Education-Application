const express = require('express');
const mysql = require('mysql');
const cors = require('cors');

const app = express();
app.use(cors());
app.use(express.json());

const db = mysql.createConnection({
  host: 'localhost',
  user: 'root',
  password: 'Rahulshewale',
  database: 'kids_learning'
});

db.connect(err => {
  if (err) console.error('DB connection error:', err);
  else console.log('MySQL connected!');
});

// GET all letters
app.get('/alphabets', (req, res) => {
  db.query('SELECT * FROM alphabets', (err, results) => {
    if (err) res.status(500).send(err);
    else res.json(results);
  });
});

app.listen(3000, () => console.log('Server running on port 3000'));
