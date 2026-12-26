package com.example.data.remote

import com.example.data.model.FeedSection

data class RssFeedSource(
    val id: String,
    val name: String,
    val url: String,
    val section: FeedSection,
    val defaultCategory: String,
    val prefiltered: Boolean = false // True when the feed itself is already topic-scoped (e.g., DRM search RSS)
)

object FeedSources {
    val gamingFeeds: List<RssFeedSource> = listOf(
        RssFeedSource("ign", "IGN", "https://feeds.feedburner.com/ign/games-all", FeedSection.GAMING, "industry"),
        RssFeedSource("pcgamer", "PC Gamer", "https://www.pcgamer.com/rss/", FeedSection.GAMING, "pc"),
        RssFeedSource("dsogaming", "DSOGaming", "https://www.dsogaming.com/feed/", FeedSection.GAMING, "pc"),
        RssFeedSource("eurogamer", "Eurogamer", "https://www.eurogamer.net/feed", FeedSection.GAMING, "industry"),
        RssFeedSource("psblog", "PlayStation Blog", "https://blog.playstation.com/feed/", FeedSection.GAMING, "playstation"),
        RssFeedSource("xboxwire", "Xbox Wire", "https://news.xbox.com/en-us/feed/", FeedSection.GAMING, "xbox"),
        RssFeedSource("nintendolife", "Nintendo Life", "https://www.nintendolife.com/feeds/latest", FeedSection.GAMING, "nintendo"),
        RssFeedSource("kotaku", "Kotaku", "https://kotaku.com/rss", FeedSection.GAMING, "industry"),
        RssFeedSource(
            "gnews_gaming",
            "Google News",
            "https://news.google.com/rss/search?q=PC+gaming+OR+PlayStation+OR+Xbox+OR+Steam+OR+Nintendo&hl=en-US&gl=US&ceid=US:en",
            FeedSection.GAMING,
            "industry",
            prefiltered = true
        )
    )

    val hardwareFeeds: List<RssFeedSource> = listOf(
        RssFeedSource("tomshardware", "Tom's Hardware", "https://www.tomshardware.com/feeds/all", FeedSection.HARDWARE, "gpu"),
        RssFeedSource("techpowerup", "TechPowerUp", "https://www.techpowerup.com/rss/news", FeedSection.HARDWARE, "gpu"),
        RssFeedSource("videocardz", "VideoCardz", "https://videocardz.com/feed", FeedSection.HARDWARE, "gpu"),
        RssFeedSource("wccftech", "Wccftech", "https://wccftech.com/feed/", FeedSection.HARDWARE, "gpu"),
        RssFeedSource("guru3d", "Guru3D", "https://www.guru3d.com/rss/news.xml", FeedSection.HARDWARE, "drivers")
    )

    // Public journalism feeds covering DRM, Denuvo, anti-piracy, crack reporting & game preservation.
    // Never hosts or links to pirated downloads, torrents, or DRM bypass instructions.
    val crackWatchSourceFeeds: List<RssFeedSource> = listOf(
        RssFeedSource(
            "gnews_denuvo",
            "Google News",
            "https://news.google.com/rss/search?q=Denuvo+OR+%22game+DRM%22+OR+%22cracked+game%22+OR+%22anti-piracy%22+PC&hl=en-US&gl=US&ceid=US:en",
            FeedSection.CRACK_WATCH,
            "denuvo",
            prefiltered = true
        ),
        RssFeedSource(
            "gnews_preservation",
            "Google News",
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
        RssFeedSource("dsogaming_drm", "DSOGaming", "https://www.dsogaming.com/feed/", FeedSection.CRACK_WATCH, "drm"),
        RssFeedSource("pcgamer_drm", "PC Gamer", "https://www.pcgamer.com/rss/", FeedSection.CRACK_WATCH, "drm"),
        RssFeedSource("eurogamer_drm", "Eurogamer", "https://www.eurogamer.net/feed", FeedSection.CRACK_WATCH, "preservation")
    )

    val crackWatchKeywords = listOf(
        "denuvo", "drm", "crack", "cracked", "anti-piracy", "piracy", "pirated",
        "anti-tamper", "empress", "scene", "drm-free", "gog", "cracker",
        "preservation", "bypass", "tamper", "securom", "starforce",
        "delist", "always-online", "stop killing games", "emulat", "switch piracy",
        "dmca", "copyright", "takedown", "lawsuit", "valve", "offline"
    )
}
