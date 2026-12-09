package com.skillforge.app.data;

import android.content.Context;

import com.skillforge.app.models.CareerDto;
import com.skillforge.app.models.NodeDetailDto;
import com.skillforge.app.models.ResourceDto;
import com.skillforge.app.models.RoadmapDetailDto;
import com.skillforge.app.models.RoadmapSummaryDto;
import com.skillforge.app.models.RoadmapTreeDto;
import com.skillforge.app.network.ApiService;
import com.skillforge.app.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatalogueRepository {

    public interface ApiCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    private final ApiService apiService;

    public CatalogueRepository(Context context) {
        this.apiService = RetrofitClient.getInstance(context).getApi();
    }

    public void getCareers(final ApiCallback<List<CareerDto>> callback) {
        apiService.getCareers().enqueue(new Callback<List<CareerDto>>() {
            @Override
            public void onResponse(Call<List<CareerDto>> call, Response<List<CareerDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to fetch careers. Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<CareerDto>> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    public void getRoadmaps(Long careerId, Long levelId, final ApiCallback<List<RoadmapSummaryDto>> callback) {
        apiService.getRoadmaps(careerId, levelId).enqueue(new Callback<List<RoadmapSummaryDto>>() {
            @Override
            public void onResponse(Call<List<RoadmapSummaryDto>> call, Response<List<RoadmapSummaryDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to fetch roadmaps. Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<RoadmapSummaryDto>> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    public void getRoadmapDetail(long roadmapId, final ApiCallback<RoadmapDetailDto> callback) {
        apiService.getRoadmapDetail(roadmapId).enqueue(new Callback<RoadmapDetailDto>() {
            @Override
            public void onResponse(Call<RoadmapDetailDto> call, Response<RoadmapDetailDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to fetch roadmap details. Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<RoadmapDetailDto> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    public void getRoadmapTree(long roadmapId, final ApiCallback<RoadmapTreeDto> callback) {
        apiService.getRoadmapTree(roadmapId).enqueue(new Callback<RoadmapTreeDto>() {
            @Override
            public void onResponse(Call<RoadmapTreeDto> call, Response<RoadmapTreeDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to fetch roadmap tree. Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<RoadmapTreeDto> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    public void getNodeDetail(long nodeId, final ApiCallback<NodeDetailDto> callback) {
        apiService.getNodeDetail(nodeId).enqueue(new Callback<NodeDetailDto>() {
            @Override
            public void onResponse(Call<NodeDetailDto> call, Response<NodeDetailDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to fetch node details. Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<NodeDetailDto> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    public void getNodeResources(long nodeId, final ApiCallback<List<ResourceDto>> callback) {
        apiService.getNodeResources(nodeId).enqueue(new Callback<List<ResourceDto>>() {
            @Override
            public void onResponse(Call<List<ResourceDto>> call, Response<List<ResourceDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to fetch node resources. Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<ResourceDto>> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }
}
