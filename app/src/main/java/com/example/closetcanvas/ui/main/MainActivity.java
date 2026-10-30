package com.example.closetcanvas.ui.main;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.closetcanvas.R;
import com.example.closetcanvas.ui.homes.HomesFragment;
import com.example.closetcanvas.ui.outfits.OutfitsFragment;
import com.example.closetcanvas.ui.style.StyleFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_navigation);

        // Load HomesFragment on cold start
        if (savedInstanceState == null) {
            loadFragment(new HomesFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment targetFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_homes) {
                targetFragment = new HomesFragment();
            } else if (itemId == R.id.nav_style) {
                targetFragment = new StyleFragment();
            } else if (itemId == R.id.nav_outfits) {
                targetFragment = new OutfitsFragment();
            }

            if (targetFragment != null) {
                loadFragment(targetFragment);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
