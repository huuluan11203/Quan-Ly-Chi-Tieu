package com.app.quanlychitieu.view;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.app.quanlychitieu.R;
import com.app.quanlychitieu.database.entity.Transaction;
import com.app.quanlychitieu.viewmodel.MainViewModel;
import com.google.android.material.textfield.TextInputEditText;

public class AddActivity extends AppCompatActivity {

    private TextInputEditText etAmount, etTitle;
    private AutoCompleteTextView tvCategory; // Thêm biến cho Menu thả xuống
    private RadioGroup radioGroupType;
    private Button btnSave;
    private MainViewModel mainViewModel;

    // Danh sách các danh mục mẫu
    private final String[] expenseCategories = {"Ăn uống", "Đi lại", "Mua sắm", "Hóa đơn", "Giải trí", "Khác"};
    private final String[] incomeCategories = {"Tiền lương", "Tiền thưởng", "Bán hàng", "Đầu tư", "Khác"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);

        // 1. Ánh xạ View
        etAmount = findViewById(R.id.etAmount);
        etTitle = findViewById(R.id.etTitle);
        tvCategory = findViewById(R.id.tvCategory); // Ánh xạ Menu thả xuống
        radioGroupType = findViewById(R.id.radioGroupType);
        btnSave = findViewById(R.id.btnSave);

        mainViewModel = new ViewModelProvider(this).get(MainViewModel.class);

        // 2. Thiết lập danh mục mặc định ban đầu (Là Tiền Chi)
        setupCategoryDropdown(expenseCategories, expenseCategories[0]);

        // 3. Lắng nghe sự kiện đổi loại giao dịch (Thu <-> Chi) để đổi danh sách
        radioGroupType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbIncome) {
                setupCategoryDropdown(incomeCategories, incomeCategories[0]);
            } else {
                setupCategoryDropdown(expenseCategories, expenseCategories[0]);
            }
        });

        // 4. Xử lý nút Lưu
        btnSave.setOnClickListener(v -> saveTransaction());
    }

    // Hàm hỗ trợ nạp danh sách vào Menu thả xuống
    private void setupCategoryDropdown(String[] categories, String defaultCategory) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        tvCategory.setAdapter(adapter);
        tvCategory.setText(defaultCategory, false); // Đặt giá trị mặc định mà không làm xổ menu ra
    }

    private void saveTransaction() {
        String amountStr = etAmount.getText().toString().trim();
        String title = etTitle.getText().toString().trim();
        String category = tvCategory.getText().toString().trim(); // Lấy danh mục người dùng đã chọn

        // Validation
        if (amountStr.isEmpty()) {
            etAmount.setError("Vui lòng nhập số tiền!");
            return;
        }
        if (title.isEmpty()) {
            etTitle.setError("Vui lòng nhập nội dung!");
            return;
        }

        double amount = Double.parseDouble(amountStr);
        int type = (radioGroupType.getCheckedRadioButtonId() == R.id.rbIncome) ? 1 : 0;
        long currentDate = System.currentTimeMillis();

        // Thay chữ "Khác" mặc định bằng category người dùng chọn
        Transaction newTransaction = new Transaction(title, amount, type, category, currentDate, "");

        mainViewModel.insert(newTransaction);

        Toast.makeText(this, "Đã lưu giao dịch!", Toast.LENGTH_SHORT).show();
        finish();
    }
}