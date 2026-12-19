package com.example.proscouter;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.proscouter.R;

import java.util.EnumMap;
import java.util.Map;

public class ProScoutBottomNavView extends LinearLayout {

    public interface OnTabSelectedListener {
        void onTabSelected(@NonNull NavTab tab);
        default void onTabReselected(@NonNull NavTab tab) {}
    }

    private final Map<NavTab, View> tabViews = new EnumMap<>(NavTab.class);
    private NavTab selectedTab = NavTab.HOME;
    private OnTabSelectedListener listener;

    public ProScoutBottomNavView(Context context) {
        super(context);
        init(context);
    }

    public ProScoutBottomNavView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ProScoutBottomNavView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setOrientation(HORIZONTAL);
        setBaselineAligned(false);
        setBackgroundColor(ContextCompat.getColor(context, R.color.nav_bar_background));

        int horizontalPad = dpToPx(9);
        int verticalPad = dpToPx(10);
        setPadding(horizontalPad, verticalPad, horizontalPad, verticalPad);

        LayoutInflater inflater = LayoutInflater.from(context);

        for (NavTab tab : NavTab.values()) {
            View itemView = inflater.inflate(R.layout.view_bottom_nav_item, this, false);
            ImageView icon = itemView.findViewById(R.id.ivNavIcon);
            TextView label = itemView.findViewById(R.id.tvNavLabel);

            icon.setImageResource(tab.getIconRes());
            label.setText(tab.getLabel());
            itemView.setContentDescription(tab.getLabel());

            itemView.setOnClickListener(v -> selectTab(tab, true));

            tabViews.put(tab, itemView);
            addView(itemView);
        }

        updateSelectionUI();
    }

    public void setOnTabSelectedListener(@Nullable OnTabSelectedListener listener) {
        this.listener = listener;
    }

    public void setSelectedTab(@NonNull NavTab tab) {
        selectTab(tab, false);
    }

    @NonNull
    public NavTab getSelectedTab() {
        return selectedTab;
    }

    private void selectTab(@NonNull NavTab tab, boolean notifyListener) {
        if (tab == selectedTab) {
            if (notifyListener && listener != null) {
                listener.onTabReselected(tab);
            }
            return;
        }

        selectedTab = tab;
        updateSelectionUI();

        if (notifyListener && listener != null) {
            listener.onTabSelected(tab);
        }
    }

    private void updateSelectionUI() {
        for (Map.Entry<NavTab, View> entry : tabViews.entrySet()) {
            boolean isSelected = entry.getKey() == selectedTab;
            View itemView = entry.getValue();

            // Propagates selected state to bg_nav_item, ImageView, and TextView
            itemView.setSelected(isSelected);

            TextView label = itemView.findViewById(R.id.tvNavLabel);
            label.setTypeface(null, isSelected ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}