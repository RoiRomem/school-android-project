package com.example.proscouter.ui.fragments;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.proscouter.R;
import com.example.proscouter.repositories.TeamRepository;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;

/**
 * Owner-only hub for choosing between filling a scouting form
 * or creating/editing a custom team form. Non-owners are sent
 * directly to {@link ScoutingFormsFragment}.
 */
public class ScoutingFormsHubFragment extends Fragment {

    public ScoutingFormsHubFragment() {
        super(R.layout.fragment_scouting_forms_hub);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View cardFill = view.findViewById(R.id.cardFillForm);
        View cardCreate = view.findViewById(R.id.cardCreateForm);

        cardFill.setOnClickListener(v -> openFragment(new ScoutingFormsFragment()));
        cardCreate.setOnClickListener(v -> openFragment(new CreateFormFragment()));

        enforceOwnerAccess();
    }

    private void enforceOwnerAccess() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            openFragmentNoBackStack(new ScoutingFormsFragment());
            return;
        }
        String currentUid = currentUser.getUid();

        TeamRepository teamRepo = new TeamRepository();
        Task<DocumentSnapshot> profileTask = teamRepo.getCurrentUserProfile();
        if (profileTask == null) {
            openFragmentNoBackStack(new ScoutingFormsFragment());
            return;
        }
        profileTask.addOnSuccessListener(userDoc -> {
            if (!isAdded()) return;
            Long teamNumber = userDoc.getLong("teamNumber");
            if (teamNumber == null) {
                openFragmentNoBackStack(new ScoutingFormsFragment());
                return;
            }
            teamRepo.getTeamDocument(teamNumber.intValue())
                    .addOnSuccessListener(teamDoc -> {
                        if (!isAdded()) return;
                        String ownerUid = teamDoc.getString("ownerUid");
                        boolean isOwner = currentUid.equals(ownerUid);
                        if (!isOwner) {
                            openFragmentNoBackStack(new ScoutingFormsFragment());
                        }
                    })
                    .addOnFailureListener(e -> {
                        if (!isAdded()) return;
                        openFragmentNoBackStack(new ScoutingFormsFragment());
                    });
        }).addOnFailureListener(e -> {
            if (!isAdded()) return;
            openFragmentNoBackStack(new ScoutingFormsFragment());
        });
    }

    private void openFragment(@NonNull Fragment fragment) {
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit();
    }

    private void openFragmentNoBackStack(@NonNull Fragment fragment) {
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment, com.example.proscouter.NavTab.SCOUTING.getTag())
                .commit();
    }
}
