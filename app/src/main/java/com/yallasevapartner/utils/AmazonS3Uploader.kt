package com.yallasevapartner.utils

import android.content.Context
import android.util.Log
import com.amazonaws.auth.BasicAWSCredentials
import com.amazonaws.regions.Region
import com.amazonaws.services.s3.AmazonS3
import com.amazonaws.services.s3.AmazonS3Client
import com.amazonaws.services.s3.model.CannedAccessControlList
import com.amazonaws.services.s3.model.PutObjectRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class AmazonS3Uploader {

    companion object{

        suspend fun uploadFile(file: File?, mediaType: Int,context: Context) : String? = withContext(Dispatchers.IO){

          //  var mediaMetadata: MediaRequestData? = null
            var url: String? = null


            kotlin.runCatching {

                val sharedPreferencesHelper=SharedPreferencesHelper.getInstance(context)
                val access_key=sharedPreferencesHelper.getString("cred_access_key","")
                val bucket_name=sharedPreferencesHelper.getString("cred_bucket_name","")
                val region=sharedPreferencesHelper.getString("cred_region","")
                val screte_access_key= sharedPreferencesHelper.getString("cred_screte_access_key","")


                val credentials = BasicAWSCredentials(""+access_key, ""+screte_access_key)
                val s3Client: AmazonS3 = AmazonS3Client(credentials)
                s3Client.setRegion(Region.getRegion(""+region))

                val objectKey = "androidImages/${file?.name}"

                val request = PutObjectRequest(""+bucket_name, objectKey, file)

                // Set the ACL (Access Control List) for the uploaded object (optional)
                request.setCannedAcl(CannedAccessControlList.PublicRead); // Public read access, adjust as needed

                // Upload the file to S3
                s3Client.putObject(request)

                 url  = s3Client.getUrl(""+bucket_name, objectKey).toString()

                Log.d("Flnkfnbfb",url.toString())

             //   mediaMetadata = MediaRequestData(media = url.toString(), mediaType = mediaType)

            }.onSuccess {
                return@withContext url
            }.onFailure {
                Log.d("vkfnvkff",it.message.toString())
                return@withContext null
            }
            return@withContext  url
        }

    }
}