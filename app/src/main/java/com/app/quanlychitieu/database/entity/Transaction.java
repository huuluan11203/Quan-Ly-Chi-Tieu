package com.app.quanlychitieu.database.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "transaction_table")
public class Transaction {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;      // Tiêu đề (VD: Mua vé xem phim)
    private double amount;     // Số tiền
    private int type;          // Loại giao dịch: 0 là Chi (Expense), 1 là Thu (Income)
    private String category;   // Danh mục (Ăn uống, Đi lại, Lương...)
    private long date;         // Ngày tháng (Lưu dưới dạng Timestamp)
    private String note;       // Ghi chú thêm

    // Constructor
    public Transaction(String title, double amount, int type, String category, long date, String note) {
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.date = date;
        this.note = note;
    }

    // Cần có các Getter và Setter để Room có thể đọc/ghi dữ liệu
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    
    public int getType() { return type; }
    public void setType(int type) { this.type = type; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
    
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}