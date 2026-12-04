package app.svitlograf.storage

import android.content.Context
import app.svitlograf.model.Feed
import app.svitlograf.schedule.FeedParser
import java.io.File

/** The last good feed, kept on disk with an in-memory parse cache. */
object FeedStorage {
    fun load(ctx: Context): Feed? = runCatching {
        val file = file(ctx)
        if (!file.exists()) return null

        val stamp = stamp(file)
        cache?.takeIf { it.stamp == stamp }?.feed
            ?: FeedParser.parse(file.readText()).also { cache = CachedFeed(stamp, it) }
    }.getOrNull()

    /** Writes the raw feed atomically and caches its parsed form. */
    fun save(ctx: Context, body: String, feed: Feed) {
        val target = file(ctx)
        val temporary = File(ctx.filesDir, "feed.json.tmp")

        try {
            temporary.writeText(body)
            if (!temporary.renameTo(target)) temporary.copyTo(target, overwrite = true)
        } finally {
            // After a successful rename there is nothing left to delete.
            temporary.delete()
        }

        cache = CachedFeed(stamp(target), feed)
    }

    fun exists(ctx: Context): Boolean = file(ctx).exists()

    private class CachedFeed(val stamp: Long, val feed: Feed)

    @Volatile private var cache: CachedFeed? = null

    private fun file(ctx: Context) = File(ctx.filesDir, "feed.json")

    /** Changes whenever the file is rewritten. */
    private fun stamp(file: File) = file.lastModified() xor file.length()
}
