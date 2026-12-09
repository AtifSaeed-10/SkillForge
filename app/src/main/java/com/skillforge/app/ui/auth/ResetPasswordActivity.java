package com.skillforge.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;

import com.skillforge.app.R;
import com.skillforge.app.data.AuthRepository;
import com.skillforge.app.data.LocalAuthRepository;
import com.skillforge.app.databinding.ActivityResetPasswordBinding;
import com.skillforge.app.util.UiUtils;
import com.skillforge.app.util.Validators;

/** Screen 5: new password + confirm password with validation. */
public class ResetPasswordActivity extends AppCompatActivity {

    public static final String EXTRA_EMAIL = "extra_email";

    private static final long SIMULATED_DELAY_MS = 800L;

    private ActivityResetPasswordBinding binding;
    private AuthRepository authRepository;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityResetPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        email = getIntent().getStringExtra(EXTRA_EMAIL);
        if (email == null) {
            // Opened without an email (should not happen): nothing to reset
            finish();
            return;
        }

        authRepository = new LocalAuthRepository(this);
        binding.subtitleText.setText(getString(R.string.reset_subtitle, email));
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        UiUtils.clearErrorOnType(binding.newPasswordLayout);
        UiUtils.clearErrorOnType(binding.confirmPasswordLayout);

        binding.resetButton.setOnClickListener(v -> attemptReset());
        binding.confirmPasswordInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptReset();
                return true;
            }
            return false;
        });
    }

    private void attemptReset() {
        final String newPassword = UiUtils.textOf(binding.newPasswordInput);
        final String confirm = UiUtils.textOf(binding.confirmPasswordInput);

        boolean valid = true;
        int error = Validators.newPasswordError(newPassword);
        if (error != 0) {
            binding.newPasswordLayout.setError(getString(error));
            valid = false;
        }
        error = Validators.confirmPasswordError(newPassword, confirm);
        if (error != 0) {
            binding.confirmPasswordLayout.setError(getString(error));
            valid = false;
        }
        if (!valid) {
            return;
        }

        UiUtils.hideKeyboard(this);
        setLoading(true);
        binding.getRoot().postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            authRepository.resetPassword(email, newPassword, new AuthRepository.Callback<Boolean>() {
                @Override
                public void onSuccess(Boolean result) {
                    setLoading(false);
                    Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
                    intent.putExtra(LoginActivity.EXTRA_PREFILL_EMAIL, email);
                    intent.putExtra(LoginActivity.EXTRA_MESSAGE,
                            getString(R.string.message_password_updated));
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                }

                @Override
                public void onError(String message) {
                    setLoading(false);
                    binding.newPasswordLayout.setError(message);
                }
            });
        }, SIMULATED_DELAY_MS);
    }

    private void setLoading(boolean loading) {
        binding.progressIndicator.setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
        binding.resetButton.setEnabled(!loading);
    }
}
