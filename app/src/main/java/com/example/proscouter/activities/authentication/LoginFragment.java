package com.example.proscouter.activities.authentication;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.proscouter.MainActivity;
import com.example.proscouter.R;
import com.example.proscouter.firebase.fbconst;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginFragment extends Fragment {

    public LoginFragment() {
        super(R.layout.fragment_login);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MaterialButton loginBtn = view.findViewById(R.id.btnLogin);
        TextInputEditText userEt = view.findViewById(R.id.etUsername);
        TextInputEditText passwordEt = view.findViewById(R.id.etPassword);

        if (loginBtn == null) return;

        loginBtn.setOnClickListener(v -> {
            String userText = (userEt != null && userEt.getText() != null)
                    ? userEt.getText().toString().trim()
                    : "";

            String passwordText = (passwordEt != null && passwordEt.getText() != null)
                    ? passwordEt.getText().toString().trim()
                    : "";

            if (userText.isEmpty() || passwordText.isEmpty()) {
                Toast.makeText(requireContext(), "Username and password must be filled", Toast.LENGTH_SHORT).show();
                return;
            }

            fbconst.auth.signInWithEmailAndPassword(userText, passwordText)
                    .addOnCompleteListener(requireActivity(), task -> {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "signInWithEmail:success");
                            Intent intent = new Intent(requireContext(), MainActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        } else {
                            Log.w(TAG, "signInWithEmail:failure", task.getException());
                            String errorMsg = task.getException() != null ? task.getException().getMessage() : "Authentication failed.";
                            Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}
