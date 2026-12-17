package com.yallasevapartner.ui.activities.login_flow

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivityThanksBinding
import com.yallasevapartner.ui.activities.EditProfileActivity
import com.yallasevapartner.ui.activities.LoginActivity

class ThanksActivity : AppCompatActivity() {
    lateinit var binding: ActivityThanksBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        binding=ActivityThanksBinding.inflate(layoutInflater)
        super.onCreate(savedInstanceState)
        setContentView(binding.root)


        val message=intent.getStringExtra("KeyMessage")
        val isActive=intent.getIntExtra("KeyIsActive",0)

        when(isActive)
        {
            2-> {
                binding.apply {
                    tvRejectText.visibility=View.VISIBLE
                    tvMessage2.text = "Reason: "+ "$message".replaceFirstChar { it -> it.uppercase() }
                    tvMessage2.setTextColor(ContextCompat.getColor(this@ThanksActivity, R.color.error_red))
                    tvMessage3.text = "Please update your profile"
                    btnAction.text = "Update Profile"
                }
            }
            else->{
                binding.apply {
                    tvRejectText.visibility=View.GONE
                    tvMessage2.setTextColor(ContextCompat.getColor(this@ThanksActivity, R.color.text_gray))
                }

            }
        }
        Glide.with(this)
            .load(R.drawable.one_check_gif)
            .into(binding.ivAllDone)

        binding.ivAllDone.visibility= View.VISIBLE

        binding.btnAction.apply {
            setOnClickListener {
                if(text=="Update Profile")
                {
                    val intent= Intent(this@ThanksActivity, EditProfileActivity::class.java)
                    intent.putExtra("KeyTypeRejected",1)
                    //intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finish()
                }
                else{
                    val intent= Intent(this@ThanksActivity, LoginActivity::class.java)
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finish()
                }
            }

        }

    }
}