package com.mohannedabuhassira.bookmarkme.features.bookmarks

import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkSaver
import com.mohannedabuhassira.bookmarkme.core.data.save.SaveResult
import com.mohannedabuhassira.bookmarkme.core.storage.repository.BookmarkRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import javax.inject.Inject

/** Links to try metadata on, by site: a label and its URL. For testing the add-link sheet. */
internal val TEST_LINKS = listOf(
    "YouTube" to listOf(
        "Video" to "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
        "Short Link" to "https://youtu.be/kJQP7kiw5Fk",
        "Short" to "https://youtube.com/shorts/aa8pstmy-cE?si=lNFUckHDPyMVM2Jq",
        "Playlist" to "https://www.youtube.com/playlist?list=PLlXXE_duxW6iazS44ARr08cfFTlwBgXDY",
        "Channel" to "https://www.youtube.com/@NASA"
    ),
    "Facebook" to listOf(
        "Post" to "https://www.facebook.com/permalink.php?story_fbid=pfbid0nvHBJ8WvkBkdiJVAPNUMFciQ9eNxETqH1ma4oNZ46i4eV6MPA8WAUfwDWAEnYDMBl&id=485126555574082",
        "Photo" to "https://www.facebook.com/photo/?fbid=177718774156870&set=a.177718754156872",
        "Video" to "https://www.facebook.com/watch/?v=1244126239106719",
        "Reel" to "https://www.facebook.com/reel/789201800256931",
        "Share Link" to "https://www.facebook.com/share/p/18WdGREeG9/"
    ),
    "Instagram" to listOf(
        "Photo" to "https://www.instagram.com/p/DA0FKpwiJDB",
        "Photo 2" to "https://www.instagram.com/p/DAu7PyGs2ka/",
        "Reel" to "https://www.instagram.com/reel/ChmI6bpjHiK/",
        "Reel (Post Link)" to "https://www.instagram.com/p/CzCXWyWqw6H/",
        "Share Link" to "https://www.instagram.com/p/DBRDLjmx7kV/?utm_source=ig_web_copy_link&igsh=MzRlODBiNWFlZA=="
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
    "Bluesky" to listOf(
        "Text" to "https://bsky.app/profile/bsky.app/post/3n4xmoj7k2c26",
        "Link" to "https://bsky.app/profile/nasa.gov.web.brid.gy/post/3mvoz53a7vky2",
        "Profile" to "https://bsky.app/profile/bsky.app"
    ),
    "Spotify" to listOf(
        "Track" to "https://open.spotify.com/track/4PTG3Z6ehGkBFwjybzWkR8",
        "Album" to "https://open.spotify.com/album/6eUW0wxWtzkFdaEFsTJto6",
        "Artist" to "https://open.spotify.com/artist/06HL4z0CvFAxyc27GXpf02",
        "Playlist" to "https://open.spotify.com/playlist/5xl6pngUNTpJkMEcgq70an",
        "Podcast" to "https://open.spotify.com/show/5zBfJ3pLlAKyrlaFtXr074",
        "Episode" to "https://open.spotify.com/episode/2zvyO9HgEfn2Y6U2x7CwkC"
    ),
    "Pinterest" to listOf(
        "Pin" to "https://www.pinterest.com/pin/pin-en-recipes-to-try--184225440998717193/",
        "Board" to "https://www.pinterest.com/skinnytaste/most-pinned-recipes/",
        "Profile" to "https://www.pinterest.com/pinterest/"
    ),
    "Other" to listOf(
        "GitHub Repo" to "https://github.com/saket/unfurl",
        "Wikipedia" to "https://en.wikipedia.org/wiki/Open_Graph_protocol",
        "News" to "https://www.bbc.com/news",
        "LinkedIn" to "https://www.linkedin.com/company/google",
        "Blocked (403)" to "https://stackoverflow.com/questions/11227809",
        "Medium" to "https://medium.com/androiddevelopers",
        "Amazon" to "https://www.amazon.com/dp/B09SWW583J",
        "The Verge" to "https://www.theverge.com/tech",
        "Android Developers" to "https://developer.android.com/develop/ui/compose",
        "IMDb" to "https://www.imdb.com/title/tt0111161/"
    )
)

private val TEST_LINK_URLS: List<String> = TEST_LINKS.flatMap { (_, links) -> links.map { (_, url) -> url } }

internal class TestLinksImporter @Inject constructor(
    private val repository: BookmarkRepository,
    private val bookmarkSaver: BookmarkSaver
) {
    suspend fun unsaved(): List<String> {
        val savedUrls = repository.getAllBookmarks().first().map { it.url }.toSet()
        return TEST_LINK_URLS.filter { it !in savedUrls }
    }

    /** Saves [urls], 4 at a time, calling [onSaved] after each, and returns how many were saved. */
    suspend fun save(urls: List<String>, onSaved: () -> Unit): Int = coroutineScope {
        val semaphore = Semaphore(4)
        urls
            .map { url ->
                async {
                    semaphore.withPermit {
                        val result = bookmarkSaver.save(url)
                        onSaved()
                        result is SaveResult.Saved
                    }
                }
            }
            .awaitAll()
            .count { it }
    }

    suspend fun removeAll(): Int = repository.deleteBookmarks(TEST_LINK_URLS)
}
