package com.example.cinama_booking.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinama_booking.R;
import com.example.cinama_booking.model.Ticket;

import java.util.ArrayList;
import java.util.List;

public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.ViewHolder> {

    private final List<Ticket> tickets = new ArrayList<>();

    public void setTickets(List<Ticket> data) {
        tickets.clear();
        tickets.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ticket, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Ticket ticket = tickets.get(position);
        holder.tvMovieTitle.setText(ticket.getMovieTitle());
        holder.tvCinema.setText(ticket.getCinema());
        holder.tvShowtime.setText(holder.itemView.getContext().getString(
                R.string.ticket_showtime, ticket.getShowtime()));
        holder.tvSeats.setText(holder.itemView.getContext().getString(
                R.string.ticket_seats, ticket.getSeats()));
    }

    @Override
    public int getItemCount() {
        return tickets.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvMovieTitle;
        final TextView tvCinema;
        final TextView tvShowtime;
        final TextView tvSeats;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMovieTitle = itemView.findViewById(R.id.tvMovieTitle);
            tvCinema = itemView.findViewById(R.id.tvCinema);
            tvShowtime = itemView.findViewById(R.id.tvShowtime);
            tvSeats = itemView.findViewById(R.id.tvSeats);
        }
    }
}
