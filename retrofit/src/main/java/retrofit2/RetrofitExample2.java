import java.io.IOException;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Headers;

/**
 * Single-file Retrofit example (alternative)
 */
public class RetrofitExample2 {

    // =======================
    // Model
    // =======================
    static class User {
        int id;
        String name;
        String email;
    }

    // =======================
    // API
    // =======================
    interface ApiService {

        @Headers({
                "Accept: application/json"
        })
        @GET("users")
        Call<List<User>> getUsers();
    }

    // =======================
    // Retrofit Setup
    // =======================
    private static ApiService api() {

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request request = chain.request().newBuilder()
                            .addHeader("X-App-Version", "1.0")
                            .build();
                    return chain.proceed(request);
                })
                .build();

        return new Retrofit.Builder()
                .baseUrl("https://jsonplaceholder.typicode.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build()
                .create(ApiService.class);
    }

    // =======================
    // Usage (Sync for simplicity)
    // =======================
    public static void main(String[] args) {

        try {
            Response<List<User>> response = api().getUsers().execute();

            if (response.isSuccessful() && response.body() != null) {
                for (User user : response.body()) {
                    System.out.println(user.id + " - " + user.name + " (" + user.email + ")");
                }
            } else {
                System.out.println("Request failed: " + response.code());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
