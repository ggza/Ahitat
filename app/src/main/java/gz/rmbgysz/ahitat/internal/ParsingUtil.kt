@file:Suppress("DEPRECATION", "UNCHECKED_CAST")

package gz.rmbgysz.ahitat.internal

import android.annotation.SuppressLint
import android.content.Context
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.util.TypedValue
import android.widget.TextView
import androidx.core.view.ViewCompat.postOnAnimation
import gz.rmbgysz.ahitat.Icon
import gz.rmbgysz.ahitat.internal.HasOnViewAttachListener.OnViewAttachListener
import androidx.core.graphics.toColorInt

object ParsingUtil {
    private const val ANDROID_PACKAGE_NAME = "android"

    fun parse(
        context: Context?,
        iconFontDescriptors: MutableList<IconFontDescriptorWrapper?>,
        text: CharSequence?,
        target: TextView?
    ): CharSequence? {
        val appContext = context?.applicationContext

        // Don't do anything if text is null
        if (text == null) {
            return null
        }

        // Don't do anything if context is null
        if (appContext == null) {
            return text
        }

        // Analyse the text and replace {} blocks with the appropriate character
        // Retain all transformations in the accumulator
        val spannableBuilder = SpannableStringBuilder(text)
        recursivePrepareSpannableIndexes(
            appContext,
            text.toString(), spannableBuilder,
            iconFontDescriptors, 0
        )
        val isAnimated = hasAnimatedSpans(spannableBuilder)

        // If animated, periodically invalidate the TextView so that the
        // CustomTypefaceSpan can redraw itself
        if (isAnimated) {
            requireNotNull(target) { "You can't use \"spin\" without providing the target TextView." }
            require(target is HasOnViewAttachListener) {
                target.javaClass.getSimpleName() + " does not implement " +
                        "HasOnViewAttachListener. Please use IconTextView, IconButton or IconToggleButton."
            }

            (target as HasOnViewAttachListener).setOnViewAttachListener(object :
                OnViewAttachListener {
                var isAttached: Boolean = false

                override fun onAttach() {
                    isAttached = true
                    postOnAnimation(target, object : Runnable {
                        override fun run() {
                            if (isAttached) {
                                target.invalidate()
                                postOnAnimation(target, this)
                            }
                        }
                    })
                }

                override fun onDetach() {
                    isAttached = false
                }
            })
        } else if (target is HasOnViewAttachListener) {
            (target as HasOnViewAttachListener).setOnViewAttachListener(null)
        }

        return spannableBuilder
    }

    private fun hasAnimatedSpans(spannableBuilder: SpannableStringBuilder): Boolean {
        val spans: Array<CustomTypefaceSpan> = spannableBuilder.getSpans<CustomTypefaceSpan?>(
            0,
            spannableBuilder.length,
            CustomTypefaceSpan::class.java
        ) as Array<CustomTypefaceSpan>
        for (span in spans) {
            if (span.isAnimated) return true
        }
        return false
    }

    private fun recursivePrepareSpannableIndexes(
        context: Context,
        fullText: String?,
        text: SpannableStringBuilder,
        iconFontDescriptors: MutableList<IconFontDescriptorWrapper?>,
        start: Int
    ) {
        // Try to find a {...} in the string and extract expression from it

        var text = text
        val stringText = text.toString()
        val startIndex = stringText.indexOf("{", start)
        if (startIndex == -1) return
        val endIndex = stringText.indexOf("}", startIndex) + 1
        val expression = stringText.substring(startIndex + 1, endIndex - 1)

        // Split the expression and retrieve the icon key
        val strokes = expression.split(" ".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        val key: String = strokes[0]

        // Loop through the descriptors to find a key match
        var iconFontDescriptor: IconFontDescriptorWrapper? = null
        var icon: Icon? = null
        for (i in iconFontDescriptors.indices) {
            iconFontDescriptor = iconFontDescriptors[i]
            icon = iconFontDescriptor!!.getIcon(key)
            if (icon != null) break
        }

        // If no match, ignore and continue
        if (icon == null) {
            recursivePrepareSpannableIndexes(context, fullText, text, iconFontDescriptors, endIndex)
            return
        }

        // See if any more stroke within {} should be applied
        var iconSizePx = -1f
        var iconColor = Int.MAX_VALUE
        var iconSizeRatio = -1f
        var spin = false
        var baselineAligned = false
        for (i in 1..<strokes.size) {
            val stroke = strokes[i]

            // Look for "spin"
            if (stroke.equals("spin", ignoreCase = true)) {
                spin = true
            } else if (stroke.equals("baseline", ignoreCase = true)) {
                baselineAligned = true
            } else {
                val dp = stroke.dropLast(2).toFloat()
                if (stroke.matches("([0-9]*(\\.[0-9]*)?)dp".toRegex())) {
                    iconSizePx = dpToPx(context, dp)
                } else if (stroke.matches("([0-9]*(\\.[0-9]*)?)sp".toRegex())) {
                    iconSizePx = spToPx(context, dp)
                } else if (stroke.matches("([0-9]*)px".toRegex())) {
                    iconSizePx = stroke.dropLast(2).toInt().toFloat()
                } else if (stroke.matches("@dimen/(.*)".toRegex())) {
                    iconSizePx =
                        getPxFromDimen(context, context.packageName, stroke.substring(7))
                    require(!(iconSizePx < 0)) { "Unknown resource $stroke in \"$fullText\"" }
                } else if (stroke.matches("@android:dimen/(.*)".toRegex())) {
                    iconSizePx = getPxFromDimen(context, ANDROID_PACKAGE_NAME, stroke.substring(15))
                    require(!(iconSizePx < 0)) { "Unknown resource $stroke in \"$fullText\"" }
                } else if (stroke.matches("([0-9]*(\\.[0-9]*)?)%".toRegex())) {
                    iconSizeRatio = stroke.dropLast(1).toFloat() / 100f
                } else if (stroke.matches("#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})".toRegex())) {
                    iconColor = stroke.toColorInt()
                } else if (stroke.matches("@color/(.*)".toRegex())) {
                    iconColor =
                        getColorFromResource(context, context.packageName, stroke.substring(7))
                    require(iconColor != Int.MAX_VALUE) { "Unknown resource $stroke in \"$fullText\"" }
                } else if (stroke.matches("@android:color/(.*)".toRegex())) {
                    iconColor =
                        getColorFromResource(context, ANDROID_PACKAGE_NAME, stroke.substring(15))
                    require(iconColor != Int.MAX_VALUE) { "Unknown resource $stroke in \"$fullText\"" }
                } else {
                    throw IllegalArgumentException("Unknown expression $stroke in \"$fullText\"")
                }
            }
        }

        // Replace the character and apply the typeface
        text = text.replace(startIndex, endIndex, "" + icon.character())
        text.setSpan(
            CustomTypefaceSpan(
                icon,
                iconFontDescriptor!!.getTypeface(context),
                iconSizePx, iconSizeRatio, iconColor, spin, baselineAligned
            ),
            startIndex, startIndex + 1,
            Spanned.SPAN_INCLUSIVE_EXCLUSIVE
        )
        recursivePrepareSpannableIndexes(context, fullText, text, iconFontDescriptors, startIndex)
    }

    fun getPxFromDimen(context: Context, packageName: String?, resName: String?): Float {
        val resources = context.resources
        @SuppressLint("DiscouragedApi") val resId = resources.getIdentifier(
            resName, "dimen",
            packageName
        )
        if (resId <= 0) return -1f
        return resources.getDimension(resId)
    }

    fun getColorFromResource(context: Context, packageName: String?, resName: String?): Int {
        val resources = context.resources
        @SuppressLint("DiscouragedApi") val resId = resources.getIdentifier(
            resName, "color",
            packageName
        )
        if (resId <= 0) return Int.MAX_VALUE
        return resources.getColor(resId)
    }

    fun dpToPx(context: Context, dp: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, dp,
            context.resources.displayMetrics
        )
    }

    fun spToPx(context: Context, sp: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP, sp,
            context.resources.displayMetrics
        )
    }
}
