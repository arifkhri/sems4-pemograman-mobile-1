package com.caterlink.app.data.local

import com.caterlink.app.data.local.entity.BahanEntity
import com.caterlink.app.data.local.entity.DetailPesananEntity
import com.caterlink.app.data.local.entity.MenuBahanEntity
import com.caterlink.app.data.local.entity.MenuEntity
import com.caterlink.app.data.local.entity.PelangganEntity
import com.caterlink.app.data.local.entity.PesananEntity
import com.caterlink.app.data.local.entity.UserEntity
import com.caterlink.app.data.local.dao.PesananDao
import com.caterlink.app.util.TimeUtil
import kotlin.random.Random

/**
 * Mengisi data dummy awal sesuai mockup CaterLink sehingga aplikasi dapat
 * langsung dipakai/demo tanpa backend.
 */
object DatabaseSeeder {

    const val DEMO_EMAIL = "budi.setiawan@caterlink.id"
    const val DEMO_PASSWORD = "12345678"

    suspend fun seed(db: CaterLinkDatabase) {
        val userDao = db.userDao()
        val menuDao = db.menuDao()
        val bahanDao = db.bahanDao()
        val pesananDao = db.pesananDao()

        val idUser = userDao.insert(
            UserEntity(
                namaBisnis = "Catering Berkah Mandiri",
                namaPemilik = "Budi Setiawan",
                email = DEMO_EMAIL,
                password = DEMO_PASSWORD,
                noWa = "+6281234567890",
                authProvider = "email",
                paket = "premium",
                waPhoneNumberId = "105943281745293"
            )
        )

        bahanDao.insertAll(
            listOf(
                BahanEntity(idUser = idUser, namaBahan = "Beras", satuan = "gr", hargaSatuan = 13, stok = 50000.0),
                BahanEntity(idUser = idUser, namaBahan = "Ayam", satuan = "potong", hargaSatuan = 8000, stok = 200.0),
                BahanEntity(idUser = idUser, namaBahan = "Rempah", satuan = "gr", hargaSatuan = 50, stok = 5000.0),
                BahanEntity(idUser = idUser, namaBahan = "Santan", satuan = "ml", hargaSatuan = 20, stok = 10000.0),
                BahanEntity(idUser = idUser, namaBahan = "Sayur Segar", satuan = "gr", hargaSatuan = 25, stok = 8000.0),
                BahanEntity(idUser = idUser, namaBahan = "Madu", satuan = "ml", hargaSatuan = 60, stok = 3000.0),
                BahanEntity(idUser = idUser, namaBahan = "Gula Merah", satuan = "gr", hargaSatuan = 18, stok = 4000.0)
            )
        )

        menuDao.saveMenuWithBahan(
            MenuEntity(
                idUser = idUser,
                namaMenu = "Nasi Kuning Premium",
                deskripsi = "Nasi kuning istimewa dengan aroma rempah pilihan.",
                hargaPorsi = 45_000,
                kategori = "Paket Box"
            ),
            listOf(
                MenuBahanEntity(idMenu = 0, namaBahan = "Beras", jumlah = 150.0, satuan = "gr", hargaSatuan = 13),
                MenuBahanEntity(idMenu = 0, namaBahan = "Ayam", jumlah = 1.0, satuan = "potong", hargaSatuan = 8000),
                MenuBahanEntity(idMenu = 0, namaBahan = "Rempah", jumlah = 20.0, satuan = "gr", hargaSatuan = 50),
                MenuBahanEntity(idMenu = 0, namaBahan = "Santan", jumlah = 100.0, satuan = "ml", hargaSatuan = 20)
            )
        )

        menuDao.saveMenuWithBahan(
            MenuEntity(
                idUser = idUser,
                namaMenu = "Paket Ayam Bakar",
                deskripsi = "Ayam bakar bumbu madu dengan nasi dan lalapan.",
                hargaPorsi = 45_000,
                kategori = "Menu Utama"
            ),
            listOf(
                MenuBahanEntity(idMenu = 0, namaBahan = "Ayam", jumlah = 1.0, satuan = "potong", hargaSatuan = 8000),
                MenuBahanEntity(idMenu = 0, namaBahan = "Madu", jumlah = 15.0, satuan = "ml", hargaSatuan = 60),
                MenuBahanEntity(idMenu = 0, namaBahan = "Beras", jumlah = 150.0, satuan = "gr", hargaSatuan = 13)
            )
        )

        menuDao.saveMenuWithBahan(
            MenuEntity(
                idUser = idUser,
                namaMenu = "Es Dawet Spesial",
                deskripsi = "Minuman tradisional dengan santan dan gula merah.",
                hargaPorsi = 15_000,
                kategori = "Minuman"
            ),
            listOf(
                MenuBahanEntity(idMenu = 0, namaBahan = "Santan", jumlah = 80.0, satuan = "ml", hargaSatuan = 20),
                MenuBahanEntity(idMenu = 0, namaBahan = "Gula Merah", jumlah = 30.0, satuan = "gr", hargaSatuan = 18)
            )
        )

        val hadi = pesananDao.insertPelanggan(
            PelangganEntity(nama = "Hadi Santoso", noWa = "6281234560001", alamat = "Jl. Merdeka No. 123, Jakarta Pusat")
        )
        val siska = pesananDao.insertPelanggan(
            PelangganEntity(nama = "Siska Putri", noWa = "6281234560002", alamat = "Jl. Sudirman No. 45, Jakarta Selatan")
        )
        val budi = pesananDao.insertPelanggan(
            PelangganEntity(nama = "Budi Pratama", noWa = "6281234560003", alamat = "Jl. Gatot Subroto No. 88, Jakarta")
        )
        val sitiAminah = pesananDao.insertPelanggan(
            PelangganEntity(nama = "Siti Aminah", noWa = "6281234567890", alamat = "Jl. Merdeka No. 123, Jakarta Pusat")
        )

        seedPesanan(
            pesananDao = pesananDao,
            idUser = idUser,
            pelanggan = listOf(hadi, siska, budi, sitiAminah)
        )
    }

    private data class MenuSeed(val id: Long, val nama: String, val harga: Long)

    private suspend fun seedPesanan(
        pesananDao: PesananDao,
        idUser: Long,
        pelanggan: List<Long>
    ) {
        val random = Random(42)
        val oneDay = 24 * 60 * 60 * 1000L
        val menus = listOf(
            MenuSeed(1, "Nasi Kuning Premium", 45_000),
            MenuSeed(2, "Paket Ayam Bakar", 45_000),
            MenuSeed(3, "Es Dawet Spesial", 15_000)
        )
        val alamat = listOf(
            "Jl. Merdeka No. 123, Jakarta Pusat",
            "Jl. Sudirman No. 45, Jakarta Selatan",
            "Jl. Gatot Subroto No. 88, Jakarta"
        )
        var orderCounter = 8821

        fun nextNo() = "CL-${orderCounter--}"

        fun kirimSetelah(tanggalPesan: Long): String {
            val hari = random.nextInt(1, 4)
            return TimeUtil.formatTanggal(tanggalPesan + hari * oneDay)
        }

        fun jamAcak() = listOf("09:00 WIB", "10:00 WIB", "11:00 WIB", "12:30 WIB", "14:00 WIB").random(random)

        suspend fun insertOrder(
            idPelanggan: Long,
            noPesanan: String,
            status: String,
            statusPembayaran: String,
            metodePembayaran: String,
            menu: MenuSeed,
            porsi: Int,
            monthsAgo: Int,
            catatan: String = "",
            alamatKirim: String = alamat[pelanggan.indexOf(idPelanggan).coerceAtLeast(0) % alamat.size]
        ) {
            val tanggalPesan = TimeUtil.randomMillisInMonth(monthsAgo, random)
            val subtotal = porsi * menu.harga
            pesananDao.insertPesananLengkap(
                PesananEntity(
                    idUser = idUser,
                    idPelanggan = idPelanggan,
                    noPesanan = noPesanan,
                    status = status,
                    statusPembayaran = statusPembayaran,
                    metodePembayaran = metodePembayaran,
                    totalHarga = subtotal,
                    catatan = catatan,
                    alamatKirim = alamatKirim,
                    tanggalPesan = tanggalPesan,
                    tanggalKirim = kirimSetelah(tanggalPesan),
                    jamTiba = jamAcak()
                ),
                listOf(
                    DetailPesananEntity(
                        idPesanan = 0,
                        idMenu = menu.id,
                        namaMenu = menu.nama,
                        jumlahPorsi = porsi,
                        subtotal = subtotal
                    )
                )
            )
        }

        // Pesanan aktif — demo alur status + aksi Lunas COD
        insertOrder(
            idPelanggan = pelanggan[0],
            noPesanan = nextNo(),
            status = "empty",
            statusPembayaran = "belum_bayar",
            metodePembayaran = "Transfer BCA",
            menu = menus[0],
            porsi = 25,
            monthsAgo = 0,
            catatan = "Sambal dipisah, tanpa tauge"
        )
        insertOrder(
            idPelanggan = pelanggan[1],
            noPesanan = nextNo(),
            status = "empty",
            statusPembayaran = "belum_bayar",
            metodePembayaran = "COD",
            menu = menus[1],
            porsi = 10,
            monthsAgo = 0
        )
        insertOrder(
            idPelanggan = pelanggan[2],
            noPesanan = nextNo(),
            status = "masak",
            statusPembayaran = "lunas",
            metodePembayaran = "Transfer BCA",
            menu = menus[1],
            porsi = 15,
            monthsAgo = 0
        )

        // Pesanan selesai — tersebar 6 bulan dengan pendapatan naik bertahap
        val targetBulanan = mapOf(
            5 to 3_000_000L,
            4 to 4_000_000L,
            3 to 5_000_000L,
            2 to 6_000_000L,
            1 to 7_500_000L,
            0 to 8_000_000L
        )

        (5 downTo 0).forEach { monthsAgo ->
            val target = targetBulanan.getValue(monthsAgo)
            var terkumpul = 0L
            var attempt = 0
            while (terkumpul < target && attempt < 5) {
                val menu = menus[attempt % menus.size]
                val sisa = target - terkumpul
                val porsiMaks = (sisa / menu.harga).toInt().coerceIn(8, 60)
                if (porsiMaks < 8) break
                val porsi = random.nextInt(8, porsiMaks + 1)
                val metode = if (attempt % 3 == 0) "COD" else "Transfer BCA"
                insertOrder(
                    idPelanggan = pelanggan[attempt % pelanggan.size],
                    noPesanan = nextNo(),
                    status = "selesai",
                    statusPembayaran = "lunas",
                    metodePembayaran = metode,
                    menu = menu,
                    porsi = porsi,
                    monthsAgo = monthsAgo
                )
                terkumpul += porsi * menu.harga
                attempt++
            }
        }
    }
}
