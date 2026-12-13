const express = require('express');
const router = express.Router();
const service = require('../controllers/serviceController');
const verifyToken = require('../middlewares/auth');
const role = require('../middlewares/role');

router.get('/', verifyToken, service.getAll);
router.get('/:id', verifyToken, service.getById);
router.post('/', verifyToken, role('ADMIN'), service.create);
router.put('/:id', verifyToken, role('ADMIN'), service.update);
router.delete('/:id', verifyToken, role('ADMIN'), service.remove);

module.exports = router;