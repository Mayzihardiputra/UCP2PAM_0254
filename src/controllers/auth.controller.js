const AuthService = require('../services/auth.service');

exports.register = async (req, res) => {
  try {
    const user = await AuthService.register(req.body);
    res.status(201).json({ message: 'Registrasi Berhasil', data: user });
  } catch (error) {
    res.status(400).json({ message: error.message });
  }
};

exports.login = async (req, res) => {
  try {
    const { email, password } = req.body;
    const result = await AuthService.login(email, password);
    res.status(200).json({ message: 'Login Berhasil', ...result });
  } catch (error) {
    res.status(401).json({ message: error.message });
  }
};

// req.user diisi oleh auth.middleware dari payload JWT ({ id, username })
exports.getProfile = async (req, res) => {
  try {
    const user = await AuthService.getProfile(req.user.id);
    res.status(200).json({ message: 'Profil berhasil diambil', data: user });
  } catch (error) {
    res.status(404).json({ message: error.message });
  }
};

exports.updateProfile = async (req, res) => {
  try {
    const result = await AuthService.updateProfile(req.user.id, req.body.username);
    res.status(200).json({ message: 'Profil berhasil diperbarui', ...result });
  } catch (error) {
    res.status(400).json({ message: error.message });
  }
};