package app.svitlograf.sync

import android.content.Context
import app.svitlograf.model.Feed
import app.svitlograf.schedule.FeedParser
import app.svitlograf.storage.FeedStorage
import app.svitlograf.storage.PreferenceStorage
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONException

/** Downloads the outage feed (conditional GET by ETag) and stores it. */
object FeedFetcher {
    sealed class Result {
        object Unchanged : Result()
        class Updated(val feed: Feed) : Result()
        class Failed(val error: String) : Result()
    }

    /**
     * ~7 KB gzipped; the whole feed is kept so switching region needs no refetch.
     * Network and parse errors keep the last good feed and are shown as the last error.
     */
    fun fetch(ctx: Context): Result {
        val prefs = PreferenceStorage(ctx)
        var connection: HttpURLConnection? = null

        return try {
            connection = openConnection(prefs.etag?.takeIf { FeedStorage.exists(ctx) })

            when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_NOT_MODIFIED -> {
                    prefs.recordNotModified(System.currentTimeMillis())
                    Result.Unchanged
                }
                HttpURLConnection.HTTP_OK -> store(ctx, connection, prefs)
                else -> fail(prefs, "HTTP $code")
            }
        } catch (e: IOException) {
            fail(prefs, e)
        } catch (e: JSONException) {
            fail(prefs, e)
        } catch (e: SecurityException) {
            // Thrown when the network is blocked for the app, e.g. by a firewall.
            fail(prefs, e)
        } finally {
            connection?.disconnect()
        }
    }

    private const val SOURCE_REPOSITORY =
        "https://raw.githubusercontent.com/chaichuk/UA-power-outages-monitor/main"
    private const val SOURCE_URL = "$SOURCE_REPOSITORY/artifacts/last-message.json"
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 20_000

    /** A conditional GET when the stored feed's ETag is known. */
    private fun openConnection(etag: String?) =
        (URL(SOURCE_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("User-Agent", "svitlograf-android")
            etag?.let { setRequestProperty("If-None-Match", it) }
        }

    private fun store(
        ctx: Context,
        connection: HttpURLConnection,
        prefs: PreferenceStorage,
    ): Result {
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val feed = FeedParser.parse(body)

        FeedStorage.save(ctx, body, feed)
        prefs.recordFetch(connection.getHeaderField("ETag"), System.currentTimeMillis())

        return Result.Updated(feed)
    }

    private fun fail(prefs: PreferenceStorage, error: Exception): Result =
        fail(prefs, error.message ?: error.javaClass.simpleName)

    private fun fail(prefs: PreferenceStorage, error: String): Result {
        prefs.lastError = error

        return Result.Failed(error)
    }
}
