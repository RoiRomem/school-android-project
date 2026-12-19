package com.example.proscouter.activities.authentication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.proscouter.MainActivity;
import com.example.proscouter.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.SetOptions;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class TeamMakerFragment extends Fragment {
    private TextInputEditText etTeamNum, etPasskey, etPasskeyConf;
    private TextView tvConfirmPasskeyLabel;
    private TextInputLayout tilConfirmPasskey;
    private MaterialButton btCreateTeam;
    private MaterialSwitch switchCreateTeam;

    private FirebaseUser currentUser;
    private FirebaseFirestore db;

    private static final String ARG_USERNAME = "username";
    private String username;

    public TeamMakerFragment() {
        // Required empty public constructor
    }

    public static TeamMakerFragment newInstance(String username) {
        TeamMakerFragment fragment = new TeamMakerFragment();
        Bundle args = new Bundle();
        args.putString(ARG_USERNAME, username);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            username = getArguments().getString(ARG_USERNAME);
        }
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        db = FirebaseFirestore.getInstance();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_team_maker, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        etTeamNum = view.findViewById(R.id.etTeamNumber);
        etPasskey = view.findViewById(R.id.etTeamPasskey);
        etPasskeyConf = view.findViewById(R.id.etConfirmPasskey);
        tvConfirmPasskeyLabel = view.findViewById(R.id.tvConfirmPasskeyLabel);
        tilConfirmPasskey = view.findViewById(R.id.tilConfirmPasskey);
        btCreateTeam = view.findViewById(R.id.btnCreateTeam);
        switchCreateTeam = view.findViewById(R.id.switchCreateTeam);

        if (switchCreateTeam != null) {
            updateConfirmPasskeyVisibility(switchCreateTeam.isChecked());
            switchCreateTeam.setOnCheckedChangeListener((buttonView, isChecked) ->
                    updateConfirmPasskeyVisibility(isChecked));
        }

        btCreateTeam.setOnClickListener(v -> {
            if (currentUser == null) {
                Toast.makeText(requireContext(), "User not authenticated", Toast.LENGTH_SHORT).show();
                return;
            }

            String teamNumStr = etTeamNum.getText() != null ? etTeamNum.getText().toString().trim() : "";
            String passkey = etPasskey.getText() != null ? etPasskey.getText().toString() : "";
            String passConf = etPasskeyConf.getText() != null ? etPasskeyConf.getText().toString() : "";

            int teamNum;
            try {
                teamNum = Integer.parseInt(teamNumStr);
            } catch (NumberFormatException e) {
                etTeamNum.setError("Please enter a valid team number");
                etTeamNum.requestFocus();
                return;
            }

            if (passkey.isEmpty()) {
                etPasskey.setError("Passkey is required");
                etPasskey.requestFocus();
                return;
            }

            boolean isCreating = switchCreateTeam == null || switchCreateTeam.isChecked();

            if (isCreating) {
                if (!passkey.equals(passConf)) {
                    etPasskeyConf.setError("Passkeys do not match");
                    etPasskeyConf.requestFocus();
                    return;
                }
                createTeam(teamNum, passkey);
            } else {
                joinTeam(teamNum, passkey);
            }
        });
    }

    private void updateConfirmPasskeyVisibility(boolean isCreating) {
        int visibility = isCreating ? View.VISIBLE : View.GONE;
        if (tvConfirmPasskeyLabel != null) {
            tvConfirmPasskeyLabel.setVisibility(visibility);
        }
        if (tilConfirmPasskey != null) {
            tilConfirmPasskey.setVisibility(visibility);
        }
        btCreateTeam.setText(isCreating ? "Create Team" : "Join Team");
    }

    public void joinTeam(int teamNum, String teamPasskey) {
        if (currentUser == null) return;

        String uid = currentUser.getUid();
        String teamId = String.valueOf(teamNum);
        DocumentReference teamRef = db.collection("teams").document(teamId);
        DocumentReference userRef = db.collection("users").document(uid);

        btCreateTeam.setEnabled(false);

        db.runTransaction(transaction -> {
            DocumentSnapshot teamSnap = transaction.get(teamRef);

            if (!teamSnap.exists()) {
                throw new FirebaseFirestoreException(
                        "Team #" + teamNum + " does not exist",
                        FirebaseFirestoreException.Code.NOT_FOUND
                );
            }

            String storedHash = teamSnap.getString("passkeyHash");
            String storedSalt = teamSnap.getString("passkeySalt");
            String enteredHash = hashPasskey(teamPasskey, storedSalt);

            if (storedHash == null || enteredHash == null || !MessageDigest.isEqual(
                    storedHash.getBytes(StandardCharsets.UTF_8),
                    enteredHash.getBytes(StandardCharsets.UTF_8))) {
                throw new FirebaseFirestoreException(
                        "Incorrect team passkey",
                        FirebaseFirestoreException.Code.PERMISSION_DENIED
                );
            }

            // 1. Add user's UID to the team's memberUids array
            transaction.update(teamRef, "memberUids", FieldValue.arrayUnion(uid));

            // 2. Save username and teamNumber under users/{uid}
            transaction.set(userRef, buildUserPayload(uid, teamNum), SetOptions.merge());

            return null;
        }).addOnSuccessListener(aVoid -> {
            btCreateTeam.setEnabled(true);
            Toast.makeText(requireContext(), "Joined Team #" + teamNum, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(requireContext(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }).addOnFailureListener(e -> {
            btCreateTeam.setEnabled(true);
            Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    public void createTeam(int teamNum, String teamPasskey) {
        if (currentUser == null) return;

        String uid = currentUser.getUid();
        String teamId = String.valueOf(teamNum);
        DocumentReference teamRef = db.collection("teams").document(teamId);
        DocumentReference userRef = db.collection("users").document(uid);

        String salt = generateSalt();
        String passkeyHash = hashPasskey(teamPasskey, salt);
        if (passkeyHash == null) {
            Toast.makeText(requireContext(), "Error hashing passkey", Toast.LENGTH_SHORT).show();
            return;
        }

        btCreateTeam.setEnabled(false);

        db.runTransaction(transaction -> {
            DocumentSnapshot teamSnap = transaction.get(teamRef);

            if (teamSnap.exists()) {
                throw new FirebaseFirestoreException(
                        "Team #" + teamNum + " is already registered",
                        FirebaseFirestoreException.Code.ALREADY_EXISTS
                );
            }

            // 1. Create team document with salted SHA-256 passkey hash
            Map<String, Object> teamData = new HashMap<>();
            teamData.put("teamNumber", teamNum);
            teamData.put("passkeyHash", passkeyHash);
            teamData.put("passkeySalt", salt);
            teamData.put("ownerUid", uid);
            teamData.put("memberUids", Collections.singletonList(uid));
            teamData.put("createdAt", System.currentTimeMillis());
            transaction.set(teamRef, teamData);

            // 2. Save username and teamNumber under users/{uid}
            transaction.set(userRef, buildUserPayload(uid, teamNum), SetOptions.merge());

            return null;
        }).addOnSuccessListener(aVoid -> {
            btCreateTeam.setEnabled(true);
            Toast.makeText(requireContext(), "Created Team #" + teamNum, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(requireContext(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }).addOnFailureListener(e -> {
            btCreateTeam.setEnabled(true);
            Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private Map<String, Object> buildUserPayload(String uid, int teamNum) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("uid", uid);
        userData.put("teamNumber", teamNum);
        if (username != null && !username.trim().isEmpty()) {
            userData.put("username", username.trim());
        }
        return userData;
    }

    private String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.encodeToString(salt, Base64.NO_WRAP);
    }

    @Nullable
    private String hashPasskey(String passkey, @Nullable String salt) {
        if (passkey == null || salt == null) return null;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(Base64.decode(salt, Base64.NO_WRAP));
            byte[] hashBytes = digest.digest(passkey.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(hashBytes, Base64.NO_WRAP);
        } catch (NoSuchAlgorithmException | IllegalArgumentException e) {
            return null;
        }
    }
}