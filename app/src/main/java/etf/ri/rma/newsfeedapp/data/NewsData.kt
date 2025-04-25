package etf.ri.rma.newsfeedapp.data

import etf.ri.rma.newsfeedapp.model.NewsItem

object NewsData {
    fun getAllNews(): List<NewsItem> {
        return listOf(
            NewsItem(
                id = "politika_1",
                title = "Nova vlada preuzima vlast",
                snippet = "Nova koalicijska vlada obećava reforme u obrazovanju i zdravstvu.",
                imageUrl = null,
                category = "Politika",
                isFeatured = true,
                source = "Politika Today",
                publishedDate = "12-02-2025"
            ),
            NewsItem(
                id = "politika_2",
                title = "Prosvjedi zbog poreznih reforma",
                snippet = "Građani nezadovoljni novim poreznim zakonima izlaze na ulice.",
                imageUrl = null,
                category = "Politika",
                isFeatured = false,
                source = "Glas naroda",
                publishedDate = "11-04-2024"
            ),
            NewsItem(
                id = "politika_3",
                title = "Lider oporbe izdao novi plan",
                snippet = "Oporba predstavlja detaljan plan za poboljšanje gospodarstva.",
                imageUrl = null,
                category = "Politika",
                isFeatured = true,
                source = "Jutarnji list",
                publishedDate = "10-01-2024"
            ),
            NewsItem(
                id = "politika_4",
                title = "Premijer najavio nove mjere",
                snippet = "Premijer je najavio nove ekonomske mjere za oporavak zemlje.",
                imageUrl = null,
                category = "Politika",
                isFeatured = false,
                source = "Dnevnik",
                publishedDate = "09-04-2025"
            ),
            NewsItem(
                id = "politika_5",
                title = "Stranke dogovorile koaliciju",
                snippet = "Nakon intenzivnih pregovora, stranke okupljene oko 'Trojke' i HDZ-a postigle su dogovor o formiranju nove vlade u Federaciji Bosne i Hercegovine.",
                imageUrl = null,
                category = "Politika",
                isFeatured = false,
                source = "Preporod.info",
                publishedDate = "12-04-2025"
            ),
            NewsItem(
                id = "politika_6",
                title = "Stranke su se dogovorile oko bankovnih proračuna",
                snippet = "Nakon dugih pregovora, stranke su postigle dogovor o tome ko će upravljati bankama.",
                imageUrl = null,
                category = "Politika",
                isFeatured = true,
                source = "Dnevnik",
                publishedDate = "08-04-2025"
            ),
            NewsItem(
                id = "politika_7",
                title = "Zakon o radu izaziva podjele",
                snippet = "Novi prijedlog zakona o radu izaziva reakcije sindikata i poslodavaca.",
                imageUrl = null,
                category = "Politika",
                isFeatured = false,
                source = "Ekonomski forum",
                publishedDate = "07-04-2024"
            ),
            NewsItem(
                id = "politika_8",
                title = "Predsjednik u posjeti EU",
                snippet = "Predsjednik države započinje trodnevnu posjetu Europskoj uniji.",
                imageUrl = null,
                category = "Politika",
                isFeatured = false,
                source = "Diplomatski pregled",
                publishedDate = "06-04-2025"
            ),
            NewsItem(
                id = "politika_9",
                title = "Obilježena godišnjica neovisnosti",
                snippet = "Svečane manifestacije povodom 30. godišnjice neovisnosti države.",
                imageUrl = null,
                category = "Politika",
                isFeatured = false,
                source = "Povijest i tradicija",
                publishedDate = "05-04-2025"
            ),
            NewsItem(
                id = "politika_10",
                title = "Analiza parlamentarnih izbora",
                snippet = "Stručnjaci analiziraju rezultate posljednjih parlamentarnih izbora.",
                imageUrl = null,
                category = "Politika",
                isFeatured = false,
                source = "Izborna komisija",
                publishedDate = "04-04-2024"
            ),
            NewsItem(
                id = "sport_1",
                title = "Nogometna reprezentacija na pripremama",
                snippet = "Reprezentacija se priprema za nadolazeće kvalifikacijske utakmice.",
                imageUrl = null,
                category = "Sport",
                isFeatured = true,
                source = "Sportski dnevnik",
                publishedDate = "12-04-2025"
            ),
            NewsItem(
                id = "sport_2",
                title = "Košarkaši osvojili regionalnu ligu",
                snippet = "Pobjedom u finalu, košarkaši donose trofej u domovinu.",
                imageUrl = null,
                category = "Sport",
                isFeatured = false,
                source = "Košarkaški savez",
                publishedDate = "11-04-2025"
            ),
            NewsItem(
                id = "sport_3",
                title = "Atletičari na svjetskom prvenstvu",
                snippet = "Naši atletičari nastupaju na svjetskom prvenstvu u Pekingu.",
                imageUrl = null,
                category = "Sport",
                isFeatured = true,
                source = "Atletski savez",
                publishedDate = "10-04-2025"
            ),
            NewsItem(
                id = "sport_4",
                title = "Maratonac postavio novi rekord",
                snippet = "Trkač je oborio nacionalni rekord na maratonu u Beču.",
                imageUrl = null,
                category = "Sport",
                isFeatured = false,
                source = "Rekordi sporta",
                publishedDate = "09-04-2025"
            ),
            NewsItem(
                id = "sport_5",
                title = "Skijaši završili sezonu",
                snippet = "Skijaši su uspješno završili sezonu s nekoliko medalja.",
                imageUrl = null,
                category = "Sport",
                isFeatured = false,
                source = "Zimski sportovi",
                publishedDate = "08-04-2024"
            ),
            NewsItem(
                id = "sport_6",
                title = "Rukometaši na pripremama",
                snippet = "Rukometna reprezentacija trenira za predstojeće kvalifikacije.",
                imageUrl = null,
                category = "Sport",
                isFeatured = false,
                source = "Rukometni savez",
                publishedDate = "07-04-2025"
            ),
            NewsItem(
                id = "sport_7",
                title = "Jedriličari osvojili regatu",
                snippet = "Ekipa je pobijedila na međunarodnoj regati u Italiji.",
                imageUrl = null,
                category = "Sport",
                isFeatured = true,
                source = "Jedriličarski klub",
                publishedDate = "06-04-2025"
            ),
            NewsItem(
                id = "sport_8",
                title = "Odbojkašice u finalu kupa",
                snippet = "Ženska odbojkaška ekipa izborila finale nacionalnog kupa.",
                imageUrl = null,
                category = "Sport",
                isFeatured = false,
                source = "Odbojkaški savez",
                publishedDate = "05-04-2025"
            ),
            NewsItem(
                id = "sport_9",
                title = "Fudbaleri na prijateljskom turniru",
                snippet = "Reprezentacija sudjeluje na turniru u Francuskoj.",
                imageUrl = null,
                category = "Sport",
                isFeatured = false,
                source = "Fudbalski savez",
                publishedDate = "04-04-2025"
            ),
            NewsItem(
                id = "sport_10",
                title = "Sportski centar otvoren u gradu",
                snippet = "Grad je dobio novi moderan sportski kompleks za sve uzraste.",
                imageUrl = null,
                category = "Sport",
                isFeatured = false,
                source = "Gradske vijesti",
                publishedDate = "03-04-2023"
            ),
            NewsItem(
                id = "nauka_1",
                title = "Otkriće nove planete izvan Sunčevog sistema",
                snippet = "Astronomi su otkrili planetu sličnu Zemlji u susjednoj galaksiji.",
                imageUrl = null,
                category = "Nauka/Tehnologija",
                isFeatured = true,
                source = "Znanstveni magazin",
                publishedDate = "12-02-2025"
            ),
            NewsItem(
                id = "nauka_2",
                title = "Napredak u liječenju raka",
                snippet = "Nova terapija pokazuje obećavajuće rezultate u liječenju različitih tipova raka.",
                imageUrl = null,
                category = "Nauka/Tehnologija",
                isFeatured = false,
                source = "Medicinski časopis",
                publishedDate = "11-03-2024"
            ),
            NewsItem(
                id = "nauka_3",
                title = "Razvoj umjetničke inteligencije",
                snippet = "Istraživači razvijaju nove modele za poboljšanje umjetničke inteligencije.",
                imageUrl = null,
                category = "Nauka/Tehnologija",
                isFeatured = true,
                source = "AI Today",
                publishedDate = "10-04-2024"
            ),
            NewsItem(
                id = "nauka_4",
                title = "Nova otkrića u genetici",
                snippet = "Genetičari su napravili važan korak u razumijevanju ljudskog genoma.",
                imageUrl = null,
                category = "Nauka/Tehnologija",
                isFeatured = false,
                source = "Genetika",
                publishedDate = "09-04-2025"
            ),
            NewsItem(
                id = "nauka_5",
                title = "Razvoj kvantnih računala",
                snippet = "Stručnjaci rade na razvoju kvantnih računala koja će promijeniti tehnologiju.",
                imageUrl = null,
                category = "Nauka/Tehnologija",
                isFeatured = false,
                source = "Tehnološki magazin",
                publishedDate = "08-04-2025"
            ),
            NewsItem(
                id = "nauka_6",
                title = "Novi materijali za superkondenzatore",
                snippet = "Znanstvenici su otkrili nove materijale koji mogu poboljšati učinkovitost superkondenzatora.",
                imageUrl = null,
                category = "Nauka/Tehnologija",
                isFeatured = true,
                source = "Materijali i tehnologija",
                publishedDate = "07-04-2025"
            )
        )
    }
}
