const express = require('express');
const router = express.Router();
const technician = require('../controllers/technicianController');
const verifyToken = require('../middlewares/auth');
const role = require('../middlewares/role');

router.get('/', verifyToken, role('ADMIN'), technician.getAll);
router.post('/', verifyToken, role('ADMIN'), technician.create);
router.put('/:id', verifyToken, role('ADMIN'), technician.update);

module.exports = router;