package com.example.campusfind.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusfind.R;
import com.example.campusfind.model.CampusItem;

import java.io.File;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView Adapter displaying Lost & Found item cards with photo thumbnail,
 * status badge, campus location, category, and date.
 */
public class CampusItemAdapter extends RecyclerView.Adapter<CampusItemAdapter.ItemViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(CampusItem item);
    }

    private final Context context;
    private List<CampusItem> items;
    private final OnItemClickListener listener;

    public CampusItemAdapter(Context context, List<CampusItem> items, OnItemClickListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    public void updateList(List<CampusItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_campus_post, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        CampusItem item = items.get(position);

        holder.tvTitle.setText(item.getTitle());
        holder.tvMeta.setText(String.format(Locale.getDefault(), "%s  •  %s",
                item.getCategory(), item.getDate()));
        holder.tvLocation.setText(item.getLocation());

        // Status pill styling
        String status = item.getDisplayStatus();
        holder.tvBadge.setText(status);
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setCornerRadius(20f);
        if (item.isClaimed()) {
            pillBg.setColor(Color.parseColor("#607D8B"));
        } else if ("Found".equalsIgnoreCase(item.getType())) {
            pillBg.setColor(Color.parseColor("#2E7D32"));
        } else {
            pillBg.setColor(Color.parseColor("#C62828"));
        }
        holder.tvBadge.setBackground(pillBg);

        // Load saved photo if available, otherwise show fallback icon
        String photoPath = item.getPhotoPath();
        if (photoPath != null && !photoPath.isEmpty()) {
            File file = new File(photoPath);
            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                if (bitmap != null) {
                    holder.ivPhoto.setImageBitmap(bitmap);
                    holder.ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    holder.ivPhoto.setPadding(0, 0, 0, 0);
                } else {
                    setPlaceholder(holder.ivPhoto);
                }
            } else {
                setPlaceholder(holder.ivPhoto);
            }
        } else {
            setPlaceholder(holder.ivPhoto);
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    private void setPlaceholder(ImageView iv) {
        iv.setImageResource(R.drawable.ic_search_box);
        iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        iv.setPadding(24, 24, 24, 24);
    }

    @Override
    public int getItemCount() {
        return items == null ? 0 : items.size();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        TextView tvBadge;
        TextView tvTitle;
        TextView tvLocation;
        TextView tvMeta;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivItemPhoto);
            tvBadge = itemView.findViewById(R.id.tvStatusBadge);
            tvTitle = itemView.findViewById(R.id.tvItemTitle);
            tvLocation = itemView.findViewById(R.id.tvItemLocation);
            tvMeta = itemView.findViewById(R.id.tvItemMeta);
        }
    }
}
