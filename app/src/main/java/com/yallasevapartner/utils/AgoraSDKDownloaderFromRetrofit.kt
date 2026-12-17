package com.yallasevapartner.utils

import android.content.Context
import android.util.Log
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url
import java.io.File
import java.io.FileOutputStream

object AgoraSDKDownloaderFromRetrofit{
    val folderName = "AgoraSDKFiles"
    val folderPath = "/data/data/com.yallasevapartner/files/$folderName"

    val agoraLibraryFiles = listOf<String>(
        "libagora-core.so",
        "libagora-fdkaac.so",
        "libagora-ffmpeg.so",
        "libagora-rtc-sdk.so",
        "libagora-soundtouch.so",
        "libagora_ai_echo_cancellation_extension.so",
        "libagora_ai_noise_suppression_extension.so",
        "libagora_audio_beauty_extension.so",
        "libagora_clear_vision_extension.so",
        "libagora_content_inspect_extension.so",
        "libagora_face_capture_extension.so",
        "libagora_face_detection_extension.so",
        "libagora_screen_capture_extension.so",
        "libagora_segmentation_extension.so",
        "libagora_spatial_audio_extension.so",
        "libagora_udrm3_extension.so",
        "libagora_video_av1_decoder_extension.so",
        "libagora_video_decoder_extension.so",
        "libagora_video_encoder_extension.so",
        "libagora_video_quality_analyzer_extension.so",
        "libaosl.so",
        "libvideo_dec.so",
        "libvideo_enc.so"
    )


    suspend fun downloadFiles(fileName : String, context: Context, url : String) = withContext(
        Dispatchers.IO){


        val folder =  File(context.filesDir.path,folderName)

        val file = File("${folderPath}/$fileName")

//        Log.d("dkkdfmd",file.isFile.toString())
//        Log.d("vfkvmkff",file.length().toString())
//        val file_size = file.length()/1024
//
//        Log.d("vkofvmfkvmf",file_size.toString())


        if(!folder.exists()) {
            folder.mkdir()
        }

        var outputFile = File(folder.path,fileName)

        val gson = GsonBuilder()
            .setLenient()
            .create()

        val agoraService = Retrofit.Builder().baseUrl("http://52.66.165.178/agora/").addConverterFactory(
            GsonConverterFactory.create(gson)).build().create(AgoraBackupFilesService::class.java)

        try {
            val downloadFileResponse = agoraService.downloadFileWithRetrofit(url)




            if(downloadFileResponse.isSuccessful){

                val inputStream = downloadFileResponse.body()?.byteStream()

                val totalSpace = inputStream?.available() ?: 0
                Log.d("Fvlfmvkfm", "$totalSpace $fileName TOTAL")

                if(file.exists()){

                    Log.d("Fvlfkbmfkb","$fileName is exists")

                    val existingFileSize = file.length()

                    if(existingFileSize in  (totalSpace-4)..totalSpace){
                        Log.d("Fvlfkbmfkb","$fileName size is appropriate")
                        Log.d("Fvlfkbmfkb","fileName size is $existingFileSize and server file size is $totalSpace")

                    }else{

                        Log.d("Fvlfkbmfkb","$fileName size is not appropriate")
                        Log.d("Fvlfkbmfkb","fileName size is $existingFileSize and server file size is $totalSpace NOT APPROPRIATE")


                        val outputStream = FileOutputStream(outputFile)

                        val buffer = ByteArray(8192)
                        var bytesRead: Int = 0

                        var downloadedBytes = 0

                        while (inputStream?.read(buffer)?.also { bytesRead = it } != -1) {
                            outputStream.write(buffer, 0, bytesRead)

                            downloadedBytes += bytesRead
//                    Log.d("Fvlfmvkfm",bytesRead.toString()+ " $fileName DOWNLOADED BYTES")
                            Log.d("Fvlfmvkfm",downloadedBytes.toString()+ " $fileName DOWNLOADED BYTES")
                        }
                        outputStream.flush()
                        outputStream.close()
                        inputStream.close()



                    }
                } else {

                    Log.d("Fvlfkbmfkb","$fileName is not exists")


                    val outputStream = FileOutputStream(outputFile)

                    val buffer = ByteArray(8192)
                    var bytesRead: Int = 0

                    var downloadedBytes = 0

                    while (inputStream?.read(buffer)?.also { bytesRead = it } != -1) {
                        outputStream.write(buffer, 0, bytesRead)

                        downloadedBytes += bytesRead
//                    Log.d("Fvlfmvkfm",bytesRead.toString()+ " $fileName DOWNLOADED BYTES")
                        Log.d("Fvlfmvkfm",downloadedBytes.toString()+ " $fileName DOWNLOADED BYTES")
                    }
                    outputStream.flush()
                    outputStream.close()
                    inputStream.close()


                }


            }else{
                Log.d("flvmkfmvf","Response Failure in Success download files ${downloadFileResponse.code().toString()}")

            }
        }catch (e:Exception){
            Log.d("flvmkfmvf","Failure download files ${e.message}")
        }

    }
}

interface AgoraBackupFilesService {
    @GET
    suspend fun downloadFileWithRetrofit(@Url url: String): Response<ResponseBody>


    @GET
    fun getListFiles(@Url url: String): Call<ResponseBody>
}