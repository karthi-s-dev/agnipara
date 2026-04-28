package com.example.agnipara;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    TextView result;
    String input = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        result = findViewById(R.id.result);

        int childCount = ((android.view.ViewGroup)findViewById(android.R.id.content)).getRootView().getTouchables().size();

        setListeners();
    }

    private void setListeners() {
        for (int i = 0; i < ((android.view.ViewGroup)findViewById(R.id.result).getParent()).getChildCount(); i++) {
            View view = ((android.view.ViewGroup)findViewById(R.id.result).getParent()).getChildAt(i);

            if (view instanceof android.view.ViewGroup) {
                android.view.ViewGroup grid = (android.view.ViewGroup) view;

                for (int j = 0; j < grid.getChildCount(); j++) {
                    View btnView = grid.getChildAt(j);

                    if (btnView instanceof Button) {
                        Button btn = (Button) btnView;

                        btn.setOnClickListener(v -> handleInput(btn.getText().toString()));
                    }
                }
            }
        }
    }

    private void handleInput(String value) {

        if (value.equals("C")) {
            input = "";
            result.setText("0");
        }
        else if (value.equals("=")) {
            try {
                double res = eval(input);
                result.setText(String.valueOf(res));
                input = String.valueOf(res);
            } catch (Exception e) {
                result.setText("Error");
                input = "";
            }
        }
        else {
            input += value;
            result.setText(input);
        }
    }

    // Simple expression evaluator
    public double eval(final String str) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;

                if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected: " + (char)ch);
                }

                return x;
            }
        }.parse();
    }
}