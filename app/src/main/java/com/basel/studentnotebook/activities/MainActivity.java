package com.basel.studentnotebook.activities;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.fragments.HomeFragment;
import com.basel.studentnotebook.fragments.ProfileFragment;
import com.basel.studentnotebook.fragments.SubjectsFragment;
import com.basel.studentnotebook.fragments.TasksFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    showFragment(new HomeFragment());
                } else if (id == R.id.nav_subjects) {
                    showFragment(new SubjectsFragment());
                } else if (id == R.id.nav_tasks) {
                    showFragment(new TasksFragment());
                } else {
                    showFragment(new ProfileFragment());
                }
                return true;
            }
        });

        if (savedInstanceState == null) {
            showFragment(new HomeFragment());
        }
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
