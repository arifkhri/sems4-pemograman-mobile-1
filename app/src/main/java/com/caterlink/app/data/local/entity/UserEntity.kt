package com.caterlink.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_user")
    val idUser: Long = 0,
    @ColumnInfo(name = "nama_bisnis")
    val namaBisnis: String,
    @ColumnInfo(name = "nama_pemilik")
    val namaPemilik: String = "",
    val email: String,
    val password: String?,
    @ColumnInfo(name = "no_wa")
    val noWa: String = "",
    @ColumnInfo(name = "auth_provider")
    val authProvider: String = "email",
    val paket: String = "free",
    @ColumnInfo(name = "wa_access_token")
    val waAccessToken: String? = null,
    @ColumnInfo(name = "wa_phone_number_id")
    val waPhoneNumberId: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
