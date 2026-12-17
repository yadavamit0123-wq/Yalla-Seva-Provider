package com.yallasevapartner.ui.fragments

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.provider.MediaStore
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ScrollView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.widget.doOnTextChanged
import com.bumptech.glide.Glide
import com.example.livedoctorapp_aadityaappsinvo.utils.convertContentFilePath_To_FilePath
import com.google.gson.Gson
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.yallasevapartner.R
import com.yallasevapartner.databinding.FragmentSetProfileFirstBinding
import com.yallasevapartner.databinding.LayoutCustomDocumentSourceDialogBinding
import com.yallasevapartner.models_api.auth.change.does_exist.res.ValidateDetailsRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.ui.activities.BaseFragment
import com.yallasevapartner.ui.activities.SetProfileActivity
import com.yallasevapartner.utils.AmazonS3Uploader
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.RetrofitBuilder
import com.yallasevapartner.utils.SharedPreferencesHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Response
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SetProfileFirstFragment : BaseFragment() {

    lateinit var binding: FragmentSetProfileFirstBinding
    lateinit var sharedPreferencesHelper:SharedPreferencesHelper

    lateinit var setProfileActivity: SetProfileActivity

    private var selectedFromDate: Calendar = Calendar.getInstance()

    var isNewEmail=true
    var isNewPhoneNumber=true
    lateinit var token:String
    var lat=0.0
    var long=0.0

    var isProfilePicUploaded=false
    var gender="male"
    var uploadedPicUrl=""
    private val CAMERA_PERMISSION_REQUEST = 100
    private val GALLERY_PERMISSION_REQUEST = 101

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentSetProfileFirstBinding.inflate(layoutInflater)

        setProfileActivity=activity as SetProfileActivity
        setProfileActivity.setPageNumber(1)

        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(requireContext())

        token=sharedPreferencesHelper.getString("KeyToken","")
        lat=sharedPreferencesHelper.getString("KeyCurrentLat","0.0").toDouble()
        long=sharedPreferencesHelper.getString("KeyCurrentLong","0.0").toDouble()


        Log.d("MyTAG67373", "$lat $long")
        if(lat==0.0 || long==0.0){
            Log.d("MyTAG67373","Location not saved properly.")
            setProfileActivity.getLocation()
        }
        else{
            Log.d("MyTAG67373","Location already saved.")
        }


        binding.tvCountryCode.registerCarrierNumberEditText(binding.etPhoneNumber)

        binding.tvCountryCode.fullNumber=sharedPreferencesHelper.getString("KeyUnformattedPhoneNumber","")

        binding.etPhoneNumber.setOnFocusChangeListener { view, hasFocus ->
            if(hasFocus){
                binding.llPhoneNumber.setBackgroundResource(R.drawable.et_focused_bg)
            }
            else{
                binding.llPhoneNumber.setBackgroundResource(R.drawable.et_unfocused_bg)
            }
        }

        val genderMaleSelector=genderDrawable(
            ContextCompat.getDrawable(requireContext(),R.drawable.set_profile_male_selected)!!
            , ContextCompat.getDrawable(requireContext(),R.drawable.set_profile_male_unselected)!!)

        val genderFemaleSelector=genderDrawable(
            ContextCompat.getDrawable(requireContext(),R.drawable.set_profile_female_selected)!!
            , ContextCompat.getDrawable(requireContext(),R.drawable.set_profile_female_unselected)!!)

        val genderOtherSelector=genderDrawable(
            ContextCompat.getDrawable(requireContext(),R.drawable.set_profile_other_selected)!!
            , ContextCompat.getDrawable(requireContext(),R.drawable.set_profile_other_unselected)!!)

        binding.cbGenderMale.apply {
            setCompoundDrawablesWithIntrinsicBounds(genderMaleSelector, null, null, null)
            setOnClickListener {
                isChecked=true
                gender="male"
                selectedGenderIs(this)
            }
        }
        binding.cbGenderFemale.apply {
            setCompoundDrawablesWithIntrinsicBounds(genderFemaleSelector, null, null, null)
            setOnClickListener {
                isChecked=true
                gender="female"
                selectedGenderIs(this)
            }
        }
        binding.cbGenderOther.apply {
            setCompoundDrawablesWithIntrinsicBounds(genderOtherSelector, null, null, null)
            setOnClickListener {
                isChecked=true
                gender="other"
                selectedGenderIs(this)
            }
        }


        binding.etDOB.setOnClickListener {
            // Set blue background
            binding.etDOB.setBackgroundResource(R.drawable.et_focused_bg)
            // Calculate 18 years ago from the current date
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.YEAR, -18)
            val eighteenYearsAgo = calendar.timeInMillis

            val datepickerdialog = DatePickerDialog(
                requireContext(), { _, year, monthOfYear, dayOfMonth ->
                    // Display Selected date in tvFromDate
                    val selectedDate =
                        String.format("%02d/%02d/%04d", dayOfMonth, monthOfYear + 1, year)
                    binding.etDOB.setText(selectedDate)

                    selectedFromDate.set(year, monthOfYear, dayOfMonth)

                    // Reset background color
                    binding.etDOB.setBackgroundResource(R.drawable.et_unfocused_bg)

                },
                selectedFromDate.get(Calendar.YEAR),
                selectedFromDate.get(Calendar.MONTH),
                selectedFromDate.get(Calendar.DAY_OF_MONTH)
            )
            // Set the minimum date to 18 years ago
            datepickerdialog.datePicker.maxDate = eighteenYearsAgo

            datepickerdialog.setOnDismissListener {
                binding.etDOB.setBackgroundResource(R.drawable.et_unfocused_bg)
            }

            datepickerdialog.show()
        }


        //Image ripple effect
        binding.ivUploadPic.apply {
            background = createRippleDrawable(
                requireContext(),
                binding.ivUploadPic,
                ContextCompat.getDrawable(requireContext(), R.drawable.set_profile_camera)
            )
            setOnClickListener {
                if (!NetworkUtils.isInternetAvailable(requireContext())) {
                    NetworkUtils.askToEnableInternet(requireContext())
                } else {
                    showImageSourceDialog()
                }
            }
        }

        binding.apply {
            setTextChangeListener(etFirstName,etLastName,etPhoneNumber,etEmail,etDOB)
        }

        binding.apply {
            btnNext.setOnClickListener {
                if (!isProfilePicUploaded)
                {
                    Toast.makeText(requireContext(), "Please upload profile pic!", Toast.LENGTH_SHORT).show()
                    scrollView.fullScroll(ScrollView.FOCUS_UP);
                }
                else if (etFirstName.text.toString().isEmpty())
                {
                    Toast.makeText(context, "First name is required!", Toast.LENGTH_SHORT).show()
                    etFirstName.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etLastName.text.toString().isEmpty())
                {
                    Toast.makeText(context, "Last Name is required!", Toast.LENGTH_SHORT).show()
                    etLastName.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etPhoneNumber.text.toString().isEmpty())
                {
                    Toast.makeText(context, "Phone number is required!", Toast.LENGTH_SHORT).show()
                    etPhoneNumber.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etPhoneNumber.text.toString().trim().length<10){
                    Toast.makeText(context, "Invalid phone number!", Toast.LENGTH_SHORT).show()
                    etPhoneNumber.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etEmail.text.toString().isEmpty())
                {
                    Toast.makeText(context, "Email is required!", Toast.LENGTH_SHORT).show()
                    etEmail.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etEmail.text.toString().isNotEmpty()
                    && !Patterns.EMAIL_ADDRESS.matcher(etEmail.text.toString().trim()).matches())
                {
                    Toast.makeText(context, "Email is invalid!", Toast.LENGTH_SHORT).show()
                    etEmail.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(!isNewEmail){
                    Toast.makeText(requireContext(), "Email already exists!", Toast.LENGTH_SHORT).show()
                    etEmail.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }

                else if (etDOB.text.toString().isEmpty())
                {
                    Toast.makeText(context, "Date of Birth is required!", Toast.LENGTH_SHORT).show()
                    etDOB.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }

                else{
                    if (!NetworkUtils.isInternetAvailable(requireContext())) {
                        NetworkUtils.askToEnableInternet(requireContext())
                    } else {
                        showLoaderWithTextOnButton(clLoaderText,tvLoader,"Saving...",0)
                        btnNext.text = ""

                        sendDataToSecondPage()
                    }

                }

            }
        }

        binding.etEmail.doOnTextChanged { text, start, before, count ->
            val emailId=binding.etEmail.text.toString().trim()
            if(binding.etEmail.text.toString().isNotEmpty()
                && Patterns.EMAIL_ADDRESS.matcher(binding.etEmail.text.toString().trim()).matches()){
                validateDetailsApiCall(""+emailId,"",0)
            }
        }

//        binding.etPhoneNumber.doOnTextChanged { text, start, before, count ->
//            val phoneNum=binding.etPhoneNumber.text.toString().trim()
//            if(phoneNum.length==10){
//                validateDetailsApiCall("",""+phoneNum,10)
//            }
//        }

        return binding.root
    }


    private fun validateDetailsApiCall(email:String,phoneNumber:String,check:Int) {
        //binding.clLoader.visibility=View.VISIBLE
        Log.d("TAG7774", "validateDetailsApiCall: $email $phoneNumber $check")

        val apiService = RetrofitBuilder.apiService
        val call = apiService.getValidateDetailsApi(""+token,""+email,"91",""+phoneNumber)

        call.enqueue(object : retrofit2.Callback<ValidateDetailsRes> {
            override fun onResponse(call: Call<ValidateDetailsRes>, response: Response<ValidateDetailsRes>) {
                if (response.isSuccessful) {
                    val validateDetailsRes = response.body()!!
                    if(check==0){
                        isNewEmail = validateDetailsRes.status_code==1
                        Log.d("TAG7774", "validateDetailsApiCall: $isNewEmail")
                    }
                    else{

                        isNewPhoneNumber = validateDetailsRes.status_code==1
                    }
                    //binding.clLoader.visibility=View.GONE
                }
                else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse =
                            Gson().fromJson(errorBody, ErrorRes::class.java)
                        if(check==0){
                            isNewEmail = errorResponse.status_code==1
                            Log.d("TAG7774", "validateDetailsApiCall: $isNewEmail")
                        }
                        else{

                            isNewPhoneNumber = errorResponse.status_code==1
                        }
                        //binding.clLoader.visibility=View.GONE

                    } catch (e: Exception) {
                        // Fallback if there is an issue parsing the error response
                        Toast.makeText(
                            requireContext(),
                            response.message(),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }

            override fun onFailure(call: Call<ValidateDetailsRes>, t: Throwable) {
                Log.d("MyTag", "ValidateDetailsRes onFailure:"+t.message)
            }
        })


    }

    private fun showImageSourceDialog() {
//        val options = arrayOf("Choose from Gallery", "Camera", "Cancel")

        val builder = AlertDialog.Builder(requireContext())

        R.layout.layout_custom_document_source_dialog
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

    private fun openCamera() {
        if (hasCameraPermission()) {

            val tmpFile = File.createTempFile("tmp_image_file_${System.currentTimeMillis()}", ".jpg", requireActivity().cacheDir).apply {
                createNewFile()
                deleteOnExit()
            }
            imageUri = FileProvider.getUriForFile(requireActivity(), "com.yallasevapartner.provider", tmpFile)
            getImage.launch(imageUri)

        } else {
            requestCameraPermission()
        }
    }

    private var imageUri : Uri? = null
    private val getImage = registerForActivityResult(ActivityResultContracts.TakePicture()) {
        it?.let {
            if(it){
                imageUri?.let {
                    binding.pbLoaderPic.visibility=View.VISIBLE
                    isProfilePicUploaded=false
                    val r = requireContext().convertContentFilePath_To_FilePath(it)
                    val filee = File(r?.path)


                    CoroutineScope(Dispatchers.Main).launch {
                        val defUrl = async { AmazonS3Uploader.uploadFile(filee,1,requireContext()) }
                        defUrl.join()
                        val url = defUrl.await()
                        uploadedPicUrl=url.toString()

                        Glide.with(requireContext())
                            .load(imageUri)
                            .placeholder(R.drawable.loading_gif)
                            .error(R.drawable.img_gray).into(binding.ivProfilePic)

                        binding.pbLoaderPic.visibility=View.GONE
                        isProfilePicUploaded=true
                    }
                }
            }
        }
    }

    private fun openGallery() {
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(galleryIntent, GALLERY_PERMISSION_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {

                GALLERY_PERMISSION_REQUEST -> {
                    binding.pbLoaderPic.visibility=View.VISIBLE
                    isProfilePicUploaded=false
                    data?.data?.let {
                        val file = requireContext().convertContentFilePath_To_FilePath(it)
                        val nFile = file?.path.let { File(it) }

                        CoroutineScope(Dispatchers.Main).launch {
                            val url =  AmazonS3Uploader.uploadFile(nFile,1,requireContext())
                            uploadedPicUrl=url.toString()
                            binding.pbLoaderPic.visibility=View.GONE
                            isProfilePicUploaded=true
                            Log.d("GChoseProfilePicUrl", "GChoseProfilePicUrl: $url")
                        }
                    }
                    val selectedImageUri = data?.data
                    if (selectedImageUri != null) {
                        val selectedBitmap: Bitmap =
                            MediaStore.Images.Media.getBitmap(requireContext().contentResolver, selectedImageUri)
                        binding.ivProfilePic.setImageBitmap(selectedBitmap)
                    } else {
                        Log.e("PersonalInfoFragment", "Selected image URI is null")
                    }

                }

            }
        }
    }



    private fun selectedGenderIs(checkBox: CheckBox) {

        binding.cbGenderMale.isChecked=false
        binding.cbGenderFemale.isChecked=false
        binding.cbGenderOther.isChecked=false

        checkBox.isChecked=true

    }

    fun convertDateFormat(inputDate: String): String {
        val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.getDefault())

        val date = inputFormat.parse(inputDate)
        return outputFormat.format(date)
    }

    private fun sendDataToSecondPage() {
        val bundle = Bundle().apply {
            putString("profile_pic_url", uploadedPicUrl.toString())
            putString("first_name", binding.etFirstName.text.toString().trim())
            putString("last_name", binding.etLastName.text.toString().trim())
            putString("country_code", ""+binding.tvCountryCode.selectedCountryCode.toString().trim())
            putString("phone_number", binding.etPhoneNumber.text.toString().trim())
            putString("email_id", binding.etEmail.text.toString().trim())
            putString("gender", gender)
            putString("dob", convertDateFormat(binding.etDOB.text.toString().trim()))

        }



        Handler().postDelayed({
            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnNext.text="Next"

            val fragment = SetProfileSecondFragment()
            fragment.arguments = bundle
            val fragmentTransaction = requireActivity().supportFragmentManager.beginTransaction()
            fragmentTransaction.replace(R.id.flFragmentContainer, fragment,"TagSetProfileSecondFragment")
            fragmentTransaction.addToBackStack(null)
            fragmentTransaction.commit()

        },1000)

    }

    private fun isValidPhoneNumber(phoneNumber: String): Boolean {
        val phoneNumberUtil = PhoneNumberUtil.getInstance()
        try {
            val parsedNumber = phoneNumberUtil.parse(phoneNumber, null)
            return phoneNumberUtil.isValidNumber(parsedNumber)
        } catch (e: NumberParseException) {
            return false
        }
    }
}