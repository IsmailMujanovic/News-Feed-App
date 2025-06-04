package etf.ri.rma.newsfeedapp.data

object FilterData {
    val categories = listOf("Politika", "Sport", "Nauka", "Tehnologija", "Magazin", "Sve")

    val categoryTags = mapOf(
        "Politika" to "filter_chip_pol",
        "Sport" to "filter_chip_spo",
        "Nauka" to "filter_chip_sci",
        "Tehnologija" to "filter_chip_tech",
        "Magazin" to "filter_chip_none",
        "Sve" to "filter_chip_all"
    )
}