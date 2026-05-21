package com.hafsa.applicationdevoyage.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hafsa.applicationdevoyage.R;
import com.hafsa.applicationdevoyage.models.ChatMessage;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_USER      = 0;
    private static final int TYPE_ASSISTANT = 1;

    private final List<ChatMessage> messages;

    public ChatAdapter(List<ChatMessage> messages) {
        this.messages = messages;
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).getRole() == ChatMessage.Role.USER
                ? TYPE_USER : TYPE_ASSISTANT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_USER) {
            View view = inflater.inflate(R.layout.item_message_user, parent, false);
            return new UserViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_message_bot, parent, false);
            return new BotViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage msg = messages.get(position);
        if (holder instanceof UserViewHolder) {
            ((UserViewHolder) holder).tvMessage.setText(msg.getContent());
        } else if (holder instanceof BotViewHolder) {
            BotViewHolder botHolder = (BotViewHolder) holder;
            if (msg.isLoading()) {
                botHolder.tvMessage.setVisibility(View.GONE);
                botHolder.progressBar.setVisibility(View.VISIBLE);
            } else {
                botHolder.tvMessage.setVisibility(View.VISIBLE);
                botHolder.progressBar.setVisibility(View.GONE);
                botHolder.tvMessage.setText(msg.getContent());
            }
        }
    }

    @Override
    public int getItemCount() { return messages.size(); }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage;
        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tv_message_user);
        }
    }

    static class BotViewHolder extends RecyclerView.ViewHolder {
        TextView    tvMessage;
        ProgressBar progressBar;
        BotViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage   = itemView.findViewById(R.id.tv_message_bot);
            progressBar = itemView.findViewById(R.id.progress_bot);
        }
    }
}