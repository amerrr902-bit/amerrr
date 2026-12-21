package com.example.data.seed

import com.example.data.model.ChapterContent
import com.example.data.model.ColoredBoxItem
import com.example.data.model.DEFAULT_ESSAY_RUBRIC
import com.example.data.model.EvalConfig
import com.example.data.model.LkpdBlock
import com.example.data.model.LkpdDoc
import com.example.data.model.SlideItem

internal fun mat4Content(): ChapterContent = ChapterContent(
    tp = listOf(
        "Mengidentifikasi garis serta sudut pada bangun datar.",
        "Membedakan garis sejajar dan tegak lurus pada bangun datar.",
    ),
    slides = listOf(
        SlideItem(
            id = "m4-s1",
            title = "Unsur-Unsur Bangun Datar",
            blocks = listOf(
                text("Lihat jendela, papan tulis, dan bingkai foto di kelasmu. Semuanya punya **garis** dan **sudut**. Di bab ini kamu mengenal unsur-unsur bangun datar dan membedakan garis **sejajar** dan **tegak lurus**."),
                emoji("🟦🔺⚪"),
            ),
        ),
        SlideItem(
            id = "m4-s2",
            title = "Tujuan Pembelajaran",
            blocks = listOf(
                list(
                    true,
                    "Mengidentifikasi garis dan sudut pada bangun datar",
                    "Membedakan garis sejajar dan tegak lurus pada bangun datar",
                ),
                text("Kamu akan mengamati benda di sekitar dan menemukan garis serta sudutnya."),
            ),
        ),
        SlideItem(
            id = "m4-s3",
            title = "Pertanyaan Pemantik",
            blocks = listOf(
                text("Perhatikan bingkai foto di dinding. Sisi atas dan sisi bawahnya tidak pernah bertemu. Sisi atas dan sisi sampingnya bertemu di pojok."),
                callout("Diskusi", "Mengapa pojok bingkai terlihat \"rapi\"? Garis mana yang tidak pernah bertemu?"),
            ),
        ),
        SlideItem(
            id = "m4-s4",
            title = "Peta Konsep",
            blocks = listOf(
                boxes(
                    ColoredBoxItem("Bangun datar", colorKey = "sky"),
                    ColoredBoxItem("Garis: lurus dan lengkung", colorKey = "amber"),
                    ColoredBoxItem("Sudut dan titik sudut", colorKey = "mint"),
                    ColoredBoxItem("Sejajar dan tegak lurus", colorKey = "coral"),
                ),
                text("Bangun datar tersusun dari garis. Pertemuan garis membentuk sudut."),
            ),
        ),
        SlideItem(
            id = "m4-s5",
            title = "Garis Lurus dan Garis Lengkung",
            blocks = listOf(
                diagram("lines_straight_curved", "Garis lurus berwarna biru, garis lengkung berwarna merah"),
                text("**Garis lurus** tidak melengkung, contohnya sisi papan tulis. **Garis lengkung** melengkung, contohnya tepi piring."),
            ),
        ),
        SlideItem(
            id = "m4-s6",
            title = "Sisi dan Titik Sudut",
            blocks = listOf(
                diagram("shapes_quad", "Persegi, persegi panjang, segitiga, dan lingkaran"),
                table(
                    listOf("Bangun", "Sisi", "Titik sudut"),
                    listOf(
                        listOf("Persegi", "4", "4"),
                        listOf("Persegi panjang", "4", "4"),
                        listOf("Segitiga", "3", "3"),
                        listOf("Lingkaran", "0 (garis lengkung)", "0"),
                    ),
                ),
            ),
        ),
        SlideItem(
            id = "m4-s7",
            title = "Apa Itu Sudut?",
            blocks = listOf(
                text("**Sudut** terbentuk ketika dua garis bertemu di satu titik. Titik pertemuan itu disebut **titik sudut**.\nPojok buku, pojok meja, dan ujung atap rumah adalah contoh sudut."),
                diagram("angle_vertex", "Dua garis bertemu di titik sudut"),
            ),
        ),
        SlideItem(
            id = "m4-s8",
            title = "Sudut Siku-siku",
            blocks = listOf(
                text("**Sudut siku-siku** adalah sudut seperti pojok buku atau pojok kertas. Besarnya \"pas\" seperti huruf L."),
                diagram("angle_right", "Sudut siku-siku dengan tanda kotak"),
                text("**Cara memeriksa:** tempelkan pojok kertas pada sudut. Jika pas, sudutnya siku-siku. Persegi dan persegi panjang punya **4 sudut siku-siku**. Sudut yang lebih sempit dari siku-siku disebut **lancip**, dan yang lebih lebar disebut **tumpul**."),
            ),
        ),
        SlideItem(
            id = "m4-s9",
            title = "Garis Sejajar",
            blocks = listOf(
                diagram("lines_parallel", "Dua garis sejajar seperti rel kereta api"),
                text("**Garis sejajar** adalah dua garis yang selalu berjarak sama dan **tidak pernah bertemu**, walaupun diperpanjang. Contoh: rel kereta api, sisi atas dan bawah papan tulis."),
            ),
        ),
        SlideItem(
            id = "m4-s10",
            title = "Garis Tegak Lurus",
            blocks = listOf(
                text("**Garis tegak lurus** adalah dua garis yang bertemu dan membentuk **sudut siku-siku**.\nContoh: tiang bendera dengan tanah, sisi atas dan sisi samping jendela."),
                diagram("flagpole_perp", "Tiang bendera tegak lurus dengan tanah"),
            ),
        ),
        SlideItem(
            id = "m4-s11",
            title = "Sejajar atau Tegak Lurus?",
            blocks = listOf(
                table(
                    listOf("", "Sejajar", "Tegak lurus"),
                    listOf(
                        listOf("Bertemu?", "Tidak pernah", "Bertemu di satu titik"),
                        listOf("Sudut", "Tidak ada", "Siku-siku"),
                        listOf("Contoh", "rel kereta", "pojok buku"),
                    ),
                ),
                text("Pada **persegi panjang**: sisi yang berhadapan **sejajar**, sisi yang bersebelahan **tegak lurus**."),
            ),
        ),
        SlideItem(
            id = "m4-s12",
            title = "Contoh dalam Kehidupan Sehari-hari",
            blocks = listOf(
                list(
                    false,
                    "**Sawah:** pematang sawah yang lurus saling sejajar.",
                    "**Rumah:** daun pintu berbentuk persegi panjang punya 4 sudut siku-siku.",
                    "**Sekolah:** tiang bendera tegak lurus dengan lapangan.",
                    "**Dapur:** piring dan roda memiliki garis lengkung tanpa titik sudut.",
                ),
            ),
        ),
        SlideItem(
            id = "m4-s13",
            title = "Contoh Soal dan Pembahasan",
            blocks = listOf(
                text("Sebuah papan tulis berbentuk persegi panjang. Sebutkan sisi yang sejajar dan yang tegak lurus."),
                list(
                    true,
                    "Sisi atas dan sisi bawah berhadapan, jadi **sejajar**. Begitu juga dua sisi samping.",
                    "Sisi atas dan sisi samping bertemu di pojok membentuk siku-siku, jadi **tegak lurus**.",
                    "Banyak titik sudut: **4**.",
                ),
            ),
        ),
        SlideItem(
            id = "m4-s14",
            title = "Aktivitas Belajar: Lipat Kertas",
            blocks = listOf(
                text("Siapkan selembar kertas HVS."),
                list(
                    true,
                    "Lipat kertas menjadi dua, lalu buka. Garis lipatan sejajar dengan sisi kertas.",
                    "Lipat lagi ke arah lainnya. Dua lipatan bertemu membentuk sudut siku-siku.",
                    "Tempelkan pojok kertas lain untuk memeriksa sudutnya.",
                ),
                reveal("Pertanyaan diskusi", "Garis lipatan mana yang sejajar? Mana yang tegak lurus?"),
            ),
        ),
        SlideItem(
            id = "m4-s15",
            title = "Latihan Pemahaman",
            blocks = listOf(
                text("Kerjakan dulu, lalu buka jawabannya."),
                reveal("1. Berapa titik sudut segitiga?", "**3**"),
                reveal("2. Apakah lingkaran punya titik sudut?", "**Tidak**, karena tepinya garis lengkung."),
                reveal("3. Sisi berhadapan pada persegi disebut?", "**Sejajar**"),
            ),
        ),
        SlideItem(
            id = "m4-s16",
            title = "Rangkuman dan Refleksi",
            blocks = listOf(
                list(
                    true,
                    "Garis ada dua jenis: lurus dan lengkung.",
                    "Sudut terbentuk dari dua garis yang bertemu.",
                    "Persegi dan persegi panjang punya 4 sisi dan 4 sudut siku-siku.",
                    "Segitiga punya 3 sisi dan 3 titik sudut.",
                    "Garis sejajar tidak pernah bertemu.",
                    "Garis tegak lurus membentuk sudut siku-siku.",
                ),
                callout("Refleksi", "Benda apa di rumahmu yang punya garis sejajar dan tegak lurus?"),
            ),
        ),
        SlideItem(
            id = "m4-s17",
            title = "Kuis Singkat",
            blocks = listOf(
                reveal("1. Bangun yang tidak punya titik sudut?", "**Lingkaran**"),
                reveal("2. Garis yang tidak pernah bertemu?", "**Sejajar**"),
                reveal("3. Jumlah sudut siku-siku pada persegi panjang?", "**4**"),
            ),
        ),
    ),
    lkpds = listOf(
        LkpdDoc(
            id = "asli",
            judul = "Detektif Garis dan Sudut",
            tujuan = "Menemukan garis dan sudut pada bangun datar serta membedakan garis sejajar dan tegak lurus. Ringkasan: persegi dan persegi panjang punya 4 sisi dan 4 sudut siku-siku; sisi berhadapan sejajar, sisi bersebelahan tegak lurus.",
            alat = "Kertas HVS, pensil, penggaris.",
            langkah = listOf(
                "Amati benda berbentuk bangun datar di kelas: buku, papan tulis, jendela.",
                "Isi tabel tentang bangun datar yang kamu amati.",
                "Periksa sudut siku-siku dengan pojok kertas.",
            ),
            blok = listOf(
                LkpdBlock(
                    id = "g",
                    type = "grid",
                    head = listOf("Bangun", "Banyak sisi", "Banyak titik sudut", "Sudut siku-siku"),
                    rows = listOf("Persegi", "Persegi panjang", "Lingkaran"),
                ),
                LkpdBlock(id = "q1", type = "q", label = "Tulis dua benda di kelas yang punya garis sejajar."),
                LkpdBlock(id = "q2", type = "q", label = "Tulis dua benda di kelas yang punya garis tegak lurus."),
                LkpdBlock(id = "q3", type = "a", label = "Gambar sebuah persegi panjang. Tandai sisi yang sejajar dan sudut siku-sikunya, lalu jelaskan."),
                LkpdBlock(id = "q4", type = "a", label = "Bagaimana cara memeriksa sudut siku-siku memakai kertas?"),
                LkpdBlock(id = "q5", type = "a", label = "Kesimpulan: jelaskan beda garis sejajar dan garis tegak lurus."),
                LkpdBlock(id = "q6", type = "a", label = "Refleksi: bagian mana yang sudah kupahami dan mana yang masih sulit?"),
            ),
            rubrik = listOf("Ketepatan identifikasi garis dan sudut", "Kelengkapan tabel dan gambar", "Kejelasan penjelasan dan kesimpulan"),
        ),
    ),
    eval = EvalConfig(
        kkm = 70,
        menit = 0,
        rubrik = DEFAULT_ESSAY_RUBRIC,
        soal = listOf(
            pgQ("Garis yang melengkung disebut garis ...", listOf("lurus", "lengkung", "sejajar", "tegak lurus"), 1, "Garis yang tidak lurus disebut garis lengkung."),
            pgQ("Persegi memiliki ... sisi dan ... titik sudut.", listOf("3 dan 3", "4 dan 4", "4 dan 3", "5 dan 5"), 1, "Persegi memiliki 4 sisi dan 4 titik sudut."),
            pgQ("Bangun datar yang tidak memiliki titik sudut adalah ...", listOf("persegi", "segitiga", "lingkaran", "persegi panjang"), 2, "Tepi lingkaran berupa garis lengkung tanpa pojok."),
            pgQ("Dua garis yang selalu berjarak sama dan tidak pernah bertemu disebut ...", listOf("sejajar", "tegak lurus", "melengkung", "sudut"), 0, "Itu ciri garis sejajar."),
            pgQ("Dua garis yang bertemu dan membentuk sudut siku-siku disebut ...", listOf("sejajar", "tegak lurus", "lengkung", "lingkaran"), 1, "Itu ciri garis tegak lurus."),
            pgQ("Contoh garis sejajar adalah ...", listOf("sisi atas dan sisi bawah papan tulis", "sisi atas dan sisi samping papan tulis", "roda sepeda", "puncak atap"), 0, "Sisi berhadapan papan tulis tidak pernah bertemu."),
            pgQ("Sisi yang bersebelahan pada persegi panjang membentuk ...", listOf("garis sejajar", "sudut siku-siku", "garis lengkung", "lingkaran"), 1, "Sisi bersebelahan bertemu siku-siku."),
            pgQ("Segitiga memiliki ... titik sudut.", listOf("2", "3", "4", "5"), 1, "Segitiga punya 3 sisi dan 3 titik sudut."),
            pgQ("Pasangan sisi persegi panjang yang sejajar adalah sisi ...", listOf("bersebelahan", "berhadapan", "dekat pojok", "tidak ada"), 1, "Sisi berhadapan saling sejajar."),
            pgQ("Bangun dengan 4 sisi sama panjang dan 4 sudut siku-siku adalah ...", listOf("segitiga", "persegi", "lingkaran", "persegi panjang"), 1, "Hanya persegi yang keempat sisinya sama panjang dan keempat sudutnya siku-siku."),
            isQ("Banyak titik sudut persegi panjang adalah ...", listOf("4"), "Persegi panjang punya 4 titik sudut."),
            isQ("Bangun datar yang bersisi 3 adalah ...", listOf("segitiga"), "Tiga sisi: segitiga."),
            isQ("Garis yang bertemu membentuk sudut siku-siku disebut garis ...", listOf("tegaklurus"), "Garis tegak lurus."),
            isQ("Sisi berhadapan pada persegi disebut ...", listOf("sejajar"), "Sisi berhadapan sejajar."),
            isQ("Banyak sudut siku-siku pada persegi adalah ...", listOf("4"), "Persegi punya 4 sudut siku-siku."),
            urQ("Jelaskan beda garis lurus dan garis lengkung. Beri satu contoh benda untuk masing-masing.", "Garis lurus tidak melengkung (sisi papan tulis). Garis lengkung melengkung (tepi piring)."),
            urQ("Apa yang dimaksud garis sejajar? Sebutkan dua contoh benda.", "Dua garis yang selalu berjarak sama dan tidak pernah bertemu. Contoh: rel kereta api, sisi atas dan bawah papan tulis."),
            urQ("Pada persegi panjang, jelaskan pasangan sisi yang sejajar dan yang tegak lurus.", "Sisi berhadapan sejajar. Sisi bersebelahan tegak lurus karena bertemu membentuk sudut siku-siku."),
            urQ("Bagaimana cara memeriksa sudut siku-siku memakai kertas?", "Tempelkan pojok kertas pada sudut. Jika pas dan tidak ada celah, sudut itu siku-siku."),
            urQ("Bandingkan persegi dan segitiga dari banyak sisi, titik sudut, dan sudut siku-siku.", "Persegi: 4 sisi, 4 titik sudut, 4 sudut siku-siku. Segitiga: 3 sisi, 3 titik sudut; sudut siku-sikunya tidak selalu ada."),
        ),
    ),
)

internal fun mat5Content(): ChapterContent = ChapterContent(
    tp = listOf(
        "Mengurutkan dan membandingkan data serta menentukan data paling banyak dan sedikit.",
        "Menyajikan dan menafsirkan data dalam bentuk tabel.",
    ),
    slides = listOf(
        SlideItem(
            id = "m5-s1",
            title = "Penyajian Data dalam Tabel",
            blocks = listOf(
                text("Buah apa yang paling disukai teman-temanmu? Hari apa warung paling ramai? Untuk menjawabnya kita perlu **mengumpulkan data** lalu menyajikannya dalam **tabel** agar mudah dibaca."),
                emoji("📊"),
            ),
        ),
        SlideItem(
            id = "m5-s2",
            title = "Tujuan Pembelajaran",
            blocks = listOf(
                list(
                    true,
                    "Mengurutkan dan membandingkan data, serta menentukan data paling banyak dan paling sedikit",
                    "Menyajikan dan menafsirkan data dalam bentuk tabel",
                ),
                text("Kamu akan membuat tabel dari pengamatan dan menarik kesimpulan darinya."),
            ),
        ),
        SlideItem(
            id = "m5-s3",
            title = "Pertanyaan Pemantik",
            blocks = listOf(
                text("Bu Guru ingin membeli buah untuk 30 siswa. Setiap siswa menyebut satu buah kesukaannya."),
                callout("Diskusi", "Bagaimana Bu Guru mencatatnya agar tidak lupa? Bagaimana agar mudah mengetahui buah yang paling banyak dipilih?"),
            ),
        ),
        SlideItem(
            id = "m5-s4",
            title = "Peta Konsep",
            blocks = listOf(
                boxes(
                    ColoredBoxItem("Data", colorKey = "sky"),
                    ColoredBoxItem("Mengumpulkan (turus)", colorKey = "amber"),
                    ColoredBoxItem("Menyajikan (tabel)", colorKey = "mint"),
                    ColoredBoxItem("Membaca dan membandingkan", colorKey = "coral"),
                ),
                text("Data dikumpulkan, disajikan dalam tabel, lalu dibaca untuk mendapat kesimpulan."),
            ),
        ),
        SlideItem(
            id = "m5-s5",
            title = "Apa Itu Data?",
            blocks = listOf(
                text("**Data** adalah keterangan yang dikumpulkan, bisa berupa angka atau kata."),
                table(
                    listOf("Pertanyaan", "Data yang didapat"),
                    listOf(
                        listOf("Buah kesukaan?", "mangga, jeruk, pisang"),
                        listOf("Berapa siswa tiap kelas?", "28, 30, 31"),
                        listOf("Hewan peliharaan?", "kucing, ayam, ikan"),
                    ),
                ),
                text("Data membantu kita mengambil keputusan."),
            ),
        ),
        SlideItem(
            id = "m5-s6",
            title = "Mengumpulkan Data dengan Turus",
            blocks = listOf(
                text("**Turus** adalah garis kecil untuk mencatat data satu per satu."),
                diagram("tally_5", "Empat garis tegak dan satu garis miring sama dengan **5**."),
                text("Tiap bertemu satu data, tambah satu garis."),
            ),
        ),
        SlideItem(
            id = "m5-s7",
            title = "Menyajikan Data dalam Tabel",
            blocks = listOf(
                text("Hasil catatan buah kesukaan 30 siswa:"),
                table(
                    listOf("Buah", "Banyak siswa"),
                    listOf(
                        listOf("Jeruk", "8"),
                        listOf("Mangga", "12"),
                        listOf("Pisang", "6"),
                        listOf("Apel", "4"),
                        listOf("Jumlah", "30"),
                    ),
                ),
                text("Tabel punya **judul**, **kolom**, dan **baris**. Selalu cek apakah jumlahnya sesuai."),
            ),
        ),
        SlideItem(
            id = "m5-s8",
            title = "Membaca Tabel: Terbanyak dan Tersedikit",
            blocks = listOf(
                diagram("bar_chart_buah", "**Terbanyak:** mangga (12). **Tersedikit:** apel (4). Batang tertinggi = data terbanyak."),
            ),
        ),
        SlideItem(
            id = "m5-s9",
            title = "Membandingkan Data",
            blocks = listOf(
                list(
                    false,
                    "Mangga **lebih banyak** dari pisang: 12 − 6 = **6** siswa.",
                    "Apel **lebih sedikit** dari jeruk: 8 − 4 = **4** siswa.",
                    "Selisih terbanyak dan tersedikit: 12 − 4 = **8**.",
                    "Jumlah semua: 8 + 12 + 6 + 4 = **30**.",
                ),
                text("Selisih dicari dengan **mengurangkan** dua data."),
            ),
        ),
        SlideItem(
            id = "m5-s10",
            title = "Mengurutkan Data",
            blocks = listOf(
                text("Urutkan dari terbanyak ke tersedikit:"),
                table(
                    listOf("Urutan", "Buah", "Siswa"),
                    listOf(
                        listOf("1", "Mangga", "12"),
                        listOf("2", "Jeruk", "8"),
                        listOf("3", "Pisang", "6"),
                        listOf("4", "Apel", "4"),
                    ),
                ),
                text("Dari tersedikit ke terbanyak: 4, 6, 8, 12."),
            ),
        ),
        SlideItem(
            id = "m5-s11",
            title = "Menafsirkan Data",
            blocks = listOf(
                text("**Menafsirkan** berarti menjelaskan arti data."),
                list(
                    false,
                    "Mangga paling disukai, jadi Bu Guru sebaiknya membeli mangga paling banyak.",
                    "Apel paling sedikit dipilih, jadi cukup membeli sedikit.",
                    "Jumlah 30 sesuai dengan banyak siswa, jadi catatan sudah lengkap.",
                ),
                callout("Tanyakan", "Apa yang terbanyak? Apa yang tersedikit? Apa kesimpulannya?"),
            ),
        ),
        SlideItem(
            id = "m5-s12",
            title = "Contoh dalam Kehidupan Sehari-hari",
            blocks = listOf(
                text("Pisang goreng Bu Tini yang terjual dalam seminggu:"),
                table(
                    listOf("Hari", "Sen", "Sel", "Rab", "Kam", "Jum"),
                    listOf(listOf("Terjual", "20", "25", "18", "30", "22")),
                ),
                text("Terbanyak: **Kamis (30)**. Tersedikit: **Rabu (18)**. Jumlah: 20 + 25 + 18 + 30 + 22 = **115**."),
            ),
        ),
        SlideItem(
            id = "m5-s13",
            title = "Contoh Soal dan Pembahasan",
            blocks = listOf(
                text("Peserta ekstrakurikuler: Pramuka 15, Menari 9, Futsal 12, Menggambar 6."),
                list(
                    true,
                    "Jumlah peserta: 15 + 9 + 12 + 6 = **42**",
                    "Paling banyak: **Pramuka**",
                    "Selisih Pramuka dan Menggambar: 15 − 6 = **9**",
                ),
            ),
        ),
        SlideItem(
            id = "m5-s14",
            title = "Aktivitas Belajar: Survei Kelas",
            blocks = listOf(
                text("Kelompok 4 orang. Pilih satu pertanyaan: hewan kesukaan, warna kesukaan, atau cara berangkat sekolah."),
                list(
                    true,
                    "Tanya semua teman satu kelompok dan catat dengan turus.",
                    "Pindahkan hasilnya ke tabel di LKPD.",
                    "Tentukan data terbanyak, tersedikit, dan selisihnya.",
                ),
                reveal("Pertanyaan diskusi", "Mengapa data lebih mudah dibaca dalam tabel daripada daftar nama?"),
            ),
        ),
        SlideItem(
            id = "m5-s15",
            title = "Latihan Pemahaman",
            blocks = listOf(
                text("Data stiker: Raka 14, Sinta 9, Dina 6."),
                reveal("1. Siapa yang paling banyak?", "**Raka (14)**"),
                reveal("2. Selisih Raka dan Dina?", "14 − 6 = **8**"),
                reveal("3. Jumlah stiker mereka?", "14 + 9 + 6 = **29**"),
            ),
        ),
        SlideItem(
            id = "m5-s16",
            title = "Rangkuman dan Refleksi",
            blocks = listOf(
                list(
                    true,
                    "Data adalah keterangan yang dikumpulkan.",
                    "Turus dipakai untuk mencatat data satu per satu.",
                    "Tabel memuat judul, baris, dan kolom.",
                    "Data terbanyak = angka terbesar, tersedikit = angka terkecil.",
                    "Selisih dicari dengan pengurangan.",
                    "Menafsirkan berarti menjelaskan arti data.",
                ),
                callout("Refleksi", "Data apa di sekolahmu yang ingin kamu catat dalam tabel?"),
            ),
        ),
        SlideItem(
            id = "m5-s17",
            title = "Kuis Singkat",
            blocks = listOf(
                text("Data: 7, 15, 11, 4."),
                reveal("1. Data terbanyak?", "**15**"),
                reveal("2. Data tersedikit?", "**4**"),
                reveal("3. Jumlah semua?", "7 + 15 + 11 + 4 = **37**"),
            ),
        ),
    ),
    lkpds = listOf(
        LkpdDoc(
            id = "asli",
            judul = "Survei Kecil di Kelasku",
            tujuan = "Mengumpulkan, menyajikan dalam tabel, dan menafsirkan data. Ringkasan: catat dengan turus, pindahkan ke tabel, cari data terbanyak, tersedikit, dan selisih.",
            alat = "Kertas, pensil, penggaris.",
            langkah = listOf(
                "Pilih satu pertanyaan survei bersama kelompok.",
                "Catat jawaban teman dengan turus, lalu hitung jumlahnya.",
                "Isi tabel dan jawab pertanyaan.",
            ),
            blok = listOf(
                LkpdBlock(id = "q0", type = "q", label = "Pertanyaan survei kelompokku:"),
                LkpdBlock(
                    id = "g",
                    type = "grid",
                    head = listOf("Pilihan", "Turus", "Jumlah", "Urutan"),
                    rows = listOf("Pilihan 1", "Pilihan 2", "Pilihan 3"),
                ),
                LkpdBlock(id = "q1", type = "q", label = "Data terbanyak adalah ... dengan jumlah ..."),
                LkpdBlock(id = "q2", type = "q", label = "Data tersedikit adalah ... dengan jumlah ..."),
                LkpdBlock(id = "q3", type = "a", label = "Hitung selisih data terbanyak dan tersedikit. Tulis langkahnya."),
                LkpdBlock(id = "q4", type = "a", label = "Tulis dua kesimpulan dari tabelmu."),
                LkpdBlock(id = "q5", type = "a", label = "Kesimpulan: mengapa tabel membantu kita membaca data?"),
                LkpdBlock(id = "q6", type = "a", label = "Refleksi: bagian mana yang sudah kupahami dan mana yang masih sulit?"),
            ),
            rubrik = listOf("Ketepatan tabel dan hitungan", "Kelengkapan data dan langkah", "Kejelasan kesimpulan"),
        ),
    ),
    eval = EvalConfig(
        kkm = 70,
        menit = 0,
        rubrik = DEFAULT_ESSAY_RUBRIC,
        soal = listOf(
            pgQ("Banyak siswa yang membawa bekal: Senin 12, Selasa 18, Rabu 9, Kamis 15. Hari dengan bekal paling banyak adalah ...", listOf("Senin", "Selasa", "Rabu", "Kamis"), 1, "Angka terbesar adalah 18, yaitu Selasa."),
            pgQ("Pada data bekal tadi (12, 18, 9, 15), hari dengan bekal paling sedikit adalah ...", listOf("Senin", "Selasa", "Rabu", "Kamis"), 2, "Angka terkecil adalah 9, yaitu Rabu."),
            pgQ("Selisih data terbanyak dan tersedikit pada data bekal adalah ...", listOf("6", "9", "12", "27"), 1, "18 − 9 = 9."),
            pgQ("Jumlah seluruh siswa yang membawa bekal (12, 18, 9, 15) adalah ...", listOf("44", "54", "64", "45"), 1, "12 + 18 + 9 + 15 = 54."),
            pgQ("Urutan dari terbanyak ke tersedikit pada data bekal adalah ...", listOf("Selasa, Kamis, Senin, Rabu", "Rabu, Senin, Kamis, Selasa", "Senin, Selasa, Rabu, Kamis", "Kamis, Selasa, Rabu, Senin"), 0, "18, 15, 12, 9 sama dengan Selasa, Kamis, Senin, Rabu."),
            pgQ("Keterangan yang dikumpulkan, misalnya banyak siswa tiap kelas, disebut ...", listOf("data", "gambar", "tanda", "garis"), 0, "Keterangan yang dikumpulkan disebut data."),
            pgQ("Satu kelompok turus lima ditulis empat garis tegak dan satu garis miring. Dua kelompok lima dan tiga garis tegak menunjukkan angka ...", listOf("8", "10", "13", "15"), 2, "2 × 5 = 10, lalu 10 + 3 = 13."),
            pgQ("Tabel: jeruk 8, mangga 12, pisang 6. Mangga lebih banyak dari pisang sebanyak ...", listOf("4", "6", "8", "18"), 1, "12 − 6 = 6."),
            pgQ("Menyajikan data dalam tabel berguna agar data ...", listOf("mudah dibaca dan dibandingkan", "menjadi lebih sedikit", "tidak berubah", "tidak bisa dihitung"), 0, "Tabel membuat data tersusun rapi."),
            pgQ("Stiker: Raka 14, Sinta 9, Budi 14, Dina 6. Pernyataan yang benar adalah ...", listOf("Sinta paling banyak", "Raka dan Budi sama banyak", "Dina paling banyak", "Jumlah semuanya 40"), 1, "Raka dan Budi sama-sama 14. Jumlah semua 43, bukan 40."),
            isQ("Data terbesar dari 5, 12, 8, 15 adalah ...", listOf("15"), "Angka terbesar adalah 15."),
            isQ("Data tersedikit dari 14, 9, 21, 6 adalah ...", listOf("6"), "Angka terkecil adalah 6."),
            isQ("Jumlah data 12, 8, 6, 4 adalah ...", listOf("30"), "12 + 8 + 6 + 4 = 30."),
            isQ("Selisih data 25 dan 18 adalah ...", listOf("7"), "25 − 18 = 7."),
            isQ("Data kedua terbanyak dari 9, 4, 7, 12 adalah ...", listOf("9"), "Urutan terbanyak: 12, 9, 7, 4. Kedua terbanyak adalah 9."),
            urQ("Peserta ekskul: Pramuka 15, Menari 9, Futsal 12, Menggambar 6. Tentukan ekskul terbanyak, selisih Pramuka dan Menggambar, serta jumlah semua peserta.", "Terbanyak Pramuka. Selisih 15 − 6 = 9. Jumlah 15 + 9 + 12 + 6 = 42."),
            urQ("Jelaskan tiga langkah mengumpulkan data hewan peliharaan teman-temanmu dengan turus.", "Tanya tiap teman; beri satu garis turus pada hewan yang disebut; hitung jumlah turus tiap hewan dan pindahkan ke tabel."),
            urQ("Toko menjual jeruk: Senin 20, Selasa 25, Rabu 18. Susun tabelnya dan sebutkan hari terbanyak.", "Tabel dua kolom: hari dan jumlah (20, 25, 18). Terbanyak hari Selasa (25)."),
            urQ("Urutkan data 18, 25, 20, 30, 22 dari terbesar. Sebutkan terbanyak dan tersedikit.", "30, 25, 22, 20, 18. Terbanyak 30, tersedikit 18."),
            urQ("Tabel buah: mangga 12, jeruk 8, pisang 6, apel 4. Tulis dua kesimpulan.", "Contoh: mangga paling disukai dan apel paling sedikit; mangga tiga kali apel; jumlah siswa 30."),
        ),
    ),
)

internal fun bin1Content(): ChapterContent = ChapterContent(
    tp = listOf(
        "Menjelaskan ide pokok dan ide pendukung dari teks cerita dan eksposisi tentang pertemanan.",
        "Menceritakan kembali isi cerita serta mempraktikkan dialog bermain peran dengan kosakata baru.",
        "Merefleksikan pentingnya pertemanan, hidup bersih, dan penggunaan huruf kapital dalam tulisan.",
    ),
    slides = listOf(
        SlideItem(
            id = "b1-s1",
            title = "Kawan Seiring",
            blocks = listOf(
                text("Siapa temanmu yang paling sering membantumu? Di bab ini kita membaca cerita dan teks tentang **pertemanan**, mencari **ide pokok**, menceritakan kembali, bermain peran, dan menulis dengan **huruf kapital** yang benar."),
                emoji("🧒🤝🧒"),
            ),
        ),
        SlideItem(
            id = "b1-s2",
            title = "Tujuan Pembelajaran",
            blocks = listOf(
                list(
                    true,
                    "Menjelaskan ide pokok dan ide pendukung dari teks cerita dan eksposisi tentang pertemanan",
                    "Menceritakan kembali isi cerita dan mempraktikkan dialog bermain peran dengan kosakata baru",
                    "Merefleksikan pentingnya pertemanan, hidup bersih, dan penggunaan huruf kapital",
                ),
            ),
        ),
        SlideItem(
            id = "b1-s3",
            title = "Pertanyaan Pemantik",
            blocks = listOf(
                text("Apa yang kamu lakukan ketika temanmu kesulitan? Apa yang terjadi jika kelas kotor dan tidak ada yang mau membersihkan?"),
                callout("Diskusi", "Bagaimana cara menceritakan kegiatanmu kepada orang lain agar mudah dipahami?"),
            ),
        ),
        SlideItem(
            id = "b1-s4",
            title = "Peta Konsep",
            blocks = listOf(
                boxes(
                    ColoredBoxItem("Ide pokok & pendukung", colorKey = "sky"),
                    ColoredBoxItem("Menceritakan kembali", colorKey = "amber"),
                    ColoredBoxItem("Dialog bermain peran", colorKey = "mint"),
                    ColoredBoxItem("Huruf kapital", colorKey = "coral"),
                ),
                text("Semua dihubungkan oleh tema **pertemanan dan hidup bersih**."),
            ),
        ),
        SlideItem(
            id = "b1-s5",
            title = "Membaca Cerita: Sinta dan Bima",
            blocks = listOf(
                callout(
                    "Cerita",
                    "Pagi itu Sinta datang lebih awal. Ia melihat kelas berantakan karena kemarin ada kegiatan kelompok. Sinta mulai merapikan bangku. Tidak lama kemudian Bima datang dan membantu menyapu lantai. Mereka bekerja sama sampai kelas bersih. Saat teman-teman datang, mereka kagum dan ikut merapikan rak buku.",
                ),
                emoji("🧹📚"),
            ),
        ),
        SlideItem(
            id = "b1-s6",
            title = "Ide Pokok dan Ide Pendukung",
            blocks = listOf(
                text("**Ide pokok** adalah gagasan utama paragraf. **Ide pendukung** menjelaskan ide pokok."),
                table(
                    listOf("Teks", "Ide pokok", "Ide pendukung"),
                    listOf(
                        listOf(
                            "Rani dan Sita selalu saling membantu. Mereka belajar bersama dan berbagi alat tulis.",
                            "Rani dan Sita saling membantu",
                            "belajar bersama; berbagi alat tulis",
                        ),
                    ),
                ),
                text("Cara menemukan: baca seluruh paragraf, lalu tanya *paragraf ini terutama membahas apa?*"),
            ),
        ),
        SlideItem(
            id = "b1-s7",
            title = "Ide Pokok pada Teks Eksposisi",
            blocks = listOf(
                callout(
                    "Teks Eksposisi",
                    "Teman yang baik sangat penting bagi kita. Teman mau membantu saat kita kesulitan. Teman menemani kita belajar dan bermain. Dengan berteman, kita belajar berbagi dan saling menghargai.",
                ),
                text("Teks **eksposisi** memberi informasi. Ide pokoknya: **teman yang baik sangat penting**. Kalimat lain menjelaskan alasannya."),
            ),
        ),
        SlideItem(
            id = "b1-s8",
            title = "Menceritakan Kembali",
            blocks = listOf(
                text("Menceritakan kembali berarti menyampaikan isi cerita dengan **kata-kata sendiri** tanpa mengubah inti."),
                table(
                    listOf("Yang diperhatikan", "Cerita Sinta dan Bima"),
                    listOf(
                        listOf("Tokoh", "Sinta dan Bima"),
                        listOf("Tempat", "kelas"),
                        listOf("Masalah", "kelas berantakan"),
                        listOf("Urutan", "Sinta merapikan, Bima membantu, teman ikut"),
                        listOf("Akhir", "kelas bersih"),
                    ),
                ),
            ),
        ),
        SlideItem(
            id = "b1-s9",
            title = "Kosakata Baru",
            blocks = listOf(
                table(
                    listOf("Kata", "Arti", "Contoh kalimat"),
                    listOf(
                        listOf("kompak", "bekerja sama dengan baik", "Kami kompak membersihkan kelas."),
                        listOf("setia", "tetap menemani", "Dina teman yang setia."),
                        listOf("berbagi", "memberi sebagian miliknya", "Rafi berbagi bekal."),
                        listOf("meminta maaf", "mengakui salah", "Aku meminta maaf kepada Ari."),
                    ),
                ),
            ),
        ),
        SlideItem(
            id = "b1-s10",
            title = "Dialog Bermain Peran",
            blocks = listOf(
                text("**Dialog** adalah percakapan dua orang atau lebih."),
                callout(
                    "Percakapan",
                    "**Dita:** Rafi, maaf tadi aku tidak sengaja menyenggolmu.\n**Rafi:** Tidak apa-apa, Dita. Terima kasih sudah meminta maaf.\n**Dita:** Ayo kita rapikan buku bersama.\n**Rafi:** Ayo, kita kompak!",
                ),
                text("Saat bermain peran: bicara jelas, dengarkan teman, dan beri ekspresi."),
            ),
        ),
        SlideItem(
            id = "b1-s11",
            title = "Teman yang Baik dan Hidup Bersih",
            blocks = listOf(
                text("**Sikap teman yang baik:** jujur, suka menolong, menghargai perbedaan, meminta maaf jika salah."),
                text("**Hidup bersih di kelas:** membuang sampah pada tempatnya, mencuci tangan, merapikan buku, dan piket kelas."),
                emoji("🧼🤝"),
            ),
        ),
        SlideItem(
            id = "b1-s12",
            title = "Huruf Kapital",
            blocks = listOf(
                text("Huruf kapital dipakai pada:"),
                table(
                    listOf("Tempat", "Contoh"),
                    listOf(
                        listOf("awal kalimat", "**K**ami bermain bersama."),
                        listOf("nama orang", "**R**ani dan **S**ita"),
                        listOf("nama tempat", "**K**uningan"),
                        listOf("nama hari dan bulan", "**S**enin, **A**gustus"),
                        listOf("nama Tuhan", "**T**uhan"),
                    ),
                ),
                text("Contoh: Pada hari **S**enin, **D**ita pergi ke **K**uningan."),
            ),
        ),
        SlideItem(
            id = "b1-s13",
            title = "Contoh Soal dan Pembahasan",
            blocks = listOf(
                callout("Bacaan", "Setiap Jumat, Bima dan teman-temannya membersihkan kelas. Ada yang menyapu, menghapus papan tulis, dan merapikan buku."),
                list(
                    true,
                    "**Ide pokok:** Bima dan teman-temannya membersihkan kelas setiap Jumat.",
                    "**Ide pendukung:** menyapu, menghapus papan tulis, merapikan buku.",
                    "Perhatikan kata **Jumat**, **Bima**: memakai huruf kapital.",
                ),
            ),
        ),
        SlideItem(
            id = "b1-s14",
            title = "Aktivitas Belajar: Bermain Peran",
            blocks = listOf(
                text("Kelompok 3 orang."),
                list(
                    true,
                    "Baca cerita Sinta dan Bima.",
                    "Ceritakan kembali dengan kata-katamu sendiri.",
                    "Mainkan dialog Sinta, Bima, dan seorang teman yang datang.",
                    "Pakai minimal dua kata baru: kompak, berbagi, setia, atau meminta maaf.",
                ),
                reveal("Contoh kalimat", "\"Ayo kita kompak membersihkan kelas!\""),
            ),
        ),
        SlideItem(
            id = "b1-s15",
            title = "Latihan Pemahaman",
            blocks = listOf(
                text("Kerjakan dulu, lalu buka jawabannya."),
                reveal("1. Perbaiki huruf kapital: rani tinggal di kuningan.", "**Rani tinggal di Kuningan.**"),
                reveal("2. Ide pokok: Dina rajin membantu ibu. Ia menyapu dan mencuci piring.", "**Dina rajin membantu ibu.**"),
            ),
        ),
        SlideItem(
            id = "b1-s16",
            title = "Rangkuman dan Refleksi",
            blocks = listOf(
                list(
                    true,
                    "Ide pokok adalah gagasan utama paragraf.",
                    "Ide pendukung menjelaskan ide pokok.",
                    "Menceritakan kembali memakai kata sendiri dengan urutan yang tepat.",
                    "Dialog adalah percakapan dua orang atau lebih.",
                    "Teman yang baik jujur, menolong, dan menghargai.",
                    "Huruf kapital dipakai pada awal kalimat, nama orang, tempat, hari, bulan, dan nama Tuhan.",
                ),
                callout("Refleksi", "Apa yang akan kamu lakukan untuk menjaga kebersihan kelas bersama temanmu?"),
            ),
        ),
        SlideItem(
            id = "b1-s17",
            title = "Kuis Singkat",
            blocks = listOf(
                reveal("1. Gagasan utama paragraf disebut ide ...", "**pokok**"),
                reveal("2. Percakapan dua orang disebut ...", "**dialog**"),
                reveal("3. Huruf awal nama bulan ditulis dengan huruf ...", "**kapital**"),
            ),
        ),
    ),
    lkpds = listOf(
        LkpdDoc(
            id = "asli",
            judul = "Sahabat, Cerita, dan Huruf Kapital",
            tujuan = "Menemukan ide pokok, menceritakan kembali, bermain peran, dan memakai huruf kapital. Ringkasan: ide pokok = gagasan utama; ide pendukung = penjelasnya; huruf kapital dipakai pada awal kalimat dan nama orang, tempat, hari, bulan.",
            alat = "Buku tulis, pensil, kartu kata (kompak, setia, berbagi, meminta maaf).",
            langkah = listOf(
                "Baca: Pagi itu Sinta datang lebih awal. Ia melihat kelas berantakan. Sinta mulai merapikan bangku. Bima datang dan membantu menyapu. Mereka bekerja sama sampai kelas bersih.",
                "Isi tabel, lalu jawab pertanyaan.",
                "Mainkan dialognya bersama teman.",
            ),
            blok = listOf(
                LkpdBlock(
                    id = "g",
                    type = "grid",
                    head = listOf("Cerita", "Tokoh", "Tempat", "Akhir cerita"),
                    rows = listOf("Sinta dan Bima", "Cerita temanku"),
                ),
                LkpdBlock(id = "q1", type = "a", label = "Tulis ide pokok cerita Sinta dan Bima."),
                LkpdBlock(id = "q2", type = "a", label = "Tulis dua ide pendukungnya."),
                LkpdBlock(id = "q3", type = "a", label = "Perbaiki huruf kapital: rani tinggal di kuningan pada hari senin."),
                LkpdBlock(id = "q4", type = "a", label = "Tulis dialog 4 baris dua teman yang saling meminta maaf, pakai kata baru dari kartu."),
                LkpdBlock(id = "q5", type = "a", label = "Kesimpulan: mengapa pertemanan dan kebersihan kelas penting?"),
                LkpdBlock(id = "q6", type = "a", label = "Refleksi: bagian mana yang sudah kupahami dan mana yang masih sulit?"),
            ),
            rubrik = listOf("Ketepatan ide pokok dan huruf kapital", "Kelengkapan cerita dan dialog", "Kejelasan bahasa dan kesimpulan"),
        ),
    ),
    eval = EvalConfig(
        kkm = 70,
        menit = 0,
        rubrik = DEFAULT_ESSAY_RUBRIC,
        soal = listOf(
            pgQ("Ide pokok adalah ...", listOf("gagasan utama paragraf", "kalimat penutup", "judul cerita", "nama tokoh"), 0, "Ide pokok adalah gagasan utama yang dibahas paragraf."),
            pgQ("Teks: Rani dan Sita selalu saling membantu. Mereka belajar bersama dan berbagi alat tulis. Ide pokoknya adalah ...", listOf("Rani dan Sita saling membantu", "Mereka berbagi alat tulis", "Sita suka menggambar", "Rani tinggal di Kuningan"), 0, "Kalimat pertama memuat gagasan utama."),
            pgQ("Pada teks Rani dan Sita, yang merupakan ide pendukung adalah ...", listOf("Rani dan Sita selalu saling membantu", "Mereka belajar bersama", "Sita suka menggambar", "Rani tinggal di Kuningan"), 1, "Belajar bersama menjelaskan bahwa mereka saling membantu."),
            pgQ("Teks: Teman yang baik sangat penting. Teman mau membantu saat kita kesulitan. Teman menemani kita belajar. Ide pokok teks adalah ...", listOf("Teman yang baik sangat penting.", "Teman mau membantu saat kita kesulitan.", "Teman menemani kita belajar.", "Kita belajar di sekolah."), 0, "Kalimat pertama adalah gagasan utama; yang lain menjelaskannya."),
            pgQ("Menceritakan kembali berarti ...", listOf("menyalin cerita kata demi kata", "menyampaikan isi cerita dengan kata sendiri", "mengubah akhir cerita", "menghafal judul"), 1, "Menceritakan kembali memakai kata-kata sendiri tanpa mengubah inti."),
            pgQ("Hal yang paling tidak perlu diperhatikan saat menceritakan kembali adalah ...", listOf("tokoh", "tempat", "urutan kejadian", "warna sampul buku"), 3, "Warna sampul tidak termasuk isi cerita."),
            pgQ("Percakapan antara dua orang atau lebih disebut ...", listOf("dialog", "puisi", "judul", "paragraf"), 0, "Dialog adalah percakapan dua orang atau lebih."),
            pgQ("Sikap teman yang baik adalah ...", listOf("suka menolong", "suka mengejek", "suka berbohong", "mau menang sendiri"), 0, "Teman yang baik suka menolong."),
            pgQ("Contoh hidup bersih di kelas adalah ...", listOf("membuang sampah pada tempatnya", "menaruh sampah di laci", "mencoret meja", "membiarkan lantai kotor"), 0, "Membuang sampah pada tempatnya menjaga kebersihan."),
            pgQ("Penulisan yang benar adalah ...", listOf("Dita pergi ke Kuningan pada hari Senin.", "dita pergi ke kuningan pada hari senin.", "Dita pergi ke kuningan pada hari Senin.", "Dita pergi ke Kuningan pada hari senin."), 0, "Awal kalimat, nama orang, tempat, dan hari memakai huruf kapital."),
            isQ("Gagasan utama dalam paragraf disebut ide ...", listOf("pokok"), "Ide pokok."),
            isQ("Kalimat yang menjelaskan ide pokok disebut ide ...", listOf("pendukung"), "Ide pendukung."),
            isQ("Huruf pertama nama bulan, misalnya Agustus, ditulis dengan huruf ...", listOf("kapital", "besar"), "Nama bulan diawali huruf kapital."),
            isQ("Percakapan dua orang atau lebih disebut ...", listOf("dialog"), "Dialog."),
            isQ("Teman yang bekerja sama dengan baik disebut teman yang ...", listOf("kompak"), "Kompak berarti bekerja sama dengan baik."),
            urQ("Setiap Jumat, Bima dan teman-temannya membersihkan kelas. Ada yang menyapu, menghapus papan tulis, dan merapikan buku. Tulis ide pokok dan dua ide pendukungnya.", "Ide pokok: Bima dan teman-temannya membersihkan kelas setiap Jumat. Pendukung: menyapu, menghapus papan tulis, merapikan buku."),
            urQ("Ceritakan kembali cerita Sinta dan Bima dengan kata-katamu sendiri (3–4 kalimat).", "Sinta datang pagi dan melihat kelas berantakan. Ia mulai merapikan. Bima datang dan membantu. Bersama teman, kelas menjadi bersih."),
            urQ("Tulis dialog 4 baris dua teman yang saling meminta maaf.", "Contoh: A: Maaf aku tidak sengaja. B: Tidak apa-apa. A: Terima kasih. B: Ayo bermain lagi."),
            urQ("Jelaskan dua alasan pertemanan penting dan dua kebiasaan hidup bersih di kelas.", "Teman menolong saat kesulitan dan menemani belajar. Hidup bersih: membuang sampah pada tempatnya dan piket kelas."),
            urQ("Perbaiki huruf kapital: pada hari minggu, andi dan ibu pergi ke bandung.", "Pada hari Minggu, Andi dan Ibu pergi ke Bandung."),
        ),
    ),
)
