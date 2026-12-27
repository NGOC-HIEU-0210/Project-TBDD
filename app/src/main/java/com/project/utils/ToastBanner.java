package com.project.utils;

import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.project.R;


public final class ToastBanner {

    public static final int OK = 1;
    public static final int WARN = 2;
    public static final int ERR = 3;

    private static final long DURATION_MS = 3500;

    private final TextView view;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable hide;

    public ToastBanner(TextView view) {
        this.view = view;
        this.hide = () -> view.setVisibility(View.GONE);
    }

    public void show(String message, int type) {
        showPersistent(message, type);
        handler.postDelayed(hide, DURATION_MS);
    }

    public void showPersistent(String message, int type) {
        int colorRes;
        switch (type) {
            case OK:
                colorRes = R.color.app_green;
                break;
            case WARN:
                colorRes = R.color.app_orange;
                break;
            case ERR:
                colorRes = R.color.app_red;
                break;
            default:
                colorRes = R.color.app_text;
                break;
        }

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ContextCompat.getColor(view.getContext(), colorRes));
        bg.setCornerRadius(10 * view.getResources().getDisplayMetrics().density);

        view.setBackground(bg);
        view.setText(message);
        view.setVisibility(View.VISIBLE);

        handler.removeCallbacks(hide);
    }

    public void hide() {
        handler.removeCallbacks(hide);
        hide.run();
    }


    public void release() {
        handler.removeCallbacks(hide);
    }
}