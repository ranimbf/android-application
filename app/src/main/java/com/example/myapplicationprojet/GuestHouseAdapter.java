package com.example.myapplicationprojet;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

public class GuestHouseAdapter extends ListAdapter<GuestHouse, GuestHouseAdapter.GuestHouseViewHolder> {

    private OnItemClickListener listener;
    private OnDeleteClickListener deleteListener;
    private OnFavoriteClickListener favoriteListener;

    public GuestHouseAdapter() {
        super(new DiffUtil.ItemCallback<GuestHouse>() {
            @Override
            public boolean areItemsTheSame(@NonNull GuestHouse oldItem, @NonNull GuestHouse newItem) {
                return oldItem.getId() == newItem.getId();
            }

            @Override
            public boolean areContentsTheSame(@NonNull GuestHouse oldItem, @NonNull GuestHouse newItem) {
                return oldItem.getName().equals(newItem.getName()) &&
                        oldItem.getRegion().equals(newItem.getRegion()) &&
                        oldItem.getCity().equals(newItem.getCity()) &&
                        oldItem.getPrice() == newItem.getPrice() &&
                        oldItem.getRating() == newItem.getRating() &&
                        oldItem.isFavorite() == newItem.isFavorite() &&
                        (oldItem.getImageUrl() != null && oldItem.getImageUrl().equals(newItem.getImageUrl()));
            }
        });
    }

    @NonNull
    @Override
    public GuestHouseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.guest_house_item, parent, false);
        return new GuestHouseViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull GuestHouseViewHolder holder, int position) {
        GuestHouse current = getItem(position);
        holder.textViewName.setText(current.getName());
        holder.textViewLocation.setText(current.getRegion() + ", " + current.getCity());
        holder.textViewPrice.setText(current.getPrice() + " TND");
        holder.ratingBar.setRating(current.getRating());
        
        // Favorite icon state
        if (current.isFavorite()) {
            holder.imageFavorite.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            holder.imageFavorite.setImageResource(android.R.drawable.btn_star_big_off);
        }

        String imageUrl = current.getImageUrl();
        Context context = holder.itemView.getContext();
        
        if (imageUrl != null && !imageUrl.isEmpty()) {
            if (imageUrl.startsWith("content://") || imageUrl.startsWith("file://")) {
                holder.imageView.setImageURI(Uri.parse(imageUrl));
            } else {
                int resId = context.getResources().getIdentifier(imageUrl, "drawable", context.getPackageName());
                if (resId != 0) {
                    holder.imageView.setImageResource(resId);
                } else {
                    holder.imageView.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            }
        } else {
            holder.imageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    public GuestHouse getGuestHouseAt(int position) {
        return getItem(position);
    }

    class GuestHouseViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewName;
        private TextView textViewLocation;
        private TextView textViewPrice;
        private RatingBar ratingBar;
        private ImageView imageView;
        private ImageButton buttonDelete;
        private ImageView imageFavorite;
        private View cardFavorite;

        public GuestHouseViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.text_view_name);
            textViewLocation = itemView.findViewById(R.id.text_view_location);
            textViewPrice = itemView.findViewById(R.id.text_view_price);
            ratingBar = itemView.findViewById(R.id.rating_bar);
            imageView = itemView.findViewById(R.id.image_view);
            buttonDelete = itemView.findViewById(R.id.button_delete_item);
            imageFavorite = itemView.findViewById(R.id.image_favorite);
            cardFavorite = itemView.findViewById(R.id.card_favorite);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(getItem(position));
                }
            });

            buttonDelete.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (deleteListener != null && position != RecyclerView.NO_POSITION) {
                    deleteListener.onDeleteClick(getItem(position));
                }
            });

            cardFavorite.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (favoriteListener != null && position != RecyclerView.NO_POSITION) {
                    favoriteListener.onFavoriteClick(getItem(position));
                }
            });
        }
    }

    public interface OnItemClickListener {
        void onItemClick(GuestHouse guestHouse);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(GuestHouse guestHouse);
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteListener = listener;
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(GuestHouse guestHouse);
    }

    public void setOnFavoriteClickListener(OnFavoriteClickListener listener) {
        this.favoriteListener = listener;
    }
}
