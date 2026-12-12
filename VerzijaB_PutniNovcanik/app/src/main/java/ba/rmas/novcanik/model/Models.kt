package ba.rmas.novcanik.model

/**
 * Jedan trošak, onako kako je plaćen: iznos je u najmanjoj jedinici valute (centi, feninzi, filiri…),
 * npr. 38500,00 HUF = 3850000. Ne čuva se preračunat iznos.
 * Prazne default vrijednosti trebaju Firestoreu za toObject().
 */
data class Expense(
    val id: String = "",
    val description: String = "",
    val amountMinor: Int = 0,
    val currency: String = "KM",
    val category: String = "OTHER",
    val date: String = "",
    val createdAt: Long = 0,
)

/**
 * Kursna lista: koliko jedinica valute vrijedi 1 EUR (npr. HUF -> 410.0).
 * [date] je datum kursa ECB-a, ili null ako kursna lista još nije preuzeta.
 */
data class RatesSnapshot(
    val perEur: Map<String, Double>,
    val date: String?,
    val fetchedAt: Long?,
)
