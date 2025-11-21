package com.example.question2.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.question2.data.FileRepository;
import com.example.question2.model.Payment;
import com.example.question2.model.PaymentData;
import com.example.question2.model.PaymentType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PaymentViewModel extends AndroidViewModel {

    private final FileRepository repository = new FileRepository();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<Payment>> paymentsLive = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Double> totalLive = new MutableLiveData<>(0.0);

    public PaymentViewModel(Application application) {
        super(application);
        loadData();
    }

    public LiveData<List<Payment>> getPayments() {
        return paymentsLive;
    }

    public LiveData<Double> getTotal() {
        return totalLive;
    }

    private void loadData() {
        executorService.execute(() -> {
            PaymentData paymentData = repository.load(getApplication());

            if (paymentData != null) {
                paymentsLive.postValue(paymentData.payments);
                updateTotal(paymentData.payments);
            }
        });
    }

    public void addPayment(Payment payment) {
        List<Payment> current = copyCurrentPayments();
        current.add(payment);
        paymentsLive.setValue(current);
        updateTotal(current);
    }

    public void removePayment(Payment payment) {
        List<Payment> current = copyCurrentPayments();
        current.remove(payment);
        paymentsLive.setValue(current);
        updateTotal(current);
    }

    private List<Payment> copyCurrentPayments() {
        List<Payment> current = paymentsLive.getValue();
        if (current == null) return new ArrayList<>();
        return new ArrayList<>(current);
    }

    public void save() {
        executorService.execute(() -> {
            PaymentData data = new PaymentData();
            data.payments.addAll(copyCurrentPayments());
            repository.save(getApplication(), data);
        });
    }

    private void updateTotal(List<Payment> list) {
        double sum = 0;
        for (Payment p : list) sum += p.amount;
        totalLive.postValue(sum);
    }

    public List<PaymentType> getAddedTypes() {
        List<PaymentType> types = new ArrayList<>();
        for (Payment p : copyCurrentPayments()) types.add(p.type);
        return types;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}
