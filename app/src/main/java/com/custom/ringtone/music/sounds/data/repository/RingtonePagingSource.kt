package com.custom.ringtone.music.sounds.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.custom.ringtone.music.sounds.data.remote.api.ApiService
import com.custom.ringtone.music.sounds.domain.Ringtone

class RingtonePagingSource(
    private val api: ApiService,
    private val query: String? = null,
    private val categoryId: String? = null
) : PagingSource<Int, Ringtone>() {

    override fun getRefreshKey(state: PagingState<Int, Ringtone>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.run {
                prevKey?.plus(1) ?: nextKey?.minus(1)
            }
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Ringtone> {
        if (query != null && query.isBlank()) {
            return LoadResult.Page(data = emptyList(), prevKey = null, nextKey = null)
        }

        val page = params.key ?: 1

        return try {
            val response = api.getRingtones(
                page = page,
                limit = params.loadSize,
                search = query,
                categoryIds = categoryId
            )

            if (!response.status) {
                return LoadResult.Error(Throwable("API error"))
            }

            LoadResult.Page(
                data = response.data,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (response.data.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}