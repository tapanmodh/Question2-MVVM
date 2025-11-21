package com.example.question2.ui;

import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.question2.R;
import com.example.question2.model.Payment;
import com.example.question2.model.PaymentType;
import com.example.question2.utils.CleanAmountFormatter;
import com.example.question2.viewmodel.PaymentViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private PaymentViewModel viewModel;
    private ChipGroup paymentHistoryChips;
    private TextView tvAddPayment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        paymentHistoryChips = findViewById(R.id.paymentHistoryChips);
        TextView tvTotal = findViewById(R.id.tv_total_amount);
        tvAddPayment = findViewById(R.id.tv_add_payment);
        Button btnSave = findViewById(R.id.btn_save);

        viewModel = new ViewModelProvider(this).get(PaymentViewModel.class);

        viewModel.getPayments().observe(this, this::refreshChips);

        viewModel.getTotal().observe(this, total -> {

            String amount = String.valueOf(total);
            String base = getString(R.string.total_amount, amount);

            SpannableString spannable = new SpannableString(base);

            int start = base.indexOf(amount);
            int end = start + amount.length();

            spannable.setSpan(
                    new ForegroundColorSpan(ContextCompat.getColor(this, R.color.text_color)),
                    start,
                    end,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            );
            tvTotal.setText(spannable);
        });

        tvAddPayment.setPaintFlags(tvAddPayment.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        tvAddPayment.setOnClickListener(v -> new AddPaymentDialogFragment().show(getSupportFragmentManager(), "dialog"));

        btnSave.setOnClickListener(v -> {
            viewModel.save();
            Toast.makeText(this, getResources().getString(R.string.saved), Toast.LENGTH_SHORT).show();
        });
    }

    private void refreshChips(List<Payment> list) {
        paymentHistoryChips.removeAllViews();
        ColorStateList chipBgColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.chip_bg));

        for (Payment payment : list) {
            Chip chip = new Chip(this);
            chip.setText(getResources().getString(R.string.payment_chip, payment.type.getDisplayName(MainActivity.this), CleanAmountFormatter.format(payment.amount)));
            chip.setCloseIconVisible(true);
            chip.setChipBackgroundColor(chipBgColor);
            chip.setOnCloseIconClickListener(v -> viewModel.removePayment(payment));
            paymentHistoryChips.addView(chip);
        }

        tvAddPayment.setVisibility(list.size() == PaymentType.values().length ? View.GONE : View.VISIBLE);
    }
}