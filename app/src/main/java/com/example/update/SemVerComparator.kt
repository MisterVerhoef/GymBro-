package com.example.update

/**
 * Pure Kotlin semantic version comparison and GitHub repository slug validation.
 */
object SemVerComparator {

    private val REPO_SLUG_REGEX = Regex("^[A-Za-z0-9._-]+/[A-Za-z0-9._-]+$")
    private val GITHUB_URL_REGEX = Regex(
        "^(?:https?://)?(?:www\\.)?github\\.com/([A-Za-z0-9._-]+/[A-Za-z0-9._-]+?)(?:\\.git)?(?:/.*)?$",
        RegexOption.IGNORE_CASE
    )

    data class ParsedVersion(
        val numbers: List<Int>,
        val isPreRelease: Boolean
    )

    /**
     * Normalizes either "owner/repo" or "https://github.com/owner/repo" into "owner/repo".
     * Returns null if invalid.
     */
    fun normalizeGitHubRepo(rawInput: String): String? {
        val trimmed = rawInput.trim().trim('/')
        if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) return null

        val urlMatch = GITHUB_URL_REGEX.matchEntire(trimmed)
        val candidate = urlMatch?.groupValues?.getOrNull(1) ?: trimmed
        return if (REPO_SLUG_REGEX.matches(candidate)) candidate else null
    }

    /**
     * Parses version strings such as "1.0", "v1.2.3", "V2.0.0-beta.1", or "1.4.2+42".
     */
    fun parseVersion(raw: String): ParsedVersion? {
        val trimmed = raw.trim().removePrefix("v").removePrefix("V")
        if (trimmed.isEmpty()) return null

        val withoutBuild = trimmed.substringBefore('+')
        val dashIndex = withoutBuild.indexOf('-')
        val corePart = if (dashIndex >= 0) withoutBuild.substring(0, dashIndex) else withoutBuild
        val isPreRelease = dashIndex >= 0 && withoutBuild.substring(dashIndex + 1).isNotBlank()

        if (corePart.isEmpty()) return null
        val segments = corePart.split('.').map { seg ->
            seg.toIntOrNull() ?: return null
        }
        if (segments.isEmpty()) return null
        return ParsedVersion(numbers = segments, isPreRelease = isPreRelease)
    }

    /**
     * Returns true strictly when [candidate] represents a newer version than [current].
     */
    fun isNewerVersion(current: String, candidate: String): Boolean {
        val cur = parseVersion(current) ?: return false
        val cand = parseVersion(candidate) ?: return false

        val maxLen = maxOf(cur.numbers.size, cand.numbers.size)
        for (i in 0 until maxLen) {
            val curVal = cur.numbers.getOrElse(i) { 0 }
            val candVal = cand.numbers.getOrElse(i) { 0 }
            if (candVal != curVal) {
                return candVal > curVal
            }
        }
        // Same numeric version: a stable release is newer than a pre-release (e.g. 1.2.0 > 1.2.0-beta)
        return cur.isPreRelease && !cand.isPreRelease
    }

    /**
     * Strips leading 'v'/'V' for consistent display.
     */
    fun cleanVersionDisplay(raw: String): String =
        raw.trim().removePrefix("v").removePrefix("V")
}
