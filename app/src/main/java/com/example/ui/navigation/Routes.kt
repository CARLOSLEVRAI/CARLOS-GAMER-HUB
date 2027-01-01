package com.example.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val NEWS = "news"
    const val FPS_LAB = "fps_lab"
    const val PC_BUILDER = "pc_builder"
    const val PROFILE = "profile"

    const val CRACK_WATCH = "crack_watch"
    const val HARDWARE_NEWS = "hardware_news"
    const val DEALS = "deals"
    const val GAME_LIBRARY = "game_library"
    const val BENCHMARK_HUB = "benchmark_hub"
    const val MY_SETUP = "my_setup"
    const val GLOBAL_SEARCH = "global_search"
    const val FAVORITES = "favorites"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"
    const val SOURCE_MANAGER = "source_manager"
    const val FORUM = "forum"
    const val FORUM_POST_DETAIL = "forum_post_detail/{postId}"
    const val FORUM_CREATE_POST = "forum_create_post"
    const val PROFILE_EDIT = "profile_edit"

    const val ARTICLE_DETAIL = "article_detail/{articleId}"
    const val DEAL_DETAIL = "deal_detail/{dealId}"
    const val GAME_DETAIL = "game_detail/{gameId}"

    fun articleDetail(id: String) = "article_detail/$id"
    fun dealDetail(id: String) = "deal_detail/$id"
    fun gameDetail(id: String) = "game_detail/$id"
    fun forumPostDetail(postId: String) = "forum_post_detail/$postId"

    val bottomNavRoutes = setOf(HOME, NEWS, FPS_LAB, PC_BUILDER, PROFILE)
}
