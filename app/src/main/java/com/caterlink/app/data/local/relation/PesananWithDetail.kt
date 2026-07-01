package com.caterlink.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.caterlink.app.data.local.entity.DetailPesananEntity
import com.caterlink.app.data.local.entity.PelangganEntity
import com.caterlink.app.data.local.entity.PesananEntity

data class PesananWithDetail(
    @Embedded
    val pesanan: PesananEntity,
    @Relation(
        parentColumn = "id_pelanggan",
        entityColumn = "id_pelanggan"
    )
    val pelanggan: PelangganEntity?,
    @Relation(
        parentColumn = "id_pesanan",
        entityColumn = "id_pesanan"
    )
    val detail: List<DetailPesananEntity>
)
