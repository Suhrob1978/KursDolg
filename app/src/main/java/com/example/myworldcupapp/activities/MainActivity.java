package com.example.myworldcupapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myworldcupapp.R;
import com.example.myworldcupapp.adapters.MatchAdapter;
import com.example.myworldcupapp.databinding.ActivityMainBinding;
import com.example.myworldcupapp.models.Match;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private MatchAdapter adapter;
    private List<Match> matchList;
    private boolean isAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        matchList = new ArrayList<>();

        binding.matchesRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Настройка адаптера с логикой удаления для админа
        adapter = new MatchAdapter(matchList, match -> {
            if (isAdmin) {
                new android.app.AlertDialog.Builder(MainActivity.this)
                        .setTitle("Удаление")
                        .setMessage("Удалить этот матч?")
                        .setPositiveButton("Да", (dialog, which) -> {
                            db.collection("Matches").document(match.getId()).delete();
                        })
                        .setNegativeButton("Нет", null)
                        .show();
            }
        });
        binding.matchesRecyclerView.setAdapter(adapter);

        loadMatches();
        checkUserRole();

        binding.addMatchFab.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddMatchActivity.class));
        });
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        android.view.MenuItem logoutItem = menu.findItem(R.id.action_logout);
        if (logoutItem != null && logoutItem.getIcon() != null) {
            // Принудительно красим её в белый цвет
            logoutItem.getIcon().setColorFilter(android.graphics.Color.WHITE, android.graphics.PorterDuff.Mode.SRC_IN);
        }

        return true;

    }
    @Override
    public boolean onOptionsItemSelected(@NonNull android.view.MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            // Выход из аккаунта Firebase
            auth.signOut();

            // Переход на экран входа
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);

            // Закрываем MainActivity, чтобы нельзя было вернуться назад кнопкой "Назад"
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadMatches() {
        db.collection("Matches").addSnapshotListener((value, error) -> {
            if (error != null) return;
            if (value != null) {
                matchList.clear();
                for (DocumentSnapshot doc : value.getDocuments()) {
                    Match match = doc.toObject(Match.class);
                    if (match != null) {
                        match.setId(doc.getId());
                        matchList.add(match);
                    }
                }
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void checkUserRole() {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) return;

        // Временно показываем кнопку всем
        isAdmin = true;
        binding.addMatchFab.setVisibility(View.VISIBLE);
    }

}