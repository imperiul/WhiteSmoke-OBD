package si.whitesmoke.obd.platform

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.ByteArrayOutputStream
import si.whitesmoke.obd.health.PdfCanvas
import si.whitesmoke.obd.health.ReportPdf

/** Risanje poročila PDF z vgrajenim PdfDocument (brez dodatnih knjižnic). */
class AndroidPdf : PdfCanvas {
    private val doc = PdfDocument()
    private var page: PdfDocument.Page? = null
    private var pages = 0
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun render(draw: (PdfCanvas) -> Unit): ByteArray = try {
        draw(this)
        page?.let { doc.finishPage(it) }
        ByteArrayOutputStream().also { doc.writeTo(it) }.toByteArray()
    } finally { doc.close() }

    override fun newPage() {
        page?.let { doc.finishPage(it) }
        page = doc.startPage(PdfDocument.PageInfo.Builder(ReportPdf.W.toInt(), ReportPdf.H.toInt(), ++pages).create())
    }

    private fun style(size: Float, bold: Boolean) = paint.apply {
        textSize = size
        typeface = Typeface.create(Typeface.SANS_SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    override fun width(text: String, size: Float, bold: Boolean) = style(size, bold).measureText(text)

    override fun text(text: String, x: Float, y: Float, size: Float, bold: Boolean, color: Int) {
        page?.canvas?.drawText(text, x, y, style(size, bold).apply { this.color = OPAQUE or color })
    }

    override fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Int) {
        page?.canvas?.drawLine(x1, y1, x2, y2, paint.apply { this.color = OPAQUE or color; strokeWidth = 0.7f })
    }

    private companion object { const val OPAQUE = 0xFF shl 24 }
}
