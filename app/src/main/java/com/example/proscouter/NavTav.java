package com.example.proscouter;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.proscouter.R;
import com.example.proscouter.ui.fragments.AiStrategyFragment;
import com.example.proscouter.ui.fragments.HomeFragment;
import com.example.proscouter.ui.fragments.ScoutingFormsFragment;
import com.example.proscouter.ui.fragments.SettingsFragment;
import com.example.proscouter.ui.fragments.TbaDataFragment;

public enum NavTab {
    SCOUTING("tab_scouting", "Scouting forms", R.drawable.ic_nav_scouting) {
        @NonNull
        @Override
        public Fragment createFragment() {
            return new ScoutingFormsFragment();
        }
    },
    TBA_DATA("tab_tba", "TBA data", R.drawable.ic_nav_tba) {
        @NonNull
        @Override
        public Fragment createFragment() {
            return new TbaDataFragment();
        }
    },
    HOME("tab_home", "Home", R.drawable.ic_nav_home) {
        @NonNull
        @Override
        public Fragment createFragment() {
            return new HomeFragment();
        }
    },
    AI_STRATEGY("tab_ai", "AI strategy", R.drawable.ic_nav_ai) {
        @NonNull
        @Override
        public Fragment createFragment() {
            return new AiStrategyFragment();
        }
    },
    SETTINGS("tab_settings", "Settings", R.drawable.ic_nav_settings) {
        @NonNull
        @Override
        public Fragment createFragment() {
            return new SettingsFragment();
        }
    };

    private final String tag;
    private final String label;
    private final int iconRes;

    NavTab(String tag, String label, @DrawableRes int iconRes) {
        this.tag = tag;
        this.label = label;
        this.iconRes = iconRes;
    }

    public String getTag() {
        return tag;
    }

    public String getLabel() {
        return label;
    }

    @DrawableRes
    public int getIconRes() {
        return iconRes;
    }

    @NonNull
    public abstract Fragment createFragment();
}