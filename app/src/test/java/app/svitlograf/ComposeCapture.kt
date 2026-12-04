@file:OptIn(InternalComposeUiApi::class)

package app.svitlograf

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.view.View.MeasureSpec
import android.view.ViewGroup
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import org.robolectric.Shadows.shadowOf
import java.io.File

fun composeRoot(v: View): ViewRootForTest? = when (v) {
    is ViewRootForTest -> v
    is ViewGroup -> (0 until v.childCount).firstNotNullOfOrNull { composeRoot(v.getChildAt(it)) }
    else -> null
}

fun semanticsNodes(act: Activity): List<SemanticsNode> {
    val root = composeRoot(act.window.decorView)?.semanticsOwner?.unmergedRootSemanticsNode ?: return emptyList()
    fun walk(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap(::walk)
    return walk(root)
}

fun texts(act: Activity): List<String> = semanticsNodes(act).flatMap { n ->
    n.config.getOrNull(SemanticsProperties.Text)?.map { it.text }.orEmpty()
}

fun maxScroll(act: Activity): Int = semanticsNodes(act).mapNotNull { n ->
    n.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)?.maxValue?.invoke()
}.maxOrNull()?.toInt() ?: 0

/** Two passes: lay out at screen height to read the scroll range, then at screen height + range and draw it all. */
fun captureFull(act: Activity, file: File) {
    val decor = act.window.decorView
    val dm = act.resources.displayMetrics
    val w = dm.widthPixels
    val h = dm.heightPixels
    fun lay(height: Int) {
        decor.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY))
        decor.layout(0, 0, w, height)
        shadowOf(Looper.getMainLooper()).idle()
    }
    lay(h)
    val full = (h + maxScroll(act)).coerceAtMost(12000)
    lay(full)
    lay(full)
    val bmp = Bitmap.createBitmap(w, full, Bitmap.Config.ARGB_8888)
    decor.draw(Canvas(bmp))
    file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
}
