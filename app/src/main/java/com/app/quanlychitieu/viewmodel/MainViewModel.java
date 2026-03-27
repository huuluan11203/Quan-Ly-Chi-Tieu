package com.app.quanlychitieu.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.app.quanlychitieu.database.entity.Transaction;
import com.app.quanlychitieu.repository.TransactionRepository;

import java.util.List;

public class MainViewModel extends AndroidViewModel {

    private TransactionRepository repository;
    private LiveData<List<Transaction>> allTransactions;
    private LiveData<Double> totalIncome;
    private LiveData<Double> totalExpense;

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = new TransactionRepository(application);
        allTransactions = repository.getAllTransactions();
        totalIncome = repository.getTotalIncome();
        totalExpense = repository.getTotalExpense();
    }

    // Giao diện sẽ gọi các hàm này
    public void insert(Transaction transaction) { repository.insert(transaction); }
    public void update(Transaction transaction) { repository.update(transaction); }
    public void delete(Transaction transaction) { repository.delete(transaction); }

    public LiveData<List<Transaction>> getAllTransactions() { return allTransactions; }
    public LiveData<Double> getTotalIncome() { return totalIncome; }
    public LiveData<Double> getTotalExpense() { return totalExpense; }
}