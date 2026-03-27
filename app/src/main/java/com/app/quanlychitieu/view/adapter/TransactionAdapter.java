package com.app.quanlychitieu.view.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.quanlychitieu.R;
import com.app.quanlychitieu.database.entity.Transaction;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> transactions = new ArrayList<>();

    // Cập nhật lại danh sách khi có dữ liệu mới
    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction currentTransaction = transactions.get(position);

        String title = currentTransaction.getTitle();
        holder.tvTitle.setText(title);

        // Lấy chữ cái đầu tiên của tiêu đề làm Avatar, in hoa lên
        if (title != null && !title.isEmpty()) {
            holder.tvIconLetter.setText(String.valueOf(title.charAt(0)).toUpperCase());
        }

        // Định dạng ngày tháng từ kiểu long (Timestamp) sang chuỗi dễ nhìn
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String dateStr = sdf.format(new Date(currentTransaction.getDate()));

        // Nối Danh mục và Ngày tháng vào chung một dòng
        holder.tvCategory.setText(currentTransaction.getCategory() + " • " + dateStr);

        // Định dạng tiền tệ và đổi màu theo Loại giao dịch
        String amountStr = String.format("%,.0f đ", currentTransaction.getAmount());
        if (currentTransaction.getType() == 1) { // 1 là Thu
            holder.tvAmount.setText("+ " + amountStr);
            holder.tvAmount.setTextColor(Color.parseColor("#4CAF50")); // Màu xanh lá
        } else { // 0 là Chi
            holder.tvAmount.setText("- " + amountStr);
            holder.tvAmount.setTextColor(Color.parseColor("#FF5252")); // Màu đỏ sáng (hiện đại hơn)
        }
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    // Hàm hỗ trợ lấy ra giao dịch tại vị trí người dùng vuốt
    public Transaction getTransactionAt(int position) {
        return transactions.get(position);
    }

    // Nơi ánh xạ các view của từng dòng theo layout mới
    class TransactionViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTitle, tvCategory, tvAmount, tvIconLetter;

        public TransactionViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            // Thay tvDate bằng tvCategory và thêm tvIconLetter
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvIconLetter = itemView.findViewById(R.id.tvIconLetter);
        }
    }
}