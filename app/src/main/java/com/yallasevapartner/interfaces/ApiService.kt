package com.yallasevapartner.interfaces

import com.yallaseva.models_api.bookings.create_order.req.CreateOrderReq
import com.yallaseva.models_api.bookings.create_order.res.CreateOrderRes
import com.yallasevapartner.models_api.admin_req.add_service.req.AddServiceReq
import com.yallasevapartner.models_api.admin_req.add_service.res.AddServiceRes
import com.yallasevapartner.models_api.agora.add_to_chat.req.AddToChatReq
import com.yallasevapartner.models_api.agora.add_to_chat.res.AddToChatRes
import com.yallasevapartner.models_api.agora.chat_users_list.res.ChatUsersListRes
import com.yallasevapartner.models_api.agora.gen_agora_token.req.GenAgoraTokenReq
import com.yallasevapartner.models_api.agora.gen_agora_token.res.GenAgoraTokenRes
import com.yallasevapartner.models_api.auth.change.does_exist.res.ValidateDetailsRes
import com.yallasevapartner.models_api.auth.change.email.req.ChangeEmailReq
import com.yallasevapartner.models_api.auth.change.email.res.ChangeEmailRes
import com.yallasevapartner.models_api.auth.change.phone.req.ChangePhoneReq
import com.yallasevapartner.models_api.auth.change.phone.res.ChangePhoneRes
import com.yallasevapartner.models_api.auth.change.verify_email.req.VerifyEmailReq
import com.yallasevapartner.models_api.auth.change.verify_email.res.VerifyEmailRes
import com.yallasevapartner.models_api.auth.change.verify_phone.req.VerifyPhoneReq
import com.yallasevapartner.models_api.auth.change.verify_phone.res.VerifyPhoneRes
import com.yallasevapartner.models_api.auth.credentials.res.GetCredentialsRes
import com.yallasevapartner.models_api.auth.edit_profile.req.EditProfileReq
import com.yallasevapartner.models_api.auth.edit_profile.res.EditProfileRes
import com.yallasevapartner.models_api.auth.help_support.req.HelpSupportReq
import com.yallasevapartner.models_api.auth.help_support.res.HelpSupportRes
import com.yallasevapartner.models_api.auth.login.req.LoginReq
import com.yallasevapartner.models_api.auth.login.res.LoginRes
import com.yallasevapartner.models_api.auth.logout.res.LogoutRes
import com.yallasevapartner.models_api.auth.my_earning.res.MyEarningRes
import com.yallasevapartner.models_api.auth.pincode.res.PincodeAddressRes
import com.yallasevapartner.models_api.auth.profile.res.ProfileRes
import com.yallasevapartner.models_api.auth.set_profile.req.SetProfileReq
import com.yallasevapartner.models_api.auth.set_profile.res.SetProfileRes
import com.yallasevapartner.models_api.auth.update_device_token.req.UpdateDeviceTokenReq
import com.yallasevapartner.models_api.auth.update_device_token.res.UpdateDeviceTokenRes
import com.yallasevapartner.models_api.auth.update_visibility.res.UpdateVisibilityRes
import com.yallasevapartner.models_api.auth.verify_otp.res.OtpRes
import com.yallasevapartner.models_api.bookings.all_bookings.res.AllBookingRes
import com.yallasevapartner.models_api.leads.LeadAcceptReq
import com.yallasevapartner.models_api.leads.LeadActionRes
import com.yallasevapartner.models_api.leads.LeadStatusReq
import com.yallasevapartner.models_api.wallet.RechargeConfirmReq
import com.yallasevapartner.models_api.wallet.RechargeOrderReq
import com.yallasevapartner.models_api.wallet.RechargeOrderRes
import com.yallasevapartner.models_api.wallet.WalletRes
import com.yallasevapartner.models_api.bookings.booking_detail.res.BookingDetailRes
import com.yallasevapartner.models_api.bookings.change_status.req.ChangeBookingStatusReq
import com.yallasevapartner.models_api.bookings.change_status.res.ChangeBookingStatusRes
import com.yallasevapartner.models_api.bookings.verify_pin.res.VerifyPinRes
import com.yallasevapartner.models_api.listing.all_category.res.AllCategoryRes
import com.yallasevapartner.models_api.listing.all_notification.res.AllNotificationRes
import com.yallasevapartner.models_api.listing.cms.res.CmsRes
import com.yallasevapartner.models_api.listing.home_page.res.HomeItemRes
import com.yallasevapartner.models_api.listing.read_notification.res.ReadNotificationRes
import com.yallasevapartner.models_api.send_notification.req.SendNotificationReq
import com.yallasevapartner.models_api.send_notification.res.SendNotificationRes
import com.yallasevapartner.models_api.subscription.buy.req.SubscriptionBuyReq
import com.yallasevapartner.models_api.subscription.buy.res.SubscriptionBuyRes
import com.yallasevapartner.models_api.subscription.my_subscription.details.res.MySubscriptionDetailsRes
import com.yallasevapartner.models_api.subscription.offers.res.SubscriptionOffersRes
import com.yallasevapartner.models_api.subscription.offers_details.res.SubscriptionOfferDetailsRes
import com.yallasevapartner.utils.MyConstants
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ApiService {
    @GET("user/getCms")
    fun getCmsApi(@Query("search") search:String): Call<CmsRes>

    @POST("user/login")
    fun postLoginApi(@Body loginReq:LoginReq): Call<LoginRes>

    @GET("user/verifyOtp")
    fun getVerifyOtpApi(
        @Header("token") authorization :String,
        @Query("countryCode") countryCode: String,
        @Query("otp") otp: String,
        @Query("mobile") mobile: String,
        @Query("userType") userType: Int
    ): Call<OtpRes>

    @POST("service_provider/set_provider_profile")
    fun postSetProfileApi(
        @Header("token") token:String ,
        @Body setProfileReq: SetProfileReq
    ): Call<SetProfileRes>

    @GET("service_provider/getProfile")
    fun getProfileApi(
        @Header("token") token:String,
        @Query("type") type:Int=0): Call<ProfileRes>
    @GET("service_provider/getCredential")
    fun getCredentialsApi(@Header("token") token:String): Call<GetCredentialsRes>
    @PUT("service_provider/logout")
    fun putLogoutApi(@Header("token") token:String): Call<LogoutRes>

    @POST("service_provider/edit_profile")
    fun postEditProfileApi(
        @Header("token") token:String ,
        @Body editProfileReq: EditProfileReq
    ): Call<EditProfileRes>

    @GET("service_provider/getAllBookings")
    fun getAllBookingsApi(
        @Header("token") token:String,
        @Query("page") page:String,
        @Query("limit") limit:String,
        @Query("status") status:String,
        @Query("lead") lead:String
    ): Call<AllBookingRes>

    @GET("service_provider/getBookingDetail")
    fun getBookingDetailApi(
        @Header("token") token:String,
        @Query("id") id:String
    ): Call<BookingDetailRes>

    @GET("service_provider/verifyPin")
    fun getVerifyPinApi(
        @Header("token") token:String,
        @Query("id") id :String,
        @Query("pin") pin :String,
        @Query("status") status :String): Call<VerifyPinRes>
    @GET("user/getCategoryList")
    fun getAllCategoryApi(
        @Query("page") page:String,
        @Query("limit") limit:String,
        @Query("search") search: String,
        @Query("status") status: Boolean): Call<AllCategoryRes>
    @GET("user/getAllNotification")
    fun getAllNotificationApi(
        @Header("token") token:String,
        @Query("page") page:String,
        @Query("limit") limit:String): Call<AllNotificationRes>
    @GET("user/read_notification")
    fun getReadNotificationApi(
        @Header("token") token:String,
        @Query("id") id:String): Call<ReadNotificationRes>


    @POST("user/updateDeviceToken")
    fun postUpdateDeviceTokenApi(
        @Header("token") token: String,
        @Body updateDeviceTokenReq: UpdateDeviceTokenReq
    ): Call<UpdateDeviceTokenRes>

    @POST("user/help_support")
    fun postHelpSupportApi(
        @Header("token") token: String,
        @Body helpSupportReq: HelpSupportReq
    ): Call<HelpSupportRes>
    @GET("service_provider/updateVisiblity")
    fun getUpdateVisibilityApi(
        @Header("token") token: String,
        @Query("status") status: Int
    ): Call<UpdateVisibilityRes>
    @GET("service_provider/myEarnDetail")
    fun getMyEarningApi(
        @Header("token") token: String,
        @Query("type") type: Int
    ): Call<MyEarningRes>
    @POST("user/send_otp_for_change_detail")
    fun postChangePhoneApi(
        @Header("token") token: String,
        @Body changePhoneReq: ChangePhoneReq
    ): Call<ChangePhoneRes>

    @POST("user/verify_otp_for_change_detail")
    fun postVerifyPhoneApi(
        @Header("token") otpToken: String,
        @Body verifyPhoneReq: VerifyPhoneReq
    ): Call<VerifyPhoneRes>


    @POST("user/send_otp_for_change_detail")
    fun postChangeEmailApi(
        @Header("token") token: String,
        @Body changeEmailReq: ChangeEmailReq
    ): Call<ChangeEmailRes>

    @POST("user/verify_otp_for_change_detail")
    fun postVerifyEmailApi(
        @Header("token") otpToken: String,
        @Body verifyEmailReq: VerifyEmailReq
    ): Call<VerifyEmailRes>
    @GET("user/validateDetails")
    fun getValidateDetailsApi(
        @Header("token") token: String,
        @Query("email") email: String,
        @Query("countryCode") countryCode: String,
        @Query("mobile") mobile: String,
    ): Call<ValidateDetailsRes>
    @PUT("service_provider/changeStatusBooking")
    fun putChangeBookingStatusApi(
        @Header("token") token: String,
        @Body changeBookingStatusReq: ChangeBookingStatusReq
    ): Call<ChangeBookingStatusRes>
    @POST("service_provider/addOtherService")
    fun postAddServiceApi(
        @Body addServiceReq: AddServiceReq): Call<AddServiceRes>

    @POST("user/generate-agora-token")
    fun postGenAgoraTokenApi(
        @Header("token") token: String,
        @Body genAgoraTokenReq: GenAgoraTokenReq
    ): Call<GenAgoraTokenRes>
    @POST("user/add-to-chat")
    fun postAddToChatApi(
        @Header("token") token: String,
        @Body addToChatReq: AddToChatReq
    ): Call<AddToChatRes>
    @POST("user/send_notification_by_user")
    fun postSendNotificationApi(
        @Header("token") token: String,
        @Body sendNotificationReq: SendNotificationReq
    ): Call<SendNotificationRes>


    @GET("user/getAllChatList")
    fun getChatUsersListApi(
        @Header("token") token: String,
        @Query("page") page:String,
        @Query("limit") limit:String,
        @Query("search") search:String
    ): Call<ChatUsersListRes>

    @GET("user/homepage")
    fun getHomeItemApi
                (@Query("search") search:String,
                 @Query("userType") userType:Int=2
    ): Call<HomeItemRes>


//    Subscription Module

    @GET("service_provider/getSubscriptionList")
    fun getSubscriptionOffersApi(
        @Header("token") token: String,
        @Query("page") page:String,
        @Query("limit") limit:String,
        @Query("status") status: Boolean): Call<SubscriptionOffersRes>

    @GET("service_provider/getSubscriptionList")
    fun getSubscriptionOfferDetailsApi(
        @Header("token") token: String,
        @Query("id") id:String): Call<SubscriptionOfferDetailsRes>

    @GET("service_provider/MySubscriptionDetail")
    fun getMySubscriptionDetailsApi(
        @Header("token") token: String): Call<MySubscriptionDetailsRes>

    @POST("service_provider/buySubscription")
    fun postSubscriptionBuyApi(
        @Header("token") token: String,
        @Body subscriptionBuyReq: SubscriptionBuyReq
    ): Call<SubscriptionBuyRes>


    @POST("v1/orders")
    fun createOrderApi(
        @Body createOrderRequest: CreateOrderReq
    ): Call<CreateOrderRes>

    @GET("service_provider/wallet")
    fun getProviderWalletApi(@Header("token") token: String): Call<WalletRes>

    @POST("service_provider/wallet/recharge-order")
    fun postProviderRechargeOrderApi(@Header("token") token: String, @Body body: RechargeOrderReq): Call<RechargeOrderRes>

    @POST("service_provider/wallet/recharge-confirm")
    fun postProviderRechargeConfirmApi(@Header("token") token: String, @Body body: RechargeConfirmReq): Call<WalletRes>

    @POST("service_provider/acceptLead")
    fun postAcceptLeadApi(@Header("token") token: String, @Body body: LeadAcceptReq): Call<LeadActionRes>

    @POST("service_provider/leadStatus")
    fun postLeadStatusApi(@Header("token") token: String, @Body body: LeadStatusReq): Call<LeadActionRes>

    @GET("search")
    fun getPincodeAddressApi(
        @Query("apikey") apikey: String = MyConstants.PINCODE_API_KEY,
        @Query("zip_code") zipCode: String,
        @Query("country_code") countryCode: String = "IN"
    ): Call<PincodeAddressRes>



}