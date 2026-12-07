package com.example.cc.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.cc.BuildConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * All network calls to Supabase (auth, REST tables and SQL functions).
 * Uses OkHttp (https://square.github.io/okhttp/).
 * Request format follows the Supabase docs:
 * https://supabase.com/docs/guides/api and https://supabase.com/docs/reference/self-hosting-auth
 */
public class SupabaseClient {

    public interface ApiCallback {
        void onSuccess(String body);
        void onError(String message);
    }

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static SupabaseClient instance;

    private final OkHttpClient http = new OkHttpClient();
    private final Handler mainThread = new Handler(Looper.getMainLooper());
    private final SessionManager session;

    private SupabaseClient(Context context) {
        session = new SessionManager(context);
    }

    public static synchronized SupabaseClient getInstance(Context context) {
        if (instance == null) {
            instance = new SupabaseClient(context);
        }
        return instance;
    }

    public SessionManager getSession() {
        return session;
    }

    public void signIn(String email, String password, ApiCallback callback) {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);
        send(authRequest("/auth/v1/token?grant_type=password", body), false, new ApiCallback() {
            @Override
            public void onSuccess(String response) {
                saveTokens(response);
                loadProfile(callback);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public void signUp(String email, String password, String fullName, String role, ApiCallback callback) {
        JsonObject data = new JsonObject();
        data.addProperty("full_name", fullName);
        data.addProperty("role", role);
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);
        body.add("data", data);
        send(authRequest("/auth/v1/signup", body), false, new ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (saveTokens(response)) {
                    loadProfile(callback);
                } else {
                    callback.onSuccess(response);
                }
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public void loadProfile(ApiCallback callback) {
        get("profiles?select=full_name,role&id=eq." + session.getUserId(), new ApiCallback() {
            @Override
            public void onSuccess(String response) {
                JsonArray rows = JsonParser.parseString(response).getAsJsonArray();
                if (rows.size() == 0) {
                    callback.onError("Your profile could not be found.");
                    return;
                }
                JsonObject profile = rows.get(0).getAsJsonObject();
                session.saveProfile(profile.get("full_name").getAsString(), profile.get("role").getAsString());
                callback.onSuccess(response);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public void signOut() {
        String token = session.getAccessToken();
        session.clear();
        if (token != null) {
            Request request = new Request.Builder()
                    .url(BuildConfig.SUPABASE_URL + "/auth/v1/logout")
                    .header("apikey", BuildConfig.SUPABASE_KEY)
                    .header("Authorization", "Bearer " + token)
                    .post(RequestBody.create("", JSON))
                    .build();
            http.newCall(request).enqueue(new okhttp3.Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                }

                @Override
                public void onResponse(Call call, Response response) {
                    response.close();
                }
            });
        }
    }

    public void get(String pathAndQuery, ApiCallback callback) {
        send(restRequest(pathAndQuery).get(), true, callback);
    }

    public void insert(String table, JsonElement body, ApiCallback callback) {
        send(restRequest(table).header("Prefer", "return=representation")
                .post(RequestBody.create(body.toString(), JSON)), true, callback);
    }

    public void update(String tableAndFilter, JsonElement body, ApiCallback callback) {
        send(restRequest(tableAndFilter).header("Prefer", "return=representation")
                .patch(RequestBody.create(body.toString(), JSON)), true, callback);
    }

    public void delete(String tableAndFilter, ApiCallback callback) {
        send(restRequest(tableAndFilter).delete(), true, callback);
    }

    public void rpc(String function, JsonObject args, ApiCallback callback) {
        send(restRequest("rpc/" + function)
                .post(RequestBody.create(args.toString(), JSON)), true, callback);
    }

    private Request.Builder authRequest(String path, JsonObject body) {
        return new Request.Builder()
                .url(BuildConfig.SUPABASE_URL + path)
                .header("apikey", BuildConfig.SUPABASE_KEY)
                .post(RequestBody.create(body.toString(), JSON));
    }

    private Request.Builder restRequest(String pathAndQuery) {
        return new Request.Builder()
                .url(BuildConfig.SUPABASE_URL + "/rest/v1/" + pathAndQuery)
                .header("apikey", BuildConfig.SUPABASE_KEY);
    }

    private void send(Request.Builder builder, boolean authorized, ApiCallback callback) {
        send(builder, authorized, true, callback);
    }

    private void send(Request.Builder builder, boolean authorized, boolean mayRefresh, ApiCallback callback) {
        if (authorized && session.getAccessToken() != null) {
            builder.header("Authorization", "Bearer " + session.getAccessToken());
        }
        http.newCall(builder.build()).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                deliverError(callback, "Could not reach the server. Check your internet connection.");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String body = response.body() != null ? response.body().string() : "";
                int code = response.code();
                response.close();
                if (code == 401 && authorized && mayRefresh && session.getRefreshToken() != null) {
                    refreshThenRetry(builder, callback);
                } else if (code >= 200 && code < 300) {
                    mainThread.post(() -> callback.onSuccess(body));
                } else {
                    deliverError(callback, readError(body, code));
                }
            }
        });
    }

    private void refreshThenRetry(Request.Builder original, ApiCallback callback) {
        JsonObject body = new JsonObject();
        body.addProperty("refresh_token", session.getRefreshToken());
        send(authRequest("/auth/v1/token?grant_type=refresh_token", body), false, false, new ApiCallback() {
            @Override
            public void onSuccess(String response) {
                saveTokens(response);
                send(original, true, false, callback);
            }

            @Override
            public void onError(String message) {
                session.clear();
                callback.onError("Your session expired. Please log in again.");
            }
        });
    }

    private boolean saveTokens(String response) {
        JsonObject json = JsonParser.parseString(response).getAsJsonObject();
        if (!json.has("access_token")) {
            return false;
        }
        String userId = json.getAsJsonObject("user").get("id").getAsString();
        session.saveTokens(json.get("access_token").getAsString(),
                json.get("refresh_token").getAsString(), userId);
        return true;
    }

    private void deliverError(ApiCallback callback, String message) {
        mainThread.post(() -> callback.onError(message));
    }

    private static String readError(String body, int code) {
        try {
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();
            for (String key : new String[]{"msg", "message", "error_description", "error"}) {
                if (json.has(key) && json.get(key).isJsonPrimitive()) {
                    return json.get(key).getAsString();
                }
            }
        } catch (RuntimeException ignored) {
        }
        return "Request failed (" + code + ").";
    }
}
