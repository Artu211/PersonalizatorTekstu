
package com.example.personalizatortekstu;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.ColorUtils;

public class MainActivity extends AppCompatActivity {

    private TextView tvText;
    private Button btnChangeText;
    private Button btnChangeColor;
    private Button btnChangeBg;
    private ImageView bgImage;
    private LinearLayout rootLayout;
    private LinearLayout panel;
    private SwitchCompat switchNight;
    private TextView tvAlphaLabel;
    private SeekBar seekAlpha;
    private TextView tvAlphaLayout;
    private SeekBar seekAlphaL;

    private int[] images;
    private int[] colors;
    private String[] texts;
    private int[] styles;

    private int imageIndex = 1;
    private int colorIndex = 0;
    private int textIndex = 1;
    private int styleIndex = 1;

    private int textAlphaPercent = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("ustawienia", MODE_PRIVATE);

        boolean nightMode = prefs.getBoolean("nightMode", false);

        AppCompatDelegate.setDefaultNightMode(nightMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);

        setContentView(R.layout.activity_main);

        tvText = findViewById(R.id.tvText);
        btnChangeText = findViewById(R.id.btnChangeText);
        btnChangeColor = findViewById(R.id.btnChangeColor);
        btnChangeBg = findViewById(R.id.btnChangeBg);
        bgImage = findViewById(R.id.bgImage);
        rootLayout = findViewById(R.id.rootLayout);
        panel = findViewById(R.id.panel);
        switchNight = findViewById(R.id.switchNight);
        tvAlphaLabel = findViewById(R.id.tvAlphaLabel);
        seekAlpha = findViewById(R.id.seekAlpha);
        tvAlphaLayout = findViewById(R.id.tvAlphaLayout);
        seekAlphaL = findViewById(R.id.seekAlphaL);

        images = new int[]{R.drawable.tlo1,R.drawable.tlo2,R.drawable.tlo3};
        colors = new int[]{R.color.text_color,R.color.text_opt2,R.color.text_opt3};
        texts = getResources().getStringArray(R.array.texts);
        styles = new int[]{Typeface.NORMAL,Typeface.BOLD,Typeface.ITALIC,Typeface.BOLD_ITALIC};

        // przywrócenie zapisanego koloru
        colorIndex = Math.floorMod(prefs.getInt("colorIndex", 0), colors.length);

        // stan przy starcie aplikacji
        tvText.setText(texts[0]);
        tvText.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);

        applyTextColor();
        applyPanelAlpha(100);

        // zmiana tekstu i stylu
        btnChangeText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                tvText.setText(texts[textIndex]);
                tvText.setTypeface(Typeface.DEFAULT, styles[styleIndex]);
                textIndex = (textIndex + 1) % texts.length;
                styleIndex = (styleIndex + 1) % styles.length;

            }
        });

        // zmiana koloru
        btnChangeColor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                colorIndex = (colorIndex + 1) % colors.length;
                applyTextColor();
                prefs.edit().putInt("colorIndex", colorIndex).apply();

            }
        });

        // zmiana tła
        btnChangeBg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                bgImage.setImageResource(images[imageIndex]);
                imageIndex = (imageIndex + 1) % images.length;

            }
        });

        // tryb nocny
        switchNight.setChecked(nightMode);

        switchNight.setOnCheckedChangeListener(
                new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked){

                        prefs.edit().putBoolean("nightMode", isChecked).apply();
                        AppCompatDelegate.setDefaultNightMode(isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);

                    }
                }
        );

        // przezroczystość tekstu
        seekAlpha.setProgress(100);

        seekAlpha.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser){

                        textAlphaPercent = progress;
                        applyTextColor();
                        tvAlphaLabel.setText("Przezroczystość tekstu: "+ progress + "%");

                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {

                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {

                    }
                }
        );

        // przezroczystość tła panelu
        seekAlphaL.setProgress(100);

        seekAlphaL.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser){

                        applyPanelAlpha(progress);
                        tvAlphaLayout.setText("Przezroczystość tła panelu: " + progress + "%");

                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {

                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {

                    }
                }
        );
    }

    // ustawianie koloru tekstu
    private void applyTextColor() {

        int color = getColor(colors[colorIndex]);
        int alpha = textAlphaPercent * 255 / 100;
        int newColor = ColorUtils.setAlphaComponent(color,alpha);
        tvText.setTextColor(newColor);

    }

    // przezroczystość tła panelu
    private void applyPanelAlpha(int progress) {

        int color = getColor(R.color.card_bg);
        int alpha = Color.alpha(color) * progress / 100;
        int newColor = ColorUtils.setAlphaComponent(color,alpha);
        panel.setBackgroundColor(newColor);

    }
}
