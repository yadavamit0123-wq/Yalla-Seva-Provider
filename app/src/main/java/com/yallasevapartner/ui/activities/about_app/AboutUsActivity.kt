package com.yallasevapartner.ui.activities.about_app

import android.os.Build
import android.os.Bundle
import android.text.Html
import android.util.Log
import android.view.View
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivityAboutUsBinding
import com.yallasevapartner.ui.activities.BaseActivity
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.view_models.api_helpers.LoginApiHelper

class AboutUsActivity : BaseActivity() {
    lateinit var binding: ActivityAboutUsBinding
//    lateinit var cmsViewModel: CmsViewModel

    override fun onResume() {
        super.onResume()

        if (!NetworkUtils.isInternetAvailable(this)) {
            NetworkUtils.askToEnableInternet(this)
        } else {
            // Internet connection is available, proceed with your logic
            aboutUsApiCall("aboutUs")
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityAboutUsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

//        cmsViewModel= ViewModelProvider(this).get(CmsViewModel::class.java)


        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@AboutUsActivity,this, ContextCompat.getDrawable(
                this@AboutUsActivity, R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }

    }

    private fun aboutUsApiCall(search: String) {
        binding.lpbLoader.visibility=View.VISIBLE

        LoginApiHelper.cmsApiCall(this,""+search){ cmsRes->
            if(cmsRes!=null){
                Log.d("MyTAG", "aboutUsApiCall: ${cmsRes?.message}")

                val content = cmsRes?.data?.discription.toString().trim()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    binding.tvText.setText(Html.fromHtml(content, Html.FROM_HTML_MODE_LEGACY));
                } else
                    binding.tvText.setText(Html.fromHtml(content));


                binding.lpbLoader.visibility= View.INVISIBLE

            }
            else{

            }
        }

    }
}