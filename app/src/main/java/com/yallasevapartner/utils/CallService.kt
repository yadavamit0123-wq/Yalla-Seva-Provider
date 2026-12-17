package com.yallasevapartner.utils

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.Ringtone
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.yallasevapartner.R
import com.yallasevapartner.ui.activities.HomeActivity
import com.yallasevapartner.ui.activities.agora.CallServiceCallback
import com.yallasevapartner.ui.activities.agora.ChatActivity
import com.yallasevapartner.ui.activities.agora.VoiceCallActivity
import com.yallasevapartner.utils.MyConstants.APP_KEY
import com.yallasevapartner.utils_agora.RtcTokenBuilder2
import io.agora.chat.ChatClient
import io.agora.chat.ChatOptions
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import java.util.Locale

class CallService : Service() {
    var callback: CallServiceCallback? = null  // Reference to the callback

    lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    private var callTimeoutRunnable: Runnable? = null
    private var callTimeoutHandler: Handler? = null

    private var callMuted=false
    private var callOnSpeaker=false
    private var callEnded=false
    private var callStartTime: Long = 0

    private val PERMISSION_REQ_ID_RECORD_AUDIO = 22
    private val PERMISSION_REQ_ID_CAMERA = PERMISSION_REQ_ID_RECORD_AUDIO + 1

    var fromGender=""
    var fromUserPic=""
    var fromUserName=""

    var rtcToken=""
    private var channelName = ""
    private var token = ""
    private var agoraToken = ""
    private var userId = ""
    private var toUserId = ""
    private var ringtone: Ringtone? = null


    private var mRtcEngine: RtcEngine?= null
    private var timerHandler: Handler? = null

    private val appKey = APP_KEY

    private var agoraChatClient: ChatClient? = null

    private var isComingCall =false


    private var isBound = false
    private var callService: CallService? = null



    companion object {
        const val CHANNEL_ID = "CallServiceChannel"
        const val ACTIVITY_TYPE = "ACTIVITY_TYPE"
    }
    private var activityType: String? = null

    private val mRtcEventHandler  = object : IRtcEngineEventHandler() {


        override fun onJoinChannelSuccess(channel: String?, uid: Int, elapsed: Int) {
            // Channel joined successfully, channel is active
            Log.d("TAGAgora1", "Joined channel: $channel")
            callStartTime = System.currentTimeMillis()
//            changeUi(0)
            callback?.onChangeUI(0)
        }

        override fun onUserJoined(uid: Int, elapsed: Int) {
            // Remote user joined the channel
            Log.d("TAGAgora1", "Remote user joined: $uid")

            // Cancel the ringing timeout as the call is connected
            callTimeoutRunnable?.let { callTimeoutHandler?.removeCallbacks(it) }

            // Update UI or perform other actions
            callStartTime = System.currentTimeMillis()
            startTimer()
//            changeUi(1)
            callback?.onChangeUI(1)
        }


        override fun onUserOffline(uid: Int, reason: Int) {
            // Remote user left the channel
            Log.d("TAGAgora1", "Remote user left: $uid")

            stopTimer()
//            changeUi(2)
            callback?.onChangeUI(2)
        }

        override fun onLeaveChannel(stats: RtcStats?) {
            // Local user left the channel
            Log.d("TAGAgora1", "Left channel")

            stopTimer()
//            changeUi(3)
            callback?.onChangeUI(3)
        }

        override fun onError(err: Int) {
            super.onError(err)
            Log.d("TAG73737", "onError: $err")
        }
    }

    var localBinder = LocalBinder()


    inner class LocalBinder : Binder() {
        fun getService(): CallService = this@CallService
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        println("onTaskRemoved called")
        stopSelf()
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val notification = createNotification()
//        startForeground(1, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        activityType = intent?.getStringExtra(ACTIVITY_TYPE)

        channelName = intent?.getStringExtra(MyConstants.CHANNEL).toString()

        val notification = createNotification()
        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)

        userId=sharedPreferencesHelper.getString("KeyUserId","")
        token=sharedPreferencesHelper.getString("KeyToken","")
        agoraToken=sharedPreferencesHelper.getString("KeyAgoraToken","")

        setupChatClient()

        callTimeoutHandler = Handler()

        initializeAndJoinChannel(channelName)
//        initializeAndJoinChannel();

        startForeground(1, notification)
        return START_NOT_STICKY
    }


    override fun onDestroy() {
        super.onDestroy()
        stopForeground(false)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return localBinder
    }

    private fun createNotification(): Notification {
        val pendingIntent = getPendingIntentForActivityType(activityType)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Yalla Seva")
            .setContentText("Call in progress")
            .setSmallIcon(R.drawable.ys_sp_logo_blue)
            .setContentIntent(pendingIntent)
            .setAutoCancel(false)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_DEFAULT)
            .build()
    }

    private fun getPendingIntentForActivityType(activityType: String?): PendingIntent {
        val targetActivityClass = when (activityType) {
            "CHAT" -> ChatActivity::class.java
            "CALL" -> VoiceCallActivity::class.java
            else -> HomeActivity::class.java
        }

        val intent = Intent(this, targetActivityClass).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        return PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createNotificationChannel() {
        val serviceChannel = NotificationChannel(
            CHANNEL_ID,
            "Call Service Channel",
            NotificationManager.IMPORTANCE_HIGH
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(serviceChannel)
    }


    private fun setupChatClient() {
        val options = ChatOptions()
        if (appKey.isEmpty()) {
            Log.d("TAG788734","You need to set your AppKey")
            return
        }
        options.appKey = appKey // Set your app key in options
        agoraChatClient = ChatClient.getInstance()
        agoraChatClient?.init(this, options) // Initialize the ChatClient
        agoraChatClient?.setDebugMode(true) // Enable debug info output
    }


    fun initializeAndJoinChannel(channelName: String) {

        rtcToken = TokenBuilder.getRtcTokenOfUserAccount(this, userId,
            channelName.toString(), RtcTokenBuilder2.Role.ROLE_PUBLISHER)

        Log.d("TAG788734", channelName)

        Log.d("TAG9888", "channelName2 ${channelName}")
        try {
//            // TODO: change appId, appKey , agoraToken, toUserId
//            mRtcEngine = RtcEngine.create(this, getString(R.string.app_id), mRtcEventHandler) ////getString(R.string.APP_ID)
            val config = RtcEngineConfig()
            config.mContext = this
            config.mAppId = getString(R.string.app_id)
            // Assign an event handler to receive engine callbacks
            config.mEventHandler = mRtcEventHandler
//            config.mNativeLibPath = AgoraSDKDownloaderFromRetrofit.folderPath
            mRtcEngine = RtcEngine.create(config)


            // Set the audio route to the earpiece initially
            mRtcEngine?.setDefaultAudioRoutetoSpeakerphone(false)

            Log.d("TAG1233", "initialized")

        }
        catch (e: Exception) {
            Log.d("TAG788734", "error $e")
        }
        // TODO: change
//        mRtcEngine!!.joinChannel(agoraToken, getString(R.string.call_channel_name), "", 0)

        val channelOptions = ChannelMediaOptions()
        channelOptions.channelProfile = Constants.CHANNEL_PROFILE_COMMUNICATION
        channelOptions.clientRoleType = Constants.CLIENT_ROLE_BROADCASTER

        try {
            mRtcEngine?.joinChannelWithUserAccount(rtcToken, channelName, userId,channelOptions)

            Log.d("TAG9888", "channelName3 ${channelName}")
        }
        catch (e:Exception){

            Log.d("TAG788734","Exception $e")
        }


    }

    private fun startTimer() {
        timerHandler?.post(object : Runnable {
            override fun run() {
                val elapsedTime = System.currentTimeMillis() - callStartTime
                val seconds = (elapsedTime / 1000).toInt() % 60
                val minutes = (elapsedTime / (1000 * 60)).toInt()
                val timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

                Log.d("TAG788734",timeString.toString())
//                binding.tvCallDuration.text = timeString
                callback?.onTvCallDurationUpdate(timeString)

                timerHandler?.postDelayed(this, 1000)
            }
        })
    }

    private fun stopTimer() {
        timerHandler?.removeCallbacksAndMessages(null)
    }



    fun toggleMic() {
        Log.d("TAG78945222",""+callback)
        callMuted = !callMuted
        mRtcEngine?.muteLocalAudioStream(callMuted)
        callback?.onMicToggle(callMuted)
    }

    fun toggleSpeakerphone() {
        Log.d("TAG78945222",""+callback)
        callOnSpeaker = !callOnSpeaker
        mRtcEngine?.setEnableSpeakerphone(callOnSpeaker)
        callback?.onSpeakerphoneToggle(callOnSpeaker)
    }


}



class CallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        context?.let {
            val serviceIntent = Intent(it, CallService::class.java)
            it.stopService(serviceIntent)
        }
    }
}