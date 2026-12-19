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
import com.google.android.material.textview.MaterialTextView;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class SignUpFragment extends Fragment {

    public SignUpFragment() {
        super(R.layout.fragment_signup);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextInputEditText etUsername = view.findViewById(R.id.etUsername);
        TextInputEditText etEmail = view.findViewById(R.id.etEmail);
        TextInputEditText etPassword = view.findViewById(R.id.etPassword);
        TextInputEditText etConfirmPassword = view.findViewById(R.id.etConfirmPassword);
        MaterialButton btnCreateAccount = view.findViewById(R.id.btnCreateAccount);
        MaterialTextView tvAlreadyHaveAccount = view.findViewById(R.id.tvAlreadyHaveAccount);

        if (tvAlreadyHaveAccount != null) {
            tvAlreadyHaveAccount.setOnClickListener(v -> {
                if (getActivity() instanceof AuthActivity) {
                    ((AuthActivity) getActivity()).switchToLoginTab();
                }
            });
        }

        if (btnCreateAccount != null) {
            btnCreateAccount.setOnClickListener(v -> {
                String username = (etUsername != null && etUsername.getText() != null)
                        ? etUsername.getText().toString().trim()
                        : "";
                String email = (etEmail != null && etEmail.getText() != null)
                        ? etEmail.getText().toString().trim()
                        : "";
                String password = (etPassword != null && etPassword.getText() != null)
                        ? etPassword.getText().toString().trim()
                        : "";
                String confirmPassword = (etConfirmPassword != null && etConfirmPassword.getText() != null)
                        ? etConfirmPassword.getText().toString().trim()
                        : "";

                if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!password.equals(confirmPassword)) {
                    Toast.makeText(requireContext(), "Passwords do not match", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (password.length() < 6) {
                    Toast.makeText(requireContext(), "Password must be at least 6 characters long", Toast.LENGTH_SHORT).show();
                    return;
                }

                fbconst.auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(requireActivity(), task -> {
                            if (task.isSuccessful()) {
                                Log.d(TAG, "createUserWithEmail:success");
                                FirebaseUser user = fbconst.auth.getCurrentUser();
                                if (user != null) {
                                    UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                            .setDisplayName(username)
                                            .build();
                                    user.updateProfile(profileUpdates);
                                }

                                Bundle bundle = new Bundle();
                                bundle.putString("username_key", "Alex");
                                bundle.putInt("user_id", 42);

                                TeamMakerFragment fragmentB = new TeamMakerFragment();
                                fragmentB.setArguments(bundle);

                                getParentFragmentManager().beginTransaction()
                                        .replace(R.id.fragmentContainer, fragmentB)
                                        .addToBackStack(null)
                                        .commit();
                            } else {
                                Log.w(TAG, "createUserWithEmail:failure", task.getException());
                                String errorMsg = task.getException() != null
                                        ? task.getException().getMessage()
                                        : "Account creation failed.";
                                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show();
                            }
                        });
            });
        }
    }
}
