package ru.mirea.sport.android.net;

import android.content.Context;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import ru.mirea.sport.android.BuildConfig;
import ru.mirea.sport.android.security.TokenManager;

public class ApiClient {
    private static Retrofit retrofit = null;
    public static SportApi api = null;

    public static void init(Context context) {
        TokenManager tokenManager = TokenManager.getInstance(context);

        OkHttpClient.Builder httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS);

        httpClient.addInterceptor(new AuthInterceptor(tokenManager));

        Retrofit.Builder builder = new Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(httpClient.build());

        retrofit = builder.build();
        api = retrofit.create(SportApi.class);

        OkHttpClient finalClient = httpClient.authenticator(new TokenAuthenticator(tokenManager, api)).build();
        retrofit = builder.client(finalClient).build();
        api = retrofit.create(SportApi.class);
    }
}