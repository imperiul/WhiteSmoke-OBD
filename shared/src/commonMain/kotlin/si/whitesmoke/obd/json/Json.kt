package si.whitesmoke.obd.json

import kotlin.math.abs
import kotlin.math.floor

/**
 * Majhna izvedba JSON z enakim vmesnikom kot org.json (ki ga ima le Android), da hramba in razčlenjevanje
 * odgovorov spletnih virov delujeta tudi na iPhonu. Zapis je standardni JSON – podatki, ki jih je shranila
 * starejša različica z org.json, se preberejo brez sprememb.
 */
class JSONException(message: String) : RuntimeException(message)

/** Vrednost null v JSON (kot org.json JSONObject.NULL). */
object JSONNull { override fun toString() = "null" }

class JSONObject() {
    internal val map = LinkedHashMap<String, Any>()

    constructor(text: String?) : this() {
        val v = Parser(text ?: throw JSONException("null text")).parseValue()
        if (v !is JSONObject) throw JSONException("A JSONObject text must begin with '{'")
        map.putAll(v.map)
    }

    /** Kot org.json: vrednost null odstrani ključ. */
    fun put(key: String, value: Any?): JSONObject {
        if (value == null) map.remove(key) else map[key] = normalize(value)
        return this
    }

    fun has(key: String) = map.containsKey(key)
    fun keys(): Iterator<String> = map.keys.iterator()
    fun length() = map.size
    fun remove(key: String): Any? = map.remove(key)
    fun opt(key: String): Any? = map[key]

    fun get(key: String): Any = map[key] ?: throw JSONException("JSONObject[\"$key\"] not found.")
    fun getString(key: String): String = when (val v = get(key)) { is String -> v; else -> throw JSONException("JSONObject[\"$key\"] is not a string.") }
    fun getDouble(key: String): Double = toDouble(get(key)) ?: throw JSONException("JSONObject[\"$key\"] is not a number.")
    fun getInt(key: String): Int = getDouble(key).toInt()
    fun getLong(key: String): Long = when (val v = get(key)) { is Long -> v; is Int -> v.toLong(); else -> toDouble(v)?.toLong() ?: throw JSONException("JSONObject[\"$key\"] is not a number.") }
    fun getBoolean(key: String): Boolean = toBool(get(key)) ?: throw JSONException("JSONObject[\"$key\"] is not a Boolean.")
    fun getJSONObject(key: String): JSONObject = get(key) as? JSONObject ?: throw JSONException("JSONObject[\"$key\"] is not a JSONObject.")
    fun getJSONArray(key: String): JSONArray = get(key) as? JSONArray ?: throw JSONException("JSONObject[\"$key\"] is not a JSONArray.")

    fun optString(key: String, fallback: String = ""): String = when (val v = map[key]) { null, JSONNull -> fallback; else -> v.toString() }
    fun optDouble(key: String, fallback: Double = Double.NaN): Double = map[key]?.let { toDouble(it) } ?: fallback
    fun optInt(key: String, fallback: Int = 0): Int = map[key]?.let { toDouble(it)?.toInt() } ?: fallback
    fun optLong(key: String, fallback: Long = 0L): Long = map[key]?.let { v -> if (v is Long) v else toDouble(v)?.toLong() } ?: fallback
    fun optBoolean(key: String, fallback: Boolean = false): Boolean = map[key]?.let { toBool(it) } ?: fallback
    fun optJSONObject(key: String): JSONObject? = map[key] as? JSONObject
    fun optJSONArray(key: String): JSONArray? = map[key] as? JSONArray

    override fun toString(): String = StringBuilder().also { write(this, it) }.toString()
}

class JSONArray() {
    internal val list = ArrayList<Any>()

    constructor(text: String?) : this() {
        val v = Parser(text ?: throw JSONException("null text")).parseValue()
        if (v !is JSONArray) throw JSONException("A JSONArray text must start with '['")
        list.addAll(v.list)
    }

    fun put(value: Any?): JSONArray { list.add(if (value == null) JSONNull else normalize(value)); return this }
    fun length() = list.size
    fun get(i: Int): Any = list.getOrNull(i) ?: throw JSONException("JSONArray[$i] not found.")
    fun opt(i: Int): Any? = list.getOrNull(i)
    fun getString(i: Int): String = get(i) as? String ?: throw JSONException("JSONArray[$i] is not a string.")
    fun getDouble(i: Int): Double = toDouble(get(i)) ?: throw JSONException("JSONArray[$i] is not a number.")
    fun getInt(i: Int): Int = getDouble(i).toInt()
    fun getLong(i: Int): Long = when (val v = get(i)) { is Long -> v; else -> toDouble(v)?.toLong() ?: throw JSONException("JSONArray[$i] is not a number.") }
    fun getJSONObject(i: Int): JSONObject = get(i) as? JSONObject ?: throw JSONException("JSONArray[$i] is not a JSONObject.")
    fun getJSONArray(i: Int): JSONArray = get(i) as? JSONArray ?: throw JSONException("JSONArray[$i] is not a JSONArray.")
    fun optString(i: Int, fallback: String = ""): String = when (val v = list.getOrNull(i)) { null, JSONNull -> fallback; else -> v.toString() }
    fun optJSONObject(i: Int): JSONObject? = list.getOrNull(i) as? JSONObject

    override fun toString(): String = StringBuilder().also { write(this, it) }.toString()
}

private fun normalize(v: Any): Any = when (v) {
    is Int -> v.toLong()
    is Short -> v.toLong()
    is Byte -> v.toLong()
    is Float -> v.toDouble()
    is String, is Long, is Double, is Boolean, is JSONObject, is JSONArray, JSONNull -> v
    is Enum<*> -> v.name
    else -> v.toString()
}

private fun toDouble(v: Any): Double? = when (v) {
    is Number -> v.toDouble()
    is String -> v.trim().toDoubleOrNull()
    else -> null
}

private fun toBool(v: Any): Boolean? = when (v) {
    is Boolean -> v
    is String -> when (v.lowercase()) { "true" -> true; "false" -> false; else -> null }
    else -> null
}

/** Število kot pri org.json: cela števila brez ".0". */
private fun numberText(d: Double): String {
    if (d.isNaN() || d.isInfinite()) throw JSONException("JSON does not allow non-finite numbers.")
    if (d == floor(d) && abs(d) < 1e15) return d.toLong().toString()
    return d.toString()
}

private fun write(v: Any, sb: StringBuilder) {
    when (v) {
        is JSONObject -> {
            sb.append('{')
            var first = true
            for ((k, x) in v.map) {
                if (!first) sb.append(',')
                first = false
                quote(k, sb); sb.append(':'); write(x, sb)
            }
            sb.append('}')
        }
        is JSONArray -> {
            sb.append('[')
            v.list.forEachIndexed { i, x -> if (i > 0) sb.append(','); write(x, sb) }
            sb.append(']')
        }
        is String -> quote(v, sb)
        is Double -> sb.append(numberText(v))
        is Long, is Boolean -> sb.append(v.toString())
        JSONNull -> sb.append("null")
        else -> quote(v.toString(), sb)
    }
}

private fun quote(s: String, sb: StringBuilder) {
    sb.append('"')
    for (c in s) {
        when (c) {
            '"' -> sb.append("\\\"")
            '\\' -> sb.append("\\\\")
            '\n' -> sb.append("\\n")
            '\r' -> sb.append("\\r")
            '\t' -> sb.append("\\t")
            '\b' -> sb.append("\\b")
            '\u000C' -> sb.append("\\f")
            else -> if (c < ' ') sb.append("\\u" + c.code.toString(16).padStart(4, '0')) else sb.append(c)
        }
    }
    sb.append('"')
}

private const val MAX_DEPTH = 64

private class Parser(val s: String) {
    var i = 0
    private var depth = 0

    fun parseValue(): Any {
        // zunanji podatek z nesmiselno globokim gnezdenjem bi sicer porabil ves sklad in ustavil aplikacijo
        if (++depth > MAX_DEPTH) throw JSONException("JSON is nested too deeply")
        return value().also { depth-- }
    }

    private fun value(): Any {
        ws()
        if (i >= s.length) throw JSONException("Unexpected end of JSON")
        return when (val c = s[i]) {
            '{' -> obj()
            '[' -> arr()
            '"' -> str()
            't' -> word("true", true)
            'f' -> word("false", false)
            'n' -> word("null", JSONNull)
            else -> if (c == '-' || c.isDigit()) num() else throw JSONException("Unexpected character '$c' at $i")
        }
    }

    private fun ws() { while (i < s.length && s[i].isWhitespace()) i++ }

    private fun word(w: String, v: Any): Any {
        if (!s.startsWith(w, i)) throw JSONException("Unexpected token at $i")
        i += w.length
        return v
    }

    private fun obj(): JSONObject {
        val o = JSONObject()
        i++; ws()
        if (i < s.length && s[i] == '}') { i++; return o }
        while (true) {
            ws()
            if (i >= s.length || s[i] != '"') throw JSONException("Expected key at $i")
            val k = str()
            ws()
            if (i >= s.length || s[i] != ':') throw JSONException("Expected ':' at $i")
            i++
            o.map[k] = parseValue()
            ws()
            if (i >= s.length) throw JSONException("Unterminated object")
            when (s[i]) {
                ',' -> i++
                '}' -> { i++; return o }
                else -> throw JSONException("Expected ',' or '}' at $i")
            }
        }
    }

    private fun arr(): JSONArray {
        val a = JSONArray()
        i++; ws()
        if (i < s.length && s[i] == ']') { i++; return a }
        while (true) {
            a.list.add(parseValue())
            ws()
            if (i >= s.length) throw JSONException("Unterminated array")
            when (s[i]) {
                ',' -> i++
                ']' -> { i++; return a }
                else -> throw JSONException("Expected ',' or ']' at $i")
            }
        }
    }

    private fun str(): String {
        val sb = StringBuilder()
        i++
        while (i < s.length) {
            val c = s[i++]
            when (c) {
                '"' -> return sb.toString()
                '\\' -> {
                    val e = s[i++]
                    when (e) {
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'u' -> { sb.append(s.substring(i, i + 4).toInt(16).toChar()); i += 4 }
                        else -> sb.append(e)
                    }
                }
                else -> sb.append(c)
            }
        }
        throw JSONException("Unterminated string")
    }

    private fun num(): Any {
        val start = i
        if (s[i] == '-') i++
        while (i < s.length && (s[i].isDigit() || s[i] in ".eE+-")) i++
        val t = s.substring(start, i)
        return if (t.any { it in ".eE" }) t.toDouble() else t.toLongOrNull() ?: t.toDouble()
    }
}
