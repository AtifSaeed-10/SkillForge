package com.skillforge.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.skillforge.app.R;
import com.skillforge.app.data.AuthRepository;
import com.skillforge.app.data.LocalAuthRepository;
import com.skillforge.app.databinding.ActivityForgotPasswordBinding;
import com.skillforge.app.util.UiUtils;
import com.skillforge.app.util.Validators;

/**
 * Screen 4: accepts an email and starts a SIMULATED password recovery.
 * A dialog pretends the reset e-mail was sent; "Continue" stands in for tapping the link
 * and opens the Reset Password screen.
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    private static final long SIMULATED_DELAY_MS = 1500L;

    private ActivityForgotPasswordBinding binding;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new LocalAuthRepository(this);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.backToLoginButton.setOnClickListener(v -> finish());
        UiUtils.clearErrorOnType(binding.emailLayout);

        binding.sendButton.setOnClickListener(v -> attemptSend());
        binding.emailInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptSend();
                return true;
            }
            return false;
        });
    }

    private void attemptSend() {
        final String email = UiUtils.textOf(binding.emailInput).trim();

        int error = Validators.emailError(email);
        if (error != 0) {
            binding.emailLayout.setError(getString(error));
            return;
        }

        UiUtils.hideKeyboard(this);
        setLoading(true);
        binding.getRoot().postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            authRepository.emailExists(email, new AuthRepository.Callback<Boolean>() {
                @Override
                public void onSuccess(Boolean exists) {
                    setLoading(false);
                    if (exists) {
                        showResetLinkDialog(email);
                    } else {
                        binding.emailLayout.setError(getString(R.string.error_email_not_found));
                    }
                }

                @Override
                public void onError(String message) {
                    setLoading(false);
                    binding.emailLayout.setError(message);
                }
            });
        }, SIMULATED_DELAY_MS);
    }

    private void showResetLinkDialog(final String email) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_reset_title)
                .setMessage(getString(R.string.dialog_reset_message, email))
                .setPositiveButton(R.string.action_continue, (dialog, which) -> {
                    Intent intent = new Intent(this, ResetPasswordActivity.class);
                    intent.putExtra(ResetPasswordActivity.EXTRA_EMAIL, email);
                    startActivity(intent);
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void setLoading(boolean loading) {
        binding.progressIndicator.setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
        binding.sendButton.setEnabled(!loading);
    }
}
