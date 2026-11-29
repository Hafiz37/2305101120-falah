const express = require('express');
const fs = require('node:fs');
const path = require('node:path');
const { randomUUID } = require('node:crypto');

// Satu proses server untuk data praktikum kecil. Penulisan sinkron mencegah
// dua request menimpa perubahan satu sama lain; rename mengganti file secara atomik.
function createApp(dataFile = path.join(__dirname, 'data/students.json')) {
    fs.mkdirSync(path.dirname(dataFile), { recursive: true });
    let students = fs.existsSync(dataFile) ? JSON.parse(fs.readFileSync(dataFile, 'utf8')) : [];
    if (!Array.isArray(students)) throw new Error('Format penyimpanan harus berupa array JSON.');
    const app = express();
    app.use(express.json({ limit: '16kb' }));

    function save(next) {
        fs.writeFileSync(dataFile + '.tmp', JSON.stringify(next, null, 2) + '\n');
        fs.renameSync(dataFile + '.tmp', dataFile);
        students = next;
    }
    function validate(body, id) {
        if (!body || typeof body !== 'object') return 'Data wajib diisi.';
        for (const field of ['name', 'nim', 'prodi']) {
            if (typeof body[field] !== 'string' || !body[field].trim()) return 'Nama, NIM, dan program studi wajib diisi.';
        }
        if (body.name.trim().length > 100 || body.prodi.trim().length > 100) return 'Nama dan program studi maksimal 100 karakter.';
        if (!/^\d{5,20}$/.test(body.nim.trim())) return 'NIM harus berisi 5–20 digit angka.';
        if (!Number.isInteger(body.age) || body.age < 1 || body.age > 120) return 'Usia harus antara 1–120 tahun.';
        if (students.some(s => s.nim === body.nim.trim() && s.id !== id)) return 'NIM sudah terdaftar.';
        return null;
    }
    const fields = b => ({ name: b.name.trim(), nim: b.nim.trim(), prodi: b.prodi.trim(), age: b.age });
    app.get('/api/data', (req, res) => res.json({ message: 'Data berhasil dimuat.', data: students }));
    app.post('/api/data', (req, res) => {
        const error = validate(req.body);
        if (error) return res.status(400).json({ message: error });
        save([{ id: randomUUID(), ...fields(req.body) }, ...students]);
        res.status(201).json({ message: 'Mahasiswa berhasil ditambahkan.', data: students });
    });
    app.put('/api/data/:id', (req, res) => {
        if (!students.some(s => s.id === req.params.id)) return res.status(404).json({ message: 'Mahasiswa tidak ditemukan.' });
        const error = validate(req.body, req.params.id);
        if (error) return res.status(400).json({ message: error });
        save(students.map(s => s.id === req.params.id ? { id: s.id, ...fields(req.body) } : s));
        res.json({ message: 'Perubahan berhasil disimpan.', data: students });
    });
    app.delete('/api/data/:id', (req, res) => {
        if (!students.some(s => s.id === req.params.id)) return res.status(404).json({ message: 'Mahasiswa tidak ditemukan.' });
        save(students.filter(s => s.id !== req.params.id));
        res.json({ message: 'Mahasiswa berhasil dihapus.', data: students });
    });
    app.use((req, res) => res.status(404).json({ message: 'Endpoint tidak ditemukan.' }));
    app.use((error, req, res, next) => {
        const status = error.status === 400 ? 400 : error.status === 413 ? 413 : 500;
        res.status(status).json({ message: status === 400 ? 'JSON tidak valid.' : status === 413 ? 'Data terlalu besar.' : 'Data gagal disimpan. Silakan coba kembali.' });
    });
    return app;
}
if (require.main === module) {
    const port = process.env.PORT || 3000;
    createApp().listen(port, '0.0.0.0', () => console.log(`Web service berjalan pada port ${port}`));
}
module.exports = { createApp };
