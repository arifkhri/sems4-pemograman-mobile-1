package com.caterlink.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.caterlink.app.data.local.entity.MenuBahanEntity
import com.caterlink.app.data.local.entity.MenuEntity

data class MenuWithBahan(
    @Embedded
    val menu: MenuEntity,
    @Relation(
        parentColumn = "id_menu",
        entityColumn = "id_menu"
    )
    val bahan: List<MenuBahanEntity>
)
