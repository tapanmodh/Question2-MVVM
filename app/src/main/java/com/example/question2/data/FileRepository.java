package com.example.question2.data;

import android.content.Context;

import com.example.question2.model.PaymentData;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;

public class FileRepository {

    private static final String FILE_NAME = "LastPayment.txt";

    public PaymentData load(Context context) {
        try {
            File file = new File(context.getFilesDir(), FILE_NAME);
            if (!file.exists())
                return null;

            FileInputStream fis = context.openFileInput(FILE_NAME);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null)
                builder.append(line);

            reader.close();
            fis.close();

            return new Gson().fromJson(builder.toString(), PaymentData.class);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void save(Context context, PaymentData paymentData) {
        try {
            String json = new Gson().toJson(paymentData);

            FileOutputStream fos = context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE);
            fos.write(json.getBytes());
            fos.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
