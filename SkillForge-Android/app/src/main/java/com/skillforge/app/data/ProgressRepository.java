package com.skillforge.app.data;

import android.content.Context;

import com.skillforge.app.models.EnrollmentDto;
import com.skillforge.app.models.EnrolledRoadmapDto;
import com.skillforge.app.models.NodeProgressUpdateDto;
import com.skillforge.app.models.OverallProgressDto;
import com.skillforge.app.models.ProgressUpdateDto;
import com.skillforge.app.models.RoadmapProgressDto;
import com.skillforge.app.network.ApiService;
import com.skillforge.app.network.RetrofitClient;

import org.json.JSONObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProgressRepository {

    public interface ApiCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    private final ApiService apiService;

    public ProgressRepository(Context context) {
        this.apiService = RetrofitClient.getInstance(context).getApi();
    }

    public void enroll(long roadmapId, final ApiCallback<EnrollmentDto> callback) {
        apiService.enroll(roadmapId).enqueue(new Callback<EnrollmentDto>() {
            @Override
            public void onResponse(Call<EnrollmentDto> call, Response<EnrollmentDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseErrorMessage(response, "Failed to enroll in roadmap."));
                }
            }

            @Override
            public void onFailure(Call<EnrollmentDto> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    public void getMyRoadmaps(final ApiCallback<List<EnrolledRoadmapDto>> callback) {
        apiService.getMyRoadmaps().enqueue(new Callback<List<EnrolledRoadmapDto>>() {
            @Override
            public void onResponse(Call<List<EnrolledRoadmapDto>> call, Response<List<EnrolledRoadmapDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseErrorMessage(response, "Failed to fetch enrolled roadmaps."));
                }
            }

            @Override
            public void onFailure(Call<List<EnrolledRoadmapDto>> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    public void getOverallProgress(final ApiCallback<OverallProgressDto> callback) {
        apiService.getOverallProgress().enqueue(new Callback<OverallProgressDto>() {
            @Override
            public void onResponse(Call<OverallProgressDto> call, Response<OverallProgressDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseErrorMessage(response, "Failed to fetch overall progress."));
                }
            }

            @Override
            public void onFailure(Call<OverallProgressDto> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    public void getRoadmapProgress(long roadmapId, final ApiCallback<RoadmapProgressDto> callback) {
        apiService.getRoadmapProgress(roadmapId).enqueue(new Callback<RoadmapProgressDto>() {
            @Override
            public void onResponse(Call<RoadmapProgressDto> call, Response<RoadmapProgressDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseErrorMessage(response, "Failed to fetch roadmap progress."));
                }
            }

            @Override
            public void onFailure(Call<RoadmapProgressDto> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    public void updateNodeProgress(long nodeId, String status, final ApiCallback<NodeProgressUpdateDto> callback) {
        ProgressUpdateDto body = new ProgressUpdateDto(status);
        apiService.updateNodeProgress(nodeId, body).enqueue(new Callback<NodeProgressUpdateDto>() {
            @Override
            public void onResponse(Call<NodeProgressUpdateDto> call, Response<NodeProgressUpdateDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseErrorMessage(response, "Failed to update node progress."));
                }
            }

            @Override
            public void onFailure(Call<NodeProgressUpdateDto> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    private String parseErrorMessage(Response<?> response, String fallback) {
        try {
            if (response.errorBody() != null) {
                String errorJson = response.errorBody().string();
                JSONObject obj = new JSONObject(errorJson);
                if (obj.has("detail")) {
                    return obj.getString("detail");
                }
            }
        } catch (Exception ignored) {
        }
        return fallback + " Code: " + response.code();
    }
}
