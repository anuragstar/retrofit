import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Path;

/**
 * Single-file Retrofit example for PR
 */
public class RetrofitExample {

    // =======================
    // Model
    // =======================
    static class Post {
        int userId;
        int id;
        String title;
        String body;
    }

    // =======================
    // API Interface
    // =======================
    interface ApiService {

        @GET("posts")
        Call<List<Post>> getPosts();

        @GET("posts/{id}")
        Call<Post> getPostById(@Path("id") int id);
    }

    // =======================
    // Retrofit Client
    // =======================
    private static ApiService createApiService() {

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://jsonplaceholder.typicode.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();

        return retrofit.create(ApiService.class);
    }

    // =======================
    // Usage
    // =======================
    public static void main(String[] args) {

        ApiService apiService = createApiService();

        apiService.getPosts().enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(Call<List<Post>> call, Response<List<Post>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Post post : response.body()) {
                        System.out.println(post.id + " : " + post.title);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Post>> call, Throwable t) {
                t.printStackTrace();
            }
        });
    }
}
