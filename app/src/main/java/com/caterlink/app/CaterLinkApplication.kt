package com.caterlink.app

import android.app.Application
import com.caterlink.app.data.local.CaterLinkDatabase
import com.caterlink.app.data.local.session.SessionManager
import com.caterlink.app.data.repository.AuthRepository
import com.caterlink.app.data.repository.KeuanganRepository
import com.caterlink.app.data.repository.MenuRepository
import com.caterlink.app.data.repository.PesananRepository

class CaterLinkApplication : Application() {

    val database: CaterLinkDatabase by lazy { CaterLinkDatabase.create(this) }

    val sessionManager: SessionManager by lazy { SessionManager(this) }

    val authRepository: AuthRepository by lazy {
        AuthRepository(database.userDao(), sessionManager)
    }

    val pesananRepository: PesananRepository by lazy {
        PesananRepository(database.pesananDao(), database.invoiceDao(), database.menuDao())
    }

    val menuRepository: MenuRepository by lazy {
        MenuRepository(database.menuDao(), database.bahanDao())
    }

    val keuanganRepository: KeuanganRepository by lazy {
        KeuanganRepository(database.keuanganDao())
    }
}
