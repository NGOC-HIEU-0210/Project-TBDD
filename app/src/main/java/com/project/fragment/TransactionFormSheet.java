package com.project.fragment;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.project.R;
import com.project.data.model.Category;
import com.project.data.model.PaymentSource;
import com.project.data.model.Transaction;
import com.project.data.model.TransactionItem;
import com.project.data.model.TransactionOverview;
import com.project.data.model.TransactionType;
import com.project.utils.MoneyUtils;
import com.project.utils.ToastBanner;
import com.project.viewmodel.TransactionViewModel;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;


public class TransactionFormSheet extends BottomSheetDialogFragment {

    public static final String TAG = "TransactionFormSheet";
    private static final String ARG_ID = "transaction_id";
    private static final String STATE_DATE = "state_date";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private TransactionViewModel viewModel;
    private ToastBanner banner;

    private TransactionItem editing;
    private List<Category> categories = new ArrayList<>();
    private List<PaymentSource> sources = new ArrayList<>();
    private final Calendar selectedDate = Calendar.getInstance();

    private Spinner spType;
    private EditText etAmount;
    private Spinner spCategory;
    private Spinner spSource;
    private TextView tvDate;
    private EditText etNote;
    private Button btnSave;

    public static TransactionFormSheet newInstance(long transactionId) {
        TransactionFormSheet sheet = new TransactionFormSheet();
        Bundle args = new Bundle();
        args.putLong(ARG_ID, transactionId);
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_transaction_form, container, false);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() instanceof BottomSheetDialog) {
            BottomSheetBehavior<FrameLayout> behavior = ((BottomSheetDialog) getDialog()).getBehavior();
            behavior.setSkipCollapsed(true);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireParentFragment()).get(TransactionViewModel.class);
        TransactionOverview data = viewModel.getOverview().getValue();
        long id = requireArguments().getLong(ARG_ID, 0);

        if (data == null) {
            dismissAllowingStateLoss();
            return;
        }
        categories = data.categories;
        sources = data.paymentSources;

        if (id != 0) {
            for (TransactionItem item : data.items) {
                if (item.transaction.id == id) {
                    editing = item;
                    break;
                }
            }
            if (editing == null) { // giao dịch đã bị xóa
                dismissAllowingStateLoss();
                return;
            }
        }

        bindViews(view);
        setupSpinners();
        setupDate(savedInstanceState);
        if (editing != null) prefill();

        TextView tvTitle = view.findViewById(R.id.tvFormTitle);
        tvTitle.setText(editing != null ? "Sửa giao dịch" : "Thêm giao dịch");
        btnSave.setText(editing != null ? "Cập nhật" : "Lưu giao dịch");

        view.findViewById(R.id.btnClose).setOnClickListener(v -> dismiss());
        btnSave.setOnClickListener(v -> onSaveClicked());

        viewModel.getSaveResult().observe(getViewLifecycleOwner(), event -> {
            Boolean success = event.getContentIfNotHandled();
            if (success == null) return;
            if (success) dismissAllowingStateLoss();
            else btnSave.setEnabled(true);
        });
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_DATE, selectedDate.getTimeInMillis());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (banner != null) banner.release();
    }

    private void bindViews(View view) {
        banner = new ToastBanner(view.findViewById(R.id.tvFormToast));
        spType = view.findViewById(R.id.spType);
        etAmount = view.findViewById(R.id.etAmount);
        spCategory = view.findViewById(R.id.spCategory);
        spSource = view.findViewById(R.id.spSource);
        tvDate = view.findViewById(R.id.tvDate);
        etNote = view.findViewById(R.id.etNote);
        btnSave = view.findViewById(R.id.btnSave);
    }

    private void setupSpinners() {
        spType.setAdapter(makeAdapter(new String[]{"Chi tiêu", "Thu nhập"}));

        List<String> catNames = new ArrayList<>();
        for (Category c : categories) catNames.add(c.name);
        spCategory.setAdapter(makeAdapter(catNames.toArray(new String[0])));

        List<String> srcNames = new ArrayList<>();
        for (PaymentSource s : sources) srcNames.add(s.name);
        spSource.setAdapter(makeAdapter(srcNames.toArray(new String[0])));
    }

    private ArrayAdapter<String> makeAdapter(String[] values) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private void setupDate(@Nullable Bundle savedInstanceState) {
        if (savedInstanceState != null && savedInstanceState.containsKey(STATE_DATE)) {
            selectedDate.setTimeInMillis(savedInstanceState.getLong(STATE_DATE));
        } else if (editing != null) {
            selectedDate.setTime(editing.transaction.date);
        }
        // Chỉ lấy phần ngày
        selectedDate.set(Calendar.HOUR_OF_DAY, 0);
        selectedDate.set(Calendar.MINUTE, 0);
        selectedDate.set(Calendar.SECOND, 0);
        selectedDate.set(Calendar.MILLISECOND, 0);
        tvDate.setText(DATE_FORMAT.format(selectedDate.getTime()));

        tvDate.setOnClickListener(v -> new DatePickerDialog(requireContext(),
                (picker, year, month, day) -> {
                    selectedDate.set(year, month, day, 0, 0, 0);
                    selectedDate.set(Calendar.MILLISECOND, 0);
                    tvDate.setText(DATE_FORMAT.format(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)).show());
    }


    private void prefill() {
        Transaction t = editing.transaction;
        spType.setSelection(TransactionType.INCOME.equals(t.type) ? 1 : 0);
        etAmount.setText(t.amount.toBigInteger().toString());
        etNote.setText(t.note == null ? "" : t.note);

        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).id == t.categoryId) {
                spCategory.setSelection(i);
                break;
            }
        }
        for (int i = 0; i < sources.size(); i++) {
            if (sources.get(i).id == t.paymentSourceId) {
                spSource.setSelection(i);
                break;
            }
        }
    }

    // Bấm "Lưu giao dịch" / "Cập nhật"

    private void onSaveClicked() {
        // 1. Số tiền phải là số > 0
        BigDecimal amount = parseAmount(etAmount.getText().toString().trim());
        if (amount == null || amount.signum() <= 0) {
            banner.show("Số tiền không hợp lệ", ToastBanner.ERR);
            etAmount.requestFocus();
            return;
        }
        // 2. Phải chọn danh mục (và nguồn tiền)
        if (categories.isEmpty()) {
            banner.show("Vui lòng chọn danh mục", ToastBanner.ERR);
            return;
        }
        if (sources.isEmpty()) {
            banner.show("Vui lòng chọn nguồn tiền", ToastBanner.ERR);
            return;
        }

        String type = spType.getSelectedItemPosition() == 1
                ? TransactionType.INCOME : TransactionType.EXPENSE;
        long categoryId = categories.get(spCategory.getSelectedItemPosition()).id;
        long sourceId = sources.get(spSource.getSelectedItemPosition()).id;
        String note = etNote.getText().toString().trim();

        // 3. Sửa mà không thay đổi gì -> đóng form, không ghi DB
        if (editing != null && isUnchanged(type, amount, categoryId, sourceId, note)) {
            dismiss();
            return;
        }

        // 4. Chi tiêu không được vượt quá số dư nguồn tiền
        if (TransactionType.EXPENSE.equals(type)) {
            PaymentSource src = sources.get(spSource.getSelectedItemPosition());
            BigDecimal available = src.balance;
            if (editing != null && editing.transaction.paymentSourceId == src.id) {
                Transaction o = editing.transaction;   // cộng lại ảnh hưởng của giao dịch cũ
                available = available.add(TransactionType.INCOME.equals(o.type) ? o.amount.negate() : o.amount);
            }
            if (available.compareTo(amount) < 0) {
                banner.show("Số dư không đủ. Nguồn tiền này chỉ còn " + MoneyUtils.vnd(available), ToastBanner.ERR);
                return;
            }
        }

        btnSave.setEnabled(false);
        long id = editing != null ? editing.transaction.id : 0;
        viewModel.save(id, type, amount, categoryId, sourceId, selectedDate.getTime(), note);
    }

    private boolean isUnchanged(String type, BigDecimal amount, long categoryId, long sourceId, String note) {
        Transaction o = editing.transaction;
        String oldNote = o.note == null ? "" : o.note;
        return o.type.equals(type)
                && o.amount.compareTo(amount) == 0
                && o.categoryId == categoryId
                && o.paymentSourceId == sourceId
                && DATE_FORMAT.format(o.date).equals(DATE_FORMAT.format(selectedDate.getTime()))
                && TextUtils.equals(oldNote, note);
    }

    @Nullable
    private static BigDecimal parseAmount(String text) {
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
