package com.example.toolbox.message

import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.util.Log
import com.example.toolbox.ApiAddress
import com.example.toolbox.AppJson
import com.example.toolbox.InAppNotification
import com.example.toolbox.NotificationManager
import com.example.toolbox.data.effectiveMsgId
import com.example.toolbox.data.Message
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import android.widget.Toast
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.URISyntaxException

object ChatSocketManager {
    private var instance: WebSocketManager? = null

    fun getInstance(): WebSocketManager {
        if (instance == null) {
            instance = WebSocketManager()
        }
        return instance!!
    }

    fun disconnect() {
        instance?.disconnect()
        instance = null
    }
}

class WebSocketManager internal constructor() {
    private var socket: Socket? = null
    private var currentToken: String? = null

    private var heartbeatThread: HandlerThread? = null
    private var heartbeatHandler: Handler? = null
    private val heartbeatRunnable = object : Runnable {
        override fun run() {
            if (socket?.connected() == true) {
                socket?.emit("heartbeat", JSONObject())
            }
            heartbeatHandler?.postDelayed(this, 30000)
        }
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private var scope: CoroutineScope? = null

    private val _authState = MutableStateFlow(false)
    val authState: StateFlow<Boolean> = _authState.asStateFlow()

    // 连接状态（供设置页 WebSocket 管理显示"连接正常/已断开"）
    private val _connectionState = MutableStateFlow(false)
    val connectionState: StateFlow<Boolean> = _connectionState.asStateFlow()

    /** 手动重连：断开当前连接后立即用同一 token 重新连接 */
    fun manualReconnect() {
        val token = currentToken
        disconnect()
        if (!token.isNullOrBlank()) connect(token)
    }

    /** WebSocket 总开关（设置项，关闭后不再连接；重启应用生效） */
    private fun isWsEnabled(): Boolean {
        return try {
            com.example.toolbox.MyApplication.instance
                .getSharedPreferences("app_preferences", android.content.Context.MODE_PRIVATE)
                .getBoolean("ws_enabled", true)
        } catch (_: Exception) {
            true
        }
    }

    private val observers = mutableListOf<(type: String, chatId: String, chatType: Int, message: Message) -> Unit>()

    fun addObserver(observer: (type: String, chatId: String, chatType: Int, message: Message) -> Unit) {
        observers.add(observer)
    }

    fun removeObserver(observer: (type: String, chatId: String, chatType: Int, message: Message) -> Unit) {
        observers.remove(observer)
    }

    private var friendListUpdateListener: ((JSONObject) -> Unit)? = null

    fun setOnFriendListUpdateListener(listener: (JSONObject) -> Unit) {
        this.friendListUpdateListener = listener
    }
    private fun emit(event: String, data: JSONObject) {
        socket?.emit(event, arrayOf(data))
    }
    private var groupMessageListener: ((JSONObject) -> Unit)? = null

    fun setOnGroupMessageListener(listener: (JSONObject) -> Unit) {
        this.groupMessageListener = listener
    }

    private var groupListUpdateListener: ((JSONObject) -> Unit)? = null

    fun setOnGroupListUpdateListener(listener: (JSONObject) -> Unit) {
        this.groupListUpdateListener = listener
    }

    fun connect(token: String) {
        // 设置中关闭 WebSocket 后不再建立连接
        if (!isWsEnabled()) {
            Log.d("WS", "WebSocket 已在设置中关闭，跳过连接")
            return
        }

        if (socket?.connected() == true && currentToken == token) {
            Log.d("WS", "已经连接，复用现有连接")
            return
        }

        if (currentToken != token || socket == null) {
            disconnect()
        }

        this.currentToken = token

        if (heartbeatThread == null) {
            heartbeatThread = HandlerThread("WS-Heartbeat").apply { start() }
            heartbeatHandler = Handler(heartbeatThread!!.looper)
        }

        if (scope == null) {
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        }

        try {
            val opts = IO.Options().apply {
                transports = arrayOf("websocket")
                reconnection = true
            }
            
            val wsUrl = ApiAddress.replace("http://", "ws://").replace("https://", "wss://")
            
            socket = IO.socket("${wsUrl}?type=2", opts)
            
            socket?.on(Socket.EVENT_CONNECT) {
                Log.d("WS", "连接成功")
                _connectionState.value = true
                authenticate()
                heartbeatHandler?.post(heartbeatRunnable)
                _authState.value = false
            }

            socket?.on(Socket.EVENT_DISCONNECT) {
                _authState.value = false
                _connectionState.value = false
            }

            socket?.on(Socket.EVENT_CONNECT_ERROR) {
                Log.e("WS", "连接失败: ${it.firstOrNull()}")
                _connectionState.value = false
            }

            socket?.on("auth_success") {
                _authState.value = true
            }

            socket?.on("auth_error") { args ->
                val message = (args[0] as JSONObject).optString("message")
                Log.e("WS", "认证失败: $message")
            }

            // ========== 私聊消息 ==========
            socket?.on("private_message") { args ->
                scope?.launch {
                    try {
                        val json = args[0] as JSONObject
                        val type = json.optString("type")
                        val dataObj = json.optJSONObject("data")
                        if (dataObj != null) {
                            val chatId = dataObj.optString("chat_id", "").ifEmpty {
                                if (type == "recall") {
                                    dataObj.optString("sender_id", "")
                                } else {
                                    dataObj.optString("sender_id", "").ifEmpty {
                                        dataObj.optString("receiver_id", "")
                                    }
                                }
                            }
                            val chatType = if (dataObj.has("chat_type")) {
                                dataObj.optInt("chat_type", 1)
                            } else {
                                1
                            }
                            val dataStr = dataObj.toString()
                            val message = AppJson.json.decodeFromString<Message>(dataStr)
                            mainHandler.post {
                                observers.forEach { observer ->
                                    observer(type, chatId, chatType, message)
                                }

                                if (type == "new" && !dataObj.optBoolean("is_mine", false)) {
                                    val senderName = dataObj.optString("sender_username", "未知用户")
                                    val content = dataObj.optString("content", "")
                                    val senderAvatar = dataObj.optString("sender_avatar", "")
                                    NotificationManager.show(
                                        InAppNotification(
                                            title = senderName,
                                            message = content.ifEmpty { "[图片]" },
                                            avatarUrl = senderAvatar,
                                            chatId = chatId.toIntOrNull(),
                                            chatType = 1
                                        )
                                    )
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("WS", "解析私信消息失败: ${e.message}")
                    }
                }
            }

            // ========== 群聊消息 ==========
            socket?.on("group_message") { args ->
                scope?.launch {
                    try {
                        val json = args[0] as JSONObject
                        val type = json.optString("type")
                        val dataObj = json.optJSONObject("data") ?: return@launch

                        val chatId = dataObj.optString("chat_id").ifEmpty {
                            dataObj.optString("group_id")
                        }
                        val chatType = dataObj.optInt("chat_type", 2)
                        val message = AppJson.json.decodeFromString<Message>(dataObj.toString())

                        mainHandler.post {
                            groupMessageListener?.invoke(dataObj)
                        
                            observers.toList().forEach { observer ->
                                observer(type, chatId, chatType, message)
                            }
                        
                            if (type == "new" && !message.isMine) {
                                val senderName = dataObj.optString("sender_username", "未知用户")
                                val content = dataObj.optString("content", "")
                                val senderAvatar = dataObj.optString("sender_avatar", "")
                                val groupName = dataObj.optString("group_name", "")
                                val title = if (groupName.isNotEmpty()) "$groupName - $senderName" else "群聊($chatId) $senderName"
                                NotificationManager.show(
                                    InAppNotification(
                                        title = title,
                                        message = content.ifEmpty { "[图片]" },
                                        avatarUrl = senderAvatar,
                                        chatId = chatId.toIntOrNull(),
                                        chatType = 2
                                    )
                                )
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("WS_GROUP", "解析失败", e)
                    }
                }
            }

            socket?.on("friend_list_update") { args ->
                try {
                    val data = args[0] as? JSONObject
                    if (data != null) {
                        mainHandler.post {
                            friendListUpdateListener?.invoke(data)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("WS", "解析 friend_list_update 失败: ${e.message}")
                }
            }

            socket?.on("group_list_update") { args ->
                try {
                    val data = args[0] as? JSONObject
                    if (data != null) {
                        mainHandler.post {
                            groupListUpdateListener?.invoke(data)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("WS", "解析 group_list_update 失败: ${e.message}")
                }
            }
            socket?.on("private_typing_status") { args ->
                try {
                    val data = args[0] as JSONObject
                    val userId = data.optInt("user_id")
                    val username = data.optString("username")
                    val isTyping = data.optBoolean("is_typing")
                    mainHandler.post {
                        observers.forEach { observer ->
                            val msg = Message(
                                content = if (isTyping) "$username 正在输入..." else "",
                                senderUsername = username,
                                isTyping = isTyping
                            )
                            observer("private_typing_status", userId.toString(), 1, msg)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("WS", "解析 typing 失败", e)
                }
            }

            socket?.on("group_typing_status") { args ->
                try {
                    val data = args[0] as JSONObject
                    val groupId = data.optInt("group_id")
                    val typingText = data.optString("typing_text")
                    mainHandler.post {
                        observers.forEach { observer ->
                            val msg = Message(content = typingText)
                            observer("group_typing_status", groupId.toString(), 2, msg)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("WS", "解析 group typing 失败", e)
                }
            }
            socket?.connect()
        } catch (e: URISyntaxException) {
            Log.e("WS", "连接地址错误", e)
        }
    }

    private fun authenticate() {
        val authData = JSONObject().apply {
            put("token", currentToken)
        }
        socket?.emit("authenticate", authData)
    }

    fun disconnect() {
        _connectionState.value = false
        heartbeatHandler?.removeCallbacks(heartbeatRunnable)
        heartbeatThread?.quitSafely()
        heartbeatThread = null
        heartbeatHandler = null

        scope?.cancel()
        scope = null

        socket?.disconnect()
        socket?.off()
        socket = null
    }
    fun sendTypingStatus(chatType: Int, chatId: Int, isTyping: Boolean) {
        val event = if (chatType == 1) "private_typing" else "group_typing"
        val data = if (chatType == 1) {
            JSONObject().apply {
                put("user_id", chatId)
                put("is_typing", isTyping)
            }
        } else {
            if (isTyping) {
                JSONObject().apply {
                    put("group_id", chatId)
                    put("is_typing", true)
                }
            } else {
                JSONObject().apply {
                    put("group_id", chatId)
                }
            }
        }
        emit(event, data)
    }
}