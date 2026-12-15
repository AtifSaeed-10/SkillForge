package com.skillforge.app.data;

import android.content.Context;

import com.skillforge.app.models.GoalCreateDto;
import com.skillforge.app.models.GoalDto;
import com.skillforge.app.models.GoalUpdateDto;
import com.skillforge.app.models.MessageResponse;
import com.skillforge.app.network.ApiService;
import com.skillforge.app.network.RetrofitClient;

import org.json.JSONObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GoalsRepository {

    public interface ApiCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    private final ApiService apiService;

    public GoalsRepository(Context context) {
        this.apiService = RetrofitClient.getInstance(context).getApi();
    }

    public void getCurrentGoal(final ApiCallback<GoalDto> callback) {
        apiService.getCurrentGoal().enqueue(new Callback<GoalDto>() {
            @Override
            public void onResponse(Call<GoalDto> call, Response<GoalDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else if (response.code() == 404) {
                    callback.onSuccess(null); // No goal set for current week
                } else {
                    callback.onError(parseErrorMessage(response, "Failed to fetch current goal."));
                }
            }

            @Override
            public void onFailure(Call<GoalDto> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    public void getGoals(Integer limit, Integer offset, final ApiCallback<List<GoalDto>> callback) {
        apiService.getGoals(limit, offset).enqueue(new Callback<List<GoalDto>>() {
            @Override
            public void onResponse(Call<List<GoalDto>> call, Response<List<GoalDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseErrorMessage(response, "Failed to fetch goals."));
                }
            }

            @Override
            public void onFailure(Call<List<GoalDto>> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    public void createGoal(double targetHours, String weekStart, final ApiCallback<GoalDto> callback) {
        GoalCreateDto body = new GoalCreateDto(targetHours, weekStart);
        apiService.createGoal(body).enqueue(new Callback<GoalDto>() {
            @Override
            public void onResponse(Call<GoalDto> call, Response<GoalDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseErrorMessage(response, "Failed to create goal."));
                }
            }

            @Override
            public void onFailure(Call<GoalDto> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    public void updateGoal(long goalId, double targetHours, final ApiCallback<GoalDto> callback) {
        GoalUpdateDto body = new GoalUpdateDto(targetHours);
        apiService.updateGoal(goalId, body).enqueue(new Callback<GoalDto>() {
            @Override
            public void onResponse(Call<GoalDto> call, Response<GoalDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseErrorMessage(response, "Failed to update goal."));
                }
            }

            @Override
            public void onFailure(Call<GoalDto> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    public void deleteGoal(long goalId, final ApiCallback<Boolean> callback) {
        apiService.deleteGoal(goalId).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(true);
                } else {
                    callback.onError(parseErrorMessage(response, "Failed to delete goal."));
                }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {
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
