package com.example.model

enum class SceneVisualMode {
  REAL_WORLD_HOOK,
  TRIANGLE_SIDES,
  FORMULAS_MNEMONIC,
  WORKED_EXAMPLES,
  SUMMARY_CTA,
}

data class SubtitleCue(
  val startSec: Int,
  val endSec: Int,
  val text: String,
)

data class VideoScene(
  val id: Int,
  val timeRangeLabel: String,
  val startSec: Int,
  val endSec: Int,
  val title: String,
  val shortLabel: String,
  val visualMode: SceneVisualMode,
  val narrationId: String,
  val visualAnimationDesc: String,
  val videoGeneratorPromptEn: String,
  val subtitles: List<SubtitleCue>,
)

enum class QuestionType {
  PILIHAN_GANDA,
  URAIAN,
}

data class PracticeQuestion(
  val id: Int,
  val type: QuestionType,
  val topicTag: String,
  val questionText: String,
  val options: List<String> = emptyList(),
  val correctOptionIndex: Int? = null,
  val shortAnswerKey: String,
  val stepByStepSolution: List<String>,
)

object TrigonoContentRepository {
  const val TOTAL_DURATION_SEC = 225 // 3 menit 45 detik

  val scenes: List<VideoScene> =
    listOf(
      VideoScene(
        id = 1,
        timeRangeLabel = "0:00–0:25",
        startSec = 0,
        endSec = 25,
        title = "Hook Masalah Nyata",
        shortLabel = "Hook Nyata",
        visualMode = SceneVisualMode.REAL_WORLD_HOOK,
        narrationId =
          "Assalamualaikum warahmatullahi wabarakatuh, dan salam sejahtera untuk kita semua. Bayangkan kamu sedang berdiri di halaman sekolah dan melihat pohon atau gedung tinggi. Bagaimana cara mengetahui tingginya tanpa harus memanjat atau membawa meteran ke puncak? Nah, di sinilah trigonometri bekerja. Cukup ukur jarakmu dari pangkal pohon dan sudut pandang ke puncaknya, segitiga siku-siku imajiner langsung terbentuk!",
        visualAnimationDesc =
          "Latar papan tulis digital biru dongker (#0F172A) dengan grid blueprint tipis. Di sisi kanan muncul ilustrasi pohon hijau dan di sisi kiri ikon pengamat. Garis putus-putus biru langit (#38BDF8) ditarik dari mata pengamat ke puncak pohon membentuk sisi miring, garis hijau zamrud (#34D399) di tanah sebagai jarak mendatar, dan garis merah koral (#F87171) vertikal menandai tinggi pohon dengan tanda tanya '?'. Teks judul 'Mengukur Tanpa Memanjat' muncul dengan efek slide-in di kiri atas, diakhiri transisi zoom halus ke segitiga siku-siku.",
        videoGeneratorPromptEn =
          "Clean 2D educational motion graphics on a deep navy chalkboard background with subtle blueprint grid lines. A stylized silhouette of a tall tree stands on the right and a student figure on the left. Dotted glowing sky-blue sightline connects the ground observer to the treetop, smoothly forming a glowing right triangle with a red vertical height line, emerald horizontal base line, and a golden angle arc. A small circular picture-in-picture frame in the top corner features a calm Indonesian male math teacher nodding warmly. Minimalist, flat vector classroom style, smooth camera zoom, no dense text.",
        subtitles =
          listOf(
            SubtitleCue(0, 6, "Assalamualaikum dan salam sejahtera untuk kita semua."),
            SubtitleCue(
              6,
              13,
              "Bagaimana cara mengukur tinggi pohon atau gedung tanpa harus memanjat?",
            ),
            SubtitleCue(13, 19, "Di sinilah trigonometri berperan membantu kita."),
            SubtitleCue(
              19,
              25,
              "Cukup ukur jarak mendatar dan sudut pandang, segitiga siku-siku langsung terbentuk!",
            ),
          ),
      ),
      VideoScene(
        id = 2,
        timeRangeLabel = "0:25–1:05",
        startSec = 25,
        endSec = 65,
        title = "Sisi Depan, Samping, dan Miring",
        shortLabel = "De, Sa, Mi",
        visualMode = SceneVisualMode.TRIANGLE_SIDES,
        narrationId =
          "Sekarang, perhatikan segitiga siku-siku ini. Ada satu sudut siku-siku sebesar 90 derajat, dan kita pilih satu sudut lancip sebagai sudut acuan, kita sebut alfa. Pertama, sisi tepat di hadapan sudut 90 derajat adalah sisi terpanjang, disebut Sisi Miring atau Mi, ditandai warna kuning emas. Kedua, sisi yang menghadap langsung sudut alfa disebut Sisi Depan atau De, berwarna merah koral. Ketiga, sisi yang mengapit sudut alfa selain sisi miring disebut Sisi Samping atau Sa, berwarna hijau zamrud. Ingat, kalau sudut alfa berpindah ke sudut lancip satunya, posisi De dan Sa ikut bertukar, sedangkan Mi selalu tetap!",
        visualAnimationDesc =
          "Segitiga siku-siku besar di tengah layar dengan tanda kotak siku-siku 90° di sudut kiri bawah dan busur sudut α berwarna biru langit (#38BDF8) di kanan bawah. Secara berurutan mengikuti narasi: (1) Sisi miring menyala kuning emas (#FBBF24) dengan label 'Mi', (2) Sisi tegak menyala merah koral (#F87171) dengan label 'De', (3) Sisi alas menyala hijau zamrud (#34D399) dengan label 'Sa'. Pada detik 0:52, sudut α beranimasi berpindah ke puncak atas untuk menunjukkan De dan Sa bertukar tempat sementara Mi tetap.",
        videoGeneratorPromptEn =
          "2D geometric animation on dark slate classroom canvas showing a crisp right-angled triangle. First, a blue square marks the 90-degree corner and a glowing cyan arc marks the acute angle alpha. Sequentially, each side illuminates in distinct color: amber-gold for the hypotenuse, coral-red for the opposite side across from alpha, and emerald-green for the adjacent base side. Smooth animated swap demonstrates the angle moving to the top vertex while the red and green highlights trade places and gold stays fixed. Clean vector motion, zero cluttered labels.",
        subtitles =
          listOf(
            SubtitleCue(25, 33, "Perhatikan sudut siku-siku 90° dan sudut lancip acuan α (alfa)."),
            SubtitleCue(
              33,
              41,
              "Di hadapan sudut 90° ada sisi terpanjang: Sisi Miring (Mi) berwarna kuning emas.",
            ),
            SubtitleCue(
              41,
              48,
              "Di hadapan sudut α ada Sisi Depan (De) berwarna merah koral.",
            ),
            SubtitleCue(
              48,
              56,
              "Yang mengapit sudut α selain sisi miring adalah Sisi Samping (Sa) berwarna hijau.",
            ),
            SubtitleCue(
              56,
              65,
              "Jika sudut α berpindah ke atas, posisi De dan Sa bertukar, sedangkan Mi selalu tetap!",
            ),
          ),
      ),
      VideoScene(
        id = 3,
        timeRangeLabel = "1:05–2:00",
        startSec = 65,
        endSec = 120,
        title = "Rumus Sin, Cos, dan Tan",
        shortLabel = "Rumus Dasar",
        visualMode = SceneVisualMode.FORMULAS_MNEMONIC,
        narrationId =
          "Setelah mengenal tiga sisi tadi, sekarang kita masuk ke tiga perbandingan utama trigonometri. Pertama, Sinus alfa atau sin alfa, adalah perbandingan Sisi Depan dibagi Sisi Miring: De per Mi. Kedua, Cosinus alfa atau cos alfa, adalah Sisi Samping dibagi Sisi Miring: Sa per Mi. Ketiga, Tangen alfa atau tan alfa, adalah Sisi Depan dibagi Sisi Samping: De per Sa. Supaya tidak pernah lupa, cukup ingat tiga kata kunci sakti ini: Sin DeMi, Cos SaMi, dan Tan DeSa! Mudah sekali, bukan?",
        visualAnimationDesc =
          "Segitiga acuan berada di sisi kiri layar, sementara di sisi kanan muncul tiga kartu formula bertingkat dengan warna senada sisi segitiga. Kartu 1 menampilkan 'sin(α) = De / Mi' dengan De merah dan Mi emas. Kartu 2 menampilkan 'cos(α) = Sa / Mi' dengan Sa hijau dan Mi emas. Kartu 3 menampilkan 'tan(α) = De / Sa'. Di bagian akhir adegan, lencana 'DeMi • SaMi • DeSa' berdenyut lembut (pulse transition) untuk memperkuat hafalan siswa.",
        videoGeneratorPromptEn =
          "Clean educational whiteboard motion graphic split into two panels. On the left, a color-coded right triangle glows softly with coral, emerald, and gold edges. On the right, three sleek floating cards animate sequentially from top to bottom with simple geometric fraction bars matching the coral, emerald, and gold color coding. Subtle rhythmic glow highlights pairs of matching colored bars to visualize ratios cleanly. Calm academic tone, deep navy background, minimal text to avoid artifacts.",
        subtitles =
          listOf(
            SubtitleCue(65, 73, "Sekarang kita pelajari tiga perbandingan utama trigonometri."),
            SubtitleCue(73, 83, "1. Sinus α: sin(α) = De / Mi (Sisi Depan dibagi Sisi Miring)."),
            SubtitleCue(83, 93, "2. Cosinus α: cos(α) = Sa / Mi (Sisi Samping dibagi Sisi Miring)."),
            SubtitleCue(93, 103, "3. Tangen α: tan(α) = De / Sa (Sisi Depan dibagi Sisi Samping)."),
            SubtitleCue(
              103,
              120,
              "Trik hafalan cepat: Sin DeMi, Cos SaMi, dan Tan DeSa!",
            ),
          ),
      ),
      VideoScene(
        id = 4,
        timeRangeLabel = "2:00–3:15",
        startSec = 120,
        endSec = 195,
        title = "Contoh Soal & Pembahasan",
        shortLabel = "Contoh Soal",
        visualMode = SceneVisualMode.WORKED_EXAMPLES,
        narrationId =
          "Mari kita uji pemahaman dengan dua contoh soal. Contoh pertama: sebuah segitiga siku-siku memiliki sisi depan 3 sentimeter, sisi samping 4 sentimeter, dan sisi miring 5 sentimeter terhadap sudut alfa. Maka sin alfa sama dengan De per Mi yaitu 3 per 5, cos alfa sama dengan Sa per Mi yaitu 4 per 5, dan tan alfa sama dengan De per Sa yaitu 3 per 4. Sekarang contoh kedua, kembali ke masalah pohon di awal! Misalkan kita mengukur dari permukaan tanah sejauh 12 meter dari pangkal pohon, dengan sudut elevasi ke puncak pohon sebesar 30 derajat. Karena yang ditanya tinggi pohon sebagai sisi depan dan diketahui jarak mendatar sebagai sisi samping, kita gunakan Tan DeSa! Tan 30 derajat sama dengan tinggi dibagi 12. Karena tan 30 derajat bernilai sepertiga akar tiga, maka tinggi pohon adalah 12 dikali sepertiga akar tiga, yaitu 4 akar 3 meter atau sekitar 6,93 meter. Tanpa memanjat, tinggi pohon terukur akurat!",
        visualAnimationDesc =
          "Adegan terbagi dua sub-bagian dengan transisi geser horizontal. Sub-bagian 1 (2:00–2:35): Segitiga 3-4-5 dengan angka sisi muncul berkode warna (3 merah, 4 hijau, 5 emas) lalu tiga baris jawaban sin(α)=3/5, cos(α)=4/5, tan(α)=3/4 muncul berurutan. Sub-bagian 2 (2:35–3:15): Ilustrasi pohon kembali muncul dengan jarak alas 12 m (hijau) dan sudut elevasi 30° (biru), kemudian langkah substitusi tan(30°) = h / 12 hingga hasil akhir h = 4√3 ≈ 6,93 m ditandai kotak sorotan emas.",
        videoGeneratorPromptEn =
          "Two-part animated geometry lesson on a dark slate board. First half displays a crisp 3-4-5 right triangle with glowing coral, emerald, and gold segments and three tidy fraction bars sliding beside it. Smooth horizontal wipe transitions to the second half showing a tall green tree, a 12-unit horizontal emerald ground beam, and a 30-degree sky-blue elevation beam rising to the treetop, concluding with a glowing vertical height measurement bar. Clean vector animation, steady pacing, no complex text overlays.",
        subtitles =
          listOf(
            SubtitleCue(
              120,
              133,
              "Contoh 1: Segitiga siku-siku dengan De = 3 cm, Sa = 4 cm, dan Mi = 5 cm.",
            ),
            SubtitleCue(
              133,
              148,
              "Maka sin(α) = 3/5, cos(α) = 4/5, dan tan(α) = 3/4.",
            ),
            SubtitleCue(
              148,
              162,
              "Contoh 2: Jarak ke pohon = 12 m (Sa) dan sudut elevasi = 30°. Dicari tinggi (De).",
            ),
            SubtitleCue(
              162,
              178,
              "Gunakan Tan DeSa: tan(30°) = h / 12, dengan tan(30°) = √3 / 3.",
            ),
            SubtitleCue(
              178,
              195,
              "Jadi tinggi pohon h = 12 × (√3 / 3) = 4√3 ≈ 6,93 meter!",
            ),
          ),
      ),
      VideoScene(
        id = 5,
        timeRangeLabel = "3:15–3:45",
        startSec = 195,
        endSec = 225,
        title = "Ringkasan & Penutup",
        shortLabel = "Ringkasan",
        visualMode = SceneVisualMode.SUMMARY_CTA,
        narrationId =
          "Kita rangkum pelajaran hari ini dalam tiga langkah cepat. Satu, selalu tentukan posisi sudut lancip acuan alfa terlebih dahulu agar De dan Sa tidak tertukar. Dua, ingat jembatan keledai: Sin DeMi, Cos SaMi, Tan DeSa. Tiga, pilih rumus yang sesuai dengan sisi yang diketahui dan yang ditanyakan. Sekarang, yuk uji kemampuanmu dengan mengerjakan 5 soal latihan pada modul Bank Soal. Tetap semangat belajar matematika, sampai jumpa di materi berikutnya!",
        visualAnimationDesc =
          "Tampilan ringkasan akhir: kartu rangkuman 3 pilar muncul rapi di tengah layar (1. Cek posisi α, 2. DeMi–SaMi–DeSa, 3. Pilih rumus tepat). Foto guru narator muncul hangat di kartu penutup dengan lencana 'Siap Uji Pemahaman? Buka Bank Soal'. Transisi fade-out lembut pada detik 3:45.",
        videoGeneratorPromptEn =
          "Warm closing summary animation on a sleek deep-navy digital classroom board. Three clean numbered summary cards animate into alignment beside a miniature glowing color-coded right triangle icon. Gentle sparkle highlights a 'Practice Quiz' badge at the bottom as a friendly circular teacher portrait frame smiles encouragingly. Smooth, calm fade-out ending, crisp geometric vector style.",
        subtitles =
          listOf(
            SubtitleCue(195, 204, "Rangkuman: 1. Tentukan dulu posisi sudut lancip acuan α."),
            SubtitleCue(204, 212, "2. Hafalkan kunci utama: Sin DeMi, Cos SaMi, Tan DeSa."),
            SubtitleCue(212, 219, "3. Pilih rumus sesuai sisi yang diketahui dan ditanyakan."),
            SubtitleCue(
              219,
              225,
              "Ayo kerjakan 5 soal latihan di tab Bank Soal. Tetap semangat!",
            ),
          ),
      ),
    )

  val practiceQuestions: List<PracticeQuestion> =
    listOf(
      PracticeQuestion(
        id = 1,
        type = QuestionType.PILIHAN_GANDA,
        topicTag = "Teorema Pythagoras & Nilai Sin, Cos, Tan",
        questionText =
          "Diketahui segitiga siku-siku ABC dengan sudut siku-siku di B. Jika panjang sisi AB = 8 cm dan BC = 6 cm, serta sudut α = ∠BAC, maka nilai sin(α), cos(α), dan tan(α) berturut-turut adalah...",
        options =
          listOf(
            "A. 3/5, 4/5, dan 3/4",
            "B. 4/5, 3/5, dan 4/3",
            "C. 3/4, 4/5, dan 3/5",
            "D. 3/5, 3/4, dan 4/5",
            "E. 5/3, 5/4, dan 4/3",
          ),
        correctOptionIndex = 0,
        shortAnswerKey = "A. 3/5, 4/5, dan 3/4",
        stepByStepSolution =
          listOf(
            "Langkah 1 — Identifikasi sisi terhadap sudut α = ∠BAC: karena siku-siku di B, maka BC = 6 cm adalah Sisi Depan (De), dan AB = 8 cm adalah Sisi Samping (Sa).",
            "Langkah 2 — Hitung Sisi Miring (Mi = AC) menggunakan Teorema Pythagoras:\nAC = √(AB² + BC²) = √(8² + 6²) = √(64 + 36) = √100 = 10 cm.",
            "Langkah 3 — Hitung perbandingan trigonometri:\n• sin(α) = De / Mi = 6 / 10 = 3/5\n• cos(α) = Sa / Mi = 8 / 10 = 4/5\n• tan(α) = De / Sa = 6 / 8 = 3/4",
            "Jadi jawaban yang tepat adalah A (3/5, 4/5, dan 3/4).",
          ),
      ),
      PracticeQuestion(
        id = 2,
        type = QuestionType.PILIHAN_GANDA,
        topicTag = "Menentukan Perbandingan Lain dari Nilai Diketahui",
        questionText =
          "Pada suatu segitiga siku-siku dengan sudut lancip α, diketahui sin(α) = 5/13. Nilai cos(α) dan tan(α) berturut-turut adalah...",
        options =
          listOf(
            "A. 5/12 dan 12/13",
            "B. 12/13 dan 5/12",
            "C. 12/13 dan 13/5",
            "D. 8/13 dan 5/8",
            "E. 13/12 dan 12/5",
          ),
        correctOptionIndex = 1,
        shortAnswerKey = "B. 12/13 dan 5/12",
        stepByStepSolution =
          listOf(
            "Langkah 1 — Gunakan definisi sin(α) = De / Mi = 5 / 13. Kita dapat memisalkan panjang Sisi Depan (De) = 5 dan Sisi Miring (Mi) = 13.",
            "Langkah 2 — Cari Sisi Samping (Sa) dengan Teorema Pythagoras:\nSa = √(Mi² − De²) = √(13² − 5²) = √(169 − 25) = √144 = 12.",
            "Langkah 3 — Hitung cos(α) dan tan(α):\n• cos(α) = Sa / Mi = 12/13\n• tan(α) = De / Sa = 5/12",
            "Jadi jawaban yang benar adalah B (12/13 dan 5/12).",
          ),
      ),
      PracticeQuestion(
        id = 3,
        type = QuestionType.PILIHAN_GANDA,
        topicTag = "Aplikasi Kontekstual: Sudut Elevasi",
        questionText =
          "Seorang siswa berdiri di permukaan lapangan datar sejauh 15 m dari kaki tiang bendera. Dari titik tempatnya berdiri di tanah, sudut elevasi ke puncak tiang bendera adalah 60°. Jika tan(60°) = √3, tinggi tiang bendera tersebut adalah...",
        options =
          listOf(
            "A. 5√3 m",
            "B. 10√3 m",
            "C. 15 m",
            "D. 15√3 m",
            "E. 30 m",
          ),
        correctOptionIndex = 3,
        shortAnswerKey = "D. 15√3 m",
        stepByStepSolution =
          listOf(
            "Langkah 1 — Sketsa masalah: jarak mendatar ke tiang adalah Sisi Samping (Sa) = 15 m, sudut elevasi α = 60°, dan tinggi tiang bendera adalah Sisi Depan (De = t).",
            "Langkah 2 — Pilih rumus yang menghubungkan De dan Sa, yaitu Tan DeSa:\ntan(60°) = De / Sa = t / 15.",
            "Langkah 3 — Substitusikan nilai tan(60°) = √3:\n√3 = t / 15  →  t = 15 × √3 = 15√3 meter.",
            "Jadi tinggi tiang bendera adalah D (15√3 m).",
          ),
      ),
      PracticeQuestion(
        id = 4,
        type = QuestionType.URAIAN,
        topicTag = "Uraian: Mengubah Nilai Tan ke Sin & Cos",
        questionText =
          "Diketahui sudut lancip β pada suatu segitiga siku-siku memenuhi tan(β) = 8/15. Tentukan nilai sin(β) dan cos(β) beserta langkah penyelesaiannya!",
        shortAnswerKey = "sin(β) = 8/17 dan cos(β) = 15/17",
        stepByStepSolution =
          listOf(
            "Langkah 1 — Dari rumus tan(β) = De / Sa = 8 / 15, diperoleh perbandingan Sisi Depan (De) = 8 satuan dan Sisi Samping (Sa) = 15 satuan.",
            "Langkah 2 — Hitung Sisi Miring (Mi) menggunakan Teorema Pythagoras:\nMi = √(De² + Sa²) = √(8² + 15²) = √(64 + 225) = √289 = 17 satuan.",
            "Langkah 3 — Tentukan sin(β) dan cos(β):\n• sin(β) = De / Mi = 8/17\n• cos(β) = Sa / Mi = 15/17",
            "Kesimpulan: Nilai sin(β) = 8/17 dan cos(β) = 15/17.",
          ),
      ),
      PracticeQuestion(
        id = 5,
        type = QuestionType.URAIAN,
        topicTag = "Uraian Kontekstual: Tangga Bersandar pada Dinding",
        questionText =
          "Sebuah tangga sepanjang 10 meter disandarkan pada dinding vertikal yang tegak lurus dengan lantai. Jika sudut yang dibentuk antara tangga dan lantai sebesar 60°, tentukan: (a) tinggi dinding yang dicapai ujung atas tangga, dan (b) jarak kaki tangga ke dinding! (Gunakan sin(60°) = ½√3 dan cos(60°) = ½).",
        shortAnswerKey = "(a) Tinggi dinding = 5√3 m (≈ 8,66 m); (b) Jarak kaki tangga = 5 m",
        stepByStepSolution =
          listOf(
            "Langkah 1 — Identifikasi unsur segitiga siku-siku: panjang tangga adalah Sisi Miring (Mi) = 10 m, sudut antara tangga dan lantai α = 60°, tinggi dinding adalah Sisi Depan (De = t), dan jarak kaki tangga ke dinding adalah Sisi Samping (Sa = x).",
            "Langkah 2 — Menentukan (a) tinggi dinding (t) dengan Sin DeMi:\nsin(60°) = t / 10\n½√3 = t / 10  →  t = 10 × ½√3 = 5√3 m (atau sekitar 8,66 meter).",
            "Langkah 3 — Menentukan (b) jarak kaki tangga ke dinding (x) dengan Cos SaMi:\ncos(60°) = x / 10\n½ = x / 10  →  x = 10 × ½ = 5 meter.",
            "Kesimpulan: Ujung atas tangga mencapai ketinggian 5√3 m, dan jarak kaki tangga ke dinding adalah 5 m.",
          ),
      ),
    )

  fun formatAllScriptAndPromptsMarkdown(): String =
    buildString {
      appendLine("PAKET PEMBELAJARAN TRIGONOMETRI KELAS 10 (KURIKULUM MERDEKA)")
      appendLine("Topik: Perbandingan Trigonometri pada Segitiga Siku-Siku (Sin, Cos, Tan)")
      appendLine("Total Durasi Video: 3 menit 45 detik")
      appendLine("Narator Utama: Suara Laki-laki Tenang & Jelas (Bahasa Indonesia + Subtitle ID)")
      appendLine()
      appendLine("=== BAGIAN 1: NASKAH LENGKAP & STORYBOARD VIDEO ===")
      scenes.forEach { scene ->
        appendLine()
        appendLine("Adegan ${scene.id} (${scene.timeRangeLabel}) — ${scene.title}")
        appendLine("Narasi Guru (VO): ${scene.narrationId}")
        appendLine("Visual & Animasi: ${scene.visualAnimationDesc}")
        appendLine("Prompt Generator Video (EN): ${scene.videoGeneratorPromptEn}")
        appendLine("Subtitle Indonesia:")
        scene.subtitles.forEach { cue ->
          appendLine("  [${formatSeconds(cue.startSec)}–${formatSeconds(cue.endSec)}] ${cue.text}")
        }
      }
    }

  fun formatAllQuestionsMarkdown(): String =
    buildString {
      appendLine("=== BAGIAN 2: BANK SOAL LATIHAN & KUNCI JAWABAN ===")
      practiceQuestions.forEach { q ->
        appendLine()
        appendLine("Soal ${q.id} (${if (q.type == QuestionType.PILIHAN_GANDA) "Pilihan Ganda" else "Uraian"}) — ${q.topicTag}")
        appendLine(q.questionText)
        if (q.options.isNotEmpty()) {
          q.options.forEach { opt -> appendLine("  $opt") }
        }
        appendLine("Kunci Jawaban: ${q.shortAnswerKey}")
        appendLine("Pembahasan:")
        q.stepByStepSolution.forEach { step -> appendLine("  $step") }
      }
    }

  fun formatSeconds(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return "$m:${s.toString().padStart(2, '0')}"
  }
}
