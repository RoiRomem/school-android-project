package com.example.proscouter.repositories;

import com.example.proscouter.models.User;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class TeamRepository {
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    public TeamRepository() {
        this.db = FirebaseFirestore.getInstance();
        this.auth = FirebaseAuth.getInstance();
    }

    public Task<DocumentSnapshot> getCurrentUserProfile() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            return null;
        }
        return db.collection("users").document(user.getUid()).get();
    }

    public Task<Void> saveUserProfile(User user) {
        return db.collection("users").document(user.getUid()).set(user);
    }

    public Task<DocumentSnapshot> getTeamDocument(int teamNumber) {
        return db.collection("teams").document(String.valueOf(teamNumber)).get();
    }
}
