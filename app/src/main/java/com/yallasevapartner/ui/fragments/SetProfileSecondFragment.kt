package com.yallasevapartner.ui.fragments

import DownloadPdfTask
import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.provider.MediaStore
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.widget.doAfterTextChanged
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.livedoctorapp_aadityaappsinvo.utils.convertContentFilePath_To_FilePath
import com.yallasevapartner.R
import com.yallasevapartner.adapters.AddressesListAdapter
import com.yallasevapartner.adapters.AddressesListAdapter.OnAddressClickListener
import com.yallasevapartner.adapters.RvAddMoreDocumentAdapter
import com.yallasevapartner.adapters.RvMultiCheckCategoriesAdapter
import com.yallasevapartner.adapters.RvMultiCheckCategoriesSearchAdapter
import com.yallasevapartner.databinding.FragmentSetProfileSecondBinding
import com.yallasevapartner.databinding.LayoutCustomAlertDialogBinding
import com.yallasevapartner.databinding.LayoutCustomDocumentSourceDialogBinding
import com.yallasevapartner.databinding.LayoutCustomMultiCheckDialogBinding
import com.yallasevapartner.databinding.LayoutRequestToAddServiceDialogBinding
import com.yallasevapartner.models_api.admin_req.add_service.req.AddServiceReq
import com.yallasevapartner.models_api.auth.edit_profile.req.Service
import com.yallasevapartner.models_api.auth.pincode.res.Address
import com.yallasevapartner.models_api.auth.set_profile.req.Picture
import com.yallasevapartner.models_api.auth.set_profile.req.SetProfileReq
import com.yallasevapartner.models_api.listing.all_category.res.CategoryDetails
import com.yallasevapartner.ui.activities.BaseFragment
import com.yallasevapartner.ui.activities.SetProfileActivity
import com.yallasevapartner.ui.activities.about_app.PrivacyPolicyActivity
import com.yallasevapartner.ui.activities.about_app.TermsConditionsActivity
import com.yallasevapartner.ui.activities.login_flow.ThanksActivity
import com.yallasevapartner.utils.AmazonS3Uploader
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.AllCategoryViewModel
import com.yallasevapartner.view_models.SetProfileViewModel
import com.yallasevapartner.view_models.admin_req.add_service.AddServiceViewModel
import com.yallasevapartner.view_models.api_helpers.LoginApiHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

class SetProfileSecondFragment : BaseFragment() ,
    RvAddMoreDocumentAdapter.ClickListener,
    RvMultiCheckCategoriesSearchAdapter.OnMultiCheckCategoriesSearchItemClickListener,
    OnAddressClickListener {

    lateinit var binding: FragmentSetProfileSecondBinding
    lateinit var allCategoryViewModel: AllCategoryViewModel
    lateinit var setProfileViewModel: SetProfileViewModel
    lateinit var addServiceViewModel: AddServiceViewModel
    lateinit var sharedPreferencesHelper:SharedPreferencesHelper

    private lateinit var rvMultiCheckCategoriesAdapter: RvMultiCheckCategoriesAdapter

    private var allCategoriesList = ArrayList<CategoryDetails>()
    var selectedCategoriesIds = ArrayList<Service>()
    var selectedCategoriesNames = ArrayList<String>()

    var arrListDocumentUrls=ArrayList<Picture>()
    var counter=0
    private val CAMERA_PERMISSION_REQUEST = 100
    private val GALLERY_PERMISSION_REQUEST = 101
    private val STORAGE_PERMISSION_REQUEST = 102
    private val STORAGE_PERMISSION_REQUEST_AADHAAR = 103

    var isAadhaarUploaded=true
    var aadhaarUrl="" //https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTZoQ7P3BYELNeXdqWVlxMpe7tmyQ_J97fnp7mY_Ls7b6NhjR4OXAYErIA-6HM9qfXcnqQ&usqp=CAU

    lateinit var token:String
    var lat=0.0
    var long=0.0
    var cityName=""
    lateinit var setProfileActivity: SetProfileActivity

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentSetProfileSecondBinding.inflate(layoutInflater)


        setProfileActivity=activity as SetProfileActivity
        setProfileActivity.setPageNumber(2)

        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(requireContext())
        setProfileViewModel= ViewModelProvider(this).get(SetProfileViewModel::class.java)
        allCategoryViewModel= ViewModelProvider(this).get(AllCategoryViewModel::class.java)
        addServiceViewModel= ViewModelProvider(this).get(AddServiceViewModel::class.java)

        token=sharedPreferencesHelper.getString("KeyToken","")
//        lat=sharedPreferencesHelper.getString("KeyCurrentLat","0.0").toDouble()
//        long=sharedPreferencesHelper.getString("KeyCurrentLong","0.0").toDouble()
//        cityName=sharedPreferencesHelper.getString("KeyCurrentCity","").toString()

        binding.sbExperience.setLabelFormatter { value ->
            if(value == 1.0f || value== 0.0f) {
                String.format(Locale.US, "%.0f year", value)
            } else {
                String.format(Locale.US, "%.0f years", value)
            }
        }


        binding.sbExperience.addOnChangeListener { slider, value, b ->
            if(value == 1.0f || value== 0.0f) {
                binding.tvExperience.text=String.format("%.0f year", value)
            } else {
                binding.tvExperience.text=String.format("%.0f years", value)
            }
        }

        binding.cbAddService.setOnCheckedChangeListener { compoundButton, isChecked ->
            binding.btnAddService.apply {
                if(isChecked) {
                    isEnabled=true
                    visibility=View.VISIBLE
                }
                else {
                    isEnabled=false
                    visibility=View.GONE
                }
            }

        }

        binding.btnAddService.setOnClickListener {
            showRequestToAddServiceDialog()
        }

        binding.etSelectServices.setOnClickListener {
            if (!NetworkUtils.isInternetAvailable(requireContext())) {
                NetworkUtils.askToEnableInternet(requireContext())
            } else {
                binding.etSelectServices.requestFocus()
                showMultiCheckListDialog()
            }

        }

        val str = binding.tvTerms.text
        val ss = SpannableString(str)
        val clickableSpan: ClickableSpan = object : ClickableSpan() {
            var isHighlighted = false // Variable to track highlighting state
            override fun onClick(textView: View) {
                val intent = Intent(requireContext(), TermsConditionsActivity::class.java)
                startActivity(intent)
                // Toggle highlight state
                isHighlighted = !isHighlighted
                // Force redraw to apply or remove highlight
                textView.invalidate()
                // Remove highlight after 0.5 second
                Handler().postDelayed({
                    isHighlighted = false // Reset highlight state after 1 second
                    textView.invalidate() // Force redraw to remove highlight
                }, 500) // 500 milliseconds = 0.5 second
            }
            override fun updateDrawState(ds: TextPaint) {
                ds.isUnderlineText = false
                if (isHighlighted) {
                    ds.bgColor = ContextCompat.getColor(requireContext(), R.color.color_dark_highlight)
                } else {
                    ds.bgColor = Color.TRANSPARENT
                }
            }
        }

        val clickableSpan2: ClickableSpan = object : ClickableSpan() {
            var isHighlighted = false // Variable to track highlighting state
            override fun onClick(textView: View) {
                val intent = Intent(requireContext(), PrivacyPolicyActivity::class.java)
                startActivity(intent)
                // Toggle highlight state
                isHighlighted = !isHighlighted
                // Force redraw to apply or remove highlight
                textView.invalidate()
                // Remove highlight after 0.5 second
                Handler().postDelayed({
                    isHighlighted = false // Reset highlight state after 1 second
                    textView.invalidate() // Force redraw to remove highlight
                }, 500) // 500 milliseconds = 0.5 second
            }
            override fun updateDrawState(ds: TextPaint) {
                ds.isUnderlineText = false
                if (isHighlighted) {
                    ds.bgColor = ContextCompat.getColor(requireContext(), R.color.color_dark_highlight)
                } else {
                    ds.bgColor = Color.TRANSPARENT
                }
            }
        }
        ss.setSpan(clickableSpan, 15, 27, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
        ss.setSpan(clickableSpan2, 30, 44, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
        binding.tvTerms.text = ss
        binding.tvTerms.movementMethod = LinkMovementMethod.getInstance()
        binding.tvTerms.highlightColor = ContextCompat.getColor(requireContext(),R.color.color_dark_highlight)




        binding.apply {
            setTextChangeListener(etSelectServices,etBio,etPinCode,etArea,etTown,etDistrict,etState)
        }


        binding.apply {
            btnSubmit.setOnClickListener {
//                if(etSelectServices.text.toString().trim().isEmpty()){
//                    Toast.makeText(requireContext(), "Please select services!", Toast.LENGTH_SHORT).show()
//                }
                if(selectedCategoriesIds.isEmpty()){
                    Toast.makeText(requireContext(), "Please select services!", Toast.LENGTH_SHORT).show()
                    etSelectServices.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etBio.text.toString().trim().isEmpty()){
                    Toast.makeText(requireContext(), "Bio is required!", Toast.LENGTH_SHORT).show()
                    etBio.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etPinCode.text.toString().trim().isEmpty()){
                    Toast.makeText(requireContext(), "Pin Code is required!", Toast.LENGTH_SHORT).show()
                    etPinCode.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etPinCode.text.toString().trim().length<6){
                    Toast.makeText(requireContext(), "Enter 6 digit pin code!", Toast.LENGTH_SHORT).show()
                    etPinCode.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etArea.text.toString().trim().isEmpty()){
                    Toast.makeText(requireContext(), "Area is required!", Toast.LENGTH_SHORT).show()
                    etArea.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etTown.text.toString().trim().isEmpty()){
                    Toast.makeText(requireContext(), "Town is required!", Toast.LENGTH_SHORT).show()
                    etTown.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etDistrict.text.toString().trim().isEmpty()){
                    Toast.makeText(requireContext(), "District is required!", Toast.LENGTH_SHORT).show()
                    etDistrict.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etState.text.toString().trim().isEmpty()){
                    Toast.makeText(requireContext(), "State is required!", Toast.LENGTH_SHORT).show()
                    etState.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
//                else if(arrListDocumentUrls.isEmpty()){
//                    Toast.makeText(requireContext(), "Please upload at least one image!", Toast.LENGTH_SHORT).show()
//                }
                else if (!isAadhaarUploaded)
                {
                    Toast.makeText(requireContext(), "Uploading aadhaar please wait!", Toast.LENGTH_SHORT).show()
                }
//                else if (!cbTerms.isChecked)
//                {
//                    Toast.makeText(requireContext(), "Please accept Terms and Conditions to continue!", Toast.LENGTH_SHORT).show()
//                }
                else{
                    if (!NetworkUtils.isInternetAvailable(requireContext())) {
                        NetworkUtils.askToEnableInternet(requireContext())
                    } else {
                        showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Saving...",0)
                        binding.btnSubmit.text = ""

                        setProfileApiCall()
                    }

                }
            }
        }

        /*binding.apply {
            etPinCode.doAfterTextChanged {
                if(etPinCode.text.toString().trim().length==6){

                    val pincode=binding.etPinCode.text.toString().trim()
                    val address = getAddressFromPincode(pincode, llLoaderPincode)

                    if (address != null) {
                        // Use the address object as needed
                        val addressLine = address.getAddressLine(0)
                        val town = address.locality
                        val district0 = address.subAdminArea
                        val district = if(district0.contains("Division")) district0.replace("Division","") else district0

                        val state = address.adminArea
                        val country = address.countryName
                        val postalCode = address.postalCode

                        val fullAddress = """
                            ${address.subLocality}
                            ${address.featureName}
                Address Line: $addressLine
                Town: $town
                District: $district
                State: $state
                Country: $country
                Postal Code: $postalCode
                Latitude: ${address.latitude}
                Longitude: ${address.longitude}
            """.trimIndent()

                        etTown.setText("$town")
                        etDistrict.setText("$district")
                        etState.setText("$state")
                        lat=address.latitude
                        long=address.longitude
                        cityName=town


                        Log.d("TAG63633663", "fullAddress:$fullAddress ") // Replace with your logic to use the address
                        llLoaderPincode.visibility=View.INVISIBLE
                    } else {
                        Log.d("TAG63633663","Please check your pincode: $pincode")
                        Toast.makeText(requireContext(), "Please check your pincode", Toast.LENGTH_SHORT).show()
                        llLoaderPincode.visibility=View.INVISIBLE
                    }
                }
            }
        }*/


        binding.apply {
            etPinCode.doAfterTextChanged {
                if(etPinCode.text.toString().trim().length==6){

                    val pincode=etPinCode.text.toString().trim()
                    llLoaderPincode.visibility=View.VISIBLE
                    LoginApiHelper.pincodeApiCall(requireContext(),""+pincode){ pincodeAddressRes->
                        if(isAdded && context!=null && pincodeAddressRes!=null){
                            val addressesList=pincodeAddressRes.result
                            Log.d("MyTAG", "Edit profileApiCall: ${pincodeAddressRes?.message}")

                            if(addressesList.isNotEmpty()){
                                Log.d("MyTAG", "Edit profileApiCall: ${addressesList}")
                                val address=addressesList[0]
                                if(address.provinceId!=null && address.districtId!=null && address.stateId!=null){
                                    etArea.setText(address.postalLocation)
                                    etTown.setText(address.province)
                                    etDistrict.setText(address.district)
                                    etState.setText(address.state)

                                    lat=(address.latitude).toDouble()
                                    long=(address.longitude).toDouble()
                                    cityName=address.province


                                    if(addressesList.size>1){

                                        Log.d("TAG6322799", "2nd addressesList: ${addressesList}")
                                        (rvAddresses.adapter as AddressesListAdapter).apply {
                                            clearAll()
                                            addAll(addressesList)
                                        }
                                        tvMoreAddress.apply {
                                            visibility=View.VISIBLE
                                            setOnClickListener {
                                                if(rvAddresses.visibility==View.VISIBLE){
                                                    switchAddressUI(true)
                                                }
                                                else{
                                                    switchAddressUI(false)
                                                }
                                            }
                                        }
                                    }
                                    else{
                                        rvAddresses.visibility=View.GONE
                                        tvMoreAddress.visibility=View.GONE
                                    }
                                }
                                else{
                                    clearAddress()
                                    Log.d("TAG6366636", "pincodeApiCall: Error4")
                                    Toast.makeText(requireContext(), "Please check your pincode!", Toast.LENGTH_SHORT).show()
                                }
                            }
                            else{
                                clearAddress()
                                Log.d("TAG6366636", "pincodeApiCall: Error3")
                                Toast.makeText(requireContext(), "Please check your pincode!", Toast.LENGTH_SHORT).show()
                            }

                            llLoaderPincode.visibility=View.INVISIBLE
                        }
                        else{
                            llLoaderPincode.visibility=View.INVISIBLE
                            Toast.makeText(requireContext(), "Please check your pincode!", Toast.LENGTH_SHORT).show()
                            Log.d("TAG6366636", "pincodeApiCall: Error2")
                            clearAddress()
                        }
                    }

                }
                else{
                    Log.d("TAG6366636", "pincodeApi no call")
                    clearAddress()
                }
            }
        }


        binding.llAddDoc.setOnClickListener {
            if (!NetworkUtils.isInternetAvailable(requireContext())) {
                NetworkUtils.askToEnableInternet(requireContext())
            } else {
                showDocumentSourceDialog()
                counter=0
            }
        }
        binding.llAddAadhaar.setOnClickListener {
            if (!NetworkUtils.isInternetAvailable(requireContext())) {
                NetworkUtils.askToEnableInternet(requireContext())
            } else {
                showDocumentSourceDialog(binding.ivAadhaar)
            }
        }
        binding.ivAadhaar.setOnClickListener {
            if (!NetworkUtils.isInternetAvailable(requireContext())) {
                NetworkUtils.askToEnableInternet(requireContext())
            } else {
                showDocumentSourceDialog(binding.ivAadhaar)
            }
        }


        setupRecyclerView()

        allCategoryApiCall()


        return binding.root
    }

    private fun clearAddress() {
        binding.apply {
            etArea.setText("")
            etTown.setText("")
            etDistrict.setText("")
            etState.setText("")
            tvMoreAddress.visibility=View.GONE
            rvAddresses.visibility=View.GONE
            (rvAddresses.adapter as AddressesListAdapter).clearAll()
            switchAddressUI(true)
        }
    }


    private fun switchAddressUI(expand:Boolean) {
        binding.apply {
            val arrowDown = ContextCompat.getDrawable(requireContext(), R.drawable.ic_arrow_down)
            val arrowUp = ContextCompat.getDrawable(requireContext(), R.drawable.ic_arrow_up)

            when(expand){
                true-> {
                    rvAddresses.visibility=View.GONE
                    tvMoreAddress.text="More"

                    tvMoreAddress.setCompoundDrawablesWithIntrinsicBounds(
                        null,null,arrowDown,null)
                }
                false-> {
                    rvAddresses.visibility=View.VISIBLE
                    tvMoreAddress.text="Less"
                    tvMoreAddress.setCompoundDrawablesWithIntrinsicBounds(
                        null,null,arrowUp,null)
                }
            }
        }
    }


    private fun showRequestToAddServiceDialog() {
        val builder = AlertDialog.Builder(requireContext())
        //builder.setTitle("Alert!")
        R.layout.layout_request_to_add_service_dialog
        val dialogBinding= LayoutRequestToAddServiceDialogBinding
            .inflate(layoutInflater)
        builder.setView(dialogBinding.root)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        dialogBinding.apply {
            tvPositiveBtn.setOnClickListener {
                if(etServiceName.text.toString().isEmpty()){
                    Toast.makeText(context, "Service name is required!", Toast.LENGTH_SHORT).show()
                }
                else if(etServiceName.text.toString().isEmpty())
                {
                    Toast.makeText(context, "Price is required!", Toast.LENGTH_SHORT).show()
                }
                else{
                    addServiceRequestApiCall(dialog,dialogBinding)
                }

            }
        }
        dialogBinding.tvNegativeBtn.setOnClickListener {
            dialog.dismiss()
        }


    }

    private fun addServiceRequestApiCall(
        dialog: AlertDialog,
        dialogBinding: LayoutRequestToAddServiceDialogBinding
    ) {
        dialogBinding.tvPositiveBtn.apply {
            isEnabled=false
            text="Sending..."
        }


        addServiceViewModel.addServiceLiveData.observe(viewLifecycleOwner,Observer{addServiceRes->
            Log.d("MyTAG", "addServiceRequestApiCall: ${addServiceRes?.message}")

            val addServiceData=addServiceRes?.data!!

            dialogBinding.etServiceName.setText("")
            dialogBinding.etPrice.setText("")

            selectedCategoriesIds.add(Service(""+addServiceData._id))

            Toast.makeText(context, "Request submitted.", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        })
        addServiceViewModel.errorLiveData.observe(viewLifecycleOwner,Observer{errorMessage->
            Log.d("MyTAG", "addServiceRequestApiCall: $errorMessage")


            Toast.makeText(context, ""+errorMessage, Toast.LENGTH_SHORT).show()
        })

        val otherServiceImgUrl="https://yallas-bucket.s3.ap-south-1.amazonaws.com/" +
                "androidImages/tmp_image_file_17139452032233015162094008393246.png"

        val addServiceReq=AddServiceReq(
            ""+otherServiceImgUrl
            ,""+dialogBinding.etServiceName.text.toString().trim()
            ,""+dialogBinding.etPrice.text.toString().trim())

        addServiceViewModel.addServiceData(addServiceReq)
    }

    private fun allCategoryApiCall() {



        setProfileActivity.binding.clLoader.visibility=View.VISIBLE
        setProfileActivity.binding.lpbLoader.visibility=View.VISIBLE

        allCategoryViewModel.allCategoryLiveData.observe(viewLifecycleOwner, Observer{ allCategoryRes->
            Log.d("MyTAG", "AllCategoryApiCall: ${allCategoryRes?.message}")

            val allCategoryData=allCategoryRes?.data!!
            allCategoriesList=allCategoryData.Category

            setProfileActivity.binding.clLoader.visibility=View.GONE
            setProfileActivity.binding.lpbLoader.visibility=View.INVISIBLE
        })

        allCategoryViewModel.errorLiveData.observe(viewLifecycleOwner, Observer{ errorMessage->
            Log.d("MyTAG", "AllCategoryApiCall: $errorMessage")


            setProfileActivity.binding.clLoader.visibility=View.GONE
            setProfileActivity.binding.lpbLoader.visibility=View.INVISIBLE
            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()

        })



        allCategoryViewModel.allCategoryData("","","",true)
    }


    private fun showMultiCheckListDialog() {
        val builder = AlertDialog.Builder(requireContext())
        //builder.setTitle("Alert!")

        R.layout.layout_custom_multi_check_dialog
        val multiCheckListBinding= LayoutCustomMultiCheckDialogBinding
            .inflate(layoutInflater)
        builder.setView(multiCheckListBinding.root)



        rvMultiCheckCategoriesAdapter=
            RvMultiCheckCategoriesAdapter(requireContext(), allCategoriesList)

        multiCheckListBinding.rvCustomMultiCheckList.adapter =rvMultiCheckCategoriesAdapter

        multiCheckListBinding.rvCustomMultiCheckList.layoutManager = LinearLayoutManager(requireContext(),
            LinearLayoutManager.VERTICAL, false)

        rvMultiCheckCategoriesAdapter.setPreviousSelectedItems(selectedCategoriesIds,selectedCategoriesNames)

//        multiCheckListBinding.tvTopic.text="Services"
        val dialog = builder.create()
        dialog.setOnDismissListener {
            binding.etSelectServices.clearFocus()
        }

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        multiCheckListBinding.apply {
            etSearchService.setOnFocusChangeListener { view, hasFocus ->
                if (hasFocus) {
                    rvCustomMultiCheckList.visibility=View.GONE
                    rvSearchList.visibility=View.VISIBLE
                } else {
                    rvCustomMultiCheckList.visibility=View.VISIBLE
                    rvSearchList.visibility=View.GONE
                }
            }
            ivSearchIcon.setOnClickListener {
                allCategoryApiCall(etSearchService.text.toString().trim(),multiCheckListBinding)
            }
            etSearchService.doOnTextChanged { text, start, before, count ->
                allCategoryApiCall(etSearchService.text.toString().trim(),multiCheckListBinding)
            }

            tvPositiveBtn.setOnClickListener {
                //logOutApiCall()
                selectedCategoriesIds=(rvCustomMultiCheckList
                    .adapter as RvMultiCheckCategoriesAdapter).getSelectedItems()

                selectedCategoriesNames=(rvCustomMultiCheckList
                    .adapter as RvMultiCheckCategoriesAdapter).getSelectedItemsName()

                binding.etSelectServices.setText(selectedCategoriesNames.joinToString(", "))


                sendMultiCheckDialogDataToActivity("Ok")
                binding.etSelectServices.clearFocus()
                dialog.dismiss()
            }
            tvNegativeBtn.setOnClickListener {

                sendMultiCheckDialogDataToActivity("Cancel")
                binding.etSelectServices.clearFocus()
                dialog.dismiss()
            }
        }


    }

    private fun allCategoryApiCall(search:String,multiCheckListBinding:LayoutCustomMultiCheckDialogBinding) {

        multiCheckListBinding.apply {
            rvSearchList.layoutManager=LinearLayoutManager(requireContext(),LinearLayoutManager.VERTICAL,false)
            rvSearchList.adapter= RvMultiCheckCategoriesSearchAdapter(requireContext(),
                mutableListOf(),this@SetProfileSecondFragment,multiCheckListBinding)
        }

        setProfileActivity.binding.clLoader.visibility=View.VISIBLE
        setProfileActivity.binding.lpbLoader.visibility=View.VISIBLE

        allCategoryViewModel.allCategoryLiveData.observe(viewLifecycleOwner, Observer{ allCategoryRes->
            Log.d("MyTAG", "AllCategoryApiCall: ${allCategoryRes?.message}")

            val allCategoryData=allCategoryRes?.data!!
            (multiCheckListBinding.rvSearchList.adapter as RvMultiCheckCategoriesSearchAdapter).apply {
                setPreviousSelectedItems(selectedCategoriesIds,selectedCategoriesNames)
                clearAll()
                addAll(allCategoryData.Category)
            }

            setProfileActivity.binding.clLoader.visibility=View.GONE
            setProfileActivity.binding.lpbLoader.visibility=View.INVISIBLE
        })

        allCategoryViewModel.errorLiveData.observe(viewLifecycleOwner, Observer{ errorMessage->
            Log.d("MyTAG", "AllCategoryApiCall: $errorMessage")


            setProfileActivity.binding.clLoader.visibility=View.GONE
            setProfileActivity.binding.lpbLoader.visibility=View.INVISIBLE
            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()

        })



        allCategoryViewModel.allCategoryData("","",""+search,true)
    }



    private fun sendMultiCheckDialogDataToActivity(data:String) {
    }

    private fun setupRecyclerView() {
        binding.apply {
            rvAddMoreDocument.apply {
                layoutManager = LinearLayoutManager(
                    requireContext(),
                    LinearLayoutManager.HORIZONTAL, false
                )
                adapter = RvAddMoreDocumentAdapter(requireContext(), mutableListOf(),this@SetProfileSecondFragment)
            }
            rvAddresses.apply {
                layoutManager = LinearLayoutManager(
                    requireContext(),
                    LinearLayoutManager.VERTICAL, false)
                adapter = AddressesListAdapter(requireContext(), mutableListOf(),this@SetProfileSecondFragment)
            }
        }
    }

    private fun showDocumentSourceDialog(imageView: ImageView) {
        val builder = AlertDialog.Builder(requireContext())

//        R.layout.layout_custom_document_source_dialog
        val docSourceBinding= LayoutCustomDocumentSourceDialogBinding
            .inflate(layoutInflater)
        builder.setView(docSourceBinding.root)

        val dialog = builder.create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        docSourceBinding.tvCamera.setOnClickListener {
            openCamera(imageView)
            dialog.dismiss()
        }
        docSourceBinding.tvGallery.setOnClickListener {
            openGallery(imageView)
            dialog.dismiss()
        }
        docSourceBinding.tvPdf.setOnClickListener {
            openStorage(imageView)
            dialog.dismiss()
        }
        docSourceBinding.tvCancelBtn.setOnClickListener {
            dialog.dismiss()
        }


    }

    private fun showDocumentSourceDialog() {

        val builder = AlertDialog.Builder(requireContext())

//        R.layout.layout_custom_document_source_dialog
        val docSourceBinding= LayoutCustomDocumentSourceDialogBinding
            .inflate(layoutInflater)
        builder.setView(docSourceBinding.root)
        docSourceBinding.tvPdf.visibility=View.GONE
        docSourceBinding.vDivider.visibility=View.GONE

        val dialog = builder.create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        docSourceBinding.tvCamera.setOnClickListener {
            openCamera()
            dialog.dismiss()
        }
        docSourceBinding.tvGallery.setOnClickListener {
            openGallery()
            dialog.dismiss()
        }
        /*docSourceBinding.tvPdf.setOnClickListener {
            openStorage()
            dialog.dismiss()
        }*/
        docSourceBinding.tvCancelBtn.setOnClickListener {
            dialog.dismiss()
        }


    }

    private fun openGallery(imageView: ImageView) {
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(galleryIntent, imageView.id)

    }

    private fun openCamera(imageView: ImageView) {

        if (hasCameraPermission()) {

            generateImageLink(imageView)

        } else {
            requestCameraPermission()
        }
    }

    private fun generateImageLink(imageView: ImageView) {
        when(imageView.id){
            binding.ivAadhaar.id-> {
                val tmpFile = File.createTempFile("tmp_image_file_${System.currentTimeMillis()}", ".jpg", requireActivity().cacheDir).apply {
                    createNewFile()
                    deleteOnExit()
                }
                imageAadhaarUri = FileProvider.getUriForFile(requireActivity(), "com.yallasevapartner.provider", tmpFile)
                getAadhaarImage.launch(imageAadhaarUri)
            }

        }
    }

    private var imageAadhaarUri : Uri? = null
    private val getAadhaarImage = registerForActivityResult(ActivityResultContracts.TakePicture()) {
        it?.let {
            if(it){
                imageAadhaarUri?.let {
                    binding.clLoaderAadhaar.visibility=View.VISIBLE
                    binding.ivAadhaar.visibility=View.VISIBLE
                    isAadhaarUploaded=false
                    val r = requireContext().convertContentFilePath_To_FilePath(it)
                    val filee = File(r?.path)


                    CoroutineScope(Dispatchers.Main).launch {
                        val defUrl = async { AmazonS3Uploader.uploadFile(filee,1,requireContext()) }
                        defUrl.join()
                        val url = defUrl.await()
                        aadhaarUrl=url.toString()
                        binding.llAddAadhaar.visibility=View.INVISIBLE


                        val selectedBitmap: Bitmap =
                            MediaStore.Images.Media.getBitmap(requireContext().contentResolver, imageAadhaarUri)
                        binding.ivAadhaar.setImageBitmap(selectedBitmap)
                        binding.clLoaderAadhaar.visibility=View.GONE
                        isAadhaarUploaded=true
                    }
                }
            }
        }
    }

    private fun openStorage(imageView: ImageView) {
        val storageIntent = Intent()
        storageIntent.action = Intent.ACTION_OPEN_DOCUMENT
        storageIntent.addCategory(Intent.CATEGORY_OPENABLE)
        storageIntent.type = "application/pdf"
        startActivityForResult(storageIntent, STORAGE_PERMISSION_REQUEST_AADHAAR)

    }
    private fun openStorage() {
        val storageIntent = Intent()
        storageIntent.action = Intent.ACTION_OPEN_DOCUMENT
        storageIntent.addCategory(Intent.CATEGORY_OPENABLE)
        storageIntent.type = "application/pdf"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            storageIntent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }

        startActivityForResult(storageIntent, STORAGE_PERMISSION_REQUEST)
    }
    private fun openGallery() {
        val galleryIntent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        galleryIntent.addCategory(Intent.CATEGORY_OPENABLE)
        galleryIntent.type = "image/*"
        galleryIntent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)

        startActivityForResult(galleryIntent, GALLERY_PERMISSION_REQUEST)
    }

    private fun openCamera() {

        if (hasCameraPermission()) {

            val tmpFile = File.createTempFile("tmp_image_file_${System.currentTimeMillis()}",
                ".jpg", requireActivity().cacheDir).apply {
                createNewFile()
                deleteOnExit()
            }
            imageUri = FileProvider.getUriForFile(requireContext(),
                "com.yallasevapartner.provider", tmpFile)
            getImage.launch(imageUri)

        } else {
            requestCameraPermission()
        }
    }


    private var imageUri : Uri? = null
    private val getImage = registerForActivityResult(
        ActivityResultContracts
            .TakePicture()) {
        it?.let {
            if(it) {
                imageUri?.let {

                    binding.llLoaderUploading.visibility=View.VISIBLE
                    binding.clLoader.visibility=View.VISIBLE

                    val r = requireContext().convertContentFilePath_To_FilePath(it)
                    val filee = File(r?.path)


                    CoroutineScope(Dispatchers.Main).launch {
                        val defUrl = async { AmazonS3Uploader.uploadFile(filee, 1,requireContext()) }
                        defUrl.join()
                        val url = defUrl.await()
                        val imageUrl = url.toString()

                        arrListDocumentUrls.add(Picture(imageUrl))

                        setLayoutParam()

                        binding.llLoaderUploading.visibility=View.GONE
                        binding.clLoader.visibility=View.GONE
                        (binding.rvAddMoreDocument.adapter as?
                                RvAddMoreDocumentAdapter)?.apply {
                            addNewDoc(imageUrl)
                        }
                    }
                }
            }
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {

                GALLERY_PERMISSION_REQUEST -> {
                    Log.d("TAG14147", "onActivityResult:Gallery ")
                    binding.llLoaderUploading.visibility = View.VISIBLE
                    binding.clLoader.visibility = View.VISIBLE

                    val clipData: ClipData? = data?.clipData
                    val imageUris: MutableList<Uri> = mutableListOf()

                    if(clipData != null) {
                        // Multiple files selected
                        for (i in 0 until clipData.itemCount) {
                            imageUris.add(clipData.getItemAt(i).uri)
                        }
                    } else {
                        // Single file selected
                        data?.data?.let {
                            imageUris.add(it)
                        }
                    }


                    for (i in imageUris.indices) {

                        Log.d("TAG14147", "size: ${imageUris.size}")

                        var uri = imageUris[i]
                        val file =
                            requireContext().convertContentFilePath_To_FilePath(uri)?.path?.let {
                                File(it)
                            }

                        CoroutineScope(Dispatchers.Main).launch {
                            val url = AmazonS3Uploader.uploadFile(file, 1,requireContext())
                            val imgUrl = url.toString()
                            Log.d("TAG14147", "onActivityResult: $imgUrl")

                            arrListDocumentUrls.add(Picture(imgUrl))

                            setLayoutParam()

                            (binding.rvAddMoreDocument.adapter as?
                                    RvAddMoreDocumentAdapter)?.apply {
                                addNewDoc(imgUrl)

                            }

                            counter++
                            if(counter == imageUris.size) {
                                binding.llLoaderUploading.visibility = View.GONE
                                binding.clLoader.visibility = View.GONE
                            }
                            ////
//                    DownloadPdfTask(this@DeleteActivity) { bitmap ->
//                        displayPdfOnIV(bitmap)
//                    }.execute(pdfUrl)
                            ////

                        }


                    }


                }

                STORAGE_PERMISSION_REQUEST -> {
                    Log.d("TAG14147", "onActivityResult:Storage ")
                    binding.llLoaderUploading.visibility = View.VISIBLE
                    binding.clLoader.visibility = View.VISIBLE
                    val clipData: ClipData? = data?.clipData
                    val pdfUris: MutableList<Uri> = mutableListOf()

                    if(clipData != null) {
                        // Multiple files selected
                        for (i in 0 until clipData.itemCount) {
                            pdfUris.add(clipData.getItemAt(i).uri)
                        }
                    } else {
                        // Single file selected
                        data?.data?.let {
                            pdfUris.add(it)
                        }
                    }

                    for (i in pdfUris.indices) {

                        Log.d("TAG14147", "size: ${pdfUris.size}")

                        var uri = pdfUris[i]
                        val file =
                            requireContext().convertContentFilePath_To_FilePath(uri)?.path?.let {
                                File(it)
                            }

                        CoroutineScope(Dispatchers.Main).launch {
                            val url = AmazonS3Uploader.uploadFile(file, 1,requireContext())
                            val pdfUrl = url.toString()
                            Log.d("TAG14147", "onActivityResult: $pdfUrl")

                            arrListDocumentUrls.add(
                                Picture(pdfUrl)
                            )

                            setLayoutParam()
                            (binding.rvAddMoreDocument.adapter as?
                                    RvAddMoreDocumentAdapter)?.apply {
                                addNewDoc(pdfUrl)

                            }

                            counter++
                            if(counter == pdfUris.size) {
                                binding.llLoaderUploading.visibility = View.GONE
                                binding.clLoader.visibility = View.GONE
                            }
                            ////
//                    DownloadPdfTask(this@DeleteActivity) { bitmap ->
//                        displayPdfOnIV(bitmap)
//                    }.execute(pdfUrl)
                            ////

                        }


                    }
                }

                STORAGE_PERMISSION_REQUEST_AADHAAR -> {

                    binding.llLoaderUploadingAadhaar.visibility = View.VISIBLE
                    binding.clLoaderAadhaar.visibility=View.VISIBLE
                    isAadhaarUploaded=false
                    // Single file selected
                    data?.data?.let {
                        var uri = it
                        val file =
                            requireContext().convertContentFilePath_To_FilePath(uri)?.path?.let {
                                File(it)
                            }

                        CoroutineScope(Dispatchers.Main).launch {
                            val url = AmazonS3Uploader.uploadFile(file, 1,requireContext())
                            val pdfUrl = url.toString()
                            aadhaarUrl = pdfUrl

                            binding.llAddAadhaar.visibility=View.INVISIBLE
                            DownloadPdfTask(requireContext()) { bitmap ->
                                binding.llLoaderUploadingAadhaar.visibility = View.VISIBLE
                                binding.clLoaderAadhaar.visibility=View.VISIBLE
                                displayPdfOnIV(bitmap)
                            }.execute(pdfUrl)
                        }


                    }





                }


                binding.ivAadhaar.id -> {
                    binding.clLoaderAadhaar.visibility=View.VISIBLE
                    binding.ivAadhaar.visibility=View.VISIBLE
                    binding.llLoaderUploadingAadhaar.visibility = View.VISIBLE
                    isAadhaarUploaded=false
                    data?.data?.let {
                        val file = requireContext().convertContentFilePath_To_FilePath(it)
                        val nFile = file?.path.let { File(it) }

                        CoroutineScope(Dispatchers.Main).launch {
                            val url =  AmazonS3Uploader.uploadFile(nFile,1,requireContext())
                            aadhaarUrl=url.toString()
                            binding.llAddAadhaar.visibility=View.INVISIBLE
                            binding.clLoaderAadhaar.visibility=View.GONE
                            binding.llLoaderUploadingAadhaar.visibility = View.INVISIBLE
                            isAadhaarUploaded=true
                        }
                    }

                    val selectedImageUri = data?.data
                    if (selectedImageUri != null) {
                        val selectedBitmap: Bitmap =
                            MediaStore.Images.Media.getBitmap(requireContext().contentResolver, selectedImageUri)
                        binding.ivAadhaar.setImageBitmap(selectedBitmap)
                    } else {
                        Log.e("LocationFragment", "Selected image URI is null")
                    }

                }

            }
        }
    }

    private fun displayPdfOnIV(bitmap: Bitmap) {
        binding.ivAadhaar.setImageBitmap(bitmap)
        binding.llLoaderUploadingAadhaar.visibility = View.INVISIBLE
        binding.clLoaderAadhaar.visibility=View.GONE
        isAadhaarUploaded=true
    }

    private fun setProfileApiCall() {
        val profilePicUrl=arguments?.get("profile_pic_url").toString()
        val firstName=arguments?.get("first_name")
        val lastName=arguments?.get("last_name")
        val emailId=arguments?.get("email_id")
        val countryCode=arguments?.get("country_code")
        val phoneNumber=arguments?.get("phone_number")
        val gender=arguments?.get("gender")
        val dob=arguments?.get("dob")

//        val lat=sharedPreferencesHelper.getString("KeyCurrentLat","0.0").toDouble()
//        val long=sharedPreferencesHelper.getString("KeyCurrentLong","0.0").toDouble()
//        val cityName=sharedPreferencesHelper.getString("KeyCurrentCity","").toString()

        Log.d("MyTAG", ""+countryCode)

//        val arrListPics=ArrayList<Picture>()
//        arrListPics.add(Picture("https://img.freepik.com/free-photo/benchman-fixing-engine-car_114579-2807.jpg"))
//        arrListPics.add(Picture("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT4impagq6L83uHkkKTibnmYtOrFb3M8Cp5zUXjDlgU2F6ZmWoLw57vLVID3g&s"))
//        arrListPics.add(Picture("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS64NjdS851kB7hIO0oo8GIpD_51Dhg9FayBG6jEqsUkpXxNRYqkhzuxxcLrg&s"))


        setProfileViewModel.setProfileLiveData.observe(viewLifecycleOwner, Observer { setProfileRes->
            Log.d("MyTAG", "setProfileApiCall: ${setProfileRes?.message}")
            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnSubmit.text="Submit"

            Toast.makeText(context, "Profile setup successful.", Toast.LENGTH_SHORT).show()
            Toast.makeText(context, "Please wait for admin verification.", Toast.LENGTH_SHORT).show()

            //sharedPreferencesHelper.putString("KeyIsProfileSetupDone","true")
//            val intent= Intent(requireContext(), LoginActivity::class.java)
//            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
//            startActivity(intent)
//            requireActivity().finish()

            val intent= Intent(requireContext(), ThanksActivity::class.java)
            startActivity(intent)
            requireActivity().finish()


        })

        setProfileViewModel.errorLiveData.observe(viewLifecycleOwner,Observer{errorMessage->
            Log.d("MyTAG", "setProfileApiCallError: $errorMessage")

            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnSubmit.text="Submit"

            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()

        })

        val userId=sharedPreferencesHelper.getString("KeyUserId","")

        val bio=binding.etBio.text.toString().trim()
        val freshBio=bio.replace("\n"," ")


        val setProfileReq = SetProfileReq(
            ""+aadhaarUrl
            ,""+freshBio
            ,""+countryCode
            ,""+dob
            ,""+emailId
            ,""+binding.sbExperience.value.toInt()
            ,""+firstName
            ,""+gender
            ,""+lastName
            ,lat
            ,long
            ,""+(if(""+cityName=="" || ""+cityName=="null") ""+binding.etDistrict.text.toString().trim() else cityName)
            ,"45"
            ,""+phoneNumber
            ,arrListDocumentUrls
            ,"1"
            ,selectedCategoriesIds
            ,""+binding.etPinCode.text.toString().trim()

            ,""+binding.etDistrict.text.toString().trim()
            ,""+binding.etArea.text.toString().trim()
            ,""+binding.etState.text.toString().trim()
            ,""+binding.etTown.text.toString().trim()
            ,""+binding.etReferralCode.text.toString().trim()
            ,""+profilePicUrl
            ,""+userId

        )

        setProfileViewModel.setProfileData(""+token,setProfileReq)
    }

    private fun myFunSaveLoginData() {

    }

    

    

    override fun crossClickListener(docUrl: String) {
        showDeleteAlertDialog(docUrl)

    }
    private fun showDeleteAlertDialog(docUrl: String) {
        val builder = AlertDialog.Builder(requireContext())
        //builder.setTitle("Alert!")

        val alertDialogBinding= LayoutCustomAlertDialogBinding
            .inflate(layoutInflater)
        builder.setView(alertDialogBinding.root)

        alertDialogBinding.tvAlert.text="Alert!"
        alertDialogBinding.tvMessage.text="Do you want to remove the document?"
        alertDialogBinding.tvPositiveBtn.setTextColor(Color.RED)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        alertDialogBinding.tvPositiveBtn.setOnClickListener {

            arrListDocumentUrls.remove(Picture(docUrl))

            (binding.rvAddMoreDocument.adapter as?
                    RvAddMoreDocumentAdapter)?.apply {
                removeDoc(docUrl)
            }

            setLayoutParam()

            dialog.dismiss()
        }
        alertDialogBinding.tvNegativeBtn.setOnClickListener {

            dialog.dismiss()
        }


    }
    private fun setLayoutParam(){
        val params =
            (binding.rvAddMoreDocument.layoutParams as LinearLayout.LayoutParams)
        params.weight=when {
            arrListDocumentUrls.size >= 2 -> 2f
            arrListDocumentUrls.size == 1 -> 4f
            else -> 6f
        }

        binding.rvAddMoreDocument.layoutParams = params
    }

    override fun onMultiCheckCategoriesSearchItemClick(
        categoryDetails: CategoryDetails,
        isChecked: Boolean,
        multiCheckListBinding: LayoutCustomMultiCheckDialogBinding
    ) {

//        (multiCheckListBinding.rvCustomMultiCheckList.adapter as? RvMultiCheckCategoriesAdapter)?.apply {
//            updateArrListSelectedItem(categoryDetails._id,categoryDetails.name)
//        }


        Log.d("TAG3663", "$selectedCategoriesIds  ,,,\n $selectedCategoriesNames")

        if(selectedCategoriesIds.contains(Service(categoryDetails._id))){
            selectedCategoriesIds.remove(Service(categoryDetails._id))
            selectedCategoriesNames.remove(categoryDetails.name)
        }
        else{
            selectedCategoriesIds.add(Service(categoryDetails._id))
            selectedCategoriesNames.add(categoryDetails.name)
        }

        Log.d("TAG3663", "$selectedCategoriesIds  ,,,\n $selectedCategoriesNames")

        (multiCheckListBinding.rvCustomMultiCheckList.adapter as? RvMultiCheckCategoriesAdapter)?.apply {
            setPreviousSelectedItems(selectedCategoriesIds,selectedCategoriesNames)
        }
    }
    override fun onAddressClick(address: Address) {
        binding.apply {
            etArea.setText(address.postalLocation)
            etTown.setText(address.province)
            etDistrict.setText(address.district)
            etState.setText(address.state)

            lat=(address.latitude).toDouble()
            long=(address.longitude).toDouble()
            cityName=address.province
        }
        switchAddressUI(true)
    }
}