package com.skillforge.app.network;

import com.skillforge.app.models.AuthResponse;
import com.skillforge.app.models.CareerDto;
import com.skillforge.app.models.EnrollmentDto;
import com.skillforge.app.models.EnrolledRoadmapDto;
import com.skillforge.app.models.ForgotPasswordRequest;
import com.skillforge.app.models.GoalCreateDto;
import com.skillforge.app.models.GoalDto;
import com.skillforge.app.models.GoalUpdateDto;
import com.skillforge.app.models.LoginRequest;
import com.skillforge.app.models.MessageResponse;
import com.skillforge.app.models.NodeDetailDto;
import com.skillforge.app.models.NodeProgressDto;
import com.skillforge.app.models.NodeProgressUpdateDto;
import com.skillforge.app.models.NodeRefDto;
import com.skillforge.app.models.OverallProgressDto;
import com.skillforge.app.models.ProgressUpdateDto;
import com.skillforge.app.models.RegisterRequest;
import com.skillforge.app.models.ResetPasswordRequest;
import com.skillforge.app.models.ResourceDto;
import com.skillforge.app.models.RoadmapDetailDto;
import com.skillforge.app.models.RoadmapProgressDto;
import com.skillforge.app.models.RoadmapSummaryDto;
import com.skillforge.app.models.RoadmapTreeDto;
import com.skillforge.app.models.UserOutDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // Auth
    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest body);

    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest body);

    @GET("auth/me")
    Call<UserOutDto> getMe();

    @POST("auth/forgot-password")
    Call<MessageResponse> forgotPassword(@Body ForgotPasswordRequest body);

    @POST("auth/reset-password")
    Call<MessageResponse> resetPassword(@Body ResetPasswordRequest body);

    // Careers
    @GET("careers")
    Call<List<CareerDto>> getCareers();

    @GET("careers/{id}")
    Call<CareerDto> getCareer(@Path("id") long careerId);

    @GET("careers/{id}/roadmaps")
    Call<List<RoadmapSummaryDto>> getCareerRoadmaps(
            @Path("id") long careerId,
            @Query("level_id") Long levelId
    );

    // Roadmaps
    @GET("roadmaps")
    Call<List<RoadmapSummaryDto>> getRoadmaps(
            @Query("career_id") Long careerId,
            @Query("level_id") Long levelId
    );

    @GET("roadmaps/{id}")
    Call<RoadmapDetailDto> getRoadmapDetail(@Path("id") long roadmapId);

    @GET("roadmaps/{id}/tree")
    Call<RoadmapTreeDto> getRoadmapTree(@Path("id") long roadmapId);

    @POST("roadmaps/{id}/enroll")
    Call<EnrollmentDto> enroll(@Path("id") long roadmapId);

    // Nodes
    @GET("nodes/{id}")
    Call<NodeDetailDto> getNodeDetail(@Path("id") long nodeId);

    @GET("nodes/{id}/resources")
    Call<List<ResourceDto>> getNodeResources(@Path("id") long nodeId);

    @GET("nodes/{id}/prerequisites")
    Call<List<NodeRefDto>> getNodePrerequisites(@Path("id") long nodeId);

    // Progress
    @GET("users/me/roadmaps")
    Call<List<EnrolledRoadmapDto>> getMyRoadmaps();

    @GET("users/me/progress")
    Call<OverallProgressDto> getOverallProgress();

    @GET("users/me/roadmaps/{id}/progress")
    Call<RoadmapProgressDto> getRoadmapProgress(@Path("id") long roadmapId);

    @GET("users/me/nodes/{id}/progress")
    Call<NodeProgressDto> getNodeProgress(@Path("id") long nodeId);

    @PUT("users/me/nodes/{id}/progress")
    Call<NodeProgressUpdateDto> updateNodeProgress(
            @Path("id") long nodeId,
            @Body ProgressUpdateDto body
    );

    // Goals
    @GET("users/me/goals/current")
    Call<GoalDto> getCurrentGoal();

    @GET("users/me/goals")
    Call<List<GoalDto>> getGoals(
            @Query("limit") Integer limit,
            @Query("offset") Integer offset
    );

    @POST("users/me/goals")
    Call<GoalDto> createGoal(@Body GoalCreateDto body);

    @PUT("users/me/goals/{id}")
    Call<GoalDto> updateGoal(
            @Path("id") long goalId,
            @Body GoalUpdateDto body
    );

    @DELETE("users/me/goals/{id}")
    Call<MessageResponse> deleteGoal(@Path("id") long goalId);
}
