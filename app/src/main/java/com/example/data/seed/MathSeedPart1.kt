package com.example.data.seed

import com.example.data.model.ChapterContent
import com.example.data.model.ColoredBoxItem
import com.example.data.model.DEFAULT_ESSAY_RUBRIC
import com.example.data.model.EvalConfig
import com.example.data.model.LkpdBlock
import com.example.data.model.LkpdDoc
import com.example.data.model.SlideItem

internal fun mat1Content(): ChapterContent = ChapterContent(
    tp = listOf(
        "Membaca, menulis, dan menentukan nilai tempat bilangan cacah sampai 1.000.",
        "Membandingkan dan mengurutkan bilangan cacah sampai 1.000.",
        "Menjumlahkan, mengurangkan, mengalikan, dan membagi bilangan cacah sampai 100.",
    ),
    slides = listOf(
        SlideItem(
            id = "m1-s1",
            title = "Tujuan Pembelajaran",
            blocks = listOf(
                list(
                    true,
                    "Membaca, menulis, dan menentukan nilai tempat bilangan sampai 1.000",
                    "Membandingkan dan mengurutkan bilangan sampai 1.000",
                    "Menjumlahkan, mengurangkan, mengalikan, dan membagi sampai 100",
                ),
                emoji("🔢"),
            ),
        ),
        SlideItem(
            id = "m1-s2",
            title = "Pertanyaan Pemantik",
            blocks = listOf(
                text("Di kantin ada **345** bungkus kerupuk. Di warung sebelah ada **354** bungkus."),
                text("Bagaimana cara membaca 345? Mana yang lebih banyak?"),
                callout("Diskusi", "Diskusikan 1 menit dengan teman sebangku."),
                emoji("🍘"),
            ),
        ),
        SlideItem(
            id = "m1-s3",
            title = "Membaca dan Menulis Bilangan",
            blocks = listOf(
                table(
                    listOf("Angka", "Dibaca"),
                    listOf(
                        listOf("207", "dua ratus tujuh"),
                        listOf("340", "tiga ratus empat puluh"),
                        listOf("615", "enam ratus lima belas"),
                        listOf("1.000", "seribu"),
                    ),
                ),
                text("Ditulis dengan **angka**, dibaca dengan **kata**."),
            ),
        ),
        SlideItem(
            id = "m1-s4",
            title = "Nilai Tempat",
            blocks = listOf(
                text("Bilangan **482** terdiri dari tiga tempat:"),
                boxes(
                    ColoredBoxItem("4", "Ratusan = 400", "coral"),
                    ColoredBoxItem("8", "Puluhan = 80", "amber"),
                    ColoredBoxItem("2", "Satuan = 2", "mint"),
                ),
                text("10 satuan = 1 puluhan. 10 puluhan = 1 ratusan. 10 ratusan = 1 ribuan."),
            ),
        ),
        SlideItem(
            id = "m1-s5",
            title = "Bentuk Panjang",
            blocks = listOf(
                callout("Contoh", "**482 = 400 + 80 + 2**\n**706 = 700 + 0 + 6** (puluhannya kosong, ditulis 0)"),
                reveal("Aktivitas: berapa nilai angka 7 pada 374?", "Angka 7 ada di tempat puluhan, jadi nilainya **70**."),
            ),
        ),
        SlideItem(
            id = "m1-s6",
            title = "Aktivitas dengan Lidi",
            blocks = listOf(
                text("Ikat 10 lidi menjadi 1 ikat (puluhan). Ikat 10 ikat menjadi 1 bundel besar (ratusan)."),
                text("Tunjukkan bilangan **235**: berapa bundel, ikat, dan lidi lepas?"),
                reveal("Lihat jawaban", "2 bundel, 3 ikat, 5 lidi lepas."),
                emoji("🥢"),
            ),
        ),
        SlideItem(
            id = "m1-s7",
            title = "Membandingkan Bilangan",
            blocks = listOf(
                text("Bandingkan dari tempat **paling kiri**: ratusan dulu, lalu puluhan, lalu satuan."),
                text("**372 > 327** karena ratusannya sama, puluhan 7 lebih besar dari 2."),
                diagram("number_line_327_372", "Garis bilangan 300 sampai 400 — makin ke kanan, makin besar."),
            ),
        ),
        SlideItem(
            id = "m1-s8",
            title = "Mengurutkan Bilangan",
            blocks = listOf(
                text("Urutkan 215, 251, 125 dari **terkecil**:"),
                table(
                    listOf("Ratusan", "Bilangan"),
                    listOf(
                        listOf("2", "215"),
                        listOf("2", "251"),
                        listOf("1", "125"),
                    ),
                ),
                text("Yang ratusannya paling kecil lebih dulu: **125, 215, 251**. Dari terbesar: **251, 215, 125**."),
            ),
        ),
        SlideItem(
            id = "m1-s9",
            title = "Menjumlah dan Mengurang (sampai 100)",
            blocks = listOf(
                text("**48 + 27**: 8 + 7 = 15, tulis 5, simpan 1. 4 + 2 + 1 = 7. Hasil **75**."),
                text("**71 − 26**: 1 tidak cukup dikurangi 6, pinjam 1 puluhan, 11 − 6 = 5. 6 − 2 = 4. Hasil **45**."),
                pre("  48\n+ 27\n────\n  75"),
            ),
        ),
        SlideItem(
            id = "m1-s10",
            title = "Mengalikan dan Membagi (sampai 100)",
            blocks = listOf(
                diagram("dots_4x6", "4 kelompok, masing-masing 6 titik"),
                text("**4 × 6 = 24** (4 kelompok, tiap kelompok 6). Kebalikannya: **24 : 4 = 6**."),
                reveal("Aktivitas: 5 × 8 = ? lalu 40 : 5 = ?", "40, lalu 8."),
            ),
        ),
        SlideItem(
            id = "m1-s11",
            title = "Kesalahan yang Sering Terjadi",
            blocks = listOf(
                list(
                    false,
                    "\"Tiga ratus lima\" ditulis 3005. **Benar: 305.**",
                    "Membandingkan satuan lebih dulu. **Mulai dari ratusan.**",
                    "Lupa menyimpan saat menjumlah. **Tulis angka simpanan kecil di atas.**",
                ),
            ),
        ),
        SlideItem(
            id = "m1-s12",
            title = "Rangkuman",
            blocks = listOf(
                list(
                    true,
                    "Bilangan 3 angka punya ratusan, puluhan, satuan.",
                    "Nilai angka tergantung tempatnya.",
                    "Bandingkan mulai dari tempat paling kiri.",
                    "Urutkan dengan membandingkan satu per satu.",
                    "Jumlah dan kurang: mulai dari satuan, simpan atau pinjam.",
                    "Kali dan bagi saling berkebalikan.",
                ),
            ),
        ),
    ),
    lkpds = listOf(
        LkpdDoc(
            id = "asli",
            judul = "Menjelajah Bilangan dengan Lidi dan Tabel",
            tujuan = "Menentukan nilai tempat, membandingkan, mengurutkan, dan menghitung bilangan dengan benar.",
            alat = "Kertas, pensil, 30 batang lidi atau tutup botol bersih, karet gelang.",
            langkah = listOf(
                "Siapkan alat bahan. Kerjakan berpasangan.",
                "Wujudkan tiap bilangan pada tabel dengan lidi (ikat 10 lidi = 1 puluhan).",
                "Isi tabel, lalu jawab pertanyaan.",
            ),
            blok = listOf(
                LkpdBlock(
                    id = "g",
                    type = "grid",
                    head = listOf("Bilangan", "Ratusan", "Puluhan", "Satuan"),
                    rows = listOf("356", "708", "190"),
                ),
                LkpdBlock(id = "q1", type = "q", label = "Isi dengan <, >, atau =:  356 ... 365"),
                LkpdBlock(id = "q2", type = "a", label = "Urutkan dari terkecil: 356, 635, 365"),
                LkpdBlock(id = "q3", type = "a", label = "Pak Dadan punya 53 mangga, lalu membeli 29 lagi. Tulis kalimat matematika dan hasilnya."),
                LkpdBlock(id = "q4", type = "a", label = "Refleksi: bagian mana yang paling mudah bagiku? Bagian mana yang masih sulit?"),
            ),
            rubrik = listOf("Ketepatan jawaban", "Kelengkapan langkah", "Kejelasan dan kerapian"),
        ),
    ),
    eval = EvalConfig(
        kkm = 70,
        menit = 0,
        rubrik = DEFAULT_ESSAY_RUBRIC,
        soal = listOf(
            pgQ("Bilangan tiga ratus dua puluh lima ditulis ...", listOf("325", "352", "235", "3025"), 0, "Tiga ratus = 3 di ratusan, dua puluh = 2 di puluhan, lima = 5 di satuan: 325."),
            pgQ("Nilai angka 7 pada bilangan 872 adalah ...", listOf("7", "70", "700", "7000"), 1, "Angka 7 ada di tempat puluhan, nilainya 70."),
            pgQ("600 + 40 + 3 = ...", listOf("634", "643", "6043", "364"), 1, "6 ratusan, 4 puluhan, 3 satuan = 643."),
            pgQ("Tanda yang tepat: 458 ... 485", listOf(">", "=", "<", "+"), 2, "Ratusan sama, puluhan 5 lebih kecil dari 8, jadi 458 < 485."),
            pgQ("Bilangan terbesar adalah ...", listOf("609", "690", "906", "960"), 3, "Ratusan terbesar 9; puluhan 6 lebih besar dari 0, jadi 960."),
            pgQ("Urutan dari terkecil ke terbesar: 215, 251, 125, 512 adalah ...", listOf("125, 215, 251, 512", "512, 251, 215, 125", "215, 125, 251, 512", "125, 251, 215, 512"), 0, "Bandingkan ratusan lalu puluhan: 125, 215, 251, 512."),
            pgQ("36 + 47 = ...", listOf("73", "83", "93", "82"), 1, "6 + 7 = 13, tulis 3 simpan 1. 3 + 4 + 1 = 8. Hasil 83."),
            pgQ("82 − 35 = ...", listOf("57", "53", "47", "43"), 2, "12 − 5 = 7, lalu 7 − 3 = 4. Hasil 47."),
            pgQ("7 × 8 = ...", listOf("54", "56", "64", "15"), 1, "7 dikali 8 sama dengan 56."),
            pgQ("45 : 5 = ...", listOf("8", "9", "10", "40"), 1, "5 × 9 = 45, jadi 45 : 5 = 9."),
            isQ("Tulis dengan angka: lima ratus tujuh", listOf("507"), "5 ratusan, 0 puluhan, 7 satuan."),
            isQ("Nilai angka 3 pada 436 adalah ...", listOf("30"), "3 berada di puluhan."),
            isQ("90 − 58 = ...", listOf("32"), "90 − 58 = 32."),
            isQ("6 × 9 = ...", listOf("54"), "6 × 9 = 54."),
            isQ("Bilangan setelah 699 adalah ...", listOf("700"), "699 + 1 = 700."),
            urQ("Ahmad punya 48 kelereng, lalu diberi 35 kelereng oleh kakaknya. Berapa kelereng Ahmad sekarang? Tulis kalimat matematikanya.", "48 + 35 = 83. Kelereng Ahmad sekarang 83."),
            urQ("Jelaskan cara membandingkan 372 dan 327!", "Bandingkan ratusan (sama, 3), lalu puluhan: 7 lebih besar dari 2. Jadi 372 lebih besar dari 327."),
            urQ("Uraikan bilangan 584 menurut nilai tempatnya!", "584 = 500 + 80 + 4 (5 ratusan, 8 puluhan, 4 satuan)."),
            urQ("24 buku dibagi sama banyak ke 4 rak. Berapa buku di tiap rak? Tulis caranya.", "24 : 4 = 6. Tiap rak berisi 6 buku."),
            urQ("Urutkan 405, 450, 54, 504 dari terbesar dan jelaskan alasannya.", "504, 450, 405, 54. 54 hanya dua angka sehingga paling kecil; sisanya dibandingkan dari ratusan lalu puluhan."),
        ),
    ),
)

internal fun mat2Content(): ChapterContent = ChapterContent(
    tp = listOf(
        "Menuliskan kalimat matematika penjumlahan dan pengurangan bilangan cacah sampai 100.",
        "Menentukan nilai yang belum diketahui pada kalimat penjumlahan atau pengurangan sampai 100.",
    ),
    slides = listOf(
        SlideItem(
            id = "m2-s1",
            title = "Cerita Menjadi Kalimat Matematika",
            blocks = listOf(
                text("Setiap hari kita bertemu cerita tentang jumlah: membeli, menjual, memberi, dan menghabiskan. Di bab ini kamu belajar **mengubah cerita menjadi kalimat matematika** dan mencari **angka yang hilang**."),
                emoji("📖➡️➕"),
            ),
        ),
        SlideItem(
            id = "m2-s2",
            title = "Tujuan Pembelajaran",
            blocks = listOf(
                list(
                    true,
                    "Menuliskan kalimat matematika penjumlahan dan pengurangan sampai 100",
                    "Menentukan nilai yang belum diketahui pada kalimat penjumlahan atau pengurangan sampai 100",
                ),
                text("Di akhir bab, kamu bisa membuat kalimat dari cerita dan mengisi kotak yang kosong dengan benar."),
            ),
        ),
        SlideItem(
            id = "m2-s3",
            title = "Pertanyaan Pemantik",
            blocks = listOf(
                text("Bu Tini membawa pisang goreng ke pasar. Pagi hari terjual **36**, siang hari terjual **29**."),
                text("Berapa pisang goreng yang terjual? Bagaimana cara menulisnya dengan angka dan tanda?"),
                emoji("🍌"),
            ),
        ),
        SlideItem(
            id = "m2-s4",
            title = "Peta Konsep",
            blocks = listOf(
                boxes(
                    ColoredBoxItem("Kalimat matematika", colorKey = "sky"),
                    ColoredBoxItem("Penjumlahan ( + )", colorKey = "amber"),
                    ColoredBoxItem("Pengurangan ( − )", colorKey = "coral"),
                    ColoredBoxItem("Nilai belum diketahui ( □ )", colorKey = "mint"),
                ),
                text("Kalimat matematika dibuat dari cerita. Jika ada angka yang belum diketahui, kita tulis dengan kotak □."),
            ),
        ),
        SlideItem(
            id = "m2-s5",
            title = "Apa Itu Kalimat Matematika?",
            blocks = listOf(
                text("**Kalimat matematika** adalah kalimat yang ditulis dengan angka dan tanda."),
                table(
                    listOf("Tanda", "Nama", "Artinya"),
                    listOf(
                        listOf("+", "tambah", "menggabungkan"),
                        listOf("−", "kurang", "mengambil atau mengurangi"),
                        listOf("=", "sama dengan", "hasilnya sama"),
                    ),
                ),
                text("Contoh: **20 + 5 = 25**"),
            ),
        ),
        SlideItem(
            id = "m2-s6",
            title = "Cerita Penjumlahan",
            blocks = listOf(
                text("Ibu membeli **25** jeruk, lalu membeli **18** jeruk lagi. Berapa semuanya?"),
                text("Kata petunjuk: *lagi, ditambah, semua, seluruhnya*."),
                callout("Kalimat Matematika", "🍊🍊🍊 + 🍊🍊 ➜ **25 + 18 = 43**\nJadi jeruk Ibu semuanya **43**."),
            ),
        ),
        SlideItem(
            id = "m2-s7",
            title = "Cerita Pengurangan",
            blocks = listOf(
                text("Di toko kue ada **50** kue. Sebanyak **23** kue terjual. Berapa kue yang tersisa?"),
                text("Kata petunjuk: *terjual, dimakan, diberikan, tersisa*."),
                callout("Kalimat Matematika", "🧁 ➜ **50 − 23 = 27**\nJadi kue yang tersisa **27**."),
            ),
        ),
        SlideItem(
            id = "m2-s8",
            title = "Nilai yang Belum Diketahui",
            blocks = listOf(
                text("Kadang ada angka yang **hilang**. Kita tulis dengan kotak **□**."),
                text("Ayu punya beberapa kelereng. Ia diberi 15 kelereng, sekarang jumlahnya 40."),
                callout("Persamaan", "**□ + 15 = 40**"),
                text("Pertanyaannya: berapa kelereng Ayu mula-mula?"),
            ),
        ),
        SlideItem(
            id = "m2-s9",
            title = "Mencari □ pada Penjumlahan",
            blocks = listOf(
                text("Penjumlahan dan pengurangan saling berkebalikan."),
                text("**□ + 15 = 40** ➜ cari dengan **40 − 15 = 25**.\n**Periksa:** 25 + 15 = 40 ✔"),
                callout("Cara", "Untuk mencari yang hilang pada penjumlahan, **kurangkan** jumlah dengan angka yang diketahui."),
            ),
        ),
        SlideItem(
            id = "m2-s10",
            title = "Mencari □ pada Pengurangan",
            blocks = listOf(
                text("**60 − □ = 25** ➜ 60 − 25 = **35**. Periksa: 60 − 35 = 25 ✔"),
                text("**□ − 12 = 30** ➜ 30 + 12 = **42**. Periksa: 42 − 12 = 30 ✔"),
                table(
                    listOf("Bentuk", "Cara mencari □"),
                    listOf(
                        listOf("□ + a = b", "b − a"),
                        listOf("60 − □ = 25", "60 − 25"),
                        listOf("□ − a = b", "b + a"),
                    ),
                ),
            ),
        ),
        SlideItem(
            id = "m2-s11",
            title = "Contoh dalam Kehidupan Sehari-hari",
            blocks = listOf(
                list(
                    false,
                    "**Di sawah:** Pak Asep punya 80 ikan di kolam. Ikan terjual, sisanya 47. **80 − □ = 47**, jadi □ = 33.",
                    "**Di sekolah:** Ada 28 siswa di kelas, 7 siswa datang terlambat. **28 + 7 = 35**.",
                    "**Di warung:** Bu Tini menjual 36 dan 29 pisang goreng. **36 + 29 = 65**.",
                ),
            ),
        ),
        SlideItem(
            id = "m2-s12",
            title = "Contoh Soal dan Pembahasan",
            blocks = listOf(
                text("Rani punya beberapa kelereng. Ia diberi kakak 24 kelereng, jumlahnya menjadi 70. Berapa kelereng Rani mula-mula?"),
                list(
                    true,
                    "Misalkan mula-mula □. Kalimat: **□ + 24 = 70**",
                    "Cari □: 70 − 24 = **46**",
                    "Periksa: 46 + 24 = 70 ✔",
                ),
                text("Jawab: kelereng Rani mula-mula **46**."),
            ),
        ),
        SlideItem(
            id = "m2-s13",
            title = "Aktivitas Belajar: Kartu Angka",
            blocks = listOf(
                text("Bekerja berkelompok 4 orang. Buat kartu angka 10–50 dan kartu tanda + − =."),
                list(
                    true,
                    "Ambil 2 kartu angka dan satu kartu tanda.",
                    "Buat satu cerita pendek dari kalimat itu.",
                    "Tutup satu angka dengan kotak □, lalu minta kelompok lain mencarinya.",
                ),
                reveal("Contoh hasil", "Kartu 35, 20, +. Cerita: 35 buku ditambah 20 buku. 35 + 20 = 55. Tutup 20: 35 + □ = 55, □ = 20."),
            ),
        ),
        SlideItem(
            id = "m2-s14",
            title = "Latihan Pemahaman",
            blocks = listOf(
                text("Cari nilai □. Kerjakan dulu, lalu buka jawabannya."),
                reveal("1. 34 + □ = 90", "90 − 34 = **56**"),
                reveal("2. □ − 28 = 41", "41 + 28 = **69**"),
                reveal("3. 75 − □ = 39", "75 − 39 = **36**"),
            ),
        ),
        SlideItem(
            id = "m2-s15",
            title = "Rangkuman dan Refleksi",
            blocks = listOf(
                list(
                    true,
                    "Kalimat matematika memakai angka dan tanda + − =.",
                    "Kata semua dan lagi biasanya berarti tambah.",
                    "Kata terjual dan sisa biasanya berarti kurang.",
                    "Angka yang hilang ditulis □.",
                    "Cari □ dengan operasi kebalikan, lalu periksa.",
                ),
                callout("Refleksi", "Bagian apa yang paling mudah bagimu? Apa yang masih membuatmu bingung?"),
            ),
        ),
        SlideItem(
            id = "m2-s16",
            title = "Kuis Singkat",
            blocks = listOf(
                text("Jawab dalam hati, lalu cek."),
                reveal("1. 23 + □ = 50", "**27**"),
                reveal("2. 90 − □ = 65", "**25**"),
                reveal("3. □ + 45 = 100", "**55**"),
                text("Hebat! Lanjutkan ke LKPD dan Evaluasi."),
            ),
        ),
    ),
    lkpds = listOf(
        LkpdDoc(
            id = "asli",
            judul = "Cerita Menjadi Kalimat Matematika",
            tujuan = "Menulis kalimat matematika dari cerita dan menemukan angka yang belum diketahui. Ringkasan: kalimat memakai tanda + − =; angka yang hilang ditulis □ dan dicari dengan operasi kebalikan.",
            alat = "Kertas, pensil, 20 kartu angka atau tutup botol bersih.",
            langkah = listOf(
                "Baca setiap cerita dengan teliti.",
                "Tentukan operasinya (+ atau −), lalu tulis kalimat dan hasilnya.",
                "Kerjakan bagian kotak □, lalu periksa jawabanmu dengan operasi kebalikan.",
            ),
            blok = listOf(
                LkpdBlock(
                    id = "g",
                    type = "grid",
                    head = listOf("Cerita", "Operasi", "Kalimat", "Hasil"),
                    rows = listOf(
                        "Ada 34 bola, ditambah 25 bola",
                        "Ada 70 buku, dipinjam 28 buku",
                        "Ada 46 pensil, dibeli 37 pensil lagi",
                    ),
                ),
                LkpdBlock(id = "q1", type = "q", label = "Isi kotak: 36 + □ = 81"),
                LkpdBlock(id = "q2", type = "q", label = "Isi kotak: □ − 19 = 44"),
                LkpdBlock(id = "q3", type = "a", label = "Nadia punya beberapa stiker. Ibu memberi 18 stiker, jumlahnya jadi 61. Tulis kalimat dengan kotak dan temukan nilainya."),
                LkpdBlock(id = "q4", type = "a", label = "Buat satu cerita pendek dari kalimat 85 − 30 = 55."),
                LkpdBlock(id = "q5", type = "a", label = "Kesimpulan: tulis cara mencari angka yang hilang menurut kalimatmu sendiri."),
                LkpdBlock(id = "q6", type = "a", label = "Refleksi: bagian mana yang sudah kupahami dan bagian mana yang masih sulit?"),
            ),
            rubrik = listOf("Ketepatan kalimat dan hasil", "Kelengkapan langkah dan pemeriksaan", "Kejelasan cerita dan kesimpulan"),
        ),
    ),
    eval = EvalConfig(
        kkm = 70,
        menit = 0,
        rubrik = DEFAULT_ESSAY_RUBRIC,
        soal = listOf(
            pgQ("Ada 30 buku, lalu ditambah 12 buku. Kalimat matematika yang tepat adalah ...", listOf("30 − 12 = 18", "30 + 12 = 42", "12 − 30 = 18", "30 + 12 = 18"), 1, "Ditambah berarti penjumlahan: 30 + 12 = 42."),
            pgQ("Dina punya 65 permen, lalu memberikan 20 permen. Kalimat yang tepat adalah ...", listOf("65 + 20 = 85", "65 − 20 = 45", "20 − 65 = 45", "65 − 20 = 85"), 1, "Memberikan berarti berkurang: 65 − 20 = 45."),
            pgQ("Kalimat matematika yang benar adalah ...", listOf("25 + 30 = 55", "40 − 15 = 20", "18 + 18 = 32", "60 − 10 = 40"), 0, "25 + 30 = 55 benar. 40 − 15 = 25, 18 + 18 = 36, 60 − 10 = 50."),
            pgQ("Nilai □ pada □ + 22 = 50 adalah ...", listOf("18", "28", "38", "72"), 1, "50 − 22 = 28. Periksa: 28 + 22 = 50."),
            pgQ("Nilai □ pada □ − 14 = 30 adalah ...", listOf("16", "34", "44", "54"), 2, "Pada pengurangan yang □ di depan, gunakan tambah: 30 + 14 = 44."),
            pgQ("Nilai □ pada 80 − □ = 35 adalah ...", listOf("35", "45", "55", "115"), 1, "80 − 35 = 45. Periksa: 80 − 45 = 35."),
            pgQ("Toko punya 60 telur. Beberapa laku, tersisa 38. Kalimat dengan kotaknya adalah ...", listOf("60 + □ = 38", "60 − □ = 38", "□ − 38 = 60", "38 − □ = 60"), 1, "Telur berkurang karena laku, jadi 60 − □ = 38."),
            pgQ("Untuk mencari □ pada □ + 25 = 70, caranya ...", listOf("70 + 25", "70 − 25", "25 − 70", "70 × 25"), 1, "Operasi kebalikan dari tambah adalah kurang: 70 − 25."),
            pgQ("Rafi punya 45 kelereng. Setelah diberi kakak, jumlahnya 72. Kelereng dari kakak ada ...", listOf("17", "27", "37", "117"), 1, "45 + □ = 72, jadi □ = 72 − 45 = 27."),
            pgQ("Jika □ + 18 = 18 + 32, maka nilai □ adalah ...", listOf("18", "32", "50", "14"), 1, "Urutan penjumlahan boleh ditukar, jadi □ = 32."),
            isQ("Tulis kalimat matematika: 45 ditambah 30 sama dengan 75 ...", listOf("45+30=75", "30+45=75"), "45 + 30 = 75."),
            isQ("29 + □ = 71, maka □ = ...", listOf("42"), "71 − 29 = 42."),
            isQ("□ − 33 = 25, maka □ = ...", listOf("58"), "25 + 33 = 58."),
            isQ("90 − □ = 54, maka □ = ...", listOf("36"), "90 − 54 = 36."),
            isQ("67 + 25 = ...", listOf("92"), "7 + 5 = 12, tulis 2 simpan 1. 6 + 2 + 1 = 9. Hasil 92."),
            urQ("Ibu membeli 38 mangga dan 27 jeruk. Berapa buah semuanya? Tulis kalimat matematikanya.", "38 + 27 = 65. Buah Ibu semuanya 65."),
            urQ("Di aula ada 72 kursi. Sebagian dipakai, sisanya 45. Tulis kalimat dengan kotak dan temukan nilainya.", "72 − □ = 45. □ = 72 − 45 = 27. Kursi yang dipakai 27."),
            urQ("Jelaskan cara mencari nilai □ pada □ + 36 = 80 dan cara memeriksanya.", "Pakai operasi kebalikan: 80 − 36 = 44. Periksa: 44 + 36 = 80, jadi benar."),
            urQ("Nadia punya beberapa stiker. Ibu memberi 18 stiker sehingga jumlahnya 61. Berapa stiker Nadia mula-mula?", "□ + 18 = 61. □ = 61 − 18 = 43. Stiker mula-mula 43."),
            urQ("Buat satu soal cerita dari kalimat 85 − 30 = 55 dan jelaskan arti angka 55.", "Contoh: ada 85 siswa, 30 siswa pulang. 55 adalah siswa yang masih tinggal."),
        ),
    ),
)

internal fun mat3Content(): ChapterContent = ChapterContent(
    tp = listOf(
        "Mengukur panjang serta berat benda menggunakan satuan baku.",
        "Menentukan hubungan antarsatuan baku panjang dan berat.",
    ),
    slides = listOf(
        SlideItem(
            id = "m3-s1",
            title = "Mengukur Panjang dan Berat",
            blocks = listOf(
                text("Berapa panjang pensilmu? Berapa berat tas sekolahmu? Untuk menjawabnya kita perlu **mengukur** dengan satuan yang sama dan pasti, yaitu **satuan baku**."),
                emoji("📏⚖️"),
            ),
        ),
        SlideItem(
            id = "m3-s2",
            title = "Tujuan Pembelajaran",
            blocks = listOf(
                list(
                    true,
                    "Mengukur panjang dan berat benda memakai satuan baku",
                    "Menentukan hubungan antarsatuan baku panjang dan berat",
                ),
                text("Kamu akan memakai penggaris, meteran, dan timbangan, lalu mengubah satuan dengan benar."),
            ),
        ),
        SlideItem(
            id = "m3-s3",
            title = "Pertanyaan Pemantik",
            blocks = listOf(
                text("Rani mengukur meja dengan **jengkal**: 6 jengkal. Dito mengukur meja yang sama: 7 jengkal."),
                callout("Diskusi", "Mengapa hasilnya berbeda? Bagaimana agar hasil ukur semua orang sama?"),
            ),
        ),
        SlideItem(
            id = "m3-s4",
            title = "Peta Konsep",
            blocks = listOf(
                boxes(
                    ColoredBoxItem("Mengukur", colorKey = "sky"),
                    ColoredBoxItem("Panjang: cm, m, km", colorKey = "amber"),
                    ColoredBoxItem("Berat: g, kg", colorKey = "mint"),
                    ColoredBoxItem("Hubungan antarsatuan", colorKey = "coral"),
                ),
                text("Satuan baku membuat hasil ukur sama bagi semua orang."),
            ),
        ),
        SlideItem(
            id = "m3-s5",
            title = "Satuan Tidak Baku dan Baku",
            blocks = listOf(
                table(
                    listOf("", "Tidak baku", "Baku"),
                    listOf(
                        listOf("Panjang", "jengkal, hasta, langkah", "cm, m, km"),
                        listOf("Berat", "segenggam, sebakul", "g, kg"),
                        listOf("Hasil", "bisa berbeda", "sama untuk semua"),
                    ),
                ),
                text("**Satuan baku** adalah satuan ukuran yang sudah disepakati."),
            ),
        ),
        SlideItem(
            id = "m3-s6",
            title = "Mengukur Panjang dengan Penggaris (cm)",
            blocks = listOf(
                text("Letakkan angka **0** tepat di pangkal benda. Baca angka di ujung benda."),
                diagram("ruler_pencil_9cm", "Pensil di atas panjangnya **9 cm**."),
            ),
        ),
        SlideItem(
            id = "m3-s7",
            title = "Satuan Meter dan Kilometer",
            blocks = listOf(
                list(
                    false,
                    "**cm** (sentimeter): benda kecil, misalnya pensil dan buku.",
                    "**m** (meter): benda lebih panjang, misalnya tinggi pintu dan panjang kelas. Alatnya **meteran**.",
                    "**km** (kilometer): jarak jauh, misalnya rumah ke kota. Alatnya biasanya ditunjukkan pada **papan jarak** di jalan.",
                ),
            ),
        ),
        SlideItem(
            id = "m3-s8",
            title = "Hubungan Satuan Panjang",
            blocks = listOf(
                table(
                    listOf("Satuan", "Sama dengan"),
                    listOf(
                        listOf("1 cm", "10 mm (milimeter)"),
                        listOf("1 m", "100 cm"),
                        listOf("1 km", "1.000 m"),
                    ),
                ),
                text("Contoh: **3 m = 3 × 100 = 300 cm** dan **2 km = 2 × 1.000 = 2.000 m**.\nDari kecil ke besar: **dibagi**. 500 cm = 500 : 100 = **5 m**."),
            ),
        ),
        SlideItem(
            id = "m3-s9",
            title = "Mengukur Berat (g dan kg)",
            blocks = listOf(
                text("Berat diukur dengan **timbangan**."),
                list(
                    false,
                    "**g** (gram): benda ringan, misalnya apel dan buku tulis.",
                    "**kg** (kilogram): benda lebih berat, misalnya beras dan tas.",
                ),
                emoji("⚖️"),
            ),
        ),
        SlideItem(
            id = "m3-s10",
            title = "Hubungan Satuan Berat",
            blocks = listOf(
                callout("Ingat!", "**1 kg = 1.000 g**"),
                text("4 kg = 4 × 1.000 = **4.000 g**\n3.000 g = 3.000 : 1.000 = **3 kg**"),
                text("Menjumlah: 2 kg + 500 g = 2.000 g + 500 g = **2.500 g** (samakan satuannya dulu)."),
            ),
        ),
        SlideItem(
            id = "m3-s11",
            title = "Contoh dalam Kehidupan Sehari-hari",
            blocks = listOf(
                list(
                    false,
                    "**Di pasar:** Ibu membeli beras 5 kg dan gula 500 g.",
                    "**Di rumah:** Tinggi pintu sekitar 2 m, panjang pensil 15 cm.",
                    "**Di jalan:** Papan menunjukkan jarak ke kota 12 km.",
                    "**Di sekolah:** Panjang lapangan diukur dengan meteran.",
                ),
            ),
        ),
        SlideItem(
            id = "m3-s12",
            title = "Contoh Soal dan Pembahasan",
            blocks = listOf(
                text("Tali panjangnya 3 m. Dipotong 120 cm. Berapa cm sisanya?"),
                list(
                    true,
                    "Samakan satuan: 3 m = 300 cm",
                    "Kurangkan: 300 − 120 = **180**",
                ),
                text("Jawab: sisa tali **180 cm**. Periksa: 180 + 120 = 300 ✔"),
            ),
        ),
        SlideItem(
            id = "m3-s13",
            title = "Aktivitas Belajar: Ukur Benda di Kelas",
            blocks = listOf(
                text("Kelompok 4 orang. Ukur 3 benda (buku, pensil, lebar meja) dengan penggaris, lalu isi tabel di LKPD."),
                list(
                    true,
                    "Tebak panjangnya lebih dulu.",
                    "Ukur dengan penggaris.",
                    "Bandingkan tebakan dan hasil ukur.",
                ),
                reveal("Tanya diskusi", "Siapa tebakan terdekat? Mengapa mengukur lebih akurat daripada menebak?"),
            ),
        ),
        SlideItem(
            id = "m3-s14",
            title = "Latihan Pemahaman",
            blocks = listOf(
                text("Kerjakan dulu, lalu buka jawabannya."),
                reveal("1. 5 m = ... cm", "**500 cm**"),
                reveal("2. 6.000 g = ... kg", "**6 kg**"),
                reveal("3. 1 kg gula + 250 g garam = ... g", "1.000 + 250 = **1.250 g**"),
            ),
        ),
        SlideItem(
            id = "m3-s15",
            title = "Rangkuman dan Refleksi",
            blocks = listOf(
                list(
                    true,
                    "Satuan baku sama untuk semua orang.",
                    "Panjang: cm, m, km. Berat: g, kg.",
                    "1 m = 100 cm, 1 km = 1.000 m.",
                    "1 kg = 1.000 g.",
                    "Besar ke kecil dikali, kecil ke besar dibagi.",
                    "Samakan satuan sebelum menjumlah atau mengurangkan.",
                ),
                callout("Refleksi", "Benda apa di rumahmu yang ingin kamu ukur? Pakai satuan apa?"),
            ),
        ),
        SlideItem(
            id = "m3-s16",
            title = "Kuis Singkat",
            blocks = listOf(
                reveal("1. 2 km = ... m", "**2.000**"),
                reveal("2. 800 cm = ... m", "**8**"),
                reveal("3. Alat untuk mengukur berat?", "**Timbangan**"),
            ),
        ),
    ),
    lkpds = listOf(
        LkpdDoc(
            id = "asli",
            judul = "Mengukur Benda di Sekitarku",
            tujuan = "Mengukur panjang benda dengan satuan baku dan mengubah satuan panjang dan berat. Ringkasan: 1 m = 100 cm, 1 km = 1.000 m, 1 kg = 1.000 g.",
            alat = "Penggaris 30 cm, meteran jika ada, buku tulis, pensil, kertas.",
            langkah = listOf(
                "Tebak panjang tiap benda, lalu ukur dengan penggaris.",
                "Tulis hasilnya dalam cm pada tabel.",
                "Kerjakan pertanyaan perubahan satuan.",
            ),
            blok = listOf(
                LkpdBlock(
                    id = "g",
                    type = "grid",
                    head = listOf("Benda", "Tebakan (cm)", "Hasil ukur (cm)", "Selisih"),
                    rows = listOf("Panjang buku tulis", "Panjang pensil", "Lebar meja"),
                ),
                LkpdBlock(id = "q1", type = "q", label = "3 m = ... cm"),
                LkpdBlock(id = "q2", type = "q", label = "7.000 g = ... kg"),
                LkpdBlock(id = "q3", type = "a", label = "Ibu membeli 2 kg tepung dan 750 g gula. Berapa gram semuanya? Tulis langkahnya."),
                LkpdBlock(id = "q4", type = "a", label = "Mengapa kita memakai satuan baku, bukan jengkal?"),
                LkpdBlock(id = "q5", type = "a", label = "Kesimpulan: tulis hubungan satuan panjang dan berat yang kamu pelajari."),
                LkpdBlock(id = "q6", type = "a", label = "Refleksi: bagian mana yang sudah kupahami dan mana yang masih sulit?"),
            ),
            rubrik = listOf("Ketepatan pengukuran dan hitungan", "Kelengkapan tabel dan langkah", "Kejelasan penjelasan dan kesimpulan"),
        ),
    ),
    eval = EvalConfig(
        kkm = 70,
        menit = 0,
        rubrik = DEFAULT_ESSAY_RUBRIC,
        soal = listOf(
            pgQ("Satuan baku yang dapat dipakai untuk mengukur panjang meja adalah ...", listOf("jengkal", "hasta", "sentimeter", "langkah"), 2, "Sentimeter adalah satuan baku; yang lain tidak baku."),
            pgQ("Alat yang dipakai untuk mengukur berat benda adalah ...", listOf("timbangan", "penggaris", "meteran", "jam"), 0, "Berat diukur dengan timbangan."),
            pgQ("1 meter sama dengan ... sentimeter.", listOf("10", "100", "1.000", "50"), 1, "1 m = 100 cm."),
            pgQ("1 kilometer sama dengan ... meter.", listOf("100", "500", "1.000", "10.000"), 2, "1 km = 1.000 m."),
            pgQ("1 kilogram sama dengan ... gram.", listOf("10", "100", "1.000", "10.000"), 2, "1 kg = 1.000 g."),
            pgQ("Pangkal pensil di angka 2 penggaris dan ujungnya di angka 11. Panjang pensil adalah ...", listOf("11 cm", "13 cm", "9 cm", "2 cm"), 2, "Panjang = 11 − 2 = 9 cm."),
            pgQ("4 m = ... cm", listOf("40", "400", "4.000", "44"), 1, "4 × 100 = 400."),
            pgQ("3.000 g = ... kg", listOf("3", "30", "300", "30.000"), 0, "3.000 : 1.000 = 3."),
            pgQ("Hal yang paling cocok diukur dengan kilometer adalah ...", listOf("tinggi pintu", "panjang buku", "jarak rumah ke kota", "panjang pensil"), 2, "Jarak jauh memakai kilometer."),
            pgQ("Ibu membeli 2 kg gula dan 500 g garam. Berat semuanya ... g.", listOf("502", "2.500", "700", "25.000"), 1, "2 kg = 2.000 g, lalu 2.000 + 500 = 2.500."),
            isQ("5 m = ... cm", listOf("500"), "5 × 100 = 500."),
            isQ("2 km = ... m", listOf("2000"), "2 × 1.000 = 2.000."),
            isQ("6 kg = ... g", listOf("6000"), "6 × 1.000 = 6.000."),
            isQ("700 cm = ... m", listOf("7"), "700 : 100 = 7."),
            isQ("Berat sebuah apel lebih tepat memakai satuan ... (g atau kg)", listOf("g", "gram"), "Apel ringan, jadi memakai gram."),
            urQ("Jelaskan mengapa mengukur dengan jengkal bisa berbeda hasilnya dan mengapa kita perlu satuan baku.", "Jengkal tiap orang berbeda panjangnya sehingga hasil berbeda. Satuan baku sudah disepakati sehingga hasilnya sama bagi semua."),
            urQ("Tali panjangnya 3 m. Dipotong 120 cm. Berapa cm sisanya? Tulis langkahnya.", "3 m = 300 cm. 300 − 120 = 180. Sisa 180 cm."),
            urQ("Dino membeli 2 kg tepung dan 750 g gula. Berapa gram semuanya?", "2 kg = 2.000 g. 2.000 + 750 = 2.750 g."),
            urQ("Jarak rumah Ani ke sekolah 1.500 m. Berapa meter jarak Ani berjalan pergi dan pulang? Ubah ke km.", "1.500 + 1.500 = 3.000 m = 3 km."),
            urQ("Sebutkan 3 benda beserta satuan dan alat ukur yang tepat untuk mengukurnya.", "Contoh: panjang pensil (cm, penggaris); berat beras (kg, timbangan); jarak rumah ke kota (km, papan jarak)."),
        ),
    ),
)
