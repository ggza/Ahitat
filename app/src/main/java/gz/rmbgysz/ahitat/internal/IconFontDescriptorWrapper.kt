package gz.rmbgysz.ahitat.internal

import android.content.Context
import android.graphics.Typeface
import gz.rmbgysz.ahitat.AhitatIconIcons
import gz.rmbgysz.ahitat.Icon
import gz.rmbgysz.ahitat.IconFontDescriptor

class IconFontDescriptorWrapper(val iconFontDescriptor: IconFontDescriptor) {
    private val iconsByKey = HashMap<String?, Icon?>()

    private var cachedTypeface: Typeface? = null

    init {
        val characters: Array<AhitatIconIcons> = iconFontDescriptor.characters()
        var i = 0
        val charactersLength = characters.size
        while (i < charactersLength) {
            val icon = characters[i]
            iconsByKey[icon.key()] = icon
            i++
        }
    }

    fun getIcon(key: String?): Icon? {
        return iconsByKey.get(key)
    }

    fun getTypeface(context: Context): Typeface? {
        if (cachedTypeface != null) return cachedTypeface
        synchronized(this) {
            if (cachedTypeface != null) return cachedTypeface
            cachedTypeface =
                Typeface.createFromAsset(context.assets, iconFontDescriptor.ttfFileName())
            return cachedTypeface
        }
    }

}
