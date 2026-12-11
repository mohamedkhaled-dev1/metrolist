/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.api

import com.metrolist.innertubex.models.YouTubeClient
import com.metrolist.innertubex.models.response.BrowseResponse
import com.metrolist.shared.model.ArtistPageResult
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.state.GlobalYouTube
import kotlinx.coroutines.CancellationException

/**
 * Some accounts are served an artist page that carries no song shelf at all, so the page renders with no
 * songs and play/shuffle have nothing to load. The signed-out page for the same channel still has the shelf,
 * so fetch it and fill in the sections the account page left empty.
 */
suspend fun ArtistPageResult.withSongsFromPublicArtistPage(channelId: String): ArtistPageResult {
    if (sections.values.any { items -> items.any { it is SongItem } }) return this

    val publicPage =
        try {
            val response = GlobalYouTube.innerTube.browse(YouTubeClient.WEB_REMIX, browseId = channelId)
            YouTubeArtistParser.parseArtist(response.bodyLimited<BrowseResponse>(FEED_RESPONSE_LIMIT), channelId)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return this
        }
    if (publicPage.sections.isEmpty()) return this

    val mergedSections = LinkedHashMap(sections)
    publicPage.sections.forEach { (title, items) ->
        if (mergedSections[title].isNullOrEmpty()) mergedSections[title] = items
    }
    val mergedBrowseIds = LinkedHashMap(sectionBrowseIds)
    publicPage.sectionBrowseIds.forEach { (title, target) ->
        if (!mergedBrowseIds.containsKey(title)) mergedBrowseIds[title] = target
    }
    return ArtistPageResult(mergedSections, mergedBrowseIds)
}
