package ru.khvastunova.bookdepository;

import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

public class ImageDialogFragment extends DialogFragment {

    private static final String ARG_PHOTO_PATH = "photo_path";

    public static ImageDialogFragment newInstance(String path) {
        Bundle args = new Bundle();
        args.putString(ARG_PHOTO_PATH, path);
        ImageDialogFragment fragment = new ImageDialogFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        String path = getArguments().getString(ARG_PHOTO_PATH);

        View v = LayoutInflater.from(getActivity())
                .inflate(R.layout.dialog_image, null);

        ImageView imageView = v.findViewById(R.id.dialog_image_view);

        Bitmap bitmap = BitmapFactory.decodeFile(path);
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        }

        return new AlertDialog.Builder(getActivity())
                .setView(v)
                .setPositiveButton(android.R.string.ok, null)
                .create();
    }
}