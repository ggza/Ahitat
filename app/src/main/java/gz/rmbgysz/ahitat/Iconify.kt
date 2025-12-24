package gz.rmbgysz.ahitat

import android.content.Context
import android.widget.TextView
import gz.rmbgysz.ahitat.internal.IconFontDescriptorWrapper
import gz.rmbgysz.ahitat.internal.ParsingUtil

object Iconify {
    /** List of icon font descriptors  */
    private val iconFontDescriptors: MutableList<IconFontDescriptorWrapper?> =
        ArrayList()

    /**
     * Add support for a new icon font.
     * @param iconFontDescriptor The IconDescriptor holding the ttf file reference and its mappings.
     * @return An initializer instance for chain calls.
     */
    fun with(iconFontDescriptor: IconFontDescriptor): IconifyInitializer {
        return IconifyInitializer(iconFontDescriptor)
    }

    private fun addIconFontDescriptor(iconFontDescriptor: IconFontDescriptor) {
        // Prevent duplicates

        for (wrapper in iconFontDescriptors) {
            if (wrapper != null && wrapper.iconFontDescriptor.ttfFileName()
                == iconFontDescriptor.ttfFileName()
            ) {
                return
            }
        }

        // Add to the list
        iconFontDescriptors.add(IconFontDescriptorWrapper(iconFontDescriptor))
    }

    @JvmStatic
    @JvmOverloads
    fun compute(context: Context?, text: CharSequence?, target: TextView? = null): CharSequence? {
        
        return ParsingUtil.parse(context,
            iconFontDescriptors, text, target)
    }

    /**
     * Allows chain calls on [Iconify.with].
     */
    class IconifyInitializer(iconFontDescriptor: IconFontDescriptor) {
        init {
            addIconFontDescriptor(iconFontDescriptor)
        }

    }
}
