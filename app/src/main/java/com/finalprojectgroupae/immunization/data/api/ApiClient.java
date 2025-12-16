package com.finalprojectgroupae.immunization.data.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BASE_URL = "https://hapi.fhir.org/baseR4/"; // Default FHIR sandbox
    private static Retrofit retrofit;
    private static FhirApiService apiService;

    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .addInterceptor(chain -> {
                        // Add authentication header if needed
                        // For FHIR servers, you might need OAuth2 tokens
                        return chain.proceed(chain.request().newBuilder()
                                .header("Content-Type", "application/fhir+json")
                                .header("Accept", "application/fhir+json")
                                .build());
                    })
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static FhirApiService getApiService() {
        if (apiService == null) {
            apiService = getRetrofitInstance().create(FhirApiService.class);
        }
        return apiService;
    }

    public static void setBaseUrl(String baseUrl) {
        retrofit = null;
        apiService = null;
    }
}



