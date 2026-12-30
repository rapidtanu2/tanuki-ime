package com.kazumaproject.markdownhelperkeyboard.system_user_dictionary

import java.nio.charset.Charset
import java.util.Locale

object SystemUserDictionaryExternalParser {

    data class ParsedEntry(
        val yomi: String,
        val tango: String,
        val posHint: String?,
    )

    data class ParseResult(
        val entries: List<ParsedEntry>,
        val skippedLines: Int,
    )

    fun parse(inputBytes: ByteArray): ParseResult {
        val text = decodeText(inputBytes)
        val lines = text
            .replace("\r\n", "\n")
            .replace("\r", "\n")
            .split('\n')

        val entries = mutableListOf<ParsedEntry>()
        val seen = HashSet<Pair<String, String>>()
        var skipped = 0

        lines.forEach { line ->
            val parsed = parseLine(line)
            if (parsed == null) {
                skipped += 1
            } else if (seen.add(parsed.yomi to parsed.tango)) {
                entries += parsed
            }
        }

        return ParseResult(entries = entries, skippedLines = skipped)
    }

    private val railwayCompanyPrefixRegex = Regex(
        "^(?:JR北海道|JR東日本|JR東海|JR西日本|JR四国|JR九州|JR|" +
            "東京メトロ|都営地下鉄|都営|Osaka\\s*Metro|大阪メトロ|" +
            "大阪市営地下鉄|京都市営地下鉄|名古屋市営地下鉄|福岡市営地下鉄|" +
            "札幌市営地下鉄|仙台市営地下鉄|横浜市営地下鉄|神戸市営地下鉄|" +
            "東急電鉄|東急|東武鉄道|東武|西武鉄道|西武|京王電鉄|京王|" +
            "小田急電鉄|小田急|京成電鉄|京成|京浜急行電鉄|京急|相模鉄道|相鉄|" +
            "阪急電鉄|阪急|阪神電気鉄道|阪神|近畿日本鉄道|近鉄|" +
            "南海電気鉄道|南海|京阪電気鉄道|京阪|名古屋鉄道|名鉄|西日本鉄道|西鉄)\\s*(.+駅)$"
    )

    private fun stripRailwayCompanyPrefix(tango: String): String {
        val match = railwayCompanyPrefixRegex.matchEntire(tango) ?: return tango
        val stripped = match.groupValues.getOrNull(1).orEmpty()
        return if (stripped.length >= 2) stripped else tango
    }

    private fun decodeText(bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""

        fun startsWith(vararg sig: Int): Boolean {
            if (bytes.size < sig.size) return false
            return sig.indices.all { i -> (bytes[i].toInt() and 0xFF) == sig[i] }
        }

        val charset = when {
            startsWith(0xEF, 0xBB, 0xBF) -> Charsets.UTF_8
            startsWith(0xFF, 0xFE) -> Charsets.UTF_16LE
            startsWith(0xFE, 0xFF) -> Charsets.UTF_16BE
            bytes.count { it == 0.toByte() } > bytes.size / 10 -> Charsets.UTF_16LE
            else -> Charsets.UTF_8
        }

        return runCatching { String(bytes, charset) }
            .getOrElse { String(bytes, Charset.forName("Shift_JIS")) }
    }

    private fun parseLine(line: String): ParsedEntry? {
        val trimmedLine = line.trim()
        if (trimmedLine.isBlank()) return null
        if (trimmedLine.startsWith("#") || trimmedLine.startsWith("//") || trimmedLine.startsWith(";")) {
            return null
        }

        val columns = when {
            '\t' in trimmedLine -> trimmedLine.split('\t')
            ',' in trimmedLine -> parseCsvColumns(trimmedLine)
            else -> return null
        }.map { it.trim().trim('"') }
            .filter { it.isNotBlank() }

        if (columns.size < 2) return null

        val normalized = columns.map { normalizeYomi(it) }
        val yomiIndex = normalized.indexOfFirst { looksLikeYomi(it) }
        if (yomiIndex < 0) return null

        val yomi = normalized[yomiIndex]
        val tangoIndex = columns.indices.firstOrNull { idx -> idx != yomiIndex && columns[idx].isNotBlank() }
            ?: return null
        val rawTango = columns[tangoIndex]
        val tango = stripRailwayCompanyPrefix(rawTango)

        val posHint = columns.indices
            .firstOrNull { idx -> idx != yomiIndex && idx != tangoIndex && looksLikePosHint(columns[idx]) }
            ?.let { columns[it] }
            ?: columns.getOrNull(2)

        return ParsedEntry(yomi = yomi, tango = tango, posHint = posHint)
    }

    private fun parseCsvColumns(line: String): List<String> {
        val result = mutableListOf<String>()
        val builder = StringBuilder()
        var inQuote = false
        var i = 0

        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' && inQuote && i + 1 < line.length && line[i + 1] == '"' -> {
                    builder.append('"')
                    i += 1
                }

                ch == '"' -> inQuote = !inQuote
                ch == ',' && !inQuote -> {
                    result += builder.toString()
                    builder.clear()
                }

                else -> builder.append(ch)
            }
            i += 1
        }

        result += builder.toString()
        return result
    }

    private fun normalizeYomi(value: String): String {
        val normalized = StringBuilder(value.length)
        value.forEach { ch ->
            when (ch) {
                in 'ァ'..'ヶ' -> normalized.append((ch.code - 0x60).toChar())
                else -> normalized.append(ch)
            }
        }
        return normalized.toString().lowercase(Locale.JAPAN)
    }

    private fun looksLikeYomi(value: String): Boolean {
        if (value.isBlank()) return false
        return value.all { it in 'ぁ'..'ゖ' || it == 'ー' }
    }

    private fun looksLikePosHint(value: String): Boolean {
        val normalized = value.lowercase(Locale.ROOT)
        val keywords = listOf(
            "名詞", "人名", "固有名詞", "地名", "動詞", "形容詞", "副詞", "助動詞", "助詞", "記号", "接頭詞",
            "noun", "verb", "adjective", "adverb", "auxiliary", "particle", "symbol", "interjection",
            "conjunction", "prefix", "adnominal", "proper", "person",
        )
        return keywords.any { keyword -> normalized.contains(keyword) }
    }
}

