const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { createApp } = require('./server');

test('CRUD, validasi, persistensi, dan kegagalan tulis', async () => {
    const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'modul8-test-'));
    const file = path.join(dir, 'students.json');
    let server;
    async function start() {
        server = createApp(file).listen(0, '127.0.0.1');
        await new Promise(resolve => server.once('listening', resolve));
    }
    async function stop() {
        server.closeAllConnections();
        await new Promise(resolve => server.close(resolve));
    }
    async function request(method, suffix = '', body) {
        const response = await fetch(`http://127.0.0.1:${server.address().port}/api/data${suffix}`, {
            method, headers: { 'Content-Type': 'application/json' },
            body: body === undefined ? undefined : JSON.stringify(body)
        });
        return { status: response.status, ...await response.json() };
    }
    const student = { name: 'Falah', nim: '02305101120', prodi: 'Teknik Informatika', age: 21 };
    try {
        await start();
        assert.deepEqual((await request('GET')).data, []);
        assert.equal((await request('POST', '', { ...student, name: ' ' })).status, 400);
        assert.equal((await request('POST', '', { ...student, age: 0 })).status, 400);
        assert.equal((await request('POST', '', { ...student, nim: 'abc' })).status, 400);
        const created = await request('POST', '', student);
        assert.equal(created.status, 201);
        const id = created.data[0].id;
        assert.equal(created.data[0].nim, '02305101120');
        assert.equal((await request('POST', '', student)).status, 400);
        assert.equal((await request('PUT', '/missing', student)).status, 404);
        const updated = await request('PUT', '/' + id, { ...student, name: 'Falah Updated' });
        assert.equal(updated.data[0].name, 'Falah Updated');
        await stop(); await start();
        assert.equal((await request('GET')).data[0].name, 'Falah Updated');
        // File sementara tidak dapat ditulis: data RAM dan file asli harus tetap utuh.
        fs.mkdirSync(file + '.tmp');
        assert.equal((await request('DELETE', '/' + id)).status, 500);
        assert.equal((await request('GET')).data.length, 1);
        assert.equal(JSON.parse(fs.readFileSync(file)).length, 1);
        fs.rmdirSync(file + '.tmp');
        assert.deepEqual((await request('DELETE', '/' + id)).data, []);
        assert.equal((await request('DELETE', '/' + id)).status, 404);
        await stop(); await start();
        assert.deepEqual((await request('GET')).data, []);
    } finally {
        if (server?.listening) await stop();
        fs.rmSync(dir, { recursive: true, force: true });
    }
});
