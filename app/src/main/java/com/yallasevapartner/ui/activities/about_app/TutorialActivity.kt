package com.yallasevapartner.ui.activities.about_app

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivityTutorialBinding
import com.yallasevapartner.ui.activities.BaseActivity
import com.yallasevapartner.ui.fragments.TutorialFirstFragment
import com.yallasevapartner.ui.fragments.TutorialFourthFragment
import com.yallasevapartner.ui.fragments.TutorialSecondFragment
import com.yallasevapartner.ui.fragments.TutorialThirdFragment
import com.yallasevapartner.utils.SharedPreferencesHelper

class TutorialActivity : BaseActivity() {
    lateinit var binding: ActivityTutorialBinding
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityTutorialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)



        binding.tvSkipBtn.setOnClickListener {
            sharedPreferencesHelper.putString("KeyIsTutorialReadOrSkipped","skipped")
            val intent= Intent(this, EnableLocationActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.ivNextBtn.background=createRippleDrawable(this,binding.ivNextBtn, ContextCompat.getDrawable(this,
            R.drawable.tutorial_arrow_next))

        binding.ivNextBtn.setOnClickListener {
            // Navigate to the next page in ViewPager
            val currentItem = binding.vpMyRequest.currentItem
            if (currentItem < 3) { // Assuming you have 4 fragments (0, 1, 2, 3)
                binding.vpMyRequest.currentItem = currentItem + 1
            } else {
                // Handle the case when you are already on the last fragment
                sharedPreferencesHelper.putString("KeyIsTutorialReadOrSkipped","read")
                val intent=Intent(this, EnableLocationActivity::class.java)
                startActivity(intent)
                finish()
            }
        }



    }

    private fun initViewPager() {

        try {
            binding.vpMyRequest.isSaveFromParentEnabled = false
            binding.vpMyRequest.isSaveEnabled = false

        }
        catch (e:Exception){}
        val viewPagerAdapter = ViewPagerAdapter(supportFragmentManager,lifecycle)

        binding.vpMyRequest.adapter = viewPagerAdapter

        try {
            binding.vpMyRequest.registerOnPageChangeCallback(onPageChangeCallback)
        }catch (e:Exception){

        }


    }


    class ViewPagerAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
        FragmentStateAdapter(fragmentManager, lifecycle) {

        override fun getItemCount(): Int {
            return 4
        }

        override fun createFragment(position: Int): Fragment {
            return when(position){
                0 -> TutorialFirstFragment()
                1 -> TutorialSecondFragment()
                2 -> TutorialThirdFragment()
                3 -> TutorialFourthFragment()
                else -> TutorialFirstFragment()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        initViewPager()
        hideSkipButton()
    }


    override fun onDestroy() {
        super.onDestroy()
        try {
            binding.vpMyRequest.unregisterOnPageChangeCallback(onPageChangeCallback)
        }catch (e:Exception){

        }
    }

    val onPageChangeCallback = object : ViewPager2.OnPageChangeCallback(){
        override fun onPageScrollStateChanged(state: Int) {
            super.onPageScrollStateChanged(state)
//            binding.vpMyRequest.isUserInputEnabled = !(state == ViewPager2.SCROLL_STATE_DRAGGING)
            hideSkipButton()
        }

        override fun onPageScrolled(
            position: Int,
            positionOffset: Float,
            positionOffsetPixels: Int
        ) {
            super.onPageScrolled(position, positionOffset, positionOffsetPixels)
        }

        override fun onPageSelected(position: Int) {
            super.onPageSelected(position)
//            binding.tlMyRequestTabs.getTabAt(position)?.select()

        }
    }

    fun hideSkipButton(){
        when(binding.vpMyRequest.currentItem){
            0->binding.cvSkipBtn.visibility= View.VISIBLE
            1->binding.cvSkipBtn.visibility= View.VISIBLE
            2->binding.cvSkipBtn.visibility= View.VISIBLE
            3->binding.cvSkipBtn.visibility= View.GONE
        }

    }



}