package com.hafsa.applicationdevoyage.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.hafsa.applicationdevoyage.R;
import com.hafsa.applicationdevoyage.models.Destination;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DestinationAdapter extends RecyclerView.Adapter<DestinationAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Destination destination);
    }

    private final Context context;
    private List<Destination> destinations;
    private OnItemClickListener listener;

    public DestinationAdapter(Context context, List<Destination> destinations) {
        this.context      = context;
        this.destinations = new ArrayList<>(destinations);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void updateList(List<Destination> newList) {
        this.destinations = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_destination, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Destination dest = destinations.get(position);

        holder.tvName.setText(dest.getName());
        holder.tvCountry.setText(dest.getCountry());
        holder.chipCategory.setText(dest.getCategory());
        holder.tvRating.setText(String.format(Locale.getDefault(), "%.1f", dest.getRating()));

        // Appliquer des couleurs dynamiques selon la catégorie
        setCategoryStyle(holder.chipCategory, dest.getCategory());

        if (dest.getImageUrl() != null && !dest.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(dest.getImageUrl())
                    .placeholder(R.drawable.bg_travel_gradient)
                    .centerCrop()
                    .into(holder.ivImage);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(dest);
        });
    }

    private void setCategoryStyle(Chip chip, String category) {
        int bgColor, textColor;
        if (category == null) category = "";
        
        switch (category.toLowerCase()) {
            case "ville":
                bgColor = R.color.cat_city_bg;
                textColor = R.color.cat_city_text;
                break;
            case "plage":
                bgColor = R.color.cat_beach_bg;
                textColor = R.color.cat_beach_text;
                break;
            case "montagne":
                bgColor = R.color.cat_mountain_bg;
                textColor = R.color.cat_mountain_text;
                break;
            case "désert":
            case "desert":
                bgColor = R.color.cat_desert_bg;
                textColor = R.color.cat_desert_text;
                break;
            default:
                bgColor = R.color.primary_light;
                textColor = R.color.primary;
                break;
        }
        chip.setChipBackgroundColor(ColorStateList.valueOf(ContextCompat.getColor(context, bgColor)));
        chip.setTextColor(ContextCompat.getColor(context, textColor));
    }

    @Override
    public int getItemCount() { return destinations.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView  tvName, tvCountry, tvRating;
        Chip      chipCategory;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage      = itemView.findViewById(R.id.iv_destination_image);
            tvName       = itemView.findViewById(R.id.tv_destination_name);
            tvCountry    = itemView.findViewById(R.id.tv_destination_country);
            chipCategory = itemView.findViewById(R.id.chip_category_tag);
            tvRating     = itemView.findViewById(R.id.tv_destination_rating);
        }
    }
}