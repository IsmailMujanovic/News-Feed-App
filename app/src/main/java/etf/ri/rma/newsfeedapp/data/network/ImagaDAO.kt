package etf.ri.rma.newsfeedapp.data.network

import etf.ri.rma.newsfeedapp.data.ImagaRetrofitInstance
import etf.ri.rma.newsfeedapp.data.ImageTag
import etf.ri.rma.newsfeedapp.data.TagLang
import etf.ri.rma.newsfeedapp.data.TagResponse
import etf.ri.rma.newsfeedapp.data.network.api.ImagaApiService
import etf.ri.rma.newsfeedapp.data.network.exception.InvalidImageURLException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.MalformedURLException
import java.net.URL

class ImagaDAO {
    private var apiService = ImagaRetrofitInstance.apiService
    private val apiKey = ImagaRetrofitInstance.getApiKey()
    private val apiSecret = ImagaRetrofitInstance.getApiSecret()

    /**
     * Gets tags for an image URL from the Imagga API
     * @param imageUrl URL of the image to tag
     * @return List of tag strings
     * @throws InvalidImageURLException if the URL format is invalid
     */
    suspend fun getTags(imageUrl: String): List<String> = withContext(Dispatchers.IO) {
        // Validate URL format
        try {
            URL(imageUrl)
        } catch (e: MalformedURLException) {
            throw InvalidImageURLException("Invalid image URL format: $imageUrl")
        }

        // Make API call to get tags
        val response = apiService.getTags(
            imageUrl = imageUrl,
            apiKey = apiKey,
            apiSecret = apiSecret
        )

        // Extract tag names from the response
        val tagsList: List<etf.ri.rma.newsfeedapp.data.ImageTag> = response.result.tags
        val sortedList = tagsList.sortedByDescending { tagItem -> tagItem.confidence }
        val mappedList = sortedList.map { tagItem -> tagItem.tag.en }
        mappedList.take(10)
    }

    // Method to set a different API service (for testing)
    fun setApiService(service: ImagaApiService) {
        this.apiService = service
    }
}