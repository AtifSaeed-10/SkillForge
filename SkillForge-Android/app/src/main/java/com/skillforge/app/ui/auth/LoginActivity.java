package com.skillforge.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.skillforge.app.R;
import com.skillforge.app.data.AuthRepository;
import com.skillforge.app.data.LocalAuthRepository;
import com.skillforge.app.data.SessionManager;
import com.skillforge.app.data.User;
import com.skillforge.app.databinding.ActivityLoginBinding;
import com.skillforge.app.ui.main.DashboardActivity;
import com.skillforge.app.util.UiUtils;
import com.skillforge.app.util.Validators;

/** Screen 2: email/username + password, Login, Register and Forgot Password. */
public class LoginActivity extends AppCompatActivity {

    /** Optional extras so other screens can pre-fill the email and show a message. */
    public static final String EXTRA_PREFILL_EMAIL = "extra_prefill_email";
    public static final String EXTRA_MESSAGE = "extra_message";

    /** Simulates network latency so the loading state is visible (a real API call replaces it). */
    private static final long SIMULATED_DELAY_MS = 700L;

    private ActivityLoginBinding binding;
    private AuthRepository authRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new LocalAuthRepository(this);
        sessionManager = new SessionManager(this);

        UiUtils.clearErrorOnType(binding.identifierLayout);
        UiUtils.clearErrorOnType(binding.passwordLayout);

        String prefillEmail = getIntent().getStringExtra(EXTRA_PREFILL_EMAIL);
        if (prefillEmail != null) {
            binding.identifierInput.setText(prefillEmail);
        }
        String message = getIntent().getStringExtra(EXTRA_MESSAGE);
        if (message != null) {
            Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
        }

        binding.loginButton.setOnClickListener(v -> attemptLogin());
        binding.passwordInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        // Explicit Intents to the other auth screens
        binding.registerButton.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        binding.forgotPasswordButton.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
    }

    private void attemptLogin() {
        final String identifier = UiUtils.textOf(binding.identifierInput).trim();
        final String password = UiUtils.textOf(binding.passwordInput);

        boolean valid = true;
        int identifierError = Validators.identifierError(identifier);
        if (identifierError != 0) {
            binding.identifierLayout.setError(getString(identifierError));
            valid = false;
        }
        int passwordError = Validators.loginPasswordError(password);
        if (passwordError != 0) {
            binding.passwordLayout.setError(getString(passwordError));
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
            authRepository.login(identifier, password, new AuthRepository.Callback<User>() {
                @Override
                public void onSuccess(User user) {
                    setLoading(false);
                    sessionManager.saveSession(user);
                    Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                    // Clear the back stack so "Back" never returns to the login screen
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }

                @Override
                public void onError(String message) {
                    setLoading(false);
                    binding.passwordLayout.setError(message);
                }
            });
        }, SIMULATED_DELAY_MS);
    }

    private void setLoading(boolean loading) {
        binding.progressIndicator.setVisibility(loading
                ? android.view.View.VISIBLE : android.view.View.INVISIBLE);
        binding.loginButton.setEnabled(!loading);
    }
}
