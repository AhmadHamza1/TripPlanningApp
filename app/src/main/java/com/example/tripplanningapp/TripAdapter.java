package com.example.tripplanningapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    private ArrayList<TripItem> trips;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onItemLongClick(int position);
    }

    public TripAdapter(ArrayList<TripItem> trips, OnItemClickListener listener) {
        this.trips = trips;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_trip_item, parent, false);
        return new TripViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        TripItem item = trips.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvDestination.setText(item.getDestination());
        holder.tvDate.setText(item.getDate());

        String extra = item.getTravelMode()
                + (item.isNeedHotel() ? " | Hotel" : "")
                + (item.isImportant() ? " | Important" : "");

        holder.tvExtra.setText(extra);
    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    public class TripViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvDestination, tvDate, tvExtra;

        public TripViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvRowTitle);
            tvDestination = itemView.findViewById(R.id.tvRowDestination);
            tvDate = itemView.findViewById(R.id.tvRowDate);
            tvExtra = itemView.findViewById(R.id.tvRowExtra);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onItemClick(getAdapterPosition());
                    }
                }
            });

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onItemLongClick(getAdapterPosition());
                        return true;
                    }
                    return false;
                }
            });
        }
    }
}
