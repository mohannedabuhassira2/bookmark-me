package com.mohannedabuhassira.bookmarkme.features.bookmarks

/** Links to try metadata on, by site: a label and its URL. For testing the add-link sheet. */
internal val TEST_LINKS: List<Pair<String, List<Pair<String, String>>>> = listOf(
    "YouTube" to listOf(
        "Video" to "https://www.youtube.com/watch?v=hQncT4Hswhw",
        "Short" to "https://www.youtube.com/shorts/UE6J-XG6I4M",
        "Post" to "https://youtube.com/post/Ugkxkl4GNHc3Ya1bk-iVh1MRD85WGdLmOzeq?si=LEoLG7HaKHzv5KWE"
    ),
    "Facebook" to listOf(
        "Image" to "https://www.facebook.com/permalink.php?story_fbid=pfbid031iWecehza9M42V7fQvAHCprh1wBMXLjh7goB8upJMUrRCQQ6LtaS9YV5K3vohhJ1l&id=61576747526892",
        "Text" to "https://www.facebook.com/haithem.ezzat/posts/pfbid02xwePk7yy5mUNLGsFMs6JtLpLhF8ysyMVNJ3baCgx7yVHQmimeFMqKPwNy15npDS8l",
        "Video" to "https://fb.watch/LvIFdZeWjk/",
        "Multi Image" to "https://www.facebook.com/NASA/posts/pfbid02TG4Fn2heRmMP3WFu7Yg6JZVAXNbiRuMrfzL3E6LZ6YrWo7j8ncWHKw56oiSWFQbml",
        "Reel" to "https://www.facebook.com/share/v/19kFLW4jQL/"
    ),
    "Instagram" to listOf(
        "Image" to "https://www.instagram.com/p/Dgs331wIy15/",
        "Multi Image" to "https://www.instagram.com/p/Dg3cixIjprl/",
        "Video Post" to "https://www.instagram.com/reel/DgfnGKDOMP_/",
        "Reel" to "https://www.instagram.com/reel/DdyhbfkMfjT/"
    ),
    "Reddit" to listOf(
        "Text" to "https://www.reddit.com/r/germany/s/ccUG8NtWPW",
        "Image" to "https://www.reddit.com/r/ProgrammerHumor/s/zaXH8KpaXT",
        "Multi Image" to "https://www.reddit.com/r/whatisit/s/52xSiSoGWY",
        "Video" to "https://www.reddit.com/r/interestingasfuck/s/447PhTb4Hx"
    ),
    "Threads" to listOf(
        "Text" to "https://www.threads.com/share/HsSL49Ki9",
        "Image" to "https://www.threads.com/share/F5OaS6G_2",
        "Multi Image" to "https://www.threads.com/share/Is7t_pxJM",
        "Video" to "https://www.threads.com/share/FL4J7lmvO"
    ),
    "X (Twitter)" to listOf(
        "X Text" to "https://x.com/__adi18/status/2133902915517710842?s=20",
        "X Image" to "https://x.com/GaryWilliamsIT/status/2132923288041197660",
        "X Video" to "https://x.com/IffW/status/2132807990382100682",
        "X Quote Repost" to "https://x.com/Iorel_X/status/2044804713678258621",
        "X Profile" to "https://x.com/nasa"
    ),
    "TikTok" to listOf(
        "Video" to "https://www.tiktok.com/@temsbaby/video/7625065799304138005",
        "Video (Query Params)" to "https://www.tiktok.com/@zaralarsson/video/7608366870659337494?lang=en",
        "Old Video" to "https://www.tiktok.com/@scout2015/video/6718335390845095173",
        "Brand Video" to "https://www.tiktok.com/@tiktok/video/7704834703446117662",
        "Profile" to "https://www.tiktok.com/@nasa"
    ),
    "Other" to listOf(
        "GitHub Repo" to "https://github.com/saket/unfurl",
        "Wikipedia" to "https://en.wikipedia.org/wiki/Open_Graph_protocol",
        "News" to "https://www.bbc.com/news",
        "LinkedIn" to "https://www.linkedin.com/company/google",
        "Bluesky" to "https://bsky.app/profile/bsky.app",
        "Spotify" to "https://open.spotify.com/artist/06HL4z0CvFAxyc27GXpf02",
        "Blocked (403)" to "https://stackoverflow.com/questions/11227809",
        "Medium" to "https://medium.com/androiddevelopers",
        "Amazon" to "https://www.amazon.com/dp/B09SWW583J",
        "The Verge" to "https://www.theverge.com/tech",
        "Android Developers" to "https://developer.android.com/develop/ui/compose",
        "IMDb" to "https://www.imdb.com/title/tt0111161/"
    )
)

val TEST_LINK_URLS: List<String> = TEST_LINKS.flatMap { (_, links) -> links.map { (_, url) -> url } }
