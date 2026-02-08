package com.example.sudokuproject2026;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import android.content.Intent;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.tabs.TabLayout;

public class MainActivity2 extends AppCompatActivity {

    private TabLayout tabLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        // Initialize TabLayout - THIS IS IMPORTANT!
        tabLayout = findViewById(R.id.tabLayout);
        // Check if tabLayout exists
        if (tabLayout == null) {
            return;
        }

        // Add tabs
        tabLayout.addTab(tabLayout.newTab().setText("Settings"));
        tabLayout.addTab(tabLayout.newTab().setText("Games"));
        tabLayout.addTab(tabLayout.newTab().setText("Personal"));
        tabLayout.addTab(tabLayout.newTab().setText("Global"));

        // Set default tab to Games (index 1)
        if (tabLayout.getTabAt(1) != null) {
            tabLayout.getTabAt(1).select();
        }

        // Load default fragment (GameFragment)
        loadFragment(new GameOptionFragment());

        // Tab selection listener
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                Fragment fragment = null;

                switch (tab.getPosition()) {
                    case 0:
                        fragment = new SettingsFragment();
                        break;
                    case 1:
                        fragment = new GameOptionFragment();
                        break;
                    case 2:
                        fragment = new PersonalBestScoursFragment();
                        break;
                    case 3:
                        fragment = new GlobalBestScoursFragment();
                        break;
                }

                if (fragment != null) {
                    loadFragment(fragment);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                // Optional: handle tab unselection
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                // Optional: handle tab reselection
            }
        });
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragmentContainer, fragment);
        fragmentTransaction.commit();
    }
}