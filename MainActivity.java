package com.vigilantebt.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.ToneGenerator;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.net.TrafficStats;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ImageSpan;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final String URL_LOGIN = "https://tesoroenlinea.bt.com.ve/lg";
    private static final int MONTO_MINIMO = 10;
    private static final int MONTO_MAXIMO = 500;
    private static final int MONTO_PASO = 10;
    private static final int MONTO_DEFECTO = 500;
    private static final String ORIGEN_FONDOS = "Sueldos y Salarios";
    private static final String DESTINO_FONDOS = "Ahorro";
    private static final int MAX_CUENTAS_SIMULTANEAS = 4;
    private final int[] OPCIONES_MINUTOS = {1, 3, 5, 10, 15, 20, 30};

    // Sistema de Licencias y Verificación (compatible con gestor de licencias)
    private static final String GH_REPO_OWNER = "Geojds";
    private static final String GH_REPO_NAME = "vigilante-bt";
    private static final String GH_TOKEN_B64 = "";
    private static final String LICENCIA_USUARIO_CLIENTE = "geonaldiaz1";
    private static final String LICENCIA_CLAVE_CLIENTE = "Valera25**";
    private static final String LICENCIA_DEVICE_ID_FIJO = "LIBRE";
    private static final String CLAVE_MAESTRA_VENDEDOR = "geonal11";

    // Borde verde oscuro neón para cuenta seleccionada
    private static final String COLOR_BORDE_SELECCION_NEON = "#009E42";

    // Caché en RAM compartida entre los 4 perfiles para descargar librerías JS/CSS/imágenes 1 sola vez
    private final ConcurrentHashMap<String, byte[]> cacheEstaticosRam = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Object> locksDescargaUrl = new ConcurrentHashMap<>();
    private final ExecutorService poolRedRapida = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r);
        t.setPriority(Thread.MAX_PRIORITY);
        return t;
    });

    // Contenedores principales (solo panel principal, sin pestañas ni barras extras)
    private FrameLayout frameRoot;
    private LinearLayout panelControlContainer;
    private LinearLayout webViewContainer;
    private LinearLayout barraPestanasMulti;
    private LinearLayout chromeToolbar;
    private LinearLayout omniboxPill;
    private FrameLayout escenarioMultiWeb;
    private LinearLayout contenedorMosaico;
    private LinearLayout filaMosaicoSup, filaMosaicoInf;

    private EditText edtUrlBar;
    private ImageView btnChromeBack, btnChromeReload, btnChromeNet, iconLock;
    private TextView btnChromeZoom;
    private ProgressBar chromeProgressBar;
    private LinearLayout barraZoomDesplegable;
    private TextView lblZoomActualBarra;

    private TextView badgeEstado, lblRefrescoVal, lblReloginVal, txtConsola;
    private ScrollView scrollConsola;
    private FrameLayout consoleWrapper;
    private Button btnCuenta, btnOjoPrivacidad, btnIniciar, btnDetener, btnFoldConsola;

    // Overlay de acceso (solo en primer inicio si no está recordado)
    private LinearLayout loginClienteOverlay;
    private EditText edtUserLicGlobal, edtPassLicGlobal;
    private Button btnOjoLicGlobal;
    private CheckBox chkRecordarGlobal;
    private TextView lblEstadoValidacionLic;

    private boolean usuarioOculto = false;
    private boolean consolaVisible = false; // Plegada por defecto para dar máximo espacio al banco

    // -1 = Vista Mosaico (Todas), 0..3 = Pestaña individual enfocada
    private int slotEnfocado = -1;
    // Índice del panel cuya URL se muestra
    private int slotInspeccionadoUrl = 0;
    // -1 = Ninguna cuenta marcada con borde verde oscuro neón, 0..3 = cuenta seleccionada
    private int slotSeleccionadoBorde = -1;

    private int intervaloRefresco = 3;
    private int minutosRelogin = 10;
    private int nivelZoom = 70;

    private boolean pulsoNeon = false;
    private boolean yaAvisoApertura = false;
    private boolean avisoSinInternetMostrado = false;
    private long ultimaVerificacionNubeMs = 0L;
    private ConnectivityManager.NetworkCallback networkCallback;
    private ConnectivityManager.NetworkCallback priorityNetCallback;

    private enum EstadoBot {
        DETENIDO,
        CARGANDO_LOGIN,
        ESPERANDO_ESTABILIZAR_LOGIN,
        ENVIANDO_FASE1,
        ESPERANDO_CARGA_PASS,
        ESPERANDO_ESTABILIZAR_PASS,
        ENVIANDO_FASE2,
        ESPERANDO_CARGA_INICIO,
        ESPERANDO_ESTABILIZAR_INICIO,
        NAVEGANDO_MENU,
        VIGILANDO,
        ESPERANDO_FORM_INTENTO1,
        LIMPIANDO_PANTALLA,
        ESPERANDO_FORM_INTENTO2,
        ESPERANDO_ESTABILIZAR_FORM,
        LLENANDO_COMPRA,
        COMPRANDO,
        CERRANDO_SESION,
        REINICIANDO_RED
    }

    private class SesionBot {
        final int slotIndex;
        boolean activa = false;
        boolean corriendo = false;
        String tipoDoc = "V";
        String cedula = "";
        String usuario = "";
        String contrasena = "";
        int montoCompra = MONTO_DEFECTO;
        String csrfTokenGuardado = "";

        LinearLayout tarjetaCompleta;
        LinearLayout barraCabeceraMini;
        TextView lblTituloMini;
        TextView lblEstadoMini;
        TextView btnMontoMini;
        ProgressBar barraProgresoMini;
        WebView webView;
        Button btnTabSelector;

        EstadoBot estadoActual = EstadoBot.DETENIDO;
        boolean cargandoWeb = false;
        int progresoWeb = 100;
        long tiempoInicioSesionMs = 0;
        long tiempoEstadoMs = 0;
        boolean accionEnCurso = false;
        boolean microCortePropio = false;
        int vueltaActual = 0;
        int intentoLogout = 0;
        boolean compraCompletada = false;
        String ultimaUrlValida = URL_LOGIN;

        SesionBot(int idx) {
            this.slotIndex = idx;
        }

        String nombreMostrado() {
            if (usuario == null || usuario.isEmpty()) return "Sin cuenta";
            if (usuarioOculto) return "********";
            return usuario;
        }

        boolean estaCorriendo() {
            return activa && corriendo && !compraCompletada && estadoActual != EstadoBot.DETENIDO;
        }
    }

    private final SesionBot[] sesiones = new SesionBot[MAX_CUENTAS_SIMULTANEAS];
    private Button btnTabMosaico;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;

    private static class CenteredImageSpan extends ImageSpan {
        CenteredImageSpan(Drawable d) {
            super(d);
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
            Drawable b = getDrawable();
            canvas.save();
            Paint.FontMetricsInt fm = paint.getFontMetricsInt();
            int transY = y + (fm.descent + fm.ascent - b.getBounds().bottom) / 2;
            canvas.translate(x, transY);
            b.draw(canvas);
            canvas.restore();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        getWindow().setStatusBarColor(Color.parseColor("#0F1115"));
        getWindow().setNavigationBarColor(Color.parseColor("#0F1115"));

        // Prioridad máxima de CPU y red desde el milisegundo 0
        concentrarRedAlMaximoEnEstePrograma(true);
        precalentarDnsBanco();

        prefs = getSharedPreferences("VigilanteBTPrefs", Context.MODE_PRIVATE);
        nivelZoom = prefs.getInt("zoom_web", 70);

        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            sesiones[i] = new SesionBot(i);
        }

        construirInterfazCompleta();
        inicializarLosCuatroNavegadores();
        registrarMonitorPasivoRed();
        cargarCuentasActivasGuardadas();
        iniciarCicloReloj();
    }

    @Override
    protected void onResume() {
        super.onResume();
        concentrarRedAlMaximoEnEstePrograma(true);
    }

    @Override
    protected void onDestroy() {
        try {
            concentrarRedAlMaximoEnEstePrograma(false);
        } catch (Exception ignored) {}

        try {
            ConnectivityManager cmNet = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cmNet != null && networkCallback != null) {
                cmNet.unregisterNetworkCallback(networkCallback);
            }
            if (cmNet != null && priorityNetCallback != null) {
                cmNet.unregisterNetworkCallback(priorityNetCallback);
            }
        } catch (Exception ignored) {}

        try {
            for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
                WebView wv = sesiones[i].webView;
                if (wv != null) {
                    ejecutarScriptLogoutDirecto(sesiones[i]);
                    wv.stopLoading();
                    wv.clearCache(true);
                    wv.clearHistory();
                    wv.clearFormData();
                }
                limpiarDatosPerfilAislado(i);
            }
            CookieManager cm = CookieManager.getInstance();
            cm.removeAllCookies(null);
            cm.flush();
            WebStorage.getInstance().deleteAllData();
        } catch (Exception ignored) {}
        super.onDestroy();
    }

    // =========================================================================================
    // PRIORIDAD MÁXIMA DE INTERNET Y DATOS + CACHÉ EN RAM COMPARTIDA ENTRE LOS 4 PERFILES
    // =========================================================================================
    private void precalentarDnsBanco() {
        poolRedRapida.execute(() -> {
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_DISPLAY);
                TrafficStats.setThreadStatsTag(0xB795);
                InetAddress.getAllByName("tesoroenlinea.bt.com.ve");
            } catch (Throwable ignored) {}
        });
    }

    private void concentrarRedAlMaximoEnEstePrograma(boolean activarPrioridadMaxima) {
        try {
            System.setProperty("http.keepAlive", "true");
            System.setProperty("http.maxConnections", "24");
            Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_DISPLAY);
            TrafficStats.setThreadStatsTag(0xB795);

            final ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return;

            if (!activarPrioridadMaxima) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    cm.bindProcessToNetwork(null);
                }
                return;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network redActiva = cm.getActiveNetwork();
                if (redActiva != null) {
                    cm.bindProcessToNetwork(redActiva);
                }
                if (priorityNetCallback == null) {
                    priorityNetCallback = new ConnectivityManager.NetworkCallback() {
                        @Override
                        public void onAvailable(Network network) {
                            try {
                                cm.bindProcessToNetwork(network);
                            } catch (Throwable ignored) {}
                        }
                    };
                    try {
                        NetworkRequest req = new NetworkRequest.Builder()
                                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                                .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_RESTRICTED)
                                .build();
                        cm.requestNetwork(req, priorityNetCallback);
                    } catch (Throwable ignored) {
                        priorityNetCallback = null;
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    private boolean esRecursoEstaticoCacheable(String urlLower) {
        if (urlLower == null || !urlLower.contains("tesoroenlinea.bt.com.ve")) return false;
        String pathOnly = urlLower;
        int qIdx = pathOnly.indexOf('?');
        if (qIdx != -1) pathOnly = pathOnly.substring(0, qIdx);
        if (pathOnly.contains("/livewire/")) return false;
        return pathOnly.endsWith(".js") || pathOnly.endsWith(".css")
                || pathOnly.endsWith(".png") || pathOnly.endsWith(".jpg")
                || pathOnly.endsWith(".jpeg") || pathOnly.endsWith(".gif")
                || pathOnly.endsWith(".webp") || pathOnly.endsWith(".svg")
                || pathOnly.endsWith(".ico") || pathOnly.endsWith(".woff")
                || pathOnly.endsWith(".woff2") || pathOnly.endsWith(".ttf");
    }

    private String obtenerMimeDeUrl(String urlLower) {
        String pathOnly = urlLower;
        int qIdx = pathOnly.indexOf('?');
        if (qIdx != -1) pathOnly = pathOnly.substring(0, qIdx);
        if (pathOnly.endsWith(".css")) return "text/css";
        if (pathOnly.endsWith(".js")) return "application/javascript";
        if (pathOnly.endsWith(".png")) return "image/png";
        if (pathOnly.endsWith(".jpg") || pathOnly.endsWith(".jpeg")) return "image/jpeg";
        if (pathOnly.endsWith(".gif")) return "image/gif";
        if (pathOnly.endsWith(".webp")) return "image/webp";
        if (pathOnly.endsWith(".svg")) return "image/svg+xml";
        if (pathOnly.endsWith(".ico")) return "image/x-icon";
        if (pathOnly.endsWith(".woff2")) return "font/woff2";
        if (pathOnly.endsWith(".woff")) return "font/woff";
        if (pathOnly.endsWith(".ttf")) return "font/ttf";
        return "application/octet-stream";
    }

    private WebResourceResponse construirRespuestaDesdeBytes(String mime, byte[] data) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Control-Allow-Origin", "*");
        headers.put("Cache-Control", "public, max-age=86400");
        return new WebResourceResponse(mime, "UTF-8", 200, "OK", headers, new ByteArrayInputStream(data));
    }

    private WebResourceResponse obtenerEstaticoDesdeRam(String urlStr) {
        try {
            String low = urlStr.toLowerCase(Locale.ROOT);
            String mime = obtenerMimeDeUrl(low);
            byte[] cached = cacheEstaticosRam.get(urlStr);
            if (cached != null && cached.length > 0) {
                return construirRespuestaDesdeBytes(mime, cached);
            }

            // Evitar descargar el mismo archivo 4 veces en paralelo desde los 4 perfiles
            Object lock = locksDescargaUrl.computeIfAbsent(urlStr, k -> new Object());
            synchronized (lock) {
                cached = cacheEstaticosRam.get(urlStr);
                if (cached != null && cached.length > 0) {
                    return construirRespuestaDesdeBytes(mime, cached);
                }
                TrafficStats.setThreadStatsTag(0xB795);
                HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection(Proxy.NO_PROXY);
                conn.setConnectTimeout(4500);
                conn.setReadTimeout(6000);
                conn.setUseCaches(true);
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36");
                conn.setRequestProperty("Accept", "*/*");
                conn.setRequestProperty("Connection", "keep-alive");

                if (conn.getResponseCode() == 200) {
                    InputStream is = conn.getInputStream();
                    ByteArrayOutputStream bos = new ByteArrayOutputStream(16384);
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = is.read(buf)) != -1) {
                        bos.write(buf, 0, n);
                    }
                    is.close();
                    byte[] bytes = bos.toByteArray();
                    if (bytes.length > 0) {
                        cacheEstaticosRam.put(urlStr, bytes);
                        return construirRespuestaDesdeBytes(mime, bytes);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    // =========================================================================================
    // SELECCIÓN DE CUENTA CON BORDE VERDE OSCURO NEÓN
    // =========================================================================================
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getActionMasked() == MotionEvent.ACTION_DOWN
                && (loginClienteOverlay == null || loginClienteOverlay.getVisibility() != View.VISIBLE)) {
            int rawX = (int) ev.getRawX();
            int rawY = (int) ev.getRawY();

            int tocadoSlot = -1;
            for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
                SesionBot s = sesiones[i];
                if (s.activa && s.tarjetaCompleta != null && vistaContienePunto(s.tarjetaCompleta, rawX, rawY)) {
                    tocadoSlot = i;
                    break;
                }
            }

            if (tocadoSlot >= 0) {
                if (slotSeleccionadoBorde != tocadoSlot) {
                    seleccionarCuentaBorde(tocadoSlot);
                }
            } else {
                boolean tocoMando = vistaContienePunto(btnDetener, rawX, rawY)
                        || vistaContienePunto(btnIniciar, rawX, rawY)
                        || vistaContienePunto(btnChromeReload, rawX, rawY)
                        || vistaContienePunto(btnChromeBack, rawX, rawY)
                        || vistaContienePunto(btnChromeNet, rawX, rawY)
                        || vistaContienePunto(omniboxPill, rawX, rawY)
                        || vistaContienePunto(barraZoomDesplegable, rawX, rawY);
                if (!tocoMando && slotSeleccionadoBorde != -1) {
                    seleccionarCuentaBorde(-1);
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    private boolean vistaContienePunto(View v, int rawX, int rawY) {
        if (v == null || v.getVisibility() != View.VISIBLE || !v.isShown()) return false;
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        int w = v.getWidth();
        int h = v.getHeight();
        if (w <= 2 || h <= 2) return false;
        Rect r = new Rect(loc[0], loc[1], loc[0] + w, loc[1] + h);
        return r.contains(rawX, rawY);
    }

    private void seleccionarCuentaBorde(int slotIdx) {
        if (slotIdx >= 0 && slotIdx < MAX_CUENTAS_SIMULTANEAS && sesiones[slotIdx].activa) {
            slotSeleccionadoBorde = slotIdx;
            if (slotInspeccionadoUrl != slotIdx) {
                slotInspeccionadoUrl = slotIdx;
                sincronizarBarraUrlConSesionActiva();
                actualizarBarraCargaSuperior();
            }
        } else {
            slotSeleccionadoBorde = -1;
        }
        actualizarBordesSeleccionCuentas();
        actualizarBotonesMandoSegunSeleccion();
    }

    private void actualizarBordesSeleccionCuentas() {
        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            SesionBot s = sesiones[i];
            if (s == null || s.tarjetaCompleta == null) continue;
            boolean sel = (slotSeleccionadoBorde == i && s.activa);
            if (sel) {
                GradientDrawable gdSel = new GradientDrawable();
                gdSel.setColor(Color.parseColor("#18181B"));
                gdSel.setCornerRadius(dp(6));
                gdSel.setStroke(dp(2.5f), Color.parseColor(COLOR_BORDE_SELECCION_NEON));
                s.tarjetaCompleta.setBackground(gdSel);
            } else {
                s.tarjetaCompleta.setBackground(fondoRedondeadoConBorde("#18181B", "#2E3035", 6, 1));
            }
        }
    }

    // =========================================================================================
    // SISTEMA DE LICENCIAS (VERIFICACIÓN EN NUBE / LOCAL - ENTRADA INSTANTÁNEA SI RECORDADO)
    // =========================================================================================
    private String obtenerDeviceIdUnico() {
        try {
            String rawId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
            if (rawId != null && rawId.length() >= 6) {
                return rawId.toUpperCase(Locale.ROOT);
            }
        } catch (Exception ignored) {}
        return "VBT-" + Build.BOARD.toUpperCase(Locale.ROOT);
    }

    private String decodificarTokenGitHub() {
        try {
            if (GH_TOKEN_B64 == null || GH_TOKEN_B64.isEmpty()) return "";
            if (GH_TOKEN_B64.matches("^[0-9a-fA-F]+$") && GH_TOKEN_B64.length() % 2 == 0) {
                int len = GH_TOKEN_B64.length();
                byte[] out = new byte[len / 2];
                for (int i = 0; i < len; i += 2) {
                    out[i / 2] = (byte) (Integer.parseInt(GH_TOKEN_B64.substring(i, i + 2), 16) ^ 0x5A);
                }
                return new String(out, StandardCharsets.UTF_8).trim();
            }
            return new String(Base64.decode(GH_TOKEN_B64, Base64.DEFAULT), StandardCharsets.UTF_8).trim();
        } catch (Exception e) {
            return "";
        }
    }

    private void mostrarAlertaCuentaDesactivada(String detalleExtra) {
        runOnUiThread(() -> {
            detenerTodasLasCuentasSilencioso();
            if (loginClienteOverlay != null) {
                loginClienteOverlay.setVisibility(View.VISIBLE);
            }
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Cuenta Desactivada")
                    .setMessage(detalleExtra != null && !detalleExtra.isEmpty()
                            ? detalleExtra
                            : "Tu sesión no es válida o esta cuenta ha sido desactivada por el administrador.")
                    .setPositiveButton("Aceptar", null)
                    .show();
        });
    }

    private void guardarDatosExitoLoginLicencia(String usr, String clv, boolean recordar, String deviceId) {
        prefs.edit()
                .putBoolean("sesion_cliente_recordada_v3", recordar)
                .putString("usr_licencia_activa_v3", usr)
                .putString("clv_licencia_activa_v3", clv)
                .putString("device_id_vinculado_v3", deviceId)
                .apply();
    }

    private void validarCredencialesEnNubeOLocal(final String usrInput, final String clvInput, final boolean recordarChecked, final boolean esChequeoSilencioso) {
        final String miDeviceId = obtenerDeviceIdUnico();

        if (clvInput.equals(CLAVE_MAESTRA_VENDEDOR)) {
            guardarDatosExitoLoginLicencia(usrInput, clvInput, recordarChecked, miDeviceId);
            if (loginClienteOverlay != null) loginClienteOverlay.setVisibility(View.GONE);
            if (!esChequeoSilencioso) {
                Toast.makeText(this, "Dispositivo autorizado con Clave Maestra", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        if (!esChequeoSilencioso && lblEstadoValidacionLic != null) {
            lblEstadoValidacionLic.setVisibility(View.VISIBLE);
            lblEstadoValidacionLic.setText("Verificando licencia...");
            lblEstadoValidacionLic.setTextColor(Color.parseColor("#38BDF8"));
        }

        poolRedRapida.execute(() -> {
            String tokenGh = decodificarTokenGitHub();
            boolean verificadoEnNube = false;

            if (!tokenGh.isEmpty() || !GH_REPO_OWNER.isEmpty()) {
                try {
                    String apiUrl = "https://api.github.com/repos/" + GH_REPO_OWNER + "/" + GH_REPO_NAME + "/contents/licencias.json";
                    HttpURLConnection conn = (HttpURLConnection) new URL(apiUrl).openConnection(Proxy.NO_PROXY);
                    conn.setUseCaches(false);
                    conn.setConnectTimeout(6000);
                    conn.setReadTimeout(6000);
                    conn.setRequestMethod("GET");
                    conn.setRequestProperty("Accept", "application/vnd.github.v3+json");
                    if (!tokenGh.isEmpty()) {
                        conn.setRequestProperty("Authorization", "token " + tokenGh);
                    }

                    int code = conn.getResponseCode();
                    if (code == 200) {
                        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                        br.close();

                        JSONObject metaJson = new JSONObject(sb.toString());
                        String shaArchivo = metaJson.optString("sha", "");
                        String contentB64 = metaJson.optString("content", "").replaceAll("\\s+", "");
                        String jsonText = new String(Base64.decode(contentB64, Base64.DEFAULT), StandardCharsets.UTF_8);

                        JSONArray listaUsuarios = new JSONArray(jsonText);
                        verificadoEnNube = true;
                        JSONObject usuarioEncontrado = null;

                        for (int i = 0; i < listaUsuarios.length(); i++) {
                            JSONObject obj = listaUsuarios.optJSONObject(i);
                            if (obj != null && obj.optString("usuario", "").equalsIgnoreCase(usrInput)) {
                                usuarioEncontrado = obj;
                                break;
                            }
                        }

                        if (usuarioEncontrado == null) {
                            runOnUiThread(() -> {
                                if (lblEstadoValidacionLic != null) lblEstadoValidacionLic.setVisibility(View.GONE);
                                if (esChequeoSilencioso) {
                                    mostrarAlertaCuentaDesactivada("Tu usuario ya no se encuentra activo en el sistema.");
                                } else {
                                    Toast.makeText(MainActivity.this, "Usuario no registrado", Toast.LENGTH_SHORT).show();
                                }
                            });
                            return;
                        }

                        if (!usuarioEncontrado.optBoolean("activo", true)) {
                            mostrarAlertaCuentaDesactivada("Esta cuenta ha sido desactivada. Tu sesión ya no es válida.");
                            return;
                        }

                        if (!usuarioEncontrado.optString("clave", "").equals(clvInput)) {
                            runOnUiThread(() -> {
                                if (lblEstadoValidacionLic != null) lblEstadoValidacionLic.setVisibility(View.GONE);
                                if (esChequeoSilencioso) {
                                    mostrarAlertaCuentaDesactivada("La contraseña de tu cuenta fue modificada. Inicia sesión nuevamente.");
                                } else {
                                    Toast.makeText(MainActivity.this, "Contraseña incorrecta", Toast.LENGTH_SHORT).show();
                                }
                            });
                            return;
                        }

                        String deviceRegistrado = usuarioEncontrado.optString("device", "LIBRE").trim();
                        if (!deviceRegistrado.equalsIgnoreCase("LIBRE")
                                && !deviceRegistrado.isEmpty()
                                && !deviceRegistrado.equalsIgnoreCase(miDeviceId)) {
                            runOnUiThread(() -> {
                                if (lblEstadoValidacionLic != null) lblEstadoValidacionLic.setVisibility(View.GONE);
                                mostrarAlertaCuentaDesactivada("Este usuario ya está vinculado a otro teléfono (ID: " + deviceRegistrado + ").");
                            });
                            return;
                        }

                        if (deviceRegistrado.equalsIgnoreCase("LIBRE") && !tokenGh.isEmpty() && !shaArchivo.isEmpty()) {
                            try {
                                usuarioEncontrado.put("device", miDeviceId);
                                String nuevoContenidoB64 = Base64.encodeToString(
                                        listaUsuarios.toString(2).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
                                JSONObject bodyPut = new JSONObject();
                                bodyPut.put("message", "Vincular dispositivo " + usrInput + " [skip ci]");
                                bodyPut.put("content", nuevoContenidoB64);
                                bodyPut.put("sha", shaArchivo);

                                HttpURLConnection putConn = (HttpURLConnection) new URL(apiUrl).openConnection(Proxy.NO_PROXY);
                                putConn.setConnectTimeout(6000);
                                putConn.setReadTimeout(6000);
                                putConn.setRequestMethod("PUT");
                                putConn.setDoOutput(true);
                                putConn.setRequestProperty("Accept", "application/vnd.github.v3+json");
                                putConn.setRequestProperty("Authorization", "token " + tokenGh);
                                putConn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                                OutputStream os = putConn.getOutputStream();
                                os.write(bodyPut.toString().getBytes(StandardCharsets.UTF_8));
                                os.flush();
                                os.close();
                                putConn.getResponseCode();
                            } catch (Exception ignored) {}
                        }

                        runOnUiThread(() -> {
                            if (lblEstadoValidacionLic != null) lblEstadoValidacionLic.setVisibility(View.GONE);
                            if (!esChequeoSilencioso) {
                                guardarDatosExitoLoginLicencia(usrInput, clvInput, recordarChecked, miDeviceId);
                            }
                            if (loginClienteOverlay != null) loginClienteOverlay.setVisibility(View.GONE);
                        });
                        return;
                    }
                } catch (Exception ignored) {}
            }

            if (!verificadoEnNube) {
                runOnUiThread(() -> {
                    if (lblEstadoValidacionLic != null) lblEstadoValidacionLic.setVisibility(View.GONE);
                    if (esChequeoSilencioso) return;

                    if (!usrInput.equalsIgnoreCase(LICENCIA_USUARIO_CLIENTE)) {
                        Toast.makeText(MainActivity.this, "Usuario incorrecto", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!clvInput.equals(LICENCIA_CLAVE_CLIENTE)) {
                        Toast.makeText(MainActivity.this, "Contraseña incorrecta", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!LICENCIA_DEVICE_ID_FIJO.equalsIgnoreCase("LIBRE")
                            && !LICENCIA_DEVICE_ID_FIJO.equalsIgnoreCase(miDeviceId)) {
                        mostrarAlertaCuentaDesactivada("Esta licencia pertenece a otro dispositivo (" + LICENCIA_DEVICE_ID_FIJO + ").");
                        return;
                    }

                    guardarDatosExitoLoginLicencia(usrInput, clvInput, recordarChecked, miDeviceId);
                    if (loginClienteOverlay != null) loginClienteOverlay.setVisibility(View.GONE);
                });
            }
        });
    }

    private LinearLayout construirOverlayLoginCliente() {
        final String miDeviceId = obtenerDeviceIdUnico();
        boolean yaRecordado = prefs.getBoolean("sesion_cliente_recordada_v3", false);
        String usrGuardado = prefs.getString("usr_licencia_activa_v3", "");
        String clvGuardada = prefs.getString("clv_licencia_activa_v3", "");

        LinearLayout overlay = new LinearLayout(this);
        overlay.setOrientation(LinearLayout.VERTICAL);
        overlay.setGravity(Gravity.CENTER);
        overlay.setBackgroundColor(Color.parseColor("#0B0F19"));
        overlay.setPadding(dp(24), dp(24), dp(24), dp(24));
        overlay.setClickable(true);
        overlay.setElevation(dp(90));
        overlay.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Si ya está recordado, entra directo al bot sin bloquear la pantalla y verifica en segundo plano
        if (yaRecordado && !usrGuardado.isEmpty() && !clvGuardada.isEmpty()) {
            overlay.setVisibility(View.GONE);
            validarCredencialesEnNubeOLocal(usrGuardado, clvGuardada, true, true);
        }

        LinearLayout cardLogin = new LinearLayout(this);
        cardLogin.setOrientation(LinearLayout.VERTICAL);
        cardLogin.setGravity(Gravity.CENTER_HORIZONTAL);
        cardLogin.setPadding(dp(20), dp(22), dp(20), dp(20));
        cardLogin.setBackground(fondoRedondeadoConBorde("#141C2F", "#2563EB", 18, 1));

        ImageView logo = new ImageView(this);
        logo.setImageBitmap(crearLogoTransparenteBT());
        LinearLayout.LayoutParams lpLogo = new LinearLayout.LayoutParams(dp(54), dp(54));
        lpLogo.setMargins(0, 0, 0, dp(10));
        cardLogin.addView(logo, lpLogo);

        TextView tit = crearTexto("Acceso Vigilante BT", "#F8FAFC", 19f, true);
        tit.setGravity(Gravity.CENTER);
        cardLogin.addView(tit, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView sub = crearTexto("Ingresa tu usuario y contraseña para continuar.", "#93C5FD", 11.5f, false);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(4), 0, dp(14));
        cardLogin.addView(sub, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView lblDev = crearTexto("ID de Dispositivo: " + miDeviceId + " (Toca para copiar)", "#38BDF8", 10.5f, true);
        lblDev.setGravity(Gravity.CENTER);
        lblDev.setPadding(dp(12), dp(6), dp(12), dp(6));
        lblDev.setBackground(fondoRedondeadoConBorde("#0F172A", "#1E3A8A", 10, 1));
        lblDev.setOnClickListener(v -> {
            ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb != null) {
                cb.setPrimaryClip(ClipData.newPlainText("ID Dispositivo", miDeviceId));
                Toast.makeText(this, "ID de Dispositivo copiado", Toast.LENGTH_SHORT).show();
            }
        });
        LinearLayout.LayoutParams lpDev = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpDev.setMargins(0, 0, 0, dp(14));
        cardLogin.addView(lblDev, lpDev);

        edtUserLicGlobal = new EditText(this);
        edtUserLicGlobal.setHint("Usuario");
        edtUserLicGlobal.setTextSize(13.5f);
        edtUserLicGlobal.setHintTextColor(Color.parseColor("#64748B"));
        edtUserLicGlobal.setTextColor(Color.parseColor("#F8FAFC"));
        edtUserLicGlobal.setSingleLine(true);
        edtUserLicGlobal.setBackground(fondoRedondeadoConBorde("#0B0F19", "#334155", 10, 1));
        edtUserLicGlobal.setPadding(dp(12), dp(8), dp(12), dp(8));
        if (yaRecordado && !usrGuardado.isEmpty()) edtUserLicGlobal.setText(usrGuardado);
        LinearLayout.LayoutParams lpInput = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        lpInput.setMargins(0, 0, 0, dp(10));
        cardLogin.addView(edtUserLicGlobal, lpInput);

        LinearLayout filaPassLic = new LinearLayout(this);
        filaPassLic.setOrientation(LinearLayout.HORIZONTAL);
        filaPassLic.setGravity(Gravity.CENTER_VERTICAL);

        edtPassLicGlobal = new EditText(this);
        edtPassLicGlobal.setHint("Contraseña");
        edtPassLicGlobal.setTextSize(13.5f);
        edtPassLicGlobal.setHintTextColor(Color.parseColor("#64748B"));
        edtPassLicGlobal.setTextColor(Color.parseColor("#F8FAFC"));
        edtPassLicGlobal.setSingleLine(true);
        edtPassLicGlobal.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        edtPassLicGlobal.setTransformationMethod(PasswordTransformationMethod.getInstance());
        edtPassLicGlobal.setBackground(fondoRedondeadoConBorde("#0B0F19", "#334155", 10, 1));
        edtPassLicGlobal.setPadding(dp(12), dp(8), dp(12), dp(8));
        if (yaRecordado && !clvGuardada.isEmpty()) edtPassLicGlobal.setText(clvGuardada);

        btnOjoLicGlobal = crearBotonConIcono("EYE_OFF", "", "#1E293B", "#F8FAFC", 12, null);
        btnOjoLicGlobal.setOnClickListener(v -> toggleCampoOjo(edtPassLicGlobal, btnOjoLicGlobal));

        LinearLayout.LayoutParams lpEdtPass = new LinearLayout.LayoutParams(0, dp(40), 1f);
        lpEdtPass.setMargins(0, 0, dp(6), 0);
        filaPassLic.addView(edtPassLicGlobal, lpEdtPass);
        filaPassLic.addView(btnOjoLicGlobal, new LinearLayout.LayoutParams(dp(40), dp(40)));
        cardLogin.addView(filaPassLic, lpInput);

        chkRecordarGlobal = new CheckBox(this);
        chkRecordarGlobal.setText("Recordar siempre");
        chkRecordarGlobal.setTextColor(Color.parseColor("#E2E8F0"));
        chkRecordarGlobal.setTextSize(12f);
        chkRecordarGlobal.setChecked(yaRecordado || usrGuardado.isEmpty());
        LinearLayout.LayoutParams lpChk = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpChk.setMargins(0, dp(2), 0, dp(10));
        cardLogin.addView(chkRecordarGlobal, lpChk);

        lblEstadoValidacionLic = crearTexto("", "#38BDF8", 11f, true);
        lblEstadoValidacionLic.setGravity(Gravity.CENTER);
        lblEstadoValidacionLic.setVisibility(View.GONE);
        lblEstadoValidacionLic.setPadding(0, 0, 0, dp(8));
        cardLogin.addView(lblEstadoValidacionLic, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button btnEntrarLic = crearBotonConIcono("CHECK", "Iniciar sesión", "#2563EB", "#FFFFFF", 13, () -> {
            String uIngresado = edtUserLicGlobal.getText().toString().trim();
            String pIngresada = edtPassLicGlobal.getText().toString().trim();
            if (uIngresado.isEmpty() || pIngresada.isEmpty()) {
                Toast.makeText(this, "Ingresa tu usuario y contraseña", Toast.LENGTH_SHORT).show();
                return;
            }
            validarCredencialesEnNubeOLocal(uIngresado, pIngresada, chkRecordarGlobal.isChecked(), false);
        });
        cardLogin.addView(btnEntrarLic, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(42)));

        overlay.addView(cardLogin, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return overlay;
    }

    // =========================================================================================
    // MONTO DE COMPRA INDEPENDIENTE POR CUENTA (500$ POR DEFECTO)
    // =========================================================================================
    private boolean esMontoValido(int valor) {
        return valor >= MONTO_MINIMO && valor <= MONTO_MAXIMO && (valor % MONTO_PASO == 0);
    }

    private String obtenerMontoCuentaFormateado(SesionBot s) {
        int m = (s != null && esMontoValido(s.montoCompra)) ? s.montoCompra : MONTO_DEFECTO;
        return m + ",00";
    }

    private void actualizarMontoCuenta(SesionBot s, int nuevoMonto) {
        if (s == null || !s.activa || s.usuario.isEmpty()) return;
        s.montoCompra = nuevoMonto;
        try {
            JSONObject todas = obtenerCuentasGuardadas();
            JSONObject obj = todas.optJSONObject(s.usuario);
            if (obj != null) {
                obj.put("monto", nuevoMonto);
                todas.put(s.usuario, obj);
                prefs.edit().putString("cuentas_json", todas.toString()).apply();
            }
        } catch (Exception ignored) {}
        if (s.btnMontoMini != null) {
            s.btnMontoMini.setText(nuevoMonto + "$");
        }
        logCuenta(s, "[MONTO] Monto configurado en: " + obtenerMontoCuentaFormateado(s) + " $");
    }

    private interface MontoCallback {
        void onMontoGuardado(int nuevoMonto);
    }

    private void mostrarPopupMontoCuenta(final SesionBot s) {
        if (s == null || !s.activa) return;
        mostrarPopupMontoGenerico(s.nombreMostrado(), s.montoCompra, (valor) -> actualizarMontoCuenta(s, valor));
    }

    private void mostrarPopupMontoGenerico(final String nombreMostrar, final int montoInicial, final MontoCallback callback) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(16), dp(14), dp(16), dp(14));
        layout.setBackgroundColor(Color.parseColor("#18181B"));

        TextView titulo = crearTexto("Monto de Compra • " + nombreMostrar, "#F4F4F5", 14.5f, true);
        titulo.setPadding(0, 0, 0, dp(4));
        layout.addView(titulo);

        TextView sub = crearTexto("Solo múltiplos de 10 (Mínimo: 10 $ | Máximo: 500 $)", "#A1A1AA", 11, false);
        sub.setPadding(0, 0, 0, dp(10));
        layout.addView(sub);

        final EditText edtMonto = new EditText(this);
        edtMonto.setHint("Ej: 200, 300, 500");
        edtMonto.setHintTextColor(Color.parseColor("#94A3B8"));
        edtMonto.setTextColor(Color.parseColor("#4ADE80"));
        edtMonto.setTextSize(16);
        edtMonto.setTypeface(null, Typeface.BOLD);
        edtMonto.setGravity(Gravity.CENTER);
        edtMonto.setInputType(InputType.TYPE_CLASS_NUMBER);
        edtMonto.setText(String.valueOf(esMontoValido(montoInicial) ? montoInicial : MONTO_DEFECTO));
        edtMonto.setSelection(edtMonto.getText().length());
        edtMonto.setBackground(fondoRedondeadoConBorde("#27272A", "#3F3F46", 8, 1));
        edtMonto.setPadding(dp(10), dp(10), dp(10), dp(10));
        layout.addView(edtMonto, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));

        final TextView lblErrorMonto = crearTexto("", "#FCA5A5", 11, true);
        lblErrorMonto.setGravity(Gravity.CENTER);
        lblErrorMonto.setPadding(0, dp(6), 0, dp(2));
        lblErrorMonto.setVisibility(View.GONE);
        layout.addView(lblErrorMonto);

        LinearLayout filaAtajos = new LinearLayout(this);
        filaAtajos.setOrientation(LinearLayout.HORIZONTAL);
        filaAtajos.setPadding(0, dp(8), 0, dp(10));
        int[] presets = {100, 200, 300, 400, 500};
        for (final int pVal : presets) {
            Button btnP = crearBoton(String.valueOf(pVal), "#27272A", "#E4E4E7", 11, () -> {
                edtMonto.setText(String.valueOf(pVal));
                edtMonto.setSelection(edtMonto.getText().length());
                lblErrorMonto.setVisibility(View.GONE);
            });
            LinearLayout.LayoutParams lpP = new LinearLayout.LayoutParams(0, dp(32), 1f);
            lpP.setMargins(dp(2), 0, dp(2), 0);
            filaAtajos.addView(btnP, lpP);
        }
        layout.addView(filaAtajos);

        builder.setView(layout);
        final AlertDialog dialog = builder.create();

        LinearLayout filaAcciones = new LinearLayout(this);
        filaAcciones.setOrientation(LinearLayout.HORIZONTAL);

        Button btnCancelar = crearBoton("Cancelar", "#3F3F46", "#F4F4F5", 12, dialog::dismiss);
        Button btnGuardar = crearBotonConIcono("CHECK", "Guardar", "#16A34A", "#FFFFFF", 12, () -> {
            String txt = edtMonto.getText().toString().trim();
            if (txt.isEmpty()) {
                lblErrorMonto.setText("Ingresa un monto entre 10 y 500.");
                lblErrorMonto.setVisibility(View.VISIBLE);
                return;
            }
            int valorIngresado;
            try {
                valorIngresado = Integer.parseInt(txt);
            } catch (NumberFormatException e) {
                lblErrorMonto.setText("Ingresa solo números enteros.");
                lblErrorMonto.setVisibility(View.VISIBLE);
                return;
            }
            if (valorIngresado < MONTO_MINIMO) {
                lblErrorMonto.setText("El monto mínimo permitido es 10 $.");
                lblErrorMonto.setVisibility(View.VISIBLE);
                return;
            }
            if (valorIngresado > MONTO_MAXIMO) {
                lblErrorMonto.setText("El monto máximo permitido es 500 $.");
                lblErrorMonto.setVisibility(View.VISIBLE);
                return;
            }
            if (valorIngresado % MONTO_PASO != 0) {
                lblErrorMonto.setText("Solo se permiten múltiplos de 10 (ej: 10, 20, 200, 300, 500).");
                lblErrorMonto.setVisibility(View.VISIBLE);
                return;
            }

            if (callback != null) callback.onMontoGuardado(valorIngresado);
            Toast.makeText(this, nombreMostrar + ": monto actualizado a " + valorIngresado + " $", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        LinearLayout.LayoutParams lpAcc = new LinearLayout.LayoutParams(0, dp(38), 1f);
        lpAcc.setMargins(dp(3), 0, dp(3), 0);
        filaAcciones.addView(btnCancelar, lpAcc);
        filaAcciones.addView(btnGuardar, lpAcc);
        layout.addView(filaAcciones);

        dialog.show();
    }

    // =========================================================================================
    // UTILIDADES VISUALES, ICONOS Y ALERTAS SONORAS/HÁPTICAS
    // =========================================================================================
    private int dp(int val) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, val, getResources().getDisplayMetrics()
        );
    }

    private int dp(float val) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, val, getResources().getDisplayMetrics()
        );
    }

    private GradientDrawable fondoRedondeado(String colorHex, int radioDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(colorHex));
        gd.setCornerRadius(dp(radioDp));
        return gd;
    }

    private GradientDrawable fondoRedondeadoConBorde(String colorHex, String bordeHex, int radioDp, int grosorBordeDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(colorHex));
        gd.setCornerRadius(dp(radioDp));
        gd.setStroke(dp(grosorBordeDp), Color.parseColor(bordeHex));
        return gd;
    }

    private Drawable crearDrawableBarraCarga(String bgHex, String fgHex) {
        ColorDrawable bgTrack = new ColorDrawable(Color.parseColor(bgHex));
        ClipDrawable fgProg = new ClipDrawable(new ColorDrawable(Color.parseColor(fgHex)), Gravity.START, ClipDrawable.HORIZONTAL);
        LayerDrawable progressLayer = new LayerDrawable(new Drawable[]{bgTrack, fgProg});
        progressLayer.setId(0, android.R.id.background);
        progressLayer.setId(1, android.R.id.progress);
        return progressLayer;
    }

    private void vibrarDispositivo(boolean esCompraExitosa) {
        runOnUiThread(() -> {
            try {
                if (frameRoot != null) {
                    frameRoot.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS,
                            HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
                }
            } catch (Exception ignored) {}
            try {
                Vibrator vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                if (vib != null && vib.hasVibrator()) {
                    long dur = esCompraExitosa ? 240L : 130L;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        if (esCompraExitosa) {
                            vib.vibrate(VibrationEffect.createWaveform(new long[]{0, 120, 55, 240}, new int[]{0, 220, 0, 220}, -1));
                        } else {
                            vib.vibrate(VibrationEffect.createOneShot(dur, 210));
                        }
                    } else {
                        vib.vibrate(dur);
                    }
                }
            } catch (Exception ignored) {}
        });
    }

    private void sonarAlertaOrdinaria() {
        vibrarDispositivo(false);
        poolRedRapida.execute(() -> {
            try {
                ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_ALARM, 100);
                for (int i = 0; i < 2; i++) {
                    tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 180);
                    Thread.sleep(240);
                }
                tg.release();
            } catch (Exception ignored) {}
        });
    }

    private void sonarAlertaCompraExitosa() {
        vibrarDispositivo(true);
        poolRedRapida.execute(() -> {
            try {
                int sampleRate = 44100;
                int durMs = 680;
                int numSamples = (sampleRate * durMs) / 1000;
                short[] buffer = new short[numSamples];
                java.util.Random rng = new java.util.Random(777);
                for (int i = 0; i < numSamples; i++) {
                    double t = (double) i / sampleRate;
                    double val;
                    if (t < 0.085) {
                        double envCha = Math.exp(-t * 42.0);
                        double noise = (rng.nextDouble() * 2.0 - 1.0) * 0.45;
                        double lever = 0.40 * Math.sin(2.0 * Math.PI * 1480.0 * t)
                                + 0.35 * Math.sin(2.0 * Math.PI * 2960.0 * t);
                        val = (noise + lever) * envCha;
                    } else if (t < 0.115) {
                        double tc = t - 0.085;
                        val = 0.65 * Math.sin(2.0 * Math.PI * 3520.0 * tc) * Math.exp(-tc * 55.0);
                    } else {
                        double tb = t - 0.115;
                        double envBell = Math.exp(-tb * 5.8);
                        double envShimmer = Math.exp(-tb * 14.0);
                        val = 0.52 * Math.sin(2.0 * Math.PI * 2637.0 * tb) * envBell
                                + 0.28 * Math.sin(2.0 * Math.PI * 5274.0 * tb) * envBell
                                + 0.14 * Math.sin(2.0 * Math.PI * 6380.0 * tb) * envShimmer
                                + 0.10 * Math.sin(2.0 * Math.PI * 7911.0 * tb) * envShimmer;
                    }
                    int pcm = (int) (val * 29500);
                    if (pcm > 32767) pcm = 32767;
                    if (pcm < -32768) pcm = -32768;
                    buffer[i] = (short) pcm;
                }
                AudioTrack track;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    track = new AudioTrack.Builder()
                            .setAudioAttributes(new AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_ALARM)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                    .build())
                            .setAudioFormat(new AudioFormat.Builder()
                                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                    .setSampleRate(sampleRate)
                                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                    .build())
                            .setBufferSizeInBytes(buffer.length * 2)
                            .setTransferMode(AudioTrack.MODE_STATIC)
                            .build();
                } else {
                    track = new AudioTrack(AudioManager.STREAM_ALARM, sampleRate,
                            AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                            buffer.length * 2, AudioTrack.MODE_STATIC);
                }
                track.write(buffer, 0, buffer.length);
                track.play();
                Thread.sleep(durMs + 60);
                track.release();
            } catch (Exception ignored) {}
        });
    }

    private Drawable crearCirculoNeon(boolean encendido, boolean faseBrillante, int sizeDp) {
        int s = dp(sizeDp);
        Bitmap bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float cx = s / 2f;
        float cy = s / 2f;
        float rMax = s / 2f;

        if (!encendido) {
            RadialGradient glow = new RadialGradient(
                    cx, cy, rMax,
                    new int[]{Color.parseColor("#FF1744"), Color.parseColor("#88FF1744"), Color.TRANSPARENT},
                    new float[]{0.25f, 0.65f, 1.0f},
                    Shader.TileMode.CLAMP
            );
            p.setShader(glow);
            c.drawCircle(cx, cy, rMax, p);
            p.setShader(null);
            p.setColor(Color.parseColor("#FF1744"));
            c.drawCircle(cx, cy, rMax * 0.52f, p);
        } else if (faseBrillante) {
            RadialGradient glow = new RadialGradient(
                    cx, cy, rMax,
                    new int[]{Color.parseColor("#00FF66"), Color.parseColor("#9900FF66"), Color.TRANSPARENT},
                    new float[]{0.30f, 0.72f, 1.0f},
                    Shader.TileMode.CLAMP
            );
            p.setShader(glow);
            c.drawCircle(cx, cy, rMax, p);
            p.setShader(null);
            p.setColor(Color.parseColor("#00FF66"));
            c.drawCircle(cx, cy, rMax * 0.55f, p);
        } else {
            RadialGradient glowDim = new RadialGradient(
                    cx, cy, rMax,
                    new int[]{Color.parseColor("#1B5E20"), Color.parseColor("#3300E676"), Color.TRANSPARENT},
                    new float[]{0.2f, 0.55f, 1.0f},
                    Shader.TileMode.CLAMP
            );
            p.setShader(glowDim);
            c.drawCircle(cx, cy, rMax * 0.85f, p);
            p.setShader(null);
            p.setColor(Color.parseColor("#00C853"));
            p.setAlpha(115);
            c.drawCircle(cx, cy, rMax * 0.44f, p);
        }

        BitmapDrawable bd = new BitmapDrawable(getResources(), bmp);
        bd.setBounds(0, 0, s, s);
        return bd;
    }

    private Drawable crearIconoVectorial(String tipo, String colorHex, int sizeDp) {
        int s = dp(sizeDp);
        Bitmap bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.parseColor(colorHex));
        p.setStrokeWidth(Math.max(1.8f, s * 0.11f));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);

        switch (tipo) {
            case "GRID": {
                p.setStyle(Paint.Style.STROKE);
                float g1 = s * 0.15f, g2 = s * 0.44f, g3 = s * 0.56f, g4 = s * 0.85f;
                c.drawRoundRect(new RectF(g1, g1, g2, g2), s * 0.06f, s * 0.06f, p);
                c.drawRoundRect(new RectF(g3, g1, g4, g2), s * 0.06f, s * 0.06f, p);
                c.drawRoundRect(new RectF(g1, g3, g2, g4), s * 0.06f, s * 0.06f, p);
                c.drawRoundRect(new RectF(g3, g3, g4, g4), s * 0.06f, s * 0.06f, p);
                break;
            }
            case "USERS": {
                p.setStyle(Paint.Style.STROKE);
                c.drawCircle(s * 0.38f, s * 0.34f, s * 0.15f, p);
                Path arc1 = new Path();
                arc1.addArc(new RectF(s * 0.14f, s * 0.55f, s * 0.62f, s * 0.95f), 180, 180);
                c.drawPath(arc1, p);
                c.drawCircle(s * 0.68f, s * 0.36f, s * 0.12f, p);
                Path arc2 = new Path();
                arc2.addArc(new RectF(s * 0.50f, s * 0.58f, s * 0.88f, s * 0.95f), 200, 160);
                c.drawPath(arc2, p);
                break;
            }
            case "EYE": {
                p.setStyle(Paint.Style.STROKE);
                Path eye = new Path();
                eye.moveTo(s * 0.10f, s * 0.50f);
                eye.quadTo(s * 0.50f, s * 0.15f, s * 0.90f, s * 0.50f);
                eye.quadTo(s * 0.50f, s * 0.85f, s * 0.10f, s * 0.50f);
                c.drawPath(eye, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(s * 0.50f, s * 0.50f, s * 0.14f, p);
                break;
            }
            case "EYE_OFF": {
                p.setStyle(Paint.Style.STROKE);
                Path eye = new Path();
                eye.moveTo(s * 0.10f, s * 0.50f);
                eye.quadTo(s * 0.50f, s * 0.15f, s * 0.90f, s * 0.50f);
                eye.quadTo(s * 0.50f, s * 0.85f, s * 0.10f, s * 0.50f);
                c.drawPath(eye, p);
                c.drawLine(s * 0.18f, s * 0.18f, s * 0.82f, s * 0.82f, p);
                break;
            }
            case "PLAY": {
                p.setStyle(Paint.Style.FILL);
                Path play = new Path();
                play.moveTo(s * 0.25f, s * 0.18f);
                play.lineTo(s * 0.82f, s * 0.50f);
                play.lineTo(s * 0.25f, s * 0.82f);
                play.close();
                c.drawPath(play, p);
                break;
            }
            case "RELOAD": {
                p.setStyle(Paint.Style.STROKE);
                RectF oval = new RectF(s * 0.18f, s * 0.18f, s * 0.82f, s * 0.82f);
                c.drawArc(oval, -35, 290, false, p);
                Path arr = new Path();
                arr.moveTo(s * 0.82f, s * 0.14f);
                arr.lineTo(s * 0.82f, s * 0.38f);
                arr.lineTo(s * 0.58f, s * 0.38f);
                c.drawPath(arr, p);
                break;
            }
            case "STOP": {
                p.setStyle(Paint.Style.FILL);
                c.drawRoundRect(new RectF(s * 0.22f, s * 0.22f, s * 0.78f, s * 0.78f), s * 0.12f, s * 0.12f, p);
                break;
            }
            case "BACK": {
                p.setStyle(Paint.Style.STROKE);
                c.drawLine(s * 0.80f, s * 0.50f, s * 0.20f, s * 0.50f, p);
                c.drawLine(s * 0.45f, s * 0.25f, s * 0.20f, s * 0.50f, p);
                c.drawLine(s * 0.45f, s * 0.75f, s * 0.20f, s * 0.50f, p);
                break;
            }
            case "LOCK": {
                p.setStyle(Paint.Style.STROKE);
                c.drawRoundRect(new RectF(s * 0.22f, s * 0.46f, s * 0.78f, s * 0.86f), s * 0.1f, s * 0.1f, p);
                c.drawArc(new RectF(s * 0.32f, s * 0.16f, s * 0.68f, s * 0.56f), 180, 180, false, p);
                break;
            }
            case "SIGNAL": {
                p.setStyle(Paint.Style.FILL);
                float wBar = s * 0.12f;
                c.drawRoundRect(new RectF(s * 0.14f, s * 0.65f, s * 0.14f + wBar, s * 0.85f), 2f, 2f, p);
                c.drawRoundRect(new RectF(s * 0.34f, s * 0.50f, s * 0.34f + wBar, s * 0.85f), 2f, 2f, p);
                c.drawRoundRect(new RectF(s * 0.54f, s * 0.34f, s * 0.54f + wBar, s * 0.85f), 2f, 2f, p);
                c.drawRoundRect(new RectF(s * 0.74f, s * 0.18f, s * 0.74f + wBar, s * 0.85f), 2f, 2f, p);
                break;
            }
            case "PLUS": {
                p.setStyle(Paint.Style.STROKE);
                c.drawLine(s * 0.50f, s * 0.20f, s * 0.50f, s * 0.80f, p);
                c.drawLine(s * 0.20f, s * 0.50f, s * 0.80f, s * 0.50f, p);
                break;
            }
            case "MINUS": {
                p.setStyle(Paint.Style.STROKE);
                c.drawLine(s * 0.20f, s * 0.50f, s * 0.80f, s * 0.50f, p);
                break;
            }
            case "CLOSE": {
                p.setStyle(Paint.Style.STROKE);
                c.drawLine(s * 0.25f, s * 0.25f, s * 0.75f, s * 0.75f, p);
                c.drawLine(s * 0.75f, s * 0.25f, s * 0.25f, s * 0.75f, p);
                break;
            }
            case "CHECK": {
                p.setStyle(Paint.Style.STROKE);
                Path chk = new Path();
                chk.moveTo(s * 0.18f, s * 0.52f);
                chk.lineTo(s * 0.42f, s * 0.76f);
                chk.lineTo(s * 0.82f, s * 0.26f);
                c.drawPath(chk, p);
                break;
            }
        }

        BitmapDrawable bd = new BitmapDrawable(getResources(), bmp);
        bd.setBounds(0, 0, s, s);
        return bd;
    }

    private void ponerIconoYTexto(TextView tv, Drawable icono, String texto) {
        if (texto == null || texto.isEmpty()) {
            SpannableString ss = new SpannableString(" ");
            ss.setSpan(new CenteredImageSpan(icono), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            tv.setText(ss);
            return;
        }
        SpannableString ss = new SpannableString("  " + texto);
        ss.setSpan(new CenteredImageSpan(icono), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tv.setText(ss);
    }

    private Bitmap crearLogoTransparenteBT() {
        int s = 256;
        Bitmap bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.FILL);

        Path pathAzul = new Path();
        c.save();
        c.rotate(-4f, 105f, 110f);
        pathAzul.addRoundRect(new RectF(16f, 64f, 176f, 148f), 42f, 42f, Path.Direction.CW);
        c.restore();
        pathAzul.addRoundRect(new RectF(82f, 64f, 176f, 236f), 45f, 45f, Path.Direction.CW);

        Path pathAmarillo = new Path();
        c.save();
        Path tempAm = new Path();
        tempAm.addRoundRect(new RectF(98f, 38f, 244f, 128f), 44f, 44f, Path.Direction.CW);
        android.graphics.Matrix mRot = new android.graphics.Matrix();
        mRot.postRotate(-6f, 170f, 83f);
        tempAm.transform(mRot, pathAmarillo);
        c.restore();

        p.setColor(Color.parseColor("#F9B218"));
        c.drawPath(pathAmarillo, p);
        p.setColor(Color.parseColor("#008FD5"));
        c.drawPath(pathAzul, p);
        c.save();
        c.clipPath(pathAzul);
        p.setColor(Color.parseColor("#E41E25"));
        c.drawPath(pathAmarillo, p);
        c.restore();

        return bmp;
    }

    // =========================================================================================
    // INTERFAZ ÚNICA Y LIGERA (SOLO PANEL PRINCIPAL, SIN BARRAS NI PESTAÑAS EXTRAS)
    // =========================================================================================
    @SuppressLint({"SetJavaScriptEnabled", "ClickableViewAccessibility"})
    private void construirInterfazCompleta() {
        frameRoot = new FrameLayout(this);
        frameRoot.setBackgroundColor(Color.parseColor("#0F1115"));
        frameRoot.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0F1115"));
        root.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // 1. BARRA SUPERIOR COMPACTA
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(12), dp(8), dp(12), dp(4));

        ImageView iconTop = new ImageView(this);
        int resIdHeader = getResources().getIdentifier("ic_header_logo", "drawable", getPackageName());
        if (resIdHeader != 0) {
            iconTop.setImageResource(resIdHeader);
        } else {
            iconTop.setImageBitmap(crearLogoTransparenteBT());
        }
        iconTop.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams lpIcon = new LinearLayout.LayoutParams(dp(24), dp(24));
        lpIcon.setMargins(0, 0, dp(8), 0);
        topBar.addView(iconTop, lpIcon);

        TextView lblTitulo = crearTexto("Vigilante BT", "#F4F4F5", 17.5f, true);
        topBar.addView(lblTitulo, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        badgeEstado = new TextView(this);
        ponerIconoYTexto(badgeEstado, crearCirculoNeon(false, false, 10), "APAGADO");
        badgeEstado.setTextColor(Color.parseColor("#FCA5A5"));
        badgeEstado.setTextSize(10.5f);
        badgeEstado.setTypeface(null, Typeface.BOLD);
        badgeEstado.setGravity(Gravity.CENTER);
        badgeEstado.setPadding(dp(10), dp(4), dp(10), dp(4));
        badgeEstado.setBackground(fondoRedondeado("#450A0A", 8));
        topBar.addView(badgeEstado);
        root.addView(topBar);

        // 2. PANEL DE CONTROL COMPACTO
        panelControlContainer = new LinearLayout(this);
        panelControlContainer.setOrientation(LinearLayout.VERTICAL);
        panelControlContainer.setPadding(dp(10), dp(7), dp(10), dp(6));
        panelControlContainer.setBackground(fondoRedondeadoConBorde("#18181B", "#2E3035", 12, 1));

        LinearLayout filaCuenta = new LinearLayout(this);
        filaCuenta.setOrientation(LinearLayout.HORIZONTAL);
        filaCuenta.setGravity(Gravity.CENTER_VERTICAL);

        btnCuenta = crearBotonConIcono("USERS", "0 Cuentas Registradas", "#27272A", "#F4F4F5", 11.5f, this::mostrarPopupCuenta);
        LinearLayout.LayoutParams lpBtnCuenta = new LinearLayout.LayoutParams(0, dp(34), 1f);
        lpBtnCuenta.setMargins(0, 0, dp(6), 0);
        filaCuenta.addView(btnCuenta, lpBtnCuenta);

        btnOjoPrivacidad = crearBotonConIcono("EYE", "", "#27272A", "#F4F4F5", 13f, this::togglePrivacidadUsuario);
        filaCuenta.addView(btnOjoPrivacidad, new LinearLayout.LayoutParams(dp(40), dp(34)));
        panelControlContainer.addView(filaCuenta);

        LinearLayout cardTiempos = new LinearLayout(this);
        cardTiempos.setOrientation(LinearLayout.VERTICAL);
        cardTiempos.setPadding(dp(8), dp(5), dp(8), dp(5));
        cardTiempos.setBackground(fondoRedondeado("#27272A", 9));
        LinearLayout.LayoutParams lpCard = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpCard.setMargins(0, dp(5), 0, dp(5));

        LinearLayout filaRef = new LinearLayout(this);
        filaRef.setGravity(Gravity.CENTER_VERTICAL);
        TextView tRef = crearTexto("Frecuencia Refresco:", "#F4F4F5", 10.5f, true);
        SeekBar sldRef = new SeekBar(this);
        sldRef.setMax(29);
        sldRef.setProgress(2);
        lblRefrescoVal = crearTexto("3 seg", "#F4F4F5", 10.5f, true);
        lblRefrescoVal.setGravity(Gravity.END);
        sldRef.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                intervaloRefresco = progress + 1;
                lblRefrescoVal.setText(intervaloRefresco + " seg");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        filaRef.addView(tRef, new LinearLayout.LayoutParams(dp(118), ViewGroup.LayoutParams.WRAP_CONTENT));
        filaRef.addView(sldRef, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        filaRef.addView(lblRefrescoVal, new LinearLayout.LayoutParams(dp(74), ViewGroup.LayoutParams.WRAP_CONTENT));
        cardTiempos.addView(filaRef);

        LinearLayout filaRel = new LinearLayout(this);
        filaRel.setGravity(Gravity.CENTER_VERTICAL);
        filaRel.setPadding(0, dp(2), 0, 0);
        TextView tRel = crearTexto("Reinicio Sesión:", "#F4F4F5", 10.5f, true);
        SeekBar sldRel = new SeekBar(this);
        sldRel.setMax(OPCIONES_MINUTOS.length - 1);
        sldRel.setProgress(3);
        lblReloginVal = crearTexto("10 min (--:--)", "#F4F4F5", 10f, true);
        lblReloginVal.setGravity(Gravity.END);
        sldRel.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                minutosRelogin = OPCIONES_MINUTOS[progress];
                lblReloginVal.setText(minutosRelogin + " min (--:--)");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        filaRel.addView(tRel, new LinearLayout.LayoutParams(dp(118), ViewGroup.LayoutParams.WRAP_CONTENT));
        filaRel.addView(sldRel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        filaRel.addView(lblReloginVal, new LinearLayout.LayoutParams(dp(74), ViewGroup.LayoutParams.WRAP_CONTENT));
        cardTiempos.addView(filaRel);
        panelControlContainer.addView(cardTiempos, lpCard);

        LinearLayout filaBotones = new LinearLayout(this);
        filaBotones.setOrientation(LinearLayout.HORIZONTAL);
        btnIniciar = crearBotonConIcono("PLAY", "INICIAR", "#16A34A", "#FFFFFF", 11.5f, this::accionBotonIniciar);
        btnDetener = crearBotonConIcono("STOP", "DETENER", "#7F1D1D", "#FCA5A5", 11.5f, this::accionBotonDetener);
        btnDetener.setEnabled(false);

        LinearLayout.LayoutParams lpBtnMando = new LinearLayout.LayoutParams(0, dp(34), 1f);
        lpBtnMando.setMargins(dp(3), 0, dp(3), 0);
        filaBotones.addView(btnIniciar, lpBtnMando);
        filaBotones.addView(btnDetener, lpBtnMando);
        panelControlContainer.addView(filaBotones);

        // Consola desplegable oculta por defecto para que el banco ocupe casi toda la pantalla
        LinearLayout headerConsola = new LinearLayout(this);
        headerConsola.setGravity(Gravity.CENTER_VERTICAL);
        headerConsola.setPadding(0, dp(3), 0, dp(1));

        TextView lblConsola = crearTexto("Consola", "#A1A1AA", 10.5f, true);
        lblConsola.setOnClickListener(v -> toggleConsola());
        headerConsola.addView(lblConsola);

        btnFoldConsola = crearBoton("▲", "#18181B", "#A1A1AA", 9.5f, this::toggleConsola);
        LinearLayout.LayoutParams lpFold = new LinearLayout.LayoutParams(dp(24), dp(18));
        lpFold.setMargins(dp(4), 0, 0, 0);
        headerConsola.addView(btnFoldConsola, lpFold);
        panelControlContainer.addView(headerConsola);

        consoleWrapper = new FrameLayout(this);
        consoleWrapper.setVisibility(View.GONE);
        scrollConsola = new ScrollView(this);
        scrollConsola.setBackground(fondoRedondeado("#1E2022", 7));
        scrollConsola.setPadding(dp(7), dp(4), dp(7), dp(4));
        txtConsola = new TextView(this);
        txtConsola.setTextColor(Color.parseColor("#4ADE80"));
        txtConsola.setTextSize(10f);
        txtConsola.setTypeface(Typeface.MONOSPACE);
        scrollConsola.addView(txtConsola);
        consoleWrapper.addView(scrollConsola, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView btnLimpiarCorner = new TextView(this);
        btnLimpiarCorner.setText("Limpiar");
        btnLimpiarCorner.setTextColor(Color.parseColor("#A1A1AA"));
        btnLimpiarCorner.setTextSize(8.5f);
        btnLimpiarCorner.setTypeface(null, Typeface.BOLD);
        btnLimpiarCorner.setPadding(dp(6), dp(2), dp(6), dp(2));
        btnLimpiarCorner.setBackground(fondoRedondeadoConBorde("#27272A", "#3F3F46", 5, 1));
        btnLimpiarCorner.setOnClickListener(v -> txtConsola.setText(""));
        FrameLayout.LayoutParams lpLimpiarCorner = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
        lpLimpiarCorner.setMargins(0, dp(3), dp(5), 0);
        consoleWrapper.addView(btnLimpiarCorner, lpLimpiarCorner);

        panelControlContainer.addView(consoleWrapper, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(72)));

        LinearLayout.LayoutParams lpPanel = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpPanel.setMargins(dp(8), dp(2), dp(8), dp(4));
        root.addView(panelControlContainer, lpPanel);

        // 3. NAVEGADOR MULTI-CUENTA A PANTALLA COMPLETA RESTANTE
        webViewContainer = new LinearLayout(this);
        webViewContainer.setOrientation(LinearLayout.VERTICAL);
        webViewContainer.setBackground(fondoRedondeadoConBorde("#202124", "#2E3035", 10, 1));
        webViewContainer.setPadding(dp(2), dp(2), dp(2), dp(2));

        barraPestanasMulti = new LinearLayout(this);
        barraPestanasMulti.setOrientation(LinearLayout.HORIZONTAL);
        barraPestanasMulti.setGravity(Gravity.CENTER_VERTICAL);
        barraPestanasMulti.setPadding(dp(3), dp(2), dp(3), dp(1));
        barraPestanasMulti.setBackgroundColor(Color.parseColor("#18191C"));

        btnTabMosaico = crearBotonConIcono("GRID", "Todas", "#0284C7", "#FFFFFF", 9.5f, () -> cambiarSlotEnfocado(-1));
        btnTabMosaico.setGravity(Gravity.CENTER);
        btnTabMosaico.setSingleLine(true);
        btnTabMosaico.setIncludeFontPadding(false);
        LinearLayout.LayoutParams lpTabM = new LinearLayout.LayoutParams(0, dp(24), 1.15f);
        lpTabM.setMargins(dp(2), 0, dp(2), 0);
        barraPestanasMulti.addView(btnTabMosaico, lpTabM);

        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            final int idx = i;
            Button bTab = crearBoton("", "#27272A", "#A1A1AA", 9.5f, () -> cambiarSlotEnfocado(idx));
            bTab.setGravity(Gravity.CENTER);
            bTab.setSingleLine(true);
            bTab.setEllipsize(TextUtils.TruncateAt.END);
            bTab.setIncludeFontPadding(false);
            bTab.setPadding(dp(3), 0, dp(3), 0);
            sesiones[i].btnTabSelector = bTab;
            LinearLayout.LayoutParams lpT = new LinearLayout.LayoutParams(0, dp(24), 1f);
            lpT.setMargins(dp(2), 0, dp(2), 0);
            barraPestanasMulti.addView(bTab, lpT);
        }
        webViewContainer.addView(barraPestanasMulti, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        chromeToolbar = new LinearLayout(this);
        chromeToolbar.setOrientation(LinearLayout.HORIZONTAL);
        chromeToolbar.setGravity(Gravity.CENTER_VERTICAL);
        chromeToolbar.setPadding(dp(3), dp(3), dp(3), dp(3));
        chromeToolbar.setBackground(fondoRedondeado("#202124", 8));

        btnChromeBack = crearBotonIconoNav("BACK", () -> {
            if (slotSeleccionadoBorde >= 0 && slotSeleccionadoBorde < MAX_CUENTAS_SIMULTANEAS && sesiones[slotSeleccionadoBorde].activa) {
                retrocederSesionIndividual(sesiones[slotSeleccionadoBorde]);
            } else if (slotEnfocado >= 0 && slotEnfocado < MAX_CUENTAS_SIMULTANEAS) {
                retrocederSesionIndividual(sesiones[slotEnfocado]);
            } else {
                ArrayList<SesionBot> activas = obtenerSesionesActivas();
                if (!activas.isEmpty()) {
                    for (SesionBot s : activas) retrocederSesionIndividual(s);
                } else {
                    retrocederSesionIndividual(sesiones[0]);
                }
            }
        });
        chromeToolbar.addView(btnChromeBack, new LinearLayout.LayoutParams(dp(30), dp(30)));

        btnChromeReload = crearBotonIconoNav("RELOAD", this::forzarRecargaCuentaSeleccionada);
        chromeToolbar.addView(btnChromeReload, new LinearLayout.LayoutParams(dp(30), dp(30)));

        omniboxPill = new LinearLayout(this);
        omniboxPill.setOrientation(LinearLayout.HORIZONTAL);
        omniboxPill.setGravity(Gravity.CENTER_VERTICAL);
        omniboxPill.setPadding(dp(8), dp(1), dp(5), dp(1));
        omniboxPill.setBackground(fondoRedondeado("#303134", 16));
        LinearLayout.LayoutParams lpOmnibox = new LinearLayout.LayoutParams(0, dp(28), 1f);
        lpOmnibox.setMargins(dp(3), 0, dp(3), 0);

        iconLock = new ImageView(this);
        iconLock.setImageDrawable(crearIconoVectorial("LOCK", "#9AA0A6", 12));
        LinearLayout.LayoutParams lpLock = new LinearLayout.LayoutParams(dp(12), dp(12));
        lpLock.setMargins(0, 0, dp(5), 0);
        omniboxPill.addView(iconLock, lpLock);

        edtUrlBar = new EditText(this);
        edtUrlBar.setSingleLine(true);
        edtUrlBar.setHorizontallyScrolling(true);
        edtUrlBar.setHint(URL_LOGIN);
        edtUrlBar.setHintTextColor(Color.parseColor("#9AA0A6"));
        edtUrlBar.setTextColor(Color.parseColor("#E8EAED"));
        edtUrlBar.setTextSize(11f);
        edtUrlBar.setPadding(0, 0, dp(5), 0);
        edtUrlBar.setBackground(null);
        edtUrlBar.setImeOptions(EditorInfo.IME_ACTION_GO);
        edtUrlBar.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        edtUrlBar.setOnEditorActionListener((TextView v, int actionId, KeyEvent event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_DONE ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                navegarDesdeBarraUrl();
                return true;
            }
            return false;
        });
        omniboxPill.addView(edtUrlBar, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        btnChromeZoom = new TextView(this);
        btnChromeZoom.setText(nivelZoom + "%");
        btnChromeZoom.setTextColor(Color.parseColor("#8AB4F8"));
        btnChromeZoom.setTextSize(10f);
        btnChromeZoom.setTypeface(null, Typeface.BOLD);
        btnChromeZoom.setGravity(Gravity.CENTER);
        btnChromeZoom.setPadding(dp(6), dp(2), dp(6), dp(2));
        btnChromeZoom.setBackground(fondoRedondeado("#202124", 10));
        btnChromeZoom.setOnClickListener(v -> toggleBarraZoomChrome());
        omniboxPill.addView(btnChromeZoom);

        chromeToolbar.addView(omniboxPill, lpOmnibox);

        btnChromeNet = crearBotonIconoNav("SIGNAL", () -> {
            if (slotSeleccionadoBorde >= 0 && slotSeleccionadoBorde < MAX_CUENTAS_SIMULTANEAS && sesiones[slotSeleccionadoBorde].activa) {
                reiniciarConexionIndividual(sesiones[slotSeleccionadoBorde], true);
            } else if (slotEnfocado >= 0 && slotEnfocado < MAX_CUENTAS_SIMULTANEAS) {
                reiniciarConexionIndividual(sesiones[slotEnfocado], true);
            } else {
                ArrayList<SesionBot> activas = obtenerSesionesActivas();
                if (!activas.isEmpty()) {
                    for (SesionBot s : activas) reiniciarConexionIndividual(s, true);
                } else {
                    reiniciarConexionIndividual(sesiones[0], true);
                }
            }
        });
        chromeToolbar.addView(btnChromeNet, new LinearLayout.LayoutParams(dp(30), dp(30)));

        webViewContainer.addView(chromeToolbar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        barraZoomDesplegable = new LinearLayout(this);
        barraZoomDesplegable.setOrientation(LinearLayout.HORIZONTAL);
        barraZoomDesplegable.setGravity(Gravity.CENTER);
        barraZoomDesplegable.setPadding(dp(6), dp(3), dp(6), dp(3));
        barraZoomDesplegable.setBackgroundColor(Color.parseColor("#28292C"));
        barraZoomDesplegable.setVisibility(View.GONE);

        Button btnZMenos = crearBotonConIcono("MINUS", "Alejar", "#3C4043", "#E8EAED", 10.5f, () -> cambiarZoomWeb(-10));
        lblZoomActualBarra = crearTexto("Zoom: " + nivelZoom + "%", "#8AB4F8", 10.5f, true);
        lblZoomActualBarra.setGravity(Gravity.CENTER);
        Button btnZMas = crearBotonConIcono("PLUS", "Acercar", "#3C4043", "#E8EAED", 10.5f, () -> cambiarZoomWeb(10));
        Button btnZReset = crearBoton("70%", "#0284C7", "#FFFFFF", 10f, () -> {
            nivelZoom = 70;
            cambiarZoomWeb(0);
        });

        LinearLayout.LayoutParams lpZBtn = new LinearLayout.LayoutParams(dp(76), dp(24));
        lpZBtn.setMargins(dp(4), 0, dp(4), 0);
        barraZoomDesplegable.addView(btnZMenos, lpZBtn);
        barraZoomDesplegable.addView(lblZoomActualBarra, new LinearLayout.LayoutParams(dp(86), ViewGroup.LayoutParams.WRAP_CONTENT));
        barraZoomDesplegable.addView(btnZMas, lpZBtn);
        barraZoomDesplegable.addView(btnZReset, new LinearLayout.LayoutParams(dp(44), dp(24)));

        webViewContainer.addView(barraZoomDesplegable, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        chromeProgressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        chromeProgressBar.setMax(100);
        chromeProgressBar.setProgress(0);
        chromeProgressBar.setProgressDrawable(crearDrawableBarraCarga("#202124", "#8AB4F8"));
        chromeProgressBar.setVisibility(View.GONE);
        webViewContainer.addView(chromeProgressBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(2)));

        escenarioMultiWeb = new FrameLayout(this);
        escenarioMultiWeb.setBackgroundColor(Color.parseColor("#18181B"));

        contenedorMosaico = new LinearLayout(this);
        contenedorMosaico.setOrientation(LinearLayout.VERTICAL);
        contenedorMosaico.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        filaMosaicoSup = new LinearLayout(this);
        filaMosaicoSup.setOrientation(LinearLayout.HORIZONTAL);
        filaMosaicoInf = new LinearLayout(this);
        filaMosaicoInf.setOrientation(LinearLayout.HORIZONTAL);

        contenedorMosaico.addView(filaMosaicoSup, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        contenedorMosaico.addView(filaMosaicoInf, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        escenarioMultiWeb.addView(contenedorMosaico);
        webViewContainer.addView(escenarioMultiWeb, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout.LayoutParams lpWeb = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        lpWeb.setMargins(dp(8), dp(2), dp(8), dp(8));
        root.addView(webViewContainer, lpWeb);

        frameRoot.addView(root);

        // Sin SplashWebView pesado: entra directo al bot (o al login si es la primera vez)
        loginClienteOverlay = construirOverlayLoginCliente();
        frameRoot.addView(loginClienteOverlay);
        setContentView(frameRoot);
    }

    // =========================================================================================
    // NAVEGADORES AISLADOS CON CACHÉ RAM COMPARTIDA (DESCARGA 1 VEZ PARA LOS 4 PERFILES)
    // =========================================================================================
    @SuppressLint({"SetJavaScriptEnabled", "ClickableViewAccessibility"})
    private void inicializarLosCuatroNavegadores() {
        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            final SesionBot sesion = sesiones[i];

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(fondoRedondeadoConBorde("#18181B", "#2E3035", 6, 1));
            card.setPadding(dp(2), dp(2), dp(2), dp(2));

            LinearLayout headerMini = new LinearLayout(this);
            headerMini.setOrientation(LinearLayout.HORIZONTAL);
            headerMini.setGravity(Gravity.CENTER_VERTICAL);
            headerMini.setBackgroundColor(Color.parseColor("#27272A"));
            headerMini.setPadding(dp(5), dp(3), dp(4), dp(3));

            TextView lblTit = crearTexto("Sin cuenta", "#9CA3AF", 10f, true);
            lblTit.setSingleLine(true);
            lblTit.setEllipsize(TextUtils.TruncateAt.END);

            TextView lblEst = crearTexto("DETENIDO", "#9CA3AF", 8.5f, true);
            lblEst.setGravity(Gravity.END);
            lblEst.setSingleLine(true);

            TextView btnMontoMini = new TextView(this);
            btnMontoMini.setText(sesion.montoCompra + "$");
            btnMontoMini.setTextColor(Color.parseColor("#4ADE80"));
            btnMontoMini.setTextSize(9.5f);
            btnMontoMini.setTypeface(null, Typeface.BOLD);
            btnMontoMini.setGravity(Gravity.CENTER);
            btnMontoMini.setSingleLine(true);
            btnMontoMini.setClickable(true);
            btnMontoMini.setPadding(dp(6), dp(2), dp(6), dp(2));
            btnMontoMini.setBackground(fondoRedondeadoConBorde("#14532D", "#22C55E", 6, 1));
            btnMontoMini.setOnClickListener(v -> {
                if (!sesion.activa) {
                    Toast.makeText(this, "Agrega una cuenta primero para asignar su monto", Toast.LENGTH_SHORT).show();
                    mostrarPopupCuenta();
                } else {
                    mostrarPopupMontoCuenta(sesion);
                }
            });

            LinearLayout.LayoutParams lpMontoMini = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpMontoMini.setMargins(dp(5), 0, 0, 0);

            headerMini.addView(lblTit, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            headerMini.addView(lblEst, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            headerMini.addView(btnMontoMini, lpMontoMini);

            ProgressBar progMini = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            progMini.setMax(100);
            progMini.setProgress(0);
            progMini.setProgressDrawable(crearDrawableBarraCarga("#18181B", "#38BDF8"));
            progMini.setVisibility(View.GONE);

            WebView wv = new WebView(this);
            wv.setBackgroundColor(Color.parseColor("#18181B"));
            configurarPerfilAisladoWebView(wv, i);

            WebSettings ws = wv.getSettings();
            ws.setJavaScriptEnabled(true);
            ws.setDomStorageEnabled(true);
            ws.setDatabaseEnabled(true);
            ws.setLoadWithOverviewMode(true);
            ws.setUseWideViewPort(true);
            ws.setSupportZoom(true);
            ws.setBuiltInZoomControls(true);
            ws.setDisplayZoomControls(false);
            ws.setRenderPriority(WebSettings.RenderPriority.HIGH);
            ws.setCacheMode(WebSettings.LOAD_DEFAULT);
            ws.setBlockNetworkLoads(false);
            ws.setTextZoom(nivelZoom);
            ws.setUserAgentString("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36 Slot/" + (i + 1));

            CookieManager cm = CookieManager.getInstance();
            cm.setAcceptCookie(true);
            cm.setAcceptThirdPartyCookies(wv, true);

            wv.setWebChromeClient(new WebChromeClient() {
                @Override
                public void onProgressChanged(WebView view, int newProgress) {
                    sesion.progresoWeb = newProgress;
                    sesion.cargandoWeb = (newProgress < 100);
                    actualizarBarraCargaDeSesion(sesion);
                    if (newProgress >= 55) {
                        aplicarZoomASesion(sesion);
                    }
                }
            });

            wv.setWebViewClient(new WebViewClient() {
                @Override
                public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                    if (request != null && request.getUrl() != null && "GET".equalsIgnoreCase(request.getMethod())) {
                        String fullUrl = request.getUrl().toString();
                        if (esRecursoEstaticoCacheable(fullUrl.toLowerCase(Locale.ROOT))) {
                            WebResourceResponse respRam = obtenerEstaticoDesdeRam(fullUrl);
                            if (respRam != null) return respRam;
                        }
                    }
                    return super.shouldInterceptRequest(view, request);
                }

                @Override
                public void onPageStarted(WebView view, String url, Bitmap favicon) {
                    super.onPageStarted(view, url, favicon);
                    sesion.cargandoWeb = true;
                    sesion.progresoWeb = 15;
                    actualizarBarraCargaDeSesion(sesion);
                    actualizarUrlDeSesion(sesion, url);
                }

                @Override
                public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
                    super.doUpdateVisitedHistory(view, url, isReload);
                    actualizarUrlDeSesion(sesion, url);
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    sesion.cargandoWeb = false;
                    sesion.progresoWeb = 100;
                    actualizarBarraCargaDeSesion(sesion);
                    actualizarUrlDeSesion(sesion, url);
                    aplicarZoomASesion(sesion);
                    if (sesion.estaCorriendo()) {
                        evaluarJS(sesion, "if(document.activeElement && document.activeElement.blur){document.activeElement.blur();}", null);
                        ocultarTecladoSuave();
                    }
                }

                @Override
                public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                    if (request != null && request.isForMainFrame()) {
                        sesion.cargandoWeb = false;
                        sesion.progresoWeb = 100;
                        actualizarBarraCargaDeSesion(sesion);
                    }
                }
            });

            card.addView(headerMini, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            card.addView(progMini, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(2)));
            card.addView(wv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            sesion.tarjetaCompleta = card;
            sesion.barraCabeceraMini = headerMini;
            sesion.lblTituloMini = lblTit;
            sesion.lblEstadoMini = lblEst;
            sesion.btnMontoMini = btnMontoMini;
            sesion.barraProgresoMini = progMini;
            sesion.webView = wv;
        }

        edtUrlBar.setText(URL_LOGIN);
        reorganizarVistasNavegadores();
        log("[SISTEMA] Motor de alta velocidad listo.");
    }

    private void toggleConsola() {
        consolaVisible = !consolaVisible;
        consoleWrapper.setVisibility(consolaVisible ? View.VISIBLE : View.GONE);
        btnFoldConsola.setText(consolaVisible ? "▼" : "▲");
    }

    private void actualizarBarraCargaDeSesion(SesionBot sesion) {
        if (sesion != null && sesion.barraProgresoMini != null) {
            if (sesion.cargandoWeb && sesion.progresoWeb < 100) {
                sesion.barraProgresoMini.setVisibility(View.VISIBLE);
                sesion.barraProgresoMini.setProgress(Math.max(12, sesion.progresoWeb));
            } else {
                sesion.barraProgresoMini.setVisibility(View.GONE);
                sesion.barraProgresoMini.setProgress(0);
            }
        }
        actualizarBarraCargaSuperior();
    }

    private void actualizarBarraCargaSuperior() {
        if (chromeProgressBar == null) return;
        if (slotEnfocado < 0) {
            chromeProgressBar.setVisibility(View.GONE);
            chromeProgressBar.setProgress(0);
            return;
        }
        SesionBot enfocada = sesiones[slotEnfocado];
        if (enfocada != null && enfocada.cargandoWeb && enfocada.progresoWeb < 100) {
            chromeProgressBar.setVisibility(View.VISIBLE);
            chromeProgressBar.setProgress(Math.max(12, enfocada.progresoWeb));
        } else {
            chromeProgressBar.setVisibility(View.GONE);
            chromeProgressBar.setProgress(0);
        }
    }

    private String limpiarUrlVisual(String url) {
        if (url == null) return URL_LOGIN;
        String clean = url.trim();
        if (clean.endsWith("#/")) {
            clean = clean.substring(0, clean.length() - 2);
        } else if (clean.endsWith("#")) {
            clean = clean.substring(0, clean.length() - 1);
        }
        if (clean.equals("https://tesoroenlinea.bt.com.ve") || clean.equals("https://tesoroenlinea.bt.com.ve/")) {
            return URL_LOGIN;
        }
        return clean;
    }

    private void actualizarUrlDeSesion(SesionBot sesion, String url) {
        if (url != null && url.startsWith("http")) {
            String urlLimpia = limpiarUrlVisual(url);
            sesion.ultimaUrlValida = urlLimpia;
            SesionBot obj = obtenerSesionControlUrl();
            if (obj != null && obj.slotIndex == sesion.slotIndex && edtUrlBar != null && !edtUrlBar.hasFocus()) {
                edtUrlBar.setText(urlLimpia);
            }
        }
    }

    private SesionBot obtenerSesionControlUrl() {
        if (slotSeleccionadoBorde >= 0 && slotSeleccionadoBorde < MAX_CUENTAS_SIMULTANEAS && sesiones[slotSeleccionadoBorde].activa) {
            return sesiones[slotSeleccionadoBorde];
        }
        if (slotEnfocado >= 0 && slotEnfocado < MAX_CUENTAS_SIMULTANEAS) {
            return sesiones[slotEnfocado];
        }
        if (slotInspeccionadoUrl >= 0 && slotInspeccionadoUrl < MAX_CUENTAS_SIMULTANEAS && sesiones[slotInspeccionadoUrl].activa) {
            return sesiones[slotInspeccionadoUrl];
        }
        ArrayList<SesionBot> activas = obtenerSesionesActivas();
        for (SesionBot s : activas) {
            if (s.estaCorriendo()) return s;
        }
        if (!activas.isEmpty()) return activas.get(0);
        return sesiones[0];
    }

    private void sincronizarBarraUrlConSesionActiva() {
        final SesionBot obj = obtenerSesionControlUrl();
        if (obj == null || edtUrlBar == null) return;
        if (!edtUrlBar.hasFocus() && obj.ultimaUrlValida != null) {
            edtUrlBar.setText(obj.ultimaUrlValida);
        }
    }

    private void configurarPerfilAisladoWebView(WebView wv, int slotIdx) {
        try {
            Class<?> featureClass = Class.forName("androidx.webkit.WebViewFeature");
            Method isSupported = featureClass.getMethod("isFeatureSupported", String.class);
            Boolean ok = (Boolean) isSupported.invoke(null, "MULTI_PROFILE");
            if (ok != null && ok) {
                Class<?> compatClass = Class.forName("androidx.webkit.WebViewCompat");
                Method setProfile = compatClass.getMethod("setProfile", WebView.class, String.class);
                setProfile.invoke(null, wv, "VigilanteSlot_" + (slotIdx + 1));
                limpiarDatosPerfilAislado(slotIdx);
            }
        } catch (Throwable ignored) {}
    }

    private void limpiarDatosPerfilAislado(int slotIdx) {
        try {
            Class<?> featureClass = Class.forName("androidx.webkit.WebViewFeature");
            Method isSupported = featureClass.getMethod("isFeatureSupported", String.class);
            Boolean ok = (Boolean) isSupported.invoke(null, "MULTI_PROFILE");
            if (ok != null && ok) {
                Class<?> storeClass = Class.forName("androidx.webkit.ProfileStore");
                Method getInstance = storeClass.getMethod("getInstance");
                Object store = getInstance.invoke(null);
                Method getOrCreate = storeClass.getMethod("getOrCreateProfile", String.class);
                Object profile = getOrCreate.invoke(store, "VigilanteSlot_" + (slotIdx + 1));
                if (profile != null) {
                    Class<?> profileClass = Class.forName("androidx.webkit.Profile");
                    CookieManager cm = (CookieManager) profileClass.getMethod("getCookieManager").invoke(profile);
                    if (cm != null) {
                        cm.removeAllCookies(null);
                        cm.flush();
                    }
                    WebStorage ws = (WebStorage) profileClass.getMethod("getWebStorage").invoke(profile);
                    if (ws != null) {
                        ws.deleteAllData();
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    // =========================================================================================
    // INDICADORES, MOSAICO, NAVEGACIÓN Y GESTIÓN DE CUENTAS
    // =========================================================================================
    private boolean hayAlgunaCuentaCorriendo() {
        for (SesionBot s : obtenerSesionesActivas()) {
            if (s.estaCorriendo()) return true;
        }
        return false;
    }

    private int contarCuentasCorriendo() {
        int c = 0;
        for (SesionBot s : obtenerSesionesActivas()) {
            if (s.estaCorriendo()) c++;
        }
        return c;
    }

    private void actualizarEstilosIndicadoresNeon() {
        ArrayList<SesionBot> activas = obtenerSesionesActivas();
        int cantActivas = activas.isEmpty() ? 1 : activas.size();
        int cantCorriendo = contarCuentasCorriendo();

        if (badgeEstado != null) {
            if (cantCorriendo > 0) {
                ponerIconoYTexto(badgeEstado, crearCirculoNeon(true, pulsoNeon, 10), "VIGILANDO (" + cantCorriendo + ")");
                badgeEstado.setTextColor(Color.parseColor("#4ADE80"));
                badgeEstado.setBackground(fondoRedondeado("#14532D", 8));
            } else {
                ponerIconoYTexto(badgeEstado, crearCirculoNeon(false, false, 10), "APAGADO");
                badgeEstado.setTextColor(Color.parseColor("#FCA5A5"));
                badgeEstado.setBackground(fondoRedondeado("#450A0A", 8));
            }
        }

        if (btnTabMosaico != null) {
            ponerIconoYTexto(btnTabMosaico, crearIconoVectorial("GRID", slotEnfocado == -1 ? "#FFFFFF" : "#A1A1AA", 11), "Todas (" + cantActivas + ")");
            btnTabMosaico.setBackground(fondoRedondeado(slotEnfocado == -1 ? "#0284C7" : "#27272A", 6));
            btnTabMosaico.setTextColor(Color.parseColor(slotEnfocado == -1 ? "#FFFFFF" : "#A1A1AA"));
        }

        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            SesionBot s = sesiones[i];
            if (s == null || s.lblTituloMini == null) continue;
            boolean corriendo = s.estaCorriendo();
            Drawable dotNeon = crearCirculoNeon(corriendo, pulsoNeon, 9);
            String colorTextoPanel = corriendo ? "#4ADE80" : "#9CA3AF";
            String nombre = s.nombreMostrado();

            ponerIconoYTexto(s.lblTituloMini, dotNeon, nombre);
            s.lblTituloMini.setTextColor(Color.parseColor(colorTextoPanel));

            if (s.btnMontoMini != null) {
                if (s.activa || (activas.isEmpty() && i == 0)) {
                    s.btnMontoMini.setVisibility(View.VISIBLE);
                    s.btnMontoMini.setText(s.montoCompra + "$");
                } else {
                    s.btnMontoMini.setVisibility(View.GONE);
                }
            }

            if (s.btnTabSelector != null) {
                s.btnTabSelector.setText(nombre);
                s.btnTabSelector.setTextColor(Color.parseColor(slotEnfocado == i ? "#FFFFFF" : "#A1A1AA"));
                s.btnTabSelector.setGravity(Gravity.CENTER);
                s.btnTabSelector.setVisibility(s.activa || (activas.isEmpty() && i == 0) ? View.VISIBLE : View.GONE);
                if (slotEnfocado == i) {
                    s.btnTabSelector.setBackground(fondoRedondeadoConBorde("#1E293B", "#0284C7", 6, 1));
                } else {
                    s.btnTabSelector.setBackground(fondoRedondeado("#27272A", 6));
                }
            }
        }
    }

    private void actualizarBotonesMandoSegunSeleccion() {
        if (btnIniciar == null || btnDetener == null) return;
        ArrayList<SesionBot> activas = obtenerSesionesActivas();
        if (activas.isEmpty()) {
            btnIniciar.setEnabled(true);
            btnIniciar.setBackground(fondoRedondeado("#16A34A", 8));
            ponerIconoYTexto(btnIniciar, crearIconoVectorial("PLAY", "#FFFFFF", 13), "INICIAR");
            btnIniciar.setTextColor(Color.WHITE);

            btnDetener.setEnabled(false);
            btnDetener.setBackground(fondoRedondeado("#7F1D1D", 8));
            ponerIconoYTexto(btnDetener, crearIconoVectorial("STOP", "#FCA5A5", 13), "DETENER");
            btnDetener.setTextColor(Color.parseColor("#FCA5A5"));
            return;
        }

        if (slotSeleccionadoBorde >= 0 && slotSeleccionadoBorde < MAX_CUENTAS_SIMULTANEAS && sesiones[slotSeleccionadoBorde].activa) {
            SesionBot sel = sesiones[slotSeleccionadoBorde];
            boolean corriendo = sel.estaCorriendo();

            btnIniciar.setEnabled(!corriendo);
            btnIniciar.setBackground(fondoRedondeado(corriendo ? "#14532D" : "#16A34A", 8));
            ponerIconoYTexto(btnIniciar, crearIconoVectorial("PLAY", corriendo ? "#86EFAC" : "#FFFFFF", 13), "INICIAR");
            btnIniciar.setTextColor(Color.parseColor(corriendo ? "#86EFAC" : "#FFFFFF"));

            btnDetener.setEnabled(corriendo);
            btnDetener.setBackground(fondoRedondeado(corriendo ? "#DC2626" : "#7F1D1D", 8));
            ponerIconoYTexto(btnDetener, crearIconoVectorial("STOP", corriendo ? "#FFFFFF" : "#FCA5A5", 13), "DETENER");
            btnDetener.setTextColor(Color.parseColor(corriendo ? "#FFFFFF" : "#FCA5A5"));
        } else {
            boolean algunaDetenida = false;
            boolean algunaCorriendo = false;
            for (SesionBot s : activas) {
                if (s.estaCorriendo()) algunaCorriendo = true;
                else algunaDetenida = true;
            }

            btnIniciar.setEnabled(algunaDetenida);
            btnIniciar.setBackground(fondoRedondeado(algunaDetenida ? "#16A34A" : "#14532D", 8));
            ponerIconoYTexto(btnIniciar, crearIconoVectorial("PLAY", algunaDetenida ? "#FFFFFF" : "#86EFAC", 13), "INICIAR");
            btnIniciar.setTextColor(Color.parseColor(algunaDetenida ? "#FFFFFF" : "#86EFAC"));

            btnDetener.setEnabled(algunaCorriendo);
            btnDetener.setBackground(fondoRedondeado(algunaCorriendo ? "#DC2626" : "#7F1D1D", 8));
            ponerIconoYTexto(btnDetener, crearIconoVectorial("STOP", algunaCorriendo ? "#FFFFFF" : "#FCA5A5", 13), "DETENER");
            btnDetener.setTextColor(Color.parseColor(algunaCorriendo ? "#FFFFFF" : "#FCA5A5"));
        }
    }

    private void reorganizarVistasNavegadores() {
        filaMosaicoSup.removeAllViews();
        filaMosaicoInf.removeAllViews();

        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            ViewGroup parent = (ViewGroup) sesiones[i].tarjetaCompleta.getParent();
            if (parent != null) parent.removeView(sesiones[i].tarjetaCompleta);
        }

        ArrayList<SesionBot> activas = obtenerSesionesActivas();
        if (activas.isEmpty()) {
            activas.add(sesiones[0]);
        }

        if (slotSeleccionadoBorde >= 0 && !sesiones[slotSeleccionadoBorde].activa) {
            slotSeleccionadoBorde = -1;
        }

        actualizarEstilosIndicadoresNeon();
        actualizarBordesSeleccionCuentas();
        actualizarBotonesMandoSegunSeleccion();
        sincronizarBarraUrlConSesionActiva();
        actualizarBarraCargaSuperior();

        if (slotEnfocado >= 0 && slotEnfocado < MAX_CUENTAS_SIMULTANEAS) {
            filaMosaicoSup.setVisibility(View.VISIBLE);
            filaMosaicoInf.setVisibility(View.GONE);
            for (SesionBot s : activas) {
                if (s.slotIndex == slotEnfocado) {
                    s.barraCabeceraMini.setVisibility(View.VISIBLE);
                    filaMosaicoSup.addView(s.tarjetaCompleta, new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
                } else {
                    filaMosaicoSup.addView(s.tarjetaCompleta, new LinearLayout.LayoutParams(1, 1));
                }
            }
            return;
        }

        int n = activas.size();
        if (n == 1) {
            filaMosaicoSup.setVisibility(View.VISIBLE);
            filaMosaicoInf.setVisibility(View.GONE);
            SesionBot s0 = activas.get(0);
            s0.barraCabeceraMini.setVisibility(View.VISIBLE);
            filaMosaicoSup.addView(s0.tarjetaCompleta, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        } else if (n == 2) {
            filaMosaicoSup.setVisibility(View.VISIBLE);
            filaMosaicoInf.setVisibility(View.GONE);
            for (int i = 0; i < 2; i++) {
                SesionBot s = activas.get(i);
                s.barraCabeceraMini.setVisibility(View.VISIBLE);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(1), dp(1), dp(1), dp(1));
                filaMosaicoSup.addView(s.tarjetaCompleta, lp);
            }
        } else if (n == 3) {
            filaMosaicoSup.setVisibility(View.VISIBLE);
            filaMosaicoInf.setVisibility(View.VISIBLE);
            for (int i = 0; i < 2; i++) {
                SesionBot s = activas.get(i);
                s.barraCabeceraMini.setVisibility(View.VISIBLE);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(1), dp(1), dp(1), dp(1));
                filaMosaicoSup.addView(s.tarjetaCompleta, lp);
            }
            SesionBot s2 = activas.get(2);
            s2.barraCabeceraMini.setVisibility(View.VISIBLE);
            LinearLayout.LayoutParams lpInf = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            lpInf.setMargins(dp(1), dp(1), dp(1), dp(1));
            filaMosaicoInf.addView(s2.tarjetaCompleta, lpInf);
        } else {
            filaMosaicoSup.setVisibility(View.VISIBLE);
            filaMosaicoInf.setVisibility(View.VISIBLE);
            for (int i = 0; i < 2; i++) {
                SesionBot s = activas.get(i);
                s.barraCabeceraMini.setVisibility(View.VISIBLE);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(1), dp(1), dp(1), dp(1));
                filaMosaicoSup.addView(s.tarjetaCompleta, lp);
            }
            for (int i = 2; i < 4; i++) {
                SesionBot s = activas.get(i);
                s.barraCabeceraMini.setVisibility(View.VISIBLE);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(1), dp(1), dp(1), dp(1));
                filaMosaicoInf.addView(s.tarjetaCompleta, lp);
            }
        }
    }

    private void cambiarSlotEnfocado(int nuevoSlot) {
        slotEnfocado = nuevoSlot;
        if (nuevoSlot >= 0) {
            slotInspeccionadoUrl = nuevoSlot;
        }
        reorganizarVistasNavegadores();
        inspeccionarEstadoYUrlReal(obtenerSesionControlUrl(), false);
    }

    private ArrayList<SesionBot> obtenerSesionesActivas() {
        ArrayList<SesionBot> lista = new ArrayList<>();
        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            if (sesiones[i].activa && !sesiones[i].usuario.isEmpty()) {
                lista.add(sesiones[i]);
            }
        }
        return lista;
    }

    private ImageView crearBotonIconoNav(String tipoIcono, Runnable accion) {
        ImageView iv = new ImageView(this);
        iv.setScaleType(ImageView.ScaleType.CENTER);
        iv.setClickable(true);
        iv.setImageDrawable(crearIconoVectorial(tipoIcono, "#E8EAED", 14));
        iv.setBackground(fondoRedondeado("#202124", 14));
        iv.setOnClickListener(v -> {
            iv.setBackground(fondoRedondeado("#3C4043", 14));
            handler.postDelayed(() -> iv.setBackground(fondoRedondeado("#202124", 14)), 180);
            if (accion != null) accion.run();
        });
        return iv;
    }

    private void toggleBarraZoomChrome() {
        barraZoomDesplegable.setVisibility(
                barraZoomDesplegable.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
    }

    private void retrocederSesionIndividual(final SesionBot s) {
        if (s == null || s.webView == null) return;
        s.webView.stopLoading();
        if (s.webView.canGoBack()) {
            s.webView.goBack();
            logCuenta(s, "[NAV] Retrocediendo a la pagina anterior...");
        }
    }

    private void forzarRecargaCuentaSeleccionada() {
        if (!hayInternetDisponible()) {
            log("[RED] Sin internet en el telefono.");
            return;
        }
        ArrayList<SesionBot> activas = obtenerSesionesActivas();
        if (slotSeleccionadoBorde >= 0 && slotSeleccionadoBorde < MAX_CUENTAS_SIMULTANEAS && sesiones[slotSeleccionadoBorde].activa) {
            recargarSesionIndividual(sesiones[slotSeleccionadoBorde]);
            logCuenta(sesiones[slotSeleccionadoBorde], "[NAV] Recargando pagina de la cuenta...");
        } else if (slotEnfocado >= 0 && slotEnfocado < MAX_CUENTAS_SIMULTANEAS) {
            recargarSesionIndividual(sesiones[slotEnfocado]);
            logCuenta(sesiones[slotEnfocado], "[NAV] Recargando pagina de la cuenta...");
        } else if (!activas.isEmpty()) {
            for (SesionBot s : activas) {
                recargarSesionIndividual(s);
            }
            log("[NAV] Recargando todas las cuentas registradas...");
        } else {
            recargarSesionIndividual(sesiones[0]);
            log("[NAV] Recargando pagina...");
        }
    }

    private void recargarSesionIndividual(final SesionBot s) {
        if (s == null || s.webView == null) return;
        s.cargandoWeb = true;
        s.progresoWeb = 18;
        actualizarBarraCargaDeSesion(s);

        String urlActual = s.webView.getUrl();
        if (urlActual == null || urlActual.isEmpty() || urlActual.startsWith("about:") || urlActual.startsWith("chrome")) {
            urlActual = (s.ultimaUrlValida != null && !s.ultimaUrlValida.isEmpty()) ? s.ultimaUrlValida : URL_LOGIN;
        }
        final String targetUrl = limpiarUrlVisual(urlActual);
        s.webView.stopLoading();
        s.webView.loadUrl(targetUrl);
    }

    private void cambiarZoomWeb(int delta) {
        nivelZoom = Math.max(40, Math.min(150, nivelZoom + delta));
        prefs.edit().putInt("zoom_web", nivelZoom).apply();
        if (btnChromeZoom != null) btnChromeZoom.setText(nivelZoom + "%");
        if (lblZoomActualBarra != null) lblZoomActualBarra.setText("Zoom: " + nivelZoom + "%");
        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            aplicarZoomASesion(sesiones[i]);
        }
    }

    private void aplicarZoomASesion(SesionBot s) {
        if (s == null || s.webView == null) return;
        try {
            s.webView.getSettings().setTextZoom(nivelZoom);
            String jsZoom = "if(document.body){ document.body.style.zoom = '" + nivelZoom + "%'; }";
            evaluarJS(s, jsZoom, null);
        } catch (Exception ignored) {}
    }

    private void navegarDesdeBarraUrl() {
        String raw = edtUrlBar.getText().toString().trim();
        if (raw.isEmpty()) return;
        if (!raw.startsWith("http://") && !raw.startsWith("https://")) {
            if (raw.contains(".") && !raw.contains(" ")) {
                raw = "https://" + raw;
            } else {
                raw = "https://www.google.com/search?q=" + raw.replace(" ", "+");
            }
        }
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(edtUrlBar.getWindowToken(), 0);
        } catch (Exception ignored) {}
        edtUrlBar.clearFocus();
        if (!hayInternetDisponible()) {
            log("[RED] No hay conexion a internet.");
            return;
        }

        SesionBot obj = obtenerSesionControlUrl();
        if (obj != null && obj.webView != null) {
            obj.cargandoWeb = true;
            obj.progresoWeb = 15;
            actualizarBarraCargaDeSesion(obj);
            obj.ultimaUrlValida = raw;
            obj.webView.stopLoading();
            obj.webView.loadUrl(raw);
            logCuenta(obj, "[NAV] Navegando a: " + raw);
        }
    }

    @SuppressWarnings("deprecation")
    private boolean hayInternetDisponible() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network net = cm.getActiveNetwork();
                if (net == null) return false;
                NetworkCapabilities caps = cm.getNetworkCapabilities(net);
                return caps != null && (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                        || caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                        || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
            } else {
                NetworkInfo ni = cm.getActiveNetworkInfo();
                return ni != null && ni.isConnected();
            }
        } catch (Exception ignored) {
            return true;
        }
    }

    private void registrarMonitorPasivoRed() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return;
            networkCallback = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onLost(Network network) {
                    runOnUiThread(() -> {
                        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
                            if (sesiones[i].webView != null) sesiones[i].webView.stopLoading();
                        }
                        if (!avisoSinInternetMostrado) {
                            avisoSinInternetMostrado = true;
                            log("[RED] Internet desconectado.");
                        }
                    });
                }

                @Override
                public void onAvailable(Network network) {
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            cm.bindProcessToNetwork(network);
                        }
                    } catch (Throwable ignored) {}
                    runOnUiThread(() -> {
                        if (avisoSinInternetMostrado) {
                            avisoSinInternetMostrado = false;
                            log("[RED] Internet restablecido.");
                            long ahora = System.currentTimeMillis();
                            for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
                                sesiones[i].tiempoEstadoMs = ahora;
                                sesiones[i].accionEnCurso = false;
                            }
                        }
                    });
                }
            };
            cm.registerDefaultNetworkCallback(networkCallback);
        } catch (Exception ignored) {}
    }

    private void reiniciarConexionIndividual(final SesionBot s, final boolean esManual) {
        if (s == null || s.microCortePropio) return;
        s.microCortePropio = true;
        logCuenta(s, "[RED] Reiniciando conexion interna...");
        final WebView wv = s.webView;
        if (wv != null) {
            try {
                wv.stopLoading();
                wv.getSettings().setBlockNetworkLoads(true);
                evaluarJS(s, "if(window.stop){try{window.stop();}catch(e){}}", null);
            } catch (Exception ignored) {}
        }
        handler.postDelayed(() -> {
            if (wv != null) {
                try {
                    wv.getSettings().setBlockNetworkLoads(false);
                } catch (Exception ignored) {}
            }
            s.microCortePropio = false;
            if (esManual && s.estaCorriendo() && s.estadoActual == EstadoBot.CERRANDO_SESION) {
                s.accionEnCurso = false;
            }
            logCuenta(s, "[RED] Conexion restablecida.");
        }, 1200);
    }

    private TextView crearTexto(String texto, String colorHex, float sizeSp, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(texto);
        tv.setTextColor(Color.parseColor(colorHex));
        tv.setTextSize(sizeSp);
        if (bold) tv.setTypeface(null, Typeface.BOLD);
        return tv;
    }

    private Button crearBoton(String texto, String bgHex, String fgHex, float sizeSp, Runnable accion) {
        Button b = new Button(this);
        b.setText(texto);
        b.setAllCaps(false);
        b.setTextColor(Color.parseColor(fgHex));
        b.setTextSize(sizeSp);
        b.setTypeface(null, Typeface.BOLD);
        b.setPadding(dp(4), 0, dp(4), 0);
        b.setBackground(fondoRedondeado(bgHex, 8));
        b.setOnClickListener(v -> { if (accion != null) accion.run(); });
        return b;
    }

    private Button crearBotonConIcono(String tipoIcono, String texto, String bgHex, String fgHex, float sizeSp, Runnable accion) {
        Button b = crearBoton("", bgHex, fgHex, sizeSp, accion);
        Drawable d = crearIconoVectorial(tipoIcono, fgHex, 14);
        ponerIconoYTexto(b, d, texto);
        return b;
    }

    private void togglePrivacidadUsuario() {
        usuarioOculto = !usuarioOculto;
        actualizarTextoBotonUsuario();
        actualizarEstilosIndicadoresNeon();
    }

    private void actualizarTextoBotonUsuario() {
        if (btnCuenta == null || btnOjoPrivacidad == null) return;
        int n = obtenerSesionesActivas().size();
        String textoCont = (n == 0) ? "0 Cuentas Registradas" : (n == 1 ? "1 Cuenta Registrada" : (n + " Cuentas Registradas"));
        ponerIconoYTexto(btnCuenta, crearIconoVectorial("USERS", "#38BDF8", 14), textoCont);
        ponerIconoYTexto(btnOjoPrivacidad, crearIconoVectorial(usuarioOculto ? "EYE_OFF" : "EYE", "#F4F4F5", 14), "");
    }

    private JSONObject obtenerCuentasGuardadas() {
        try { return new JSONObject(prefs.getString("cuentas_json", "{}")); }
        catch (Exception e) { return new JSONObject(); }
    }

    private ArrayList<String> obtenerNombresCuentasActivasPrefs() {
        ArrayList<String> res = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString("cuentas_activas_arr", "[]"));
            for (int i = 0; i < arr.length() && res.size() < MAX_CUENTAS_SIMULTANEAS; i++) {
                String u = arr.optString(i, "");
                if (!u.isEmpty() && !res.contains(u)) res.add(u);
            }
        } catch (Exception ignored) {}
        if (res.isEmpty()) {
            String ultima = prefs.getString("ultima_cuenta", "");
            if (!ultima.isEmpty()) res.add(ultima);
        }
        return res;
    }

    private void guardarNombresCuentasActivasPrefs(ArrayList<String> activas) {
        JSONArray arr = new JSONArray();
        for (int i = 0; i < activas.size() && i < MAX_CUENTAS_SIMULTANEAS; i++) {
            arr.put(activas.get(i));
        }
        prefs.edit().putString("cuentas_activas_arr", arr.toString()).apply();
    }

    private void cargarCuentasActivasGuardadas() {
        JSONObject todas = obtenerCuentasGuardadas();
        ArrayList<String> nombresActivos = obtenerNombresCuentasActivasPrefs();

        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            sesiones[i].activa = false;
            sesiones[i].tipoDoc = "V";
            sesiones[i].cedula = "";
            sesiones[i].usuario = "";
            sesiones[i].contrasena = "";
            sesiones[i].montoCompra = MONTO_DEFECTO;
        }

        int slot = 0;
        for (String nombre : nombresActivos) {
            if (slot >= MAX_CUENTAS_SIMULTANEAS) break;
            if (todas.has(nombre)) {
                JSONObject d = todas.optJSONObject(nombre);
                if (d != null) {
                    sesiones[slot].activa = true;
                    sesiones[slot].tipoDoc = d.optString("tipo_doc", "V");
                    sesiones[slot].cedula = d.optString("cedula", "");
                    sesiones[slot].usuario = d.optString("usuario", "");
                    sesiones[slot].contrasena = d.optString("clave", "");
                    int mCuenta = d.optInt("monto", MONTO_DEFECTO);
                    sesiones[slot].montoCompra = esMontoValido(mCuenta) ? mCuenta : MONTO_DEFECTO;
                    slot++;
                }
            }
        }

        // Cargar URL_LOGIN solo en las cuentas activas (o en el panel 0 si no hay cuentas) para usar el 100% del ancho de banda en ellas
        boolean algunaActiva = false;
        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            if (sesiones[i].activa) {
                algunaActiva = true;
                if (sesiones[i].webView != null && (sesiones[i].webView.getUrl() == null || sesiones[i].webView.getUrl().isEmpty())) {
                    sesiones[i].webView.loadUrl(URL_LOGIN);
                }
            }
        }
        if (!algunaActiva && sesiones[0].webView != null && (sesiones[0].webView.getUrl() == null || sesiones[0].webView.getUrl().isEmpty())) {
            sesiones[0].webView.loadUrl(URL_LOGIN);
        }

        actualizarTextoBotonUsuario();
        reorganizarVistasNavegadores();
    }

    private void toggleCampoOjo(EditText edt, Button btn) {
        boolean estaOculto = (edt.getTransformationMethod() instanceof PasswordTransformationMethod);
        if (estaOculto) {
            edt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            edt.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            btn.setBackground(fondoRedondeado("#52525B", 6));
            ponerIconoYTexto(btn, crearIconoVectorial("EYE", "#F4F4F5", 14), "");
        } else {
            edt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            edt.setTransformationMethod(PasswordTransformationMethod.getInstance());
            btn.setBackground(fondoRedondeado("#27272A", 6));
            ponerIconoYTexto(btn, crearIconoVectorial("EYE_OFF", "#F4F4F5", 14), "");
        }
        edt.setSelection(edt.getText().length());
    }

    private void mostrarPopupCuenta() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        ScrollView scrollPopup = new ScrollView(this);
        scrollPopup.setBackgroundColor(Color.parseColor("#18181B"));

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(16), dp(14), dp(16), dp(14));
        layout.setBackgroundColor(Color.parseColor("#18181B"));
        scrollPopup.addView(layout);

        TextView titulo = crearTexto("Gestión de Cuentas (Hasta 4 Simultáneas)", "#F4F4F5", 15, true);
        titulo.setPadding(0, 0, 0, dp(8));
        layout.addView(titulo);

        final JSONObject cuentasObj = obtenerCuentasGuardadas();
        final ArrayList<String> activasSeleccionadas = obtenerNombresCuentasActivasPrefs();

        TextView subActivas = crearTexto("1. Marca las cuentas registradas a usar (Máx. 4):", "#38BDF8", 11, true);
        subActivas.setPadding(0, 0, 0, dp(4));
        layout.addView(subActivas);

        final LinearLayout contenedorChecks = new LinearLayout(this);
        contenedorChecks.setOrientation(LinearLayout.VERTICAL);
        contenedorChecks.setPadding(dp(8), dp(6), dp(8), dp(6));
        contenedorChecks.setBackground(fondoRedondeado("#27272A", 8));
        layout.addView(contenedorChecks);

        final Runnable[] refrescarListaCheckboxes = new Runnable[1];
        refrescarListaCheckboxes[0] = () -> {
            contenedorChecks.removeAllViews();
            Iterator<String> kIt = cuentasObj.keys();
            boolean hayAlguna = false;
            while (kIt.hasNext()) {
                hayAlguna = true;
                final String usrKey = kIt.next();
                JSONObject objC = cuentasObj.optJSONObject(usrKey);
                String cedInfo = objC != null ? (objC.optString("tipo_doc", "V") + "-" + objC.optString("cedula", "")) : "";
                int montoInfo = (objC != null && esMontoValido(objC.optInt("monto", MONTO_DEFECTO))) ? objC.optInt("monto", MONTO_DEFECTO) : MONTO_DEFECTO;

                LinearLayout filaChk = new LinearLayout(this);
                filaChk.setOrientation(LinearLayout.HORIZONTAL);
                filaChk.setGravity(Gravity.CENTER_VERTICAL);

                CheckBox cb = new CheckBox(this);
                cb.setText(usrKey + "  (" + cedInfo + ")");
                cb.setTextColor(Color.parseColor("#F4F4F5"));
                cb.setTextSize(12);
                cb.setChecked(activasSeleccionadas.contains(usrKey));
                cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        if (activasSeleccionadas.size() >= MAX_CUENTAS_SIMULTANEAS && !activasSeleccionadas.contains(usrKey)) {
                            buttonView.setChecked(false);
                            Toast.makeText(this, "Máximo 4 cuentas simultáneas permitidas", Toast.LENGTH_SHORT).show();
                        } else if (!activasSeleccionadas.contains(usrKey)) {
                            activasSeleccionadas.add(usrKey);
                        }
                    } else {
                        activasSeleccionadas.remove(usrKey);
                    }
                });

                TextView btnMontoFila = new TextView(this);
                btnMontoFila.setText(montoInfo + "$");
                btnMontoFila.setTextColor(Color.parseColor("#4ADE80"));
                btnMontoFila.setTextSize(10.5f);
                btnMontoFila.setTypeface(null, Typeface.BOLD);
                btnMontoFila.setGravity(Gravity.CENTER);
                btnMontoFila.setPadding(dp(8), dp(3), dp(8), dp(3));
                btnMontoFila.setBackground(fondoRedondeadoConBorde("#14532D", "#22C55E", 6, 1));
                btnMontoFila.setOnClickListener(v -> mostrarPopupMontoGenerico(usrKey, montoInfo, (nuevoMonto) -> {
                    try {
                        JSONObject cObj = cuentasObj.optJSONObject(usrKey);
                        if (cObj != null) {
                            cObj.put("monto", nuevoMonto);
                            cuentasObj.put(usrKey, cObj);
                            prefs.edit().putString("cuentas_json", cuentasObj.toString()).apply();
                        }
                    } catch (Exception ignored) {}
                    for (int k = 0; k < MAX_CUENTAS_SIMULTANEAS; k++) {
                        if (sesiones[k].activa && usrKey.equals(sesiones[k].usuario)) {
                            sesiones[k].montoCompra = nuevoMonto;
                            if (sesiones[k].btnMontoMini != null) {
                                sesiones[k].btnMontoMini.setText(nuevoMonto + "$");
                            }
                        }
                    }
                    refrescarListaCheckboxes[0].run();
                }));

                filaChk.addView(cb, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                filaChk.addView(btnMontoFila, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                contenedorChecks.addView(filaChk);
            }
            if (!hayAlguna) {
                TextView tvVacio = crearTexto("No hay cuentas guardadas todavía. Agrega una abajo.", "#A1A1AA", 11, false);
                contenedorChecks.addView(tvVacio);
            }
        };
        refrescarListaCheckboxes[0].run();

        TextView subEditor = crearTexto("2. Agregar Cuenta o Editar Existente:", "#38BDF8", 11, true);
        subEditor.setPadding(0, dp(10), 0, dp(4));
        layout.addView(subEditor);

        final ArrayList<String> listaNombres = new ArrayList<>();
        final Runnable actualizarSelectorNombres = () -> {
            listaNombres.clear();
            listaNombres.add("Agregar Cuenta");
            Iterator<String> keys = cuentasObj.keys();
            while (keys.hasNext()) listaNombres.add(keys.next());
        };
        actualizarSelectorNombres.run();

        final String[] cuentaSeleccionada = {"Agregar Cuenta"};
        final String[] tipoSeleccionado = {"V"};

        LinearLayout filaSel = new LinearLayout(this);
        filaSel.setOrientation(LinearLayout.HORIZONTAL);
        final Button btnSelectCuenta = crearBoton(cuentaSeleccionada[0] + "  ▼", "#27272A", "#F4F4F5", 12, null);
        LinearLayout.LayoutParams lpSel = new LinearLayout.LayoutParams(0, dp(38), 1f);
        lpSel.setMargins(0, 0, dp(6), 0);
        filaSel.addView(btnSelectCuenta, lpSel);

        LinearLayout filaCed = new LinearLayout(this);
        filaCed.setOrientation(LinearLayout.HORIZONTAL);
        filaCed.setPadding(0, dp(8), 0, dp(4));

        final String[] tiposDocArray = {"V", "E", "J", "P", "G", "C", "R"};
        final Button btnTipoDoc = crearBoton(tipoSeleccionado[0] + " ▼", "#27272A", "#F4F4F5", 12, null);
        btnTipoDoc.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Tipo de Documento")
                .setItems(tiposDocArray, (d, which) -> {
                    tipoSeleccionado[0] = tiposDocArray[which];
                    btnTipoDoc.setText(tipoSeleccionado[0] + " ▼");
                }).show());

        final EditText edtCedula = new EditText(this);
        edtCedula.setHint("Cédula");
        edtCedula.setHintTextColor(Color.parseColor("#94A3B8"));
        edtCedula.setTextColor(Color.parseColor("#F4F4F5"));
        edtCedula.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        edtCedula.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
        edtCedula.setBackground(fondoRedondeado("#27272A", 6));
        edtCedula.setPadding(dp(10), dp(6), dp(10), dp(6));

        final Button btnOjoCed = crearBotonConIcono("EYE", "", "#52525B", "#F4F4F5", 12, null);
        btnOjoCed.setOnClickListener(v -> toggleCampoOjo(edtCedula, btnOjoCed));

        LinearLayout.LayoutParams lpTipo = new LinearLayout.LayoutParams(dp(58), dp(38));
        lpTipo.setMargins(0, 0, dp(4), 0);
        LinearLayout.LayoutParams lpEdt = new LinearLayout.LayoutParams(0, dp(38), 1f);
        lpEdt.setMargins(0, 0, dp(4), 0);
        filaCed.addView(btnTipoDoc, lpTipo);
        filaCed.addView(edtCedula, lpEdt);
        filaCed.addView(btnOjoCed, new LinearLayout.LayoutParams(dp(38), dp(38)));

        LinearLayout filaUsr = new LinearLayout(this);
        filaUsr.setOrientation(LinearLayout.HORIZONTAL);
        filaUsr.setPadding(0, dp(4), 0, dp(4));

        final EditText edtUsuario = new EditText(this);
        edtUsuario.setHint("Usuario");
        edtUsuario.setHintTextColor(Color.parseColor("#94A3B8"));
        edtUsuario.setTextColor(Color.parseColor("#F4F4F5"));
        edtUsuario.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        edtUsuario.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
        edtUsuario.setBackground(fondoRedondeado("#27272A", 6));
        edtUsuario.setPadding(dp(10), dp(6), dp(10), dp(6));

        final Button btnOjoUsr = crearBotonConIcono("EYE", "", "#52525B", "#F4F4F5", 12, null);
        btnOjoUsr.setOnClickListener(v -> toggleCampoOjo(edtUsuario, btnOjoUsr));
        filaUsr.addView(edtUsuario, lpEdt);
        filaUsr.addView(btnOjoUsr, new LinearLayout.LayoutParams(dp(38), dp(38)));

        LinearLayout filaClv = new LinearLayout(this);
        filaClv.setOrientation(LinearLayout.HORIZONTAL);
        filaClv.setPadding(0, dp(4), 0, dp(8));

        final EditText edtClave = new EditText(this);
        edtClave.setHint("Contraseña");
        edtClave.setHintTextColor(Color.parseColor("#94A3B8"));
        edtClave.setTextColor(Color.parseColor("#F4F4F5"));
        edtClave.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        edtClave.setTransformationMethod(PasswordTransformationMethod.getInstance());
        edtClave.setBackground(fondoRedondeado("#27272A", 6));
        edtClave.setPadding(dp(10), dp(6), dp(10), dp(6));

        final Button btnOjoClv = crearBotonConIcono("EYE_OFF", "", "#27272A", "#F4F4F5", 12, null);
        btnOjoClv.setOnClickListener(v -> toggleCampoOjo(edtClave, btnOjoClv));
        filaClv.addView(edtClave, lpEdt);
        filaClv.addView(btnOjoClv, new LinearLayout.LayoutParams(dp(38), dp(38)));

        btnSelectCuenta.setOnClickListener(v -> {
            actualizarSelectorNombres.run();
            String[] items = listaNombres.toArray(new String[0]);
            new AlertDialog.Builder(this)
                    .setTitle("Seleccionar Cuenta")
                    .setItems(items, (d, which) -> {
                        String sel = items[which];
                        cuentaSeleccionada[0] = sel;
                        btnSelectCuenta.setText(sel + "  ▼");
                        if (sel.equals("Agregar Cuenta")) {
                            edtCedula.setText(""); edtUsuario.setText(""); edtClave.setText("");
                        } else {
                            JSONObject dat = cuentasObj.optJSONObject(sel);
                            if (dat != null) {
                                tipoSeleccionado[0] = dat.optString("tipo_doc", "V");
                                btnTipoDoc.setText(tipoSeleccionado[0] + " ▼");
                                edtCedula.setText(dat.optString("cedula", ""));
                                edtUsuario.setText(dat.optString("usuario", ""));
                                edtClave.setText(dat.optString("clave", ""));
                            }
                        }
                    }).show();
        });

        builder.setView(scrollPopup);
        final AlertDialog dialog = builder.create();

        Button btnEliminar = crearBotonConIcono("CLOSE", "", "#27272A", "#A1A1AA", 13, () -> {
            String sel = cuentaSeleccionada[0];
            if (!sel.equals("Agregar Cuenta") && cuentasObj.has(sel)) {
                cuentasObj.remove(sel);
                activasSeleccionadas.remove(sel);
                prefs.edit().putString("cuentas_json", cuentasObj.toString()).apply();
                guardarNombresCuentasActivasPrefs(activasSeleccionadas);
                cuentaSeleccionada[0] = "Agregar Cuenta";
                btnSelectCuenta.setText("Agregar Cuenta  ▼");
                edtCedula.setText(""); edtUsuario.setText(""); edtClave.setText("");
                refrescarListaCheckboxes[0].run();
                cargarCuentasActivasGuardadas();
            }
        });
        filaSel.addView(btnEliminar, new LinearLayout.LayoutParams(dp(42), dp(38)));

        layout.addView(filaSel);
        layout.addView(filaCed);
        layout.addView(filaUsr);
        layout.addView(filaClv);

        Button btnGuardarCuenta = crearBotonConIcono("PLUS", "Guardar Cuenta en la Lista", "#3F3F46", "#FFFFFF", 12, () -> {
            String u = edtUsuario.getText().toString().trim();
            String c = edtCedula.getText().toString().trim();
            String p = edtClave.getText().toString().trim();
            if (u.isEmpty() || c.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "Completa Cédula, Usuario y Contraseña", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                int montoPrevio = MONTO_DEFECTO;
                JSONObject existente = cuentasObj.optJSONObject(u);
                if (existente != null && esMontoValido(existente.optInt("monto", MONTO_DEFECTO))) {
                    montoPrevio = existente.optInt("monto", MONTO_DEFECTO);
                }
                JSONObject nuevo = new JSONObject();
                nuevo.put("tipo_doc", tipoSeleccionado[0]);
                nuevo.put("cedula", c);
                nuevo.put("usuario", u);
                nuevo.put("clave", p);
                nuevo.put("monto", montoPrevio);
                cuentasObj.put(u, nuevo);
                if (!activasSeleccionadas.contains(u) && activasSeleccionadas.size() < MAX_CUENTAS_SIMULTANEAS) {
                    activasSeleccionadas.add(u);
                }
                prefs.edit().putString("cuentas_json", cuentasObj.toString()).putString("ultima_cuenta", u).apply();
                guardarNombresCuentasActivasPrefs(activasSeleccionadas);
                edtCedula.setText(""); edtUsuario.setText(""); edtClave.setText("");
                cuentaSeleccionada[0] = "Agregar Cuenta";
                btnSelectCuenta.setText("Agregar Cuenta  ▼");
                refrescarListaCheckboxes[0].run();
                Toast.makeText(this, "Cuenta guardada: " + u, Toast.LENGTH_SHORT).show();
            } catch (Exception ignored) {}
        });
        LinearLayout.LayoutParams lpBtnAdd = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
        lpBtnAdd.setMargins(0, 0, 0, dp(8));
        layout.addView(btnGuardarCuenta, lpBtnAdd);

        Button btnAplicar = crearBotonConIcono("CHECK", "Aplicar Cuentas Seleccionadas", "#0284C7", "#FFFFFF", 13, () -> {
            String uPend = edtUsuario.getText().toString().trim();
            String cPend = edtCedula.getText().toString().trim();
            String pPend = edtClave.getText().toString().trim();
            if (!uPend.isEmpty() && !cPend.isEmpty() && !pPend.isEmpty()) {
                try {
                    int montoPrevio = MONTO_DEFECTO;
                    JSONObject existente = cuentasObj.optJSONObject(uPend);
                    if (existente != null && esMontoValido(existente.optInt("monto", MONTO_DEFECTO))) {
                        montoPrevio = existente.optInt("monto", MONTO_DEFECTO);
                    }
                    JSONObject nuevo = new JSONObject();
                    nuevo.put("tipo_doc", tipoSeleccionado[0]);
                    nuevo.put("cedula", cPend);
                    nuevo.put("usuario", uPend);
                    nuevo.put("clave", pPend);
                    nuevo.put("monto", montoPrevio);
                    cuentasObj.put(uPend, nuevo);
                    if (!activasSeleccionadas.contains(uPend) && activasSeleccionadas.size() < MAX_CUENTAS_SIMULTANEAS) {
                        activasSeleccionadas.add(uPend);
                    }
                    prefs.edit().putString("cuentas_json", cuentasObj.toString()).putString("ultima_cuenta", uPend).apply();
                } catch (Exception ignored) {}
            }
            guardarNombresCuentasActivasPrefs(activasSeleccionadas);
            cargarCuentasActivasGuardadas();
            dialog.dismiss();
        });
        layout.addView(btnAplicar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42)));
        dialog.show();
    }

    private void log(String msg) {
        final String hora = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        final String limpio = msg.replaceAll("[\\uD800-\\uDBFF][\\uDC00-\\uDFFF]|[\\u2600-\\u27BF]", "").trim();
        runOnUiThread(() -> {
            if (txtConsola != null) {
                txtConsola.append(hora + "  " + limpio + "\n");
                if (consolaVisible) scrollConsola.post(() -> scrollConsola.fullScroll(View.FOCUS_DOWN));
            }
        });
    }

    private void logCuenta(final SesionBot s, String msg) {
        final String hora = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        final String limpio = msg.replaceAll("[\\uD800-\\uDBFF][\\uDC00-\\uDFFF]|[\\u2600-\\u27BF]", "").trim();
        runOnUiThread(() -> {
            if (txtConsola != null) {
                txtConsola.append(hora + "  [" + s.nombreMostrado() + "] " + limpio + "\n");
                if (consolaVisible) scrollConsola.post(() -> scrollConsola.fullScroll(View.FOCUS_DOWN));
            }
        });
    }

    // =========================================================================================
    // MOTOR DEL BOT (SIN TECLADO AUTOMÁTICO + CIERRE EN 1 INTENTO + ALTA VELOCIDAD)
    // =========================================================================================
    private void cambiarEstado(SesionBot s, EstadoBot nuevoEstado) {
        s.estadoActual = nuevoEstado;
        s.tiempoEstadoMs = System.currentTimeMillis();
        s.accionEnCurso = false;

        String txtEst = nombreCortoEstado(nuevoEstado);
        String colHex = (nuevoEstado == EstadoBot.DETENIDO) ? "#9CA3AF"
                : ((nuevoEstado == EstadoBot.VIGILANDO || nuevoEstado == EstadoBot.COMPRANDO) ? "#4ADE80" : "#38BDF8");

        if (s.lblEstadoMini != null) {
            s.lblEstadoMini.setText(txtEst);
            s.lblEstadoMini.setTextColor(Color.parseColor(colHex));
        }

        actualizarEstilosIndicadoresNeon();
        actualizarBotonesMandoSegunSeleccion();
    }

    private String nombreCortoEstado(EstadoBot st) {
        switch (st) {
            case DETENIDO: return "DETENIDO";
            case CARGANDO_LOGIN:
            case ESPERANDO_ESTABILIZAR_LOGIN: return "LOGIN";
            case ENVIANDO_FASE1: return "USUARIO";
            case ESPERANDO_CARGA_PASS:
            case ESPERANDO_ESTABILIZAR_PASS:
            case ENVIANDO_FASE2: return "CLAVE";
            case ESPERANDO_CARGA_INICIO:
            case ESPERANDO_ESTABILIZAR_INICIO: return "ENTRANDO";
            case NAVEGANDO_MENU: return "MENU";
            case VIGILANDO: return "VIGILANDO";
            case ESPERANDO_FORM_INTENTO1: return "INTENTO 1";
            case LIMPIANDO_PANTALLA: return "LIMPIANDO";
            case ESPERANDO_FORM_INTENTO2: return "INTENTO 2";
            case ESPERANDO_ESTABILIZAR_FORM:
            case LLENANDO_COMPRA:
            case COMPRANDO: return "COMPRANDO";
            case CERRANDO_SESION: return "SALIENDO";
            case REINICIANDO_RED: return "RECONECTANDO";
            default: return "";
        }
    }

    private void accionBotonIniciar() {
        ArrayList<SesionBot> activas = obtenerSesionesActivas();
        if (activas.isEmpty()) {
            mostrarPopupCuenta();
            return;
        }
        concentrarRedAlMaximoEnEstePrograma(true);

        if (slotSeleccionadoBorde >= 0 && slotSeleccionadoBorde < MAX_CUENTAS_SIMULTANEAS && sesiones[slotSeleccionadoBorde].activa) {
            SesionBot s = sesiones[slotSeleccionadoBorde];
            slotInspeccionadoUrl = s.slotIndex;
            iniciarSesionIndividual(s);
            logCuenta(s, "[SISTEMA] Cuenta iniciada.");
        } else if (slotEnfocado >= 0 && slotEnfocado < MAX_CUENTAS_SIMULTANEAS && sesiones[slotEnfocado].activa) {
            SesionBot s = sesiones[slotEnfocado];
            slotInspeccionadoUrl = s.slotIndex;
            iniciarSesionIndividual(s);
            logCuenta(s, "[SISTEMA] Cuenta iniciada.");
        } else {
            int iniciadas = 0;
            for (SesionBot s : activas) {
                if (!s.estaCorriendo()) {
                    iniciarSesionIndividual(s);
                    if (iniciadas == 0) slotInspeccionadoUrl = s.slotIndex;
                    iniciadas++;
                }
            }
            log("[SISTEMA] Vigilante iniciado en " + iniciadas + " cuenta(s).");
        }
        actualizarEstilosIndicadoresNeon();
        actualizarBotonesMandoSegunSeleccion();
        sincronizarBarraUrlConSesionActiva();
    }

    private void iniciarSesionIndividual(SesionBot s) {
        s.corriendo = true;
        s.vueltaActual = 0;
        s.intentoLogout = 0;
        s.tiempoInicioSesionMs = 0;
        s.compraCompletada = false;
        cambiarEstado(s, EstadoBot.CARGANDO_LOGIN);
    }

    private void accionBotonDetener() {
        ArrayList<SesionBot> activas = obtenerSesionesActivas();
        if (slotSeleccionadoBorde >= 0 && slotSeleccionadoBorde < MAX_CUENTAS_SIMULTANEAS && sesiones[slotSeleccionadoBorde].activa) {
            SesionBot s = sesiones[slotSeleccionadoBorde];
            detenerSesionIndividual(s);
            logCuenta(s, "[SISTEMA] Cuenta detenida individualmente.");
        } else {
            for (SesionBot s : activas) {
                detenerSesionIndividual(s);
            }
            lblReloginVal.setText(minutosRelogin + " min (--:--)");
            log("[SISTEMA] Todas las cuentas detenidas.");
        }
        actualizarEstilosIndicadoresNeon();
        actualizarBotonesMandoSegunSeleccion();
    }

    private void detenerTodasLasCuentasSilencioso() {
        for (SesionBot s : obtenerSesionesActivas()) {
            detenerSesionIndividual(s);
        }
        if (lblReloginVal != null) {
            lblReloginVal.setText(minutosRelogin + " min (--:--)");
        }
        actualizarEstilosIndicadoresNeon();
        actualizarBotonesMandoSegunSeleccion();
    }

    private void detenerSesionIndividual(SesionBot s) {
        s.corriendo = false;
        s.tiempoInicioSesionMs = 0;
        s.cargandoWeb = false;
        s.progresoWeb = 100;
        if (s.webView != null) s.webView.stopLoading();
        actualizarBarraCargaDeSesion(s);
        cambiarEstado(s, EstadoBot.DETENIDO);
    }

    private void ocultarTecladoSuave() {
        try {
            View v = getCurrentFocus();
            if (v instanceof WebView) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
            }
        } catch (Exception ignored) {}
    }

    private void evaluarJS(SesionBot s, String script, ValueCallback<String> callback) {
        if (s == null || s.webView == null) return;
        s.webView.evaluateJavascript("(function() { try { " + script + " } catch(e) { return 'ERR:' + e.message; } })()", callback);
    }

    private void iniciarCicloReloj() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                pulsoNeon = !pulsoNeon;
                actualizarEstilosIndicadoresNeon();

                long ahoraCiclo = System.currentTimeMillis();
                if (ahoraCiclo - ultimaVerificacionNubeMs > 30000) {
                    ultimaVerificacionNubeMs = ahoraCiclo;
                    if (loginClienteOverlay != null && loginClienteOverlay.getVisibility() != View.VISIBLE) {
                        String uAct = prefs.getString("usr_licencia_activa_v3", "");
                        String cAct = prefs.getString("clv_licencia_activa_v3", "");
                        if (!uAct.isEmpty() && !cAct.isEmpty()) {
                            validarCredencialesEnNubeOLocal(uAct, cAct, true, true);
                        }
                    }
                }

                ArrayList<SesionBot> activas = obtenerSesionesActivas();
                boolean internetOk = hayInternetDisponible();

                if (hayAlgunaCuentaCorriendo()) {
                    verificarTiemposDeSesionIndependientes(activas);
                    for (SesionBot s : activas) {
                        if (s.estaCorriendo()) {
                            if (internetOk && !s.microCortePropio) {
                                inspeccionarEstadoYUrlReal(s, true);
                            } else if (!internetOk) {
                                s.tiempoEstadoMs = System.currentTimeMillis();
                            }
                        }
                    }
                } else if (lblReloginVal != null) {
                    lblReloginVal.setText(minutosRelogin + " min (--:--)");
                }
                handler.postDelayed(this, 450);
            }
        }, 450);
    }

    private void verificarTiemposDeSesionIndependientes(ArrayList<SesionBot> activas) {
        long ahora = System.currentTimeMillis();
        long totalSeg = minutosRelogin * 60L;
        long menorRestante = -1;

        for (SesionBot s : activas) {
            if (!s.estaCorriendo()) continue;
            if (s.tiempoInicioSesionMs > 0 && s.estadoActual == EstadoBot.VIGILANDO) {
                long transcurridoSeg = (ahora - s.tiempoInicioSesionMs) / 1000;
                long restante = Math.max(0, totalSeg - transcurridoSeg);
                if (menorRestante == -1 || restante < menorRestante) menorRestante = restante;
                if (transcurridoSeg >= totalSeg) {
                    logCuenta(s, "[SESION] Tiempo cumplido. Cerrando en 1 intento...");
                    s.intentoLogout = 0;
                    cambiarEstado(s, EstadoBot.CERRANDO_SESION);
                }
            }
        }

        if (menorRestante >= 0) {
            lblReloginVal.setText(String.format(Locale.getDefault(), "%d min (%02d:%02d)",
                    minutosRelogin, menorRestante / 60, menorRestante % 60));
        } else {
            lblReloginVal.setText(minutosRelogin + " min (--:--)");
        }
    }

    private void inspeccionarEstadoYUrlReal(final SesionBot sesion, final boolean ejecutarBot) {
        if (sesion == null || sesion.webView == null) return;
        final long ahora = System.currentTimeMillis();

        String jsInspector =
                "var ready = (document.readyState === 'complete' || document.readyState === 'interactive');" +
                "var bodyTxt = document.body ? document.body.innerText.toLowerCase() : '';" +
                "var cargandoTxt = (bodyTxt.indexOf('cargando, por favor espera') !== -1 || bodyTxt.indexOf('procesando') !== -1);" +
                "var modalLogout = (bodyTxt.indexOf('deseas cerrar tu sesión') !== -1 || bodyTxt.indexOf('deseas cerrar tu sesion') !== -1);" +
                "var metaTok = document.querySelector('meta[name=\"csrf-token\"]');" +
                "var inputTok = document.querySelector('input[name=\"_token\"]');" +
                "var csrfActual = metaTok ? metaTok.getAttribute('content') : (inputTok ? inputTok.value : '');" +
                (ejecutarBot ?
                "var btnX = document.querySelector(\"button.close, .btn-close, [aria-label='Close']\");" +
                "if (btnX && btnX.offsetParent !== null && !modalLogout) { btnX.click(); }" +
                "var btnOk = Array.from(document.querySelectorAll('button, a')).find(el => el.innerText && (el.innerText.trim() === 'OK' || el.innerText.trim() === 'Aceptar'));" +
                "if (btnOk && btnOk.offsetWidth > 0 && bodyTxt.indexOf('deseas realizar') === -1 && !modalLogout) { btnOk.click(); }"
                : "") +
                "var doc = document.querySelector('#documento');" +
                "var usr = document.querySelector('#username');" +
                "var pass = document.querySelector('#password');" +
                "var monto = document.querySelector('#monto');" +
                "var ord = document.querySelector('a.btn-tesoro-green') || Array.from(document.querySelectorAll('a, button')).find(el => el.innerText && el.innerText.trim().toLowerCase() === 'ordinaria');" +
                "var btnLogout = document.querySelector(\"a[href='javascript:Logout()'], header ul li a\");" +
                "var menuInt = document.querySelector(\"a.sidebar-link[href='/int']\");" +
                "var opsDiv = Array.from(document.querySelectorAll('a')).find(el => el.textContent.includes('Operaciones Divisas'));" +
                "var visDoc = !!(doc && usr && doc.offsetWidth > 0 && usr.offsetWidth > 0 && !cargandoTxt);" +
                "var visPass = !!(pass && pass.offsetWidth > 0 && !cargandoTxt);" +
                "var visMonto = !!(monto && monto.offsetWidth > 0 && !cargandoTxt);" +
                "var visOrd = !!(ord && ord.offsetWidth > 0 && !cargandoTxt);" +
                "var tablaIntLista = !!(ready && !cargandoTxt && (bodyTxt.indexOf('operaciones de intervención') !== -1 || visOrd || visMonto));" +
                "var inicioListo = !!(ready && !cargandoTxt && (menuInt || opsDiv || btnLogout) && (bodyTxt.indexOf('posición global') !== -1 || bodyTxt.indexOf('productos activos') !== -1 || bodyTxt.indexOf('operaciones') !== -1 || bodyTxt.indexOf('últ. conexión') !== -1 || bodyTxt.indexOf('ult. conexión') !== -1));" +
                "var realUrl = window.location.origin + window.location.pathname;" +
                "if (tablaIntLista) { realUrl = 'https://tesoroenlinea.bt.com.ve/int'; }" +
                "else if (inicioListo && (window.location.pathname.indexOf('/lg') !== -1 || window.location.pathname === '/')) { realUrl = 'https://tesoroenlinea.bt.com.ve/ini'; }" +
                "else if (visPass) { realUrl = 'https://tesoroenlinea.bt.com.ve/lg/cl'; }" +
                "else if (visDoc) { realUrl = 'https://tesoroenlinea.bt.com.ve/lg'; }" +
                "var inconv = (bodyTxt.indexOf('presentando inconvenientes') !== -1 || bodyTxt.indexOf('no podemos procesar su solicitud') !== -1);" +
                "var exito = bodyTxt.indexOf('registrada exitosamente') !== -1;" +
                "var sinCupo = bodyTxt.indexOf('no hay asignación disponible') !== -1;" +
                "var sesionActivaErr = (bodyTxt.indexOf('sesión activa') !== -1 || bodyTxt.indexOf('sesion activa') !== -1 || bodyTxt.indexOf('posee una sesión') !== -1);" +
                "return JSON.stringify({url:realUrl,ready:ready,cargando:cargandoTxt,doc:visDoc,pass:visPass,inicio:inicioListo,tablaInt:tablaIntLista,monto:visMonto,ord:visOrd,logoutOk:!!window.__vbt_logout_ok,csrf:csrfActual||'',inconv:inconv,exito:exito,sinCupo:sinCupo,sesionActivaErr:sesionActivaErr});";

        evaluarJS(sesion, jsInspector, raw -> {
            if (raw == null || raw.equals("null")) return;
            try {
                String clean = raw;
                if (clean.startsWith("\"") && clean.endsWith("\"")) {
                    clean = clean.substring(1, clean.length() - 1)
                            .replace("\\\"", "\"")
                            .replace("\\/", "/");
                }
                JSONObject st = new JSONObject(clean);
                String liveUrl = st.optString("url", "");
                if (!liveUrl.isEmpty()) actualizarUrlDeSesion(sesion, liveUrl);
                String csrfDet = st.optString("csrf", "");
                if (!csrfDet.isEmpty()) sesion.csrfTokenGuardado = csrfDet;

                if (!ejecutarBot || !sesion.estaCorriendo()) return;

                boolean visDoc = st.optBoolean("doc");
                boolean visPass = st.optBoolean("pass");
                boolean visInicio = st.optBoolean("inicio");
                boolean visTablaInt = st.optBoolean("tablaInt");
                boolean visMonto = st.optBoolean("monto");
                boolean visOrd = st.optBoolean("ord");
                boolean critico = (visDoc || visPass || visMonto || visOrd || visInicio || visTablaInt);
                boolean navOk = (!sesion.cargandoWeb && sesion.progresoWeb >= 100) || critico;
                boolean ready = st.optBoolean("ready") && navOk;
                boolean cargando = st.optBoolean("cargando");

                procesarEstadoConDatos(
                        sesion, ahora, ready && !cargando,
                        visDoc, visPass, visInicio, visTablaInt, visMonto, visOrd,
                        st.optBoolean("logoutOk"), st.optBoolean("inconv"),
                        st.optBoolean("exito"), st.optBoolean("sinCupo"),
                        st.optBoolean("sesionActivaErr")
                );
            } catch (Exception ignored) {}
        });
    }

    private void procesarEstadoConDatos(
            SesionBot s, long ahora, boolean paginaCompleta, boolean visDoc, boolean visPass,
            boolean visInicioCompleto, boolean visTablaInt, boolean visMonto,
            boolean visOrd, boolean logoutOk, boolean hayInconv, boolean hayExito,
            boolean haySinCupo, boolean haySesionActivaErr
    ) {
        if (!s.estaCorriendo()) return;

        String cedSafe = s.cedula.replace("\\", "\\\\").replace("'", "\\'");
        String usrSafe = s.usuario.replace("\\", "\\\\").replace("'", "\\'");
        String clvSafe = s.contrasena.replace("\\", "\\\\").replace("'", "\\'");

        switch (s.estadoActual) {
            case CARGANDO_LOGIN:
                if (paginaCompleta && visMonto) {
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_FORM);
                    return;
                }
                if (paginaCompleta && visInicioCompleto) {
                    s.tiempoInicioSesionMs = ahora;
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_INICIO);
                    return;
                }
                if (paginaCompleta && visPass) {
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_PASS);
                    return;
                }
                if (paginaCompleta && visDoc) {
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_LOGIN);
                    return;
                }
                if (ahora - s.tiempoEstadoMs > 20000) {
                    s.tiempoEstadoMs = ahora;
                    s.webView.stopLoading();
                    s.webView.loadUrl(URL_LOGIN);
                }
                break;

            case ESPERANDO_ESTABILIZAR_LOGIN:
                if (!visDoc) { cambiarEstado(s, EstadoBot.CARGANDO_LOGIN); return; }
                if (ahora - s.tiempoEstadoMs >= 800) cambiarEstado(s, EstadoBot.ENVIANDO_FASE1);
                break;

            case ENVIANDO_FASE1:
                if (!s.accionEnCurso) {
                    s.accionEnCurso = true;
                    ocultarTecladoSuave();
                    logCuenta(s, "[FASE 1] Escribiendo Cedula y Usuario...");
                    String jsFase1 =
                            "if(document.activeElement && document.activeElement.blur){document.activeElement.blur();}" +
                            "var sel = document.querySelector('#tipodocben');" +
                            "if(sel) { for(var i=0; i<sel.options.length; i++) { if(sel.options[i].text.trim().toUpperCase() === '" + s.tipoDoc + "') { sel.selectedIndex = i; break; } } sel.dispatchEvent(new Event('change', {bubbles:true})); }" +
                            "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                            "var d = document.querySelector('#documento'); var u = document.querySelector('#username');" +
                            "if(d && u) {" +
                            "  setter.call(d, ''); setter.call(u, '');" +
                            "  function typeStr(el, str, i, cb) {" +
                            "    if(i < str.length) {" +
                            "      setter.call(el, str.substring(0, i + 1)); el.dispatchEvent(new Event('input', {bubbles:true}));" +
                            "      setTimeout(function(){ typeStr(el, str, i+1, cb); }, 30);" +
                            "    } else { el.dispatchEvent(new Event('change', {bubbles:true})); if(cb) cb(); }" +
                            "  }" +
                            "  typeStr(d, '" + cedSafe + "', 0, function() {" +
                            "    setTimeout(function() {" +
                            "      typeStr(u, '" + usrSafe + "', 0, function() {" +
                            "        setTimeout(function() { var btn = document.querySelector(\"button[type='submit'], .btn-primary\"); if(btn) btn.click(); }, 250);" +
                            "      });" +
                            "    }, 180);" +
                            "  });" +
                            "}";
                    evaluarJS(s, jsFase1, null);
                    cambiarEstado(s, EstadoBot.ESPERANDO_CARGA_PASS);
                }
                break;

            case ESPERANDO_CARGA_PASS:
                if (paginaCompleta && visPass) { cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_PASS); return; }
                if (ahora - s.tiempoEstadoMs > 15000 && paginaCompleta && visDoc) {
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_LOGIN);
                }
                break;

            case ESPERANDO_ESTABILIZAR_PASS:
                if (!visPass) { cambiarEstado(s, EstadoBot.ESPERANDO_CARGA_PASS); return; }
                if (ahora - s.tiempoEstadoMs >= 800) cambiarEstado(s, EstadoBot.ENVIANDO_FASE2);
                break;

            case ENVIANDO_FASE2:
                if (!s.accionEnCurso) {
                    s.accionEnCurso = true;
                    ocultarTecladoSuave();
                    logCuenta(s, "[FASE 2] Escribiendo Contrasena...");
                    String jsFase2 =
                            "if(document.activeElement && document.activeElement.blur){document.activeElement.blur();}" +
                            "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                            "var p = document.querySelector('#password');" +
                            "if(p) {" +
                            "  setter.call(p, '');" +
                            "  function typeStr(el, str, i, cb) {" +
                            "    if(i < str.length) {" +
                            "      setter.call(el, str.substring(0, i + 1)); el.dispatchEvent(new Event('input', {bubbles:true}));" +
                            "      setTimeout(function(){ typeStr(el, str, i+1, cb); }, 30);" +
                            "    } else { el.dispatchEvent(new Event('change', {bubbles:true})); if(cb) cb(); }" +
                            "  }" +
                            "  typeStr(p, '" + clvSafe + "', 0, function() {" +
                            "    setTimeout(function() { var btn = document.querySelector(\"button[type='submit'], .btn-primary\"); if(btn) btn.click(); }, 250);" +
                            "  });" +
                            "}";
                    evaluarJS(s, jsFase2, null);
                    cambiarEstado(s, EstadoBot.ESPERANDO_CARGA_INICIO);
                }
                break;

            case ESPERANDO_CARGA_INICIO:
                if (paginaCompleta && visInicioCompleto) {
                    s.tiempoInicioSesionMs = ahora;
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_INICIO);
                    return;
                }
                if (haySesionActivaErr) {
                    logCuenta(s, "[ALERTA] Sesion activa detectada. Reintentando...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_LOGIN);
                    return;
                }
                if (ahora - s.tiempoEstadoMs > 10000 && paginaCompleta && visDoc) {
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_LOGIN);
                }
                break;

            case ESPERANDO_ESTABILIZAR_INICIO:
                if (ahora - s.tiempoEstadoMs >= 800) cambiarEstado(s, EstadoBot.NAVEGANDO_MENU);
                break;

            case NAVEGANDO_MENU:
                if (paginaCompleta && visTablaInt) {
                    logCuenta(s, "[OK] Intervencion cargada. Vigilando...");
                    cambiarEstado(s, EstadoBot.VIGILANDO);
                    return;
                }
                if (!s.accionEnCurso) {
                    s.accionEnCurso = true;
                    irAIntervencionJS(s);
                } else if (ahora - s.tiempoEstadoMs > 7000 && paginaCompleta) {
                    s.tiempoEstadoMs = ahora;
                    irAIntervencionJS(s);
                }
                break;

            case VIGILANDO:
                if (paginaCompleta && visDoc) { cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_LOGIN); return; }
                if (paginaCompleta && visMonto) { cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_FORM); return; }
                if (paginaCompleta && visOrd) {
                    logCuenta(s, "[ALERTA] BOTON ORDINARIA DETECTADO");
                    if (!yaAvisoApertura) { yaAvisoApertura = true; sonarAlertaOrdinaria(); }
                    clicarOrdinariaJS(s);
                    cambiarEstado(s, EstadoBot.ESPERANDO_FORM_INTENTO1);
                    return;
                }
                if (paginaCompleta && (ahora - s.tiempoEstadoMs >= intervaloRefresco * 1000L)) {
                    s.tiempoEstadoMs = ahora;
                    s.vueltaActual++;
                    logCuenta(s, "[Vuelta " + s.vueltaActual + "] Refrescando...");
                    irAIntervencionJS(s);
                }
                break;

            case ESPERANDO_FORM_INTENTO1:
                if (paginaCompleta && visMonto && !hayInconv) {
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_FORM);
                    return;
                }
                if (hayInconv || (paginaCompleta && ahora - s.tiempoEstadoMs > 4500)) {
                    irAIntervencionJS(s);
                    cambiarEstado(s, EstadoBot.LIMPIANDO_PANTALLA);
                }
                break;

            case LIMPIANDO_PANTALLA:
                if (paginaCompleta && visTablaInt && (ahora - s.tiempoEstadoMs >= 2000)) {
                    clicarOrdinariaJS(s);
                    cambiarEstado(s, EstadoBot.ESPERANDO_FORM_INTENTO2);
                } else if (ahora - s.tiempoEstadoMs > 9000) {
                    clicarOrdinariaJS(s);
                    cambiarEstado(s, EstadoBot.ESPERANDO_FORM_INTENTO2);
                }
                break;

            case ESPERANDO_FORM_INTENTO2:
                if (paginaCompleta && visMonto && !hayInconv) {
                    sonarAlertaOrdinaria();
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_FORM);
                    return;
                }
                if (hayInconv || (paginaCompleta && ahora - s.tiempoEstadoMs > 5000)) {
                    s.intentoLogout = 0;
                    cambiarEstado(s, EstadoBot.CERRANDO_SESION);
                }
                break;

            case ESPERANDO_ESTABILIZAR_FORM:
                if (ahora - s.tiempoEstadoMs >= 800) cambiarEstado(s, EstadoBot.LLENANDO_COMPRA);
                break;

            case LLENANDO_COMPRA:
                if (!s.accionEnCurso) {
                    s.accionEnCurso = true;
                    ocultarTecladoSuave();
                    String montoEntero = String.valueOf(s.montoCompra);
                    String montoFormateado = obtenerMontoCuentaFormateado(s);
                    StringBuilder pasosJs = new StringBuilder("[");
                    for (int k = 1; k <= montoEntero.length(); k++) {
                        pasosJs.append("'").append(montoEntero.substring(0, k)).append("', ");
                    }
                    pasosJs.append("'").append(montoFormateado).append("']");

                    logCuenta(s, "[COMPRA] Enviando orden de " + montoFormateado + " $...");
                    String jsCompra =
                            "if(document.activeElement && document.activeElement.blur){document.activeElement.blur();}" +
                            "var d = document.querySelector('#desde'); if(d && d.options.length > 1) { d.selectedIndex = 1; d.dispatchEvent(new Event('change', {bubbles:true})); }" +
                            "var h = document.querySelector('#hasta'); if(h && h.options.length > 1) { h.selectedIndex = 1; h.dispatchEvent(new Event('change', {bubbles:true})); }" +
                            "var o = document.querySelector('#origen'); if(o) { for(var i=0;i<o.options.length;i++){ if(o.options[i].text.includes('" + ORIGEN_FONDOS + "')){ o.selectedIndex=i; break; } } o.dispatchEvent(new Event('change', {bubbles:true})); }" +
                            "var dst = document.querySelector('#destino'); if(dst) { for(var j=0;j<dst.options.length;j++){ if(dst.options[j].text.includes('" + DESTINO_FONDOS + "')){ dst.selectedIndex=j; break; } } dst.dispatchEvent(new Event('change', {bubbles:true})); }" +
                            "var m = document.querySelector('#monto');" +
                            "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                            "if(m) {" +
                            "  var pasos = " + pasosJs.toString() + ";" +
                            "  function escribirPaso(idx) {" +
                            "    if(idx < pasos.length) {" +
                            "      setter.call(m, pasos[idx]);" +
                            "      m.dispatchEvent(new Event('input', {bubbles:true}));" +
                            "      m.dispatchEvent(new KeyboardEvent('keyup', {bubbles:true}));" +
                            "      setTimeout(function(){ escribirPaso(idx + 1); }, 65);" +
                            "    } else {" +
                            "      if(m.value.indexOf('" + montoEntero + "') === -1) {" +
                            "        setter.call(m, '" + montoFormateado + "');" +
                            "        m.dispatchEvent(new Event('input', {bubbles:true}));" +
                            "      }" +
                            "      m.dispatchEvent(new Event('change', {bubbles:true}));" +
                            "      m.dispatchEvent(new Event('blur', {bubbles:true}));" +
                            "      setTimeout(function(){" +
                            "        var col = document.querySelector(\"a[href='javascript:mod.save()']\") || Array.from(document.querySelectorAll('a, button')).find(el => el.innerText && el.innerText.toLowerCase().includes('colocar orden'));" +
                            "        if(col) col.click();" +
                            "        setTimeout(function(){" +
                            "          var btnSi = document.querySelector('.swal2-confirm') || Array.from(document.querySelectorAll('button, a')).find(el => el.innerText && (el.innerText.trim().toLowerCase() === 'si' || el.innerText.trim().toLowerCase() === 'sí'));" +
                            "          if(btnSi) btnSi.click();" +
                            "        }, 800);" +
                            "      }, 500);" +
                            "    }" +
                            "  }" +
                            "  setTimeout(function(){ escribirPaso(0); }, 200);" +
                            "}";
                    evaluarJS(s, jsCompra, null);
                    cambiarEstado(s, EstadoBot.COMPRANDO);
                }
                break;

            case COMPRANDO:
                if (hayExito) {
                    logCuenta(s, "[EXITO] ORDEN REGISTRADA (" + s.montoCompra + "$)");
                    sonarAlertaCompraExitosa();
                    s.compraCompletada = true;
                    s.corriendo = false;
                    cambiarEstado(s, EstadoBot.DETENIDO);
                    verificarSiTodasCompraron();
                    return;
                }
                if (haySinCupo) { cambiarEstado(s, EstadoBot.VIGILANDO); return; }
                if (hayInconv) { cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_FORM); return; }
                if (ahora - s.tiempoEstadoMs > 10000) {
                    sonarAlertaCompraExitosa();
                    cambiarEstado(s, EstadoBot.VIGILANDO);
                }
                break;

            case CERRANDO_SESION:
                if (logoutOk || (paginaCompleta && (visDoc || visPass))) {
                    evaluarJS(s, "window.__vbt_logout_ok = false;", null);
                    if (!visDoc) s.webView.loadUrl(URL_LOGIN);
                    cambiarEstado(s, EstadoBot.CARGANDO_LOGIN);
                    return;
                }
                if (!s.accionEnCurso) {
                    s.accionEnCurso = true;
                    s.intentoLogout = 1;
                    s.tiempoEstadoMs = ahora;
                    ejecutarScriptLogoutDirecto(s);
                } else if (ahora - s.tiempoEstadoMs > 2400) {
                    s.tiempoEstadoMs = ahora;
                    s.webView.loadUrl(URL_LOGIN);
                    cambiarEstado(s, EstadoBot.CARGANDO_LOGIN);
                }
                break;

            case REINICIANDO_RED:
                if (!s.microCortePropio && (ahora - s.tiempoEstadoMs >= 1400)) {
                    cambiarEstado(s, EstadoBot.CERRANDO_SESION);
                }
                break;
        }
    }

    private void verificarSiTodasCompraron() {
        for (SesionBot s : obtenerSesionesActivas()) {
            if (!s.compraCompletada) return;
        }
        log("[EXITO] TODAS LAS CUENTAS COMPRARON CON EXITO");
        actualizarEstilosIndicadoresNeon();
        actualizarBotonesMandoSegunSeleccion();
    }

    private void ejecutarScriptLogoutDirecto(SesionBot s) {
        String csrfRespaldo = (s.csrfTokenGuardado != null) ? s.csrfTokenGuardado.replace("'", "") : "";
        String jsLogout1Intento =
                "window.__vbt_logout_ok = false;" +
                "(function(){" +
                "  try { if (window.rajax) rajax.abort(); } catch(e){}" +
                "  var meta = document.querySelector('meta[name=\"csrf-token\"]');" +
                "  var inTok = document.querySelector('input[name=\"_token\"]');" +
                "  var tok = (meta && meta.getAttribute('content')) ? meta.getAttribute('content') : ((inTok && inTok.value) ? inTok.value : '" + csrfRespaldo + "');" +
                "  if (window.jQuery && typeof $.post === 'function') {" +
                "    $.post('https://tesoroenlinea.bt.com.ve/logout', {'_token': tok}).always(function(){" +
                "      window.__vbt_logout_ok = true; window.location.replace('https://tesoroenlinea.bt.com.ve/lg');" +
                "    });" +
                "  } else {" +
                "    fetch('https://tesoroenlinea.bt.com.ve/logout', {method:'POST', headers:{'X-Requested-With':'XMLHttpRequest','Content-Type':'application/x-www-form-urlencoded','X-CSRF-TOKEN':tok}, body:'_token='+encodeURIComponent(tok), credentials:'same-origin'}).finally(function(){" +
                "      window.__vbt_logout_ok = true; window.location.replace('https://tesoroenlinea.bt.com.ve/lg');" +
                "    });" +
                "  }" +
                "  setTimeout(function(){ window.__vbt_logout_ok = true; window.location.replace('https://tesoroenlinea.bt.com.ve/lg'); }, 1100);" +
                "})();";
        evaluarJS(s, jsLogout1Intento, null);
    }

    private void clicarOrdinariaJS(SesionBot s) {
        String jsOrd =
                "var b = document.querySelector('a.btn-tesoro-green') || Array.from(document.querySelectorAll('a, button')).find(el => el.innerText && el.innerText.trim().toLowerCase() === 'ordinaria');" +
                "if(b) b.click();";
        evaluarJS(s, jsOrd, null);
    }

    private void irAIntervencionJS(SesionBot s) {
        String jsMenu =
                "var sub = document.querySelector(\"a.sidebar-link[href='/int']\");" +
                "if (sub) {" +
                "  sub.click();" +
                "} else {" +
                "  var ops = Array.from(document.querySelectorAll('a')).find(el => el.textContent.includes('Operaciones Divisas'));" +
                "  if (ops) {" +
                "    var h = ops.getAttribute('href');" +
                "    if (h === '#' || h === '#/') { ops.removeAttribute('href'); }" +
                "    ops.click();" +
                "  }" +
                "  setTimeout(function(){" +
                "    var sub2 = document.querySelector(\"a.sidebar-link[href='/int']\");" +
                "    if (sub2) { sub2.click(); }" +
                "  }, 600);" +
                "}";
        evaluarJS(s, jsMenu, null);
    }
}
