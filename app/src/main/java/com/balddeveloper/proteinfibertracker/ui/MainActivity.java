package com.balddeveloper.proteinfibertracker.ui;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.balddeveloper.proteinfibertracker.R;
import com.balddeveloper.proteinfibertracker.ui.foods.FoodsFragment;
import com.balddeveloper.proteinfibertracker.ui.history.HistoryFragment;
import com.balddeveloper.proteinfibertracker.ui.today.LogFragment;

/** Hosts the bottom-tab navigation; future modules (Water, Exercise) add a menu item and a fragment here. */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_root), (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        BottomNavigationView navigation = findViewById(R.id.bottom_navigation);
        navigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_foods) {
                showFragment(new FoodsFragment());
            } else if (id == R.id.nav_today) {
                showFragment(new LogFragment());
            } else if (id == R.id.nav_history) {
                showFragment(new HistoryFragment());
            } else {
                return false;
            }
            return true;
        });

        // Fragment state is restored automatically after rotation; only seed the first launch.
        if (savedInstanceState == null) {
            navigation.setSelectedItemId(R.id.nav_foods);
        }
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
