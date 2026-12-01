package com.example.studynest.dialogs;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.util.Calendar;

/** DialogFragment wrapping a DatePickerDialog for choosing a task's due date. */
public class DatePickerDialogFragment extends DialogFragment {

    public static final String TAG = "DatePicker";
    public static final String REQUEST_KEY = "pick_date";
    public static final String RESULT_YEAR = "year";
    public static final String RESULT_MONTH = "month";
    public static final String RESULT_DAY = "day";

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
            Bundle result = new Bundle();
            result.putInt(RESULT_YEAR, year);
            result.putInt(RESULT_MONTH, month);
            result.putInt(RESULT_DAY, day);
            getParentFragmentManager().setFragmentResult(REQUEST_KEY, result);
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        // A due date in the past makes no sense for a new task.
        dialog.getDatePicker().setMinDate(now.getTimeInMillis() - 1000);
        return dialog;
    }
}
