package ba.rmas.novcanik

import ba.rmas.novcanik.logic.AmountInput
import ba.rmas.novcanik.logic.Category
import ba.rmas.novcanik.logic.ExpenseSort
import ba.rmas.novcanik.logic.MoneyLogic
import ba.rmas.novcanik.model.Expense
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Referentni primjeri iz uputa (poglavlje "Referentni primjeri, verzija B"). Kursevi su fiksni. */
class MoneyLogicTest {

    private val rates = MoneyLogic.withFixedRates(
        mapOf("USD" to 1.05, "CHF" to 0.94, "GBP" to 0.835, "HUF" to 410.0, "TRY" to 36.50)
    )

    private val b1 = Expense("b1", "Gorivo, Sarajevo", 6000, "KM", Category.TRANSPORT.name, "2026-07-01", 1)
    private val b2 = Expense("b2", "Kafa i kolač, Beč", 420, "EUR", Category.FOOD.name, "2026-07-02", 2)
    private val b3 = Expense("b3", "Hostel, Budimpešta", 3850000, "HUF", Category.LODGING.name, "2026-07-03", 3)
    private val b4 = Expense("b4", "Voz Zürich–Luzern", 2340, "CHF", Category.TRANSPORT.name, "2026-07-06", 4)
    private val b5 = Expense("b5", "Muzej, London", 1500, "GBP", Category.TICKETS.name, "2026-07-09", 5)
    private val b6 = Expense("b6", "Döner, Beč", 700, "EUR", Category.FOOD.name, "2026-07-12", 6)
    private val all = listOf(b1, b2, b3, b4, b5, b6)

    private fun km(e: Expense) = MoneyLogic.convert(e.amountMinor, e.currency, "KM", rates)
    private fun eur(e: Expense) = MoneyLogic.convert(e.amountMinor, e.currency, "EUR", rates)

    @Test fun pojedinacniTroskovi_uKM() = assertEquals(listOf(6000, 821, 18366, 4869, 3513, 1369), all.map { km(it) })

    @Test fun pojedinacniTroskovi_uEUR() = assertEquals(listOf(3068, 420, 9390, 2489, 1796, 700), all.map { eur(it) })

    @Test fun zbirno_KM() {
        val t = MoneyLogic.totals(all, "KM", rates)
        assertEquals(34938, t.total)
        assertEquals(
            mapOf(Category.FOOD to 2190, Category.TRANSPORT to 10869, Category.LODGING to 18366, Category.TICKETS to 3513),
            t.byCategory,
        )
    }

    @Test fun zbirno_EUR_jeZbirZaokruzenihIznosa() {
        val t = MoneyLogic.totals(all, "EUR", rates)
        assertEquals(17863, t.total)
        assertEquals(
            mapOf(Category.FOOD to 1120, Category.TRANSPORT to 5557, Category.LODGING to 9390, Category.TICKETS to 1796),
            t.byCategory,
        )
    }

    @Test fun granicniSlucajevi() {
        assertEquals(2, MoneyLogic.convert(1, "EUR", "KM", rates))
        assertEquals(186, MoneyLogic.convert(100, "USD", "KM", rates))
        assertEquals(536, MoneyLogic.convert(10000, "TRY", "KM", rates))
        assertEquals(0, MoneyLogic.convert(99, "HUF", "KM", rates))
    }

    @Test fun bezKursa_ukupnoNull() {
        val onlyFixed = MoneyLogic.withFixedRates(emptyMap())
        assertEquals(null, MoneyLogic.totals(listOf(b1, b3), "KM", onlyFixed).total)
        assertEquals(6000, MoneyLogic.totals(listOf(b1), "KM", onlyFixed).total)
    }

    @Test fun sortiranje_najnovijiPrvo() = assertEquals(
        listOf("b6", "b5", "b4", "b3", "b2", "b1"),
        MoneyLogic.sortExpenses(all, ExpenseSort.NEWEST, "KM", rates).map { it.id },
    )

    @Test fun sortiranje_najveciIznosPrvo() = assertEquals(
        listOf("b3", "b1", "b4", "b5", "b6", "b2"),
        MoneyLogic.sortExpenses(all, ExpenseSort.LARGEST, "KM", rates).map { it.id },
    )

    @Test fun unosIznosa_ispravan() {
        assertEquals(AmountInput.Valid(1250), MoneyLogic.parseAmount("12,5"))
        assertEquals(AmountInput.Valid(1250), MoneyLogic.parseAmount("12.50"))
        assertEquals(AmountInput.Valid(300), MoneyLogic.parseAmount("3"))
        assertEquals(AmountInput.Valid(10_000_000), MoneyLogic.parseAmount("100000"))
    }

    @Test fun unosIznosa_neispravan() {
        listOf("0", "12,345", "1.2.3", "12,5a", "100000,01", "", "  ").forEach {
            assertTrue("\"$it\" ne smije biti ispravan", MoneyLogic.parseAmount(it) is AmountInput.Invalid)
        }
    }

    @Test fun formatiranje() {
        assertEquals("38500,00 HUF", MoneyLogic.format(3850000, "HUF"))
        assertEquals("183,66 KM", MoneyLogic.format(18366, "KM"))
        assertEquals("0,02 KM", MoneyLogic.format(2, "KM"))
    }
}
