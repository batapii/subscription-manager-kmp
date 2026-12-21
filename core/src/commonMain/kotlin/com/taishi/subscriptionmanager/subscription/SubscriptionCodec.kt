package com.taishi.subscriptionmanager.subscription

data class SubscriptionSnapshot(
    val items: List<Subscription> = emptyList(),
    val nextId: Long = 1L,
)

/**
 * 先頭行は v1 と次の ID、以降は追加順の 6 列の TSV。行区切りは LF。
 * 未保存、未知の版、重複 ID、破損行は一部だけ復元せず全体を空にする。
 * 次の ID は最低 1 かつ最大 ID の次に補正する。Long.MAX_VALUE は採番終了を示す。
 */
object SubscriptionCodec {
    fun encode(snapshot: SubscriptionSnapshot): String = buildString {
        append("v1\t").append(snapshot.nextId)
        for (item in snapshot.items) {
            append('\n').append(item.id).append('\t')
            append(escape(item.name)).append('\t')
            append(item.amountYen).append('\t')
            append(item.cycle.name).append('\t')
            append(item.nextPaymentDate).append('\t')
            append(escape(item.paymentMethod))
        }
    }

    fun decode(text: String?): SubscriptionSnapshot =
        decodeOrNull(text) ?: SubscriptionSnapshot()

    /** 未保存なら空のスナップショット、復元失敗なら null。 */
    fun decodeOrNull(text: String?): SubscriptionSnapshot? {
        if (text.isNullOrEmpty()) return SubscriptionSnapshot()
        if ('\r' in text) return null
        val lines = text.splitToSequence('\n').iterator()
        val header = lines.next().split('\t')
        if (header.size != 2 || header[0] != "v1") return null
        var nextId = maxOf(1L, header[1].toLongOrNull() ?: return null)
        val ids = mutableSetOf<Long>()
        val items = mutableListOf<Subscription>()
        for (line in lines) {
            val fields = line.split('\t')
            if (fields.size != 6) return null
            val id = fields[0].toLongOrNull() ?: return null
            if (id <= 0 || !ids.add(id)) return null
            val amount = fields[2].toLongOrNull() ?: return null
            if (amount !in 1L..SubscriptionFormValidator.AMOUNT_MAX_YEN) return null
            items += Subscription(
                id = id,
                name = unescape(fields[1]) ?: return null,
                amountYen = amount,
                cycle = BillingCycle.entries.firstOrNull { it.name == fields[3] } ?: return null,
                nextPaymentDate = SimpleDate.parse(fields[4]) ?: return null,
                paymentMethod = unescape(fields[5]) ?: return null,
            )
            nextId = maxOf(nextId, nextIdAfter(id))
        }
        return SubscriptionSnapshot(items, nextId)
    }

    internal fun escape(value: String): String = buildString {
        for (c in value) {
            when (c) {
                '\\' -> append("\\\\")
                '\t' -> append("\\t")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                else -> if (c.isISOControl()) {
                    append("\\u").append(c.code.toString(16).padStart(4, '0'))
                } else {
                    append(c)
                }
            }
        }
    }

    internal fun unescape(value: String): String? = buildString {
        val chars = value.iterator()
        while (chars.hasNext()) {
            val c = chars.next()
            if (c != '\\') {
                append(c)
                continue
            }
            if (!chars.hasNext()) return null
            when (chars.next()) {
                '\\' -> append('\\')
                't' -> append('\t')
                'n' -> append('\n')
                'r' -> append('\r')
                'u' -> {
                    var code = 0
                    repeat(4) {
                        if (!chars.hasNext()) return null
                        val digit = chars.next()
                        if (digit !in "0123456789abcdefABCDEF") return null
                        code = code * 16 + digit.digitToInt(16)
                    }
                    append(code.toChar())
                }
                else -> return null
            }
        }
    }
}
