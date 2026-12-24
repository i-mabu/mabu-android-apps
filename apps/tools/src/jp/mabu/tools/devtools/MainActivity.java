package jp.mabu.tools.devtools;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import java.security.SecureRandom;

import jp.mabu.common.Ui;

// 📌 まぶ開発ツール（Snowflake・JSON・Base64・色変換など）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(94, 234, 212);
    private static final String[] TOOLS = {
        "Discord Snowflake", "Unix時刻", "JSON整形", "Base64 / URL",
        "ハッシュ・UUID・パスワード", "色変換", "文字数"
    };
    private static final String[] HINTS = {
        "例: 1548977830493163523",
        "例: 1766500000（秒でもミリ秒でもOK）",
        "例: {\"name\":\"mabu\",\"tags\":[\"a\",\"b\"]}",
        "変換したい文字列",
        "ハッシュ化する文字列／パスワードの長さ（数字）",
        "例: #5EEAD4",
        "数えたい文章"
    };

    private EditText input;
    private TextView output;
    private View colorPreview;
    private LinearLayout actions;
    private int toolIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ開発ツール",
                "Discordと開発の細かい変換を、オフラインでさっと。", ACCENT);

        LinearLayout card = Ui.card(root);
        Ui.label(card, "ツール");
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, TOOLS) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                view.setTextColor(Ui.TEXT);
                view.setTextSize(16);
                view.setPadding(Ui.dp(MainActivity.this, 14),
                        Ui.dp(MainActivity.this, 14),
                        Ui.dp(MainActivity.this, 14),
                        Ui.dp(MainActivity.this, 14));
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getDropDownView(
                        position, convertView, parent);
                view.setTextColor(Color.rgb(20, 24, 34));
                view.setTextSize(16);
                view.setPadding(Ui.dp(MainActivity.this, 16),
                        Ui.dp(MainActivity.this, 16),
                        Ui.dp(MainActivity.this, 16),
                        Ui.dp(MainActivity.this, 16));
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setBackground(Ui.rounded(Ui.SURFACE_2, 14, this));
        LinearLayout.LayoutParams spinnerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        spinnerParams.bottomMargin = Ui.dp(this, 14);
        card.addView(spinner, spinnerParams);

        input = Ui.input(card, HINTS[0], true);
        LinearLayout pasteRow = Ui.row(card);
        Button paste = Ui.rowButton(pasteRow, "📋 貼り付け", ACCENT, false);
        paste.setOnClickListener(v -> input.setText(Ui.paste(this)));
        Button clear = Ui.rowButton(pasteRow, "クリア", ACCENT, false);
        clear.setOnClickListener(v -> {
            input.setText("");
            output.setText("結果がここに出ます");
        });

        actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.VERTICAL);
        card.addView(actions);

        Ui.label(card, "結果");
        colorPreview = new View(this);
        colorPreview.setBackground(Ui.rounded(Ui.SURFACE_2, 14, this));
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 56));
        previewParams.bottomMargin = Ui.dp(this, 12);
        card.addView(colorPreview, previewParams);
        colorPreview.setVisibility(View.GONE);

        output = Ui.output(card, "結果がここに出ます");
        Button copy = Ui.button(card, "📋 結果をコピー", ACCENT, true);
        copy.setOnClickListener(v -> Ui.copy(this, "変換結果", output.getText().toString()));

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                toolIndex = pos;
                input.setHint(HINTS[pos]);
                colorPreview.setVisibility(pos == 5 ? View.VISIBLE : View.GONE);
                buildActions();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
        buildActions();
    }

    // 💡 変換を実行して結果かエラーを出す
    private interface Converter {
        String run(String input) throws Exception;
    }

    private void addAction(String label, boolean primary, Converter converter) {
        Button button = Ui.button(actions, label, ACCENT, primary);
        button.setOnClickListener(v -> {
            try {
                String result = converter.run(input.getText().toString());
                output.setText(result);
                if (toolIndex == 5) {
                    int[] rgb = DevLogic.parseColor(
                            input.getText().toString().trim().isEmpty()
                                    ? "#5EEAD4" : input.getText().toString());
                    colorPreview.setBackground(Ui.rounded(
                            Color.rgb(rgb[0], rgb[1], rgb[2]), 14, this));
                }
            } catch (Exception e) {
                output.setText("⚠️ " + (e.getMessage() == null
                        ? "入力を確認してください" : e.getMessage()));
            }
        });
    }

    private void buildActions() {
        actions.removeAllViews();
        switch (toolIndex) {
            case 0:
                addAction("Snowflakeを分解", true, DevLogic::snowflake);
                addAction("現在時刻のSnowflakeを作る", false, s -> DevLogic.snowflakeNow());
                break;
            case 1:
                addAction("日時へ変換", true, DevLogic::unixToDate);
                addAction("現在時刻", false, s -> DevLogic.nowUnix());
                break;
            case 2:
                addAction("整形する", true, DevLogic::jsonPretty);
                addAction("圧縮する", false, DevLogic::jsonMinify);
                break;
            case 3:
                addAction("Base64エンコード", true, DevLogic::base64Encode);
                addAction("Base64デコード", false, DevLogic::base64Decode);
                addAction("URLエンコード", false, DevLogic::urlEncode);
                addAction("URLデコード", false, DevLogic::urlDecode);
                break;
            case 4:
                addAction("SHA-256", true, s -> DevLogic.hash("SHA-256", s));
                addAction("SHA-1", false, s -> DevLogic.hash("SHA-1", s));
                addAction("UUIDを生成", false, s -> DevLogic.uuid());
                addAction("パスワード生成（英数）", false,
                        s -> DevLogic.password(parseLength(s), false));
                addAction("パスワード生成（記号あり）", false,
                        s -> DevLogic.password(parseLength(s), true));
                break;
            case 5:
                addAction("変換する", true, DevLogic::colorInfo);
                addAction("ランダムな色", false, s -> {
                    SecureRandom random = new SecureRandom();
                    String hex = String.format("#%02X%02X%02X",
                            random.nextInt(256), random.nextInt(256), random.nextInt(256));
                    input.setText(hex);
                    return DevLogic.colorInfo(hex);
                });
                break;
            default:
                addAction("数える", true, DevLogic::textStats);
                break;
        }
    }

    private int parseLength(String input) {
        try {
            return Integer.parseInt(input.trim());
        } catch (Exception e) {
            return 16;
        }
    }
}
