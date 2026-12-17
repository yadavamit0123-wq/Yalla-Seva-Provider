package com.yallasevapartner.ui.fragments

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.ActivityNotFoundException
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
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.example.livedoctorapp_aadityaappsinvo.utils.convertContentFilePath_To_FilePath
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.yallasevapartner.R
import com.yallasevapartner.databinding.FragmentEditProfileFirstBinding
import com.yallasevapartner.databinding.LayoutChangeEmailDialogBinding
import com.yallasevapartner.databinding.LayoutChangePhoneDialogBinding
import com.yallasevapartner.databinding.LayoutCustomDocumentSourceDialogBinding
import com.yallasevapartner.models_api.auth.change.email.req.ChangeEmailReq
import com.yallasevapartner.models_api.auth.change.phone.req.ChangePhoneReq
import com.yallasevapartner.models_api.auth.change.verify_email.req.VerifyEmailReq
import com.yallasevapartner.models_api.auth.change.verify_phone.req.VerifyPhoneReq
import com.yallasevapartner.ui.activities.BaseFragment
import com.yallasevapartner.ui.activities.EditProfileActivity
import com.yallasevapartner.utils.AmazonS3Uploader
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.EditProfileViewModel
import com.yallasevapartner.view_models.api_helpers.LoginApiHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class EditProfileFirstFragment :BaseFragment() {

    lateinit var binding: FragmentEditProfileFirstBinding
//    lateinit var profileViewModel: ProfileViewModel
    lateinit var editProfileViewModel: EditProfileViewModel
    lateinit var sharedPreferencesHelper:SharedPreferencesHelper

    lateinit var editProfileActivity:EditProfileActivity

    private var selectedFromDate: Calendar = Calendar.getInstance()

    lateinit var token:String
    var lat=0.0
    var long=0.0

    var isProfilePicUploaded=false
    var uploadedPicUrl=""
    var gender="male"

    val PIC_CROP = 1
    private val CAMERA_PERMISSION_REQUEST = 100
    private val GALLERY_PERMISSION_REQUEST = 101
    private val GALLERY_PERMISSION_REQUEST_CROPPED = 112



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding=FragmentEditProfileFirstBinding.inflate(layoutInflater)



        editProfileActivity=activity as EditProfileActivity
        editProfileActivity.setPageNumber(1)

        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(requireContext())
        editProfileViewModel= ViewModelProvider(this).get(EditProfileViewModel::class.java)
//        profileViewModel= ViewModelProvider(this).get(ProfileViewModel::class.java)

        token=sharedPreferencesHelper.getString("KeyToken","")
        lat=sharedPreferencesHelper.getString("KeyCurrentLat","0.0").toDouble()
        long=sharedPreferencesHelper.getString("KeyCurrentLong","0.0").toDouble()



        binding.tvCountryCode.registerCarrierNumberEditText(binding.etPhoneNumber)

        binding.etPhoneNumber.setOnFocusChangeListener { view, hasFocus ->
            if(hasFocus){
                binding.llPhoneNumber.setBackgroundResource(R.drawable.et_focused_bg)
            }
            else{
                binding.llPhoneNumber.setBackgroundResource(R.drawable.et_unfocused_bg)
            }
        }


        val genderMaleSelector=genderDrawable(
            ContextCompat.getDrawable(requireContext(), R.drawable.set_profile_male_selected)!!
            , ContextCompat.getDrawable(requireContext(), R.drawable.set_profile_male_unselected)!!)

        val genderFemaleSelector=genderDrawable(
            ContextCompat.getDrawable(requireContext(), R.drawable.set_profile_female_selected)!!
            , ContextCompat.getDrawable(requireContext(), R.drawable.set_profile_female_unselected)!!)

        val genderOtherSelector=genderDrawable(
            ContextCompat.getDrawable(requireContext(), R.drawable.set_profile_other_selected)!!
            , ContextCompat.getDrawable(requireContext(), R.drawable.set_profile_other_unselected)!!)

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

        binding.tvChangePhone.apply {
            background=createRippleRadiusDrawable(requireContext(),this,
                null,10)
            setOnClickListener {
                showChangePhoneDialog(binding.etPhoneNumber.text.toString())
            }
        }
        binding.tvChangeEmail.apply {
            background=createRippleRadiusDrawable(requireContext(),this,
                null,10)
            setOnClickListener {
                showChangeEmailDialog(binding.etEmail.text.toString())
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

        if (!NetworkUtils.isInternetAvailable(requireContext())) {
            NetworkUtils.askToEnableInternet(requireContext())
        } else {
            // Internet connection is available, proceed with your logic

            profileApiCall()
        }

        return binding.root
    }


    private fun showChangeEmailDialog(emailId: String) {
        val builder = AlertDialog.Builder(context)
        //builder.setTitle("Alert!")

        R.layout.layout_change_email_dialog
        val dialogBinding= LayoutChangeEmailDialogBinding
            .inflate(layoutInflater)
        builder.setView(dialogBinding.root)

        dialogBinding.etEmailId.setText(""+emailId)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        dialogBinding.apply {
            setTextChangeListener(etEmailId,etOtp)
        }

        dialogBinding.tvVerifyBtn.setOnClickListener {
            if (dialogBinding.etEmailId.text.toString().isEmpty())
            {
                Toast.makeText(requireContext(), "Email is required!", Toast.LENGTH_SHORT).show()
                dialogBinding.etEmailId.isSelected=true
            }
            else if (dialogBinding.etEmailId.text.toString().isNotEmpty()
                && !Patterns.EMAIL_ADDRESS.matcher(dialogBinding.etEmailId.text.toString().trim()).matches())
            {
                Toast.makeText(requireContext(), "Email is invalid!", Toast.LENGTH_SHORT).show()
                dialogBinding.etEmailId.isSelected=true
            }
            else{
                dialogBinding.etEmailId.isClickable=false
                dialogBinding.etEmailId.isFocusable=false
                dialogBinding.etEmailId.isCursorVisible=false
                changeEmailApiCall(dialogBinding.etEmailId.text.toString(),dialogBinding,dialog)
                //dialog.dismiss()
            }

        }
        dialogBinding.tvNegativeBtn.setOnClickListener {
            dialog.dismiss()
        }


    }

    private fun changeEmailApiCall(
        email:String,
        dialogBinding: LayoutChangeEmailDialogBinding,
        dialog: AlertDialog
    ) {

        editProfileViewModel.changeEmailLiveData.observe(viewLifecycleOwner, Observer { changeEmailRes->
            Log.d("MyTAG", "changeEmailApiCall: ${changeEmailRes?.message}")
            dialogBinding.llOtp.visibility=View.VISIBLE
            dialogBinding.tvVerifyBtn.apply {
                setText("Verify")
                setOnClickListener {
                    if(dialogBinding.etOtp.text.toString().length<6)
                    {
                        Toast.makeText(
                            requireContext(),
                            "Enter 6 digit OTP",
                            Toast.LENGTH_SHORT
                        ).show()
                        dialogBinding.etOtp.isSelected=true
                    }
                    else{
                        verifyEmailApiCall(email,changeEmailRes?.data?.otp_token,dialogBinding,dialog)
                    }
                }
            }


            Toast.makeText(requireContext(), "New OTP sent on given email.", Toast.LENGTH_SHORT).show()

        })

        editProfileViewModel.errorChangeEmailLiveData.observe(viewLifecycleOwner,Observer{ errorMessage->
            Log.d("MyTAG", "changeEmailApiCallError: $errorMessage")

            dialogBinding.etEmailId.isClickable=true
            dialogBinding.etEmailId.isFocusable=true
            dialogBinding.etEmailId.isCursorVisible=true
            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()

        })

        Log.d("MyTAG", "$email")

        val changeEmailReq= ChangeEmailReq(email)

        editProfileViewModel.changeEmailData(""+token,changeEmailReq)


    }

    private fun verifyEmailApiCall(
        email: String,
        otpToken: String?,
        dialogBinding: LayoutChangeEmailDialogBinding,
        dialog: AlertDialog
    ) {

        editProfileViewModel.verifyEmailLiveData.observe(viewLifecycleOwner, Observer { verifyEmailRes->
            Log.d("MyTAG", "verifyEmailApiCall: ${verifyEmailRes?.message}")

            binding.etEmail.setText(""+email)
            dialog.dismiss()
            Toast.makeText(requireContext(), "Email changed successfully.", Toast.LENGTH_SHORT).show()

        })

        editProfileViewModel.errorVerifyEmailLiveData.observe(viewLifecycleOwner,Observer{ errorMessage->
            Log.d("MyTAG", "verifyEmailApiCall: $errorMessage")

            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()

        })

        Log.d("MyTAG", "$email")

        val verifyEmailReq= VerifyEmailReq(email,""+dialogBinding.etOtp.text)

        editProfileViewModel.verifyEmailData(""+otpToken,verifyEmailReq)


    }


    private fun showChangePhoneDialog(phoneNumber:String) {
        val builder = AlertDialog.Builder(context)
        //builder.setTitle("Alert!")

        R.layout.layout_change_phone_dialog
        val dialogBinding= LayoutChangePhoneDialogBinding
            .inflate(layoutInflater)
        builder.setView(dialogBinding.root)

        dialogBinding.etMobile.setText(""+phoneNumber)
        //alertDialogBinding.tvPositiveBtn.setTextColor(Color.RED)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        dialogBinding.apply {
            setTextChangeListener(etMobile,etOtp)
        }

        dialogBinding.tvVerifyBtn.setOnClickListener {
            if (dialogBinding.etMobile.text.toString().isEmpty())
            {
                Toast.makeText(requireContext(), "Phone number is required!", Toast.LENGTH_SHORT).show()
                dialogBinding.etMobile.isSelected=true
            }
            else if(dialogBinding.etMobile.text.toString().trim().length<10){
                Toast.makeText(requireContext(), "Invalid phone number!", Toast.LENGTH_SHORT).show()
                dialogBinding.etMobile.isSelected=true
            }
            else{
                dialogBinding.etMobile.isClickable=false
                dialogBinding.etMobile.isFocusable=false
                dialogBinding.etMobile.isCursorVisible=false
                changePhoneApiCall("91",dialogBinding.etMobile.text.toString(),dialogBinding,dialog)
                //dialog.dismiss()
            }

        }
        dialogBinding.tvNegativeBtn.setOnClickListener {
            dialog.dismiss()
        }


    }


    private fun changePhoneApiCall(
        countryCode: String,
        mobile: String,
        dialogBinding: LayoutChangePhoneDialogBinding,
        dialog: AlertDialog
    ) {

        editProfileViewModel.changePhoneLiveData.observe(viewLifecycleOwner, Observer { changePhoneRes->

            Log.d("MyTAG", "changePhoneApiCall: ${changePhoneRes?.message}")
            dialogBinding.llOtp.visibility=View.VISIBLE
            dialogBinding.tvVerifyBtn.apply {
                setText("Verify")
                setOnClickListener {
                    if(dialogBinding.etOtp.text.toString().length<6)
                    {
                        Toast.makeText(
                            requireContext(),
                            "Enter 6 digit OTP",
                            Toast.LENGTH_SHORT
                        ).show()
                        dialogBinding.etOtp.isSelected=true
                    }
                    else{
                        verifyPhoneApiCall(countryCode,mobile,changePhoneRes?.data?.otp_token,dialogBinding,dialog)
                    }
                }
            }


            Toast.makeText(requireContext(), "New OTP sent on given mobile.", Toast.LENGTH_SHORT).show()

        })

        editProfileViewModel.errorChangePhoneLiveData.observe(viewLifecycleOwner,Observer{ errorMessage->
            Log.d("MyTAG", "changePhoneApiCallError: $errorMessage")


            dialogBinding.etMobile.isClickable=true
            dialogBinding.etMobile.isFocusable=true
            dialogBinding.etMobile.isCursorVisible=true
            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()

        })

        Log.d("MyTAG", "$countryCode $mobile")

        val changePhoneReq= ChangePhoneReq(countryCode,mobile)

        editProfileViewModel.changePhoneData(""+token,changePhoneReq)


    }

    private fun verifyPhoneApiCall(
        countryCode: String,
        mobile: String,
        otpToken: String?,
        dialogBinding: LayoutChangePhoneDialogBinding,
        dialog: AlertDialog
    ) {

        editProfileViewModel.verifyPhoneLiveData.observe(viewLifecycleOwner, Observer { verifyPhoneRes->
            Log.d("MyTAG", "verifyPhoneApiCall: ${verifyPhoneRes?.message}")

            binding.etPhoneNumber.setText(""+mobile)
            dialog.dismiss()
            Toast.makeText(requireContext(), "Phone number changed successfully.", Toast.LENGTH_SHORT).show()

        })

        editProfileViewModel.errorVerifyPhoneLiveData.observe(viewLifecycleOwner,Observer{ errorMessage->
            Log.d("MyTAG", "verifyPhoneApiCall: $errorMessage")

            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()

        })

        Log.d("MyTAG", "$countryCode $mobile")

        val verifyPhoneReq= VerifyPhoneReq(countryCode,mobile,""+dialogBinding.etOtp.text)

        editProfileViewModel.verifyPhoneData(""+otpToken,verifyPhoneReq)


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
        docSourceBinding.tvGalleryCrop.apply {
            visibility=View.VISIBLE
            docSourceBinding.vDividerCrop.visibility=View.VISIBLE
            setOnClickListener {
                openGalleryCrop()
                dialog.dismiss()
            }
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
                            .error(R.drawable.img_gray)
                            .into(binding.ivProfilePic)

                        binding.pbLoaderPic.visibility=View.GONE
                        isProfilePicUploaded=true
                    }
                }
            }
        }
    }


    private fun openGalleryCrop() {

        Log.d("TAG5353", "editProfileApiCall1: $uploadedPicUrl")
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(galleryIntent, GALLERY_PERMISSION_REQUEST_CROPPED)
    }
    private fun openGallery() {
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(galleryIntent, GALLERY_PERMISSION_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                PIC_CROP -> {
                    Log.d("TAG5353", "editProfileApiCall5: $uploadedPicUrl")
                    if (data != null) {
                        // Get the cropped bitmap
                        val extras = data.extras
                        val croppedBitmap = extras?.getParcelable<Bitmap>("data")

                        // Convert the cropped bitmap to a file
                        val croppedFile = bitmapToFile(croppedBitmap)

                        // Upload the cropped image to Amazon S3
                        if (croppedFile != null) {
                            binding.pbLoaderPic.visibility = View.VISIBLE
                            CoroutineScope(Dispatchers.Main).launch {
                                val url = AmazonS3Uploader.uploadFile(croppedFile, 1,requireContext())

                                // Load the cropped image into ivProfilePic
                                Glide.with(requireContext())
                                    .load(url.toString())
                                    .placeholder(R.drawable.loading_gif)
                                    .into(binding.ivProfilePic)

                                // Hide progress bar and update uploadedPicUrl
                                binding.pbLoaderPic.visibility = View.GONE
                                uploadedPicUrl = url.toString()
                                Log.d("GChoseProfilePicUrl", "GChoseProfilePicUrl: $url")

                                Log.d("TAG5353", "editProfileApiCall6: $uploadedPicUrl")
                            }
                        } else {
                            Log.e("EditProfileActivity", "Failed to convert cropped bitmap to file")
                        }

                    }
                }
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
                GALLERY_PERMISSION_REQUEST_CROPPED -> {

                    Log.d("TAG5353", "editProfileApiCall2: $uploadedPicUrl")
                    binding.pbLoaderPic.visibility=View.VISIBLE
                    val selectedImageUri = data?.data
                    selectedImageUri?.let {
                        performCrop(it)
                    }

                    Log.d("TAG5353", "editProfileApiCall3: $uploadedPicUrl")
                }

            }
        }
    }


    private fun performCrop(picUri: Uri) {
        try {
            val cropIntent = Intent("com.android.camera.action.CROP")
            // indicate image type and Uri
            val currentTimestamp = System.currentTimeMillis()
            val timestampString = currentTimestamp.toString()
            cropIntent.setDataAndType(picUri, "image/*")
            // set crop properties here
            cropIntent.putExtra("crop", true)
            // indicate aspect of desired crop
            cropIntent.putExtra("aspectX", 1)
            cropIntent.putExtra("aspectY", 1)
            // indicate output X and Y
            cropIntent.putExtra("outputX", 128)
            cropIntent.putExtra("outputY", 128)
            // retrieve data on return
            cropIntent.putExtra("return-data", true)
            // start the activity - we handle returning in onActivityResult
            startActivityForResult(cropIntent, PIC_CROP)
        } // respond to users whose devices do not support the crop action
        catch (anfe: ActivityNotFoundException) {
            // display an error message
            val errorMessage = "Whoops - your device doesn't support the crop action!"
            val toast = Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT)
            toast.show()
        }
    }

    private fun bitmapToFile(bitmap: Bitmap?): File? {
        bitmap?.let {
            val filesDir = requireActivity().applicationContext.filesDir
            val currentTimestamp = System.currentTimeMillis()
            val timestampString = currentTimestamp.toString()
            val imageFile = File(filesDir, "{$timestampString}_cropped_image.jpg")

            try {
                val outputStream = FileOutputStream(imageFile)
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                outputStream.flush()
                outputStream.close()
                return imageFile
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
        return null
    }

    private fun profileApiCall() {

        editProfileActivity.binding.clLoader.visibility=View.VISIBLE
        editProfileActivity.binding.lpbLoader.visibility=View.VISIBLE

        LoginApiHelper.profileApiCall(requireContext(),""+token){ profileRes->
            if(isAdded && context!=null && profileRes!=null){
                val profileData=profileRes.data
                Log.d("MyTAG", "Edit profileApiCall: ${profileRes?.message}")
                binding.apply {

                    uploadedPicUrl=profileData.userImg
                    isProfilePicUploaded=true
                    Glide.with(requireContext())
                        .load(uploadedPicUrl)
                        .placeholder(R.drawable.loading_gif)
                        .error(if (profileData.gender == "female") R.drawable.img_gray_female else R.drawable.img_gray_male)
                        .into(binding.ivProfilePic)


                    tvCountryCode.setCountryForPhoneCode(profileData.countryCode.toString().trim().toInt())

                    etPhoneNumber.setText(profileData.mobile.toString().trim())

                    etFirstName.setText(profileData.first_name.toString().trim())
                    etLastName.setText(profileData.last_name.toString().trim())
                    etEmail.setText(profileData.email.toString().trim())

                    val dobStringUtc=profileData.dob.toString().trim()
                    Log.d("TAG838839393","dobStringUtc $dobStringUtc")
                    val dobSimple=reverseDateFormat(dobStringUtc)



                    Log.d("TAG838839393","dobSimple $dobSimple")
                    etDOB.setText(dobSimple)
                    selectedFromDate = parseDateString(dobSimple)
                    Log.d("TAG838839393","selectedFromDate $selectedFromDate")

                    gender=profileData.gender.trim()
                    when(gender){
                        "female"->{selectedGenderIs(binding.cbGenderFemale)}
                        "other"->{selectedGenderIs(binding.cbGenderOther)}
                        else->{selectedGenderIs(binding.cbGenderMale)}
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

    fun reverseDateFormat(inputDate: String): String {
        // List of possible input date formats
        val possibleFormats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", // UTC/ISO format
            "dd-MM-yyyy",                   // Format with dashes
            "dd/MM/yyyy"                    // Format with slashes
        )

        val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) // Target output format

        var parsedDate: Date? = null

        // Try to parse the input date with each format
        for (format in possibleFormats) {
            try {
                val inputFormat = SimpleDateFormat(format, Locale.getDefault())
                parsedDate = inputFormat.parse(inputDate)
                if (parsedDate != null) break // Exit loop if parsing is successful
            } catch (e: ParseException) {
                // Continue to the next format if parsing fails
            }
        }

        // If the date was successfully parsed, format it into the target format
        return if (parsedDate != null) {
            outputFormat.format(parsedDate)
        } else {
            inputDate // Return the original input if parsing failed for all formats
        }
    }


    private fun parseDateString(dateString: String): Calendar {
        val calendar = Calendar.getInstance()

        // Define the format of the received date string
        val dateFormat = if (dateString.contains("/")) {
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        } else {
            SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        }

        try {
            val date = dateFormat.parse(dateString)
            calendar.time = date
        } catch (e: ParseException) {
            e.printStackTrace()
        }

        return calendar
    }

    private fun selectedGenderIs(checkBox: CheckBox) {
        binding.cbGenderMale.isChecked=false
        binding.cbGenderFemale.isChecked=false
        binding.cbGenderOther.isChecked=false

        checkBox.isChecked=true

    }
//    fun convertDateFormat(inputDate: String): String {
//        val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
//        val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.getDefault())
//
//        val date = inputFormat.parse(inputDate)
//        Log.d("TAG838839393","date UTC $date")
//        return outputFormat.format(date)
//    }
    fun convertDateFormat(inputDate: String): String {
        val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        // Set the output format to include UTC timezone
        val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC") // Set to UTC
        }

        val date = inputFormat.parse(inputDate)
        Log.d("TAG838839393", "date UTC $date")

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

            val fragment = EditProfileSecondFragment()
            fragment.arguments = bundle
            val fragmentTransaction = requireActivity().supportFragmentManager.beginTransaction()
            fragmentTransaction.replace(R.id.flFragmentContainer, fragment,"TagEditProfileSecondFragment")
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