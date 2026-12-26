package com.example.data.remote

import com.example.data.local.NewsSourceEntity
import com.example.data.model.FeedSection

data class RssFeedSource(
    val id: String,
    val name: String,
    val url: String,
    val section: FeedSection,
    val defaultCategory: String,
    val prefiltered: Boolean = false,
    val defaultEnabled: Boolean = true,
    val statusNote: String? = null
) {
    fun toEntity(): NewsSourceEntity = NewsSourceEntity(
        id = id,
        name = name,
        url = url,
        section = section.value,
        defaultCategory = defaultCategory,
        prefiltered = prefiltered,
        isEnabled = defaultEnabled,
        lastStatus = if (defaultEnabled) "pending" else "disabled",
        statusNote = statusNote
    )
}

fun NewsSourceEntity.toFeedSource(): RssFeedSource = RssFeedSource(
    id = id,
    name = name,
    url = url,
    section = FeedSection.entries.find { it.value == section } ?: FeedSection.GAMING,
    defaultCategory = defaultCategory,
    prefiltered = prefiltered,
    defaultEnabled = isEnabled,
    statusNote = statusNote
)

object FeedSources {
    // Live-validated on 2026-12-26 against real HTTP endpoints.
    val gamingFeeds: List<RssFeedSource> = listOf(
        RssFeedSource("ign", "IGN", "https://www.ign.com/rss/v2/articles/feed", FeedSection.GAMING, "industry"),
        RssFeedSource("pcgamer", "PC Gamer", "https://www.pcgamer.com/rss/", FeedSection.GAMING, "pc", statusNote = "Large XML (~5 MB) — streamed via PullParser"),
        RssFeedSource("eurogamer", "Eurogamer", "https://www.eurogamer.net/feed", FeedSection.GAMING, "industry"),
        RssFeedSource("gamespot", "GameSpot", "https://www.gamespot.com/feeds/mashup/", FeedSection.GAMING, "industry"),
        RssFeedSource("polygon", "Polygon", "https://www.polygon.com/feed/", FeedSection.GAMING, "industry"),
        RssFeedSource("kotaku", "Kotaku", "https://kotaku.com/feed", FeedSection.GAMING, "industry"),
        RssFeedSource("rps", "Rock Paper Shotgun", "https://www.rockpapershotgun.com/feed", FeedSection.GAMING, "pc"),
        RssFeedSource("vgc", "VGC", "https://www.videogameschronicle.com/feed/", FeedSection.GAMING, "industry"),
        RssFeedSource("gamedev", "Game Developer", "https://www.gamedeveloper.com/rss.xml", FeedSection.GAMING, "industry"),
        RssFeedSource("verge_gaming", "The Verge Gaming", "https://www.theverge.com/rss/games/index.xml", FeedSection.GAMING, "industry"),
        RssFeedSource("psblog", "PlayStation Blog", "https://blog.playstation.com/feed/", FeedSection.GAMING, "playstation"),
        RssFeedSource("nintendolife", "Nintendo Life", "https://www.nintendolife.com/feeds/latest", FeedSection.GAMING, "nintendo"),
        RssFeedSource("dsogaming", "DSOGaming", "https://www.dsogaming.com/feed/", FeedSection.GAMING, "pc"),
        RssFeedSource(
            "gnews_xbox",
            "Xbox Wire (Index)",
            "https://news.google.com/rss/search?q=Xbox+OR+%22Game+Pass%22+site:news.xbox.com&hl=en-US&gl=US&ceid=US:en",
            FeedSection.GAMING,
            "xbox",
            prefiltered = true,
            statusNote = "Public Google News RSS index for official Xbox Wire articles"
        ),
        RssFeedSource(
            "xboxwire_direct",
            "Xbox Wire (Direct)",
            "https://news.xbox.com/en-us/feed/",
            FeedSection.GAMING,
            "xbox",
            defaultEnabled = false,
            statusNote = "Disabled: HTTP 403 Forbidden from news.xbox.com on automated RSS requests"
        )
    )

    // Validated official newsrooms (NVIDIA, AMD, Intel) + leading hardware journalism RSS feeds.
    val hardwareFeeds: List<RssFeedSource> = listOf(
        RssFeedSource(
            "nvidia_releases",
            "NVIDIA Newsroom",
            "https://nvidianews.nvidia.com/releases.xml",
            FeedSection.HARDWARE,
            "nvidia",
            statusNote = "Official NVIDIA press release RSS (nvidianews.nvidia.com/rss is HTML)"
        ),
        RssFeedSource(
            "nvidia_blog",
            "NVIDIA Blog",
            "https://blogs.nvidia.com/feed/",
            FeedSection.HARDWARE,
            "nvidia"
        ),
        RssFeedSource(
            "amd_news",
            "AMD Press Releases",
            "https://ir.amd.com/news-events/press-releases/rss",
            FeedSection.HARDWARE,
            "amd",
            statusNote = "Official AMD investor/newsroom RSS feed"
        ),
        RssFeedSource(
            "intel_news",
            "Intel Newsroom",
            "https://www.intc.com/news-events/press-releases/rss",
            FeedSection.HARDWARE,
            "intel",
            statusNote = "Official Intel newsroom RSS feed"
        ),
        RssFeedSource(
            "techpowerup_news",
            "TechPowerUp News",
            "https://www.techpowerup.com/rss/news",
            FeedSection.HARDWARE,
            "gpu",
            statusNote = "Direct XML endpoint (/rss/ directory is HTML)"
        ),
        RssFeedSource(
            "techpowerup_reviews",
            "TechPowerUp Reviews",
            "https://www.techpowerup.com/rss/reviews",
            FeedSection.HARDWARE,
            "gpu"
        ),
        RssFeedSource(
            "tomshardware",
            "Tom's Hardware",
            "https://www.tomshardware.com/feeds.xml",
            FeedSection.HARDWARE,
            "gpu"
        ),
        RssFeedSource("wccftech", "Wccftech", "https://wccftech.com/feed/", FeedSection.HARDWARE, "gpu"),
        RssFeedSource("techspot", "TechSpot", "https://www.techspot.com/backend.xml", FeedSection.HARDWARE, "gpu"),
        RssFeedSource("arstechnica_hw", "Ars Technica", "https://feeds.arstechnica.com/arstechnica/gadgets", FeedSection.HARDWARE, "cpu"),
        RssFeedSource("phoronix", "Phoronix", "https://www.phoronix.com/rss.php", FeedSection.HARDWARE, "drivers"),
        RssFeedSource(
            "videocardz",
            "VideoCardz",
            "https://videocardz.com/feed",
            FeedSection.HARDWARE,
            "gpu",
            defaultEnabled = false,
            statusNote = "Disabled: HTTP 403 Forbidden — publisher blocks automated RSS fetches"
        ),
        RssFeedSource(
            "guru3d",
            "Guru3D",
            "https://www.guru3d.com/rss/news.xml",
            FeedSection.HARDWARE,
            "drivers",
            defaultEnabled = false,
            statusNote = "Disabled: HTTP 404 Not Found — legacy RSS endpoint unavailable"
        )
    )

    // Public journalism feeds covering DRM, Denuvo, scene/anti-piracy news & game preservation ONLY.
    // Never hosts or links to pirated downloads, torrents, or DRM bypass instructions.
    val crackWatchSourceFeeds: List<RssFeedSource> = listOf(
        RssFeedSource(
            "gnews_denuvo",
            "Google News · DRM",
            "https://news.google.com/rss/search?q=Denuvo+OR+%22game+DRM%22+OR+%22cracked+game%22+OR+%22anti-piracy%22+PC&hl=en-US&gl=US&ceid=US:en",
            FeedSection.CRACK_WATCH,
            "denuvo",
            prefiltered = true
        ),
        RssFeedSource(
            "gnews_preservation",
            "Google News · Preservation",
            "https://news.google.com/rss/search?q=%22video+game+preservation%22+OR+%22DRM-free%22+GOG+OR+%22Stop+Killing+Games%22&hl=en-US&gl=US&ceid=US:en",
            FeedSection.CRACK_WATCH,
            "preservation",
            prefiltered = true
        ),
        RssFeedSource(
            "torrentfreak",
            "TorrentFreak",
            "https://torrentfreak.com/feed/",
            FeedSection.CRACK_WATCH,
            "anti_piracy",
            prefiltered = true
        ),
        RssFeedSource("dsogaming_drm", "DSOGaming (DRM)", "https://www.dsogaming.com/feed/", FeedSection.CRACK_WATCH, "drm"),
        RssFeedSource("pcgamer_drm", "PC Gamer (DRM)", "https://www.pcgamer.com/rss/", FeedSection.CRACK_WATCH, "drm"),
        RssFeedSource("eurogamer_drm", "Eurogamer (DRM)", "https://www.eurogamer.net/feed", FeedSection.CRACK_WATCH, "preservation"),
        RssFeedSource("kotaku_drm", "Kotaku (DRM)", "https://kotaku.com/feed", FeedSection.CRACK_WATCH, "anti_piracy")
    )

    val allSources: List<RssFeedSource> = gamingFeeds + hardwareFeeds + crackWatchSourceFeeds

    val crackWatchKeywords = listOf(
        "denuvo", "drm", "crack", "cracked", "anti-piracy", "piracy", "pirated",
        "anti-tamper", "empress", "scene", "drm-free", "gog", "cracker",
        "preservation", "bypass", "tamper", "securom", "starforce",
        "delist", "always-online", "stop killing games", "emulat", "switch piracy",
        "dmca", "copyright", "takedown", "lawsuit", "offline"
    )
}
