package jp.mabu.body.sensors;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.hardware.camera2.CameraManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

import jp.mabu.common.Ui;

// 📌 まぶセンサー（ライト・コンパス・水準器・環境・端末情報）
public class MainActivity extends Activity implements SensorEventListener {
    private static final int ACCENT = Color.rgb(125, 211, 252);
    private SensorManager sensorManager;
    private CameraManager cameraManager;
    private String torchCameraId;
    private boolean torchOn = false;
    private boolean sosOn = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private Button torchButton;
    private Button sosButton;
    private CompassView compassView;
    private TextView compassText;
    private LevelView levelView;
    private TextView levelText;
    private TextView environmentText;
    private TextView deviceText;

    private final float[] gravity = new float[3];
    private final float[] geomagnetic = new float[3];
    private boolean hasGravity = false;
    private boolean hasGeomagnetic = false;
    private float azimuth = 0f;
    private float lightLux = -1;
    private float pressure = -1;

    // 💡 SOS点滅（・・・－－－・・・）
    private final int[] sosPattern = {
        200, 200, 200, 200, 200, 600, 600, 200, 600, 200, 600, 600,
        200, 200, 200, 200, 200, 1400
    };
    private int sosStep = 0;
    private final Runnable sosTicker = new Runnable() {
        @Override
        public void run() {
            if (!sosOn) {
                return;
            }
            setTorch(sosStep % 2 == 0);
            handler.postDelayed(this, sosPattern[sosStep % sosPattern.length]);
            sosStep++;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        cameraManager = (CameraManager) getSystemService(CAMERA_SERVICE);
        findTorchCamera();
        buildUi();
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶセンサー",
                "ライト・方位・水平・明るさを、端末のセンサーで。", ACCENT);

        LinearLayout lightCard = Ui.card(root);
        Ui.label(lightCard, "🔦 ライト");
        torchButton = Ui.button(lightCard,
                torchCameraId == null ? "ライト非対応の端末です" : "懐中電灯を点ける",
                ACCENT, true);
        torchButton.setEnabled(torchCameraId != null);
        torchButton.setOnClickListener(v -> {
            stopSos();
            setTorch(!torchOn);
        });
        LinearLayout lightRow = Ui.row(lightCard);
        sosButton = Ui.rowButton(lightRow, "SOS点滅", ACCENT, false);
        sosButton.setEnabled(torchCameraId != null);
        sosButton.setOnClickListener(v -> toggleSos());
        Button screenLight = Ui.rowButton(lightRow, "画面ライト", ACCENT, false);
        screenLight.setOnClickListener(v -> showScreenLight());

        LinearLayout compassCard = Ui.card(root);
        compassCard.setGravity(Gravity.CENTER_HORIZONTAL);
        Ui.label(compassCard, "🧭 コンパス");
        compassView = new CompassView(this, ACCENT);
        addCentered(compassCard, compassView);
        compassText = Ui.muted(compassCard, "センサーを読み取り中…");
        compassText.setGravity(Gravity.CENTER);
        Ui.muted(compassCard, "金属や磁石の近くではずれることがあります。8の字に振ると安定します。");

        LinearLayout levelCard = Ui.card(root);
        levelCard.setGravity(Gravity.CENTER_HORIZONTAL);
        Ui.label(levelCard, "📐 水準器");
        levelView = new LevelView(this, Color.rgb(134, 239, 172));
        addCentered(levelCard, levelView);
        levelText = Ui.muted(levelCard, "センサーを読み取り中…");
        levelText.setGravity(Gravity.CENTER);

        LinearLayout envCard = Ui.card(root);
        Ui.label(envCard, "🌡️ 環境");
        environmentText = Ui.text(envCard, "読み取り中…", 15, Ui.MUTED, false);

        LinearLayout deviceCard = Ui.card(root);
        Ui.label(deviceCard, "📱 端末情報");
        deviceText = Ui.text(deviceCard, "", 15, Ui.MUTED, false);
        Button refresh = Ui.button(deviceCard, "更新する", ACCENT, false);
        refresh.setOnClickListener(v -> updateDeviceInfo());
        updateDeviceInfo();
    }

    private void addCentered(LinearLayout card, View view) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        card.addView(view, params);
    }

    // 🔦 懐中電灯
    private void findTorchCamera() {
        try {
            for (String id : cameraManager.getCameraIdList()) {
                Boolean flash = cameraManager.getCameraCharacteristics(id)
                        .get(android.hardware.camera2.CameraCharacteristics
                                .FLASH_INFO_AVAILABLE);
                if (flash != null && flash) {
                    torchCameraId = id;
                    return;
                }
            }
        } catch (Exception ignored) {
            torchCameraId = null;
        }
    }

    private void setTorch(boolean on) {
        if (torchCameraId == null) {
            return;
        }
        try {
            cameraManager.setTorchMode(torchCameraId, on);
            torchOn = on;
            torchButton.setText(on ? "懐中電灯を消す" : "懐中電灯を点ける");
        } catch (Exception e) {
            Ui.toast(this, "ライトを切り替えられませんでした");
        }
    }

    private void toggleSos() {
        if (sosOn) {
            stopSos();
            setTorch(false);
        } else {
            sosOn = true;
            sosStep = 0;
            sosButton.setText("SOSを止める");
            handler.post(sosTicker);
        }
    }

    private void stopSos() {
        sosOn = false;
        handler.removeCallbacks(sosTicker);
        if (sosButton != null) {
            sosButton.setText("SOS点滅");
        }
    }

    // 💡 画面全体を白く光らせる
    private void showScreenLight() {
        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(Color.WHITE);
        TextView hint = new TextView(this);
        hint.setText("タップで戻る");
        hint.setTextColor(Color.GRAY);
        hint.setTextSize(15);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.CENTER;
        overlay.addView(hint, params);
        WindowManager.LayoutParams windowParams = getWindow().getAttributes();
        float oldBrightness = windowParams.screenBrightness;
        windowParams.screenBrightness = 1f;
        getWindow().setAttributes(windowParams);
        setContentView(overlay);
        overlay.setOnClickListener(v -> {
            windowParams.screenBrightness = oldBrightness;
            getWindow().setAttributes(windowParams);
            buildUi();
        });
    }

    // 📱 端末情報
    private void updateDeviceInfo() {
        Intent battery = registerReceiver(null,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        String batteryText = "不明";
        if (battery != null) {
            int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            int status = battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                    || status == BatteryManager.BATTERY_STATUS_FULL;
            int temp = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
            batteryText = (level * 100 / Math.max(1, scale)) + "%"
                    + (charging ? "（充電中）" : "")
                    + (temp > 0 ? "・" + (temp / 10f) + "℃" : "");
        }
        StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
        double freeGb = stat.getAvailableBytes() / 1_000_000_000.0;
        double totalGb = stat.getTotalBytes() / 1_000_000_000.0;
        deviceText.setText("バッテリー: " + batteryText + "\n"
                + String.format(Locale.JAPAN, "空き容量: %.1f GB / %.1f GB%n",
                        freeGb, totalGb)
                + "端末: " + Build.MANUFACTURER + " " + Build.MODEL + "\n"
                + "Android: " + Build.VERSION.RELEASE
                + "（API " + Build.VERSION.SDK_INT + "）");
    }

    // 📌 センサー登録
    @Override
    protected void onResume() {
        super.onResume();
        register(Sensor.TYPE_ACCELEROMETER);
        register(Sensor.TYPE_MAGNETIC_FIELD);
        register(Sensor.TYPE_LIGHT);
        register(Sensor.TYPE_PRESSURE);
    }

    private void register(int type) {
        Sensor sensor = sensorManager.getDefaultSensor(type);
        if (sensor != null) {
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
        stopSos();
        if (torchOn) {
            setTorch(false);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        switch (event.sensor.getType()) {
            case Sensor.TYPE_ACCELEROMETER:
                System.arraycopy(event.values, 0, gravity, 0, 3);
                hasGravity = true;
                updateTilt();
                break;
            case Sensor.TYPE_MAGNETIC_FIELD:
                System.arraycopy(event.values, 0, geomagnetic, 0, 3);
                hasGeomagnetic = true;
                break;
            case Sensor.TYPE_LIGHT:
                lightLux = event.values[0];
                updateEnvironment();
                break;
            case Sensor.TYPE_PRESSURE:
                pressure = event.values[0];
                updateEnvironment();
                break;
            default:
                break;
        }
        if (hasGravity && hasGeomagnetic) {
            updateCompass();
        }
    }

    private void updateCompass() {
        float[] rotation = new float[9];
        float[] orientation = new float[3];
        if (!SensorManager.getRotationMatrix(rotation, null, gravity, geomagnetic)) {
            return;
        }
        SensorManager.getOrientation(rotation, orientation);
        float degrees = (float) Math.toDegrees(orientation[0]);
        if (degrees < 0) {
            degrees += 360;
        }
        // 💡 急な跳ねを抑える平滑化（0度またぎ対応）
        float diff = ((degrees - azimuth + 540) % 360) - 180;
        azimuth = (azimuth + diff * 0.25f + 360) % 360;
        compassView.setAzimuth(azimuth);
        String[] directions = {
            "北", "北北東", "北東", "東北東", "東", "東南東", "南東", "南南東",
            "南", "南南西", "南西", "西南西", "西", "西北西", "北西", "北北西"
        };
        String direction = directions[Math.round(azimuth / 22.5f) % 16];
        compassText.setText(String.format(Locale.JAPAN,
                "%s　%.0f°", direction, azimuth));
    }

    private void updateTilt() {
        double x = gravity[0];
        double y = gravity[1];
        double z = gravity[2];
        double pitch = Math.toDegrees(Math.atan2(y, Math.sqrt(x * x + z * z)));
        double roll = Math.toDegrees(Math.atan2(x, Math.sqrt(y * y + z * z)));
        levelView.setTilt((float) pitch, (float) roll);
        levelText.setText(String.format(Locale.JAPAN,
                "前後 %.1f°　左右 %.1f°%s", pitch, roll,
                Math.abs(pitch) < 1 && Math.abs(roll) < 1 ? "　水平です ✅" : ""));
    }

    private void updateEnvironment() {
        String light = lightLux < 0 ? "非対応"
                : String.format(Locale.JAPAN, "%.0f lux", lightLux);
        String press = pressure < 0 ? "非対応"
                : String.format(Locale.JAPAN, "%.1f hPa", pressure);
        environmentText.setText("明るさ: " + light + "\n気圧: " + press);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // 💡 精度変化では何もしない
    }
}
