package com.yallasevapartner.ui.activities.about_app

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.animation.AnimationUtils
import androidx.annotation.RequiresApi
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivitySplashScreenBinding
import com.yallasevapartner.ui.activities.BaseActivity
import com.yallasevapartner.ui.activities.HomeActivity
import com.yallasevapartner.ui.activities.LoginActivity
import com.yallasevapartner.utils.AgoraSDKDownloaderFromRetrofit
import com.yallasevapartner.utils.SharedPreferencesHelper
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class SplashScreenActivity :  BaseActivity() {
    lateinit var binding: ActivitySplashScreenBinding
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(this)

        if(!sharedPreferencesHelper.getBoolean("KeyIsAllFilesSaved",false)) {
//            downloadAgoraSOFiles()
        }

        lightStatusBar()
        fullScreenOnly()
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        window.decorView.setOnApplyWindowInsetsListener { view, windowInsets ->
            windowInsetsController.hide(WindowInsetsCompat.Type.statusBars())
            windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())
            view.onApplyWindowInsets(windowInsets)
        }



        Handler().postDelayed({
            binding.ivSplash.isVisible=true

            //loading our custom made animations
            val animation = AnimationUtils.loadAnimation(this, R.anim.fade_in)
            //starting the animation
            binding.ivSplash.startAnimation(animation)

        },500)


        Handler().postDelayed({


            val isTutorialReadOrSkipped=sharedPreferencesHelper.getString("KeyIsTutorialReadOrSkipped","unread")
            val isLocationEnabled=sharedPreferencesHelper.getString("KeyIsLocationEnabled","false")
            val isAlreadyLoggedIn=sharedPreferencesHelper.getString("KeyIsAlreadyLoggedIn","false")
            //val isProfileSetupDone=sharedPreferencesHelper.getString("KeyIsProfileSetupDone","false")
            if (isTutorialReadOrSkipped.toString()=="read" || isTutorialReadOrSkipped.toString()=="skipped" ) {
                if(isLocationEnabled == "true") {
                    if(isAlreadyLoggedIn == "true") {
                        val intent = Intent(this@SplashScreenActivity, HomeActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        val intent = Intent(this@SplashScreenActivity, LoginActivity::class.java)
                        startActivity(intent)
                        finish()
                    }

                } else {
                    val intent =
                        Intent(this@SplashScreenActivity, EnableLocationActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }

            else{
                val intent= Intent(this@SplashScreenActivity, TutorialActivity::class.java)
                startActivity(intent)
                finish()
            }

        },2500)
    }


    @OptIn(DelicateCoroutinesApi::class)
    fun downloadAgoraSOFiles(){
        Log.d("vkmfkvmfvf", "downloadAgoraSOFiles runs...")

        GlobalScope.launch {
            AgoraSDKDownloaderFromRetrofit.agoraLibraryFiles.forEachIndexed { index, fileName ->

                if(!sharedPreferencesHelper.getBoolean(""+fileName,false)){
                    val link = "http://52.66.165.178/agora/${Build.SUPPORTED_ABIS.first()}/$fileName"

                    async { AgoraSDKDownloaderFromRetrofit.downloadFiles(fileName, this@SplashScreenActivity, link)}.join()

                    sharedPreferencesHelper.putBoolean(""+fileName,true)
                    Log.d("vkmfkvmfvf", "$index downloaded")
                }
                else{
                    Log.d("vkmfkvmfvf", "$index is exist")
                }
            }

            sharedPreferencesHelper.putBoolean("KeyIsAllFilesSaved",true)
            Log.d("vkmfkvmfvf","Called")
            //  startActivity(intent(this@splashscreen,voiceCallActivity::class.java))

        }

    }


}