package com.example.data.remote

import com.example.data.model.FeedSection

data class RssFeedSource(
    val id: String,
    val name: String,
    val url: String,
    val section: FeedSection,
    val defaultCategory: String
)

object FeedSources {
    val gamingFeeds: List<RssFeedSource> = listOf(
        RssFeedSource("ign", "IGN", "https://feeds.feedburner.com/ign/games-all", FeedSection.GAMING, "industry"),
        RssFeedSource("pcgamer", "PC Gamer", "https://www.pcgamer.com/rss/", FeedSection.GAMING, "pc"),
        RssFeedSource("eurogamer", "Eurogamer", "https://www.eurogamer.net/feed", FeedSection.GAMING, "industry"),
        RssFeedSource("psblog", "PlayStation Blog", "https://blog.playstation.com/feed/", FeedSection.GAMING, "playstation"),
        RssFeedSource("xboxwire", "Xbox Wire", "https://news.xbox.com/en-us/feed/", FeedSection.GAMING, "xbox"),
        RssFeedSource("nintendolife", "Nintendo Life", "https://www.nintendolife.com/feeds/latest", FeedSection.GAMING, "nintendo"),
        RssFeedSource("kotaku", "Kotaku", "https://kotaku.com/rss", FeedSection.GAMING, "industry")
    )

    val hardwareFeeds: List<RssFeedSource> = listOf(
        RssFeedSource("tomshardware", "Tom's Hardware", "https://www.tomshardware.com/feeds/all", FeedSection.HARDWARE, "gpu"),
        RssFeedSource("techpowerup", "TechPowerUp", "https://www.techpowerup.com/rss/news", FeedSection.HARDWARE, "gpu"),
        RssFeedSource("videocardz", "VideoCardz", "https://videocardz.com/feed", FeedSection.HARDWARE, "gpu"),
        RssFeedSource("guru3d", "Guru3D", "https://www.guru3d.com/rss/news.xml", FeedSection.HARDWARE, "drivers")
    )

    // Public journalism feeds filtered for DRM, Denuvo, anti-piracy, crack reporting, & game preservation.
    // Never links to pirated downloads, torrents, or DRM bypass instructions.
    val crackWatchSourceFeeds: List<RssFeedSource> = listOf(
        RssFeedSource("torrentfreak", "TorrentFreak", "https://torrentfreak.com/feed/", FeedSection.CRACK_WATCH, "drm"),
        RssFeedSource("pcgamer_drm", "PC Gamer", "https://www.pcgamer.com/rss/", FeedSection.CRACK_WATCH, "drm"),
        RssFeedSource("eurogamer_drm", "Eurogamer", "https://www.eurogamer.net/feed", FeedSection.CRACK_WATCH, "preservation")
    )

    val crackWatchKeywords = listOf(
        "denuvo", "drm", "crack", "cracked", "anti-piracy", "piracy",
        "anti-tamper", "empress", "scene group", "drm-free", "gog",
        "preservation", "bypass", "tamper", "securom", "starforce",
        "delist", "always-online", "stop killing games"
    )
}
