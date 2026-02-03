package com.example.lab_adroid_studio;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    
    @GET("posts")
    Call<List<Post>> getPosts();
}
