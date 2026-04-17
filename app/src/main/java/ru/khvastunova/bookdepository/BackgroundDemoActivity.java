package ru.khvastunova.bookdepository;

import android.os.Bundle;
import android.os.Handler;
import android.os.AsyncTask;

import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

public class BackgroundDemoActivity extends AppCompatActivity {
    private TextView mTimerText;
    private Button mStartTimerButton;
    private Button mStopTimerButton;
    private Handler mHandler = new Handler();
    private int mSeconds = 0;
    private boolean mTimerRunning = false;

    private ProgressBar mProgressBar;
    private TextView mProgressText;
    private TextView mResultText;
    private Button mStartLoadingButton;
    private LoadingTask mLoadingTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background_demo);
        initTimerUI();
        initLoadingUI();
    }

    private void initTimerUI() {
        mTimerText = findViewById(R.id.timer_text);
        mStartTimerButton = findViewById(R.id.start_timer_button);
        mStopTimerButton = findViewById(R.id.stop_timer_button);

        mStartTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTimer();
            }
        });
        mStopTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopTimer();
            }
        });
    }

    private void startTimer() {
        mTimerRunning = true;
        mSeconds = 0;
        mStartTimerButton.setEnabled(false);
        mStopTimerButton.setEnabled(true);
        runTimer();
    }

    private void runTimer() {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                if (mTimerRunning) {
                    mSeconds++;
                    mTimerText.setText(mSeconds + " секунд");
                    mHandler.postDelayed(this, 1000);
                }
            }
        });
    }

    private void stopTimer() {
        mTimerRunning = false;
        mStartTimerButton.setEnabled(true);
        mStopTimerButton.setEnabled(false);
    }

    private void initLoadingUI() {
        mProgressBar = findViewById(R.id.progress_bar);
        mProgressText = findViewById(R.id.progress_text);
        mResultText = findViewById(R.id.result_text);
        mStartLoadingButton = findViewById(R.id.start_loading_button);

        mStartLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startLoading();
            }
        });
    }

    private void startLoading() {
        mStartLoadingButton.setEnabled(false);
        mResultText.setText("");
        mProgressBar.setProgress(0);
        mProgressText.setText("Прогресс: 0%");
        mLoadingTask = new LoadingTask();
        mLoadingTask.execute(100);
    }

    private class LoadingTask extends AsyncTask<Integer, Integer, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mResultText.setText("Начинаем загрузку...");
        }

        @Override
        protected String doInBackground(Integer... params) {
            int max = params[0];
            try {
                for (int i = 1; i <= max; i++) {
                    Thread.sleep(100);
                    publishProgress(i, max);
                }
            } catch (InterruptedException e) {
                return "Загрузка прервана";
            }
            return "Загрузка завершена! Загружено " + max + " элементов";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            int current = values[0];
            int total = values[1];
            int percent = (current * 100) / total;
            mProgressBar.setProgress(percent);
            mProgressText.setText("Прогресс: " + percent + "% (" + current + "/" + total + ")");
        }

        @Override
        protected void onPostExecute(String result) {
            mResultText.setText(result);
            mStartLoadingButton.setEnabled(true);
        }

        @Override
        protected void onCancelled(String result) {
            mResultText.setText(result);
            mStartLoadingButton.setEnabled(true);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mTimerRunning = false;
        if (mLoadingTask != null) {
            mLoadingTask.cancel(true);
        }
    }
}