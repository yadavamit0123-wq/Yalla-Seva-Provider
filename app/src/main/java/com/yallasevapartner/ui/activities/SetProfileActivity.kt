package com.yallasevapartner.ui.activities

import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivitySetProfileBinding
import com.yallasevapartner.ui.fragments.SetProfileFirstFragment
import com.yallasevapartner.utils.SharedPreferencesHelper

class SetProfileActivity : BaseActivity() {
    lateinit var binding: ActivitySetProfileBinding
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    var currentPage=1

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySetProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper = SharedPreferencesHelper.getInstance(this)

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@SetProfileActivity,this, ContextCompat.getDrawable(
                this@SetProfileActivity,R.drawable.login_arrow_back))
            setOnClickListener {
                if(currentPage==1)
                {
                    finish()
                }
                else {
                    supportFragmentManager.popBackStack()
                }
            }
        }


        val fragmentTransaction = supportFragmentManager.beginTransaction()
        val defaultFragment = SetProfileFirstFragment()
        fragmentTransaction.replace(R.id.flFragmentContainer, defaultFragment,"TagSetProfileFirstFragment")
        fragmentTransaction.commit()

    }

    fun setPageNumber(page :Int){
        when(page){
            1-> {
                currentPage=1
                binding.vLine2.background = ContextCompat.getDrawable(this, R.color.hint_gray)
                binding.tv3.apply {
                    setTextColor(ContextCompat.getColor(this@SetProfileActivity,R.color.app_blue))
                    background=ContextCompat.getDrawable(this@SetProfileActivity, R.drawable.bg_tv_circle)
                }
                binding.tvProfessionalInfo.setTextColor(ContextCompat.getColor(this@SetProfileActivity,R.color.hint_gray))
            }
            2-> {
                currentPage=2
                binding.vLine2.background = ContextCompat.getDrawable(this, R.color.app_blue)
                binding.tv3.apply {
                    setTextColor(ContextCompat.getColor(this@SetProfileActivity,R.color.white))
                    background=ContextCompat.getDrawable(this@SetProfileActivity, R.drawable.bg_tv_circle_selected)
                }
                binding.tvProfessionalInfo.setTextColor(ContextCompat.getColor(this@SetProfileActivity,R.color.app_blue))
            }
        }

    }

}