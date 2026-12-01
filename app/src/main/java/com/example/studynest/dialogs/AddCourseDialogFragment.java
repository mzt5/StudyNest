package com.example.studynest.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.studynest.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Input dialog for adding a new course. The values are validated here and
 * returned to CoursesActivity through the Fragment Result API.
 */
public class AddCourseDialogFragment extends DialogFragment {

    public static final String TAG = "AddCourseDialog";
    public static final String REQUEST_KEY = "add_course";
    public static final String RESULT_NAME = "name";
    public static final String RESULT_CODE = "code";
    public static final String RESULT_INSTRUCTOR = "instructor";

    private TextInputLayout layoutName;
    private TextInputLayout layoutCode;
    private TextInputEditText etName;
    private TextInputEditText etCode;
    private TextInputEditText etInstructor;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_course, null);
        layoutName = view.findViewById(R.id.layoutCourseName);
        layoutCode = view.findViewById(R.id.layoutCourseCode);
        etName = view.findViewById(R.id.etCourseName);
        etCode = view.findViewById(R.id.etCourseCode);
        etInstructor = view.findViewById(R.id.etCourseInstructor);

        return new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_add_course_title)
                .setView(view)
                // Listener is replaced in onStart so the dialog stays open on invalid input.
                .setPositiveButton(R.string.action_save, null)
                .setNegativeButton(android.R.string.cancel, null)
                .create();
    }

    @Override
    public void onStart() {
        super.onStart();
        AlertDialog dialog = (AlertDialog) getDialog();
        if (dialog == null) return;
        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        save.setOnClickListener(v -> {
            String name = text(etName);
            String code = text(etCode).toUpperCase();
            boolean valid = true;
            layoutName.setError(null);
            layoutCode.setError(null);
            if (TextUtils.isEmpty(name)) {
                layoutName.setError(getString(R.string.error_required));
                valid = false;
            }
            if (TextUtils.isEmpty(code)) {
                layoutCode.setError(getString(R.string.error_required));
                valid = false;
            }
            if (!valid) return;

            Bundle result = new Bundle();
            result.putString(RESULT_NAME, name);
            result.putString(RESULT_CODE, code);
            result.putString(RESULT_INSTRUCTOR, text(etInstructor));
            getParentFragmentManager().setFragmentResult(REQUEST_KEY, result);
            dismiss();
        });
    }

    private static String text(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
