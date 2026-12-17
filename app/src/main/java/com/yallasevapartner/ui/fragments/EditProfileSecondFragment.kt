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
import android.provider.MediaStore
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
import com.bumptech.glide.Glide
import com.example.livedoctorapp_aadityaappsinvo.utils.convertContentFilePath_To_FilePath
import com.yallasevapartner.R
import com.yallasevapartner.adapters.AddressesListAdapter
import com.yallasevapartner.adapters.AddressesListAdapter.OnAddressClickListener
import com.yallasevapartner.adapters.RvAddMoreDocumentAdapter
import com.yallasevapartner.adapters.RvMultiCheckCategoriesAdapter
import com.yallasevapartner.adapters.RvMultiCheckCategoriesSearchAdapter
import com.yallasevapartner.databinding.FragmentEditProfileSecondBinding
import com.yallasevapartner.databinding.LayoutCustomAlertDialogBinding
import com.yallasevapartner.databinding.LayoutCustomDocumentSourceDialogBinding
import com.yallasevapartner.databinding.LayoutCustomMultiCheckDialogBinding
import com.yallasevapartner.models_api.auth.edit_profile.req.EditProfileReq
import com.yallasevapartner.models_api.auth.edit_profile.req.Picture
import com.yallasevapartner.models_api.auth.edit_profile.req.Service
import com.yallasevapartner.models_api.auth.pincode.res.Address
import com.yallasevapartner.models_api.listing.all_category.res.CategoryDetails
import com.yallasevapartner.ui.activities.BaseFragment
import com.yallasevapartner.ui.activities.EditProfileActivity
import com.yallasevapartner.utils.AmazonS3Uploader
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.AllCategoryViewModel
import com.yallasevapartner.view_models.EditProfileViewModel
import com.yallasevapartner.view_models.api_helpers.LoginApiHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale


class EditProfileSecondFragment : BaseFragment(),
    RvAddMoreDocumentAdapter.ClickListener ,RvMultiCheckCategoriesSearchAdapter.OnMultiCheckCategoriesSearchItemClickListener,
    OnAddressClickListener {

    lateinit var binding: FragmentEditProfileSecondBinding
//    lateinit var profileViewModel: ProfileViewModel
    lateinit var allCategoryViewModel: AllCategoryViewModel
    lateinit var editProfileViewModel: EditProfileViewModel
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper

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
    var aadhaarUrl=""

    lateinit var token:String
    var lat=0.0
    var long=0.0
    var cityName=""
    lateinit var editProfileActivity:EditProfileActivity


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentEditProfileSecondBinding.inflate(layoutInflater)

        editProfileActivity=activity as EditProfileActivity
        editProfileActivity.setPageNumber(2)

        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(requireContext())
        editProfileViewModel= ViewModelProvider(this).get(EditProfileViewModel::class.java)
//        profileViewModel= ViewModelProvider(this).get(ProfileViewModel::class.java)
        allCategoryViewModel= ViewModelProvider(this).get(AllCategoryViewModel::class.java)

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


        binding.etSelectServices.setOnClickListener {
            if (!NetworkUtils.isInternetAvailable(requireContext())) {
                NetworkUtils.askToEnableInternet(requireContext())
            } else {
                binding.etSelectServices.requestFocus()
                showMultiCheckListDialog()
            }

        }


        /*binding.apply {
            etPinCode.doAfterTextChanged {
                if(etPinCode.text.toString().trim().length==6){

                    val pincode=binding.etPinCode.text.toString().trim()
                    val address = getAddressFromPincode(pincode,llLoaderPincode)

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


        binding.apply {
            setTextChangeListener(etSelectServices,etBio,etPinCode,etArea,etTown,etDistrict,etState)
        }

        binding.apply {
            btnSubmit.setOnClickListener {
                if(etSelectServices.text.toString().trim().isEmpty()){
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
                else{
                    if (!NetworkUtils.isInternetAvailable(requireContext())) {
                        NetworkUtils.askToEnableInternet(requireContext())
                    } else {
                        showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Saving...",0)
                        binding.btnSubmit.text = ""

                        editProfileApiCall()
                    }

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


        setupRecyclerView()

        allCategoryApiCall()

        if (!NetworkUtils.isInternetAvailable(requireContext())) {
            NetworkUtils.askToEnableInternet(requireContext())
        } else {
            profileApiCall()
        }

        return binding.root
    }


    private fun allCategoryApiCall() {

        editProfileActivity.binding.clLoader.visibility=View.VISIBLE
        editProfileActivity.binding.lpbLoader.visibility=View.VISIBLE

        allCategoryViewModel.allCategoryLiveData.observe(viewLifecycleOwner, Observer{ allCategoryRes->
            Log.d("MyTAG", "AllCategoryApiCall: ${allCategoryRes?.message}")

            val allCategoryData=allCategoryRes?.data!!
            allCategoriesList=allCategoryData.Category

            editProfileActivity.binding.clLoader.visibility=View.GONE
            editProfileActivity.binding.lpbLoader.visibility=View.INVISIBLE
        })

        allCategoryViewModel.errorLiveData.observe(viewLifecycleOwner, Observer{ errorMessage->
            Log.d("MyTAG", "AllCategoryApiCall: $errorMessage")


            editProfileActivity.binding.clLoader.visibility=View.GONE
            editProfileActivity.binding.lpbLoader.visibility=View.INVISIBLE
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


        rvMultiCheckCategoriesAdapter= RvMultiCheckCategoriesAdapter(requireContext(), allCategoriesList)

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
                selectedCategoriesIds.clear()
                selectedCategoriesNames.clear()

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
            rvSearchList.adapter=RvMultiCheckCategoriesSearchAdapter(requireContext(),
                mutableListOf(),this@EditProfileSecondFragment,multiCheckListBinding)
        }

        editProfileActivity.binding.clLoader.visibility=View.VISIBLE
        editProfileActivity.binding.lpbLoader.visibility=View.VISIBLE

        allCategoryViewModel.allCategoryLiveData.observe(viewLifecycleOwner, Observer{ allCategoryRes->
            Log.d("MyTAG", "AllCategoryApiCall: ${allCategoryRes?.message}")

            val allCategoryData=allCategoryRes?.data!!
            (multiCheckListBinding.rvSearchList.adapter as RvMultiCheckCategoriesSearchAdapter).apply {
                setPreviousSelectedItems(selectedCategoriesIds,selectedCategoriesNames)
                clearAll()
                addAll(allCategoryData.Category)
            }

            editProfileActivity.binding.clLoader.visibility=View.GONE
            editProfileActivity.binding.lpbLoader.visibility=View.INVISIBLE
        })

        allCategoryViewModel.errorLiveData.observe(viewLifecycleOwner, Observer{ errorMessage->
            Log.d("MyTAG", "AllCategoryApiCall: $errorMessage")


            editProfileActivity.binding.clLoader.visibility=View.GONE
            editProfileActivity.binding.lpbLoader.visibility=View.INVISIBLE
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
                    LinearLayoutManager.HORIZONTAL, false)
                adapter = RvAddMoreDocumentAdapter(requireContext(), mutableListOf(),this@EditProfileSecondFragment)
            }
            rvAddresses.apply {
                layoutManager = LinearLayoutManager(
                    requireContext(),
                    LinearLayoutManager.VERTICAL, false)
                adapter = AddressesListAdapter(requireContext(), mutableListOf(),this@EditProfileSecondFragment)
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
                val tmpFile = File.createTempFile("tmp_image_file_${System.currentTimeMillis()}",
                    ".jpg", requireActivity().cacheDir).apply {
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

                            arrListDocumentUrls.add(Picture(pdfUrl))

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
                            Glide.with(requireContext())
                                .load(aadhaarUrl)
//                                .placeholder(R.drawable.loading_gif)
                                .thumbnail(Glide.with(requireContext()).load(R.drawable.shimmer__gif))
                                .into(binding.ivAadhaar)
                            binding.clLoaderAadhaar.visibility=View.GONE
                            binding.llLoaderUploadingAadhaar.visibility = View.INVISIBLE
                            isAadhaarUploaded=true
                        }
                    }

//                    val selectedImageUri = data?.data
//                    if (selectedImageUri != null) {
//                        val selectedBitmap: Bitmap =
//                            MediaStore.Images.Media.getBitmap(requireContext().contentResolver, selectedImageUri)
//                        binding.ivAadhaar.setImageBitmap(selectedBitmap)
//                        Log.d("TAG98345", "selectedImageUri:$selectedImageUri")
//                    } else {
//                        Log.e("LocationFragment", "Selected image URI is null")
//                    }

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

    private fun profileApiCall() {

        editProfileActivity.binding.clLoader.visibility=View.VISIBLE
        editProfileActivity.binding.lpbLoader.visibility=View.VISIBLE

        LoginApiHelper.profileApiCall(requireContext(),""+token){ profileRes->
            if(isAdded && context!=null && profileRes!=null){
                val profileData=profileRes?.data!!
                val professionData=profileRes?.data.proffesion_detail
                Log.d("MyTAG", "Edit profileApiCall: ${profileRes?.message}")
                binding.apply {

                    val categoriesList=professionData.category
                    selectedCategoriesIds.clear()
                    selectedCategoriesNames.clear()
                    for (data in categoriesList)
                    {
                        selectedCategoriesIds.add(Service(data._id))
                        selectedCategoriesNames.add(data.name)
                    }


                    binding.etSelectServices.setText(selectedCategoriesNames.joinToString(", "))

                    etBio.setText(professionData.bio.toString().trim())
                    etPinCode.setText(professionData.pinCode.toString().trim())
                    etArea.setText(professionData.area.toString().trim())
                    etTown.setText(professionData.town.toString().trim())
                    etDistrict.setText(professionData.district.toString().trim())
                    etState.setText(professionData.state.toString().trim())
                    sbExperience.value=professionData.experience.toFloat()


                    val receivedPictures=profileData.proffesion_detail.pictures
                    // initiate rv from here aaditya
                    for (items in receivedPictures){
                        arrListDocumentUrls.add(Picture(items.image))

                        setLayoutParam()
                        (binding.rvAddMoreDocument.adapter as?
                                RvAddMoreDocumentAdapter)?.apply {
                            addNewDoc(items.image)
                        }
                    }

                    if (profileData.aadhar_card.toString().trim().isNotEmpty()){

                        binding.ivAadhaar.visibility=View.VISIBLE
                        //binding.llAddAadhaar.visibility=View.INVISIBLE

                        Log.d("TAG1222", "aadhaar:"+profileData.aadhar_card)
                        aadhaarUrl=profileData.aadhar_card



                        if(aadhaarUrl.substring(aadhaarUrl.length-4)==".pdf"){
                            binding.ivAadhaar.setImageResource(R.drawable.loading_gif)
                            DownloadPdfTask(requireContext()) { bitmap ->
                                displayPdfOnIV(bitmap)
                            }.execute(aadhaarUrl)

                            isAadhaarUploaded=true
                        }
                        else{
                            Glide.with(requireContext())
                                .load(aadhaarUrl)
//                                .placeholder(R.drawable.loading_gif)
                                .thumbnail(Glide.with(requireContext()).load(R.drawable.shimmer__gif))
                                .error(R.drawable.img_gray) // Image to display if the load fails
                                .into(binding.ivAadhaar)

                            isAadhaarUploaded=true
                        }

                    }
                }

                editProfileActivity.binding.clLoader.visibility=View.GONE
                editProfileActivity.binding.lpbLoader.visibility=View.INVISIBLE

            }
            else{
                editProfileActivity.binding.clLoader.visibility=View.GONE
                editProfileActivity.binding.lpbLoader.visibility=View.INVISIBLE
            }
        }



    }

    private fun editProfileApiCall(type: Int=0+editProfileActivity.type) {
        val profilePicUrl=arguments?.get("profile_pic_url").toString()
        val firstName=arguments?.get("first_name")
        val lastName=arguments?.get("last_name")
        val emailId=arguments?.get("email_id")
        val countryCode=arguments?.get("country_code")
        val phoneNumber=arguments?.get("phone_number")
        val gender=arguments?.get("gender")
        val dob=arguments?.get("dob")

        Log.d("MyTAG", ""+countryCode)


        editProfileViewModel.editProfileLiveData.observe(viewLifecycleOwner, Observer { editProfileRes->
            Log.d("MyTAG", "editProfileApiCall: ${editProfileRes?.message}")
            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnSubmit.text="Submit"

            Toast.makeText(context, "Profile updated successfully.", Toast.LENGTH_SHORT).show()
            requireActivity().finish()
        })

        editProfileViewModel.errorLiveData.observe(viewLifecycleOwner,Observer{errorMessage->
            Log.d("MyTAG", "editProfileApiCallError: $errorMessage")

            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnSubmit.text="Submit"

            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()

        })

        val bio=binding.etBio.text.toString().trim()
        val freshBio=bio.replace("\n"," ")


        val editProfileReq= EditProfileReq(
            0+type,
            ""+aadhaarUrl
            ,""+freshBio
            ,""+countryCode
            ,""+dob
            ,""+emailId
            ,""+(binding.sbExperience.value.toInt())
            ,""+firstName
            ,""+gender
            ,""+lastName
            ,lat
            ,long
            ,""+(if(""+cityName=="" || ""+cityName=="null") ""+binding.etDistrict.text.toString().trim() else cityName)
            ,"45"
            ,""+phoneNumber
            ,arrListDocumentUrls
            ,selectedCategoriesIds
            ,""+profilePicUrl

            ,""+binding.etState.text.toString().trim()
            ,""+binding.etPinCode.text.toString().trim()
            ,""+binding.etTown.text.toString().trim()
            ,""+binding.etArea.text.toString().trim()
            ,""+binding.etDistrict.text.toString().trim()
            )

        editProfileViewModel.editProfileData(""+token,editProfileReq)
    }

    


    override fun crossClickListener(docUrl: String) {

        showDeleteAlertDialog(docUrl)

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

            setLayoutParam()
            (binding.rvAddMoreDocument.adapter as?
                    RvAddMoreDocumentAdapter)?.apply {
                removeDoc(docUrl)
            }
            dialog.dismiss()
        }
        alertDialogBinding.tvNegativeBtn.setOnClickListener {

            dialog.dismiss()
        }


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