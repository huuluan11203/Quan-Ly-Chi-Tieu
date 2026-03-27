package com.app.quanlychitieu.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.app.quanlychitieu.database.AppDatabase;
import com.app.quanlychitieu.database.dao.TransactionDao;
import com.app.quanlychitieu.database.entity.Transaction;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TransactionRepository {

    private TransactionDao transactionDao;
    private LiveData<List<Transaction>> allTransactions;
    private LiveData<Double> totalIncome;
    private LiveData<Double> totalExpense;

    // Sử dụng ExecutorService thay cho AsyncTask (đã bị Google khai tử)
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public TransactionRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        transactionDao = database.transactionDao();
        allTransactions = transactionDao.getAllTransactions();
        totalIncome = transactionDao.getTotalIncome();
        totalExpense = transactionDao.getTotalExpense();
    }

    // Các hàm trả về LiveData (Tự động cập nhật UI)
    public LiveData<List<Transaction>> getAllTransactions() { return allTransactions; }
    public LiveData<Double> getTotalIncome() { return totalIncome; }
    public LiveData<Double> getTotalExpense() { return totalExpense; }

    // Các thao tác ghi/xóa phải chạy trên luồng nền (Background thread)
    public void insert(Transaction transaction) {
        executorService.execute(() -> transactionDao.insert(transaction));
    }

    public void update(Transaction transaction) {
        executorService.execute(() -> transactionDao.update(transaction));
    }

    public void delete(Transaction transaction) {
        executorService.execute(() -> transactionDao.delete(transaction));
    }
}