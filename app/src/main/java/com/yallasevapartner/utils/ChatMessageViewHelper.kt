package com.yallasevapartner.utils

import android.app.Activity
import android.app.Dialog
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.Log
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivityChatBinding
import io.agora.ValueCallBack
import io.agora.chat.ChatClient
import io.agora.chat.ChatMessage
import io.agora.chat.Conversation
import io.agora.chat.CursorResult
import io.agora.chat.FetchMessageOption
import io.agora.chat.FileMessageBody
import io.agora.chat.ImageMessageBody
import io.agora.chat.TextMessageBody
import io.agora.chat.VoiceMessageBody
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatMessageViewHelper private constructor(context: Context,private val activity:Activity) {

    companion object {
        private var instance: ChatMessageViewHelper? = null

        fun getInstance(context: Context,activity: Activity): ChatMessageViewHelper {
            if (instance == null) {
                synchronized(ChatMessageViewHelper::class) {
                    instance = ChatMessageViewHelper(context,activity)
                }
            }
            return instance!!
        }
    }

    private var player: ExoPlayer? = null
    private var isPlaying: Boolean = false
    private lateinit var durationHandler: Handler
    private lateinit var durationRunnable: Runnable

    fun doAsyncFetchHistoryMessages(
        context: Context,
        binding:ActivityChatBinding,
        userId:String,
        conversationId: String,
        type: Conversation.ConversationType,
        pageSize: Int, cursor: String,
        option: FetchMessageOption,
        messages: MutableList<ChatMessage>
    ) {
        ChatClient.getInstance().chatManager().asyncFetchHistoryMessages(
            conversationId,
            type,
            pageSize,
            cursor,
            option,
            object : ValueCallBack<CursorResult<ChatMessage>?> {
                @RequiresApi(Build.VERSION_CODES.O)
                override fun onSuccess(value: CursorResult<ChatMessage>?) {
                    if(value != null) {
                        val list = value.data
                        if(list != null && list.size > 0) {
                            messages.addAll(list)

                            for (msg in messages.reversed()){
                                val isSentMessage= if(msg.from.toString()==""+userId) true else false
                                val txt=msg.body.toString()
                                val time=longTimeToSimpleTime(msg.msgTime)
                                val messageType=if(txt.endsWith(".jpg")) "image" else if(txt.endsWith(".mp4")) "video" else if(txt.endsWith(".mp3")) "audio" else "text"

                                Log.d("TAG78978954", "txt $txt")
                                Log.d("TAG78978954", "messageType $messageType")
                                Log.d("TAG78978954", "msg.type ${msg.type}")
                                activity.runOnUiThread {
                                    when(""+msg.type){
                                        "TXT"-> {
                                            val txt=(msg.body as TextMessageBody).message
                                            displayMessage(
                                                context,
                                                binding,
                                                ""+txt,
                                                isSentMessage,
                                                ""+time)
                                        }
                                        "IMAGE"-> {
                                            val remoteUrl=(msg.body as ImageMessageBody).remoteUrl
                                            displayImageMessage(
                                                context,
                                                binding,
                                                ""+remoteUrl,
                                                isSentMessage,
                                                ""+time)
                                        }
                                        "VOICE"-> {

                                            val remoteUrl=(msg.body as VoiceMessageBody).remoteUrl
                                            val duration=(msg.body as VoiceMessageBody).fileSize
                                            Log.d("TAG7897866954", "duration $duration")
                                            displayAudioMessage(
                                                context,
                                                binding,
                                                ""+remoteUrl,
                                                isSentMessage,
                                                ""+time)
                                        }

                                        "FILE"-> {

                                            val remoteUrl=(msg.body as FileMessageBody).remoteUrl
                                            displayPdfMessage(
                                                context,
                                                binding,
                                                ""+remoteUrl,
                                                isSentMessage,
                                                ""+time)
                                        }
                                    }
                                }

                            }
                        }
                        val newCursor = value.cursor
                        if(!TextUtils.isEmpty(newCursor)) {
                            doAsyncFetchHistoryMessages(
                                context,
                                binding,
                                userId,
                                conversationId,
                                type,
                                pageSize,
                                newCursor,
                                option,
                                messages
                            )
                        }
                    }
                }

                override fun onError(error: Int, errorMsg: String) {}
            })
    }
    fun extractImageRemoteUrl(input: String): String? {
        val regex = """remoteurl:\s*(\S+)""".toRegex()  // Regex pattern to match 'remoteurl: <url>'
        val matchResult = regex.find(input)  // Find the match in the input string
        return matchResult?.groups?.get(1)?.value  // Return the first capturing group (the URL)
    }
    fun extractAudioRemoteUrl(input: String): String? {
        val regex = Regex("remoteurl:(https?://[^,]+)")
        val matchResult = regex.find(input)
        return matchResult?.groups?.get(1)?.value
    }

    fun displayMessage(
        context: Context,
        binding: ActivityChatBinding,
        messageText: String?, isSentMessage: Boolean,
//        messageType:String,
        time: String ="") {
        val llParent = LinearLayout(context)
        llParent.layoutParams = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.MATCH_PARENT,
            ConstraintLayout.LayoutParams.WRAP_CONTENT
        )
        llParent.setBackgroundColor(Color.TRANSPARENT)

        // Create a CardView for the message
        val cvParentShape = CardView(context)
        cvParentShape.id = R.id.cvMessageMe
        val cvParentShapeParams = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.WRAP_CONTENT,
            ConstraintLayout.LayoutParams.WRAP_CONTENT
        )


        if(isSentMessage){
            cvParentShape.setCardBackgroundColor(ContextCompat.getColor(context, R.color.app_violet))
            llParent.gravity = Gravity.END
//            cardParams.topToTop = ConstraintLayout.LayoutParams.PARENT_ID
//            cardParams.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
//            cardParams.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
            cvParentShapeParams.setMargins(
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._60sdp),
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
            )
        }
        else{
            cvParentShape.setCardBackgroundColor(ContextCompat.getColor(context, R.color.white))
            llParent.gravity = Gravity.START
//            cardParams.topToTop = ConstraintLayout.LayoutParams.PARENT_ID
//            cardParams.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
//            cardParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID
            cvParentShapeParams.setMargins(
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._60sdp),
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
            )
        }

        cvParentShape.layoutParams = cvParentShapeParams
        cvParentShape.radius = context.resources.getDimension(com.intuit.sdp.R.dimen._10sdp)


        // Create a LinearLayout to hold the message and time
        val llTextTime = LinearLayout(context)
        llTextTime.id = R.id.llContainerMe
        llTextTime.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        )
        llTextTime.orientation = LinearLayout.VERTICAL
        llTextTime.minimumWidth=200




        // Create a new TextView
        val tvMessage = TextView(context)
        val tvMessageParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        tvMessageParams.setMargins(
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
        )
        tvMessage.layoutParams = tvMessageParams

        tvMessage.text = messageText
//        messageTextView.setPadding(15, 15, 15, 15)
        tvMessage.setTextColor(if (isSentMessage) Color.WHITE else Color.BLACK)
        tvMessage.setTextSize(
            binding.messageList.context.resources.getDimension(com.intuit.sdp.R.dimen._10sdp) /
                    binding.messageList.context.resources.displayMetrics.scaledDensity
        )

        // Create a TextView for the time of the message
        val tvTime = TextView(binding.messageList.context)
        val tvTimeParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        //setMargins(int left, int top, int right, int bottom)
        tvTimeParams.setMargins(
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._2sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._2sdp)
        )
        tvTime.layoutParams = tvTimeParams

        if(time.isEmpty()){
            tvTime.text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        }
        else{
            tvTime.text = time
        }

        tvTime.setTextColor(ContextCompat.getColor(context, R.color.hint_gray)) // Time text color
        tvTime.setTextSize(
            binding.messageList.context.resources.getDimension(com.intuit.sdp.R.dimen._8sdp) /
                    binding.messageList.context.resources.displayMetrics.scaledDensity
        )
        if(isSentMessage){
            tvTime.gravity = Gravity.END
        }
        else{
            tvTime.gravity = Gravity.START
        }

        //Create a ImageView for the image-message
        val ivImage= ImageView(context)
        val ivImageParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        ivImageParams.setMargins(
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
        )
        ivImage.layoutParams = ivImageParams

        /*when(messageType){
            "image"-> {
                Glide.with(context)
                    .load(messageText)
                    .placeholder(R.drawable.loading_gif)
                    .error(R.drawable.img_gray)
                    .into(ivImage)
                llTextTime.addView(ivImage)
            }
            "video"-> {

            }
            "audio"->{

            }
        }*/
        // Add message TextView and time TextView to the LinearLayout

        llTextTime.addView(tvMessage)
        llTextTime.addView(tvTime)

        // Add LinearLayout to CardView
        cvParentShape.addView(llTextTime)

        // Add CardView to ConstraintLayout
        llParent.addView(cvParentShape)

        binding.messageList.addView(llParent)
        binding.scrollView.post(Runnable { binding.scrollView.fullScroll(ScrollView.FOCUS_DOWN) })

    }


    fun displayImageMessage(
        context: Context,
        binding: ActivityChatBinding,
        imageUrl: String?, isSentMessage: Boolean,
//        messageType:String,
        time: String ="") {
        val llParent = LinearLayout(context)
        llParent.layoutParams = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.MATCH_PARENT,
            ConstraintLayout.LayoutParams.WRAP_CONTENT
        )
        llParent.setBackgroundColor(Color.TRANSPARENT)

        // Create a CardView for the message
        val cvParentShape = CardView(context)
        cvParentShape.id = R.id.cvMessageMe
        val cvParentShapeParams = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.WRAP_CONTENT,
            ConstraintLayout.LayoutParams.WRAP_CONTENT
        )


        if(isSentMessage){
            cvParentShape.setCardBackgroundColor(ContextCompat.getColor(context, R.color.app_violet))
            llParent.gravity = Gravity.END
//            cardParams.topToTop = ConstraintLayout.LayoutParams.PARENT_ID
//            cardParams.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
//            cardParams.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
            cvParentShapeParams.setMargins(
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._60sdp),
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
            )
        }
        else{
            cvParentShape.setCardBackgroundColor(ContextCompat.getColor(context, R.color.white))
            llParent.gravity = Gravity.START
//            cardParams.topToTop = ConstraintLayout.LayoutParams.PARENT_ID
//            cardParams.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
//            cardParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID
            cvParentShapeParams.setMargins(
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._60sdp),
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
            )
        }

        cvParentShape.layoutParams = cvParentShapeParams
        cvParentShape.radius = context.resources.getDimension(com.intuit.sdp.R.dimen._10sdp)


        // Create a LinearLayout to hold the message and time
        val llTextTime = LinearLayout(context)
        llTextTime.id = R.id.llContainerMe
        llTextTime.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        )
        llTextTime.orientation = LinearLayout.VERTICAL
        llTextTime.minimumWidth=200




        // Create a new TextView
        val tvMessage = TextView(context)
        val tvMessageParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        tvMessageParams.setMargins(
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
        )
        tvMessage.layoutParams = tvMessageParams

        tvMessage.text = imageUrl
//        messageTextView.setPadding(15, 15, 15, 15)
        tvMessage.setTextColor(if (isSentMessage) Color.WHITE else Color.BLACK)
        tvMessage.setTextSize(
            binding.messageList.context.resources.getDimension(com.intuit.sdp.R.dimen._10sdp) /
                    binding.messageList.context.resources.displayMetrics.scaledDensity
        )

        // Create a TextView for the time of the message
        val tvTime = TextView(binding.messageList.context)
        val tvTimeParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        //setMargins(int left, int top, int right, int bottom)
        tvTimeParams.setMargins(
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._2sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._2sdp)
        )
        tvTime.layoutParams = tvTimeParams

        if(time.isEmpty()){
            tvTime.text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        }
        else{
            tvTime.text = time
        }

        tvTime.setTextColor(ContextCompat.getColor(context, R.color.hint_gray)) // Time text color
        tvTime.setTextSize(
            binding.messageList.context.resources.getDimension(com.intuit.sdp.R.dimen._8sdp) /
                    binding.messageList.context.resources.displayMetrics.scaledDensity
        )
        if(isSentMessage){
            tvTime.gravity = Gravity.END
        }
        else{
            tvTime.gravity = Gravity.START
        }

        // Create a CardView for image border
        val cvImageBorder = CardView(context)
        cvImageBorder.radius = context.resources.getDimension(com.intuit.sdp.R.dimen._7sdp)
        cvImageBorder.setCardBackgroundColor(ContextCompat.getColor(context, R.color.white))

        val cvImageBorderParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        cvImageBorderParams.setMargins(
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
        )
        cvImageBorder.layoutParams = cvImageBorderParams



        //Create a ImageView for the image-message
        val ivImage= ImageView(context)
        val ivImageParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        ivImageParams.setMargins(
            0,0,0,0
        )
        ivImage.layoutParams = ivImageParams

        ivImage.adjustViewBounds=true
        ivImage.scaleType= ImageView.ScaleType.CENTER_CROP


        Glide.with(context)
            .load(imageUrl)
            .placeholder(R.drawable.loading_gif)
            .error(R.drawable.img_gray)
            .into(ivImage)

        ivImage.setOnClickListener {
            //showImageDialog(context, imageUrl)
        }

        cvImageBorder.addView(ivImage)
        llTextTime.addView(cvImageBorder)

        // Add message TextView and time TextView to the LinearLayout

//        llTextTime.addView(tvMessage)
        llTextTime.addView(tvTime)

        // Add LinearLayout to CardView
        cvParentShape.addView(llTextTime)

        // Add CardView to ConstraintLayout
        llParent.addView(cvParentShape)

        binding.messageList.addView(llParent)
        binding.scrollView.post(Runnable { binding.scrollView.fullScroll(ScrollView.FOCUS_DOWN) })

    }


    @RequiresApi(Build.VERSION_CODES.O)
    fun displayPdfMessage(
        context: Context,
        binding: ActivityChatBinding,
        pdfUrl: String?, // URL of the audio message
        isSentMessage: Boolean,
        time: String = ""
    ) {
        val llParent = LinearLayout(context).apply {
            layoutParams = ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.MATCH_PARENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
            )
            setBackgroundColor(Color.TRANSPARENT)
            gravity = if (isSentMessage) Gravity.END else Gravity.START
        }

        // Create a CardView for the message
        val cvParentShape = CardView(context).apply {
//            id = R.id.cvMessageAudio
            radius = context.resources.getDimension(com.intuit.sdp.R.dimen._10sdp)
            setCardBackgroundColor(if (isSentMessage)
                ContextCompat.getColor(context, R.color.app_violet)
            else
                ContextCompat.getColor(context, R.color.white)
            )
        }

        val cvParentShapeParams = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.MATCH_PARENT,
            ConstraintLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(
                if (isSentMessage) {
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._100sdp)
                } else {
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
                },
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                if (isSentMessage) {
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
                } else {
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._100sdp)
                },
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
            )
        }

        cvParentShape.layoutParams = cvParentShapeParams

        // Create a LinearLayout to hold the audio controls
        val llPdfContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            minimumWidth=500
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity= Gravity.CENTER_VERTICAL
//            weightSum=3f
        }

        // Create a TextView for the time of the message
        val tvTime = TextView(binding.messageList.context)
        val tvTimeParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        //setMargins(int left, int top, int right, int bottom)
        tvTimeParams.setMargins(
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._2sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._2sdp)
        )
        tvTime.layoutParams = tvTimeParams
        if(time.isEmpty()){
            tvTime.text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        }
        else{
            tvTime.text = time
        }

        tvTime.setTextColor(ContextCompat.getColor(context, R.color.hint_gray)) // Time text color
        tvTime.setTextSize(
            binding.messageList.context.resources.getDimension(com.intuit.sdp.R.dimen._8sdp) /
                    binding.messageList.context.resources.displayMetrics.scaledDensity
        )
        if(isSentMessage){
            tvTime.gravity = Gravity.END
        }
        else{
            tvTime.gravity = Gravity.START
        }

        // Create a TextView for audio duration (optional)



        // Create a play button
        val downloadIcon = ImageView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
                )
            }

            setImageResource(R.drawable.ic_download_file) // Replace with your play icon
        }

        val tvPdfName = TextView(context).apply {

            setText(""+pdfUrl?.substring(pdfUrl.lastIndexOf("/")+1)+""+".pdf")
            setTextColor(if (isSentMessage) Color.WHITE else Color.BLACK)
            setTextSize(
                binding.messageList.context.resources.getDimension(com.intuit.sdp.R.dimen._8sdp) /
                        binding.messageList.context.resources.displayMetrics.scaledDensity
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                weight = 1f // Adjust the weight as needed
                setMargins(
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)) // Margin between play button and duration
            }
        }


        // Add play button and duration TextView to the audio container
        llPdfContainer.addView(downloadIcon)
        llPdfContainer.addView(tvPdfName)


        llPdfContainer.setOnClickListener {
//            showImageDialog(context, pdfUrl)
            Log.d("TAG789589065978954", "pdfUrl $pdfUrl")


            if ((""+pdfUrl).startsWith("content://")) {
                // It's a content URI, open with ContentResolver
                openPdfFromContentUri(context, Uri.parse(pdfUrl))
            } else if ((""+pdfUrl).startsWith("http://") || (""+pdfUrl).startsWith("https://")) {
                // It's an HTTP/HTTPS URL, download and open
                downloadAndOpenPdfFromUrl(context, ""+pdfUrl)
            }

        }

        // Create a LinearLayout to hold audio controls and time
        val llTextTime = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            minimumWidth=200
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            addView(llPdfContainer)
            addView(tvTime)
        }

        // Add LinearLayout to CardView
        cvParentShape.addView(llTextTime)

        // Add CardView to parent layout
        llParent.addView(cvParentShape)

        // Add parent layout to message list
        binding.messageList.addView(llParent)

        // Scroll to the bottom
        binding.scrollView.post {
            binding.scrollView.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun downloadAndOpenPdfFromUrl(context: Context, pdfUrl: String) {
        val request = DownloadManager.Request(Uri.parse(pdfUrl))
        request.setTitle("Downloading PDF")
        request.setDescription("Downloading file from $pdfUrl")
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        request.setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, "downloaded_pdf.pdf")

        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val downloadId = manager.enqueue(request)

        // Register a BroadcastReceiver to listen for when download completes
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
                if (id == downloadId) {
                    // Open the downloaded PDF file
                    val uri = manager.getUriForDownloadedFile(downloadId)
                    openPdfFromContentUri(context!!, uri!!)
                }
            }
        }

        val intentFilter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        context.registerReceiver(receiver, intentFilter, Context.RECEIVER_NOT_EXPORTED)  // Add the flag

    }


    fun openPdfFromContentUri(context: Context, pdfUri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(pdfUri, "application/pdf")
        intent.flags = Intent.FLAG_ACTIVITY_NO_HISTORY
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Handle error if no PDF viewer is installed
            activity.runOnUiThread {
                Log.e("TAG12345", "No PDF viewer found")
                Toast.makeText(context, "No PDF viewer found", Toast.LENGTH_SHORT).show()
            }
        }
    }







    fun displayAudioMessage(
        context: Context,
        binding: ActivityChatBinding,
        audioUrl: String?, // URL of the audio message
        isSentMessage: Boolean,
        time: String = ""
    ) {
        val llParent = LinearLayout(context).apply {
            layoutParams = ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.MATCH_PARENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
            )
            setBackgroundColor(Color.TRANSPARENT)
            gravity = if (isSentMessage) Gravity.END else Gravity.START
        }

        // Create a CardView for the message
        val cvParentShape = CardView(context).apply {
//            id = R.id.cvMessageAudio
            radius = context.resources.getDimension(com.intuit.sdp.R.dimen._10sdp)
            setCardBackgroundColor(if (isSentMessage)
                ContextCompat.getColor(context, R.color.app_violet)
            else
                ContextCompat.getColor(context, R.color.white)
            )
        }

        val cvParentShapeParams = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.WRAP_CONTENT,
            ConstraintLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(
                if (isSentMessage) {
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._100sdp)
                } else {
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
                },
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                if (isSentMessage) {
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
                } else {
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._100sdp)
                },
                binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
            )
        }

        cvParentShape.layoutParams = cvParentShapeParams

        // Create a LinearLayout to hold the audio controls
        val llAudioContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            minimumWidth=500
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity= Gravity.CENTER_VERTICAL
//            weightSum=3f
        }

        // Create a TextView for the time of the message
        val tvTime = TextView(binding.messageList.context)
        val tvTimeParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        //setMargins(int left, int top, int right, int bottom)
        tvTimeParams.setMargins(
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._2sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
            binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._2sdp)
        )
        tvTime.layoutParams = tvTimeParams
        if(time.isEmpty()){
            tvTime.text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        }
        else{
            tvTime.text = time
        }

        tvTime.setTextColor(ContextCompat.getColor(context, R.color.hint_gray)) // Time text color
        tvTime.setTextSize(
            binding.messageList.context.resources.getDimension(com.intuit.sdp.R.dimen._8sdp) /
                    binding.messageList.context.resources.displayMetrics.scaledDensity
        )
        if(isSentMessage){
            tvTime.gravity = Gravity.END
        }
        else{
            tvTime.gravity = Gravity.START
        }

        // Create a TextView for audio duration (optional)
        val tvDuration = TextView(context).apply {
            text = "00:00" // Placeholder for audio duration
            setTextColor(if (isSentMessage) Color.WHITE else Color.BLACK)
            setTextSize(
                binding.messageList.context.resources.getDimension(com.intuit.sdp.R.dimen._8sdp) /
                        binding.messageList.context.resources.displayMetrics.scaledDensity
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                weight = 1f // Adjust the weight as needed
                setMargins(
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)) // Margin between play button and duration
            }
        }

        // Create a play button
        val playButton = ImageView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp),
                    binding.messageList.context.resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
                )
            }

            setImageResource(R.drawable.mini_ic_play) // Replace with your play icon
            setOnClickListener {
                // Implement audio playback logic using a media player
                playAudio(audioUrl,binding,tvDuration,this)
            }
        }


        // Add play button and duration TextView to the audio container
        llAudioContainer.addView(playButton)
        llAudioContainer.addView(tvDuration)



        // Create a LinearLayout to hold audio controls and time
        val llTextTime = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            minimumWidth=200
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            addView(llAudioContainer)
            addView(tvTime)
        }

        // Add LinearLayout to CardView
        cvParentShape.addView(llTextTime)

        // Add CardView to parent layout
        llParent.addView(cvParentShape)

        // Add parent layout to message list
        binding.messageList.addView(llParent)

        // Scroll to the bottom
        binding.scrollView.post {
            binding.scrollView.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }
    fun playAudio(audioUrl: String?, binding: ActivityChatBinding, tvDuration: TextView, playButton: ImageView) {
        if (audioUrl == null) {
            return // Exit if there's no audio URL
        }

        // Initialize ExoPlayer if it's not already initialized
        if (player == null) {
            player = ExoPlayer.Builder(binding.messageList.context).build()
            val mediaItem = MediaItem.fromUri(audioUrl)

            // Check the duration and set the maximum length to 1.5 minutes
            player?.setMediaItem(mediaItem)
            player?.prepare()
            player?.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        releasePlayer() // Release the player when playback is finished
                        playButton.setImageResource(R.drawable.mini_ic_play) // Change icon to play
                    }
                }
            })

            // Set the initial duration
            val duration = player?.duration ?: 0
            tvDuration.text = formatDuration(duration)

            // Initialize handler for updating duration
            durationHandler = Handler(Looper.getMainLooper())
            durationRunnable = Runnable {
                updateAudioLength(tvDuration) // Update duration every second
                durationHandler.postDelayed(durationRunnable, 1000) // Schedule the next update
            }
        }

        // Play or pause the audio based on current state
        if (isPlaying) {
            player?.pause()
            playButton.setImageResource(R.drawable.mini_ic_play) // Set play icon when paused
            durationHandler.removeCallbacks(durationRunnable) // Stop duration updates
        } else {
            player?.playWhenReady = true
            playButton.setImageResource(R.drawable.mini_ic_pause) // Set pause icon when playing
            durationHandler.post(durationRunnable) // Start duration updates
        }

        isPlaying = !isPlaying
    }

    private fun formatDuration(duration: Long): String {
        if (duration <= 0 || duration > 90_000) { // Check for a valid duration (1.5 minutes in milliseconds)
            return "00:00"
        }

        val minutes = (duration / 1000) / 60
        val seconds = (duration / 1000) % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    private fun updateAudioLength(tvDuration: TextView) {
        player?.let {
            val currentPosition = it.currentPosition // Current playback position in milliseconds
            // Update your UI TextView with remaining time
            val remainingTime = it.duration - currentPosition
            tvDuration.text = formatDuration(remainingTime)
        }
    }

    private fun releasePlayer() {
        player?.release()
        player = null
        isPlaying = false // Reset playback state
        durationHandler.removeCallbacks(durationRunnable) // Stop any ongoing duration updates
    }


    fun longTimeToSimpleTime(timestamp:Long): String {
        val timestamp = timestamp // Your timestamp here
        val sdf = SimpleDateFormat("hh:mm a")
        val date = Date(timestamp)
        val formattedTime = sdf.format(date)

        return formattedTime
    }

    fun showImageDialog(context: Context, imageUrl: String?) {
        val dialog = Dialog(context)
        dialog.setContentView(R.layout.layout_custom_image_viewer_dialog)

        // Get the ImageView from the dialog layout
        val ivImageDialog = dialog.findViewById<ImageView>(R.id.ivImage)

        // Load the image into the ImageView using Glide
        Glide.with(context)
            .load(imageUrl)
            .placeholder(R.drawable.loading_gif)
            .error(R.drawable.img_gray)
            .into(ivImageDialog)

        // Show the dialog
        dialog.show()
    }


}