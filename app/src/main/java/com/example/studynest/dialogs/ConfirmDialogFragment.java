package com.example.studynest.dialogs;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

/**
 * Reusable confirmation dialog (e.g. "Delete this course?").
 * The answer is sent back with the Fragment Result API, so it still works
 * if the screen is rotated while the dialog is open.
 */
public class ConfirmDialogFragment extends DialogFragment {

    public static final String TAG = "ConfirmDialog";
    public static final String RESULT_ITEM_ID = "item_id";

    private static final String ARG_REQUEST_KEY = "request_key";
    private static final String ARG_TITLE = "title";
    private static final String ARG_MESSAGE = "message";
    private static final String ARG_POSITIVE = "positive";
    private static final String ARG_ITEM_ID = "item_id";

    public static ConfirmDialogFragment newInstance(String requestKey, String title, String message,
                                                    String positiveText, long itemId) {
        ConfirmDialogFragment fragment = new ConfirmDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_REQUEST_KEY, requestKey);
        args.putString(ARG_TITLE, title);
        args.putString(ARG_MESSAGE, message);
        args.putString(ARG_POSITIVE, positiveText);
        args.putLong(ARG_ITEM_ID, itemId);
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Bundle args = requireArguments();
        return new AlertDialog.Builder(requireContext())
                .setTitle(args.getString(ARG_TITLE))
                .setMessage(args.getString(ARG_MESSAGE))
                .setPositiveButton(args.getString(ARG_POSITIVE), (dialog, which) -> {
                    Bundle result = new Bundle();
                    result.putLong(RESULT_ITEM_ID, args.getLong(ARG_ITEM_ID));
                    getParentFragmentManager().setFragmentResult(args.getString(ARG_REQUEST_KEY), result);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .create();
    }
}
