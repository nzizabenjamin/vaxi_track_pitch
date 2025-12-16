package com.finalprojectgroupae.immunization.data.api;

import com.finalprojectgroupae.immunization.data.api.model.FhirAppointment;
import com.finalprojectgroupae.immunization.data.api.model.FhirBundle;
import com.finalprojectgroupae.immunization.data.api.model.FhirCommunication;
import com.finalprojectgroupae.immunization.data.api.model.FhirImmunization;
import com.finalprojectgroupae.immunization.data.api.model.FhirPatient;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface FhirApiService {
    // Patient operations
    @POST("Patient")
    Call<FhirPatient> createPatient(@Body FhirPatient patient);

    @GET("Patient/{id}")
    Call<FhirPatient> getPatient(@Path("id") String id);

    @PUT("Patient/{id}")
    Call<FhirPatient> updatePatient(@Path("id") String id, @Body FhirPatient patient);

    @GET("Patient")
    Call<FhirBundle> searchPatients(@Query("name") String name, @Query("identifier") String identifier);

    // Immunization operations
    @POST("Immunization")
    Call<FhirImmunization> createImmunization(@Body FhirImmunization immunization);

    @GET("Immunization/{id}")
    Call<FhirImmunization> getImmunization(@Path("id") String id);

    @GET("Immunization")
    Call<FhirBundle> searchImmunizations(@Query("patient") String patientId);

    // Appointment operations
    @POST("Appointment")
    Call<FhirAppointment> createAppointment(@Body FhirAppointment appointment);

    @GET("Appointment/{id}")
    Call<FhirAppointment> getAppointment(@Path("id") String id);

    @PUT("Appointment/{id}")
    Call<FhirAppointment> updateAppointment(@Path("id") String id, @Body FhirAppointment appointment);

    @GET("Appointment")
    Call<FhirBundle> searchAppointments(@Query("patient") String patientId, @Query("date") String date);

    // Communication operations
    @POST("Communication")
    Call<FhirCommunication> createCommunication(@Body FhirCommunication communication);

    @GET("Communication/{id}")
    Call<FhirCommunication> getCommunication(@Path("id") String id);

    @GET("Communication")
    Call<FhirBundle> searchCommunications(@Query("subject") String subjectId, @Query("status") String status);

    // Bundle operations (for batch/transaction)
    @POST("Bundle")
    Call<FhirBundle> createBundle(@Body FhirBundle bundle);
}



