package jp.mabu.record.train;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jp.mabu.common.Ui;

// 📌 まぶ電車メモ（自分の電車の時刻と次発まで）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(14, 165, 233);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private final List<JSONObject> routes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("train", MODE_PRIVATE);
        load();
        buildUi();
        handler.postDelayed(this::refresh, 30000);
    }

    private void refresh() {
        buildUi();
        handler.postDelayed(this::refresh, 30000);
    }

    private void load() {
        routes.clear();
        try {
            JSONArray array = new JSONArray(prefs.getString("routes", "[]"));
            for (int i = 0; i < array.length(); i++) {
                routes.add(array.getJSONObject(i));
            }
        } catch (Exception ignored) { }
    }

    private void save() {
        JSONArray array = new JSONArray();
        for (JSONObject route : routes) {
            array.put(route);
        }
        prefs.edit().putString("routes", array.toString()).apply();
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ電車メモ",
                "よく乗る電車の時刻を登録して、次発までを見ます。30秒ごとに更新します。",
                ACCENT);
        if (routes.isEmpty()) {
            LinearLayout card = Ui.card(root);
            Ui.text(card, "まだ登録がありません。\n例: 「高崎線 下り」に 07:12, 07:31, 07:52 のように登録します。",
                    15, Ui.MUTED, false);
        }
        for (JSONObject route : routes) {
            routeCard(root, route);
        }
        addCard(root);
    }

    private void routeCard(LinearLayout root, JSONObject route) {
        LinearLayout card = Ui.card(root);
        Ui.text(card, "🚃 " + route.optString("name"), 19, Ui.TEXT, true);
        List<LocalTime> times = TrainLogic.parseTimes(route.optString("times"));
        Ui.text(card, TrainLogic.nextDepartures(times, LocalTime.now()),
                18, ACCENT, true);
        Ui.muted(card, "登録時刻: " + route.optString("times"));
        Button delete = Ui.button(card, "削除", ACCENT, false);
        delete.setTextColor(Ui.DANGER);
        delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("登録を削除しますか？")
                .setMessage(route.optString("name"))
                .setPositiveButton("削除", (d, w) -> {
                    routes.remove(route);
                    save();
                    buildUi();
                })
                .setNegativeButton("やめる", null)
                .show());
    }

    private void addCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "＋ 電車を登録");
        EditText name = Ui.input(card, "名前（例: 高崎線 下り・通学）", false);
        EditText times = Ui.input(card, "時刻（例: 07:12, 07:31, 07:52）", true);
        Button add = Ui.button(card, "登録する", ACCENT, true);
        add.setOnClickListener(v -> {
            if (name.getText().toString().trim().isEmpty()) {
                Ui.toast(this, "名前を入力してください");
                return;
            }
            if (TrainLogic.parseTimes(times.getText().toString()).isEmpty()) {
                Ui.toast(this, "時刻を HH:mm 形式で入力してください");
                return;
            }
            try {
                JSONObject route = new JSONObject();
                route.put("name", name.getText().toString().trim());
                route.put("times", times.getText().toString().trim());
                routes.add(route);
                save();
                buildUi();
            } catch (Exception ignored) { }
        });
        Ui.muted(card, "時刻は自分で登録するメモです。実際のダイヤは公式情報を確認してください。");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
