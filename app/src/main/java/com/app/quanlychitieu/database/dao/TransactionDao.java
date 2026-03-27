package com.app.quanlychitieu.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.app.quanlychitieu.database.entity.Transaction;

import java.util.List;

@Dao
public interface TransactionDao {

    @Insert
    void insert(Transaction transaction);

    @Update
    void update(Transaction transaction);

    @Delete
    void delete(Transaction transaction);

    // Lấy toàn bộ danh sách giao dịch, sắp xếp theo ngày mới nhất
    @Query("SELECT * FROM transaction_table ORDER BY date DESC")
    LiveData<List<Transaction>> getAllTransactions();

    // Tính tổng tiền thu (type = 1)
    @Query("SELECT SUM(amount) FROM transaction_table WHERE type = 1")
    LiveData<Double> getTotalIncome();

    // Tính tổng tiền chi (type = 0)
    @Query("SELECT SUM(amount) FROM transaction_table WHERE type = 0")
    LiveData<Double> getTotalExpense();
}