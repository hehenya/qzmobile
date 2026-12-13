package com.example.toolbox.message

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.toolbox.ApiAddress
import com.example.toolbox.AppJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

data class SearchUiState(
    val query: String = "",
    val results: List<SearchChatItem> = emptyList(),
    val messageResults: List<SearchMessageItem> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val pagination: SearchPagination? = null,
    val hasMore: Boolean = false,
    val isMessageSearch: Boolean = false
)

@Serializable
data class SearchChatItem(
    val type: String,
    val id: Int,
    val name: String? = null,
    val username: String? = null,
    val avatar: String,
    val title: String? = null,
    @SerialName("last_message") val lastMessage: String? = null,
    @SerialName("last_message_time") val lastMessageTime: String? = null,
    @SerialName("unread_count") val unreadCount: Int = 0
)

@Serializable
data class SearchPagination(
    @SerialName("current_page") val currentPage: Int,
    @SerialName("per_page") val perPage: Int,
    val total: Int,
    val pages: Int,
    @SerialName("has_next") val hasNext: Boolean,
    @SerialName("has_prev") val hasPrev: Boolean
)

@Serializable
data class SearchResponse(
    val success: Boolean,
    val chats: List<SearchChatItem> = emptyList(),
    val pagination: SearchPagination? = null,
    val message: String? = null
)

@Serializable
data class SearchMessageItem(
    @SerialName("message_id") val messageId: Int,
    @SerialName("chat_type") val chatType: Int,
    @SerialName("chat_id") val chatId: Int,
    @SerialName("chat_name") val chatName: String,
    @SerialName("chat_avatar") val chatAvatar: String = "",
    @SerialName("sender_id") val senderId: Int,
    @SerialName("sender_username") val senderUsername: String,
    val content: String,
    val timestamp: String? = null,
    @SerialName("timestamp_display") val timestampDisplay: String? = null
)

@Serializable
data class MessageSearchResponse(
    val success: Boolean,
    val messages: List<SearchMessageItem> = emptyList(),
    val pagination: SearchPagination? = null,
    val message: String? = null
)

class SearchViewModel(private val token: String) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val client = OkHttpClient()

    // 实时搜索的请求序号：只接受最后一次请求的结果，避免慢请求覆盖新结果
    private var chatRequestId = 0
    private var messageRequestId = 0

    fun search(keyword: String, chatType: Int? = null) {
        if (keyword.isBlank()) return
        val requestId = ++chatRequestId
        viewModelScope.launch {
            _uiState.update { it.copy(query = keyword, isLoading = true, error = null, results = emptyList(), isMessageSearch = false) }
            try {
                val result = withContext(Dispatchers.IO) {
                    val json = JSONObject().apply {
                        put("keyword", keyword)
                        chatType?.let { put("chat_type", it) }
                        put("page", 1)
                        put("per_page", 20)
                    }
                    val request = Request.Builder()
                        .url("${ApiAddress}chat/search")
                        .post(json.toString().toRequestBody("application/json".toMediaType()))
                        .header("x-access-token", token)
                        .build()
                    val response = client.newCall(request).execute()
                    val body = response.body?.string() ?: ""
                    AppJson.json.decodeFromString<SearchResponse>(body)
                }
                if (requestId != chatRequestId) return@launch
                if (result.success) {
                    _uiState.update { it.copy(results = result.chats, isLoading = false, pagination = result.pagination, hasMore = result.pagination?.hasNext ?: false) }
                } else {
                    _uiState.update { it.copy(isLoading = false, error = result.message ?: "搜索失败") }
                }
            } catch (e: Exception) {
                if (requestId == chatRequestId) {
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            }
        }
    }

    fun searchMessages(keyword: String, chatType: Int? = null) {
        if (keyword.isBlank()) return
        val requestId = ++messageRequestId
        viewModelScope.launch {
            _uiState.update { it.copy(query = keyword, isLoading = true, error = null, messageResults = emptyList(), isMessageSearch = true) }
            try {
                val result = withContext(Dispatchers.IO) {
                    val json = JSONObject().apply {
                        put("keyword", keyword)
                        chatType?.let { put("chat_type", it) }
                        put("page", 1)
                        put("per_page", 20)
                    }
                    val request = Request.Builder()
                        .url("${ApiAddress}chat/search")
                        .post(json.toString().toRequestBody("application/json".toMediaType()))
                        .header("x-access-token", token)
                        .header("isnew", "true")
                        .build()
                    val response = client.newCall(request).execute()
                    val body = response.body?.string() ?: ""
                    AppJson.json.decodeFromString<MessageSearchResponse>(body)
                }
                if (requestId != messageRequestId) return@launch
                if (result.success) {
                    _uiState.update { it.copy(messageResults = result.messages, isLoading = false, pagination = result.pagination, hasMore = result.pagination?.hasNext ?: false) }
                } else {
                    _uiState.update { it.copy(isLoading = false, error = result.message ?: "搜索失败") }
                }
            } catch (e: Exception) {
                if (requestId == messageRequestId) {
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            }
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.query.isBlank() || state.isLoadingMore || !state.hasMore) return
        val nextPage = (state.pagination?.currentPage ?: 0) + 1
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            try {
                if (state.isMessageSearch) {
                    val result = withContext(Dispatchers.IO) {
                        val json = JSONObject().apply {
                            put("keyword", state.query)
                            put("page", nextPage)
                            put("per_page", 20)
                        }
                        val request = Request.Builder()
                            .url("${ApiAddress}chat/search")
                            .post(json.toString().toRequestBody("application/json".toMediaType()))
                            .header("x-access-token", token)
                            .header("isnew", "true")
                            .build()
                        val response = client.newCall(request).execute()
                        val body = response.body?.string() ?: ""
                        AppJson.json.decodeFromString<MessageSearchResponse>(body)
                    }
                    if (result.success) {
                        _uiState.update { it.copy(messageResults = it.messageResults + result.messages, isLoadingMore = false, pagination = result.pagination, hasMore = result.pagination?.hasNext ?: false) }
                    } else {
                        _uiState.update { it.copy(isLoadingMore = false, error = result.message) }
                    }
                } else {
                    val result = withContext(Dispatchers.IO) {
                        val json = JSONObject().apply {
                            put("keyword", state.query)
                            put("page", nextPage)
                            put("per_page", 20)
                        }
                        val request = Request.Builder()
                            .url("${ApiAddress}chat/search")
                            .post(json.toString().toRequestBody("application/json".toMediaType()))
                            .header("x-access-token", token)
                            .build()
                        val response = client.newCall(request).execute()
                        val body = response.body?.string() ?: ""
                        AppJson.json.decodeFromString<SearchResponse>(body)
                    }
                    if (result.success) {
                        _uiState.update { it.copy(results = it.results + result.chats, isLoadingMore = false, pagination = result.pagination, hasMore = result.pagination?.hasNext ?: false) }
                    } else {
                        _uiState.update { it.copy(isLoadingMore = false, error = result.message) }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingMore = false, error = e.message) }
            }
        }
    }
    /** 清空输入时重置搜索结果 */
    fun clear() {
        // 让还在路上的请求作废
        chatRequestId++
        messageRequestId++
        _uiState.value = SearchUiState()
    }
}

class SearchViewModelFactory(private val token: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SearchViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SearchViewModel(token) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}