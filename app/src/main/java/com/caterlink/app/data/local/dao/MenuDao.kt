package com.caterlink.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.caterlink.app.data.local.entity.MenuBahanEntity
import com.caterlink.app.data.local.entity.MenuEntity
import com.caterlink.app.data.local.relation.MenuWithBahan
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuDao {

    @Query("SELECT gambar_url FROM menu WHERE id_menu = :idMenu LIMIT 1")
    suspend fun getGambarUrl(idMenu: Long): String?

    @Transaction
    @Query("SELECT * FROM menu WHERE id_user = :idUser ORDER BY nama_menu ASC")
    fun observeMenu(idUser: Long): Flow<List<MenuWithBahan>>

    @Transaction
    @Query("SELECT * FROM menu WHERE id_menu = :idMenu LIMIT 1")
    suspend fun getMenuWithBahan(idMenu: Long): MenuWithBahan?

    @Query("SELECT * FROM menu WHERE id_user = :idUser ORDER BY nama_menu ASC")
    suspend fun getMenuList(idUser: Long): List<MenuEntity>

    @Insert
    suspend fun insertMenu(menu: MenuEntity): Long

    @Update
    suspend fun updateMenu(menu: MenuEntity)

    @Query("DELETE FROM menu WHERE id_menu = :idMenu")
    suspend fun deleteMenu(idMenu: Long)

    @Insert
    suspend fun insertBahan(bahan: List<MenuBahanEntity>)

    @Query("DELETE FROM menu_bahan WHERE id_menu = :idMenu")
    suspend fun deleteBahanByMenu(idMenu: Long)

    @Transaction
    suspend fun saveMenuWithBahan(menu: MenuEntity, bahan: List<MenuBahanEntity>): Long {
        val menuId = if (menu.idMenu == 0L) {
            insertMenu(menu)
        } else {
            updateMenu(menu)
            menu.idMenu
        }
        deleteBahanByMenu(menuId)
        if (bahan.isNotEmpty()) {
            insertBahan(bahan.map { it.copy(idMenuBahan = 0, idMenu = menuId) })
        }
        return menuId
    }
}
