package etf.ri.rma.newsfeedapp.data

import com.google.gson.annotations.SerializedName

data class TagResponse(
    @SerializedName("result") val result: TagResult,
    @SerializedName("status") val status: TagStatus
)

data class TagResult(
    @SerializedName("tags") val tags: List<ImageTag>
)

data class ImageTag(
    @SerializedName("confidence") val confidence: Double,
    @SerializedName("tag") val tag: TagLang
)

data class TagLang(
    @SerializedName("en") val en: String
)

data class TagStatus(
    @SerializedName("text") val text: String,
    @SerializedName("type") val type: String
)