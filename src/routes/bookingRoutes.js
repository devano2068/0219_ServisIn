const express = require('express');
const router = express.Router();
const booking = require('../controllers/bookingController');
const transaction = require('../controllers/transactionController');
const verifyToken = require('../middlewares/auth');
const role = require('../middlewares/role');
const upload = require('../middlewares/upload');

router.post('/', verifyToken, role('PELANGGAN'), booking.create);
router.get('/', verifyToken, booking.getAll);
router.get('/:id', verifyToken, booking.getById);
router.put('/:id', verifyToken, role('PELANGGAN'), booking.update);
router.patch('/:id/cancel', verifyToken, role('PELANGGAN'), booking.cancel);
router.patch('/:id/technician', verifyToken, role('ADMIN'), booking.assignTechnician);
router.post('/:id/payment', verifyToken, role('PELANGGAN'), upload('bukti'), transaction.pay);

module.exports = router;