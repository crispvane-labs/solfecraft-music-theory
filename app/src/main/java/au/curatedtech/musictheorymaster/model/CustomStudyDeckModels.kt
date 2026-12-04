package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest
import kotlin.math.abs

enum class CustomDeckTopic(
    val id: String,
    val label: String,
) {
    KeySignatures("key_signatures", "Key Signatures"),
    Intervals("intervals", "Intervals"),
    ChordQualities("chord_qualities", "Chord Qualities"),
    MusicalTerms("musical_terms", "Musical Terms"),
    MeterBeaming("meter_beaming", "Meter & Beaming"),
    FiguredBass("figured_bass", "Figured Bass"),
    NonChordTones("non_chord_tones", "Non-Chord Tones");

    companion object {
        fun byIdOrNull(id: String): CustomDeckTopic? =
            entries.firstOrNull { it.id == id }
    }
}

data class CustomStudyDeck(
    val id: String,
    val title: String,
    val topics: Set<CustomDeckTopic>,
    val targetGrade: Int,
    val questionCount: Int,
    val createdEpochDays: Long = 0L,
)

data class CustomDeckQuestion(
    val id: String,
    val topic: CustomDeckTopic,
    val prompt: String,
    val subtitle: String,
    val choices: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val audioSequence: List<List<Int>> = emptyList(),
    val stepDurationMs: Int = 340,
)

sealed class CustomDeckImportResult {
    data class Success(
        val decks: List<CustomStudyDeck>,
        val integrityVerified: Boolean,
    ) : CustomDeckImportResult()

    data class Failure(
        val reason: String,
    ) : CustomDeckImportResult()
}

object CustomStudyDeckEngine {

    const val MAX_SAVED_DECKS = 20
    const val MAX_TITLE_LENGTH = 48
    const val MAX_IMPORT_BYTES = 65_536
    const val SCHEMA_VERSION = 1
    const val DECK_APP_ID = "au.curatedtech.musictheorymaster.decks"

    fun sanitizeTitle(raw: String): String {
        val cleaned = buildString(MAX_TITLE_LENGTH) {
            raw.trim().forEach { ch ->
                if (length >= MAX_TITLE_LENGTH) return@forEach
                val isControl = Character.isISOControl(ch) || Character.getType(ch) == Character.FORMAT.toInt()
                val isReserved = ch == '<' || ch == '>' || ch == '{' || ch == '}' || ch == '|' || ch == ';' || ch == '\\'
                if (!isControl && !isReserved) {
                    append(ch)
                }
            }
        }.trim()
        return cleaned.ifBlank { "Custom Study Deck" }
    }

    fun sanitizeId(raw: String, fallbackIndex: Int = 0): String {
        val cleaned = raw.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(40)
        return cleaned.ifBlank { "deck_$fallbackIndex" }
    }

    fun sanitizeDeck(deck: CustomStudyDeck, indexHint: Int = 0): CustomStudyDeck? {
        if (deck.topics.isEmpty()) return null
        return CustomStudyDeck(
            id = sanitizeId(deck.id, indexHint),
            title = sanitizeTitle(deck.title),
            topics = deck.topics,
            targetGrade = deck.targetGrade.coerceIn(1, 8),
            questionCount = deck.questionCount.coerceIn(5, 25),
            createdEpochDays = deck.createdEpochDays.coerceIn(0L, 100_000L),
        )
    }

    fun encodeDecksCompact(decks: List<CustomStudyDeck>): String {
        val valid = decks.mapIndexedNotNull { idx, deck -> sanitizeDeck(deck, idx) }.take(MAX_SAVED_DECKS)
        return valid.joinToString(";") { deck ->
            val topicStr = deck.topics.map { it.id }.sorted().joinToString(",")
            val safeTitle = sanitizeTitle(deck.title).replace(",", " ")
            listOf(
                deck.id,
                safeTitle,
                topicStr,
                deck.targetGrade.toString(),
                deck.questionCount.toString(),
                deck.createdEpochDays.toString(),
            ).joinToString("|")
        }
    }

    fun decodeDecksCompact(raw: String): List<CustomStudyDeck> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";")
            .filter { it.isNotBlank() }
            .take(MAX_SAVED_DECKS)
            .mapIndexedNotNull { idx, entry ->
                val parts = entry.split("|")
                if (parts.size < 5) return@mapIndexedNotNull null
                val topics = parts[2].split(",")
                    .mapNotNull { CustomDeckTopic.byIdOrNull(it.trim()) }
                    .toSet()
                if (topics.isEmpty()) return@mapIndexedNotNull null
                val grade = parts[3].toIntOrNull()?.coerceIn(1, 8) ?: return@mapIndexedNotNull null
                val count = parts[4].toIntOrNull()?.coerceIn(5, 25) ?: return@mapIndexedNotNull null
                val created = parts.getOrNull(5)?.toLongOrNull()?.coerceIn(0L, 100_000L) ?: 0L
                sanitizeDeck(
                    CustomStudyDeck(
                        id = parts[0],
                        title = parts[1],
                        topics = topics,
                        targetGrade = grade,
                        questionCount = count,
                        createdEpochDays = created,
                    ),
                    indexHint = idx,
                )
            }
    }

    fun exportDecksJson(decks: List<CustomStudyDeck>): String {
        val cleanDecks = decks.mapIndexedNotNull { idx, deck -> sanitizeDeck(deck, idx) }.take(MAX_SAVED_DECKS)
        val payloadMap = mapOf(
            "appId" to DECK_APP_ID,
            "schemaVersion" to SCHEMA_VERSION,
            "decks" to cleanDecks.map { deck ->
                mapOf(
                    "id" to deck.id,
                    "title" to deck.title,
                    "topics" to deck.topics.map { it.id }.sorted(),
                    "targetGrade" to deck.targetGrade,
                    "questionCount" to deck.questionCount,
                    "createdEpochDays" to deck.createdEpochDays,
                )
            },
        )
        val digestHex = sha256Hex(canonicalJsonValue(payloadMap))
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"appId\": ").append(escapeJsonString(DECK_APP_ID)).append(",\n")
        sb.append("  \"schemaVersion\": ").append(SCHEMA_VERSION).append(",\n")
        sb.append("  \"decks\": [")
        if (cleanDecks.isNotEmpty()) sb.append('\n')
        cleanDecks.forEachIndexed { idx, deck ->
            sb.append("    {\n")
            sb.append("      \"id\": ").append(escapeJsonString(deck.id)).append(",\n")
            sb.append("      \"title\": ").append(escapeJsonString(deck.title)).append(",\n")
            val topicJson = deck.topics.map { it.id }.sorted().joinToString(", ") { escapeJsonString(it) }
            sb.append("      \"topics\": [").append(topicJson).append("],\n")
            sb.append("      \"targetGrade\": ").append(deck.targetGrade).append(",\n")
            sb.append("      \"questionCount\": ").append(deck.questionCount).append(",\n")
            sb.append("      \"createdEpochDays\": ").append(deck.createdEpochDays).append("\n")
            sb.append("    }")
            if (idx < cleanDecks.lastIndex) sb.append(',')
            sb.append('\n')
        }
        if (cleanDecks.isNotEmpty()) sb.append("  ],\n") else sb.append("],\n")
        sb.append("  \"integritySha256\": ").append(escapeJsonString(digestHex)).append("\n")
        sb.append("}")
        return sb.toString()
    }

    fun importDecksJson(rawJson: String): CustomDeckImportResult {
        if (rawJson.isBlank()) {
            return CustomDeckImportResult.Failure("Homework file is empty.")
        }
        val bytes = rawJson.toByteArray(Charsets.UTF_8)
        if (bytes.size > MAX_IMPORT_BYTES) {
            return CustomDeckImportResult.Failure("Homework file exceeds 64 KB limit.")
        }

        val root = try {
            DeckJsonScanner(rawJson).parseRootObject()
        } catch (ex: IllegalArgumentException) {
            return CustomDeckImportResult.Failure(ex.message ?: "Invalid homework JSON syntax.")
        }

        if (root["appId"] != DECK_APP_ID) {
            return CustomDeckImportResult.Failure("Unrecognized deck file app identifier.")
        }
        val schemaVersion = (root["schemaVersion"] as? Number)?.toInt() ?: -1
        if (schemaVersion != SCHEMA_VERSION) {
            return CustomDeckImportResult.Failure("Unsupported homework schema version ($schemaVersion).")
        }

        val claimedHash = (root["integritySha256"] as? String)?.trim()?.lowercase().orEmpty()
        if (claimedHash.length != 64 || !claimedHash.all { it in '0'..'9' || it in 'a'..'f' }) {
            return CustomDeckImportResult.Failure("Missing or malformed integrity SHA-256 checksum.")
        }
        val unsignedRoot = root.filterKeys { it != "integritySha256" }
        val expectedHash = sha256Hex(canonicalJsonValue(unsignedRoot))
        if (claimedHash != expectedHash) {
            return CustomDeckImportResult.Failure("Checksum verification failed: file integrity check mismatch.")
        }

        val rawDecks = root["decks"] as? List<*>
            ?: return CustomDeckImportResult.Failure("Missing decks list.")
        if (rawDecks.size > MAX_SAVED_DECKS) {
            return CustomDeckImportResult.Failure("File contains more than $MAX_SAVED_DECKS decks.")
        }

        val parsed = mutableListOf<CustomStudyDeck>()
        for ((idx, item) in rawDecks.withIndex()) {
            val obj = item as? Map<*, *>
                ?: return CustomDeckImportResult.Failure("Invalid deck object at index $idx.")
            val rawId = obj["id"] as? String
                ?: return CustomDeckImportResult.Failure("Deck at index $idx missing id.")
            val rawTitle = obj["title"] as? String
                ?: return CustomDeckImportResult.Failure("Deck at index $idx missing title.")
            val rawTopics = obj["topics"] as? List<*>
                ?: return CustomDeckImportResult.Failure("Deck at index $idx missing topics.")
            val parsedTopics = mutableSetOf<CustomDeckTopic>()
            for (t in rawTopics) {
                val tId = t as? String
                    ?: return CustomDeckImportResult.Failure("Non-string topic entry in deck $idx.")
                val resolved = CustomDeckTopic.byIdOrNull(tId)
                    ?: return CustomDeckImportResult.Failure("Unsupported topic '$tId' rejected.")
                parsedTopics.add(resolved)
            }
            if (parsedTopics.isEmpty()) {
                return CustomDeckImportResult.Failure("Deck '${sanitizeTitle(rawTitle)}' must include at least 1 topic.")
            }
            val grade = (obj["targetGrade"] as? Number)?.toInt()
                ?: return CustomDeckImportResult.Failure("Deck at index $idx missing targetGrade.")
            val qCount = (obj["questionCount"] as? Number)?.toInt()
                ?: return CustomDeckImportResult.Failure("Deck at index $idx missing questionCount.")
            val createdDays = (obj["createdEpochDays"] as? Number)?.toLong() ?: 0L
            parsed.add(
                CustomStudyDeck(
                    id = sanitizeId(rawId, idx),
                    title = sanitizeTitle(rawTitle),
                    topics = parsedTopics,
                    targetGrade = grade.coerceIn(1, 8),
                    questionCount = qCount.coerceIn(5, 25),
                    createdEpochDays = createdDays.coerceIn(0L, 100_000L),
                ),
            )
        }
        if (parsed.isEmpty()) {
            return CustomDeckImportResult.Failure("No study decks present in file.")
        }
        return CustomDeckImportResult.Success(decks = parsed, integrityVerified = true)
    }

    private data class IntervalSpec(
        val name: String,
        val semitones: Int,
        val qualityNote: String,
    )

    private val intervalSpecs = listOf(
        IntervalSpec("Minor 2nd (m2)", 1, "1 semitone — dissonant tense half-step"),
        IntervalSpec("Major 2nd (M2)", 2, "2 semitones — standard whole step"),
        IntervalSpec("Minor 3rd (m3)", 3, "3 semitones — characteristic minor triad base"),
        IntervalSpec("Major 3rd (M3)", 4, "4 semitones — bright major triad base"),
        IntervalSpec("Perfect 4th (P4)", 5, "5 semitones — stable fourth / inversion of P5"),
        IntervalSpec("Tritone (A4/d5)", 6, "6 semitones — restless V7 instability"),
        IntervalSpec("Perfect 5th (P5)", 7, "7 semitones — foundational open fifth"),
        IntervalSpec("Minor 6th (m6)", 8, "8 semitones — inversion of M3"),
        IntervalSpec("Major 6th (M6)", 9, "9 semitones — inversion of m3"),
        IntervalSpec("Minor 7th (m7)", 10, "10 semitones — dominant 7th span"),
        IntervalSpec("Major 7th (M7)", 11, "11 semitones — leading-tone octave edge"),
        IntervalSpec("Perfect Octave (P8)", 12, "12 semitones — double fundamental frequency"),
    )

    private data class ChordQualitySpec(
        val label: String,
        val intervals: List<Int>,
        val formula: String,
    )

    private val chordQualitySpecs = listOf(
        ChordQualitySpec("Major Triad", listOf(0, 4, 7), "M3 + m3 (R–3–5)"),
        ChordQualitySpec("Minor Triad", listOf(0, 3, 7), "m3 + M3 (R–♭3–5)"),
        ChordQualitySpec("Diminished Triad", listOf(0, 3, 6), "m3 + m3 (R–♭3–♭5)"),
        ChordQualitySpec("Augmented Triad", listOf(0, 4, 8), "M3 + M3 (R–3–♯5)"),
        ChordQualitySpec("Dominant 7th (V7)", listOf(0, 4, 7, 10), "Major triad + m7 (R–3–5–♭7)"),
        ChordQualitySpec("Major 7th (maj7)", listOf(0, 4, 7, 11), "Major triad + M7 (R–3–5–7)"),
        ChordQualitySpec("Minor 7th (m7)", listOf(0, 3, 7, 10), "Minor triad + m7 (R–♭3–5–♭7)"),
        ChordQualitySpec("Half-Diminished 7th (ø7)", listOf(0, 3, 6, 10), "Dim triad + m7 (R–♭3–♭5–♭7)"),
    )

    fun generateQuestions(
        deck: CustomStudyDeck,
        seed: Long = 0L,
    ): List<CustomDeckQuestion> {
        val topics = deck.topics.toList().sortedBy { it.ordinal }
        if (topics.isEmpty()) return emptyList()
        val targetCount = deck.questionCount.coerceIn(5, 25)
        val safeGrade = deck.targetGrade.coerceIn(1, 8)
        val safeSeed = abs(seed.toInt())

        return List(targetCount) { idx ->
            val topic = topics[(idx + safeSeed) % topics.size]
            val qNum = idx / topics.size + safeSeed
            buildQuestionForTopic(
                deckId = deck.id,
                questionIndex = idx,
                topic = topic,
                variantIndex = qNum,
                targetGrade = safeGrade,
            )
        }
    }

    private fun buildQuestionForTopic(
        deckId: String,
        questionIndex: Int,
        topic: CustomDeckTopic,
        variantIndex: Int,
        targetGrade: Int,
    ): CustomDeckQuestion = when (topic) {
        CustomDeckTopic.KeySignatures -> {
            val keys = MusicTheoryCatalog.transpositionKeys
            val target = keys[variantIndex % keys.size]
            val distractors = keys.filter { it.id != target.id }
                .let { list -> (1..3).map { d -> list[(variantIndex + d * 2) % list.size].keySignatureSummary } }
            val choices = rotateChoices(target.keySignatureSummary, distractors, variantIndex + questionIndex)
            CustomDeckQuestion(
                id = "${deckId}_q$questionIndex",
                topic = topic,
                prompt = "Identify the key signature of ${target.majorDisplayName}:",
                subtitle = "Grade $targetGrade • Key Signatures",
                choices = choices.first,
                correctIndex = choices.second,
                explanation = "${target.majorDisplayName} has key signature ${target.keySignatureSummary}.",
                audioSequence = listOf(listOf(target.tonicMidi, target.tonicMidi + 4, target.tonicMidi + 7)),
            )
        }

        CustomDeckTopic.Intervals -> {
            val spec = intervalSpecs[variantIndex % intervalSpecs.size]
            val root = 60 + (variantIndex % 5)
            val distractors = intervalSpecs.filter { it.name != spec.name }
                .let { list -> (1..3).map { d -> list[(variantIndex + d * 3) % list.size].name } }
            val choices = rotateChoices(spec.name, distractors, variantIndex + questionIndex)
            CustomDeckQuestion(
                id = "${deckId}_q$questionIndex",
                topic = topic,
                prompt = "How many semitones & quality does ${spec.semitones} semitones above C4/D♭ form?",
                subtitle = "Grade $targetGrade • Harmonic & Melodic Intervals",
                choices = choices.first,
                correctIndex = choices.second,
                explanation = "${spec.name}: ${spec.qualityNote}.",
                audioSequence = listOf(listOf(root), listOf(root + spec.semitones), listOf(root, root + spec.semitones)),
                stepDurationMs = 360,
            )
        }

        CustomDeckTopic.ChordQualities -> {
            val spec = chordQualitySpecs[variantIndex % chordQualitySpecs.size]
            val root = 60 + (variantIndex % 7)
            val distractors = chordQualitySpecs.filter { it.label != spec.label }
                .let { list -> (1..3).map { d -> list[(variantIndex + d * 2) % list.size].label } }
            val choices = rotateChoices(spec.label, distractors, variantIndex + questionIndex)
            CustomDeckQuestion(
                id = "${deckId}_q$questionIndex",
                topic = topic,
                prompt = "Which chord quality matches the interval recipe: ${spec.formula}?",
                subtitle = "Grade $targetGrade • Chord Construction",
                choices = choices.first,
                correctIndex = choices.second,
                explanation = "${spec.label} is built from ${spec.formula}.",
                audioSequence = listOf(spec.intervals.map { root + it }),
                stepDurationMs = 620,
            )
        }

        CustomDeckTopic.MusicalTerms -> {
            val pool = MusicalTermsCatalog.allTerms.filter { it.grade <= targetGrade.coerceAtMost(5) }
                .ifEmpty { MusicalTermsCatalog.allTerms }
            val term = pool[variantIndex % pool.size]
            val distractors = MusicalTermsCatalog.allTerms.filter { it.id != term.id && it.shortMeaning != term.shortMeaning }
                .let { list -> (1..3).map { d -> list[(variantIndex + d * 5) % list.size].shortMeaning } }
            val choices = rotateChoices(term.shortMeaning, distractors, variantIndex + questionIndex)
            CustomDeckQuestion(
                id = "${deckId}_q$questionIndex",
                topic = topic,
                prompt = "What does '${term.term}' (${term.language}) instruct a performer to do?",
                subtitle = "Grade ${term.grade} • ${term.category.label}",
                choices = choices.first,
                correctIndex = choices.second,
                explanation = "${term.term}: ${term.shortMeaning}. ${term.examNote}",
                audioSequence = term.demoEvents.mapNotNull { ev -> ev.midiNotes.takeIf { it.isNotEmpty() } },
            )
        }

        CustomDeckTopic.MeterBeaming -> {
            val pool = MeterBeamingCatalog.questions
            val q = pool[variantIndex % pool.size]
            CustomDeckQuestion(
                id = "${deckId}_q$questionIndex",
                topic = topic,
                prompt = q.prompt,
                subtitle = "Grade ${q.grade} • ${q.notationSummary}",
                choices = q.choices,
                correctIndex = q.correctIndex,
                explanation = q.explanation,
                audioSequence = q.audioPulseSequence,
                stepDurationMs = q.stepDurationMs,
            )
        }

        CustomDeckTopic.FiguredBass -> {
            val pool = FiguredBassCatalog.allQuestions
            val q = pool[variantIndex % pool.size]
            CustomDeckQuestion(
                id = "${deckId}_q$questionIndex",
                topic = topic,
                prompt = q.prompt,
                subtitle = "Grade ${q.grade} • ${q.excerptCaption}",
                choices = q.choices,
                correctIndex = q.correctIndex,
                explanation = q.explanation,
                audioSequence = q.chordSequence,
                stepDurationMs = q.stepDurationMs,
            )
        }

        CustomDeckTopic.NonChordTones -> {
            val pool = NonChordToneCatalog.questions
            val q = pool[variantIndex % pool.size]
            val choiceLabels = q.choices.map { "${it.code} — ${it.label}" }
            val correctIdx = q.choices.indexOf(q.kind).coerceAtLeast(0)
            CustomDeckQuestion(
                id = "${deckId}_q$questionIndex",
                topic = topic,
                prompt = "Identify the non-chord tone in '${q.title}' (${q.keyLabel}): ${q.events.joinToString(" → ") { it.chordSymbol }}",
                subtitle = "Grade ${q.grade} • Melodic Embellishment",
                choices = choiceLabels,
                correctIndex = correctIdx,
                explanation = q.explanation,
                audioSequence = NonChordToneCatalog.buildFullPlaybackEvents(q),
                stepDurationMs = 480,
            )
        }
    }

    private fun rotateChoices(
        correct: String,
        distractors: List<String>,
        rotationSeed: Int,
    ): Pair<List<String>, Int> {
        val unique = (listOf(correct) + distractors).distinct().take(4)
        val shift = abs(rotationSeed) % unique.size
        val rotated = unique.indices.map { idx -> unique[(idx + shift) % unique.size] }
        return rotated to rotated.indexOf(correct).coerceAtLeast(0)
    }

    private fun sha256Hex(canonical: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte) }
    }

    private fun canonicalJsonValue(value: Any?): String = when (value) {
        null -> "null"
        is Boolean -> value.toString()
        is Long -> value.toString()
        is Int -> value.toString()
        is Number -> value.toString()
        is String -> escapeJsonString(value)
        is List<*> -> value.joinToString(prefix = "[", postfix = "]", separator = ",") { canonicalJsonValue(it) }
        is Map<*, *> -> value.entries
            .mapNotNull { (k, v) -> (k as? String)?.let { it to v } }
            .sortedBy { it.first }
            .joinToString(prefix = "{", postfix = "}", separator = ",") { (k, v) ->
                "${escapeJsonString(k)}:${canonicalJsonValue(v)}"
            }
        else -> escapeJsonString(value.toString())
    }

    private fun escapeJsonString(value: String): String {
        val out = StringBuilder(value.length + 4)
        out.append('"')
        for (ch in value) {
            when (ch) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\b' -> out.append("\\b")
                '\u000C' -> out.append("\\f")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                else -> if (ch.code < 0x20) out.append("\\u%04x".format(ch.code)) else out.append(ch)
            }
        }
        out.append('"')
        return out.toString()
    }

    private class DeckJsonScanner(private val src: String) {
        private var pos = 0

        fun parseRootObject(): Map<String, Any?> {
            skipWhitespace()
            val value = parseObject(depth = 0)
            skipWhitespace()
            if (pos != src.length) {
                throw IllegalArgumentException("Unexpected trailing JSON characters.")
            }
            return value
        }

        private fun parseValue(depth: Int): Any? {
            if (depth > 16) throw IllegalArgumentException("JSON nesting exceeds depth limit.")
            skipWhitespace()
            if (pos >= src.length) throw IllegalArgumentException("Unexpected end of JSON.")
            return when (src[pos]) {
                '{' -> parseObject(depth + 1)
                '[' -> parseArray(depth + 1)
                '"' -> parseString()
                't', 'f' -> parseBoolean()
                'n' -> parseNull()
                '-', in '0'..'9' -> parseNumber()
                else -> throw IllegalArgumentException("Unexpected token '${src[pos]}' in JSON.")
            }
        }

        private fun parseObject(depth: Int): Map<String, Any?> {
            expect('{')
            skipWhitespace()
            val map = linkedMapOf<String, Any?>()
            if (peek() == '}') {
                pos++
                return map
            }
            while (true) {
                skipWhitespace()
                if (peek() != '"') throw IllegalArgumentException("Expected object key string.")
                val key = parseString()
                skipWhitespace()
                expect(':')
                map[key] = parseValue(depth)
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return map
                    }
                    else -> throw IllegalArgumentException("Expected ',' or '}' in JSON object.")
                }
            }
        }

        private fun parseArray(depth: Int): List<Any?> {
            expect('[')
            skipWhitespace()
            val list = mutableListOf<Any?>()
            if (peek() == ']') {
                pos++
                return list
            }
            while (true) {
                list.add(parseValue(depth))
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return list
                    }
                    else -> throw IllegalArgumentException("Expected ',' or ']' in JSON array.")
                }
            }
        }

        private fun parseString(): String {
            expect('"')
            val sb = StringBuilder()
            while (pos < src.length) {
                val ch = src[pos++]
                if (ch == '"') return sb.toString()
                if (ch == '\\') {
                    if (pos >= src.length) throw IllegalArgumentException("Unterminated escape sequence.")
                    when (val esc = src[pos++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (pos + 4 > src.length) throw IllegalArgumentException("Invalid unicode escape.")
                            val hex = src.substring(pos, pos + 4)
                            sb.append(hex.toInt(16).toChar())
                            pos += 4
                        }
                        else -> throw IllegalArgumentException("Unsupported JSON escape '\\$esc'.")
                    }
                } else {
                    sb.append(ch)
                }
            }
            throw IllegalArgumentException("Unterminated JSON string.")
        }

        private fun parseBoolean(): Boolean = if (src.startsWith("true", pos)) {
            pos += 4
            true
        } else if (src.startsWith("false", pos)) {
            pos += 5
            false
        } else {
            throw IllegalArgumentException("Invalid boolean literal.")
        }

        private fun parseNull(): Any? {
            if (src.startsWith("null", pos)) {
                pos += 4
                return null
            }
            throw IllegalArgumentException("Invalid null literal.")
        }

        private fun parseNumber(): Number {
            val start = pos
            if (src[pos] == '-') pos++
            while (pos < src.length && src[pos].isDigit()) pos++
            var isFloat = false
            if (pos < src.length && src[pos] == '.') {
                isFloat = true
                pos++
                while (pos < src.length && src[pos].isDigit()) pos++
            }
            val token = src.substring(start, pos)
            return if (isFloat) token.toDouble() else token.toLong()
        }

        private fun skipWhitespace() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }

        private fun peek(): Char = if (pos < src.length) src[pos] else '\u0000'

        private fun expect(expected: Char) {
            if (pos >= src.length || src[pos] != expected) {
                throw IllegalArgumentException("Expected '$expected' in JSON.")
            }
            pos++
        }
    }
}
