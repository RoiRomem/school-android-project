package com.example.proscouter.activities.authentication;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.proscouter.MainActivity;
import com.example.proscouter.R;
import com.example.proscouter.firebase.fbconst;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseUser;

public class AuthActivity extends AppCompatActivity {

    private TabLayout tabLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        if (fbconst.auth.getCurrentUser() != null) {
            Intent intent = new Intent(AuthActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }

        tabLayout = findViewById(R.id.tabLayoutAuth);

        TabLayout tabLayoutAuth = findViewById(R.id.tabLayoutAuth);
        tabLayoutAuth.addTab(tabLayoutAuth.newTab().setText(R.string.tab_log_in));
        tabLayoutAuth.addTab(tabLayoutAuth.newTab().setText(R.string.tab_sign_up));

        if (savedInstanceState == null) {
            replaceFragment(new LoginFragment());
        } else if (getSupportFragmentManager().findFragmentById(R.id.fragmentContainer) instanceof SignUpFragment) {
            TabLayout.Tab signUpTab = tabLayout.getTabAt(1);
            if (signUpTab != null) {
                signUpTab.select();
            }
        }

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(@NonNull TabLayout.Tab tab) {
                Fragment targetFragment = (tab.getPosition() == 1)
                        ? new SignUpFragment()
                        : new LoginFragment();
                replaceFragment(targetFragment);
            }

            @Override
            public void onTabUnselected(@NonNull TabLayout.Tab tab) {
                // No-op
            }

            @Override
            public void onTabReselected(@NonNull TabLayout.Tab tab) {
                // No-op
            }
        });
    }

    public void switchToLoginTab() {
        TabLayout.Tab loginTab = tabLayout.getTabAt(0);
        if (loginTab != null && !loginTab.isSelected()) {
            loginTab.select();
        }
    }

    private void replaceFragment(@NonNull Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}