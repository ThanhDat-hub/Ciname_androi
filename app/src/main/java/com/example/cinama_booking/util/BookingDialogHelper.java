package com.example.cinama_booking.util;

import android.content.Context;
import android.view.LayoutInflater;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.RadioGroup;

import androidx.appcompat.app.AlertDialog;

import com.example.cinama_booking.R;
import com.example.cinama_booking.model.Movie;

public final class BookingDialogHelper {

    public interface OnBookingConfirmed {
        void onConfirmed(Movie movie, String showtime, String seats);
    }

    private BookingDialogHelper() {
    }

    public static void show(Context context, Movie movie, SessionManager sessionManager,
                            OnBookingConfirmed callback) {
        if (movie.isComingSoon()) {
            Toast.makeText(context, "Phim chưa khởi chiếu!", Toast.LENGTH_SHORT).show();
            return;
        }

        android.view.View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_booking, null);
        TextView tvTitle = dialogView.findViewById(R.id.tvDialogMovieTitle);
        Spinner spinner = dialogView.findViewById(R.id.spinnerShowtime);
        TextView tvSelectedSeats = dialogView.findViewById(R.id.tvSelectedSeats);
        FrameLayout seatContainer = dialogView.findViewById(R.id.seatPickerContainer);

        tvTitle.setText(movie.getTitle());
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_dropdown_item, movie.getShowtimes());
        spinner.setAdapter(adapter);

        String initialShowtime = movie.getShowtimes().isEmpty() ? "" : movie.getShowtimes().get(0);
        SeatPickerView seatPicker = new SeatPickerView(context, movie.getId(), initialShowtime, sessionManager);
        seatPicker.setOnSelectionChangedListener(seatsLabel -> {
            if (seatsLabel.isEmpty()) {
                tvSelectedSeats.setText(R.string.seat_none_selected);
            } else {
                tvSelectedSeats.setText(
                        context.getString(R.string.seat_selected_format, seatsLabel));
            }
        });
        seatContainer.addView(seatPicker);

        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent,
                                       android.view.View view, int position, long id) {
                seatContainer.removeAllViews();
                String showtime = movie.getShowtimes().get(position);
                SeatPickerView picker = new SeatPickerView(context, movie.getId(), showtime, sessionManager);
                picker.setOnSelectionChangedListener(seatsLabel -> {
                    if (seatsLabel.isEmpty()) {
                        tvSelectedSeats.setText(R.string.seat_none_selected);
                    } else {
                        tvSelectedSeats.setText(
                                context.getString(R.string.seat_selected_format, seatsLabel));
                    }
                });
                seatContainer.addView(picker);
                seatContainer.setTag(picker);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
        seatContainer.setTag(seatPicker);

        AlertDialog dialog = new AlertDialog.Builder(context, R.style.Theme_Cinama_booking_Dialog)
                .setTitle(R.string.movie_detail_title)
                .setView(dialogView)
                .setPositiveButton(R.string.confirm_booking, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            SeatPickerView picker = (SeatPickerView) seatContainer.getTag();
            if (picker == null || !picker.hasSelection()) {
                Toast.makeText(context, R.string.error_no_seat_selected, Toast.LENGTH_SHORT).show();
                return;
            }
            String showtime = movie.getShowtimes().get(spinner.getSelectedItemPosition());
            String seats = picker.getSelectedSeatsText();
            
            int seatCount = seats.split("\\s*,\\s*").length;
            int totalPrice = seatCount * 90000;
            
            dialog.dismiss();
            showPaymentDialog(context, movie, showtime, seats, totalPrice, sessionManager, callback);
        });
    }

    private static void showPaymentDialog(Context context, Movie movie, String showtime, String seats, int totalPrice,
                                           SessionManager sessionManager, OnBookingConfirmed callback) {
        android.view.View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_payment, null);

        TextView tvMovie = dialogView.findViewById(R.id.tvPaymentMovie);
        TextView tvDetails = dialogView.findViewById(R.id.tvPaymentDetails);
        TextView tvPrice = dialogView.findViewById(R.id.tvPaymentPrice);
        TextView tvBalance = dialogView.findViewById(R.id.tvPaymentBalance);
        RadioGroup rgMethod = dialogView.findViewById(R.id.rgPaymentMethod);
        android.widget.LinearLayout llWallet = dialogView.findViewById(R.id.llWalletSelection);
        android.widget.LinearLayout llCard = dialogView.findViewById(R.id.llCardDetails);
        com.google.android.material.textfield.TextInputEditText etCardNo = dialogView.findViewById(R.id.etCardNumber);
        com.google.android.material.textfield.TextInputEditText etCardHolder = dialogView.findViewById(R.id.etCardHolder);

        tvMovie.setText(movie.getTitle());
        tvDetails.setText("Suất chiếu: " + showtime + "  |  Ghế: " + seats);
        
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
        tvPrice.setText(df.format(totalPrice) + " đ");
        tvBalance.setText(df.format(sessionManager.getMyBalance()) + " đ");

        rgMethod.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbWallet) {
                llWallet.setVisibility(android.view.View.VISIBLE);
                llCard.setVisibility(android.view.View.GONE);
            } else if (checkedId == R.id.rbCard) {
                llWallet.setVisibility(android.view.View.GONE);
                llCard.setVisibility(android.view.View.VISIBLE);
            }
        });

        AlertDialog payDialog = new AlertDialog.Builder(context, R.style.Theme_Cinama_booking_Dialog)
                .setView(dialogView)
                .setPositiveButton("Xác nhận thanh toán", null)
                .setNegativeButton("Hủy", null)
                .create();

        payDialog.show();

        payDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            boolean isCard = rgMethod.getCheckedRadioButtonId() == R.id.rbCard;
            if (isCard) {
                String cardNo = etCardNo.getText() != null ? etCardNo.getText().toString().trim() : "";
                String cardHolder = etCardHolder.getText() != null ? etCardHolder.getText().toString().trim() : "";
                if (cardNo.isEmpty() || cardHolder.isEmpty()) {
                    Toast.makeText(context, "Vui lòng nhập đầy đủ thông tin thẻ!", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            if (sessionManager.getMyBalance() < totalPrice) {
                Toast.makeText(context, "Số dư tài khoản không đủ!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Thực hiện trừ tiền
            if (sessionManager.deductBalance(totalPrice)) {
                // Tạo vé và lưu vào SharedPreferences
                sessionManager.addTicket(movie.getTitle(), "CGV Vincom Center", showtime, seats);
                sessionManager.addOccupiedSeats(movie.getId(), showtime, seats);

                if (callback != null) {
                    callback.onConfirmed(movie, showtime, seats);
                }

                Toast.makeText(context, "Thanh toán thành công! Vé đã được lưu.", Toast.LENGTH_LONG).show();
                payDialog.dismiss();
            } else {
                Toast.makeText(context, "Lỗi thanh toán. Vui lòng thử lại!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
