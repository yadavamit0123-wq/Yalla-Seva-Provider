package com.yallasevapartner.ui.activities

import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivityEditProfileBinding
import com.yallasevapartner.ui.fragments.EditProfileFirstFragment
import java.util.Calendar

class EditProfileActivity : BaseActivity() {
    lateinit var binding: ActivityEditProfileBinding
    private var selectedFromDate: Calendar = Calendar.getInstance()
    var currentPage=1


    var type=0//change to 1 for rejected profile
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        type=intent.getIntExtra("KeyTypeRejected",0)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()


        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@EditProfileActivity,this, ContextCompat.getDrawable(
                this@EditProfileActivity,R.drawable.login_arrow_back))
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
        val defaultFragment = EditProfileFirstFragment()
        fragmentTransaction.replace(R.id.flFragmentContainer, defaultFragment,"TagEditProfileFirstFragment")
        fragmentTransaction.commit()

    }


    fun setPageNumber(page :Int){
        when(page){
            1-> {
                currentPage=1
                binding.vLine2.background = ContextCompat.getDrawable(this, R.color.hint_gray)
                binding.tv3.apply {
                    setTextColor(ContextCompat.getColor(this@EditProfileActivity,R.color.app_blue))//hint_gray
                    background=ContextCompat.getDrawable(this@EditProfileActivity, R.drawable.bg_tv_circle)
                }
                binding.tvProfessionalInfo.setTextColor(ContextCompat.getColor(this@EditProfileActivity,R.color.hint_gray))
            }
            2-> {
                currentPage=2
                binding.vLine2.background = ContextCompat.getDrawable(this, R.color.app_blue)
                binding.tv3.apply {
                    setTextColor(ContextCompat.getColor(this@EditProfileActivity,R.color.white))
                    background=ContextCompat.getDrawable(this@EditProfileActivity, R.drawable.bg_tv_circle_selected)
                }
                binding.tvProfessionalInfo.setTextColor(ContextCompat.getColor(this@EditProfileActivity,R.color.app_blue))
            }
        }

    }




}