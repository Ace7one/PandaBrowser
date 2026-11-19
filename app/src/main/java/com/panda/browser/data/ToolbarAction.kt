package com.panda.browser.data

enum class ToolbarAction(val id: String, val title: String) {
    HOME("home", "Home"),
    BACK("back", "Back"),
    FORWARD("forward", "Forward"),
    RELOAD("reload", "Reload"),
    BOOKMARKS("bookmarks", "Bookmarks"),
    HISTORY("history", "History"),
    DOWNLOADS("downloads", "Downloads"),
    DESKTOP_SITE("desktop_site", "Desktop Site"),
    ZOOM("zoom", "Zoom"),
    TRANSLATE("translate", "Translate"),
    READING_MODE("reading_mode", "Reading Mode"),
    SHARE("share", "Share"),
    TABS("tabs", "Tab Switcher"),
    QUICK_TOOLS("quick_tools", "Quick Tools"),
    NEW_TAB("new_tab", "New Tab");

    companion object {
        val defaultActions = listOf(
            HOME,
            BACK,
            FORWARD,
            RELOAD,
            TABS,
            QUICK_TOOLS,
            NEW_TAB
        )
    }
}

enum class ToolbarPosition(val id: String, val title: String) {
    BOTTOM("BOTTOM", "Bottom (Thumb-friendly)"),
    TOP("TOP", "Top (Classic)")
}

