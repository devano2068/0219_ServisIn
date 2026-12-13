const { Technician } = require('../models');

// GET /api/technicians  (ADMIN)
exports.getAll = async (req, res) => {
  try {
    const data = await Technician.findAll({ order: [['id_technician', 'ASC']] });
    return res.json({ data });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};

// POST /api/technicians  (ADMIN)
exports.create = async (req, res) => {
  try {
    const { nama_teknisi, spesialisasi, no_hp } = req.body;
    if (!nama_teknisi) return res.status(400).json({ message: 'nama_teknisi wajib diisi' });

    const teknisi = await Technician.create({ nama_teknisi, spesialisasi, no_hp });
    return res.status(201).json({ message: 'Teknisi berhasil ditambahkan', data: teknisi });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};

// PUT /api/technicians/:id  (ADMIN)
exports.update = async (req, res) => {
  try {
    const teknisi = await Technician.findByPk(req.params.id);
    if (!teknisi) return res.status(404).json({ message: 'Teknisi tidak ditemukan' });

    const { nama_teknisi, spesialisasi, no_hp, status_ketersediaan } = req.body;
    if (status_ketersediaan && !['AVAILABLE', 'ASSIGNED', 'INACTIVE'].includes(status_ketersediaan)) {
      return res.status(400).json({ message: 'status_ketersediaan harus AVAILABLE, ASSIGNED, atau INACTIVE' });
    }

    await teknisi.update({
      nama_teknisi: nama_teknisi ?? teknisi.nama_teknisi,
      spesialisasi: spesialisasi ?? teknisi.spesialisasi,
      no_hp: no_hp ?? teknisi.no_hp,
      status_ketersediaan: status_ketersediaan ?? teknisi.status_ketersediaan,
    });
    return res.json({ message: 'Data teknisi berhasil diubah', data: teknisi });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server', error: err.message });
  }
};