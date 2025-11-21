package com.example.question2.ui;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.question2.R;
import com.example.question2.model.Payment;
import com.example.question2.model.PaymentType;
import com.example.question2.viewmodel.PaymentViewModel;

import java.util.List;

public class AddPaymentDialogFragment extends DialogFragment {

    private PaymentViewModel viewModel;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        viewModel = new ViewModelProvider(requireActivity()).get(PaymentViewModel.class);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());

        LayoutInflater inflater = requireActivity().getLayoutInflater();

        View view = inflater.inflate(R.layout.dialog_add_payment, null);

        EditText etAmount = view.findViewById(R.id.etAmount);
        Spinner spinnerType = view.findViewById(R.id.spinnerType);
        EditText etProvider = view.findViewById(R.id.etProvider);
        EditText etReference = view.findViewById(R.id.etReference);

        List<String> options = PaymentType.getAvailableDisplayNames(getContext(), viewModel.getAddedTypes());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                options
        );

        spinnerType.setAdapter(adapter);

        spinnerType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String option = options.get(position);

                boolean isCash = option.equals(getResources().getString(R.string.cash));
                etProvider.setVisibility(isCash ? View.GONE : View.VISIBLE);
                etReference.setVisibility(isCash ? View.GONE : View.VISIBLE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        builder.setView(view);

        builder.setPositiveButton(android.R.string.ok, null);
        builder.setNegativeButton(getResources().getString(android.R.string.cancel), (dialog, which) -> dismiss());
        AlertDialog dialog = builder.create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {

            String amountText = etAmount.getText().toString().trim();
            if (!amountText.isEmpty()) {

                double amount;
                try {
                    amount = Double.parseDouble(amountText);

                    if (amount < 0) {
                        etAmount.setError(getResources().getString(R.string.invalid_amount));
                        return;
                    }

                } catch (Exception e) {
                    etAmount.setError(getResources().getString(R.string.invalid_amount));
                    return;
                }

                String selectedType = spinnerType.getSelectedItem().toString();
                PaymentType paymentType = PaymentType.fromDisplayName(getContext(), selectedType);

                String provider =
                        etProvider.getVisibility() == View.VISIBLE ?
                                etProvider.getText().toString().trim() : null;

                String reference =
                        etReference.getVisibility() == View.VISIBLE ?
                                etReference.getText().toString().trim() : null;

                viewModel.addPayment(new Payment(paymentType, amount, provider, reference));
                dialog.dismiss();
            }
        }));

        return dialog;
    }
}
