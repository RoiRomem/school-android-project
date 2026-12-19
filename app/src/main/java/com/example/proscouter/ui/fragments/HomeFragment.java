package com.example.proscouter.ui.fragments;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.proscouter.MainActivity;
import com.example.proscouter.NavTab;
import com.example.proscouter.R;

public class HomeFragment extends Fragment {
    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        bindNavClick(view.findViewById(R.id.btnStartScouting), NavTab.SCOUTING);
        bindNavClick(view.findViewById(R.id.rowScouting), NavTab.SCOUTING);
        bindNavClick(view.findViewById(R.id.rowTbaData), NavTab.TBA_DATA);
        bindNavClick(view.findViewById(R.id.rowAiStrategy), NavTab.AI_STRATEGY);
        bindNavClick(view.findViewById(R.id.rowSettings), NavTab.SETTINGS);
    }

    private void bindNavClick(@Nullable View target, @NonNull NavTab tab) {
        if (target == null) return;
        target.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(tab);
            }
        });
    }
}
