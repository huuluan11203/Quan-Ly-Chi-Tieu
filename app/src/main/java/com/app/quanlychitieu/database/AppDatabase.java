package com.app.quanlychitieu.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.app.quanlychitieu.database.dao.TransactionDao;
import com.app.quanlychitieu.database.entity.Transaction;

@Database(entities = {Transaction.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    // Cung cấp DAO cho các lớp khác sử dụng
    public abstract TransactionDao transactionDao();

    // Khởi tạo Singleton DB
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "expense_tracker_database")
                    .fallbackToDestructiveMigration() // Xóa dữ liệu cũ nếu đổi version DB
                    .build();
        }
        return instance;
    }
}