package com.bossdoihoc.app.data

import android.content.Context
import com.bossdoihoc.app.model.VocabWord
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object VocabData {
    private const val ASSET_FILE = "hsk_vocab.json"
    private const val CUSTOM_FILE = "custom_hsk_vocab.json"

    private val fallbackStarterWords = listOf(
        VocabWord(1, "你好", "nǐ hǎo", "Xin chào", 1, "HSK 1"),
        VocabWord(2, "谢谢", "xièxie", "Cảm ơn", 1, "HSK 1"),
        VocabWord(3, "爱", "ài", "yêu", 1, "HSK 1"),
        VocabWord(4, "学习", "xuéxí", "học tập", 1, "HSK 1"),
        VocabWord(5, "猫", "māo", "con mèo", 1, "HSK 1"),
        VocabWord(6, "狗", "gǒu", "con chó", 1, "HSK 1")
    )

    var allWords: List<VocabWord> = fallbackStarterWords
        private set

    var isUsingCustomVocab: Boolean = false
        private set

    fun init(context: Context) {
        val customFile = File(context.filesDir, CUSTOM_FILE)
        if (customFile.exists()) {
            try {
                val parsed = parseJson(customFile.readText(Charsets.UTF_8))
                if (parsed.isNotEmpty()) {
                    allWords = parsed
                    isUsingCustomVocab = true
                    return
                }
            } catch (_: Exception) {
                // Fall back to default bundled JSON asset
            }
        }
        loadDefaultFromAssets(context)
    }

    private fun loadDefaultFromAssets(context: Context) {
        try {
            val raw = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val parsed = parseJson(raw)
            if (parsed.isNotEmpty()) {
                allWords = parsed
                isUsingCustomVocab = false
                return
            }
        } catch (_: Exception) {
            // Keep starter fallback
        }
        allWords = fallbackStarterWords
        isUsingCustomVocab = false
    }

    fun byLevel(hskLevel: Int): List<VocabWord> =
        if (hskLevel == 0) allWords else allWords.filter { it.hskLevel == hskLevel }

    fun parseAndSaveImport(context: Context, fileName: String, content: String): Result<Int> {
        return try {
            val clean = content.removePrefix("\uFEFF").trim()
            if (clean.isEmpty()) {
                return Result.failure(IllegalArgumentException("File trống, không có dữ liệu."))
            }
            val lower = fileName.lowercase()
            val words = if (lower.endsWith(".json") || (!lower.endsWith(".csv") && (clean.startsWith("[") || clean.startsWith("{")))) {
                parseJson(clean)
            } else {
                parseCsv(clean)
            }
            if (words.isEmpty()) {
                return Result.failure(IllegalArgumentException("Không tìm thấy từ vựng hợp lệ trong file."))
            }
            val jsonArray = toJsonArray(words)
            File(context.filesDir, CUSTOM_FILE).writeText(jsonArray.toString(), Charsets.UTF_8)
            allWords = words
            isUsingCustomVocab = true
            Result.success(words.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun resetToDefault(context: Context): Int {
        val customFile = File(context.filesDir, CUSTOM_FILE)
        if (customFile.exists()) customFile.delete()
        loadDefaultFromAssets(context)
        return allWords.size
    }

    private fun clampHsk(raw: Any?): Int {
        val str = raw?.toString() ?: ""
        val num = str.filter { it.isDigit() }.toIntOrNull() ?: 1
        return num.coerceIn(1, 5)
    }

    private fun parseJson(text: String): List<VocabWord> {
        val clean = text.removePrefix("\uFEFF").trim()
        val arr = if (clean.startsWith("[")) {
            JSONArray(clean)
        } else {
            val obj = JSONObject(clean)
            obj.optJSONArray("words")
                ?: throw IllegalArgumentException("File JSON phải là mảng hoặc có trường \"words\".")
        }

        val seenIds = mutableSetOf<Int>()
        var nextId = 1
        val result = ArrayList<VocabWord>(arr.length())

        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val hanzi = sequenceOf("hanzi", "word", "chinese", "chữ_hán")
                .map { obj.optString(it, "").trim() }
                .firstOrNull { it.isNotEmpty() } ?: continue
            val meaning = sequenceOf("meaning", "nghĩa", "vi", "definition")
                .map { obj.optString(it, "").trim() }
                .firstOrNull { it.isNotEmpty() } ?: continue
            val pinyin = sequenceOf("pinyin", "phiên_âm")
                .map { obj.optString(it, "").trim() }
                .firstOrNull { it.isNotEmpty() } ?: ""
            val hskLevel = clampHsk(
                when {
                    obj.has("hskLevel") -> obj.opt("hskLevel")
                    obj.has("hsk_level") -> obj.opt("hsk_level")
                    obj.has("hsk") -> obj.opt("hsk")
                    obj.has("level") -> obj.opt("level")
                    else -> 1
                }
            )
            val topic = sequenceOf("topic", "chủ_đề")
                .map { obj.optString(it, "").trim() }
                .firstOrNull { it.isNotEmpty() } ?: "HSK $hskLevel"

            while (nextId in seenIds) nextId++
            val rawId = obj.optInt("id", -1)
            val id = if (rawId > 0 && rawId !in seenIds) rawId else nextId
            seenIds.add(id)

            val exHanzi = obj.optString("exampleHanzi", obj.optString("example_hanzi", "")).trim().ifEmpty { null }
            val exPinyin = obj.optString("examplePinyin", obj.optString("example_pinyin", "")).trim().ifEmpty { null }
            val exMeaning = obj.optString("exampleMeaning", obj.optString("example_meaning", "")).trim().ifEmpty { null }

            result.add(
                VocabWord(
                    id = id,
                    hanzi = hanzi,
                    pinyin = pinyin,
                    meaning = meaning,
                    hskLevel = hskLevel,
                    topic = topic,
                    exampleHanzi = exHanzi,
                    examplePinyin = exPinyin,
                    exampleMeaning = exMeaning
                )
            )
        }
        return result
    }

    private fun parseCsvRows(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            val next = if (i + 1 < text.length) text[i + 1] else '\u0000'
            when {
                inQuotes && ch == '"' && next == '"' -> {
                    field.append('"')
                    i++
                }
                inQuotes && ch == '"' -> inQuotes = false
                inQuotes -> field.append(ch)
                ch == '"' -> inQuotes = true
                ch == ',' -> {
                    row.add(field.toString().trim())
                    field.setLength(0)
                }
                ch == '\r' && next == '\n' -> {
                    row.add(field.toString().trim())
                    field.setLength(0)
                    if (row.any { it.isNotEmpty() }) rows.add(row.toList())
                    row.clear()
                    i++
                }
                ch == '\n' || ch == '\r' -> {
                    row.add(field.toString().trim())
                    field.setLength(0)
                    if (row.any { it.isNotEmpty() }) rows.add(row.toList())
                    row.clear()
                }
                else -> field.append(ch)
            }
            i++
        }
        row.add(field.toString().trim())
        if (row.any { it.isNotEmpty() }) rows.add(row.toList())
        return rows
    }

    private fun parseCsv(text: String): List<VocabWord> {
        val rows = parseCsvRows(text.removePrefix("\uFEFF"))
        if (rows.size < 2) {
            throw IllegalArgumentException("File CSV cần có dòng tiêu đề và ít nhất 1 dòng dữ liệu.")
        }
        val headers = rows[0].map { it.trim().lowercase() }
        fun findCol(vararg names: String): Int = headers.indexOfFirst { it in names }

        val idCol = findCol("id")
        val hanziCol = findCol("hanzi", "word", "chinese", "chữ hán", "chu_han")
        val pinyinCol = findCol("pinyin", "phiên âm", "phien_am")
        val meaningCol = findCol("meaning", "nghĩa", "nghia", "vi", "definition")
        val hskCol = findCol("hsklevel", "hsk_level", "hsk", "level", "cap_do")
        val topicCol = findCol("topic", "chủ đề", "chu_de")
        val exHanziCol = findCol("examplehanzi", "example_hanzi", "example")
        val exPinyinCol = findCol("examplepinyin", "example_pinyin")
        val exMeaningCol = findCol("examplemeaning", "example_meaning")

        if (hanziCol < 0 || meaningCol < 0) {
            throw IllegalArgumentException("File CSV phải có ít nhất 2 cột \"hanzi\" và \"meaning\".")
        }

        val seenIds = mutableSetOf<Int>()
        var nextId = 1
        val result = ArrayList<VocabWord>(rows.size - 1)

        for (i in 1 until rows.size) {
            val r = rows[i]
            val hanzi = r.getOrNull(hanziCol)?.trim().orEmpty()
            val meaning = r.getOrNull(meaningCol)?.trim().orEmpty()
            if (hanzi.isEmpty() || meaning.isEmpty()) continue

            while (nextId in seenIds) nextId++
            val rawId = if (idCol >= 0) r.getOrNull(idCol)?.toIntOrNull() else null
            val id = if (rawId != null && rawId > 0 && rawId !in seenIds) rawId else nextId
            seenIds.add(id)

            val hskLevel = if (hskCol >= 0) clampHsk(r.getOrNull(hskCol)) else 1
            val pinyin = if (pinyinCol >= 0) r.getOrNull(pinyinCol)?.trim().orEmpty() else ""
            val topic = (if (topicCol >= 0) r.getOrNull(topicCol)?.trim().orEmpty() else "").ifEmpty { "HSK $hskLevel" }
            val exHanzi = if (exHanziCol >= 0) r.getOrNull(exHanziCol)?.trim()?.ifEmpty { null } else null
            val exPinyin = if (exPinyinCol >= 0) r.getOrNull(exPinyinCol)?.trim()?.ifEmpty { null } else null
            val exMeaning = if (exMeaningCol >= 0) r.getOrNull(exMeaningCol)?.trim()?.ifEmpty { null } else null

            result.add(VocabWord(id, hanzi, pinyin, meaning, hskLevel, topic, exHanzi, exPinyin, exMeaning))
        }
        return result
    }

    private fun toJsonArray(words: List<VocabWord>): JSONArray {
        val arr = JSONArray()
        for (w in words) {
            val obj = JSONObject()
                .put("id", w.id)
                .put("hanzi", w.hanzi)
                .put("pinyin", w.pinyin)
                .put("meaning", w.meaning)
                .put("hskLevel", w.hskLevel)
                .put("topic", w.topic)
            if (!w.exampleHanzi.isNullOrEmpty()) obj.put("exampleHanzi", w.exampleHanzi)
            if (!w.examplePinyin.isNullOrEmpty()) obj.put("examplePinyin", w.examplePinyin)
            if (!w.exampleMeaning.isNullOrEmpty()) obj.put("exampleMeaning", w.exampleMeaning)
            arr.put(obj)
        }
        return arr
    }
}
