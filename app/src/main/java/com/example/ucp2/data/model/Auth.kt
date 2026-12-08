package com.example.ucp2.data.model

// ---------- Request ----------
data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

// ---------- Response ----------
/** POST /auth/login -> { message, token, user: { id, username } } */
data class LoginResponse(
    val message: String?,
    val token: String?,
    val user: UserDto?
)

data class UserDto(
    val id: String,
    val username: String
)

/** POST /auth/register -> { message, data: { id, username, email, ... } } */
data class RegisterResponse(
    val message: String?,
    val data: AccountDto?
)

data class AccountDto(
    val id: String,
    val username: String,
    val email: String,
    val createdAt: String? = null
)

// ---------- Profile ----------
/** PUT /auth/profile body */
data class UpdateProfileRequest(
    val username: String
)

/** GET /auth/profile -> { message, data: Account } */
data class ProfileResponse(
    val message: String?,
    val data: AccountDto?
)

/** PUT /auth/profile -> { message, token (baru), data: Account } */
data class UpdateProfileResponse(
    val message: String?,
    val token: String?,
    val data: AccountDto?
)

/**
 * Bentuk error dari backend:
 * - { message: "..." }                               (error umum / JWT / service)
 * - { success: false, errors: [{ msg, path, ... }] } (error validasi express-validator)
 */
data class ErrorResponse(
    val message: String?,
    val errors: List<FieldError>?
)

data class FieldError(
    val msg: String?,
    val path: String?
)
