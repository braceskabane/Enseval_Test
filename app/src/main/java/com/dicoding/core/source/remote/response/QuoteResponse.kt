package com.dicoding.core.source.remote.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class GetQuoteResponse(
	@SerializedName("quote")
	val quote: QuoteItem? = null,

	@SerializedName("qotd_date")
	val qotdDate: String? = null
) : Parcelable

@Parcelize
data class QuoteItem(
	@SerializedName("private")
	val jsonMemberPrivate: Boolean? = null,

	@SerializedName("favorites_count")
	val favoritesCount: Int? = null,

	@SerializedName("author")
	val author: String? = null,

	@SerializedName("dialogue")
	val dialogue: Boolean? = null,

	@SerializedName("upvotes_count")
	val upvotesCount: Int? = null,

	@SerializedName("author_permalink")
	val authorPermalink: String? = null,

	@SerializedName("id")
	val id: Int? = null,

	@SerializedName("body")
	val body: String? = null,

	@SerializedName("url")
	val url: String? = null,

	@SerializedName("tags")
	val tags: List<String?>? = null,

	@SerializedName("downvotes_count")
	val downvotesCount: Int? = null
) : Parcelable
