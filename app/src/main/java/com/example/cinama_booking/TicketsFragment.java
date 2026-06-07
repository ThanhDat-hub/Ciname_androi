package com.example.cinama_booking;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinama_booking.adapter.TicketAdapter;
import com.example.cinama_booking.model.Ticket;

import java.util.List;

public class TicketsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tickets, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() == null) {
            return;
        }
        RecyclerView rvTickets = getView().findViewById(R.id.rvTickets);
        TextView tvEmpty = getView().findViewById(R.id.tvEmpty);

        List<Ticket> tickets = ((HomeActivity) requireActivity())
                .getSessionManager().getTicketList();

        TicketAdapter adapter = new TicketAdapter();
        adapter.setTickets(tickets);
        rvTickets.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTickets.setAdapter(adapter);

        boolean empty = tickets.isEmpty();
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvTickets.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
