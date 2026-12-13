const { Booking, Service, Technician, Transaction, User } = require('../models');

const hariIni = () => {
  const d = new Date();
  const p = (n) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`;
};

const relasi = [
  { model: Service, attributes: ['id_service', 'nama_layanan', 'harga'] },
  { model: Technician, attributes: ['id_technician', 'nama_teknisi', 'no_hp'] },
  { model: Transaction, attributes: ['id_transaction', 'kode_transaksi', 'status_pembayaran'] },
];

// POST /api/bookings  (PELANGGAN)
exports.create = async (req, res) => {
  try {
    const { id_service, tanggal_servis, jam_servis, alamat_servis, catatan } = req.body;

    if (!id_service || !tanggal_servis || !jam_servis || !alamat_servis) {
      return res.status(400).json({ message: 'id_service, tanggal_servis, jam_servis, dan alamat_servis wajib diisi' });
    }
    if (tanggal_servis < hariIni()) {
      return res.status(400).json({ message: 'Tanggal servis tidak boleh di masa lalu' });
    }

    const service = await Service.findByPk(id_service);
    if (!service || !service.is_active) {
      return res.status(404).json({ message: 'Jasa tidak ditemukan atau tidak aktif' });
    }

    const booking = await Booking.create({
      id_user: req.user.id_user,
      id_service,
      tanggal_servis,
      jam_servis,
      alamat_servis,
      catatan,
      total_biaya: service.harga,
      status_booking: 'PENDING',
    });

    return res.status(201).json({ message: 'Pesanan berhasil dibuat', data: booking });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};

// GET /api/bookings  (pelanggan: milik sendiri, admin: semua)
exports.getAll = async (req, res) => {
  try {
    const where = req.user.role === 'ADMIN' ? {} : { id_user: req.user.id_user };
    const include = [...relasi];
    if (req.user.role === 'ADMIN') {
      include.push({ model: User, attributes: ['id_user', 'nama_lengkap', 'no_hp'] });
    }
    const data = await Booking.findAll({ where, include, order: [['id_booking', 'DESC']] });
    return res.json({ data });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};

// GET /api/bookings/:id
exports.getById = async (req, res) => {
  try {
    const booking = await Booking.findByPk(req.params.id, {
      include: [...relasi, { model: User, attributes: ['id_user', 'nama_lengkap', 'no_hp'] }],
    });
    if (!booking) return res.status(404).json({ message: 'Pesanan tidak ditemukan' });
    if (req.user.role !== 'ADMIN' && booking.id_user !== req.user.id_user) {
      return res.status(403).json({ message: 'Anda tidak berhak melihat pesanan ini' });
    }
    return res.json({ data: booking });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};

// PUT /api/bookings/:id  (PELANGGAN, ubah jadwal - hanya status PENDING)
exports.update = async (req, res) => {
  try {
    const booking = await Booking.findByPk(req.params.id);
    if (!booking) return res.status(404).json({ message: 'Pesanan tidak ditemukan' });
    if (booking.id_user !== req.user.id_user) {
      return res.status(403).json({ message: 'Anda tidak berhak mengubah pesanan ini' });
    }
    if (booking.status_booking !== 'PENDING') {
      return res.status(409).json({ message: 'Pesanan hanya dapat diubah saat berstatus PENDING' });
    }

    const { tanggal_servis, jam_servis, alamat_servis, catatan } = req.body;
    if (tanggal_servis && tanggal_servis < hariIni()) {
      return res.status(400).json({ message: 'Tanggal servis tidak boleh di masa lalu' });
    }

    await booking.update({
      tanggal_servis: tanggal_servis ?? booking.tanggal_servis,
      jam_servis: jam_servis ?? booking.jam_servis,
      alamat_servis: alamat_servis ?? booking.alamat_servis,
      catatan: catatan ?? booking.catatan,
    });
    return res.json({ message: 'Jadwal pesanan berhasil diubah', data: booking });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};

// PATCH /api/bookings/:id/cancel  (PELANGGAN, hanya status PENDING)
exports.cancel = async (req, res) => {
  try {
    const booking = await Booking.findByPk(req.params.id);
    if (!booking) return res.status(404).json({ message: 'Pesanan tidak ditemukan' });
    if (booking.id_user !== req.user.id_user) {
      return res.status(403).json({ message: 'Anda tidak berhak membatalkan pesanan ini' });
    }
    if (booking.status_booking !== 'PENDING') {
      return res.status(409).json({ message: 'Pesanan tidak dapat dibatalkan' });
    }

    await booking.update({ status_booking: 'CANCELLED' });
    return res.json({ message: 'Pesanan dibatalkan', data: booking });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};

// PATCH /api/bookings/:id/technician  (ADMIN, hanya pesanan CONFIRMED)
exports.assignTechnician = async (req, res) => {
  try {
    const { id_technician } = req.body;
    if (!id_technician) return res.status(400).json({ message: 'id_technician wajib diisi' });

    const booking = await Booking.findByPk(req.params.id);
    if (!booking) return res.status(404).json({ message: 'Pesanan tidak ditemukan' });
    if (booking.status_booking !== 'CONFIRMED') {
      return res.status(409).json({ message: 'Teknisi hanya dapat ditugaskan pada pesanan berstatus CONFIRMED' });
    }

    const teknisi = await Technician.findByPk(id_technician);
    if (!teknisi) return res.status(404).json({ message: 'Teknisi tidak ditemukan' });
    if (teknisi.status_ketersediaan !== 'AVAILABLE') {
      return res.status(409).json({ message: 'Teknisi tidak tersedia' });
    }

    await booking.update({ id_technician });
    await teknisi.update({ status_ketersediaan: 'ASSIGNED' });
    return res.json({ message: 'Teknisi berhasil ditugaskan', data: booking });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};