package gz.rmbgysz.ahitat

enum class AhitatIconIcons(var character: Char) : Icon {
    ahitat_book('\ue906'),
    ahitat_heart('\ue87d'),
    ahitat_searchbydate('\ue916'),
    ahitat_calendar('\ue24f'),
    ahitat_favourite('\ue838'),
    ahitat_help('\ue887'),
    ahitat_information('\ue88e'),
    ahitat_ujj('\ue900'),
    ahitat_locallibrary('\ue54b'),
    ahitat_actionname('\ue8b0'),
    ahitat_myshare('\ue80d'),
    ahitat_touchapp('\ue913'),
    ahitat_menu('\ue5d2'),
    ahitat_bookopenvariant('\ue901'),
    ahitat_search('\ue8fa');

    override fun key(): String {
        return name.replace('_', '-')
    }

    override fun character(): Char {
        return character
    }
}
