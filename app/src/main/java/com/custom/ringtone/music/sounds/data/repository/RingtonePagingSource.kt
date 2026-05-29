package com.custom.ringtone.music.sounds.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.custom.ringtone.music.sounds.data.remote.api.ApiService
import com.custom.ringtone.music.sounds.domain.Ringtone

class RingtonePagingSource(
    private val api: ApiService,
    private val categoryId: Int?
) : PagingSource<Int, Ringtone>() {

    override fun getRefreshKey(state: PagingState<Int, Ringtone>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(
        params: LoadParams<Int>
    ): LoadResult<Int, Ringtone> {

        return try {

            val page = params.key ?: 1

            val response = api.getRingtones(
                page = page,
                limit = params.loadSize,
                categoryIds = categoryId?.toString()
            )

            if (!response.status) {
                return LoadResult.Error(
                    Throwable("API error: status=false")
                )
            }

            val data = response.data

            LoadResult.Page(
                data = data,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (data.isEmpty()) null else page + 1
            )

        } catch (e: Exception) {

            LoadResult.Error(e)
        }
    }
}