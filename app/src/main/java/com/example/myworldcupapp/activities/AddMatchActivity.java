package com.example.myworldcupapp.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myworldcupapp.databinding.ActivityAddMatchBinding;
import com.example.myworldcupapp.models.Match;
import com.google.firebase.firestore.FirebaseFirestore;

public class AddMatchActivity extends AppCompatActivity {

    private ActivityAddMatchBinding binding;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddMatchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();

        binding.saveMatchBtn.setOnClickListener(v -> {
            String team1 = binding.team1Et.getText().toString().trim();
            String team2 = binding.team2Et.getText().toString().trim();
            String score = binding.scoreEt.getText().toString().trim();
            String date = binding.dateEt.getText().toString().trim();

            if (team1.isEmpty() || team2.isEmpty() || score.isEmpty() || date.isEmpty()) {
                Toast.makeText(AddMatchActivity.this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            } else {
                // Создаем новый объект матча
                Match newMatch = new Match(team1, team2, score, date);

                // Добавляем его в базу данных Firebase
                db.collection("Matches").add(newMatch)
                        .addOnSuccessListener(documentReference -> {
                            Toast.makeText(AddMatchActivity.this, "Матч успешно добавлен!", Toast.LENGTH_SHORT).show();
                            finish(); // Закрываем экран и возвращаемся к списку
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(AddMatchActivity.this, "Ошибка сохранения: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }
}