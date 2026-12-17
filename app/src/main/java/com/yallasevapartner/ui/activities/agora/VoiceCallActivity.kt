package com.yallasevapartner.ui.activities.agora

import android.Manifest
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.media.Ringtone
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.bumptech.glide.Glide
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivityVoiceCallBinding
import com.yallasevapartner.models_api.send_notification.req.SendNotificationReq
import com.yallasevapartner.ui.activities.BaseActivity
import com.yallasevapartner.utils.CallService
import com.yallasevapartner.utils.ChatMessageViewHelper
import com.yallasevapartner.utils.MyConstants
import com.yallasevapartner.utils.MyConstants.APP_KEY
import com.yallasevapartner.utils.MyConstants.CALL_NOTIFICATION_TYPE
import com.yallasevapartner.utils.MyConstants.CALL_NOTIFICATION_TYPE_END
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.utils.TokenBuilder
import com.yallasevapartner.utils_agora.RtcTokenBuilder2
import com.yallasevapartner.view_models.api_helpers.ChatVoiceApiHelper
import com.yallasevapartner.view_models.api_helpers.LoginApiHelper
import io.agora.CallBack
import io.agora.chat.ChatClient
import io.agora.chat.ChatMessage
import io.agora.chat.ChatOptions
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import java.util.Locale

class VoiceCallActivity : BaseActivity(), CallServiceCallback  {
    lateinit var binding: ActivityVoiceCallBinding
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    lateinit var chatMessageViewHelper: ChatMessageViewHelper

    private var callTimeoutHandler: Handler? = null
    private var callTimeoutRunnable: Runnable? = null


    private var callEnded=false
    private var callStartTime: Long = 0

    private val PERMISSION_REQ_ID_RECORD_AUDIO = 22
    private val PERMISSION_REQ_ID_CAMERA = PERMISSION_REQ_ID_RECORD_AUDIO + 1


    var fromGender=""
    var fromUserPic=""
    var fromUserName=""

    var rtcToken=""
    var channelName=""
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


    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as CallService.LocalBinder
            callService = binder.getService()
            callService?.callback = this@VoiceCallActivity  // Set the callback

            isBound = true

            Log.d("TAG78865556734","onServiceConnected $isBound $callService")

        }
        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityVoiceCallBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent()
            val packageName = packageName
            val pm = getSystemService(PowerManager::class.java)
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                intent.action = Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            }
        }

        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock= powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "AgoraVoiceCall")
        wakeLock?.acquire()

        lightStatusBar()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)

        userId=sharedPreferencesHelper.getString("KeyUserId","")
        token=sharedPreferencesHelper.getString("KeyToken","")

        agoraToken=sharedPreferencesHelper.getString("KeyAgoraToken","")


        LocalBroadcastManager.getInstance(this).registerReceiver(voiceCallLocalBroadcastReceiver,
            IntentFilter(MyConstants.VoiceCallRejectByReceiver)
        )


        LocalBroadcastManager.getInstance(this).registerReceiver(voiceCallLocalBroadcastReceiver,
            IntentFilter(MyConstants.VoiceCallRejectByCaller))


        profileApiCall()

        val arrPersonDetail=intent.getStringArrayListExtra("KeyPersonDetail")
        channelName=intent.getStringExtra("KeyChannelId").toString()

        isComingCall=intent.getBooleanExtra("KeyIsComingCall",false)


        setupChatClient()


        Glide.with(this).load(R.drawable.gif_calling).into(binding.ivGifCalling)


        binding.apply {
            Glide.with(this@VoiceCallActivity)
                .load(arrPersonDetail?.get(0))
                .placeholder(R.drawable.loading_gif)
                .error(if (arrPersonDetail?.get(2) == "female") R.drawable.img_gray_female else R.drawable.img_gray_male)
                .into(ivReceiverPic)

            tvReceiverName.text=arrPersonDetail?.get(1)

            toUserId= arrPersonDetail?.get(4).toString()

        }

        callTimeoutHandler = Handler()

        timerHandler = Handler()


        if(!isComingCall) {
            sendMessage()
        }

        // Start the call service
        val serviceIntent = Intent(this, CallService::class.java)
        serviceIntent.putExtra(CallService.ACTIVITY_TYPE, "CALL")
        serviceIntent.putExtra(MyConstants.CHANNEL, channelName)
        serviceIntent.putExtra(MyConstants.toUserId, toUserId)
        startForegroundService(serviceIntent)
        bindService(serviceIntent, connection, Context.BIND_AUTO_CREATE)



        Log.d("TAG4154351", "voiceCall 1")
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO, PERMISSION_REQ_ID_RECORD_AUDIO)) {
//            initializeAndJoinChannel();
        }


        binding.ivCallEnd.setOnClickListener {

            // exchanged 4 & 5
            val msg="channelName:$channelName,fromUserId:${arrPersonDetail?.get(5)},toUserId:${arrPersonDetail?.get(4)},notificationType:$CALL_NOTIFICATION_TYPE_END,fromUserGender:${arrPersonDetail?.get(2)},fromUserName:${arrPersonDetail?.get(1)},fromUserPic:${arrPersonDetail?.get(0)},content:Started"
            sendNotificationApiCall(this,""+token,""+arrPersonDetail?.get(4),
                "Voice-Call from ${arrPersonDetail?.get(1)}",
                ""+msg,CALL_NOTIFICATION_TYPE_END)
        }

        binding.ivMic.apply {
            setOnClickListener {
                Log.d("TAG788556734","toggleMic11 clicked")
                Log.d("TAG788556734","toggleMic11 $isBound $callService")
                callService?.toggleMic()
            }
        }

        binding.ivSpeaker.apply {
            setOnClickListener {
                Log.d("TAG788556734","toggleSpeakerphone21 clicked")
                callService?.toggleSpeakerphone()
            }
        }



    }


    private fun profileApiCall() {
        LoginApiHelper.profileApiCall(this,""+token){ profileRes->
            if(profileRes!=null){
                val profileData=profileRes.data
                Log.d("MyTAG", "Edit profileApiCall: ${profileRes?.message}")
                binding.apply {

                    fromGender=profileData.gender.trim()
                    fromUserPic=profileData.userImg
                    fromUserName=profileData.first_name+" "+profileData.last_name
                }

            }
            else{

            }
        }


    }


    fun sendMessage() {
        val message = ChatMessage.createTextSendMessage("Voice-Call", toUserId)
        // Set the message callback before sending the message
        message.setMessageStatusCallback(object : CallBack {
            override fun onSuccess() {
                showLog("Calling...")
                runOnUiThread {
                    val msg="channelName:$channelName,fromUserId:$userId,toUserId:$toUserId,notificationType:$CALL_NOTIFICATION_TYPE,fromUserGender:$fromGender,fromUserName:${fromUserName.replace(","," ")},fromUserPic:$fromUserPic,content:Started"
                    sendNotificationApiCall(""+token,toUserId,
                        "Voice-Call from $fromUserName",
                        ""+msg,MyConstants.CALL_NOTIFICATION_TYPE)


                    // Start 30 seconds timeout to stop ringing
                    startRingingTimeout()

                }
            }

            override fun onError(code: Int, error: String) {
                showLog(error)
            }
        })

        // Send the message
        agoraChatClient!!.chatManager().sendMessage(message)
    }


    // Method to start the 30 seconds timeout for ringing
    private fun startRingingTimeout() {
        callTimeoutRunnable = Runnable {
            // Stop the call if not connected
            if (!callEnded) {
                showLog("No response after 30 seconds, ending call.")
                leaveChannel()  // Automatically leave the channel
            }
        }
        callTimeoutHandler?.postDelayed(callTimeoutRunnable!!, 30_000) // 30 seconds timeout
    }

    private fun sendNotificationApiCall(token: String,toUserId:String,title:String,msg:String,notificationType:Int=CALL_NOTIFICATION_TYPE) {

        val sendNotificationReq=SendNotificationReq(
            toUserId,""+msg,""+title,
            notificationType)

        ChatVoiceApiHelper.sendNotificationApiCall(this,token,sendNotificationReq){ sendNotificationRes->
            if(sendNotificationRes!=null){

                sendNotificationRes.data.apply {
                    Log.d("MyTAG", ""+sendNotificationRes?.message)
                    Log.d("MyTAG", ""+sendNotificationRes?.data)

                }
            }
            else{

            }

        }
    }

    private fun showLog(text: String) {
        // Show a toast message
        runOnUiThread {
            //Toast.makeText(applicationContext, text, Toast.LENGTH_SHORT).show()
        }

        // Write log
        Log.d("TAG1232424", text)
    }
    private fun setupChatClient() {
        val options = ChatOptions()
        if (appKey.isEmpty()) {
            showLog("You need to set your AppKey")
            return
        }
        options.appKey = appKey // Set your app key in options
        agoraChatClient = ChatClient.getInstance()
        agoraChatClient?.init(this, options) // Initialize the ChatClient
        agoraChatClient?.setDebugMode(true) // Enable debug info output
    }


    private fun leaveChannel() {
        mRtcEngine?.leaveChannel()
        changeUi(3)
        stopTimer()
    }


    private fun checkSelfPermission(permission: String, requestCode: Int): Boolean {
        if (ContextCompat.checkSelfPermission(this, permission) !=
            PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                arrayOf(permission),
                requestCode)
            return false
        }
        return true
    }
    private fun initializeAndJoinChannel() {
        rtcToken = TokenBuilder.getRtcTokenOfUserAccount(this, userId, channelName.toString()
            , RtcTokenBuilder2.Role.ROLE_PUBLISHER)

        Log.d("TAG9888", "channelName2 $channelName")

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

        } catch (e: Exception) {

            Log.d("TAG1233", "error $e")
        }

        // TODO: change
//        mRtcEngine!!.joinChannel(agoraToken, getString(R.string.call_channel_name), "", 0)
        val channelOptions = ChannelMediaOptions()
        channelOptions.channelProfile = Constants.CHANNEL_PROFILE_COMMUNICATION
        channelOptions.clientRoleType = Constants.CLIENT_ROLE_BROADCASTER

        try {
            mRtcEngine?.joinChannelWithUserAccount(rtcToken, ""+channelName, userId,channelOptions)
            Log.d("TAG9888", "channelName $channelName")
        }
        catch (e:Exception){

            Log.d("fjkjfkfn","Exception $e")
        }

    }




    private fun startTimer() {
        timerHandler?.post(object : Runnable {
            override fun run() {
                val elapsedTime = System.currentTimeMillis() - callStartTime
                val seconds = (elapsedTime / 1000).toInt() % 60
                val minutes = (elapsedTime / (1000 * 60)).toInt()
                val timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
                binding.tvCallDuration.text = timeString
                timerHandler?.postDelayed(this, 1000)
            }
        })
    }


    private fun stopTimer() {
        timerHandler?.removeCallbacksAndMessages(null)
    }


    private val mRtcEventHandler = object : IRtcEngineEventHandler() {
        override fun onJoinChannelSuccess(channel: String?, uid: Int, elapsed: Int) {
            // Channel joined successfully, channel is active
            Log.d("TAGAgora1", "Joined channel: $channel")

            callStartTime = System.currentTimeMillis()
            changeUi(0)
        }

        override fun onUserJoined(uid: Int, elapsed: Int) {
            // Remote user joined the channel
            Log.d("TAGAgora1", "Remote user joined: $uid")

            // Cancel the ringing timeout as the call is connected
            callTimeoutRunnable?.let { callTimeoutHandler?.removeCallbacks(it) }

            // Update UI or perform other actions
            callStartTime = System.currentTimeMillis()
            startTimer()
            changeUi(1)
        }


        override fun onUserOffline(uid: Int, reason: Int) {
            // Remote user left the channel
            Log.d("TAGAgora1", "Remote user left: $uid")

            stopTimer()
            changeUi(2)
        }

        override fun onLeaveChannel(stats: RtcStats?) {
            // Local user left the channel
            Log.d("TAGAgora1", "Left channel")

            stopTimer()
            changeUi(3)
        }

        override fun onError(err: Int) {
            super.onError(err)
            Log.d("TAG73737", "onError: $err")
        }
    }
    private fun changeUi(state:Int) {
        runOnUiThread {
            when(state){
                0->{
                    callStartTime = System.currentTimeMillis()
                    binding.tvCalling.text = "Calling..."
                    binding.tvCallDuration.text = "00:00"

                    binding.ivGifCalling.visibility= View.VISIBLE
                    binding.tvCallDuration.visibility= View.GONE
                }
                1->{
                    binding.tvCalling.text = "Connected"
                    startTimer()
                    // Cancel the ringing timeout as the call is connected
                    callTimeoutRunnable?.let { callTimeoutHandler?.removeCallbacks(it) }
                    //Glide.with(this).load(R.drawable.img_gray_male).into(binding.ivGifCalling);
                    binding.ivGifCalling.visibility= View.GONE
                    binding.tvCallDuration.visibility= View.VISIBLE
                }
                2->{
                    callEnded=true
                    binding.tvCalling.text = "Call Ended"
                    //Glide.with(this).load(R.drawable.img_gray_male).into(binding.ivGifCalling);
                    Handler().postDelayed({
                        finish()
                    },1000)
                }
                3->{
                    if(!callEnded){
                        binding.tvCalling.text = "Disconnected"
                        //Glide.with(this).load(R.drawable.img_gray_male).into(binding.ivGifCalling);
                        Handler().postDelayed({
                            finish()
                        },1000)
                    }
                }
            }
        }
    }


    private fun sendNotificationApiCall(context: Context,token: String,toUserId:String,title:String,msg:String,notificationType:Int= CALL_NOTIFICATION_TYPE_END) {

        val sendNotificationReq= SendNotificationReq(
            toUserId,""+msg,""+title,
            notificationType)

        ChatVoiceApiHelper.sendNotificationApiCall(context,token,sendNotificationReq){ sendNotificationRes->
            if(sendNotificationRes!=null){
                leaveChannel()
                sendNotificationRes.data.apply {
                    Log.d("TAG32867832", ""+sendNotificationRes?.message)
                    Log.d("MyTAG", ""+sendNotificationRes?.message)
                    Log.d("MyTAG", ""+sendNotificationRes?.data)

                }
            }
            else{
                Log.d("TAG32867832", "Failed to notify receiver.")
                leaveChannel()
            }

        }
    }

    override fun onDestroy() {
        super.onDestroy()


        if (isBound) {
            unbindService(connection)
            isBound = false
        }
        // Stop the call service
        val serviceIntent = Intent(this, CallService::class.java)
        stopService(serviceIntent)

        try {
//            if (isEndApiCall == false){
//                endVoiceCallApi()
//            }

            leaveChannel()
            RtcEngine.destroy()
        }catch (e:Exception){}


        // Clean up handler to prevent memory leaks
        callTimeoutRunnable?.let { callTimeoutHandler?.removeCallbacks(it) }

        LocalBroadcastManager.getInstance(this).unregisterReceiver(voiceCallLocalBroadcastReceiver)

    }


    private val voiceCallLocalBroadcastReceiver = object : BroadcastReceiver(){
        override fun onReceive(context: Context?, intent: Intent?) {
            Toast.makeText(context, "Call rejected by receiver.", Toast.LENGTH_SHORT).show()
            leaveChannel()
            val stopServiceIntent = Intent(this@VoiceCallActivity, CallService::class.java)
            stopService(stopServiceIntent)
        }
    }
    // Implement the interface methods
    override fun onMicToggle(isMuted: Boolean) {
        if (isMuted) {
            Log.d("TAG788556734","toggleMic 13 $isMuted")

            binding.ivMic.setImageResource(R.drawable.ic_mute)
        } else {
            Log.d("TAG788556734","toggleMic 14 $isMuted")

            binding.ivMic.setImageResource(R.drawable.ic_unmute)
        }
    }

    override fun onSpeakerphoneToggle(isSpeakerOn: Boolean) {
        if (isSpeakerOn) {
            Log.d("TAG788556734","toggleSpeakerphone 23 $isSpeakerOn")

            binding.ivSpeaker.setImageResource(R.drawable.ic_speaker_on)
        } else {
            Log.d("TAG788556734","toggleSpeakerphone 24 $isSpeakerOn")

            binding.ivSpeaker.setImageResource(R.drawable.ic_speaker_off)
        }
    }


    override fun onChangeUI(state: Int) {
        changeUi(state)
    }

    override fun onTvCallDurationUpdate(tvCallDuration: String) {
        binding.tvCallDuration.text = tvCallDuration
    }

}

interface CallServiceCallback {
    fun onMicToggle(isMuted: Boolean)
    fun onSpeakerphoneToggle(isSpeakerOn: Boolean)
    fun onChangeUI(state:Int)
    fun onTvCallDurationUpdate(tvCallDuration: String)
}