package etf.ri.rma.newsfeedapp.data

object FilterData {
    val categories = listOf("Politika", "Sport", "Nauka/Tehnologija", "Magazin", "Sve")

    val categoryTags = mapOf(
        "Politika" to "filter_chip_pol",
        "Sport" to "filter_chip_spo",
        "Nauka/Tehnologija" to "filter_chip_sci",
        "Magazin" to "filter_chip_none",
        "Sve" to "filter_chip_all"
    )
}