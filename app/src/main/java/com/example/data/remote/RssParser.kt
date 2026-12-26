package com.example.data.remote

import android.util.Xml
import com.example.data.local.ArticleEntity
import com.example.data.model.CrackStatus
import com.example.data.model.FeedSection
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.io.InputStreamReader
import java.io.Reader
import java.io.StringReader
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class FeedParseResult(
    val articles: List<ArticleEntity>,
    val format: String,           // rss2 | rss1 | atom | unknown
    val warning: String? = null
)

object RssParser {

    fun parse(
        xml: String,
        source: RssFeedSource,
        existingBookmarkedIds: Set<String> = emptySet(),
        maxItems: Int = 45
    ): List<ArticleEntity> = parseWithMeta(xml, source, existingBookmarkedIds, maxItems).articles

    fun parseWithMeta(
        xml: String,
        source: RssFeedSource,
        existingBookmarkedIds: Set<String> = emptySet(),
        maxItems: Int = 45
    ): FeedParseResult = parseFromReader(StringReader(xml.trimStart('\uFEFF', ' ', '\n', '\r', '\t')), source, existingBookmarkedIds, maxItems)

    fun parseStreamWithMeta(
        inputStream: InputStream,
        source: RssFeedSource,
        existingBookmarkedIds: Set<String> = emptySet(),
        maxItems: Int = 45
    ): FeedParseResult = InputStreamReader(inputStream, Charsets.UTF_8).use { reader ->
        parseFromReader(reader, source, existingBookmarkedIds, maxItems)
    }

    private fun parseFromReader(
        reader: Reader,
        source: RssFeedSource,
        existingBookmarkedIds: Set<String>,
        maxItems: Int
    ): FeedParseResult {
        val articles = mutableListOf<ArticleEntity>()
        val seenKeys = mutableSetOf<String>()
        var format = "unknown"
        var warning: String? = null

        try {
            val parser = Xml.newPullParser().apply {
                setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                setInput(reader)
            }

            var insideItem = false
            var isAtomEntry = false
            var title = ""
            var link = ""
            var rss1AboutLink = ""
            var description = ""
            var pubDate = ""
            var publisherOverride: String? = null
            var imageUrl: String? = null
            var rootDetected = false

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT && articles.size < maxItems) {
                val name = parser.name?.lowercase(Locale.US) ?: ""
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        if (!rootDetected) {
                            rootDetected = true
                            format = when {
                                name == "rss" -> "rss2"
                                name == "feed" -> "atom"
                                name == "rdf:rdf" || name.endsWith(":rdf") || name == "rdf" -> "rss1"
                                else -> "unknown"
                            }
                        }
                        when (name) {
                            "item" -> {
                                insideItem = true
                                isAtomEntry = false
                                title = ""; link = ""; description = ""; pubDate = ""
                                publisherOverride = null; imageUrl = null
                                rss1AboutLink = parser.getAttributeValue(null, "rdf:about")
                                    ?: parser.getAttributeValue(null, "about")
                                    ?: ""
                            }
                            "entry" -> {
                                insideItem = true
                                isAtomEntry = true
                                title = ""; link = ""; description = ""; pubDate = ""
                                publisherOverride = null; imageUrl = null; rss1AboutLink = ""
                            }
                            "title" -> if (insideItem) title = safeNextText(parser)
                            "source" -> if (insideItem) {
                                val srcText = stripHtml(safeNextText(parser)).trim()
                                if (srcText.isNotBlank()) publisherOverride = srcText
                            }
                            "link" -> if (insideItem) {
                                val href = parser.getAttributeValue(null, "href")
                                val rel = parser.getAttributeValue(null, "rel")?.lowercase(Locale.US)
                                val type = parser.getAttributeValue(null, "type")?.lowercase(Locale.US)
                                if (!href.isNullOrBlank()) {
                                    if (rel == "enclosure" && (type == null || type.startsWith("image")) && imageUrl == null) {
                                        imageUrl = sanitizeImageUrl(href)
                                    } else if (rel == null || rel == "alternate") {
                                        link = href.trim()
                                    }
                                } else {
                                    val text = safeNextText(parser)
                                    if (text.isNotBlank() && link.isBlank()) link = text.trim()
                                }
                            }
                            "description", "summary", "content:encoded", "content", "media:description" -> {
                                if (insideItem) {
                                    val raw = safeNextText(parser)
                                    if (imageUrl == null) imageUrl = extractFirstImage(raw)
                                    if (description.isBlank() || name == "description" || name == "summary") {
                                        val cleaned = stripHtml(raw)
                                        if (cleaned.isNotBlank()) description = cleaned.take(480)
                                    }
                                }
                            }
                            "pubdate", "published", "updated", "dc:date", "date" -> {
                                if (insideItem && pubDate.isBlank()) pubDate = safeNextText(parser)
                            }
                            "media:content", "media:thumbnail", "enclosure" -> {
                                if (insideItem && imageUrl == null) {
                                    val url = parser.getAttributeValue(null, "url")
                                    val type = parser.getAttributeValue(null, "type")?.lowercase(Locale.US)
                                    val medium = parser.getAttributeValue(null, "medium")?.lowercase(Locale.US)
                                    val looksImage = type == null || type.startsWith("image") || medium == "image" ||
                                        url?.lowercase(Locale.US)?.let { it.contains(".jpg") || it.contains(".jpeg") || it.contains(".png") || it.contains(".webp") } == true
                                    if (!url.isNullOrBlank() && looksImage) {
                                        imageUrl = sanitizeImageUrl(url)
                                    }
                                }
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (insideItem && ((name == "item" && !isAtomEntry) || (name == "entry" && isAtomEntry))) {
                            insideItem = false
                            var cleanTitle = stripHtml(title).trim()
                            val rawLink = link.ifBlank { rss1AboutLink }.trim()
                            val cleanLink = sanitizeArticleUrl(rawLink)

                            if (cleanTitle.isNotBlank() && cleanLink.startsWith("http")) {
                                var resolvedSource = publisherOverride?.takeIf { it.isNotBlank() } ?: source.name
                                if (source.id.startsWith("gnews_") && cleanTitle.contains(" - ")) {
                                    val lastDash = cleanTitle.lastIndexOf(" - ")
                                    if (lastDash > 12) {
                                        val maybePub = cleanTitle.substring(lastDash + 3).trim()
                                        if (maybePub.length in 2..42) {
                                            resolvedSource = publisherOverride ?: maybePub
                                            cleanTitle = cleanTitle.substring(0, lastDash).trim()
                                        }
                                    }
                                }

                                val keep = when {
                                    source.section != FeedSection.CRACK_WATCH -> true
                                    source.prefiltered -> true
                                    else -> {
                                        val haystack = "$cleanTitle $description".lowercase(Locale.US)
                                        FeedSources.crackWatchKeywords.any { haystack.contains(it) }
                                    }
                                }

                                if (keep) {
                                    val canonicalUrl = normalizeUrlForDedup(cleanLink)
                                    val titleFp = cleanTitle.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "").take(48)
                                    val dedupKey = "${source.section.value}|$canonicalUrl"
                                    val titleKey = "${source.section.value}|t:$titleFp"
                                    if (seenKeys.add(dedupKey) && (titleFp.length < 16 || seenKeys.add(titleKey))) {
                                        val id = sha1(dedupKey).take(18)
                                        val ts = parseDate(pubDate)
                                        val label = if (pubDate.isNotBlank()) formatRawDateLabel(pubDate, ts) else ""
                                        val category = inferCategory(cleanTitle, description, source)
                                        val safeSummary = description.ifBlank { cleanTitle }
                                        articles.add(
                                            ArticleEntity(
                                                id = id,
                                                title = cleanTitle,
                                                summary = safeSummary,
                                                url = cleanLink,
                                                sourceName = resolvedSource,
                                                section = source.section.value,
                                                category = category,
                                                imageUrl = imageUrl,
                                                publishedAt = ts,
                                                publishedLabel = label,
                                                isBookmarked = id in existingBookmarkedIds,
                                                isTrending = articles.size < 3 && source.section != FeedSection.CRACK_WATCH
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (ex: Exception) {
            warning = ex.message?.take(120) ?: "Malformed XML"
        }
        return FeedParseResult(
            articles = articles.sortedByDescending { it.publishedAt },
            format = format,
            warning = warning
        )
    }

    fun inferCrackStatusFromHeadline(title: String, summary: String): CrackStatus {
        val text = "$title $summary".lowercase(Locale.US)
        return when {
            text.contains("drm-free") || text.contains("without drm") || text.contains("no drm") ||
                text.contains("removes denuvo") || text.contains("removed denuvo") || text.contains("drops denuvo") ||
                text.contains("ditches denuvo") || text.contains("denuvo-free") || text.contains("on gog") ->
                CrackStatus.DRM_FREE
            text.contains("unconfirmed") || text.contains("rumor") || text.contains("rumour") ||
                text.contains("alleged") || text.contains("claims to") || text.contains("reportedly") ->
                CrackStatus.UNCONFIRMED
            text.contains("has been cracked") || text.contains("is cracked") || text.contains("denuvo cracked") ||
                text.contains("cracked after") || text.contains("cracked by") || text.contains("got cracked") ||
                text.contains("was cracked") || text.contains("cracks denuvo") ->
                CrackStatus.CRACKED
            text.contains("remains uncracked") || text.contains("not cracked") || text.contains("uncracked") ||
                text.contains("includes denuvo") || text.contains("uses denuvo") || text.contains("will have denuvo") ||
                text.contains("features denuvo") || text.contains("denuvo protection") || text.contains("launches with denuvo") ->
                CrackStatus.NOT_CRACKED
            else -> CrackStatus.UNKNOWN
        }
    }

    private fun inferCategory(title: String, summary: String, source: RssFeedSource): String {
        val text = "$title $summary".lowercase(Locale.US)
        return when (source.section) {
            FeedSection.HARDWARE -> when {
                text.contains("nvidia") || text.contains("geforce") || text.contains("rtx") || text.contains("dlss") -> "nvidia"
                text.contains("amd") || text.contains("radeon") || text.contains("ryzen") || text.contains("fsr") -> "amd"
                text.contains("intel") || text.contains("arc ") || text.contains("core ultra") || text.contains("xeon") -> "intel"
                text.contains("driver") || text.contains("adrenalin") || text.contains("game ready") || text.contains("mesa") -> "drivers"
                text.contains("keyboard") || text.contains("mouse") || text.contains("headset") || text.contains("controller") || text.contains("peripheral") -> "peripherals"
                text.contains("monitor") || text.contains("oled") || text.contains("display") || text.contains("refresh rate") -> "monitors"
                text.contains("ddr5") || text.contains("ddr4") || text.contains("memory kit") || text.contains(" ram ") -> "ram"
                text.contains("ssd") || text.contains("nvme") || text.contains("pcie 5") || text.contains("storage") -> "storage"
                text.contains("motherboard") || text.contains("chipset") || text.contains("x870") || text.contains("b850") || text.contains("z890") -> "motherboard"
                text.contains("laptop") || text.contains("notebook") || text.contains("handheld") -> "laptops"
                text.contains("cpu") || text.contains("processor") || text.contains("chip") -> "cpu"
                text.contains("gpu") || text.contains("graphics card") || text.contains("vram") -> "gpu"
                else -> source.defaultCategory
            }
            FeedSection.CRACK_WATCH -> when {
                text.contains("denuvo") -> "denuvo"
                text.contains("preservation") || text.contains("gog") || text.contains("stop killing games") || text.contains("emulat") || text.contains("archive") -> "preservation"
                text.contains("scene") || text.contains("release group") || text.contains("empress") -> "scene"
                text.contains("anti-piracy") || text.contains("piracy") || text.contains("lawsuit") || text.contains("dmca") || text.contains("takedown") -> "anti_piracy"
                else -> source.defaultCategory
            }
            FeedSection.GAMING -> when {
                text.contains("playstation") || text.contains("ps5") || text.contains("ps4") || text.contains("sony") -> "playstation"
                text.contains("xbox") || text.contains("game pass") -> "xbox"
                text.contains("nintendo") || text.contains("switch") -> "nintendo"
                text.contains("epic games") -> "epic"
                text.contains("steam") || text.contains("valve") -> "steam"
                text.contains("pc ") || text.contains("pc gaming") -> "pc"
                else -> source.defaultCategory
            }
        }
    }

    private fun safeNextText(parser: XmlPullParser): String {
        return try {
            parser.nextText().orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    private fun stripHtml(raw: String): String {
        return raw
            .replace(Regex("<script[^>]*>[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<style[^>]*>[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&#8217;", "'")
            .replace("&#8216;", "'")
            .replace("&#8220;", "\"")
            .replace("&#8221;", "\"")
            .replace("&#8211;", "-")
            .replace("&#8212;", "—")
            .replace(Regex("&#(\\d+);")) { m ->
                m.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: ""
            }
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun extractFirstImage(html: String): String? {
        val match = Regex("""<img[^>]+src\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE).find(html)
        return match?.groupValues?.getOrNull(1)?.let { sanitizeImageUrl(it) }
    }

    private fun sanitizeArticleUrl(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.startsWith("https://") -> trimmed
            trimmed.startsWith("http://") -> trimmed.replaceFirst("http://", "https://")
            else -> ""
        }
    }

    private fun sanitizeImageUrl(raw: String): String? {
        val trimmed = raw.trim().replace("&amp;", "&")
        return when {
            trimmed.startsWith("https://") -> trimmed
            trimmed.startsWith("http://") -> trimmed.replaceFirst("http://", "https://")
            else -> null
        }
    }

    fun normalizeUrlForDedup(url: String): String {
        val noFragment = url.substringBefore('#')
        val base = noFragment.substringBefore('?').trimEnd('/').lowercase(Locale.US)
        val query = noFragment.substringAfter('?', "")
        if (query.isBlank()) return base
        val keepParams = query.split('&')
            .filter { pair ->
                val key = pair.substringBefore('=').lowercase(Locale.US)
                key.isNotBlank() && !key.startsWith("utm_") &&
                    key !in setOf("ref", "guccounter", "guce_referrer", "fbclid", "gclid", "mc_cid", "mc_eid")
            }
            .sorted()
        return if (keepParams.isEmpty()) base else "$base?${keepParams.joinToString("&")}"
    }

    private val datePatterns = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm:ss z",
        "dd MMM yyyy HH:mm:ss Z",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd HH:mm:ss"
    )

    private val twoDigitYearPatterns = listOf(
        "EEE, dd MMM yy HH:mm:ss Z",     // Official AMD & Intel newsroom RSS format
        "EEE, dd MMM yy HH:mm:ss z",
        "dd MMM yy HH:mm:ss Z"
    )

    private val hasTwoDigitYearRegex = Regex("""\b\d{1,2}\s+[A-Za-z]{3}\s+\d{2}\s+\d{2}:\d{2}""")

    internal fun parseDate(raw: String): Long {
        if (raw.isBlank()) return 0L
        val clean = raw.trim()
        val useTwoDigit = hasTwoDigitYearRegex.containsMatchIn(clean)
        val patterns = if (useTwoDigit) twoDigitYearPatterns + datePatterns else datePatterns
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                    timeZone = TimeZone.getTimeZone("UTC")
                    if (pattern.contains(" yy ")) {
                        // Anchor 2-digit years into 2000..2099
                        set2DigitYearStart(Date(946_684_800_000L)) // 2000-01-01T00:00:00Z
                    }
                }
                val parsed = sdf.parse(clean)
                if (parsed != null && parsed.time > 788_918_400_000L) { // after 1995-01-01
                    return parsed.time
                }
            } catch (_: Exception) {
            }
        }
        return 0L
    }

    private fun formatRawDateLabel(raw: String, ts: Long): String {
        if (ts > 0L) {
            val out = SimpleDateFormat("MMM dd, yyyy", Locale.US)
            return out.format(Date(ts))
        }
        return raw.take(16).trim()
    }

    private fun sha1(input: String): String {
        val md = MessageDigest.getInstance("SHA-1")
        val bytes = md.digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
