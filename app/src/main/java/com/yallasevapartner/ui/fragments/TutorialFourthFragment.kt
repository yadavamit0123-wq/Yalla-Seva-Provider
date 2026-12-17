package com.yallasevapartner.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.yallasevapartner.databinding.FragmentTutorialFourthBinding
import com.yallasevapartner.ui.activities.about_app.TutorialActivity

class TutorialFourthFragment : Fragment() {
    lateinit var binding: FragmentTutorialFourthBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentTutorialFourthBinding.inflate(layoutInflater)

        val tutorialActivity=(activity as TutorialActivity)

        return binding.root
    }
}