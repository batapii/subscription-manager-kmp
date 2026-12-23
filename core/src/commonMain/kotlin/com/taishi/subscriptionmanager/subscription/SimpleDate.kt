package com.taishi.subscriptionmanager.subscription

/**
 * 年・月・日だけを持つ小さな日付値クラス。
 * 外部ライブラリ（kotlinx-datetime など）に頼らず、yyyy-MM-dd の解析と妥当性チェック、日付の計算を行う。
 * 生成時に実在する日付であることを保証する（不正な値では例外）。
 */
data class SimpleDate(val year: Int, val month: Int, val day: Int) : Comparable<SimpleDate> {

    init {
        require(isValid(year, month, day)) { "存在しない日付です: $year-$month-$day" }
    }

    override fun compareTo(other: SimpleDate): Int =
        compareValuesBy(this, other, { it.year }, { it.month }, { it.day })

    /** yyyy-MM-dd 形式の文字列にする。 */
    override fun toString(): String =
        "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"

    /** 指定した日数を加える。負の値ならその日数だけ戻る。 */
    fun plusDays(days: Int): SimpleDate = fromDayIndex(dayIndex().toLong() + days)

    /** この日の UTC 0 時を Unix エポックからのミリ秒で返す。 */
    fun toEpochMillisUtc(): Long = (dayIndex() - EPOCH_DAY_INDEX) * MILLIS_PER_DAY

    /** 1 年 1 月 1 日を 0 とした経過日数。 */
    internal fun dayIndex(): Int {
        var days = daysBeforeYear(year) + day - 1
        for (m in 1 until month) days += daysInMonth(year, m)
        return days
    }

    /** 指定した月数を加える。基準日 [anchorDay]（1..31）がその月にない場合は月末にする。 */
    fun plusMonths(months: Int, anchorDay: Int = day): SimpleDate {
        require(anchorDay in 1..31) { "基準日は 1〜31 の範囲で指定してください" }
        val index = (year - 1) * 12L + month - 1 + months
        require(index >= 0 && index < MAX_YEAR * 12) { "年月が範囲外です" }
        val y = index.toInt() / 12 + 1
        val m = index.toInt() % 12 + 1
        return SimpleDate(y, m, minOf(anchorDay, daysInMonth(y, m)))
    }

    /** 指定した年数を加える。基準日 [anchorDay]（1..31）がその月にない場合は月末にする。 */
    fun plusYears(years: Int, anchorDay: Int = day): SimpleDate {
        require(anchorDay in 1..31) { "基準日は 1〜31 の範囲で指定してください" }
        val y = year + years
        return SimpleDate(y, month, minOf(anchorDay, daysInMonth(y, month)))
    }

    companion object {
        private const val MILLIS_PER_DAY = 86_400_000L
        private val EPOCH_DAY_INDEX = daysBeforeYear(1970)

        /** Unix エポックからのミリ秒が属する UTC の日付を返す。 */
        fun fromEpochMillisUtc(epochMillis: Long): SimpleDate =
            fromDayIndex(epochMillis.floorDiv(MILLIS_PER_DAY) + EPOCH_DAY_INDEX)

        private fun fromDayIndex(target: Long): SimpleDate {
            require(target >= 0 && target < daysBeforeYear(MAX_YEAR + 1)) { "日付が範囲外です" }

            // 元日が target 以前になる最後の年を探す。
            var year = MIN_YEAR
            var upper = MAX_YEAR + 1
            while (upper - year > 1) {
                val mid = (year + upper) / 2
                if (daysBeforeYear(mid) <= target) year = mid else upper = mid
            }
            var remaining = target.toInt() - daysBeforeYear(year)
            var month = 1
            while (remaining >= daysInMonth(year, month)) {
                remaining -= daysInMonth(year, month)
                month++
            }
            return SimpleDate(year, month, remaining + 1)
        }

        private fun daysBeforeYear(year: Int): Int {
            val years = year - 1
            return years * 365 + years / 4 - years / 100 + years / 400
        }

        const val MIN_YEAR = 1
        const val MAX_YEAR = 9999

        private val FORMAT = Regex("""^(\d{4})-(\d{2})-(\d{2})$""")

        /** うるう年かどうか（グレゴリオ暦）。 */
        fun isLeapYear(year: Int): Boolean =
            (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

        /** 指定した年月の日数。月が範囲外なら 0。 */
        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 0
        }

        /** 年・月・日の組み合わせが実在する日付かどうか。 */
        fun isValid(year: Int, month: Int, day: Int): Boolean =
            year in MIN_YEAR..MAX_YEAR && month in 1..12 && day in 1..daysInMonth(year, month)

        /** 書式が yyyy-MM-dd（数字の桁数のみ）に合っているか。実在するかは見ない。 */
        fun matchesFormat(text: String): Boolean = FORMAT.matches(text)

        /**
         * yyyy-MM-dd 形式の文字列を解析する。
         * 書式が違う・実在しない日付の場合は null を返す。
         */
        fun parse(text: String): SimpleDate? {
            val match = FORMAT.matchEntire(text) ?: return null
            val (y, m, d) = match.destructured
            val year = y.toInt()
            val month = m.toInt()
            val day = d.toInt()
            return if (isValid(year, month, day)) SimpleDate(year, month, day) else null
        }
    }
}
