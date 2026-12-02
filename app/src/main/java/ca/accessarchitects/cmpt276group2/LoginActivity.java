package ca.accessarchitects.cmpt276group2;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity
{

    private FirebaseAuth mAuth;
    private EditText emailField, passwordField;
    private Button loginButton;
    private TextView forgotPassword;
    private TextView goToSignUpText;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        emailField = findViewById(R.id.loginEmailField);
        passwordField = findViewById(R.id.loginPasswordField);
        loginButton = findViewById(R.id.loginButton);
        forgotPassword = findViewById(R.id.forgotPassword);
        goToSignUpText = findViewById(R.id.goToSignUpText);

        loginButton.setOnClickListener(v -> {
            String email = emailField.getText().toString().trim();
            String password = passwordField.getText().toString().trim();

            if (!validateEmailField(email)) {
                return;
            }

            if (password.isEmpty()) {
                passwordField.setError(getString(R.string.auth_error_password_required));
                passwordField.requestFocus();
                return;
            }

            loginUser(email, password);
        });

        forgotPassword.setOnClickListener(v -> {
            String enteredEmail = emailField.getText().toString().trim();
            if (!enteredEmail.isEmpty()) {
                sendPasswordReset(enteredEmail);
            } else {
                resetPassword();
            }
        });

        goToSignUpText.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
        });

        forgotPassword.setOnClickListener(v -> {
            String enteredEmail = emailField.getText().toString().trim();
            if (!enteredEmail.isEmpty()) {
                if (!validateEmailField(enteredEmail)) {
                    return;
                }
                sendPasswordReset(enteredEmail);
            } else {
                resetPassword();
            }
        });
    }

    private void loginUser(String email, String password)
    {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, R.string.auth_login_success, Toast.LENGTH_SHORT).show();
                        navigateToMainActivity();
                    } else {
                        Toast.makeText(LoginActivity.this,
                                getString(R.string.auth_failed, task.getException().getMessage()),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void navigateToMainActivity()
    {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void resetPassword()
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.auth_reset_title);
        builder.setMessage(R.string.auth_reset_message);

        final EditText resetEmailInput = new EditText(this);
        resetEmailInput.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        resetEmailInput.setHint(R.string.auth_hint_email);
        builder.setView(resetEmailInput);

        builder.setPositiveButton(R.string.auth_send_link, (dialog, which) -> {
            String email = resetEmailInput.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(LoginActivity.this, R.string.auth_toast_enter_email, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(LoginActivity.this, R.string.auth_error_email_invalid, Toast.LENGTH_SHORT).show();
                return;
            }

            sendPasswordReset(email);
        });

        builder.setNegativeButton(R.string.action_cancel, (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void sendPasswordReset(String email)
    {
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(
                                LoginActivity.this,
                                R.string.auth_reset_sent,
                                Toast.LENGTH_LONG
                        ).show();
                    } else {
                        String errorMessage = (task.getException() != null)
                                ? task.getException().getMessage()
                                : getString(R.string.auth_reset_failed_default);
                        Toast.makeText(LoginActivity.this,
                                getString(R.string.auth_error_format, errorMessage),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean validateEmailField(String email)
    {
        if (email.isEmpty())
        {
            emailField.setError(getString(R.string.auth_error_email_required));
            emailField.requestFocus();
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches())
        {
            emailField.setError(getString(R.string.auth_error_email_invalid));
            emailField.requestFocus();
            return false;
        }
        return true;
    }
}