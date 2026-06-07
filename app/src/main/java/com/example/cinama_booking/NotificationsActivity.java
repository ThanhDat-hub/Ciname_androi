package com.example.cinama_booking;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NotificationsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notifications);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rvNotifications);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new NotifAdapter(getSampleNotifications()));
    }

    private List<NotifItem> getSampleNotifications() {
        List<NotifItem> list = new ArrayList<>();
        list.add(new NotifItem("🎬 Phim mới ra mắt!",
                "\"Avengers: Doomsday\" sẽ chiếu từ 20/06/2026. Đặt vé sớm nhận ưu đãi 20%!",
                "Hôm nay · 09:00",
                R.drawable.ic_movie));
        list.add(new NotifItem("🎟️ Vé của bạn đã được xác nhận",
                "Vé xem Spider-Man: No Way Home lúc 19:30 hôm nay tại CGV Vincom.",
                "Hôm nay · 08:30",
                R.drawable.ic_ticket));
        list.add(new NotifItem("🔥 Ưu đãi cuối tuần",
                "Mua 2 vé tặng 1 vé bắp nước. Áp dụng thứ 7, Chủ nhật tuần này!",
                "Hôm qua · 18:00",
                R.drawable.ic_star));
        list.add(new NotifItem("👤 Chào mừng bạn đến với Cinema Booking!",
                "Khám phá hàng trăm bộ phim hấp dẫn và đặt vé dễ dàng chỉ trong vài giây.",
                "2 ngày trước",
                R.drawable.ic_notifications));
        list.add(new NotifItem("⭐ Đánh giá trải nghiệm",
                "Bạn vừa xem Inception. Hãy chia sẻ cảm nhận của bạn nhé!",
                "3 ngày trước",
                R.drawable.ic_star));
        list.add(new NotifItem("🎉 Tích điểm thành viên",
                "Bạn vừa tích được 150 điểm. Còn 50 điểm nữa để đổi vé miễn phí!",
                "5 ngày trước",
                R.drawable.ic_ticket));
        return list;
    }

    // ─── Data class ──────────────────────────────────────────────────────────
    static class NotifItem {
        final String title;
        final String body;
        final String time;
        final int iconRes;

        NotifItem(String title, String body, String time, int iconRes) {
            this.title = title;
            this.body = body;
            this.time = time;
            this.iconRes = iconRes;
        }
    }

    // ─── Adapter ─────────────────────────────────────────────────────────────
    static class NotifAdapter extends RecyclerView.Adapter<NotifAdapter.VH> {
        private final List<NotifItem> items;

        NotifAdapter(List<NotifItem> items) {
            this.items = items;
        }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_notification, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            NotifItem item = items.get(pos);
            h.tvTitle.setText(item.title);
            h.tvBody.setText(item.body);
            h.tvTime.setText(item.time);
            h.ivIcon.setImageResource(item.iconRes);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvTitle, tvBody, tvTime;
            ImageView ivIcon;

            VH(View v) {
                super(v);
                tvTitle = v.findViewById(R.id.tvNotifTitle);
                tvBody = v.findViewById(R.id.tvNotifBody);
                tvTime = v.findViewById(R.id.tvNotifTime);
                ivIcon = v.findViewById(R.id.ivNotifIcon);
            }
        }
    }
}
