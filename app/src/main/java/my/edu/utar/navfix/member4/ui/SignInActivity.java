package my.edu.utar.navfix.member4.ui;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import my.edu.utar.navfix.R;
import my.edu.utar.navfix.member4.data.ReportsRepository;

public class SignInActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.navfix_member4_activity_sign_in);
        EditText email = findViewById(R.id.navfix_login_email);
        EditText password = findViewById(R.id.navfix_login_password);
        TextView info = findViewById(R.id.navfix_login_info);
        Button login = findViewById(R.id.navfix_login_button);
        login.setOnClickListener(view -> {
            String emailValue = email.getText().toString().trim();
            String passwordValue = password.getText().toString();
            if (emailValue.isEmpty() || passwordValue.isEmpty()) {
                info.setText("Please enter your email and password");
                return;
            }
            login.setEnabled(false);
            info.setText("Signing in...");
            ReportsRepository.get(this).signIn(emailValue, passwordValue, new ReportsRepository.Callback<String>() {
                @Override
                public void onSuccess(String userId) {
                    Toast.makeText(SignInActivity.this, "Signed in", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String message) {
                    login.setEnabled(true);
                    info.setText("Sign in failed: " + message);
                }
            });
        });
    }
}
