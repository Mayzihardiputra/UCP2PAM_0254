package com.example.ucp2.ui.navigation

/** Daftar alamat (route) setiap layar di Navigation Compose. */
object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val PROFILE = "profile"

    const val ARG_ID = "id"
    const val DETAIL = "detail/{$ARG_ID}"
    const val FORM = "form?$ARG_ID={$ARG_ID}"   // id opsional: kosong = tambah, ada = edit

    fun detail(id: Int) = "detail/$id"
    fun formAdd() = "form"
    fun formEdit(id: Int) = "form?$ARG_ID=$id"

    /** Layar yang boleh diakses tanpa login */
    val publicRoutes = setOf(SPLASH, LOGIN, REGISTER)
}
