package com.example.cinama_booking.model;

import java.io.Serializable;

public class Ticket implements Serializable {
    private final String movieTitle;
    private final String cinema;
    private final String showtime;
    private final String seats;

    public Ticket(String movieTitle, String cinema, String showtime, String seats) {
        this.movieTitle = movieTitle;
        this.cinema = cinema;
        this.showtime = showtime;
        this.seats = seats;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public String getCinema() {
        return cinema;
    }

    public String getShowtime() {
        return showtime;
    }

    public String getSeats() {
        return seats;
    }
}
