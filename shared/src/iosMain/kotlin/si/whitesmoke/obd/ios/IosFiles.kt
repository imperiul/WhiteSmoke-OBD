@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package si.whitesmoke.obd.ios

import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGContextAddLineToPoint
import platform.CoreGraphics.CGContextMoveToPoint
import platform.CoreGraphics.CGContextSetLineWidth
import platform.CoreGraphics.CGContextSetRGBStrokeColor
import platform.CoreGraphics.CGContextStrokePath
import platform.CoreGraphics.CGPointMake
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSData
import platform.Foundation.NSMutableData
import platform.Foundation.NSString
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfURL
import platform.Foundation.writeToFile
import platform.UIKit.NSFontAttributeName
import platform.UIKit.NSForegroundColorAttributeName
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIColor
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIFont
import platform.UIKit.UIGraphicsBeginPDFContextToData
import platform.UIKit.UIGraphicsBeginPDFPage
import platform.UIKit.UIGraphicsEndPDFContext
import platform.UIKit.UIGraphicsGetCurrentContext
import platform.UIKit.drawAtPoint
import platform.UIKit.sizeWithAttributes
import platform.UniformTypeIdentifiers.UTTypeItem
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationPresentationOptionBanner
import platform.UserNotifications.UNNotificationPresentationOptionSound
import platform.UserNotifications.UNNotificationPresentationOptions
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.UserNotifications.UNUserNotificationCenterDelegateProtocol
import platform.darwin.NSObject
import si.whitesmoke.obd.data.Backup
import si.whitesmoke.obd.health.PdfCanvas
import si.whitesmoke.obd.health.ReportPdf

/** Okno za deljenje (tudi »Shrani v Datoteke«); [onDone] ob uspehu ali napaki, ne ob preklicu. */
internal fun shareBytes(name: String, bytes: ByteArray, onDone: (Boolean) -> Unit = {}): Boolean {
    val path = NSTemporaryDirectory() + name.replace(Regex("[^A-Za-z0-9._-]"), "_")
    if (!bytes.toNSData().writeToFile(path, atomically = true)) return false
    val host = topViewController() ?: return false
    val vc = UIActivityViewController(activityItems = listOf(NSURL.fileURLWithPath(path)), applicationActivities = null)
    vc.completionWithItemsHandler = { _, completed, _, error -> if (completed) onDone(true) else if (error != null) onDone(false) }
    host.presentViewController(vc, animated = true, completion = null)
    return true
}

/** Risanje poročila PDF z UIKit (brez dodatnih knjižnic). */
internal class IosPdf : PdfCanvas {
    fun render(draw: (PdfCanvas) -> Unit): ByteArray {
        val data = NSMutableData()
        UIGraphicsBeginPDFContextToData(data, CGRectMake(0.0, 0.0, ReportPdf.W.toDouble(), ReportPdf.H.toDouble()), null)
        try { draw(this) } finally { UIGraphicsEndPDFContext() }
        return data.toByteArray()
    }

    private fun font(size: Float, bold: Boolean) = if (bold) UIFont.boldSystemFontOfSize(size.toDouble()) else UIFont.systemFontOfSize(size.toDouble())
    private fun part(c: Int, shift: Int) = ((c shr shift) and 0xFF) / 255.0

    override fun newPage() = UIGraphicsBeginPDFPage()

    @Suppress("CAST_NEVER_SUCCEEDS")
    override fun width(text: String, size: Float, bold: Boolean): Float =
        (text as NSString).sizeWithAttributes(mapOf<Any?, Any?>(NSFontAttributeName to font(size, bold))).useContents { width.toFloat() }

    @Suppress("CAST_NEVER_SUCCEEDS")
    override fun text(text: String, x: Float, y: Float, size: Float, bold: Boolean, color: Int) {
        val f = font(size, bold)
        val c = UIColor(red = part(color, 16), green = part(color, 8), blue = part(color, 0), alpha = 1.0)
        (text as NSString).drawAtPoint(CGPointMake(x.toDouble(), y - f.ascender), mapOf<Any?, Any?>(NSFontAttributeName to f, NSForegroundColorAttributeName to c))
    }

    override fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Int) {
        val ctx = UIGraphicsGetCurrentContext() ?: return
        CGContextSetRGBStrokeColor(ctx, part(color, 16), part(color, 8), part(color, 0), 1.0)
        CGContextSetLineWidth(ctx, 0.7)
        CGContextMoveToPoint(ctx, x1.toDouble(), y1.toDouble())
        CGContextAddLineToPoint(ctx, x2.toDouble(), y2.toDouble())
        CGContextStrokePath(ctx)
    }
}

/** Izbira datoteke z varnostno kopijo; referenca ostane živa, dokler je okno odprto (UIKit drži delegata šibko). */
internal object TextPicker {
    private var delegate: PickDelegate? = null

    fun open(onText: (String?) -> Unit) {
        val host = topViewController() ?: return onText(null)
        val d = PickDelegate { url -> delegate = null; onText(read(url)) }
        delegate = d
        val vc = UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeItem), asCopy = true)
        vc.delegate = d
        host.presentViewController(vc, animated = true, completion = null)
    }

    private fun read(url: NSURL): String? {
        val data = NSData.dataWithContentsOfURL(url) ?: return null
        if (data.length.toLong() !in 1..Backup.MAX_CHARS.toLong()) return null
        return data.toByteArray().decodeToString()
    }
}

private class PickDelegate(private val onPick: (NSURL) -> Unit) : NSObject(), UIDocumentPickerDelegateProtocol {
    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        (didPickDocumentsAtURLs.firstOrNull() as? NSURL)?.let(onPick)
    }
}

/** Obvestila iPhona ob nevarni vrednosti (FS-OZD-02). */
internal object IosNotifications {
    private val delegate = ShowInFront()

    fun request() {
        val c = UNUserNotificationCenter.currentNotificationCenter()
        c.delegate = delegate
        c.requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { _, _ -> }
    }

    fun show(title: String, text: String) {
        val content = UNMutableNotificationContent().apply {
            setTitle(title); setBody(text); setSound(UNNotificationSound.defaultSound)
        }
        UNUserNotificationCenter.currentNotificationCenter()
            .addNotificationRequest(UNNotificationRequest.requestWithIdentifier("alert-" + title.hashCode(), content, null), null)
    }
}

/** Obvestilo se pokaže in oglasi tudi, ko je aplikacija odprta. */
private class ShowInFront : NSObject(), UNUserNotificationCenterDelegateProtocol {
    override fun userNotificationCenter(
        center: UNUserNotificationCenter, willPresentNotification: UNNotification,
        withCompletionHandler: (UNNotificationPresentationOptions) -> Unit,
    ) = withCompletionHandler(UNNotificationPresentationOptionBanner or UNNotificationPresentationOptionSound)
}
