package com.metrolist.shared.api

import com.metrolist.shared.model.ArtistPageResult
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.isPodcast
import com.metrolist.shared.model.isVideoSong
import com.metrolist.shared.settings.BlockedContent

internal suspend fun loadArtistSongs(
    page: ArtistPageResult,
    loadItems: suspend (String, String?) -> List<YTItem>,
): List<SongItem> = loadArtistSongs(page, artistId = null, loadItems = loadItems)

internal suspend fun loadArtistSongs(
    page: ArtistPageResult,
    artistId: String?,
    loadItems: suspend (String, String?) -> List<YTItem>,
): List<SongItem> {
    val section =
        page.topTracksSection
            ?: page.sections.entries
                .firstOrNull { (_, items) ->
                    items.filterIsInstance<SongItem>().any { !it.isVideoSong && !it.isPodcast && it.album != null }
                }?.key
            ?: page.sections.entries
                .firstOrNull { (_, items) ->
                    items.isNotEmpty() && items.all { it is SongItem && !it.isVideoSong && !it.isPodcast }
                }?.key
            // YouTube sometimes types the whole top-tracks shelf as video songs. Accept it rather than
            // returning nothing; withoutUncreditedArtistVideos below keeps only tracks this artist is credited on.
            ?: page.sections.entries
                .firstOrNull { (_, items) ->
                    items.isNotEmpty() && items.all { it is SongItem && !it.isPodcast }
                }?.key

    val songs =
        if (section != null) {
            val loaded =
                page.sectionBrowseIds[section]
                    ?.let { (id, params) -> id?.let { loadItems(it, params) } }
                    ?: page.sections[section].orEmpty()
            loaded
                .filterIsInstance<SongItem>()
                .filterNot { it.isPodcast }
                .distinctBy { it.id }
        } else {
            // No shelf on the page looks like songs, which happens when YouTube lays the artist page out
            // differently. Ask every shelf's own browse endpoint for items and keep whatever songs come back.
            page.sectionBrowseIds.values
                .mapNotNull { (id, params) -> id?.let { runCatching { loadItems(it, params) }.getOrNull() } }
                .flatten()
                .filterIsInstance<SongItem>()
                .filterNot { it.isPodcast }
                .distinctBy { it.id }
        }

    val playable = BlockedContent.filterSongs(songs)
    check(playable.isNotEmpty()) {
        "No songs for ${artistId ?: "this artist"}; page shelves: " +
            page.sections.entries.joinToString { (title, items) -> "$title(${items.size})" }
    }
    return playable
}

/** Drops fan uploads that YouTube pads artist video shelves with; they credit only the uploader's channel. */
fun List<YTItem>.withoutUncreditedArtistVideos(artistId: String): List<YTItem> =
    filterNot { item ->
        item is SongItem &&
            item.isVideoSong &&
            item.artists.any { it.id != null } &&
            item.artists.none { it.id == artistId }
    }.let { if (it.size == size) this else it }
