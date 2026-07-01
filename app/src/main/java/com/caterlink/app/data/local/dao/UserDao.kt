package com.caterlink.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.caterlink.app.data.local.entity.UserEntity

@Dao
interface UserDao {

    @Insert
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)

    @Query("SELECT * FROM users WHERE id_user = :idUser LIMIT 1")
    suspend fun getById(idUser: Long): UserEntity?

    @Query("SELECT * FROM users WHERE (email = :identitas OR no_wa = :identitas) LIMIT 1")
    suspend fun findByIdentitas(identitas: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int

    @Query("DELETE FROM users WHERE id_user = :idUser")
    suspend fun deleteById(idUser: Long)
}
