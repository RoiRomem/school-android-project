package com.example.proscouter;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.proscouter.activities.authentication.AuthActivity;
import com.example.proscouter.firebase.fbconst;

public class MainActivity extends AppCompatActivity {

    private static final String STATE_SELECTED_TAB = "selected_tab";

    private NavTab currentTab = NavTab.HOME;
    private ProScoutBottomNavView bottomNavView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (fbconst.auth.getCurrentUser() == null) {
            startActivity(new Intent(MainActivity.this, AuthActivity.class));
            finish();
            return;
        }
        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainRoot), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bottomNavView = findViewById(R.id.bottomNavView);

        if (savedInstanceState != null) {
            String savedName = savedInstanceState.getString(STATE_SELECTED_TAB, NavTab.HOME.name());
            try {
                currentTab = NavTab.valueOf(savedName);
            } catch (IllegalArgumentException e) {
                currentTab = NavTab.HOME;
            }
        } else {
            currentTab = NavTab.HOME;
        }

        bottomNavView.setSelectedTab(currentTab);
        showTab(currentTab);

        bottomNavView.setOnTabSelectedListener(tab -> {
            currentTab = tab;
            showTab(tab);
        });
    }

    public void navigateToTab(@NonNull NavTab tab) {
        if (bottomNavView != null) {
            bottomNavView.setSelectedTab(tab);
        }
        currentTab = tab;
        showTab(tab);
    }

    private void showTab(@NonNull NavTab targetTab) {
        FragmentManager fm = getSupportFragmentManager();
        fm.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        FragmentTransaction transaction = fm.beginTransaction();

        Fragment targetFragment = fm.findFragmentByTag(targetTab.getTag());

        for (Fragment existing : fm.getFragments()) {
            if (existing != null && existing != targetFragment) {
                transaction.hide(existing);
            }
        }

        if (targetFragment == null) {
            transaction.add(R.id.fragmentContainer, targetTab.createFragment(), targetTab.getTag());
        } else {
            transaction.show(targetFragment);
        }

        transaction.commit();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_SELECTED_TAB, currentTab.name());
    }
}
