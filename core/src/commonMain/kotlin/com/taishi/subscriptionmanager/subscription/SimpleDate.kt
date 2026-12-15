package com.taishi.subscriptionmanager.subscription

/**
 * 年・月・日だけを持つ小さな日付値クラス。
 * 外部ライブラリ（kotlinx-datetime など）に頼らず、yyyy-MM-dd の解析と妥当性チェックだけを行う。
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

    companion object {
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
