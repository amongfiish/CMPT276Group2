package ca.accessarchitects.cmpt276group2;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

// Manages sign up for new users
public class SignUpActivity extends AppCompatActivity
{

    private FirebaseAuth mAuth;
    private EditText emailField, passwordField;
    private Button signUpButton;
    private TextView backToLoginText;

    // Initializes UI components, Firebase Auth instance, and click listeners
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        mAuth = FirebaseAuth.getInstance();

        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        signUpButton = findViewById(R.id.signUpButton);
        backToLoginText = findViewById(R.id.backToLoginText);

        signUpButton.setOnClickListener(v -> {
            String email = emailField.getText().toString().trim();
            String password = passwordField.getText().toString().trim();

            if (email.isEmpty())
            {
                emailField.setError(getString(R.string.auth_error_email_required));
                emailField.requestFocus();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches())
            {
                emailField.setError(getString(R.string.auth_error_email_invalid));
                emailField.requestFocus();
                return;
            }

            if (password.isEmpty())
            {
                passwordField.setError(getString(R.string.auth_error_password_required));
                passwordField.requestFocus();
                return;
            }

            String passwordError = validatePassword(password);
            if (passwordError != null)
            {
                passwordField.setError(passwordError);
                passwordField.requestFocus();
                return;
            }

            registerUser(email, password);
        });

        backToLoginText.setOnClickListener(v -> finish());
    }

    // Validates that the password meets the requirement format
    private String validatePassword(String password)
    {
        if (password.length() < 6)
        {
            return getString(R.string.auth_pw_min_length);
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasNum = false;
        boolean hasSpecial = false;

        for (int i = 0; i < password.length(); i++)
        {
            char c = password.charAt(i);
            if (Character.isUpperCase(c))
            {
                hasUpper = true;
            }
            else if (Character.isLowerCase(c))
            {
                hasLower = true;
            }
            else if (Character.isDigit(c))
            {
                hasNum = true;
            }
            else
            {
                hasSpecial = true;
            }
        }

        if (!hasUpper)
        {
            return getString(R.string.auth_pw_need_upper);
        }
        if (!hasLower)
        {
            return getString(R.string.auth_pw_need_lower);
        }
        if (!hasNum)
        {
            return getString(R.string.auth_pw_need_number);
        }
        if (!hasSpecial)
        {
            return getString(R.string.auth_pw_need_special);
        }

        return null;
    }

    // Registers new user
    private void registerUser(String email, String password)
    {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful())
                    {
                        Toast.makeText(SignUpActivity.this, R.string.auth_signup_success, Toast.LENGTH_SHORT).show();
                        navigateToMainActivity();
                    }
                    else
                    {
                        Toast.makeText(SignUpActivity.this,
                                getString(R.string.auth_failed, task.getException().getMessage()),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Brings user to MainActivity
    private void navigateToMainActivity()
    {
        Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}