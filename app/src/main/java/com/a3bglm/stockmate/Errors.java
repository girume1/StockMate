package com.a3bglm.stockmate;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.ViewParent;
import android.widget.EditText;

import com.google.android.material.textfield.TextInputLayout;

// Shows an error message below the field instead of on top of the eye icon
public class Errors {

    public static void show(EditText field, String message) {
        ViewParent parent = field.getParent() == null ? null : field.getParent().getParent();
        if (!(parent instanceof TextInputLayout)) {
            field.setError(message);
            return;
        }
        TextInputLayout layout = (TextInputLayout) parent;
        layout.setErrorIconDrawable(null);
        layout.setError(message);
        field.requestFocus();
        field.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(Editable s) { layout.setError(null); }
        });
    }
}
