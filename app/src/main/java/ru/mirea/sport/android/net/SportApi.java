package ru.mirea.sport.android.net;

import java.util.List;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.*;
import ru.mirea.sport.android.model.*;

public interface SportApi {
    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("auth/refresh")
    Call<AuthResponse> refresh(@Body RefreshRequest request);

    @GET("bookings")
    Call<PageResponse<BookingResponse>> getBookings(@Query("search") String search, @Query("page") int page);

    @GET("references")
    Call<List<FacilityResponse>> getFacilities();

    @GET("bookings/{id}")
    Call<BookingResponse> getBookingById(@Path("id") String id);

    @GET("bookings/{id}/notes")
    Call<List<NoteResponse>> getNotes(@Path("id") String bookingId);

    @POST("bookings/{id}/notes")
    Call<NoteResponse> createNote(@Path("id") String bookingId, @Body NoteRequest request);

    @DELETE("notes/{noteId}")
    Call<Void> deleteNote(@Path("noteId") String noteId);

    @DELETE("bookings/{id}")
    Call<Void> deleteBooking(@Path("id") String id);

    @POST("bookings")
    Call<BookingResponse> createBooking(@Body BookingRequest request);

    @PUT("bookings/{id}")
    Call<BookingResponse> updateBooking(@Path("id") String id, @Body BookingRequest request);

    @POST("bookings/{id}/restore")
    Call<Void> restoreBooking(@Path("id") String id);

    @GET("analytics/summary")
    Call<AnalyticsResponse> getAnalytics();

    @POST("references")
    Call<FacilityResponse> createFacility(@Body FacilityRequest request);

    @PUT("references/{id}")
    Call<FacilityResponse> updateFacility(@Path("id") String id, @Body FacilityRequest request);

    @PATCH("references/{id}/toggle")
    Call<Void> toggleFacility(@Path("id") String id);

    @GET("auth/me")
    Call<UserProfileResponse> getMe();

    @GET("admin/users")
    Call<PageResponse<UserAdminResponse>> getUsers(@Query("page") int page);

    @POST("admin/users/{id}/reset-password")
    Call<TemporaryPasswordResponse> resetPassword(@Path("id") String userId);

    @GET("admin/audit")
    Call<PageResponse<AuditEventResponse>> getAuditLog(@Query("search") String search, @Query("page") int page);

    @POST("bookings/bulk")
    Call<BulkResult> processBulk(@Body BulkRequest request);

    @Streaming
    @GET("bookings/export")
    Call<ResponseBody> exportBookings();

    @Multipart
    @POST("bookings/import/preview")
    Call<CsvPreviewResponse> previewImport(@Part MultipartBody.Part file);

    @Multipart
    @POST("bookings/import/apply")
    Call<Void> applyImport(@Part MultipartBody.Part file, @Part("mode") RequestBody mode);

    @POST("auth/change-password")
    Call<Void> changePassword(@Body ChangePasswordRequest request);
}