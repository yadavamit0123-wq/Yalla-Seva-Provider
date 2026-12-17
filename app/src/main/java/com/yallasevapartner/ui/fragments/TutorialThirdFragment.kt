package com.yallasevapartner.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.yallasevapartner.databinding.FragmentTutorialThirdBinding
import com.yallasevapartner.ui.activities.about_app.TutorialActivity

class TutorialThirdFragment : Fragment() {
    lateinit var binding: FragmentTutorialThirdBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentTutorialThirdBinding.inflate(layoutInflater)

        val tutorialActivity=(activity as TutorialActivity)

        return binding.root
    }
}