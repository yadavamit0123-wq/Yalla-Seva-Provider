package com.example.livedoctorapp_aadityaappsinvo.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileOutputStream

fun String.appendWithFileBasePath() = "/data/data/com.example.laqshaya$this"

fun Context.convertContentFilePath_To_FilePath(uri: Uri): File? {

    try {
        val mimetype = this.contentResolver.getType(uri)
        val extenstion = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimetype)

        val tmpFile = if (mimetype?.contains("image") == true) {
            File.createTempFile("tmp_image_file_${System.currentTimeMillis()}", ".$extenstion", this.cacheDir).apply {
                createNewFile()
            }
        } else {
            File.createTempFile("tmp_video_file_${System.currentTimeMillis()}", ".$extenstion", this.cacheDir).apply {
                createNewFile()
            }
        }

        //Writing to content file uri stream to new File.
        val op = FileOutputStream(tmpFile)
        op.write(this.contentResolver.openInputStream(uri)?.readBytes())
        op.close()

        Log.d("dvkmkvfv",tmpFile.path.toString())

        return tmpFile

    }catch (e:Exception){
        Log.d("fvvnkfvf",e.message.toString())
        return null
    }


}

fun Any.getExpiryInSeconds(days : Int): Int {
    val seconds = 60 //1 minute
    val hours = 60 // 1 hour
    val day = 24 //1 day.

    val oneDaySeconds = seconds*hours*day

    Log.d("fvvlkf",(oneDaySeconds*days).toString())

    return oneDaySeconds*days
}
