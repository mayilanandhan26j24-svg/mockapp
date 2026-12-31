package com.fixora.app.database;

import androidx.annotation.NonNull;

public class ComplaintAccessException extends SecurityException {

    public ComplaintAccessException(@NonNull String message) {
        super(message);
    }
}
