package ba.rmas.novcanik.logic

import ba.rmas.novcanik.model.Expense
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import kotlin.math.floor

/** KM je vezana za euro fiksnim kursom i nije na listi ECB-a. */
const val KM_PER_EUR = 1.95583

val SUPPORTED_CURRENCIES = listOf("KM", "EUR", "USD", "CHF", "GBP", "HUF", "CZK", "TRY")

enum class Category(val label: String) {
    FOOD("Hrana"),
    TRANSPORT("Prevoz"),
    LODGING("Smještaj"),
    TICKETS("Ulaznice"),
    OTHER("Ostalo"),
}

enum class DisplayCurrency(val code: String) { KM("KM"), EUR("EUR") }

enum class ExpenseSort(val label: String) { NEWEST("Najnoviji prvo"), LARGEST("Najveći iznos prvo") }

/** Rezultat čitanja iznosa iz teksta. */
sealed interface AmountInput {
    data class Valid(val minor: Int) : AmountInput
    data class Invalid(val message: String) : AmountInput
}

data class Totals(
    /** Ukupno u valuti prikaza, ili null ako za neki trošak nema kursa. */
    val total: Int?,
    /** Zbir po kategoriji, samo kategorije koje imaju troškove (i koje se mogu preračunati). */
    val byCategory: Map<Category, Int>,
)

/**
 * Sva pravila aplikacije. Čist Kotlin: nema Android ni Compose importa, pa se testira unit testovima.
 */
object MoneyLogic {

    private val amountPattern = Regex("""^\d+([.,]\d{1,2})?$""")
    private const val MAX_MINOR = 10_000_000

    fun parseAmount(text: String): AmountInput {
        val t = text.trim()
        if (t.isEmpty()) return AmountInput.Invalid("Upišite iznos")
        if (!amountPattern.matches(t)) return AmountInput.Invalid("Neispravan iznos")
        val parts = t.replace(',', '.').split('.')
        val whole = parts[0].toLongOrNull() ?: return AmountInput.Invalid("Neispravan iznos")
        val fraction = parts.getOrNull(1)?.padEnd(2, '0')?.toInt() ?: 0
        val minor = whole * 100 + fraction
        if (minor <= 0) return AmountInput.Invalid("Iznos mora biti veći od 0")
        if (minor > MAX_MINOR) return AmountInput.Invalid("Najviše 100000,00")
        return AmountInput.Valid(minor.toInt())
    }

    /** Zaokruživanje na najbliži cijeli broj, pola naviše. */
    fun roundHalfUp(value: Double): Int = floor(value + 0.5).toInt()

    /** Dodaje EUR i KM (fiksni kurs) na kurseve s API-ja i zadržava samo podržane valute. */
    fun withFixedRates(apiRates: Map<String, Double>): Map<String, Double> =
        apiRates.filterKeys { it in SUPPORTED_CURRENCIES } + mapOf("EUR" to 1.0, "KM" to KM_PER_EUR)

    /**
     * Preračunava iznos (u najmanjoj jedinici) iz jedne valute u drugu preko eura.
     * Rezultat se odmah zaokružuje na fening/cent, pola naviše. Null ako nema kursa.
     */
    fun convert(minor: Int, from: String, to: String, perEur: Map<String, Double>): Int? {
        if (from == to) return minor
        val fromRate = perEur[from] ?: return null
        val toRate = perEur[to] ?: return null
        return (minor / fromRate * toRate).toInt()
    }

    fun categoryOf(expense: Expense): Category =
        Category.entries.find { it.name == expense.category } ?: Category.OTHER

    /** Ukupno je zbir već zaokruženih iznosa troškova, a ne preračunati zbir. */
    fun totals(expenses: List<Expense>, target: String, perEur: Map<String, Double>): Totals {
        var total: Int? = 0
        val byCategory = linkedMapOf<Category, Int>()
        for (e in expenses) {
            val converted = convert(e.amountMinor, e.currency, target, perEur)
            if (converted == null) {
                total = null
                continue
            }
            total = total?.plus(converted)
            val c = categoryOf(e)
            byCategory[c] = (byCategory[c] ?: 0) + converted
        }
        val ordered = Category.entries.filter { it in byCategory }.associateWith { byCategory.getValue(it) }
        return Totals(total, ordered)
    }

    fun sortExpenses(
        expenses: List<Expense>,
        sort: ExpenseSort,
        target: String,
        perEur: Map<String, Double>,
    ): List<Expense> = when (sort) {
        ExpenseSort.NEWEST -> expenses.sortedWith(
            compareByDescending<Expense> { it.date }.thenByDescending { it.createdAt }
        )
        ExpenseSort.LARGEST -> expenses.sortedByDescending { convert(it.amountMinor, it.currency, target, perEur) ?: -1 }
    }

    /** 3850000, "HUF" -> "38500,00 HUF" (decimalni zarez, bez razdvajanja hiljada). */
    fun format(minor: Int, currency: String): String =
        "${minor / 100},${(minor % 100).toString().padStart(2, '0')} $currency"

    /** Iznos za polje za unos: 1250 -> "12,50". */
    fun toInput(minor: Int): String = "${minor / 100},${(minor % 100).toString().padStart(2, '0')}"

    private val inputDate = DateTimeFormatter.ofPattern("d.M.yyyy")
    private val shortDate = DateTimeFormatter.ofPattern("dd.MM.")
    private val longDate = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    /** "3.7.2026" ili "03.07.2026" -> "2026-07-03"; null ako datum nije ispravan. */
    fun parseDate(text: String): String? = try {
        LocalDate.parse(text.trim().trimEnd('.'), inputDate).toString()
    } catch (e: DateTimeParseException) {
        null
    }

    fun formatDateShort(isoDate: String): String = runCatching { LocalDate.parse(isoDate).format(shortDate) }.getOrDefault(isoDate)

    fun formatDateLong(isoDate: String): String = runCatching { LocalDate.parse(isoDate).format(longDate) }.getOrDefault(isoDate)
}
