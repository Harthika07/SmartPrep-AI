package com.smartprep.ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.auth.FirebaseAuth;
import com.smartprep.ai.R;
import com.smartprep.ai.databinding.ActivityMainBinding;
import com.smartprep.ai.fragments.AnalyticsFragment;
import com.smartprep.ai.fragments.FocusFragment;
import com.smartprep.ai.fragments.HomeFragment;
import com.smartprep.ai.fragments.PlacementFragment;
import com.smartprep.ai.fragments.PlannerFragment;

public class MainActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        binding.bottomNavigation.setOnItemSelectedListener(this);

        if (savedInstanceState == null) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
            loadFragment(new HomeFragment());
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        Fragment fragment;
        int itemId = item.getItemId();
        if (itemId == R.id.nav_home) {
            fragment = new HomeFragment();
        } else if (itemId == R.id.nav_planner) {
            fragment = new PlannerFragment();
        } else if (itemId == R.id.nav_placement) {
            fragment = new PlacementFragment();
        } else if (itemId == R.id.nav_focus) {
            fragment = new FocusFragment();
        } else if (itemId == R.id.nav_analytics) {
            fragment = new AnalyticsFragment();
        } else {
            return false;
        }
        loadFragment(fragment);
        return true;
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
