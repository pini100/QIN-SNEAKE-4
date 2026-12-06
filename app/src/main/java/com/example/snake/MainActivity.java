package com.example.snake;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;

public class MainActivity extends Activity {

    private GameView game;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        game = new GameView(this);
        setContentView(game);
        game.requestFocus();
        showDisclaimerOnce();
    }

    /** Shown only the first time the game is launched. */
    private void showDisclaimerOnce() {
        final SharedPreferences prefs = getSharedPreferences("snake", MODE_PRIVATE);
        if (prefs.getBoolean("disclaimer_ok", false)) return;
        new AlertDialog.Builder(this, AlertDialog.THEME_HOLO_DARK)
                .setTitle("שימו לב")
                .setMessage("אין להשתמש באפליקציה אם גרסת הטלפון (הקושחה) אינה של פיני\n\npini974974@gmail.com")
                .setCancelable(false)
                .setPositiveButton("הבנתי", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        prefs.edit().putBoolean("disclaimer_ok", true).apply();
                    }
                })
                .show();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            // The game handles "back" itself (pause / return to menu); at the menu it exits the app.
            if (game.handleBack()) return true;
            return super.onKeyDown(keyCode, event);
        }
        if (game.handleKey(keyCode)) return true;
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onPause() {
        super.onPause();
        game.pause();
        game.saveGame();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && Build.VERSION.SDK_INT >= 19) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }
}
