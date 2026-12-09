package com.skillforge.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;

import com.skillforge.app.R;
import com.skillforge.app.data.AuthRepository;
import com.skillforge.app.data.LocalAuthRepository;
import com.skillforge.app.data.User;
import com.skillforge.app.databinding.ActivityRegisterBinding;
import com.skillforge.app.util.UiUtils;
import com.skillforge.app.util.Validators;

/** Screen 3: Name, email, password and confirm password, all validated. */
public class RegisterActivity extends AppCompatActivity {

    private static final long SIMULATED_DELAY_MS = 800L;

    private ActivityRegisterBinding binding;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new LocalAuthRepository(this);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.loginButton.setOnClickListener(v -> finish());

        UiUtils.clearErrorOnType(binding.nameLayout);
        UiUtils.clearErrorOnType(binding.emailLayout);
        UiUtils.clearErrorOnType(binding.passwordLayout);
        UiUtils.clearErrorOnType(binding.confirmPasswordLayout);

        binding.registerButton.setOnClickListener(v -> attemptRegister());
        binding.confirmPasswordInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptRegister();
                return true;
            }
            return false;
        });
    }

    private void attemptRegister() {
        final String name = UiUtils.textOf(binding.nameInput).trim();
        final String email = UiUtils.textOf(binding.emailInput).trim();
        final String password = UiUtils.textOf(binding.passwordInput);
        final String confirm = UiUtils.textOf(binding.confirmPasswordInput);

        boolean valid = true;
        int error = Validators.nameError(name);
        if (error != 0) {
            binding.nameLayout.setError(getString(error));
            valid = false;
        }
        error = Validators.emailError(email);
        if (error != 0) {
            binding.emailLayout.setError(getString(error));
            valid = false;
        }
        error = Validators.newPasswordError(password);
        if (error != 0) {
            binding.passwordLayout.setError(getString(error));
            valid = false;
        }
        error = Validators.confirmPasswordError(password, confirm);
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
            authRepository.register(name, email, password, new AuthRepository.Callback<User>() {
                @Override
                public void onSuccess(User user) {
                    setLoading(false);
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    intent.putExtra(LoginActivity.EXTRA_PREFILL_EMAIL, user.getEmail());
                    intent.putExtra(LoginActivity.EXTRA_MESSAGE,
                            getString(R.string.message_account_created));
                    // Return to a fresh Login screen (removes Login + Register from the stack)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                }

                @Override
                public void onError(String message) {
                    setLoading(false);
                    binding.emailLayout.setError(message);
                }
            });
        }, SIMULATED_DELAY_MS);
    }

    private void setLoading(boolean loading) {
        binding.progressIndicator.setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
        binding.registerButton.setEnabled(!loading);
    }
}
