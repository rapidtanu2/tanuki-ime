package com.kazumaproject.markdownhelperkeyboard.kana_typo

import com.kazumaproject.markdownhelperkeyboard.converter.candidate.CANDIDATE_TYPE_KANA_TYPO_CORRECTION
import com.kazumaproject.markdownhelperkeyboard.converter.candidate.CANDIDATE_TYPE_PARTIAL
import com.kazumaproject.markdownhelperkeyboard.converter.candidate.Candidate
import com.kazumaproject.markdownhelperkeyboard.converter.candidate.ConversionCorrection

/**
 * Pure helper for converting and merging `[校正]` candidates produced from a corrected reading
 * into the head of the normal candidate list while keeping ALL original candidates intact.
 */
object KanaTypoCandidateMerger {

    const val MAX_CORRECTION_CANDIDATES: Int = 2

    /** Score base for Rank #1 `[校正]` candidates (interior confident typo fixes). */
    const val SCORE_PRIMARY_CORRECTION_BASE: Int = Int.MIN_VALUE

    /**
     * Score base for Rank #2 `[校正]` candidates (trailing-edge edits while mid-typing).
     * Keeps the user's literal conversion untouched at Rank #1 so candidate bar never flickers
     * or hijacks active keystrokes, while placing the correction 1 tap away at Rank #2.
     */
    const val SCORE_SECONDARY_CORRECTION_BASE: Int = Int.MIN_VALUE + 1000

    /**
     * Builds up to [maxCandidates] distinct `[校正]` candidates from [convertedFromCorrectedReading].
     * Falls back to [correctedReading] itself if the converter returned no full-length candidates.
     */
    fun buildCorrectionCandidates(
        originalInput: String,
        correctedReading: String,
        convertedFromCorrectedReading: List<Candidate>,
        maxCandidates: Int = MAX_CORRECTION_CANDIDATES,
    ): List<Candidate> {
        val candidateLength = originalInput.length.coerceIn(0, UByte.MAX_VALUE.toInt()).toUByte()
        val seen = LinkedHashSet<String>()
        val results = ArrayList<Candidate>(maxCandidates)

        val fullCandidates = convertedFromCorrectedReading.filter { candidate ->
            candidate.type != CANDIDATE_TYPE_PARTIAL && candidate.string.isNotBlank()
        }

        for (cand in fullCandidates) {
            if (cand.string == originalInput) continue
            if (seen.add(cand.string)) {
                results.add(
                    Candidate(
                        string = cand.string,
                        type = CANDIDATE_TYPE_KANA_TYPO_CORRECTION,
                        length = candidateLength,
                        score = Int.MIN_VALUE + results.size,
                        yomi = correctedReading,
                    )
                )
                if (results.size >= maxCandidates) break
            }
        }

        if (results.isEmpty() && correctedReading.isNotBlank() && correctedReading != originalInput) {
            results.add(
                Candidate(
                    string = correctedReading,
                    type = CANDIDATE_TYPE_KANA_TYPO_CORRECTION,
                    length = candidateLength,
                    score = Int.MIN_VALUE,
                    yomi = correctedReading,
                )
            )
        }

        return results
    }

    /**
     * Inserts [correctionCandidates] after the top original candidates (up to 2) while preserving
     * EVERY original candidate so normal exact-reading conversions stay at Rank #1/#2.
     */
    fun mergeWithOriginal(
        originalCandidates: List<Candidate>,
        correctionCandidates: List<Candidate>,
    ): List<Candidate> {
        if (correctionCandidates.isEmpty()) return originalCandidates
        val withoutExistingCorrection = originalCandidates.filterNot {
            it.type == CANDIDATE_TYPE_KANA_TYPO_CORRECTION
        }
        val existingStrings = withoutExistingCorrection.mapTo(HashSet(withoutExistingCorrection.size)) { it.string }
        val effectiveCorrections = correctionCandidates.filterNot { it.string in existingStrings }
        if (effectiveCorrections.isEmpty()) return withoutExistingCorrection

        val headCount = minOf(2, withoutExistingCorrection.size)
        return buildList(effectiveCorrections.size + withoutExistingCorrection.size) {
            for (i in 0 until headCount) {
                add(withoutExistingCorrection[i])
            }
            addAll(effectiveCorrections)
            for (i in headCount until withoutExistingCorrection.size) {
                add(withoutExistingCorrection[i])
            }
        }
    }
}
