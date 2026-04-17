package ru.khvastunova.bookdepository;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class BookFragment extends Fragment {


    private static final String TAG = "BookFragment";
    private static final String ARG_BOOK_ID = "book_id";
    private static final String DIALOG_DATE = "DialogDate";
    private static final String DIALOG_TIME = "DialogTime";
    private static final String DIALOG_DELETE = "DialogDelete";
    private static final int REQUEST_DATE = 0;
    private static final int REQUEST_TIME = 1;
    private static final int REQUEST_PHOTO = 2;
    private static final int REQUEST_GALLERY = 3;
    private static final int REQUEST_CAMERA_PERMISSION = 4;
    private Book mBook;
    private EditText mTitleField;
    private CheckBox mReadedCheckBox;
    private Button mDateButton;
    private Button mTimeButton;
    private Button mReportButton;
    private Button mBrowserButton;
    private File mPhotoFile;
    private ImageButton mPhotoButton;
    private ImageView mPhotoView;
    private ImageButton mGalleryButton;
    private static final int REQUEST_READ_PERMISSION = 100;

    public static BookFragment newInstance(UUID bookId) {
        Bundle args = new Bundle();
        args.putSerializable(ARG_BOOK_ID, bookId);
        BookFragment fragment = new BookFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "onCreate() вызван");

        UUID bookId = (UUID) getArguments().getSerializable(ARG_BOOK_ID);
        mBook = BookLab.get(getActivity()).getBook(bookId);
        mPhotoFile = BookLab.get(getActivity()).getPhotoFile(mBook);
        setHasOptionsMenu(true);
    }

    @SuppressLint("WrongViewCast")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_book, container, false);
        Log.d(TAG, "onCreateView() вызван");

        mPhotoButton = v.findViewById(R.id.book_camera);
        mGalleryButton = v.findViewById(R.id.book_gallery);
        mPhotoView = v.findViewById(R.id.book_photo);
        mTitleField = v.findViewById(R.id.book_title);


        mTitleField.setText(mBook.getTitle());
        mTitleField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mBook.setTitle(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        final Intent captureImage = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        PackageManager packageManager = getActivity().getPackageManager();
        boolean canTakePhoto = mPhotoFile != null &&
                captureImage.resolveActivity(packageManager) != null;

        if (canTakePhoto) {
            Uri uri;
            if (Build.VERSION.SDK_INT < 24) {
                uri = Uri.fromFile(mPhotoFile);
            } else {
                String authority = "ru.khvastunova.bookdepository.provider";
                uri = FileProvider.getUriForFile(getActivity(), authority, mPhotoFile);
            }

            captureImage.putExtra(MediaStore.EXTRA_OUTPUT, uri);

            // Гранты для FileProvider
            List<ResolveInfo> cameraActivities = getActivity()
                    .getPackageManager()
                    .queryIntentActivities(captureImage, PackageManager.MATCH_DEFAULT_ONLY);

            for (ResolveInfo activity : cameraActivities) {
                getActivity().grantUriPermission(
                        activity.activityInfo.packageName,
                        uri,
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION |
                                Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }

            mPhotoButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                            getActivity().checkSelfPermission(Manifest.permission.CAMERA)
                                    != PackageManager.PERMISSION_GRANTED) {
                        requestCameraPermission();
                        return;
                    }
                    startActivityForResult(captureImage, REQUEST_PHOTO);
                }
            });
        } else {
            mPhotoButton.setEnabled(false);
            Log.d(TAG, "Камера недоступна или mPhotoFile = null");
        }

        updatePhotoView();

        mPhotoView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mPhotoFile != null && mPhotoFile.exists()) {
                    ImageDialogFragment dialog = ImageDialogFragment
                            .newInstance(mPhotoFile.getPath());
                    dialog.show(getParentFragmentManager(), "ImageDialog");
                }
            }
        });

        mGalleryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent pickIntent = new Intent(
                        Intent.ACTION_PICK,
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI);

                if (pickIntent.resolveActivity(getActivity().getPackageManager()) != null) {
                    startActivityForResult(pickIntent, REQUEST_GALLERY);
                } else {
                    Toast.makeText(getActivity(),
                            "Нет приложения для выбора изображений",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        mDateButton = v.findViewById(R.id.book_date);
        updateDate();

        mDateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentManager manager = getFragmentManager();
                DatePickerFragment dialog = DatePickerFragment
                        .newInstance(mBook.getDate());
                dialog.setTargetFragment(BookFragment.this, REQUEST_DATE);
                dialog.show(manager, DIALOG_DATE);
            }
        });

        mTimeButton = v.findViewById(R.id.book_time);
        updateTime();
        mTimeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentManager manager = getFragmentManager();
                TimePickerFragment dialog = TimePickerFragment
                        .newInstance(mBook.getTime());
                dialog.setTargetFragment(BookFragment.this, REQUEST_TIME);
                dialog.show(manager, DIALOG_TIME);
            }
        });

        mReadedCheckBox = v.findViewById(R.id.book_readed);
        mReadedCheckBox.setChecked(mBook.isReaded());
        mReadedCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener()
        {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                mBook.setReaded(isChecked);
            }
        });

        mReportButton = v.findViewById(R.id.book_report);
        mReportButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");

                intent.putExtra(Intent.EXTRA_TEXT, getBookReport());
                intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.book_report_subject));

                Intent chooserIntent = Intent.createChooser(intent, getString(R.string.send_report));

                PackageManager packageManager = getActivity().getPackageManager();
                if (intent.resolveActivity(packageManager) != null) {
                    startActivity(chooserIntent);
                } else {
                    Toast.makeText(getActivity(), "Нет приложений для отправки", Toast.LENGTH_SHORT).show();
                }
            }
        });

        mBrowserButton = v.findViewById(R.id.book_browser);
        mBrowserButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String query = mBook.getTitle();
                Uri webPage = Uri.parse("https://www.google.com/search?q=" + query);
                Intent intent = new Intent(Intent.ACTION_VIEW, webPage);

                if (intent.resolveActivity(getActivity().getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    Toast.makeText(getActivity(), "Нет браузера", Toast.LENGTH_SHORT).show();
                }
            }
        });

        return v;
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.fragment_book, menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_item_delete_book) {
            BookLab.get(getActivity()).deleteBook(mBook);
            getActivity().finish();
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() вызван");
    }
    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume() вызван");
    }
    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "onPause() вызван");
        BookLab.get(getActivity()).updateBook(mBook);
    }
    @Override
    public void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() вызван");
        if (mBook.getTitle() != null && !mBook.getTitle().isEmpty()) {
            Log.d(TAG, "Сохраненное название: " + mBook.getTitle());
        }
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView() вызван");
    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy() вызван");
    }
    @Override
    public void onDetach() {
        super.onDetach();
        Log.d(TAG, "onDetach() вызван");
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null) {
            return;
        }

        if (requestCode == REQUEST_DATE) {
            Date date = (Date) data
                    .getSerializableExtra(DatePickerFragment.EXTRA_DATE);
            if (date != null) {
                mBook.setDate(date);
                updateDate();
            }
        } else if (requestCode == REQUEST_TIME) {
            Date time = (Date) data
                    .getSerializableExtra(TimePickerFragment.EXTRA_TIME);
            if (time != null) {
                mBook.setTime(time);
                updateTime();
            }
        }
        else if (requestCode == REQUEST_PHOTO) {
            updatePhotoView();
        }
        else if (requestCode == REQUEST_GALLERY && data != null) {
            Uri uri = data.getData();

            if (uri != null && mPhotoFile != null) {
                try {
                    InputStream input = getActivity()
                            .getContentResolver()
                            .openInputStream(uri);

                    if (input != null) {
                        FileOutputStream output = new FileOutputStream(mPhotoFile);

                        byte[] buffer = new byte[4096];
                        int bytesRead;

                        while ((bytesRead = input.read(buffer)) != -1) {
                            output.write(buffer, 0, bytesRead);
                        }

                        input.close();
                        output.close();

                        updatePhotoView();

                        Toast.makeText(getActivity(),
                                "Изображение успешно загружено",
                                Toast.LENGTH_SHORT).show();
                    }
                } catch (IOException e) {
                    Log.e("BookFragment", "Ошибка копирования изображения: " + e.getMessage());
                    Toast.makeText(getActivity(),
                            "Ошибка загрузки изображения: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void requestCameraPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                updatePhotoView();
            } else {
                Toast.makeText(getActivity(),
                        "Для добавления фото требуется разрешение на камеру",
                        Toast.LENGTH_SHORT).show();
            }
        }
        if (requestCode == REQUEST_READ_PERMISSION) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Разрешение получено
                Toast.makeText(getActivity(),
                        "Разрешение на чтение получено",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getActivity(),
                        "Требуется разрешение для доступа к галерее",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateDate() {
        if (mDateButton != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            mDateButton.setText(sdf.format(mBook.getDate()));
        }
    }

    private void updateTime() {
        if (mTimeButton != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            mTimeButton.setText(sdf.format(mBook.getTime()));
        }
    }

    private String getBookReport() {
        String readedString = mBook.isReaded() ?
                getString(R.string.book_report_readed) :
                getString(R.string.book_report_unreaded);

        String dateString = android.text.format.DateFormat.getDateFormat(getActivity()).format(mBook.getDate());
        return getString(R.string.book_report, mBook.getTitle(), dateString, readedString);
    }

    private void updatePhotoView() {
        if (mPhotoView == null) {
            return;
        }

        if (mPhotoFile == null || !mPhotoFile.exists()) {
            mPhotoView.setImageDrawable(null);
            return;
        }

        int width = mPhotoView.getWidth();
        int height = mPhotoView.getHeight();

        if (width == 0 || height == 0) {
            mPhotoView.getViewTreeObserver().addOnGlobalLayoutListener(
                    new ViewTreeObserver.OnGlobalLayoutListener() {
                        @Override
                        public void onGlobalLayout() {
                            if (android.os.Build.VERSION.SDK_INT >=
                                    android.os.Build.VERSION_CODES.JELLY_BEAN) {
                                mPhotoView.getViewTreeObserver()
                                        .removeOnGlobalLayoutListener(this);
                            } else {
                                mPhotoView.getViewTreeObserver()
                                        .removeGlobalOnLayoutListener(this);
                            }

                            updatePhotoView();
                        }
                    });
            return;
        }

        try {
            Bitmap bitmap = PictureUtils.getScaledBitmap(
                    mPhotoFile.getPath(),
                    width,
                    height);

            if (bitmap != null) {
                mPhotoView.setImageBitmap(bitmap);
            } else {
                mPhotoView.setImageDrawable(null);
            }
        } catch (Exception e) {
            Log.e("BookFragment", "Ошибка загрузки изображения: " + e.getMessage());
            mPhotoView.setImageDrawable(null);
        }
    }

    private void checkReadPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            if (getActivity().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        REQUEST_READ_PERMISSION);
            }
        }
    }

}
