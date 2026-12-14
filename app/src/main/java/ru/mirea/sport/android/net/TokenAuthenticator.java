package ru.mirea.sport.android.net;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import ru.mirea.sport.android.model.AuthResponse;
import ru.mirea.sport.android.security.TokenManager;
import java.io.IOException;
import okhttp3.Authenticator;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.Route;

public class TokenAuthenticator implements Authenticator {
    private final TokenManager tokenManager;
    private final SportApi api;

    public TokenAuthenticator(TokenManager tokenManager, SportApi api) {
        this.tokenManager = tokenManager;
        this.api = api;
    }

    @Nullable
    @Override
    public Request authenticate(@Nullable Route route, @NonNull Response response) throws IOException {
        if (response.code() == 401 && tokenManager.getRefreshToken() != null) {
            retrofit2.Response<AuthResponse> refreshResponse =
                    api.refresh(new ru.mirea.sport.android.model.RefreshRequest(tokenManager.getRefreshToken())).execute();

            if (refreshResponse.isSuccessful() && refreshResponse.body() != null) {
                tokenManager.saveTokens(refreshResponse.body().accessToken, refreshResponse.body().refreshToken);
                return response.request().newBuilder()
                        .header("Authorization", "Bearer " + refreshResponse.body().accessToken)
                        .build();
            } else {
                tokenManager.clear();
            }
        }
        return null;
    }
}