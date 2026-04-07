package com.example.myworldcupapp.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myworldcupapp.R;
import com.example.myworldcupapp.models.Match;

import java.util.List;

public class MatchAdapter extends RecyclerView.Adapter<MatchAdapter.MatchViewHolder> {

    private List<Match> matchList;
    private OnMatchLongClickListener listener;

    // Создаем интерфейс для передачи клика в MainActivity
    public interface OnMatchLongClickListener {
        void onMatchLongClick(Match match);
    }

    // Обновленный конструктор
    public MatchAdapter(List<Match> matchList, OnMatchLongClickListener listener) {
        this.matchList = matchList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_match, parent, false);
        return new MatchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchViewHolder holder, int position) {
        Match match = matchList.get(position);
        holder.team1Tv.setText(match.getTeam1());
        holder.team2Tv.setText(match.getTeam2());
        holder.scoreTv.setText(match.getScore());
        holder.dateTv.setText(match.getDate());

        // ЛОГИКА РАСКРАСКИ ПОБЕДИТЕЛЕЙ
        String scoreStr = match.getScore().replace(" ", ""); // Убираем пробелы, если они есть
        String[] parts = scoreStr.split(":"); // Разделяем по двоеточию

        if (parts.length == 2) {
            try {
                int score1 = Integer.parseInt(parts[0]);
                int score2 = Integer.parseInt(parts[1]);

                if (score1 > score2) {
                    holder.team1Tv.setTextColor(Color.parseColor("#4CAF50")); // Зеленый для 1-й команды
                    holder.team2Tv.setTextColor(Color.parseColor("#F44336")); // Красный для 2-й
                } else if (score2 > score1) {
                    holder.team1Tv.setTextColor(Color.parseColor("#F44336")); // Красный для 1-й
                    holder.team2Tv.setTextColor(Color.parseColor("#4CAF50")); // Зеленый для 2-й
                } else {
                    // Ничья
                    holder.team1Tv.setTextColor(Color.BLACK);
                    holder.team2Tv.setTextColor(Color.BLACK);
                }
            } catch (NumberFormatException e) {
                // Если счет еще не введен (например "-:-")
                holder.team1Tv.setTextColor(Color.BLACK);
                holder.team2Tv.setTextColor(Color.BLACK);
            }
        } else {
            holder.team1Tv.setTextColor(Color.BLACK);
            holder.team2Tv.setTextColor(Color.BLACK);
        }

        // Обработка ДОЛГОГО нажатия на карточку матча
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onMatchLongClick(match);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return matchList.size();
    }

    public static class MatchViewHolder extends RecyclerView.ViewHolder {
        TextView team1Tv, team2Tv, scoreTv, dateTv;

        public MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            team1Tv = itemView.findViewById(R.id.team1Tv);
            team2Tv = itemView.findViewById(R.id.team2Tv);
            scoreTv = itemView.findViewById(R.id.scoreTv);
            dateTv = itemView.findViewById(R.id.dateTv);
        }
    }
}