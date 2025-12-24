package gz.rmbgysz.ahitat

class AhitatIconModule : IconFontDescriptor {
    override fun ttfFileName(): String {
        return "ahitaticon.ttf"
    }

    override fun characters(): Array<AhitatIconIcons> {
        return AhitatIconIcons.entries.toTypedArray()
    }
}
