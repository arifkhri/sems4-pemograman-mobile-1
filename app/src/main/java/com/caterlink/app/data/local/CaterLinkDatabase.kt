package com.caterlink.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.caterlink.app.data.local.dao.BahanDao
import com.caterlink.app.data.local.dao.InvoiceDao
import com.caterlink.app.data.local.dao.KeuanganDao
import com.caterlink.app.data.local.dao.MenuDao
import com.caterlink.app.data.local.dao.PesananDao
import com.caterlink.app.data.local.dao.UserDao
import com.caterlink.app.data.local.entity.BahanEntity
import com.caterlink.app.data.local.entity.DetailPesananEntity
import com.caterlink.app.data.local.entity.InvoiceEntity
import com.caterlink.app.data.local.entity.MenuBahanEntity
import com.caterlink.app.data.local.entity.MenuEntity
import com.caterlink.app.data.local.entity.PelangganEntity
import com.caterlink.app.data.local.entity.PesananEntity
import com.caterlink.app.data.local.entity.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        PelangganEntity::class,
        MenuEntity::class,
        BahanEntity::class,
        MenuBahanEntity::class,
        PesananEntity::class,
        DetailPesananEntity::class,
        InvoiceEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class CaterLinkDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun menuDao(): MenuDao
    abstract fun bahanDao(): BahanDao
    abstract fun pesananDao(): PesananDao
    abstract fun keuanganDao(): KeuanganDao
    abstract fun invoiceDao(): InvoiceDao

    companion object {
        @Volatile
        private var INSTANCE: CaterLinkDatabase? = null

        fun create(context: Context): CaterLinkDatabase {
            return INSTANCE ?: synchronized(this) {
                val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    CaterLinkDatabase::class.java,
                    "caterlink.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = db
                scope.launch {
                    if (db.userDao().count() == 0) {
                        DatabaseSeeder.seed(db)
                    }
                }
                db
            }
        }
    }
}
