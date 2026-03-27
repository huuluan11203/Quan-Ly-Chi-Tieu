package com.app.quanlychitieu.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.quanlychitieu.R;
import com.app.quanlychitieu.viewmodel.MainViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private MainViewModel mainViewModel;
    private TextView tvTotalBalance, tvTotalIncome, tvTotalExpense;
    private double currentIncome = 0;
    private double currentExpense = 0;

    // Khai báo biến PieChart
    private com.github.mikephil.charting.charts.PieChart pieChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Ánh xạ View (Tìm các thành phần trên giao diện)
        tvTotalBalance = findViewById(R.id.tvTotalBalance);
        tvTotalIncome = findViewById(R.id.tvTotalIncome);
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        RecyclerView rvTransactions = findViewById(R.id.rvTransactions);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        // Ánh xạ và cấu hình Biểu đồ (Mới thêm)
        pieChart = findViewById(R.id.pieChart);
        setupPieChart();

        // Thiết lập RecyclerView cơ bản
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));

        // 2. Khởi tạo ViewModel
        mainViewModel = new ViewModelProvider(this).get(MainViewModel.class);

        // Khởi tạo Adapter và gán vào RecyclerView
        com.app.quanlychitieu.view.adapter.TransactionAdapter adapter = new com.app.quanlychitieu.view.adapter.TransactionAdapter();
        rvTransactions.setAdapter(adapter);

        // ================== TÍNH NĂNG VUỐT ĐỂ XÓA ==================
        // ================== TÍNH NĂNG VUỐT ĐỂ XÓA (CÓ XÁC NHẬN) ==================
        new androidx.recyclerview.widget.ItemTouchHelper(new androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback(0,
                androidx.recyclerview.widget.ItemTouchHelper.LEFT | androidx.recyclerview.widget.ItemTouchHelper.RIGHT) {

            @Override
            public boolean onMove(@androidx.annotation.NonNull RecyclerView recyclerView,
                                  @androidx.annotation.NonNull RecyclerView.ViewHolder viewHolder,
                                  @androidx.annotation.NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@androidx.annotation.NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                com.app.quanlychitieu.database.entity.Transaction transactionToDelete = adapter.getTransactionAt(position);

                // Hiển thị hộp thoại cảnh báo
                new android.app.AlertDialog.Builder(MainActivity.this)
                        .setTitle("Xác nhận xóa")
                        .setMessage("Bạn có chắc chắn muốn xóa giao dịch '" + transactionToDelete.getTitle() + "' không?")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            mainViewModel.delete(transactionToDelete);
                            android.widget.Toast.makeText(MainActivity.this, "Đã xóa giao dịch", android.widget.Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Hủy", (dialog, which) -> {
                            // Cực kỳ quan trọng: Phục hồi lại dòng dữ liệu nếu bấm Hủy
                            adapter.notifyItemChanged(position);
                        })
                        .setCancelable(false) // Không cho bấm ra ngoài để tắt
                        .show();
            }
        }).attachToRecyclerView(rvTransactions);
        // =========================================================================
        // ===========================================================

        // Lắng nghe toàn bộ danh sách giao dịch
        mainViewModel.getAllTransactions().observe(this, new Observer<java.util.List<com.app.quanlychitieu.database.entity.Transaction>>() {
            @Override
            public void onChanged(java.util.List<com.app.quanlychitieu.database.entity.Transaction> transactions) {
                // Mỗi khi bạn thêm 1 giao dịch mới, hàm này tự động chạy và update danh sách
                adapter.setTransactions(transactions);
            }
        });

        // 3. Lắng nghe tổng thu
        mainViewModel.getTotalIncome().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double income) {
                currentIncome = income != null ? income : 0;
                tvTotalIncome.setText("+ " + formatCurrency(currentIncome));
                updateTotalBalance();
            }
        });

        // 4. Lắng nghe tổng chi
        mainViewModel.getTotalExpense().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double expense) {
                currentExpense = expense != null ? expense : 0;
                tvTotalExpense.setText("- " + formatCurrency(currentExpense));
                updateTotalBalance();
            }
        });

        // 5. Bắt sự kiện click nút Thêm
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddActivity.class);
            startActivity(intent);
        });
    }

    // Hàm tính toán lại số dư và cập nhật UI
    private void updateTotalBalance() {
        double balance = currentIncome - currentExpense;
        tvTotalBalance.setText(formatCurrency(balance));

        // Gọi hàm vẽ lại biểu đồ mỗi khi tiền thay đổi (Mới thêm)
        updatePieChart();
    }

    // Hàm format tiền tệ tạm thời
    private String formatCurrency(double amount) {
        return String.format("%,.0f đ", amount);
    }

    // ================== CÁC HÀM XỬ LÝ BIỂU ĐỒ ==================

    // Cấu hình UI cho biểu đồ (tắt chữ rườm rà, tạo lỗ ở giữa)
    private void setupPieChart() {
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(android.graphics.Color.WHITE);
        pieChart.setTransparentCircleRadius(55f);
        pieChart.getDescription().setEnabled(false); // Ẩn dòng chữ description mặc định
        pieChart.getLegend().setEnabled(false);      // Ẩn chú thích để nhìn gọn hơn
        pieChart.setEntryLabelColor(android.graphics.Color.WHITE);
        pieChart.setEntryLabelTextSize(12f);
    }

    // Đổ dữ liệu vào biểu đồ
    private void updatePieChart() {
        java.util.ArrayList<com.github.mikephil.charting.data.PieEntry> entries = new java.util.ArrayList<>();

        // Chỉ thêm vào biểu đồ nếu có dữ liệu lớn hơn 0
        if (currentIncome > 0) {
            entries.add(new com.github.mikephil.charting.data.PieEntry((float) currentIncome, "Thu"));
        }
        if (currentExpense > 0) {
            entries.add(new com.github.mikephil.charting.data.PieEntry((float) currentExpense, "Chi"));
        }

        // Nếu cả thu và chi đều bằng 0 thì xóa biểu đồ cũ, không vẽ
        if (entries.isEmpty()) {
            pieChart.clear();
            return;
        }

        // Cài đặt màu sắc: Xanh lá cho Thu, Đỏ cho Chi
        com.github.mikephil.charting.data.PieDataSet dataSet = new com.github.mikephil.charting.data.PieDataSet(entries, "Thu Chi");
        dataSet.setColors(
                android.graphics.Color.parseColor("#4CAF50"), // Xanh lá
                android.graphics.Color.parseColor("#F44336")  // Đỏ
        );
        dataSet.setSliceSpace(3f); // Khoảng cách giữa các mảnh

        // Đẩy dữ liệu lên biểu đồ
        com.github.mikephil.charting.data.PieData data = new com.github.mikephil.charting.data.PieData(dataSet);
        data.setValueTextSize(14f);
        data.setValueTextColor(android.graphics.Color.WHITE);

        pieChart.setData(data);
        pieChart.invalidate(); // Lệnh này yêu cầu biểu đồ vẽ lại ngay lập tức
    }
}