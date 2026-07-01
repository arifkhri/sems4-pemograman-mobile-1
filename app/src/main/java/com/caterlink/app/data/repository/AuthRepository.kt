package com.caterlink.app.data.repository

import android.util.Patterns
import com.caterlink.app.data.local.dao.UserDao
import com.caterlink.app.data.local.entity.UserEntity
import com.caterlink.app.data.local.session.SessionManager

class AuthRepository(
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) {

    suspend fun login(identitas: String, password: String): Result<UserEntity> {
        val user = userDao.findByIdentitas(identitas.trim())
            ?: return Result.failure(IllegalStateException("Akun tidak ditemukan"))
        if (user.password != password) {
            return Result.failure(IllegalStateException("Kata sandi salah"))
        }
        sessionManager.login(user.idUser)
        return Result.success(user)
    }

    /** Login Google (stub): membuat/menggunakan akun demo tanpa SDK nyata. */
    suspend fun loginWithGoogleStub(): Result<UserEntity> {
        val email = "demo.google@caterlink.id"
        val existing = userDao.findByEmail(email)
        val user = existing ?: run {
            val id = userDao.insert(
                UserEntity(
                    namaBisnis = "Katering Google Demo",
                    namaPemilik = "Pengguna Google",
                    email = email,
                    password = null,
                    authProvider = "google",
                    paket = "free"
                )
            )
            userDao.getById(id)!!
        }
        sessionManager.login(user.idUser)
        return Result.success(user)
    }

    suspend fun register(
        namaBisnis: String,
        email: String,
        noWa: String,
        password: String
    ): Result<UserEntity> {
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return Result.failure(IllegalArgumentException("Format email tidak valid"))
        }
        if (userDao.findByEmail(email) != null) {
            return Result.failure(IllegalStateException("Email sudah terdaftar"))
        }
        val id = userDao.insert(
            UserEntity(
                namaBisnis = namaBisnis.trim(),
                namaPemilik = "",
                email = email.trim(),
                password = password,
                noWa = noWa.trim(),
                authProvider = "email",
                paket = "free"
            )
        )
        return Result.success(userDao.getById(id)!!)
    }

    suspend fun currentUser(): UserEntity? {
        val id = sessionManager.idUser
        return if (id > 0) userDao.getById(id) else null
    }

    suspend fun updateUser(user: UserEntity) = userDao.update(user)

    suspend fun deleteAccount() {
        val id = sessionManager.idUser
        if (id > 0) userDao.deleteById(id)
        sessionManager.logout()
    }

    fun logout() = sessionManager.logout()
}
