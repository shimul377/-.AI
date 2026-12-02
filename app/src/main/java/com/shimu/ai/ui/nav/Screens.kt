package com.shimu.ai.ui.nav

enum class Screen(val route: String, val title: String) {
    Splash("splash", "SHIMU AI"),
    Home("home", "হোম"),
    Voice("voice", "ভয়েস অ্যাসিস্ট্যান্ট"),
    Chat("chat", "চ্যাট"),
    Phone("phone", "ফোন কন্ট্রোল"),
    Memory("memory", "মেমরি"),
    Plugins("plugins", "প্লাগইন ম্যানেজার"),
    ApiSettings("api", "API সেটিংস"),
    Permissions("permissions", "পারমিশন সেন্টার"),
    Automation("automation", "অটোমেশন"),
    Security("security", "সিকিউরিটি সেন্টার"),
    Log("log", "অ্যাক্টিভিটি লগ"),
    About("about", "SHIMU সম্পর্কে")
}
