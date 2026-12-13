const { Service, Booking } = require('../models');
const { Op } = require('sequelize');

// GET /api/services  (pelanggan: hanya jasa aktif, admin: semua)
exports.getAll = async (req, res) => {
  try {
    const where = req.user.role === 'ADMIN' ? {} : { is_active: true };
    const data = await Service.findAll({ where, order: [['id_service', 'ASC']] });
    return res.json({ data });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};

// GET /api/services/:id
exports.getById = async (req, res) => {
  try {
    const service = await Service.findByPk(req.params.id);
    if (!service || (!service.is_active && req.user.role !== 'ADMIN')) {
      return res.status(404).json({ message: 'Jasa tidak ditemukan' });
    }
    return res.json({ data: service });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};

// POST /api/services  (ADMIN)
exports.create = async (req, res) => {
  try {
    const { nama_layanan, deskripsi, harga, estimasi_menit, is_active } = req.body;

    if (!nama_layanan || harga === undefined || harga === '') {
      return res.status(400).json({ message: 'nama_layanan dan harga wajib diisi' });
    }
    if (isNaN(harga) || Number(harga) < 0) {
      return res.status(400).json({ message: 'harga harus berupa angka dan tidak boleh negatif' });
    }

    const service = await Service.create({
      nama_layanan, deskripsi, harga, estimasi_menit,
      is_active: is_active === undefined ? true : is_active,
    });
    return res.status(201).json({ message: 'Jasa berhasil ditambahkan', data: service });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};

// PUT /api/services/:id  (ADMIN)
exports.update = async (req, res) => {
  try {
    const service = await Service.findByPk(req.params.id);
    if (!service) return res.status(404).json({ message: 'Jasa tidak ditemukan' });

    const { nama_layanan, deskripsi, harga, estimasi_menit, is_active } = req.body;
    if (harga !== undefined && (isNaN(harga) || Number(harga) < 0)) {
      return res.status(400).json({ message: 'harga harus berupa angka dan tidak boleh negatif' });
    }

    await service.update({
      nama_layanan: nama_layanan ?? service.nama_layanan,
      deskripsi: deskripsi ?? service.deskripsi,
      harga: harga ?? service.harga,
      estimasi_menit: estimasi_menit ?? service.estimasi_menit,
      is_active: is_active ?? service.is_active,
    });
    return res.json({ message: 'Jasa berhasil diubah', data: service });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};

// DELETE /api/services/:id  (ADMIN)
exports.remove = async (req, res) => {
  try {
    const service = await Service.findByPk(req.params.id);
    if (!service) return res.status(404).json({ message: 'Jasa tidak ditemukan' });

    const dipakai = await Booking.count({
      where: {
        id_service: service.id_service,
        status_booking: { [Op.in]: ['PENDING', 'CONFIRMED', 'IN_PROGRESS'] },
      },
    });
    if (dipakai > 0) {
      return res.status(409).json({ message: 'Jasa masih dipakai pada pesanan aktif, tidak dapat dihapus' });
    }

    await service.destroy();
    return res.json({ message: 'Jasa berhasil dihapus' });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};