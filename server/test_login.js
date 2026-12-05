const express = require('express');
const bcrypt = require('bcryptjs');
const Database = require('better-sqlite3');
const jwt = require('jsonwebtoken');
const app = express();
app.use(express.json());
const db = new Database('rudrax.db');
const JWT_SECRET = 'test';

app.post('/api/login', (req, res) => {
  const { username, password } = req.body;
  const user = db.prepare('SELECT * FROM users WHERE username = ?').get(username);
  console.log('USER:', user ? 'found' : 'NOT found');
  if (user) {
    const match = bcrypt.compareSync(password, user.password);
    console.log('MATCH:', match);
    if (match) {
      const token = jwt.sign({id:user.id}, JWT_SECRET);
      return res.json({token});
    }
  }
  res.status(401).json({error:'fail'});
});

app.listen(22533, () => console.log('READY'));