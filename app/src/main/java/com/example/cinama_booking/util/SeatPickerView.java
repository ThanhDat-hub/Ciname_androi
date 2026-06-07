package com.example.cinama_booking.util;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import com.example.cinama_booking.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SeatPickerView extends LinearLayout {

    private static final String[] ROWS = {"A", "B", "C", "D", "E", "F"};
    private static final int SEATS_LEFT = 4;
    private static final int SEATS_RIGHT = 4;

    private final Set<String> selected = new HashSet<>();
    private final Set<String> occupied = new HashSet<>();
    private OnSelectionChangedListener listener;

    public interface OnSelectionChangedListener {
        void onSelectionChanged(String seatsLabel);
    }

    public SeatPickerView(Context context, int movieId, String showtime, SessionManager sessionManager) {
        super(context);
        setOrientation(VERTICAL);
        int seed = movieId * 31 + showtime.hashCode();
        initOccupiedSeats(seed);
        if (sessionManager != null) {
            occupied.addAll(sessionManager.getOccupiedSeats(movieId, showtime));
        }
        buildScreenLabel();
        buildColumnHeaders();
        buildSeatGrid();
        buildLegend();
    }

    public void setOnSelectionChangedListener(OnSelectionChangedListener listener) {
        this.listener = listener;
    }

    private void initOccupiedSeats(int seed) {
        List<String> all = new ArrayList<>();
        for (String row : ROWS) {
            for (int i = 1; i <= SEATS_LEFT + SEATS_RIGHT; i++) {
                all.add(row + i);
            }
        }
        Collections.shuffle(all, new java.util.Random(seed));
        int occupiedCount = 10;
        for (int i = 0; i < occupiedCount && i < all.size(); i++) {
            occupied.add(all.get(i));
        }
    }

    private void buildScreenLabel() {
        TextView screen = new TextView(getContext());
        screen.setText(R.string.seat_screen);
        screen.setGravity(Gravity.CENTER);
        screen.setTextColor(ContextCompat.getColor(getContext(), R.color.accent_gold));
        screen.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        screen.setTypeface(Typeface.DEFAULT_BOLD);
        screen.setPadding(0, 0, 0, dp(8));
        addView(screen, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        View line = new View(getContext());
        line.setBackgroundColor(ContextCompat.getColor(getContext(), R.color.primary));
        LayoutParams lineLp = new LayoutParams(LayoutParams.MATCH_PARENT, dp(4));
        lineLp.bottomMargin = dp(12);
        addView(line, lineLp);
    }

    /** Hàng tiêu đề: trống | 1 2 3 4 | lối đi | 5 6 7 8 */
    private void buildColumnHeaders() {
        LinearLayout header = new LinearLayout(getContext());
        header.setOrientation(HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, 0, 0, dp(6));

        header.addView(spacer(dp(28)));

        for (int i = 1; i <= SEATS_LEFT; i++) {
            header.addView(columnLabel(String.valueOf(i)));
        }

        header.addView(aisleSpacer());

        for (int i = SEATS_LEFT + 1; i <= SEATS_LEFT + SEATS_RIGHT; i++) {
            header.addView(columnLabel(String.valueOf(i)));
        }

        addView(header);
    }

    private void buildSeatGrid() {
        for (String row : ROWS) {
            LinearLayout rowLayout = new LinearLayout(getContext());
            rowLayout.setOrientation(HORIZONTAL);
            rowLayout.setGravity(Gravity.CENTER_VERTICAL);

            TextView rowLabel = new TextView(getContext());
            rowLabel.setText(row);
            rowLabel.setTextColor(ContextCompat.getColor(getContext(), R.color.accent_gold));
            rowLabel.setTypeface(Typeface.DEFAULT_BOLD);
            rowLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            rowLabel.setGravity(Gravity.CENTER);
            LayoutParams labelLp = new LayoutParams(dp(28), LayoutParams.WRAP_CONTENT);
            rowLayout.addView(rowLabel, labelLp);

            for (int i = 1; i <= SEATS_LEFT; i++) {
                rowLayout.addView(createSeatButton(row, i));
            }

            rowLayout.addView(aisleSpacer());

            for (int i = SEATS_LEFT + 1; i <= SEATS_LEFT + SEATS_RIGHT; i++) {
                rowLayout.addView(createSeatButton(row, i));
            }

            LayoutParams rowLp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = dp(5);
            addView(rowLayout, rowLp);
        }
    }

    private TextView columnLabel(String text) {
        TextView tv = new TextView(getContext());
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LayoutParams lp = new LayoutParams(dp(40), LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(2));
        tv.setLayoutParams(lp);
        return tv;
    }

    private View aisleSpacer() {
        TextView aisle = new TextView(getContext());
        aisle.setText("‖");
        aisle.setGravity(Gravity.CENTER);
        aisle.setTextColor(ContextCompat.getColor(getContext(), R.color.text_hint));
        aisle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        LayoutParams lp = new LayoutParams(dp(16), LayoutParams.WRAP_CONTENT);
        aisle.setLayoutParams(lp);
        return aisle;
    }

    private View spacer(int width) {
        View v = new View(getContext());
        v.setLayoutParams(new LayoutParams(width, dp(1)));
        return v;
    }

    private AppCompatButton createSeatButton(String row, int number) {
        String code = row + number;
        AppCompatButton button = new AppCompatButton(getContext());
        button.setText(code);
        button.setAllCaps(false);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setPadding(0, 0, 0, 0);
        button.setMinHeight(0);
        button.setMinimumHeight(dp(36));
        button.setStateListAnimator(null);
        button.setElevation(0);

        LayoutParams lp = new LayoutParams(dp(40), dp(36));
        lp.setMarginEnd(dp(2));
        button.setLayoutParams(lp);
        button.setTag(code);

        applySeatStyle(button, code);
        button.setOnClickListener(v -> onSeatClicked(button, code));
        return button;
    }

    private void onSeatClicked(AppCompatButton button, String code) {
        if (occupied.contains(code)) {
            return;
        }
        if (selected.contains(code)) {
            selected.remove(code);
        } else {
            if (selected.size() >= 6) {
                return;
            }
            selected.add(code);
        }
        applySeatStyle(button, code);
        notifySelection();
    }

    private void applySeatStyle(AppCompatButton button, String code) {
        if (occupied.contains(code)) {
            button.setEnabled(false);
            button.setBackgroundResource(R.drawable.bg_seat_occupied);
            button.setTextColor(ContextCompat.getColor(getContext(), R.color.text_hint));
        } else if (selected.contains(code)) {
            button.setEnabled(true);
            button.setBackgroundResource(R.drawable.bg_seat_selected);
            button.setTextColor(ContextCompat.getColor(getContext(), R.color.white));
        } else {
            button.setEnabled(true);
            button.setBackgroundResource(R.drawable.bg_seat_available);
            button.setTextColor(ContextCompat.getColor(getContext(), R.color.text_dark));
        }
    }

    private void buildLegend() {
        LinearLayout legend = new LinearLayout(getContext());
        legend.setOrientation(HORIZONTAL);
        legend.setGravity(Gravity.CENTER);
        legend.setPadding(0, dp(10), 0, 0);

        legend.addView(legendItem(R.drawable.bg_seat_available, R.string.seat_available));
        legend.addView(legendItem(R.drawable.bg_seat_selected, R.string.seat_selected));
        legend.addView(legendItem(R.drawable.bg_seat_occupied, R.string.seat_occupied));

        addView(legend);
    }

    private LinearLayout legendItem(int drawableRes, int labelRes) {
        LinearLayout item = new LinearLayout(getContext());
        item.setOrientation(HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        LayoutParams lp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(10));
        item.setLayoutParams(lp);

        View dot = new View(getContext());
        dot.setBackgroundResource(drawableRes);
        LayoutParams dotLp = new LayoutParams(dp(14), dp(14));
        dotLp.setMarginEnd(dp(4));
        item.addView(dot, dotLp);

        TextView label = new TextView(getContext());
        label.setText(labelRes);
        label.setTextColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        item.addView(label);
        return item;
    }

    private void notifySelection() {
        if (listener != null) {
            listener.onSelectionChanged(getSelectedSeatsText());
        }
    }

    public boolean hasSelection() {
        return !selected.isEmpty();
    }

    public String getSelectedSeatsText() {
        if (selected.isEmpty()) {
            return "";
        }
        List<String> sorted = new ArrayList<>(selected);
        Collections.sort(sorted);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sorted.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(sorted.get(i));
        }
        return sb.toString();
    }

    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }
}
