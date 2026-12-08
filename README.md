# TernakKU — Backend (UCP 2 PAM)

RESTful API Node.js/Express + Sequelize (MySQL) dengan autentikasi JWT.

## Menjalankan
1. Jalankan MySQL di Laragon (Start All), lalu buat database kosong (misal `ternak`).
2. Salin `.env.example` menjadi `.env`, lalu sesuaikan kredensial database dan `JWT_SECRET`.
3. `npm install`
4. `npm run dev` (server di `http://localhost:3000`, cek `GET /health`)

Tabel `Accounts` dan `Hewans` dibuat otomatis oleh `sequelize.sync()`.

## Endpoint (`/api/v1`)
- `POST /auth/register`, `POST /auth/login`
- `GET /auth/profile`, `PUT /auth/profile` body `{ username }` (wajib token; PUT mengembalikan token baru)
- `GET/POST /hewan`, `GET/PUT/DELETE /hewan/:id` (wajib header `Authorization: Bearer <token>`, diverifikasi `auth.middleware.js`)
