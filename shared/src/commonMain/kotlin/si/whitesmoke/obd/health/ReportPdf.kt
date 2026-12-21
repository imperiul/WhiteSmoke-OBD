package si.whitesmoke.obd.health

/** Preprosta risalna podlaga za PDF, ki jo da telefon (Android PdfDocument, iPhone UIGraphics); enote so točke (1/72 palca). */
interface PdfCanvas {
    fun newPage()
    fun width(text: String, size: Float, bold: Boolean): Float
    /** [y] = osnovna črta besedila; [color] = 0xRRGGBB */
    fun text(text: String, x: Float, y: Float, size: Float, bold: Boolean, color: Int)
    fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Int)
}

class ReportRow(val label: String, val value: String? = null)
class ReportSection(val title: String, val rows: List<ReportRow>)
class ReportDoc(val title: String, val subtitle: List<String>, val sections: List<ReportSection>, val footer: String)

/** Postavitev poročila na strani A4 (FS-POR-01): naslov, razdelki, vrstice s prelomom besed, noga s številko strani. */
object ReportPdf {
    const val W = 595f
    const val H = 842f
    private const val M = 48f
    private const val BOTTOM = H - 60f
    private const val INK = 0x1B1F23
    private const val GREY = 0x5B6168
    private const val STEEL = 0x2B4A5E
    private const val RULE = 0xC9CFD4

    /** Prelomi besedilo na širino [max]; predolga beseda se razreže. */
    fun wrap(c: PdfCanvas, s: String, size: Float, bold: Boolean, max: Float): List<String> {
        val out = mutableListOf<String>()
        for (para in s.split('\n')) {
            var line = ""
            for (word in para.split(' ')) {
                var w = word
                val joined = if (line.isEmpty()) w else "$line $w"
                if (c.width(joined, size, bold) <= max) { line = joined; continue }
                if (line.isNotEmpty()) { out += line; line = "" }
                while (c.width(w, size, bold) > max && w.length > 1) {
                    var n = w.length
                    while (n > 1 && c.width(w.take(n), size, bold) > max) n--
                    out += w.take(n); w = w.drop(n)
                }
                line = w
            }
            out += line
        }
        return out
    }

    /** Nariše poročilo in vrne število strani. */
    fun draw(c: PdfCanvas, d: ReportDoc): Int {
        var page = 0
        var y = 0f
        fun start() {
            page++
            c.newPage()
            c.line(M, H - 44f, W - M, H - 44f, RULE)
            val n = page.toString()
            c.text(n, W - M - c.width(n, 8f, false), H - 30f, 8f, false, GREY)
            wrap(c, d.footer, 8f, false, W - 2 * M - 30f).take(1).forEach { c.text(it, M, H - 30f, 8f, false, GREY) }
            y = M + 12f
        }
        fun need(h: Float) { if (y + h > BOTTOM) start() }
        start()
        wrap(c, d.title, 20f, true, W - 2 * M).forEach { c.text(it, M, y + 8f, 20f, true, STEEL); y += 24f }
        d.subtitle.forEach { s -> wrap(c, s, 10f, false, W - 2 * M).forEach { need(14f); c.text(it, M, y + 4f, 10f, false, GREY); y += 14f } }
        for (s in d.sections) {
            need(58f) // naslov razdelka ne ostane sam na dnu strani
            y += 18f
            c.text(s.title, M, y, 12f, true, STEEL)
            c.line(M, y + 5f, W - M, y + 5f, RULE)
            y += 20f
            for (r in s.rows) {
                val split = r.value != null
                val left = wrap(c, r.label, 10f, false, if (split) 250f else W - 2 * M)
                val right = r.value?.let { wrap(c, it, 10f, true, W - 2 * M - 262f) }.orEmpty()
                for (i in 0 until maxOf(left.size, right.size)) {
                    need(14f)
                    left.getOrNull(i)?.let { c.text(it, M, y, 10f, false, if (split) GREY else INK) }
                    right.getOrNull(i)?.let { c.text(it, M + 262f, y, 10f, true, INK) }
                    y += 14f
                }
                y += 2f
            }
        }
        return page
    }
}
