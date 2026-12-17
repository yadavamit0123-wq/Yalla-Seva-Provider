package com.yallasevapartner.ui.activities.agora

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.media.AudioManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.provider.MediaStore
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.livedoctorapp_aadityaappsinvo.utils.convertContentFilePath_To_FilePath
import com.yallasevapartner.R
import com.yallasevapartner.adapters.ChatAdapter
import com.yallasevapartner.databinding.ActivityChatBinding
import com.yallasevapartner.databinding.LayoutCustomAlertDialogBinding
import com.yallasevapartner.databinding.LayoutCustomDocumentSourceDialogBinding
import com.yallasevapartner.models_api.agora.add_to_chat.req.AddToChatReq
import com.yallasevapartner.models_api.send_notification.req.SendNotificationReq
import com.yallasevapartner.ui.activities.BaseActivity
import com.yallasevapartner.utils.AmazonS3Uploader
import com.yallasevapartner.utils.ChatMessageViewHelper
import com.yallasevapartner.utils.MyConstants.APP_KEY
import com.yallasevapartner.utils.MyConstants.CHAT_NOTIFICATION_TYPE
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.api_helpers.ChatVoiceApiHelper
import com.yallasevapartner.view_models.api_helpers.LoginApiHelper
import io.agora.CallBack
import io.agora.ConnectionListener
import io.agora.chat.ChatClient
import io.agora.chat.ChatMessage
import io.agora.chat.ChatOptions
import io.agora.chat.Conversation
import io.agora.chat.FetchMessageOption
import io.agora.chat.ImageMessageBody
import io.agora.chat.TextMessageBody
import io.agora.chat.VoiceMessageBody
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

class ChatActivity  : BaseActivity() {
    lateinit var binding: ActivityChatBinding

//    lateinit var addToChatViewModel: AddToChatViewModel
//    lateinit var profileViewModel: ProfileViewModel
//    lateinit var sendNotificationViewModel: SendNotificationViewModel

    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    lateinit var chatMessageViewHelper: ChatMessageViewHelper

    private val CAMERA_PERMISSION_REQUEST = 100
    private val GALLERY_PERMISSION_REQUEST = 101
    private val REQUEST_RECORD_AUDIO_PERMISSION = 111

    private val PERMISSION_REQ_ID_RECORD_AUDIO = 22
    private val PERMISSION_REQ_ID_CAMERA = PERMISSION_REQ_ID_RECORD_AUDIO + 1

    var imagePreviewUrl=""
    var pdfPreviewUrl=""


    private var userId = ""
    private var toUserId = ""
    private var token = ""
    private var agoraToken = ""

    var CHANNEL_ID = "" //sp to user
    private val appKey = APP_KEY

    var fromGender=""
    var fromUserPic=""
    var fromUserName=""

    private var agoraChatClient: ChatClient? = null
    private var isJoined = false

    val limit: Int = 1000
    var messages=ArrayList<ChatMessage>()


    private var mediaRecorder: MediaRecorder? = null
    private var outputFilePath: String? = null

    var isVoiceRecording=false
    private fun showLog(text: String) {

        Log.d("AgoraLogTag", "error:$text")
        // Show a toast message
        runOnUiThread {
            //Toast.makeText(applicationContext, text, Toast.LENGTH_SHORT).show()
        }

        // Write log
        Log.d("TAG1232424", text)
    }

    override fun onResume() {
        super.onResume()
        binding.etMessage.requestFocus()

    }
    @SuppressLint("NewApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)
        chatMessageViewHelper= ChatMessageViewHelper.getInstance(this,this)

//        addToChatViewModel = ViewModelProvider(this).get(AddToChatViewModel::class.java)
//        profileViewModel = ViewModelProvider(this).get(ProfileViewModel::class.java)
//        sendNotificationViewModel = ViewModelProvider(this).get(SendNotificationViewModel::class.java)

        userId=sharedPreferencesHelper.getString("KeyUserId","")
        token=sharedPreferencesHelper.getString("KeyToken","")

        agoraToken=sharedPreferencesHelper.getString("KeyAgoraToken","")

        setupChatClient() // Initialize the ChatClient
        setupListeners() // Add event listeners

        // Set up UI elements for code access


        profileApiCall()
        changeSendBtnFunction("TXT")

        val arrPersonDetail=intent.getStringArrayListExtra("KeyPersonDetail")
        binding.apply {
            Glide.with(this@ChatActivity)
                .load(arrPersonDetail?.get(0))
                .placeholder(R.drawable.loading_gif)
                .error(if (arrPersonDetail?.get(2) == "female") R.drawable.img_gray_female else R.drawable.img_gray_male)
                .into(ivPersonPic)


            ivPersonPic.apply {
                setOnClickListener {
                    showProfilePicDialog(this@ChatActivity,this,
                        ""+arrPersonDetail?.get(0),""+arrPersonDetail?.get(2))
                }
            }

            tvPersonName.text=arrPersonDetail?.get(1)

            toUserId= arrPersonDetail?.get(4).toString()
            //toUserId="6629ec15cc72566087f54dc2" // TODO: remove
            CHANNEL_ID=toUserId+userId
        }



        addToChatApiCall()

        binding.apply {
            etMessage.requestFocus()

            etMessage.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                    // No action needed
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    // No action needed
                }

                override fun afterTextChanged(s: Editable?) {
                    // Check if etMessage is empty
                    if (s.isNullOrEmpty()) {
                        // etMessage is empty, set ivCamera to visible
                        ivCamera.visibility = View.VISIBLE
                        ivPayment.visibility = View.VISIBLE
                    } else {
                        // etMessage is not empty, set ivCamera to invisible
                        ivCamera.visibility = View.INVISIBLE
                        ivPayment.visibility = View.INVISIBLE
                    }
                }
            })


        }


        binding.apply {
            ivStartRecording.setOnClickListener {
                ivStartRecording.isEnabled= false
                Handler().postDelayed({
                    ivStartRecording.isEnabled= true
                },2000)
                if(isVoiceRecording){
                    stopRecording()
                    isVoiceRecording=false

                }
                else{
                    startRecording()
                    isVoiceRecording=true
                }
            }

            ivCancelAudioMsg.setOnClickListener {
                changeSendBtnFunction("TXT")
            }
            ivCancelImageMsg.setOnClickListener {
                changeSendBtnFunction("TXT")
            }
            ivCancelPdfMsg.setOnClickListener {
                changeSendBtnFunction("TXT")
            }
        }


        binding.ivCamera.apply {
            background=createRippleDrawable(this@ChatActivity,this,
                ContextCompat.getDrawable(this@ChatActivity,R.drawable.chat_camera_ic))
            setOnClickListener {
                showImageSourceDialog()
            }
        }
        binding.ivAttach.apply {
            setOnClickListener {
                if(!NetworkUtils.isInternetAvailable(this@ChatActivity)) {
                    NetworkUtils.askToEnableInternet(this@ChatActivity)
                } else {
                    openStorage()
                }
            }
        }
        binding.ivPayment.apply {
            background=createRippleDrawable(this@ChatActivity,this,
                ContextCompat.getDrawable(this@ChatActivity,R.drawable.chat_rupee_ic))
        }


        binding.ivCall.apply {
            background = createRippleRadiusDrawable(
                this@ChatActivity,
                this,
                ContextCompat.getDrawable(this@ChatActivity, R.color.white),
                7
            )

            setOnClickListener {
                // Check if RECORD_AUDIO permission is granted
                if (ContextCompat.checkSelfPermission(this@ChatActivity, Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {
                    // Permission already granted, perform action
                    performAction()
                } else {
                    // Check if we should show a rationale (explanation) or just request permission
                    if (ActivityCompat.shouldShowRequestPermissionRationale(this@ChatActivity, Manifest.permission.RECORD_AUDIO)) {
                        // Show rationale and request permission again
                        showPermissionExplanationDialog()
                    } else {
                        // Request permission directly (default dialog)
                        ActivityCompat.requestPermissions(
                            this@ChatActivity,
                            arrayOf(Manifest.permission.RECORD_AUDIO),
                            PERMISSION_REQ_ID_RECORD_AUDIO
                        )
                    }
                }
            }
        }
        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@ChatActivity,this, ContextCompat.getDrawable(
                this@ChatActivity, R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }



        binding.rvChat.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)
        binding.rvChat.adapter = ChatAdapter( mutableListOf())




        binding.tvOfferAccept.setOnClickListener {
            showAcceptActionAlertDialog()
        }
        binding.tvOfferReject.setOnClickListener {
            showAcceptActionAlertDialog()
        }
        binding.tvOfferCounter.setOnClickListener {
            showAcceptActionAlertDialog()
        }

        joinLeave()


    }


    private fun openStorage() {
        selectPdfForIdentity.launch("application/pdf")
    }
    private val selectPdfForIdentity = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        uri?.let {
            pdfPreviewUrl=""+it

            changeSendBtnFunction("PDF")
        }
    }


    private fun performAction() {
        Intent(this@ChatActivity, VoiceCallActivity::class.java).apply {
            putExtra("KeyPersonDetail", intent.getStringArrayListExtra("KeyPersonDetail"))
            putExtra("KeyIsComingCall", false)
            putExtra("KeyChannelId", CHANNEL_ID)
            startActivity(this)
        }
    }
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQ_ID_RECORD_AUDIO) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, perform the action
                performAction()
            } else {
                // Permission denied
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.RECORD_AUDIO)) {
                    // Show explanation and ask for permission again
                    showPermissionExplanationDialog()
                } else {
                    // The user has permanently denied the permission (Don't ask again)
                    showSettingsDialog()
                }
            }
        }
    }

    // Show a dialog explaining why the permission is needed
    private fun showPermissionExplanationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Microphone Permission Needed")
            .setMessage("This app needs microphone permission for voice calls. Please allow it.")
            .setPositiveButton("Allow") { _, _ ->
                // Request permission after explaining to the user
                ActivityCompat.requestPermissions(
                    this@ChatActivity,
                    arrayOf(Manifest.permission.RECORD_AUDIO),
                    PERMISSION_REQ_ID_RECORD_AUDIO
                )
            }
            .setNegativeButton("Deny") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    // Show a dialog asking the user to go to settings if they denied with "Don't ask again"
    private fun showSettingsDialog() {
        AlertDialog.Builder(this)
            .setTitle("Permission Denied")
            .setMessage("You have permanently denied microphone permission. Please enable it in settings to use this feature.")
            .setPositiveButton("Go to Settings") { _, _ ->
                // Open app settings so the user can enable the permission manually
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri = Uri.fromParts("package", packageName, null)
                intent.data = uri
                startActivity(intent)
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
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


    private fun addToChatApiCall() {
        val addToChatReq= AddToChatReq(""+toUserId+userId,toUserId)
        ChatVoiceApiHelper.addToChatApiCall(this,""+token,addToChatReq){ addToChatRes->

            Log.d("MyTAG", "addToChatApiCall: ${addToChatRes?.message}")
        }

    }



    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun showAcceptActionAlertDialog() {
        val builder = AlertDialog.Builder(this)
        //builder.setTitle("Alert!")

        R.layout.layout_custom_alert_dialog
        val alertDialogBinding= LayoutCustomAlertDialogBinding
            .inflate(layoutInflater)
        builder.setView(alertDialogBinding.root)

        alertDialogBinding.tvAlert.text="Alert!"
        alertDialogBinding.tvMessage.text="Do you want to accept the offer?"
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        alertDialogBinding.tvPositiveBtn.setOnClickListener {

            //gotoConfirmBooking()
            dialog.dismiss()
        }
        alertDialogBinding.tvNegativeBtn.setOnClickListener {
            dialog.dismiss()
        }


    }

    private fun showImageSourceDialog() {
//        val options = arrayOf("Choose from Gallery", "Camera", "Cancel")

        val builder = AlertDialog.Builder(this)

        R.layout.layout_custom_document_source_dialog
        val docSourceBinding= LayoutCustomDocumentSourceDialogBinding
            .inflate(layoutInflater)
        builder.setView(docSourceBinding.root)

        docSourceBinding.tvPdf.visibility=View.GONE
        docSourceBinding.vDivider.visibility=View.GONE
        val dialog = builder.create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        docSourceBinding.tvCamera.setOnClickListener {
            openCamera()
            dialog.dismiss()
        }
        docSourceBinding.tvGallery.setOnClickListener {
            openGallery()
            dialog.dismiss()
        }
        /*docSourceBinding.tvPdf.setOnClickListener {
            openStorage()
            dialog.dismiss()
        }*/
        docSourceBinding.tvCancelBtn.setOnClickListener {
            dialog.dismiss()
        }


    }


    private fun checkAudioPermissions(): Boolean {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), REQUEST_RECORD_AUDIO_PERMISSION)
            return false
        }
        return true
    }

    // Check if microphone is available
    private fun isMicrophoneAvailable(): Boolean {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return !audioManager.isMicrophoneMute
    }

    // Prepare MediaRecorder
    private fun prepareMediaRecorder(): Boolean {
        return try {
            val fileName = "${this.externalCacheDir?.absolutePath}/audio_message_${System.currentTimeMillis()}.3gp"
            outputFilePath = fileName

            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setOutputFile(fileName)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                prepare()
            }
            true // Preparation successful
        } catch (e: Exception) {
            e.printStackTrace()
            false // Preparation failed
        }
    }

    // Start recording only if everything is ready
    private fun startRecording() {
        if (!checkAudioPermissions()) {
            // Permissions are not granted
            Log.d("MyTag12345", "checkAudioPermissions: Permissions are not granted")
            return
        }

        if (!isMicrophoneAvailable()) {
            // Microphone is not available, show a message or handle the case
            Toast.makeText(this, "Microphone is currently unavailable!", Toast.LENGTH_SHORT).show()
            Log.d("MyTag12345", "checkAudioPermissions: Microphone is not available")
            return
        }

        if (prepareMediaRecorder()) {
            try {
                mediaRecorder?.start() // Start recording
                Toast.makeText(this, "Recording started!", Toast.LENGTH_SHORT).show()
                Log.d("MyTag12345", "checkAudioPermissions: Recording started")
                binding.ivStartRecording.setImageResource(R.drawable.ic_stop)
            } catch (e: Exception) {
                e.printStackTrace()
                // Handle error if recording fails to start
                Toast.makeText(this, "Failed to start recording!", Toast.LENGTH_SHORT).show()
                Log.d("MyTag12345", "checkAudioPermissions: Failed to start recording")
            }
        } else {
            // If MediaRecorder preparation failed
            Toast.makeText(this, "Failed to prepare recording!", Toast.LENGTH_SHORT).show()
            Log.d("MyTag12345", "checkAudioPermissions: Failed to prepare recording")
        }
    }

    // Stop recording and release resources
    private fun stopRecording() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
//            Toast.makeText(this, "Recording stopped and saved.", Toast.LENGTH_SHORT).show()
            Log.d("MyTag12345", "checkAudioPermissions: Recording stopped and saved")
            binding.ivStartRecording.setImageResource(R.drawable.chat_mic_ic)


            changeSendBtnFunction("AUDIO")


        } catch (e: Exception) {
            e.printStackTrace()
            // Handle error during stopping
            Toast.makeText(this, "Failed to stop recording properly.", Toast.LENGTH_SHORT).show()
            Log.d("MyTag12345", "checkAudioPermissions: Failed to stop recording properly")
        }
    }



    private fun openCamera() {
        if (hasCameraPermission()) {

            val tmpFile = File.createTempFile("tmp_image_file_${System.currentTimeMillis()}", ".jpg", this.cacheDir).apply {
                createNewFile()
                deleteOnExit()
            }
            imageUri = FileProvider.getUriForFile(this, "com.yallasevapartner.provider", tmpFile)
            getImage.launch(imageUri)

        } else {
            requestCameraPermission()
        }
    }

    private var imageUri : Uri? = null
    private val getImage = registerForActivityResult(ActivityResultContracts.TakePicture()) {
        it?.let {
            if(it){
                imageUri?.let {
                    imagePreviewUrl=""+it

                    changeSendBtnFunction("IMAGE")
                    //sendImageMessage(""+imagePreviewUrl)
                }
            }
        }
    }

    private fun openGallery() {
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(galleryIntent, GALLERY_PERMISSION_REQUEST)
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {

                GALLERY_PERMISSION_REQUEST -> {
                    binding.ivCamera.isEnabled= false
                    data?.data?.let {
                        val file = this.convertContentFilePath_To_FilePath(it)
                        val nFile = file?.path.let { File(it) }

                        CoroutineScope(Dispatchers.Main).launch {
                            val url =  AmazonS3Uploader.uploadFile(nFile,1,this@ChatActivity)
                            val sendPicUrl=url.toString()

//                            sendImageMessage(""+sendPicUrl)

                            binding.ivCamera.isEnabled= true
                            Log.d("GChoseProfilePicUrl", "GChoseProfilePicUrl: $url")
                        }
                    }
                    val selectedImageUri = data?.data

                    imagePreviewUrl=""+selectedImageUri
//                    sendImageMessage(""+imagePreviewUrl)
                    changeSendBtnFunction("IMAGE")
//                    if (selectedImageUri != null) {
//                        val selectedBitmap: Bitmap =
//                            MediaStore.Images.Media.getBitmap(this.contentResolver, selectedImageUri)
//                        binding.ivProfilePic.setImageBitmap(selectedBitmap)
//                    } else {
//                        Log.e("PersonalInfoFragment", "Selected image URI is null")
//                    }

                }

            }
        }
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



    private fun setupListeners() {
        // Add message event callbacks
        agoraChatClient!!.chatManager().addMessageListener { messages ->
            for (message in messages) {

                if(message.from==toUserId){

                    runOnUiThread {
                        when(""+message.type){
                            "TXT"-> {
                                val txt=(message.body as TextMessageBody).message
                                chatMessageViewHelper.displayMessage(this,
                                    binding,
                                    ""+txt,
                                    false)
                            }
                            "IMAGE"-> {

                                val remoteUrl=(message.body as ImageMessageBody).remoteUrl
                                chatMessageViewHelper.displayImageMessage(
                                    this,
                                    binding,
                                    ""+remoteUrl,
                                    false)
                            }
                            "VOICE"-> {
                                val remoteUrl=(message.body as VoiceMessageBody).remoteUrl
                                chatMessageViewHelper.displayAudioMessage(
                                    this,
                                    binding,
                                    ""+remoteUrl,
                                    false)
                            }

                        }

                    }
                }

                showLog(
                    "Received a " + message.type.name
                            + " message from " + message.from
                )
            }
        }

        // Add connection event callbacks
        agoraChatClient!!.addConnectionListener(object : ConnectionListener {
            override fun onConnected() {
                showLog("Joined")
            }

            override fun onDisconnected(error: Int) {
                if(isJoined) {
                    showLog("Disconnected: $error")
                    isJoined = false
                }
            }

            override fun onLogout(errorCode: Int) {
                showLog("User logging out: $errorCode")
            }

            override fun onTokenExpired() {
                // The token has expired
            }

            override fun onTokenWillExpire() {
                // The token is about to expire. Get a new token
                // from the token server and renew the token.
            }
        })
    }
    fun joinLeave() {
        Log.d("TAGCheck", "joinLeave: From: $userId , To: $toUserId")

//        if(!isAgoraJoined){
        if(true){
            Log.d("TAG98e9889", "joinLeave: runs...")


            Log.d("dvjknvkfvnf",userId.toString())
            //agoraToken =  TokenBuilder.getChatUserToken(this, userId)


            agoraChatClient!!.loginWithAgoraToken(userId,  agoraToken, object : CallBack {
                override fun onSuccess() {
                    showLog("Signed in")
                    isJoined = true
                    runOnUiThread { binding.tvIsActive.text = "Connected" }

//                    doAsyncFetchConversationsFromServer(limit,userId,conversations)
                    chatMessageViewHelper.doAsyncFetchHistoryMessages(
                        this@ChatActivity,binding,""+userId,
                        "" + toUserId,
                        Conversation.ConversationType.Chat, 1000, "", FetchMessageOption(),messages)
                }

                override fun onError(code: Int, error: String) {
                    if(code == 200) { // Already joined
                        Log.d("TAG8584994", "onError1:$code $userId $agoraToken")
                        isJoined = true
                        runOnUiThread { binding.tvIsActive.text = "Connected" }
//                        doAsyncFetchConversationsFromServer(limit,userId,conversations)
                        chatMessageViewHelper.doAsyncFetchHistoryMessages(
                            this@ChatActivity,binding,""+userId,
                            "" + toUserId,
                            Conversation.ConversationType.Chat, 1000, "", FetchMessageOption(),messages)

                    } else {
                        Log.d("TAG8584994", "onError2:$code $userId $agoraToken")
                        showLog(error)
//                        doAsyncFetchConversationsFromServer(limit,userId,conversations)
                        chatMessageViewHelper.doAsyncFetchHistoryMessages(
                            this@ChatActivity,binding,""+userId,
                            "" + toUserId,
                            Conversation.ConversationType.Chat, 1000, "", FetchMessageOption(),messages)
                    }
                }
            })
        }
    }


    fun sendMessage(content: String) {

//        val content = binding.etMessage.text.toString().trim()
        if(toUserId.isEmpty() || content.isEmpty()) {
            showLog("Receiver is not available!")
            return
        }

        // Create a ChatMessage
        val message = ChatMessage.createTextSendMessage(content, toUserId)

        // Set the message callback before sending the message
        message.setMessageStatusCallback(object : CallBack {
            override fun onSuccess() {
                showLog("Message sent")
                runOnUiThread {
                    val msg="channelName:$CHANNEL_ID,fromUserId:$userId,toUserId:$toUserId,notificationType:$CHAT_NOTIFICATION_TYPE,fromUserGender:$fromGender,fromUserName:${fromUserName.replace(","," ")},fromUserPic:$fromUserPic,content:${content.replace(","," ")}"

                    Log.d("TAG1232424",msg)
                    sendNotificationApiCall(""+token,toUserId,
                        "Text-Message from $fromUserName",
                        ""+msg,CHAT_NOTIFICATION_TYPE)

                    chatMessageViewHelper.displayMessage(this@ChatActivity
                        ,binding,
                        ""+content, true)
                    // Clear the box and hide the keyboard after sending the message
                    binding.etMessage.setText("")
                    val inputMethodManager =
                        getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                    inputMethodManager.hideSoftInputFromWindow(
                        binding.etMessage.applicationWindowToken,
                        0
                    )
                }
            }

            override fun onError(code: Int, error: String) {
                Log.d("TAG845845", "$code onError: $error")
                Log.d("TAG845845", "From:$userId To:$toUserId")
                showLog(error)
            }
        })

        // Send the message
        agoraChatClient!!.chatManager().sendMessage(message)
    }


    fun sendImageMessage(imageUrl: String) {
        if (toUserId.isEmpty() || imageUrl.isEmpty()) {
            showLog("Receiver is not available or imageUrl is empty!")
            return
        }

        // Create an Image Message
        val imageMessage = ChatMessage.createImageSendMessage(imageUrl, true, toUserId)

        // Set the message callback before sending the image message
        imageMessage.setMessageStatusCallback(object : CallBack {
            override fun onSuccess() {
                showLog("Image message sent successfully")
                runOnUiThread {

                    changeSendBtnFunction("TXT")

                    val msg = "channelName:$CHANNEL_ID,fromUserId:$userId,toUserId:$toUserId," +
                            "notificationType:$CHAT_NOTIFICATION_TYPE,fromUserGender:$fromGender,fromUserName:${fromUserName.replace(",", " ")},fromUserPic:$fromUserPic," +
                            "content:Image"

                    Log.d("TAG1232424",msg)
                    sendNotificationApiCall("" + token, toUserId,
                        "Image message from $fromUserName",
                        "" + msg, CHAT_NOTIFICATION_TYPE)

                    chatMessageViewHelper.displayImageMessage(this@ChatActivity,
                        binding, imageUrl, true)

                    // Clear the input or update the UI as needed
                    binding.ivCamera.isEnabled = true
                }
            }

            override fun onError(code: Int, error: String) {
                runOnUiThread {
                    changeSendBtnFunction("TXT")
                    Toast.makeText(this@ChatActivity, "Try Again!", Toast.LENGTH_SHORT).show()
                }
                Log.d("TAG845845", "$code onError: $error")
                Log.d("TAG845845", "From:$userId To:$toUserId")
                showLog("Error sending image message: $error")
            }
        })

        // Send the image message
        agoraChatClient!!.chatManager().sendMessage(imageMessage)
    }


    fun sendAudioMessage(audioFilePath: String?) {
        if (toUserId.isEmpty() || audioFilePath.isNullOrEmpty()) {
            showLog("Receiver is not available or audioFilePath is empty!")
            return
        }

        // Create an Audio Message
        val audioMessage = ChatMessage.createVoiceSendMessage(audioFilePath, 60, toUserId)

        // Set the message callback before sending the audio message
        audioMessage.setMessageStatusCallback(object : CallBack {
            override fun onSuccess() {
                showLog("Audio message sent successfully")
                runOnUiThread {

                    changeSendBtnFunction("TXT")

                    val msg = "channelName:$CHANNEL_ID,fromUserId:$userId,toUserId:$toUserId," +
                            "notificationType:$CHAT_NOTIFICATION_TYPE,fromUserGender:$fromGender,fromUserName:${fromUserName.replace(",", " ")},fromUserPic:$fromUserPic," +
                            "content:Audio"

                    sendNotificationApiCall("" + token, toUserId,
                        "Audio message from $fromUserName",
                        "" + msg, CHAT_NOTIFICATION_TYPE)

                    chatMessageViewHelper.displayAudioMessage(this@ChatActivity, binding, audioFilePath, true)

                    // Clear the input or update the UI as needed
                    binding.ivStartRecording.isEnabled = true
                }
            }

            override fun onError(code: Int, error: String) {
                runOnUiThread {
                    changeSendBtnFunction("TXT")
                    Toast.makeText(this@ChatActivity, "Try Again!", Toast.LENGTH_SHORT).show()
                }
                Log.d("TAG845845", "$code onError: $error")
                Log.d("TAG845845", "From:$userId To:$toUserId")
                showLog("Error sending audio message: $error")
            }
        })

        // Send the audio message
        ChatClient.getInstance().chatManager().sendMessage(audioMessage)
    }

    fun sendPdfMessage(pdfFilePath: String?) {
        if (toUserId.isEmpty() || pdfFilePath.isNullOrEmpty()) {
            showLog("Receiver is not available or audioFilePath is empty!")
            return
        }

        // Create an Audio Message
        val pdfMessage = ChatMessage.createFileSendMessage(""+pdfFilePath, ""+toUserId)

        // Set the message callback before sending the audio message
        pdfMessage.setMessageStatusCallback(object : CallBack {
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onSuccess() {
                showLog("Pdf message sent successfully")
                runOnUiThread {

                    changeSendBtnFunction("TXT")
                    val msg = "channelName:$CHANNEL_ID,fromUserId:$userId,toUserId:$toUserId," +
                            "notificationType:$CHAT_NOTIFICATION_TYPE,fromUserGender:$fromGender,fromUserName:${fromUserName.replace(",", " ")},fromUserPic:$fromUserPic," +
                            "content:Pdf"

                    sendNotificationApiCall("" + token, toUserId,
                        "Pdf message from $fromUserName",
                        "" + msg, CHAT_NOTIFICATION_TYPE)

                    chatMessageViewHelper.displayPdfMessage(this@ChatActivity, binding, pdfFilePath, true)

                    // Clear the input or update the UI as needed
                    //binding.ivStartRecording.isEnabled = true
                }
            }

            override fun onError(code: Int, error: String) {
                runOnUiThread {
                    changeSendBtnFunction("TXT")
                    Toast.makeText(this@ChatActivity, "Try Again!", Toast.LENGTH_SHORT).show()
                }
                Log.d("TAG845845", "$code onError: $error")
                Log.d("TAG845845", "From:$userId To:$toUserId")
                showLog("Error sending audio message: $error")
            }
        })

        // Send the audio message
        ChatClient.getInstance().chatManager().sendMessage(pdfMessage)
    }

    private fun changeSendBtnFunction(msgType:String){
        binding.apply {
            when(msgType){
                "TXT"->{
                    llAudioMsgPreview.visibility=View.GONE
                    llImageMsgPreview.visibility=View.GONE
                    llPdfMsgPreview.visibility=View.GONE
                    binding.ivSendButton.setOnClickListener {
                        sendMessage(binding.etMessage.text.toString().trim())
                    }

                }
                "AUDIO"->{
                    llAudioMsgPreview.visibility=View.VISIBLE
                    llImageMsgPreview.visibility=View.GONE
                    llPdfMsgPreview.visibility=View.GONE

                    ivPlayAudioPreview.setOnClickListener {
                        // Implement audio playback logic using a media player
                        chatMessageViewHelper.playAudio(outputFilePath,binding,tvDuration,ivPlayAudioPreview)
                    }
                    ivSendButton.setOnClickListener{
                        sendAudioMessage(outputFilePath)
                    }

                }
                "IMAGE"->{

                    llAudioMsgPreview.visibility=View.GONE
                    llImageMsgPreview.visibility=View.VISIBLE
                    llPdfMsgPreview.visibility=View.GONE

                    Glide.with(this@ChatActivity)
                        .load(imagePreviewUrl)
                        .placeholder(R.drawable.loading_gif)
                        .error(R.drawable.img_gray)
                        .into(ivImagePreview)

                    ivSendButton.setOnClickListener{
                        sendImageMessage(imagePreviewUrl)
                    }

                }
                "PDF"->{

                    llAudioMsgPreview.visibility=View.GONE
                    llImageMsgPreview.visibility=View.GONE
                    llPdfMsgPreview.visibility=View.VISIBLE

                    tvPdfName.setText(""+pdfPreviewUrl.substring(pdfPreviewUrl.lastIndexOf("/")+1))

                    ivSendButton.setOnClickListener{
                        sendPdfMessage(pdfPreviewUrl)
                    }

                }
                else->{
                    llAudioMsgPreview.visibility=View.GONE
                    llImageMsgPreview.visibility=View.GONE
                    llPdfMsgPreview.visibility=View.GONE
                    binding.ivSendButton.setOnClickListener {
                        sendMessage(binding.etMessage.text.toString().trim())
                    }
                }
            }
        }

    }




    private fun sendNotificationApiCall(token: String,toUserId:String,title:String,msg:String,notificationType:Int=CHAT_NOTIFICATION_TYPE) {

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


}