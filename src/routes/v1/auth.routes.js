const express = require('express');
const router = express.Router();
const authController = require('../../controllers/auth.controller');
const authVal = require('../../validations/auth.validation');
const validate = require('../../middlewares/validate.middleware');
const authMiddleware = require('../../middlewares/auth.middleware');

router.post('/register', authVal.register, validate, authController.register);
router.post('/login', authController.login);

// Profil user yang sedang login (wajib token JWT)
router.get('/profile', authMiddleware, authController.getProfile);
router.put('/profile', authMiddleware, authVal.updateProfile, validate, authController.updateProfile);

module.exports = router;