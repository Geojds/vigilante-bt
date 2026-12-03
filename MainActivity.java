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
import android.graphics.LinearGradient;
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
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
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
import android.widget.HorizontalScrollView;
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
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final String URL_LOGIN = "https://tesoroenlinea.bt.com.ve/lg";
    private static final String URL_GIF_LOADER = "https://tesoroenlinea.bt.com.ve/img/loader.gif?1792770684";
    private static final int MONTO_MINIMO = 10;
    private static final int MONTO_MAXIMO = 500;
    private static final int MONTO_PASO = 10;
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

    // Contenedores raíz y navegación por pestañas con swipe
    private FrameLayout frameRoot;
    private LinearLayout mainVertical;
    private FrameLayout contenedorPaginasSwipe;
    private LinearLayout vistaPrincipalCuentas;
    private ScrollView vistaHistorialScroll;
    private ScrollView vistaAjustesScroll;
    private ScrollView vistaPerfilScroll;

    // Header principal
    private TextView lblTituloApp;
    private TextView badgeEstado;

    // Panel principal (Cuentas)
    private LinearLayout panelControlContainer;
    private LinearLayout cardTiempos;
    private TextView lblTRef, lblTRel, lblRefrescoVal, lblReloginVal;
    private Button btnCuenta, btnOjoPrivacidad, btnIniciar, btnDetener;

    // Navegador Multi-Cuenta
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

    // Pestaña Historial
    private LinearLayout vistaHistorialContainer;
    private LinearLayout barraFiltrosHistorial;
    private ScrollView scrollHistorialConsola;
    private TextView txtHistorialConsola;
    private LinearLayout contenedorComprasExitosas;
    private TextView lblHistBig, lblHistSub, lblTituloComprasExitosas, lblSubComprasExitosas;
    private Button btnLimpiarHist;

    // Pestaña Ajustes
    private TextView lblAjustesBig, lblAjustesSub;
    private LinearLayout cardTemaAjustes, cardAlertasAjustes;
    private TextView lblSubTema, lblDescTema, lblSubAlertas, lblDescAlertas;
    private LinearLayout cardPrevOscuro, cardPrevZafiro, cardPrevClaro;
    private ImageView imgPrevOscuro, imgPrevZafiro, imgPrevClaro;
    private TextView txtPrevOscuro, txtPrevZafiro, txtPrevClaro;
    private LinearLayout panelBarraGlass;
    private TextView lblItemBarraGlass, lblDescItemBarraGlass;
    private Button btnToggleBarraGlass;

    private LinearLayout panelItemTurbo, panelItemOrd, panelItemCompra, panelItemVib;
    private TextView lblItemTurbo, lblDescItemTurbo;
    private TextView lblItemOrd, lblDescItemOrd;
    private TextView lblItemCompra, lblDescItemCompra;
    private TextView lblItemVib, lblDescItemVib, lblNivelVibValor;
    private Button btnToggleTurbo, btnToggleOrd, btnToggleCompra;
    private SeekBar seekBarVibracion;

    // Pestaña Perfil
    private LinearLayout cardPerfilPrincipal, boxPerfilDevice, boxPerfilCuentas, boxPerfilClave;
    private ImageView imgAvatarPerfil;
    private TextView lblNombrePerfil, lblValorDevicePerfil, lblValorCuentasPerfil, lblValorClavePerfil;
    private TextView btnMantenerMostrarClave, lblPieLicenciaPerfil;
    private Button btnCerrarSesionPerfil;

    // Overlay de Login de Licencia
    private LinearLayout loginClienteOverlay;
    private EditText edtUserLicGlobal, edtPassLicGlobal;
    private Button btnOjoLicGlobal;
    private CheckBox chkRecordarGlobal;
    private TextView lblEstadoValidacionLic;

    // Barra flotante inferior
    private FrameLayout contenedorBarraFlotante;
    private ImageView imgFondoBlurGlass;
    private View indicadorDeslizanteBarra;
    private LinearLayout barraFlotante;
    private LinearLayout navBtnCuentas, navBtnHistorial, navBtnAjustes, navBtnPerfil;
    private ImageView navIconCuentas, navIconHistorial, navIconAjustes, navIconPerfil;
    private TextView navTxtCuentas, navTxtHistorial, navTxtAjustes, navTxtPerfil;
    private boolean barraOcultaActualmente = false;
    private long ultimoCambioTiempoScrollMs = 0L;
    private float velocidadScrollSuavizada = 0f;
    private long ultimoRenderGlassMs = 0L;

    // Gesto de swipe lateral entre pestañas
    private VelocityTracker velocityTrackerSwipe;
    private float touchStartX = 0f, touchStartY = 0f;
    private boolean deslizandoPestanaHorizontal = false;
    private boolean gestoDescartado = false;
    private int pestanaVecinaSwipe = -1;

    private int pestanaInferiorActual = 0;
    private int filtroHistorialSlot = -1;

    // Ajustes guardados
    private int temaActual = 0;
    private boolean barraGlassActiva = false;
    private boolean modoTurboSinImagenes = false; // Desactivado por defecto al instalar
    private boolean alertaOrdinariaActiva = true; // Activada por defecto
    private boolean alertaCompraActiva = true;    // Activada por defecto
    private int intensidadVibracion = 85;         // Activada por defecto

    private boolean usuarioOculto = false;

    // -1 = Vista Mosaico (Todas), 0..3 = Pestaña individual enfocada
    private int slotEnfocado = -1;
    // Índice del panel cuya URL se muestra cuando está en modo Todas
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

    private final ArrayList<EntradaLog> historialGlobalLogs = new ArrayList<>();
    private final ArrayList<RegistroCompraExitosa> listaComprasExitosas = new ArrayList<>();

    private static class EntradaLog {
        final int slotIndex;
        final String usuario;
        final String hora;
        final String mensaje;

        EntradaLog(int slotIndex, String usuario, String hora, String mensaje) {
            this.slotIndex = slotIndex;
            this.usuario = usuario;
            this.hora = hora;
            this.mensaje = mensaje;
        }
    }

    private static class RegistroCompraExitosa {
        final String usuario;
        final String cedula;
        final String fechaHora;
        final String montoUsd;
        final String tasaBcv;
        final String codigoOperacion;

        RegistroCompraExitosa(String usuario, String cedula, String fechaHora, String montoUsd, String tasaBcv, String codigoOperacion) {
            this.usuario = usuario;
            this.cedula = cedula;
            this.fechaHora = fechaHora;
            this.montoUsd = montoUsd;
            this.tasaBcv = tasaBcv;
            this.codigoOperacion = codigoOperacion;
        }
    }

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
        int montoCompra = 500;

        String csrfTokenGuardado = "";
        String ultimaTasaLeida = "--";
        String ultimoCodigoOpLeido = "--";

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
        prefs = getSharedPreferences("VigilanteBTPrefs", Context.MODE_PRIVATE);

        temaActual = prefs.getInt("tema_app_v2", 0);
        barraGlassActiva = prefs.getBoolean("barra_glass_iphone_on", false);
        modoTurboSinImagenes = prefs.getBoolean("modo_turbo_v3_off_default", false);
        alertaOrdinariaActiva = prefs.getBoolean("alerta_ord", true);
        alertaCompraActiva = prefs.getBoolean("alerta_compra", true);
        intensidadVibracion = prefs.getInt("intensidad_vibracion_v1", 85);
        nivelZoom = prefs.getInt("zoom_web", 70);

        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            sesiones[i] = new SesionBot(i);
        }

        construirInterfazCompleta();
        inicializarLosCuatroNavegadores();
        registrarMonitorPasivoRed();
        cargarCuentasActivasGuardadas();
        cargarComprasExitosasGuardadas();
        aplicarTemaVisual();
        iniciarCicloReloj();
    }

    @Override
    protected void onDestroy() {
        try {
            ConnectivityManager cmNet = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cmNet != null && networkCallback != null) {
                cmNet.unregisterNetworkCallback(networkCallback);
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

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getActionMasked() == MotionEvent.ACTION_DOWN
                && pestanaInferiorActual == 0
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
        String bgCard = colFondoTarjeta();
        String borderNormal = colBordeTarjeta();
        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            SesionBot s = sesiones[i];
            if (s == null || s.tarjetaCompleta == null) continue;
            boolean sel = (slotSeleccionadoBorde == i && s.activa);
            if (sel) {
                GradientDrawable gdSel = new GradientDrawable();
                gdSel.setColor(Color.parseColor(bgCard));
                gdSel.setCornerRadius(dp(6));
                gdSel.setStroke(dp(2.5f), Color.parseColor(COLOR_BORDE_SELECCION_NEON));
                s.tarjetaCompleta.setBackground(gdSel);
            } else {
                s.tarjetaCompleta.setBackground(fondoRedondeadoConBorde(bgCard, borderNormal, 6, 1));
            }
        }
    }

    // =========================================================================================
    // SISTEMA DE LICENCIAS Y ACCESO (VERIFICACIÓN EN NUBE / LOCAL)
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
            if (contenedorBarraFlotante != null) {
                contenedorBarraFlotante.setVisibility(View.GONE);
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

    private void guardarDatosExitoLoginLicencia(String usr, String clv, boolean recordar, String deviceId, String fechaCreacionLic) {
        String ahoraStr = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault()).format(new Date());
        String fechaCreadaPrev = prefs.getString("fecha_creacion_lic_v3", "");
        String fechaCreadaFinal = (fechaCreacionLic != null && !fechaCreacionLic.isEmpty())
                ? fechaCreacionLic
                : (!fechaCreadaPrev.isEmpty() ? fechaCreadaPrev : ahoraStr);

        prefs.edit()
                .putBoolean("sesion_cliente_recordada_v3", recordar)
                .putString("usr_licencia_activa_v3", usr)
                .putString("clv_licencia_activa_v3", clv)
                .putString("device_id_vinculado_v3", deviceId)
                .putString("fecha_creacion_lic_v3", fechaCreadaFinal)
                .putString("ultima_conexion_lic_v3", ahoraStr)
                .apply();

        refrescarDatosVistaPerfil();
    }

    private void validarCredencialesEnNubeOLocal(final String usrInput, final String clvInput, final boolean recordarChecked, final boolean esChequeoSilencioso) {
        final String miDeviceId = obtenerDeviceIdUnico();

        if (clvInput.equals(CLAVE_MAESTRA_VENDEDOR)) {
            guardarDatosExitoLoginLicencia(usrInput, clvInput, recordarChecked, miDeviceId, "");
            if (loginClienteOverlay != null) loginClienteOverlay.setVisibility(View.GONE);
            if (contenedorBarraFlotante != null) contenedorBarraFlotante.setVisibility(View.VISIBLE);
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

        new Thread(() -> {
            String tokenGh = decodificarTokenGitHub();
            boolean verificadoEnNube = false;

            if (!tokenGh.isEmpty() || !GH_REPO_OWNER.isEmpty()) {
                try {
                    String apiUrl = "https://api.github.com/repos/" + GH_REPO_OWNER + "/" + GH_REPO_NAME + "/contents/licencias.json";
                    HttpURLConnection conn = (HttpURLConnection) new URL(apiUrl).openConnection(Proxy.NO_PROXY);
                    conn.setUseCaches(false);
                    conn.setConnectTimeout(7000);
                    conn.setReadTimeout(7000);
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

                        boolean estaActivo = usuarioEncontrado.optBoolean("activo", true);
                        if (!estaActivo) {
                            mostrarAlertaCuentaDesactivada("Esta cuenta ha sido desactivada. Tu sesión ya no es válida.");
                            return;
                        }

                        String claveReal = usuarioEncontrado.optString("clave", "");
                        if (!claveReal.equals(clvInput)) {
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

                        final String fechaCreacionNube = usuarioEncontrado.optString("fecha", "");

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
                                putConn.setConnectTimeout(7000);
                                putConn.setReadTimeout(7000);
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
                                guardarDatosExitoLoginLicencia(usrInput, clvInput, recordarChecked, miDeviceId, fechaCreacionNube);
                            } else if (!fechaCreacionNube.isEmpty()) {
                                prefs.edit().putString("fecha_creacion_lic_v3", fechaCreacionNube).apply();
                                refrescarDatosVistaPerfil();
                            }
                            if (loginClienteOverlay != null) loginClienteOverlay.setVisibility(View.GONE);
                            if (contenedorBarraFlotante != null) contenedorBarraFlotante.setVisibility(View.VISIBLE);
                            handler.postDelayed(this::actualizarEfectoBlurBarraGlass, 100);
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

                    guardarDatosExitoLoginLicencia(usrInput, clvInput, recordarChecked, miDeviceId, "");
                    if (loginClienteOverlay != null) loginClienteOverlay.setVisibility(View.GONE);
                    if (contenedorBarraFlotante != null) contenedorBarraFlotante.setVisibility(View.VISIBLE);
                    handler.postDelayed(this::actualizarEfectoBlurBarraGlass, 100);
                });
            }
        }).start();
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
        if (yaRecordado && !usrGuardado.isEmpty()) {
            edtUserLicGlobal.setText(usrGuardado);
        }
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
        if (yaRecordado && !clvGuardada.isEmpty()) {
            edtPassLicGlobal.setText(clvGuardada);
        }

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

    private void cerrarSesionDeLicenciaActual() {
        detenerTodasLasCuentasSilencioso();
        boolean recordar = prefs.getBoolean("sesion_cliente_recordada_v3", true);
        String uGuardado = prefs.getString("usr_licencia_activa_v3", "");
        String cGuardada = prefs.getString("clv_licencia_activa_v3", "");

        if (edtUserLicGlobal != null) {
            edtUserLicGlobal.setText(recordar ? uGuardado : "");
        }
        if (edtPassLicGlobal != null) {
            edtPassLicGlobal.setText(recordar ? cGuardada : "");
            edtPassLicGlobal.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            edtPassLicGlobal.setTransformationMethod(PasswordTransformationMethod.getInstance());
        }
        if (btnOjoLicGlobal != null) {
            btnOjoLicGlobal.setBackground(fondoRedondeado("#1E293B", 6));
            ponerIconoYTexto(btnOjoLicGlobal, crearIconoVectorial("EYE_OFF", "#F8FAFC", 14), "");
        }
        if (contenedorBarraFlotante != null) {
            contenedorBarraFlotante.setVisibility(View.GONE);
        }
        if (loginClienteOverlay != null) {
            loginClienteOverlay.setVisibility(View.VISIBLE);
        }
    }

    // =========================================================================================
    // MONTO DE COMPRA INDEPENDIENTE POR CUENTA
    // =========================================================================================
    private boolean esMontoValido(int valor) {
        return valor >= MONTO_MINIMO && valor <= MONTO_MAXIMO && (valor % MONTO_PASO == 0);
    }

    private String obtenerMontoCuentaFormateado(SesionBot s) {
        int m = (s != null && esMontoValido(s.montoCompra)) ? s.montoCompra : 500;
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
        logCuenta(s, "[MONTO] Monto de compra configurado en: " + obtenerMontoCuentaFormateado(s) + " $");
    }

    private void mostrarPopupMontoCuenta(final SesionBot s) {
        if (s == null || !s.activa) return;
        mostrarPopupMontoGenerico(s.usuario, s.nombreMostrado(), s.montoCompra, (valor) -> actualizarMontoCuenta(s, valor));
    }

    private interface MontoCallback {
        void onMontoGuardado(int nuevoMonto);
    }

    private void mostrarPopupMontoGenerico(final String usrClave, final String nombreMostrar, final int montoInicial, final MontoCallback callback) {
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
        edtMonto.setText(String.valueOf(esMontoValido(montoInicial) ? montoInicial : 500));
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
    // UTILIDADES VISUALES, TEMAS, BARRA GLASS, VIBRACIÓN Y ALERTAS DE AUDIO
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

    private GradientDrawable fondoCristalIphone(boolean esTemaClaro) {
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                esTemaClaro
                        ? new int[]{Color.parseColor("#CCFFFFFF"), Color.parseColor("#B0E2E8F0")}
                        : new int[]{Color.parseColor("#8820222A"), Color.parseColor("#9812141A")}
        );
        gd.setCornerRadius(dp(22));
        gd.setStroke(dp(1), Color.parseColor(esTemaClaro ? "#99CBD5E1" : "#33FFFFFF"));
        return gd;
    }

    private GradientDrawable fondoCapsulaActivaGlass(boolean esTemaClaro) {
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                esTemaClaro
                        ? new int[]{Color.parseColor("#CC0284C7"), Color.parseColor("#AA0369A1")}
                        : new int[]{Color.parseColor("#42FFFFFF"), Color.parseColor("#24FFFFFF")}
        );
        gd.setCornerRadius(dp(16));
        gd.setStroke(dp(1), Color.parseColor(esTemaClaro ? "#88FFFFFF" : "#48FFFFFF"));
        return gd;
    }

    private String colFondoApp() {
        if (temaActual == 1) return "#081226";
        if (temaActual == 2) return "#F1F5F9";
        return "#0F1115";
    }

    private String colFondoTarjeta() {
        if (temaActual == 1) return "#102142";
        if (temaActual == 2) return "#FFFFFF";
        return "#18181B";
    }

    private String colFondoSubPanel() {
        if (temaActual == 1) return "#162C56";
        if (temaActual == 2) return "#E2E8F0";
        return "#27272A";
    }

    private String colBordeTarjeta() {
        if (temaActual == 1) return "#2563EB";
        if (temaActual == 2) return "#CBD5E1";
        return "#2E3035";
    }

    private String colAcentoTema() {
        if (temaActual == 1) return "#4F46E5";
        if (temaActual == 2) return "#0284C7";
        return "#0284C7";
    }

    private String colTextoPrimario() {
        if (temaActual == 2) return "#0F172A";
        if (temaActual == 1) return "#F8FAFC";
        return "#F4F4F5";
    }

    private String colTextoSecundario() {
        if (temaActual == 2) return "#475569";
        if (temaActual == 1) return "#93C5FD";
        return "#A1A1AA";
    }

    private String colFondoConsola() {
        if (temaActual == 2) return "#F8FAFC";
        if (temaActual == 1) return "#060D1D";
        return "#1E2022";
    }

    private String colTextoConsola() {
        if (temaActual == 2) return "#0F172A";
        if (temaActual == 1) return "#7DD3FC";
        return "#4ADE80";
    }

    private Drawable crearDrawableBarraCarga(String bgHex, String fgHex) {
        ColorDrawable bgTrack = new ColorDrawable(Color.parseColor(bgHex));
        ClipDrawable fgProg = new ClipDrawable(new ColorDrawable(Color.parseColor(fgHex)), Gravity.START, ClipDrawable.HORIZONTAL);
        LayerDrawable progressLayer = new LayerDrawable(new Drawable[]{bgTrack, fgProg});
        progressLayer.setId(0, android.R.id.background);
        progressLayer.setId(1, android.R.id.progress);
        return progressLayer;
    }

    private String textoNivelVibracion(int nivel) {
        if (nivel <= 0) return "Apagado (0%)";
        if (nivel <= 30) return "Bajo (" + nivel + "%)";
        if (nivel <= 70) return "Medio (" + nivel + "%)";
        if (nivel < 100) return "Alto (" + nivel + "%)";
        return "Máximo (100%)";
    }

    private void vibrarDispositivo(boolean esCompraExitosa) {
        if (intensidadVibracion <= 0) return;
        runOnUiThread(() -> {
            int amp = Math.max(1, Math.min(255, (int) ((intensidadVibracion / 100f) * 255f)));
            long duracionBase = esCompraExitosa
                    ? (60L + (long) (intensidadVibracion * 2.2f))
                    : (25L + (long) (intensidadVibracion * 1.3f));

            try {
                if (frameRoot != null && intensidadVibracion >= 20) {
                    frameRoot.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS,
                            HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
                }
            } catch (Exception ignored) {}
            try {
                Vibrator vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                if (vib != null && vib.hasVibrator()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        if (esCompraExitosa) {
                            vib.vibrate(VibrationEffect.createWaveform(
                                    new long[]{0, duracionBase / 2, 55, duracionBase},
                                    new int[]{0, amp, 0, amp}, -1));
                        } else {
                            vib.vibrate(VibrationEffect.createOneShot(duracionBase, amp));
                        }
                    } else {
                        vib.vibrate(duracionBase);
                    }
                }
            } catch (Exception ignored) {}
        });
    }

    private void sonarAlertaOrdinaria() {
        vibrarDispositivo(false);
        if (!alertaOrdinariaActiva) return;
        new Thread(() -> {
            try {
                ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_ALARM, 100);
                for (int i = 0; i < 2; i++) {
                    tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 180);
                    Thread.sleep(240);
                }
                tg.release();
            } catch (Exception ignored) {}
        }).start();
    }

    private void sonarAlertaCompraExitosa() {
        vibrarDispositivo(true);
        if (!alertaCompraActiva) return;
        new Thread(() -> {
            try {
                int sampleRate = 44100;
                int durMs = 680;
                int numSamples = (sampleRate * durMs) / 1000;
                short[] buffer = new short[numSamples];

                java.util.Random rng = new java.util.Random(777);
                for (int i = 0; i < numSamples; i++) {
                    double t = (double) i / sampleRate;
                    double val = 0;

                    if (t < 0.085) {
                        double envCha = Math.exp(-t * 42.0);
                        double noise = (rng.nextDouble() * 2.0 - 1.0) * 0.45;
                        double lever = 0.40 * Math.sin(2.0 * Math.PI * 1480.0 * t)
                                + 0.35 * Math.sin(2.0 * Math.PI * 2960.0 * t);
                        val = (noise + lever) * envCha;
                    } else if (t >= 0.085 && t < 0.115) {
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
        }).start();
    }

    private Bitmap crearAvatarCircularPerfil() {
        int s = dp(92);
        Bitmap bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        float cx = s / 2f;
        float cy = s / 2f;
        float r = (s / 2f) - dp(3);

        RadialGradient bgGrad = new RadialGradient(
                cx, cy - dp(8), r,
                new int[]{Color.parseColor("#1E3A8A"), Color.parseColor("#0F172A")},
                null, Shader.TileMode.CLAMP
        );
        p.setStyle(Paint.Style.FILL);
        p.setShader(bgGrad);
        c.drawCircle(cx, cy, r, p);
        p.setShader(null);

        Path clipCircle = new Path();
        clipCircle.addCircle(cx, cy, r - dp(2), Path.Direction.CW);
        c.save();
        c.clipPath(clipCircle);

        p.setColor(Color.parseColor("#38BDF8"));
        c.drawCircle(cx, s * 0.36f, s * 0.16f, p);
        c.drawOval(new RectF(s * 0.20f, s * 0.58f, s * 0.80f, s * 1.06f), p);
        c.restore();

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(2));
        p.setColor(Color.parseColor("#38BDF8"));
        c.drawCircle(cx, cy, r, p);

        return bmp;
    }

    private Bitmap crearImagenPreviewTema(int tipoTema, boolean seleccionado) {
        int w = dp(92);
        int h = dp(86);
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        String bgHex = (tipoTema == 0) ? "#121318" : (tipoTema == 1 ? "#0A1936" : "#F1F5F9");
        String cardHex = (tipoTema == 0) ? "#1E2028" : (tipoTema == 1 ? "#152C5B" : "#FFFFFF");
        String bar1Hex = (tipoTema == 0) ? "#E4E4E7" : (tipoTema == 1 ? "#E2E8F0" : "#334155");
        String pillGreen = (tipoTema == 0) ? "#34D399" : (tipoTema == 1 ? "#38BDF8" : "#0284C7");
        String pillAccent = (tipoTema == 0) ? "#818CF8" : (tipoTema == 1 ? "#6366F1" : "#94A3B8");

        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.parseColor(bgHex));
        c.drawRoundRect(new RectF(0, 0, w, h), dp(12), dp(12), p);

        if (tipoTema == 1) {
            Paint pGlow = new Paint(Paint.ANTI_ALIAS_FLAG);
            RadialGradient rg = new RadialGradient(w * 0.75f, h * 0.25f, w * 0.6f,
                    new int[]{Color.parseColor("#4438BDF8"), Color.TRANSPARENT}, null, Shader.TileMode.CLAMP);
            pGlow.setShader(rg);
            c.drawRoundRect(new RectF(0, 0, w, h), dp(12), dp(12), pGlow);
        }

        p.setColor(Color.parseColor(cardHex));
        c.drawRoundRect(new RectF(dp(8), dp(10), w - dp(8), h - dp(18)), dp(8), dp(8), p);

        p.setColor(Color.parseColor(pillAccent));
        c.drawCircle(dp(15), dp(19), dp(3), p);
        p.setColor(Color.parseColor(bar1Hex));
        c.drawRoundRect(new RectF(dp(22), dp(16), w * 0.62f, dp(22)), dp(3), dp(3), p);

        p.setColor(Color.parseColor(pillGreen));
        c.drawRoundRect(new RectF(dp(13), dp(29), w * 0.56f, dp(36)), dp(3), dp(3), p);

        p.setColor(Color.parseColor(bar1Hex));
        p.setAlpha(180);
        c.drawRoundRect(new RectF(dp(13), dp(42), w * 0.50f, dp(47)), dp(2), dp(2), p);
        p.setAlpha(255);

        p.setColor(Color.parseColor(pillAccent));
        c.drawCircle(dp(15), dp(56), dp(2), p);
        c.drawRoundRect(new RectF(dp(20), dp(53), w * 0.54f, dp(59)), dp(3), dp(3), p);

        if (seleccionado) {
            float rChk = dp(8);
            float cx = w - dp(12);
            float cy = dp(12);
            p.setColor(Color.parseColor(tipoTema == 1 ? "#38BDF8" : "#6366F1"));
            c.drawCircle(cx, cy, rChk, p);

            p.setStyle(Paint.Style.STROKE);
            p.setColor(Color.WHITE);
            p.setStrokeWidth(dp(2));
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            Path chk = new Path();
            chk.moveTo(cx - dp(3), cy);
            chk.lineTo(cx - dp(1), cy + dp(3));
            chk.lineTo(cx + dp(4), cy - dp(3));
            c.drawPath(chk, p);
        }

        return bmp;
    }

    private Bitmap crearImagenPreviewBarraGlass(boolean activa) {
        int w = dp(78);
        int h = dp(52);
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.parseColor("#0D1017"));
        c.drawRoundRect(new RectF(0, 0, w, h), dp(12), dp(12), p);

        RadialGradient gVerde = new RadialGradient(w * 0.35f, h * 0.55f, dp(20),
                new int[]{Color.parseColor("#6622C55E"), Color.TRANSPARENT}, null, Shader.TileMode.CLAMP);
        p.setShader(gVerde);
        c.drawCircle(w * 0.35f, h * 0.55f, dp(20), p);

        RadialGradient gAzul = new RadialGradient(w * 0.68f, h * 0.45f, dp(20),
                new int[]{Color.parseColor("#6638BDF8"), Color.TRANSPARENT}, null, Shader.TileMode.CLAMP);
        p.setShader(gAzul);
        c.drawCircle(w * 0.68f, h * 0.45f, dp(20), p);
        p.setShader(null);

        RectF rBar = new RectF(dp(6), dp(16), w - dp(6), h - dp(6));
        LinearGradient frostGrad = new LinearGradient(
                0, rBar.top, 0, rBar.bottom,
                new int[]{Color.parseColor("#CC222530"), Color.parseColor("#DD14161D")},
                null, Shader.TileMode.CLAMP
        );
        p.setShader(frostGrad);
        c.drawRoundRect(rBar, dp(14), dp(14), p);
        p.setShader(null);

        p.setColor(Color.parseColor("#40FFFFFF"));
        c.drawRoundRect(new RectF(dp(9), dp(19), dp(26), h - dp(9)), dp(10), dp(10), p);

        float[] posX = {dp(18), dp(32), dp(46), dp(60)};
        for (int i = 0; i < 4; i++) {
            p.setColor(i == 0 ? Color.WHITE : Color.parseColor("#CBD5E1"));
            p.setAlpha(i == 0 ? 255 : 185);
            c.drawCircle(posX[i], rBar.centerY(), dp(3), p);
        }
        p.setAlpha(255);

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(1));
        p.setColor(Color.parseColor(activa ? "#38BDF8" : "#44FFFFFF"));
        c.drawRoundRect(rBar, dp(14), dp(14), p);

        return bmp;
    }

    private void actualizarEfectoBlurBarraGlass() {
        if (!barraGlassActiva || imgFondoBlurGlass == null || contenedorBarraFlotante == null || barraFlotante == null || mainVertical == null) {
            if (imgFondoBlurGlass != null) imgFondoBlurGlass.setVisibility(View.GONE);
            return;
        }
        if (contenedorBarraFlotante.getVisibility() != View.VISIBLE || barraOcultaActualmente) return;

        long ahora = System.currentTimeMillis();
        if (ahora - ultimoRenderGlassMs < 75) return;
        ultimoRenderGlassMs = ahora;

        int barW = barraFlotante.getWidth();
        int barH = barraFlotante.getHeight();
        if (barW <= 0 || barH <= 0) return;

        try {
            int scale = 6;
            int wSmall = Math.max(16, barW / scale);
            int hSmall = Math.max(8, barH / scale);

            Bitmap bmpSmall = Bitmap.createBitmap(wSmall, hSmall, Bitmap.Config.ARGB_8888);
            Canvas cSmall = new Canvas(bmpSmall);
            cSmall.scale(1f / scale, 1f / scale);
            cSmall.translate(-contenedorBarraFlotante.getLeft(), -contenedorBarraFlotante.getTop());
            mainVertical.draw(cSmall);

            Bitmap blurred = desenfocarBitmapRapido(bmpSmall, 4);
            Canvas cFrost = new Canvas(blurred);
            cFrost.drawColor(Color.parseColor(temaActual == 2 ? "#CCF1F5F9" : "#B814161E"));

            Bitmap finalGlass = crearBitmapRedondeado(blurred, barW, barH, dp(22));
            ViewGroup.LayoutParams lpBlur = imgFondoBlurGlass.getLayoutParams();
            if (lpBlur.width != barW || lpBlur.height != barH) {
                lpBlur.width = barW;
                lpBlur.height = barH;
                imgFondoBlurGlass.setLayoutParams(lpBlur);
            }
            imgFondoBlurGlass.setVisibility(View.VISIBLE);
            imgFondoBlurGlass.setImageBitmap(finalGlass);
        } catch (Throwable ignored) {}
    }

    private Bitmap desenfocarBitmapRapido(Bitmap src, int pasadas) {
        int w = src.getWidth();
        int h = src.getHeight();
        int[] pix = new int[w * h];
        int[] tmp = new int[w * h];
        src.getPixels(pix, 0, w, 0, 0, w, h);

        for (int p = 0; p < pasadas; p++) {
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int r = 0, g = 0, b = 0, count = 0;
                    for (int dx = -2; dx <= 2; dx++) {
                        int nx = Math.min(w - 1, Math.max(0, x + dx));
                        int c = pix[y * w + nx];
                        r += (c >> 16) & 0xFF;
                        g += (c >> 8) & 0xFF;
                        b += c & 0xFF;
                        count++;
                    }
                    tmp[y * w + x] = 0xFF000000 | ((r / count) << 16) | ((g / count) << 8) | (b / count);
                }
            }
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int r = 0, g = 0, b = 0, count = 0;
                    for (int dy = -2; dy <= 2; dy++) {
                        int ny = Math.min(h - 1, Math.max(0, y + dy));
                        int c = tmp[ny * w + x];
                        r += (c >> 16) & 0xFF;
                        g += (c >> 8) & 0xFF;
                        b += c & 0xFF;
                        count++;
                    }
                    pix[y * w + x] = 0xFF000000 | ((r / count) << 16) | ((g / count) << 8) | (b / count);
                }
            }
        }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(pix, 0, w, 0, 0, w, h);
        return out;
    }

    private Bitmap crearBitmapRedondeado(Bitmap srcSmall, int targetW, int targetH, float radioPx) {
        Bitmap scaled = Bitmap.createScaledBitmap(srcSmall, targetW, targetH, true);
        Bitmap out = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Path path = new Path();
        path.addRoundRect(new RectF(0, 0, targetW, targetH), radioPx, radioPx, Path.Direction.CW);
        c.clipPath(path);
        c.drawBitmap(scaled, 0, 0, p);
        return out;
    }

    private void mostrarUOCultarBarraFlotante(boolean ocultar) {
        if (contenedorBarraFlotante == null || (loginClienteOverlay != null && loginClienteOverlay.getVisibility() == View.VISIBLE)) return;
        if (barraOcultaActualmente == ocultar) return;
        barraOcultaActualmente = ocultar;

        contenedorBarraFlotante.animate().cancel();
        if (ocultar) {
            contenedorBarraFlotante.animate()
                    .translationY(dp(78))
                    .alpha(0f)
                    .setDuration(220)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        } else {
            contenedorBarraFlotante.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(200)
                    .setInterpolator(new DecelerateInterpolator())
                    .withEndAction(this::actualizarEfectoBlurBarraGlass)
                    .start();
        }
    }

    private void conectarAutoOcultadoBarraEnScroll(final ScrollView sv) {
        if (sv == null) return;
        sv.getViewTreeObserver().addOnScrollChangedListener(() -> {
            if (contenedorBarraFlotante == null || (loginClienteOverlay != null && loginClienteOverlay.getVisibility() == View.VISIBLE)) return;
            long ahora = System.currentTimeMillis();
            Object tagObj = sv.getTag();
            int oldY = (tagObj instanceof Integer) ? (Integer) tagObj : sv.getScrollY();
            int newY = sv.getScrollY();
            int dy = newY - oldY;
            sv.setTag(newY);

            long dt = Math.max(1L, ahora - ultimoCambioTiempoScrollMs);
            ultimoCambioTiempoScrollMs = ahora;

            if (Math.abs(dy) > dp(160)) return;

            float densidad = getResources().getDisplayMetrics().density;
            float dyDp = dy / Math.max(1f, densidad);
            float velInstantaneaDpSeg = (dyDp * 1000f) / (float) dt;
            velocidadScrollSuavizada = (velocidadScrollSuavizada * 0.45f) + (velInstantaneaDpSeg * 0.55f);

            if (newY <= dp(14)) {
                mostrarUOCultarBarraFlotante(false);
            } else if (dy > 0) {
                if (newY > dp(32) && (velocidadScrollSuavizada > 420f || dyDp > 13f)) {
                    mostrarUOCultarBarraFlotante(true);
                }
            } else if (dy < 0) {
                if (dyDp < -3.5f || velocidadScrollSuavizada < -140f) {
                    mostrarUOCultarBarraFlotante(false);
                }
            }

            if (barraGlassActiva && !barraOcultaActualmente) {
                actualizarEfectoBlurBarraGlass();
            }
        });
    }

    private View obtenerVistaPestana(int idx) {
        switch (idx) {
            case 0: return vistaPrincipalCuentas;
            case 1: return vistaHistorialScroll;
            case 2: return vistaAjustesScroll;
            case 3: return vistaPerfilScroll;
            default: return null;
        }
    }

    private void actualizarPosicionIndicadorBarra(float posicionContinua) {
        if (indicadorDeslizanteBarra == null) return;
        float clamped = Math.max(0f, Math.min(3f, posicionContinua));
        float pasoPx = dp(71);
        indicadorDeslizanteBarra.setTranslationX(clamped * pasoPx);
    }

    // =========================================================================================
    // MOTOR DE ICONOS VECTORIALES Y LUCES LED NEÓN
    // =========================================================================================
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

            p.setColor(Color.parseColor("#FF8A80"));
            c.drawCircle(cx - rMax * 0.12f, cy - rMax * 0.12f, rMax * 0.16f, p);
        } else {
            if (faseBrillante) {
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

                p.setColor(Color.parseColor("#CCFF90"));
                c.drawCircle(cx - rMax * 0.12f, cy - rMax * 0.12f, rMax * 0.18f, p);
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
        int col = Color.parseColor(colorHex);
        p.setColor(col);
        float st = Math.max(1.8f, s * 0.11f);
        p.setStrokeWidth(st);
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
            case "PROFILE": {
                p.setStyle(Paint.Style.STROKE);
                c.drawCircle(s * 0.50f, s * 0.33f, s * 0.18f, p);
                Path shoulders = new Path();
                shoulders.addArc(new RectF(s * 0.18f, s * 0.56f, s * 0.82f, s * 0.96f), 180, 180);
                c.drawPath(shoulders, p);
                break;
            }
            case "HISTORY": {
                p.setStyle(Paint.Style.STROKE);
                c.drawCircle(s * 0.50f, s * 0.50f, s * 0.34f, p);
                c.drawLine(s * 0.50f, s * 0.30f, s * 0.50f, s * 0.50f, p);
                c.drawLine(s * 0.50f, s * 0.50f, s * 0.66f, s * 0.60f, p);
                break;
            }
            case "SETTINGS": {
                p.setStyle(Paint.Style.STROKE);
                c.drawCircle(s * 0.50f, s * 0.50f, s * 0.16f, p);
                c.drawCircle(s * 0.50f, s * 0.50f, s * 0.32f, p);
                for (int a = 0; a < 360; a += 45) {
                    double rad = Math.toRadians(a);
                    float x1 = s * 0.50f + (float) Math.cos(rad) * (s * 0.28f);
                    float y1 = s * 0.50f + (float) Math.sin(rad) * (s * 0.28f);
                    float x2 = s * 0.50f + (float) Math.cos(rad) * (s * 0.40f);
                    float y2 = s * 0.50f + (float) Math.sin(rad) * (s * 0.40f);
                    c.drawLine(x1, y1, x2, y2, p);
                }
                break;
            }
            case "LOGOUT": {
                p.setStyle(Paint.Style.STROKE);
                Path door = new Path();
                door.moveTo(s * 0.48f, s * 0.18f);
                door.lineTo(s * 0.22f, s * 0.18f);
                door.lineTo(s * 0.22f, s * 0.82f);
                door.lineTo(s * 0.48f, s * 0.82f);
                c.drawPath(door, p);
                c.drawLine(s * 0.36f, s * 0.50f, s * 0.82f, s * 0.50f, p);
                c.drawLine(s * 0.64f, s * 0.32f, s * 0.82f, s * 0.50f, p);
                c.drawLine(s * 0.64f, s * 0.68f, s * 0.82f, s * 0.50f, p);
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
                RectF r = new RectF(s * 0.22f, s * 0.22f, s * 0.78f, s * 0.78f);
                c.drawRoundRect(r, s * 0.12f, s * 0.12f, p);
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
    // CONSTRUCCIÓN DE INTERFAZ COMPLETA (4 PESTAÑAS + BARRA INFERIOR + LOGIN + SPLASH)
    // =========================================================================================
    @SuppressLint({"SetJavaScriptEnabled", "ClickableViewAccessibility"})
    private void construirInterfazCompleta() {
        frameRoot = new FrameLayout(this);
        frameRoot.setBackgroundColor(Color.parseColor("#0F1115"));
        frameRoot.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        mainVertical = new LinearLayout(this);
        mainVertical.setOrientation(LinearLayout.VERTICAL);
        mainVertical.setBackgroundColor(Color.parseColor("#0F1115"));
        mainVertical.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // 1. BARRA SUPERIOR COMPACTA (Sin botones Dividido / Solo Panel / Solo Banco)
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

        lblTituloApp = new TextView(this);
        lblTituloApp.setText("Vigilante BT");
        lblTituloApp.setTextColor(Color.parseColor("#F4F4F5"));
        lblTituloApp.setTextSize(17.5f);
        lblTituloApp.setTypeface(null, Typeface.BOLD);
        topBar.addView(lblTituloApp, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        badgeEstado = new TextView(this);
        ponerIconoYTexto(badgeEstado, crearCirculoNeon(false, false, 10), "APAGADO");
        badgeEstado.setTextColor(Color.parseColor("#FCA5A5"));
        badgeEstado.setTextSize(10.5f);
        badgeEstado.setTypeface(null, Typeface.BOLD);
        badgeEstado.setGravity(Gravity.CENTER);
        badgeEstado.setPadding(dp(10), dp(4), dp(10), dp(4));
        badgeEstado.setBackground(fondoRedondeado("#450A0A", 8));
        topBar.addView(badgeEstado);
        mainVertical.addView(topBar);

        // 2. CONTENEDOR DE PÁGINAS CON ANIMACIÓN DE DESLIZAMIENTO LATERAL
        final int touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
        contenedorPaginasSwipe = new FrameLayout(this) {
            @Override
            public boolean onInterceptTouchEvent(MotionEvent ev) {
                int action = ev.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    touchStartX = ev.getRawX();
                    touchStartY = ev.getRawY();
                    deslizandoPestanaHorizontal = false;
                    gestoDescartado = false;
                    pestanaVecinaSwipe = -1;
                    if (velocityTrackerSwipe == null) velocityTrackerSwipe = VelocityTracker.obtain();
                    else velocityTrackerSwipe.clear();
                    velocityTrackerSwipe.addMovement(ev);
                } else if (action == MotionEvent.ACTION_MOVE && !gestoDescartado) {
                    float dx = ev.getRawX() - touchStartX;
                    float dy = ev.getRawY() - touchStartY;
                    if (Math.abs(dy) > touchSlop && Math.abs(dy) > Math.abs(dx)) {
                        gestoDescartado = true;
                        return false;
                    }
                    if (Math.abs(dx) > touchSlop * 1.5f && Math.abs(dx) > Math.abs(dy) * 1.4f) {
                        deslizandoPestanaHorizontal = true;
                        return true;
                    }
                }
                return super.onInterceptTouchEvent(ev);
            }

            @Override
            public boolean onTouchEvent(MotionEvent ev) {
                if (velocityTrackerSwipe == null) velocityTrackerSwipe = VelocityTracker.obtain();
                velocityTrackerSwipe.addMovement(ev);
                int action = ev.getActionMasked();
                int w = Math.max(1, getWidth());
                float dx = ev.getRawX() - touchStartX;

                if (action == MotionEvent.ACTION_MOVE) {
                    if ((pestanaInferiorActual == 0 && dx > 0) || (pestanaInferiorActual == 3 && dx < 0)) {
                        dx = dx * 0.25f;
                    }
                    int nuevoVecino = (dx < 0) ? (pestanaInferiorActual + 1) : (dx > 0 ? (pestanaInferiorActual - 1) : -1);
                    if (nuevoVecino < 0 || nuevoVecino > 3) nuevoVecino = -1;

                    if (pestanaVecinaSwipe != nuevoVecino) {
                        View viejoVec = obtenerVistaPestana(pestanaVecinaSwipe);
                        if (viejoVec != null && pestanaVecinaSwipe != pestanaInferiorActual) {
                            viejoVec.setVisibility(View.GONE);
                            viejoVec.setTranslationX(0f);
                        }
                        pestanaVecinaSwipe = nuevoVecino;
                        View actVec = obtenerVistaPestana(pestanaVecinaSwipe);
                        if (actVec != null) {
                            actVec.setVisibility(View.VISIBLE);
                            if (pestanaVecinaSwipe == 1) {
                                reconstruirFiltrosHistorial();
                                refrescarVistaHistorial();
                                reconstruirListaComprasExitosas();
                            } else if (pestanaVecinaSwipe == 3) {
                                refrescarDatosVistaPerfil();
                            }
                        }
                    }

                    View vistaActual = obtenerVistaPestana(pestanaInferiorActual);
                    if (vistaActual != null) vistaActual.setTranslationX(dx);

                    View vistaVecina = obtenerVistaPestana(pestanaVecinaSwipe);
                    if (vistaVecina != null) {
                        float offsetBase = (pestanaVecinaSwipe > pestanaInferiorActual) ? w : -w;
                        vistaVecina.setTranslationX(offsetBase + dx);
                    }

                    actualizarPosicionIndicadorBarra(pestanaInferiorActual - (dx / (float) w));
                    if (barraGlassActiva) actualizarEfectoBlurBarraGlass();
                    return true;
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    velocityTrackerSwipe.computeCurrentVelocity(1000);
                    float vx = velocityTrackerSwipe.getXVelocity();
                    boolean cambiar = false;
                    int destino = pestanaInferiorActual;

                    if (pestanaVecinaSwipe >= 0 && pestanaVecinaSwipe <= 3) {
                        if (Math.abs(dx) > w * 0.30f || Math.abs(vx) > 900f) {
                            if ((dx < 0 && vx <= 200f && pestanaVecinaSwipe > pestanaInferiorActual)
                                    || (dx > 0 && vx >= -200f && pestanaVecinaSwipe < pestanaInferiorActual)) {
                                cambiar = true;
                                destino = pestanaVecinaSwipe;
                            }
                        }
                    }

                    final View vAct = obtenerVistaPestana(pestanaInferiorActual);
                    final View vVec = obtenerVistaPestana(pestanaVecinaSwipe);
                    final int destFinal = destino;
                    final boolean cambiarFinal = cambiar;
                    float finActX = cambiarFinal ? ((destFinal > pestanaInferiorActual) ? -w : w) : 0f;
                    float finVecX = cambiarFinal ? 0f : ((pestanaVecinaSwipe > pestanaInferiorActual) ? w : -w);

                    if (vAct != null) {
                        vAct.animate().translationX(finActX).setDuration(210)
                                .setInterpolator(new DecelerateInterpolator()).start();
                    }
                    if (vVec != null) {
                        vVec.animate().translationX(finVecX).setDuration(210)
                                .setInterpolator(new DecelerateInterpolator())
                                .withEndAction(() -> {
                                    if (vAct != null) vAct.setTranslationX(0f);
                                    if (vVec != null) vVec.setTranslationX(0f);
                                    cambiarPestanaInferior(destFinal);
                                }).start();
                    } else {
                        cambiarPestanaInferior(destFinal);
                    }
                    if (indicadorDeslizanteBarra != null) {
                        indicadorDeslizanteBarra.animate()
                                .translationX(destFinal * dp(71))
                                .setDuration(210)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    }
                    deslizandoPestanaHorizontal = false;
                    pestanaVecinaSwipe = -1;
                    return true;
                }
                return super.onTouchEvent(ev);
            }
        };

        // =========================================================================
        // PESTAÑA 0: PANEL PRINCIPAL (MISMO DISEÑO ACTUAL, MÁS COMPACTO Y GRANDE)
        // =========================================================================
        vistaPrincipalCuentas = new LinearLayout(this);
        vistaPrincipalCuentas.setOrientation(LinearLayout.VERTICAL);

        panelControlContainer = new LinearLayout(this);
        panelControlContainer.setOrientation(LinearLayout.VERTICAL);
        panelControlContainer.setPadding(dp(10), dp(7), dp(10), dp(6));
        panelControlContainer.setBackground(fondoRedondeado("#18181B", 12));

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

        cardTiempos = new LinearLayout(this);
        cardTiempos.setOrientation(LinearLayout.VERTICAL);
        cardTiempos.setPadding(dp(8), dp(5), dp(8), dp(5));
        cardTiempos.setBackground(fondoRedondeado("#27272A", 9));
        LinearLayout.LayoutParams lpCard = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpCard.setMargins(0, dp(5), 0, dp(5));

        View.OnTouchListener bloquearSwipeEnSeek = (v, ev) -> {
            if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
                v.getParent().requestDisallowInterceptTouchEvent(true);
            } else if (ev.getActionMasked() == MotionEvent.ACTION_UP || ev.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                v.getParent().requestDisallowInterceptTouchEvent(false);
            }
            return false;
        };

        LinearLayout filaRef = new LinearLayout(this);
        filaRef.setGravity(Gravity.CENTER_VERTICAL);
        lblTRef = crearTexto("Frecuencia Refresco:", "#F4F4F5", 10.5f, true);
        SeekBar sldRef = new SeekBar(this);
        sldRef.setMax(29);
        sldRef.setProgress(2);
        sldRef.setOnTouchListener(bloquearSwipeEnSeek);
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
        filaRef.addView(lblTRef, new LinearLayout.LayoutParams(dp(118), ViewGroup.LayoutParams.WRAP_CONTENT));
        filaRef.addView(sldRef, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        filaRef.addView(lblRefrescoVal, new LinearLayout.LayoutParams(dp(74), ViewGroup.LayoutParams.WRAP_CONTENT));
        cardTiempos.addView(filaRef);

        LinearLayout filaRel = new LinearLayout(this);
        filaRel.setGravity(Gravity.CENTER_VERTICAL);
        filaRel.setPadding(0, dp(2), 0, 0);
        lblTRel = crearTexto("Reinicio Sesión:", "#F4F4F5", 10.5f, true);
        SeekBar sldRel = new SeekBar(this);
        sldRel.setMax(OPCIONES_MINUTOS.length - 1);
        sldRel.setProgress(3);
        sldRel.setOnTouchListener(bloquearSwipeEnSeek);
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
        filaRel.addView(lblTRel, new LinearLayout.LayoutParams(dp(118), ViewGroup.LayoutParams.WRAP_CONTENT));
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

        vistaPrincipalCuentas.addView(panelControlContainer);

        // NAVEGADOR MULTI-CUENTA (Ocupa todo el espacio restante para ver la página bien grande)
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
        edtUrlBar.setHint("https://tesoroenlinea.bt.com.ve/lg");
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

        vistaPrincipalCuentas.addView(webViewContainer);
        actualizarDistribucionAlturas();

        contenedorPaginasSwipe.addView(vistaPrincipalCuentas, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // =========================================================================
        // PESTAÑA 1: HISTORIAL DE CONSOLA Y COMPRAS EXITOSAS (INTACTO)
        // =========================================================================
        vistaHistorialScroll = new ScrollView(this);
        vistaHistorialScroll.setFillViewport(true);
        vistaHistorialScroll.setVerticalScrollBarEnabled(false);
        vistaHistorialScroll.setVisibility(View.GONE);
        conectarAutoOcultadoBarraEnScroll(vistaHistorialScroll);

        vistaHistorialContainer = new LinearLayout(this);
        vistaHistorialContainer.setOrientation(LinearLayout.VERTICAL);
        vistaHistorialContainer.setPadding(dp(14), dp(6), dp(14), dp(88));

        LinearLayout headerHist = new LinearLayout(this);
        headerHist.setOrientation(LinearLayout.HORIZONTAL);
        headerHist.setGravity(Gravity.CENTER_VERTICAL);
        headerHist.setPadding(0, 0, 0, dp(8));

        LinearLayout colTitHist = new LinearLayout(this);
        colTitHist.setOrientation(LinearLayout.VERTICAL);
        lblHistBig = crearTexto("Historial de Consola", "#F4F4F5", 20f, true);
        lblHistSub = crearTexto("Actividad en tiempo real y registro de compras aprobadas", "#A1A1AA", 11f, false);
        colTitHist.addView(lblHistBig);
        colTitHist.addView(lblHistSub);
        headerHist.addView(colTitHist, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        btnLimpiarHist = crearBoton("Limpiar", "#27272A", "#E4E4E7", 11f, () -> {
            if (filtroHistorialSlot == -1) {
                historialGlobalLogs.clear();
            } else {
                for (int i = historialGlobalLogs.size() - 1; i >= 0; i--) {
                    if (historialGlobalLogs.get(i).slotIndex == filtroHistorialSlot) {
                        historialGlobalLogs.remove(i);
                    }
                }
            }
            refrescarVistaHistorial();
        });
        headerHist.addView(btnLimpiarHist, new LinearLayout.LayoutParams(dp(72), dp(30)));
        vistaHistorialContainer.addView(headerHist);

        HorizontalScrollView scrollFiltros = new HorizontalScrollView(this);
        scrollFiltros.setHorizontalScrollBarEnabled(false);
        barraFiltrosHistorial = new LinearLayout(this);
        barraFiltrosHistorial.setOrientation(LinearLayout.HORIZONTAL);
        barraFiltrosHistorial.setPadding(0, dp(2), 0, dp(8));
        scrollFiltros.addView(barraFiltrosHistorial);
        vistaHistorialContainer.addView(scrollFiltros, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        scrollHistorialConsola = new ScrollView(this);
        scrollHistorialConsola.setBackground(fondoRedondeadoConBorde("#14161A", "#27272A", 12, 1));
        scrollHistorialConsola.setPadding(dp(12), dp(10), dp(12), dp(10));
        scrollHistorialConsola.setOnTouchListener((v, event) -> {
            v.getParent().requestDisallowInterceptTouchEvent(true);
            if (event.getAction() == MotionEvent.ACTION_UP) {
                v.getParent().requestDisallowInterceptTouchEvent(false);
            }
            return false;
        });

        txtHistorialConsola = new TextView(this);
        txtHistorialConsola.setTextColor(Color.parseColor("#E4E4E7"));
        txtHistorialConsola.setTextSize(11f);
        txtHistorialConsola.setTypeface(Typeface.MONOSPACE);
        scrollHistorialConsola.addView(txtHistorialConsola);

        LinearLayout.LayoutParams lpScrollConsolaHist = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(290));
        lpScrollConsolaHist.setMargins(0, 0, 0, dp(16));
        vistaHistorialContainer.addView(scrollHistorialConsola, lpScrollConsolaHist);

        lblTituloComprasExitosas = crearTexto("Compras Exitosas y Comprobantes", "#4ADE80", 16.5f, true);
        lblSubComprasExitosas = crearTexto("Registro automático con Tasa BCV y Código de Operación de la tabla.", "#A1A1AA", 11f, false);
        lblSubComprasExitosas.setPadding(0, dp(2), 0, dp(10));
        vistaHistorialContainer.addView(lblTituloComprasExitosas);
        vistaHistorialContainer.addView(lblSubComprasExitosas);

        contenedorComprasExitosas = new LinearLayout(this);
        contenedorComprasExitosas.setOrientation(LinearLayout.VERTICAL);
        vistaHistorialContainer.addView(contenedorComprasExitosas, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        vistaHistorialScroll.addView(vistaHistorialContainer);
        contenedorPaginasSwipe.addView(vistaHistorialScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // =========================================================================
        // PESTAÑA 2: AJUSTES (APARIENCIA + CONFIGURACIÓN ADICIONAL SOLICITADA)
        // =========================================================================
        vistaAjustesScroll = new ScrollView(this);
        vistaAjustesScroll.setFillViewport(true);
        vistaAjustesScroll.setVerticalScrollBarEnabled(false);
        vistaAjustesScroll.setVisibility(View.GONE);
        conectarAutoOcultadoBarraEnScroll(vistaAjustesScroll);

        LinearLayout contenidoAjustes = new LinearLayout(this);
        contenidoAjustes.setOrientation(LinearLayout.VERTICAL);
        contenidoAjustes.setPadding(dp(14), dp(6), dp(14), dp(88));

        lblAjustesBig = crearTexto("Ajustes", "#F4F4F5", 21f, true);
        lblAjustesSub = crearTexto("Personaliza la apariencia y configuración adicional del bot.", "#A1A1AA", 11f, false);
        lblAjustesSub.setPadding(0, dp(2), 0, dp(12));
        contenidoAjustes.addView(lblAjustesBig);
        contenidoAjustes.addView(lblAjustesSub);

        cardTemaAjustes = new LinearLayout(this);
        cardTemaAjustes.setOrientation(LinearLayout.VERTICAL);
        cardTemaAjustes.setPadding(dp(14), dp(14), dp(14), dp(14));
        cardTemaAjustes.setBackground(fondoRedondeadoConBorde("#18181B", "#27272A", 16, 1));
        LinearLayout.LayoutParams lpCardAj = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpCardAj.setMargins(0, 0, 0, dp(14));

        lblSubTema = crearTexto("Apariencia", "#F4F4F5", 15f, true);
        lblDescTema = crearTexto("Oscuro es el predeterminado; Azul Zafiro resalta la identidad del bot.", "#A1A1AA", 11f, false);
        lblDescTema.setPadding(0, dp(2), 0, dp(12));
        cardTemaAjustes.addView(lblSubTema);
        cardTemaAjustes.addView(lblDescTema);

        LinearLayout filaTarjetasTema = new LinearLayout(this);
        filaTarjetasTema.setOrientation(LinearLayout.HORIZONTAL);

        cardPrevOscuro = new LinearLayout(this);
        cardPrevOscuro.setOrientation(LinearLayout.VERTICAL);
        cardPrevOscuro.setGravity(Gravity.CENTER_HORIZONTAL);
        cardPrevOscuro.setPadding(dp(6), dp(8), dp(6), dp(8));
        imgPrevOscuro = new ImageView(this);
        imgPrevOscuro.setScaleType(ImageView.ScaleType.FIT_CENTER);
        txtPrevOscuro = crearTexto("Oscuro", "#F4F4F5", 11.5f, true);
        txtPrevOscuro.setGravity(Gravity.CENTER);
        txtPrevOscuro.setPadding(0, dp(6), 0, 0);
        cardPrevOscuro.addView(imgPrevOscuro, new LinearLayout.LayoutParams(dp(86), dp(80)));
        cardPrevOscuro.addView(txtPrevOscuro);
        cardPrevOscuro.setOnClickListener(v -> cambiarTema(0));

        cardPrevZafiro = new LinearLayout(this);
        cardPrevZafiro.setOrientation(LinearLayout.VERTICAL);
        cardPrevZafiro.setGravity(Gravity.CENTER_HORIZONTAL);
        cardPrevZafiro.setPadding(dp(6), dp(8), dp(6), dp(8));
        imgPrevZafiro = new ImageView(this);
        imgPrevZafiro.setScaleType(ImageView.ScaleType.FIT_CENTER);
        txtPrevZafiro = crearTexto("Azul Zafiro", "#F4F4F5", 11.5f, true);
        txtPrevZafiro.setGravity(Gravity.CENTER);
        txtPrevZafiro.setPadding(0, dp(6), 0, 0);
        cardPrevZafiro.addView(imgPrevZafiro, new LinearLayout.LayoutParams(dp(86), dp(80)));
        cardPrevZafiro.addView(txtPrevZafiro);
        cardPrevZafiro.setOnClickListener(v -> cambiarTema(1));

        cardPrevClaro = new LinearLayout(this);
        cardPrevClaro.setOrientation(LinearLayout.VERTICAL);
        cardPrevClaro.setGravity(Gravity.CENTER_HORIZONTAL);
        cardPrevClaro.setPadding(dp(6), dp(8), dp(6), dp(8));
        imgPrevClaro = new ImageView(this);
        imgPrevClaro.setScaleType(ImageView.ScaleType.FIT_CENTER);
        txtPrevClaro = crearTexto("Claro", "#F4F4F5", 11.5f, true);
        txtPrevClaro.setGravity(Gravity.CENTER);
        txtPrevClaro.setPadding(0, dp(6), 0, 0);
        cardPrevClaro.addView(imgPrevClaro, new LinearLayout.LayoutParams(dp(86), dp(80)));
        cardPrevClaro.addView(txtPrevClaro);
        cardPrevClaro.setOnClickListener(v -> cambiarTema(2));

        LinearLayout.LayoutParams lpPrevCard = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpPrevCard.setMargins(dp(4), 0, dp(4), 0);
        filaTarjetasTema.addView(cardPrevOscuro, lpPrevCard);
        filaTarjetasTema.addView(cardPrevZafiro, lpPrevCard);
        filaTarjetasTema.addView(cardPrevClaro, lpPrevCard);
        cardTemaAjustes.addView(filaTarjetasTema);

        panelBarraGlass = new LinearLayout(this);
        panelBarraGlass.setOrientation(LinearLayout.HORIZONTAL);
        panelBarraGlass.setGravity(Gravity.CENTER_VERTICAL);
        panelBarraGlass.setPadding(dp(10), dp(10), dp(10), dp(10));
        LinearLayout.LayoutParams lpGlassBox = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpGlassBox.setMargins(dp(4), dp(12), dp(4), 0);

        ImageView imgPrevGlass = new ImageView(this);
        imgPrevGlass.setTag("IMG_GLASS_PREVIEW");
        imgPrevGlass.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imgPrevGlass.setImageBitmap(crearImagenPreviewBarraGlass(barraGlassActiva));
        LinearLayout.LayoutParams lpImgGlass = new LinearLayout.LayoutParams(dp(72), dp(48));
        lpImgGlass.setMargins(0, 0, dp(10), 0);
        panelBarraGlass.addView(imgPrevGlass, lpImgGlass);

        LinearLayout colTxtGlass = new LinearLayout(this);
        colTxtGlass.setOrientation(LinearLayout.VERTICAL);
        lblItemBarraGlass = crearTexto("Barra Glass", "#F4F4F5", 13.5f, true);
        lblDescItemBarraGlass = crearTexto("Efecto cristal oscuro translúcido con fondo difuminado en la barra inferior.", "#A1A1AA", 10.5f, false);
        lblDescItemBarraGlass.setPadding(0, dp(2), dp(8), 0);
        colTxtGlass.addView(lblItemBarraGlass);
        colTxtGlass.addView(lblDescItemBarraGlass);

        btnToggleBarraGlass = crearBoton("", "#450A0A", "#FCA5A5", 10f, () -> {
            barraGlassActiva = !barraGlassActiva;
            prefs.edit().putBoolean("barra_glass_iphone_on", barraGlassActiva).apply();
            actualizarTarjetasPreviewTema();
            actualizarBotonesAjustes();
            actualizarEstiloBarraFlotante();
            actualizarEfectoBlurBarraGlass();
        });
        panelBarraGlass.addView(colTxtGlass, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        panelBarraGlass.addView(btnToggleBarraGlass, new LinearLayout.LayoutParams(dp(92), dp(34)));
        cardTemaAjustes.addView(panelBarraGlass, lpGlassBox);

        contenidoAjustes.addView(cardTemaAjustes, lpCardAj);

        cardAlertasAjustes = new LinearLayout(this);
        cardAlertasAjustes.setOrientation(LinearLayout.VERTICAL);
        cardAlertasAjustes.setPadding(dp(14), dp(14), dp(14), dp(14));
        cardAlertasAjustes.setBackground(fondoRedondeadoConBorde("#18181B", "#27272A", 16, 1));

        lblSubAlertas = crearTexto("Configuración adicional", "#F4F4F5", 15f, true);
        lblDescAlertas = crearTexto("Opciones de velocidad y avisos del bot.", "#A1A1AA", 11f, false);
        lblDescAlertas.setPadding(0, dp(2), 0, dp(12));
        cardAlertasAjustes.addView(lblSubAlertas);
        cardAlertasAjustes.addView(lblDescAlertas);

        LinearLayout.LayoutParams lpSubPanel = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpSubPanel.setMargins(0, 0, 0, dp(10));

        // 1. Modo Turbo (desactivado por defecto al instalar)
        panelItemTurbo = new LinearLayout(this);
        panelItemTurbo.setOrientation(LinearLayout.HORIZONTAL);
        panelItemTurbo.setGravity(Gravity.CENTER_VERTICAL);
        panelItemTurbo.setPadding(dp(14), dp(12), dp(12), dp(12));
        LinearLayout colTxtTurbo = new LinearLayout(this);
        colTxtTurbo.setOrientation(LinearLayout.VERTICAL);
        lblItemTurbo = crearTexto("Modo Turbo", "#F4F4F5", 13.5f, true);
        lblDescItemTurbo = crearTexto("Oculta imágenes y recursos pesados para mayor velocidad.", "#A1A1AA", 10.5f, false);
        lblDescItemTurbo.setPadding(0, dp(2), dp(8), 0);
        colTxtTurbo.addView(lblItemTurbo);
        colTxtTurbo.addView(lblDescItemTurbo);
        btnToggleTurbo = crearBoton("", "#450A0A", "#FCA5A5", 10f, () -> {
            modoTurboSinImagenes = !modoTurboSinImagenes;
            prefs.edit().putBoolean("modo_turbo_v3_off_default", modoTurboSinImagenes).apply();
            aplicarModoTurboEnWebViews();
            actualizarBotonesAjustes();
        });
        panelItemTurbo.addView(colTxtTurbo, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        panelItemTurbo.addView(btnToggleTurbo, new LinearLayout.LayoutParams(dp(96), dp(34)));
        cardAlertasAjustes.addView(panelItemTurbo, lpSubPanel);

        // 2. Alerta de Ordinaria (activada por defecto)
        panelItemOrd = new LinearLayout(this);
        panelItemOrd.setOrientation(LinearLayout.HORIZONTAL);
        panelItemOrd.setGravity(Gravity.CENTER_VERTICAL);
        panelItemOrd.setPadding(dp(14), dp(12), dp(12), dp(12));
        LinearLayout colTxtOrd = new LinearLayout(this);
        colTxtOrd.setOrientation(LinearLayout.VERTICAL);
        lblItemOrd = crearTexto("Alerta de Ordinaria", "#F4F4F5", 13.5f, true);
        lblDescItemOrd = crearTexto("Sonido de aviso cuando abre el formulario de Ordinaria.", "#A1A1AA", 10.5f, false);
        lblDescItemOrd.setPadding(0, dp(2), dp(8), 0);
        colTxtOrd.addView(lblItemOrd);
        colTxtOrd.addView(lblDescItemOrd);
        btnToggleOrd = crearBoton("", "#14532D", "#4ADE80", 10f, () -> {
            alertaOrdinariaActiva = !alertaOrdinariaActiva;
            prefs.edit().putBoolean("alerta_ord", alertaOrdinariaActiva).apply();
            actualizarBotonesAjustes();
            if (alertaOrdinariaActiva) sonarAlertaOrdinaria();
        });
        panelItemOrd.addView(colTxtOrd, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        panelItemOrd.addView(btnToggleOrd, new LinearLayout.LayoutParams(dp(96), dp(34)));
        cardAlertasAjustes.addView(panelItemOrd, lpSubPanel);

        // 3. Alerta Compra Exitosa (activada por defecto)
        panelItemCompra = new LinearLayout(this);
        panelItemCompra.setOrientation(LinearLayout.HORIZONTAL);
        panelItemCompra.setGravity(Gravity.CENTER_VERTICAL);
        panelItemCompra.setPadding(dp(14), dp(12), dp(12), dp(12));
        LinearLayout colTxtCompra = new LinearLayout(this);
        colTxtCompra.setOrientation(LinearLayout.VERTICAL);
        lblItemCompra = crearTexto("Alerta Compra Exitosa", "#F4F4F5", 13.5f, true);
        lblDescItemCompra = crearTexto("Sonido de caja registradora al completarse una orden.", "#A1A1AA", 10.5f, false);
        lblDescItemCompra.setPadding(0, dp(2), dp(8), 0);
        colTxtCompra.addView(lblItemCompra);
        colTxtCompra.addView(lblDescItemCompra);
        btnToggleCompra = crearBoton("", "#14532D", "#4ADE80", 10f, () -> {
            alertaCompraActiva = !alertaCompraActiva;
            prefs.edit().putBoolean("alerta_compra", alertaCompraActiva).apply();
            actualizarBotonesAjustes();
            if (alertaCompraActiva) sonarAlertaCompraExitosa();
        });
        panelItemCompra.addView(colTxtCompra, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        panelItemCompra.addView(btnToggleCompra, new LinearLayout.LayoutParams(dp(96), dp(34)));
        cardAlertasAjustes.addView(panelItemCompra, lpSubPanel);

        // 4. Vibración del Dispositivo (activada por defecto al 85%)
        panelItemVib = new LinearLayout(this);
        panelItemVib.setOrientation(LinearLayout.VERTICAL);
        panelItemVib.setPadding(dp(14), dp(12), dp(12), dp(12));
        panelItemVib.setBackground(fondoRedondeadoConBorde("#202227", "#27272A", 14, 1));

        LinearLayout filaTopVib = new LinearLayout(this);
        filaTopVib.setOrientation(LinearLayout.HORIZONTAL);
        filaTopVib.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout colTxtVib = new LinearLayout(this);
        colTxtVib.setOrientation(LinearLayout.VERTICAL);
        lblItemVib = crearTexto("Vibración del Dispositivo", "#F4F4F5", 13.5f, true);
        lblDescItemVib = crearTexto("Intensidad del motor háptico para avisos y compras.", "#A1A1AA", 10.5f, false);
        lblDescItemVib.setPadding(0, dp(2), dp(8), 0);
        colTxtVib.addView(lblItemVib);
        colTxtVib.addView(lblDescItemVib);

        lblNivelVibValor = crearTexto(textoNivelVibracion(intensidadVibracion), "#38BDF8", 11.5f, true);
        lblNivelVibValor.setGravity(Gravity.END);
        filaTopVib.addView(colTxtVib, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        filaTopVib.addView(lblNivelVibValor);
        panelItemVib.addView(filaTopVib);

        seekBarVibracion = new SeekBar(this);
        seekBarVibracion.setMax(100);
        seekBarVibracion.setProgress(intensidadVibracion);
        seekBarVibracion.setOnTouchListener(bloquearSwipeEnSeek);
        LinearLayout.LayoutParams lpSeekVib = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpSeekVib.setMargins(0, dp(8), 0, 0);
        seekBarVibracion.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                intensidadVibracion = progress;
                prefs.edit().putInt("intensidad_vibracion_v1", intensidadVibracion).apply();
                if (lblNivelVibValor != null) {
                    lblNivelVibValor.setText(textoNivelVibracion(intensidadVibracion));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                if (intensidadVibracion > 0) vibrarDispositivo(false);
            }
        });
        panelItemVib.addView(seekBarVibracion, lpSeekVib);
        cardAlertasAjustes.addView(panelItemVib);

        contenidoAjustes.addView(cardAlertasAjustes, lpCardAj);
        vistaAjustesScroll.addView(contenidoAjustes);
        contenedorPaginasSwipe.addView(vistaAjustesScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // =========================================================================
        // PESTAÑA 3: PERFIL (IGUAL QUE EN LA IMAGEN)
        // =========================================================================
        vistaPerfilScroll = new ScrollView(this);
        vistaPerfilScroll.setFillViewport(true);
        vistaPerfilScroll.setVerticalScrollBarEnabled(false);
        vistaPerfilScroll.setVisibility(View.GONE);
        conectarAutoOcultadoBarraEnScroll(vistaPerfilScroll);

        LinearLayout contenidoPerfil = new LinearLayout(this);
        contenidoPerfil.setOrientation(LinearLayout.VERTICAL);
        contenidoPerfil.setGravity(Gravity.CENTER_HORIZONTAL);
        contenidoPerfil.setPadding(dp(16), dp(12), dp(16), dp(90));

        cardPerfilPrincipal = new LinearLayout(this);
        cardPerfilPrincipal.setOrientation(LinearLayout.VERTICAL);
        cardPerfilPrincipal.setGravity(Gravity.CENTER_HORIZONTAL);
        cardPerfilPrincipal.setPadding(dp(18), dp(24), dp(18), dp(20));
        cardPerfilPrincipal.setBackground(fondoRedondeadoConBorde("#18181B", "#27272A", 18, 1));

        imgAvatarPerfil = new ImageView(this);
        imgAvatarPerfil.setImageBitmap(crearAvatarCircularPerfil());
        LinearLayout.LayoutParams lpAv = new LinearLayout.LayoutParams(dp(88), dp(88));
        lpAv.setMargins(0, 0, 0, dp(10));
        cardPerfilPrincipal.addView(imgAvatarPerfil, lpAv);

        lblNombrePerfil = crearTexto(LICENCIA_USUARIO_CLIENTE, "#F8FAFC", 20f, true);
        lblNombrePerfil.setGravity(Gravity.CENTER);
        cardPerfilPrincipal.addView(lblNombrePerfil);

        TextView badgeVerificadoPerfil = crearTexto("Licencia Verificada", "#4ADE80", 10.5f, true);
        badgeVerificadoPerfil.setPadding(dp(10), dp(3), dp(10), dp(3));
        badgeVerificadoPerfil.setBackground(fondoRedondeado("#14532D", 10));
        LinearLayout.LayoutParams lpBadgeVer = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpBadgeVer.setMargins(0, dp(6), 0, dp(20));
        cardPerfilPrincipal.addView(badgeVerificadoPerfil, lpBadgeVer);

        LinearLayout.LayoutParams lpBoxPerf = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpBoxPerf.setMargins(0, 0, 0, dp(10));

        boxPerfilDevice = new LinearLayout(this);
        boxPerfilDevice.setOrientation(LinearLayout.HORIZONTAL);
        boxPerfilDevice.setGravity(Gravity.CENTER_VERTICAL);
        boxPerfilDevice.setPadding(dp(14), dp(12), dp(14), dp(12));
        boxPerfilDevice.setBackground(fondoRedondeadoConBorde("#202227", "#27272A", 12, 1));
        TextView lblTitDevPerf = crearTexto("ID del dispositivo:", "#94A3B8", 12f, true);
        lblValorDevicePerfil = crearTexto(obtenerDeviceIdUnico(), "#38BDF8", 12.5f, true);
        lblValorDevicePerfil.setGravity(Gravity.END);
        boxPerfilDevice.addView(lblTitDevPerf, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        boxPerfilDevice.addView(lblValorDevicePerfil);
        boxPerfilDevice.setOnClickListener(v -> {
            ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb != null && lblValorDevicePerfil != null) {
                cb.setPrimaryClip(ClipData.newPlainText("ID Dispositivo", lblValorDevicePerfil.getText().toString()));
                Toast.makeText(this, "ID del dispositivo copiado", Toast.LENGTH_SHORT).show();
            }
        });
        cardPerfilPrincipal.addView(boxPerfilDevice, lpBoxPerf);

        boxPerfilCuentas = new LinearLayout(this);
        boxPerfilCuentas.setOrientation(LinearLayout.HORIZONTAL);
        boxPerfilCuentas.setGravity(Gravity.CENTER_VERTICAL);
        boxPerfilCuentas.setPadding(dp(14), dp(12), dp(14), dp(12));
        boxPerfilCuentas.setBackground(fondoRedondeadoConBorde("#202227", "#27272A", 12, 1));
        TextView lblTitCtasPerf = crearTexto("Cuentas agregadas:", "#94A3B8", 12f, true);
        lblValorCuentasPerfil = crearTexto("0 / 4 agregadas", "#4ADE80", 12.5f, true);
        lblValorCuentasPerfil.setGravity(Gravity.END);
        boxPerfilCuentas.addView(lblTitCtasPerf, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        boxPerfilCuentas.addView(lblValorCuentasPerfil);
        cardPerfilPrincipal.addView(boxPerfilCuentas, lpBoxPerf);

        boxPerfilClave = new LinearLayout(this);
        boxPerfilClave.setOrientation(LinearLayout.HORIZONTAL);
        boxPerfilClave.setGravity(Gravity.CENTER_VERTICAL);
        boxPerfilClave.setPadding(dp(14), dp(10), dp(12), dp(10));
        boxPerfilClave.setBackground(fondoRedondeadoConBorde("#202227", "#27272A", 12, 1));

        TextView lblTitClvPerf = crearTexto("Clave:  ", "#94A3B8", 12f, true);
        lblValorClavePerfil = crearTexto("••••••••", "#F8FAFC", 13.5f, true);

        btnMantenerMostrarClave = crearTexto("Mostrar clave", "#38BDF8", 10.5f, true);
        btnMantenerMostrarClave.setPadding(dp(10), dp(5), dp(10), dp(5));
        btnMantenerMostrarClave.setBackground(fondoRedondeadoConBorde("#1E293B", "#334155", 8, 1));

        View.OnTouchListener listenerMantenerClave = (v, event) -> {
            String clvReal = prefs.getString("clv_licencia_activa_v3", LICENCIA_CLAVE_CLIENTE);
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                lblValorClavePerfil.setText(clvReal);
                lblValorClavePerfil.setTextColor(Color.parseColor("#4ADE80"));
                btnMantenerMostrarClave.setText("Mostrando...");
                return true;
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                lblValorClavePerfil.setText("••••••••");
                lblValorClavePerfil.setTextColor(Color.parseColor(colTextoPrimario()));
                btnMantenerMostrarClave.setText("Mostrar clave");
                return true;
            }
            return false;
        };
        lblValorClavePerfil.setOnTouchListener(listenerMantenerClave);
        btnMantenerMostrarClave.setOnTouchListener(listenerMantenerClave);

        boxPerfilClave.addView(lblTitClvPerf);
        boxPerfilClave.addView(lblValorClavePerfil, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        boxPerfilClave.addView(btnMantenerMostrarClave);
        cardPerfilPrincipal.addView(boxPerfilClave, lpBoxPerf);

        btnCerrarSesionPerfil = crearBotonConIcono("LOGOUT", "Cerrar sesión", "#7F1D1D", "#FCA5A5", 12f, this::cerrarSesionDeLicenciaActual);
        LinearLayout.LayoutParams lpBtnOutPerf = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        lpBtnOutPerf.setMargins(0, dp(8), 0, dp(14));
        cardPerfilPrincipal.addView(btnCerrarSesionPerfil, lpBtnOutPerf);

        lblPieLicenciaPerfil = crearTexto("Licencia activa", "#71717A", 10.5f, false);
        lblPieLicenciaPerfil.setGravity(Gravity.CENTER);
        lblPieLicenciaPerfil.setPadding(dp(6), dp(6), dp(6), 0);
        cardPerfilPrincipal.addView(lblPieLicenciaPerfil);

        contenidoPerfil.addView(cardPerfilPrincipal, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        vistaPerfilScroll.addView(contenidoPerfil);
        contenedorPaginasSwipe.addView(vistaPerfilScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        mainVertical.addView(contenedorPaginasSwipe, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        frameRoot.addView(mainVertical);

        // =========================================================================
        // BARRA FLOTANTE INFERIOR (IDÉNTICA CON ICONOS, CÁPSULA Y MODO GLASS)
        // =========================================================================
        contenedorBarraFlotante = new FrameLayout(this);
        contenedorBarraFlotante.setVisibility(View.GONE);
        contenedorBarraFlotante.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        imgFondoBlurGlass = new ImageView(this);
        imgFondoBlurGlass.setScaleType(ImageView.ScaleType.FIT_XY);
        imgFondoBlurGlass.setVisibility(View.GONE);
        contenedorBarraFlotante.addView(imgFondoBlurGlass, new FrameLayout.LayoutParams(
                dp(289), dp(42), Gravity.CENTER));

        barraFlotante = new LinearLayout(this);
        barraFlotante.setOrientation(LinearLayout.HORIZONTAL);
        barraFlotante.setGravity(Gravity.CENTER);
        barraFlotante.setPadding(dp(4), dp(3), dp(4), dp(3));
        barraFlotante.setBackground(fondoRedondeadoConBorde("#18181B", "#2E323B", 22, 1));

        indicadorDeslizanteBarra = new View(this);
        FrameLayout.LayoutParams lpInd = new FrameLayout.LayoutParams(dp(68), dp(36));
        lpInd.gravity = Gravity.CENTER_VERTICAL | Gravity.START;
        lpInd.leftMargin = dp(4);
        indicadorDeslizanteBarra.setLayoutParams(lpInd);
        contenedorBarraFlotante.addView(indicadorDeslizanteBarra);

        navBtnCuentas = new LinearLayout(this);
        navBtnCuentas.setOrientation(LinearLayout.VERTICAL);
        navBtnCuentas.setGravity(Gravity.CENTER);
        navBtnCuentas.setPadding(dp(3), dp(2), dp(3), dp(2));
        navIconCuentas = new ImageView(this);
        navTxtCuentas = crearTexto("Cuentas", "#FFFFFF", 9.5f, true);
        navTxtCuentas.setSingleLine(true);
        navTxtCuentas.setGravity(Gravity.CENTER);
        navBtnCuentas.addView(navIconCuentas, new LinearLayout.LayoutParams(dp(15), dp(15)));
        navBtnCuentas.addView(navTxtCuentas, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        navBtnCuentas.setOnClickListener(v -> cambiarPestanaInferior(0));

        navBtnHistorial = new LinearLayout(this);
        navBtnHistorial.setOrientation(LinearLayout.VERTICAL);
        navBtnHistorial.setGravity(Gravity.CENTER);
        navBtnHistorial.setPadding(dp(3), dp(2), dp(3), dp(2));
        navIconHistorial = new ImageView(this);
        navTxtHistorial = crearTexto("Historial", "#A1A1AA", 9.5f, true);
        navTxtHistorial.setSingleLine(true);
        navTxtHistorial.setGravity(Gravity.CENTER);
        navBtnHistorial.addView(navIconHistorial, new LinearLayout.LayoutParams(dp(15), dp(15)));
        navBtnHistorial.addView(navTxtHistorial, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        navBtnHistorial.setOnClickListener(v -> cambiarPestanaInferior(1));

        navBtnAjustes = new LinearLayout(this);
        navBtnAjustes.setOrientation(LinearLayout.VERTICAL);
        navBtnAjustes.setGravity(Gravity.CENTER);
        navBtnAjustes.setPadding(dp(3), dp(2), dp(3), dp(2));
        navIconAjustes = new ImageView(this);
        navTxtAjustes = crearTexto("Ajustes", "#A1A1AA", 9.5f, true);
        navTxtAjustes.setSingleLine(true);
        navTxtAjustes.setGravity(Gravity.CENTER);
        navBtnAjustes.addView(navIconAjustes, new LinearLayout.LayoutParams(dp(15), dp(15)));
        navBtnAjustes.addView(navTxtAjustes, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        navBtnAjustes.setOnClickListener(v -> cambiarPestanaInferior(2));

        navBtnPerfil = new LinearLayout(this);
        navBtnPerfil.setOrientation(LinearLayout.VERTICAL);
        navBtnPerfil.setGravity(Gravity.CENTER);
        navBtnPerfil.setPadding(dp(3), dp(2), dp(3), dp(2));
        navIconPerfil = new ImageView(this);
        navTxtPerfil = crearTexto("Perfil", "#A1A1AA", 9.5f, true);
        navTxtPerfil.setSingleLine(true);
        navTxtPerfil.setGravity(Gravity.CENTER);
        navBtnPerfil.addView(navIconPerfil, new LinearLayout.LayoutParams(dp(15), dp(15)));
        navBtnPerfil.addView(navTxtPerfil, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        navBtnPerfil.setOnClickListener(v -> cambiarPestanaInferior(3));

        barraFlotante.addView(navBtnCuentas, new LinearLayout.LayoutParams(dp(68), dp(36)));
        barraFlotante.addView(new View(this), new LinearLayout.LayoutParams(dp(3), dp(1)));
        barraFlotante.addView(navBtnHistorial, new LinearLayout.LayoutParams(dp(68), dp(36)));
        barraFlotante.addView(new View(this), new LinearLayout.LayoutParams(dp(3), dp(1)));
        barraFlotante.addView(navBtnAjustes, new LinearLayout.LayoutParams(dp(68), dp(36)));
        barraFlotante.addView(new View(this), new LinearLayout.LayoutParams(dp(3), dp(1)));
        barraFlotante.addView(navBtnPerfil, new LinearLayout.LayoutParams(dp(68), dp(36)));

        contenedorBarraFlotante.addView(barraFlotante, new FrameLayout.LayoutParams(
                dp(289), dp(42), Gravity.CENTER));

        FrameLayout.LayoutParams lpFloating = new FrameLayout.LayoutParams(
                dp(289), dp(42), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lpFloating.setMargins(0, 0, 0, dp(10));
        frameRoot.addView(contenedorBarraFlotante, lpFloating);

        // OVERLAY DE LOGIN DE LICENCIA
        loginClienteOverlay = construirOverlayLoginCliente();
        frameRoot.addView(loginClienteOverlay);

        // PANTALLA DE ENTRADA (SPLASH)
        LinearLayout splashOverlay = new LinearLayout(this);
        splashOverlay.setOrientation(LinearLayout.VERTICAL);
        splashOverlay.setGravity(Gravity.CENTER);
        splashOverlay.setBackgroundColor(Color.parseColor("#18181B"));
        splashOverlay.setClickable(true);
        splashOverlay.setElevation(dp(100));
        splashOverlay.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        WebView splashWebView = new WebView(this);
        splashWebView.setBackgroundColor(Color.parseColor("#18181B"));
        splashWebView.setVerticalScrollBarEnabled(false);
        splashWebView.setHorizontalScrollBarEnabled(false);
        splashWebView.getSettings().setJavaScriptEnabled(true);
        splashWebView.getSettings().setLoadsImagesAutomatically(true);

        String htmlSplash = "<!DOCTYPE html><html><head><meta name='viewport' content='width=device-width,initial-scale=1.0'>" +
                "<style>" +
                "html,body{margin:0;padding:0;width:100%;height:100%;display:flex;justify-content:center;align-items:center;background:#18181B;overflow:hidden;}" +
                "#wrap{position:relative;width:170px;height:170px;display:flex;justify-content:center;align-items:center;}" +
                "canvas{width:170px;height:170px;display:none;}" +
                "svg{width:145px;height:145px;}" +
                "@keyframes draw{0%{stroke-dashoffset:360;}50%{stroke-dashoffset:0;}100%{stroke-dashoffset:-360;}}" +
                ".p1{fill:none;stroke:#0095DB;stroke-width:4.5;stroke-linecap:round;stroke-dasharray:360;animation:draw 2.1s infinite ease-in-out;}" +
                ".p2{fill:none;stroke:#F9B218;stroke-width:4.5;stroke-linecap:round;stroke-dasharray:360;animation:draw 2.1s infinite ease-in-out 0.2s;}" +
                ".p3{fill:none;stroke:#E41E25;stroke-width:4.5;stroke-linecap:round;stroke-dasharray:360;animation:draw 2.1s infinite ease-in-out 0.4s;}" +
                "</style></head><body>" +
                "<div id='wrap'>" +
                "<img id='rawGif' crossorigin='anonymous' src='" + URL_GIF_LOADER + "' style='position:absolute;opacity:0.001;pointer-events:none;width:1px;height:1px;' />" +
                "<canvas id='cv' width='220' height='220'></canvas>" +
                "<svg id='fb' viewBox='0 0 256 256'>" +
                "<rect class='p2' x='98' y='42' width='140' height='86' rx='43' transform='rotate(-6 168 85)'/>" +
                "<path class='p1' d='M58,68 L134,64 A42,42 0 0,1 176,106 L176,192 A44,44 0 0,1 88,192 L88,150 L58,152 A42,42 0 0,1 16,110 A42,42 0 0,1 58,68 Z'/>" +
                "<rect class='p3' x='98' y='64' width='78' height='64' rx='30'/>" +
                "</svg>" +
                "</div>" +
                "<script>" +
                "var img = document.getElementById('rawGif');" +
                "var cv = document.getElementById('cv');" +
                "var fb = document.getElementById('fb');" +
                "var ctx = cv.getContext('2d', {willReadFrequently: true});" +
                "var active = false;" +
                "function renderFrame(){" +
                "  if(!active) return;" +
                "  try {" +
                "    ctx.clearRect(0,0,220,220);" +
                "    ctx.drawImage(img,0,0,220,220);" +
                "    var frame = ctx.getImageData(0,0,220,220);" +
                "    var d = frame.data;" +
                "    for(var i=0; i<d.length; i+=4){" +
                "      var r=d[i], g=d[i+1], b=d[i+2];" +
                "      var maxC = Math.max(r,g,b), minC = Math.min(r,g,b);" +
                "      if(r > 215 && g > 215 && b > 215 && (maxC - minC) < 28){" +
                "        d[i+3] = 0;" +
                "      } else if(r > 185 && g > 185 && b > 185 && (maxC - minC) < 20){" +
                "        d[i+3] = Math.max(0, 255 - ((r+g+b)/3));" +
                "      }" +
                "    }" +
                "    ctx.putImageData(frame,0,0);" +
                "    requestAnimationFrame(renderFrame);" +
                "  } catch(e) {" +
                "    cv.style.display='none'; fb.style.display='block'; active=false;" +
                "  }" +
                "}" +
                "img.onload = function(){" +
                "  try {" +
                "    ctx.drawImage(img,0,0,220,220);" +
                "    ctx.getImageData(0,0,1,1);" +
                "    fb.style.display='none'; cv.style.display='block'; active=true;" +
                "    requestAnimationFrame(renderFrame);" +
                "  } catch(e) {}" +
                "};" +
                "</script></body></html>";

        splashWebView.loadDataWithBaseURL("https://tesoroenlinea.bt.com.ve/", htmlSplash, "text/html", "UTF-8", null);
        splashOverlay.addView(splashWebView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        frameRoot.addView(splashOverlay);
        setContentView(frameRoot);

        handler.postDelayed(() -> {
            splashOverlay.animate()
                    .alpha(0f)
                    .setDuration(400)
                    .withEndAction(() -> {
                        splashOverlay.setVisibility(View.GONE);
                        splashWebView.destroy();
                        if (loginClienteOverlay.getVisibility() != View.VISIBLE) {
                            contenedorBarraFlotante.setVisibility(View.VISIBLE);
                            handler.postDelayed(this::actualizarEfectoBlurBarraGlass, 100);
                        }
                    })
                    .start();
        }, 2200);
    }

    // =========================================================================================
    // TEMAS, PESTAÑAS, MODO TURBO Y PERFIL
    // =========================================================================================
    private void cambiarTema(int nuevoTema) {
        temaActual = nuevoTema;
        prefs.edit().putInt("tema_app_v2", nuevoTema).apply();
        aplicarTemaVisual();
    }

    private boolean esRecursoPesadoBloqueable(String urlLower) {
        if (!modoTurboSinImagenes || urlLower == null) return false;
        String pathOnly = urlLower;
        int qIdx = pathOnly.indexOf('?');
        if (qIdx != -1) pathOnly = pathOnly.substring(0, qIdx);
        return pathOnly.endsWith(".png") || pathOnly.endsWith(".jpg") || pathOnly.endsWith(".jpeg")
                || pathOnly.endsWith(".gif") || pathOnly.endsWith(".webp") || pathOnly.endsWith(".svg")
                || pathOnly.endsWith(".ico") || pathOnly.endsWith(".woff") || pathOnly.endsWith(".woff2")
                || pathOnly.endsWith(".ttf") || pathOnly.endsWith(".otf") || pathOnly.endsWith(".eot")
                || pathOnly.endsWith(".mp3") || pathOnly.endsWith(".wav")
                || urlLower.contains("/sounds/") || urlLower.contains("/img/")
                || urlLower.contains("feather.min.js") || urlLower.contains("animate.min.css");
    }

    private void aplicarModoTurboEnWebViews() {
        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            SesionBot s = sesiones[i];
            if (s != null && s.webView != null) {
                try {
                    WebSettings ws = s.webView.getSettings();
                    ws.setBlockNetworkImage(modoTurboSinImagenes);
                    ws.setLoadsImagesAutomatically(!modoTurboSinImagenes);
                    s.webView.setWebViewClient(crearWebViewClientParaSesion(s, modoTurboSinImagenes));
                } catch (Exception ignored) {}
            }
        }
    }

    private WebViewClient crearWebViewClientParaSesion(final SesionBot sesion, final boolean conTurbo) {
        if (conTurbo) {
            return new WebViewClient() {
                @Override
                public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                    if (modoTurboSinImagenes && request != null && request.getUrl() != null) {
                        String uLower = request.getUrl().toString().toLowerCase(Locale.ROOT);
                        if (esRecursoPesadoBloqueable(uLower)) {
                            return new WebResourceResponse("text/plain", "UTF-8", new ByteArrayInputStream(new byte[0]));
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
                        mantenerPaginaQuietaSinError(view);
                    }
                }
            };
        }
        // WebViewClient nativo sin shouldInterceptRequest (idéntico al APK original para máxima velocidad)
        return new WebViewClient() {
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
                    mantenerPaginaQuietaSinError(view);
                }
            }
        };
    }

    private void refrescarDatosVistaPerfil() {
        if (lblNombrePerfil == null) return;
        String usr = prefs.getString("usr_licencia_activa_v3", LICENCIA_USUARIO_CLIENTE);
        String dev = prefs.getString("device_id_vinculado_v3", obtenerDeviceIdUnico());
        if (dev.equals("DESBLOQUEADO_MAESTRO") || dev.isEmpty()) {
            dev = obtenerDeviceIdUnico();
        }
        String fechaCreacion = prefs.getString("fecha_creacion_lic_v3", "Reciente");
        String ultimaCon = prefs.getString("ultima_conexion_lic_v3", "Hoy");
        int numCuentas = obtenerSesionesActivas().size();

        lblNombrePerfil.setText(usr);
        if (lblValorDevicePerfil != null) {
            lblValorDevicePerfil.setText(dev);
        }
        if (lblValorCuentasPerfil != null) {
            lblValorCuentasPerfil.setText(numCuentas + " / " + MAX_CUENTAS_SIMULTANEAS + " agregadas");
        }
        if (lblPieLicenciaPerfil != null) {
            lblPieLicenciaPerfil.setText(
                    "Licencia activa  •  Creada: " + fechaCreacion + "\nÚltima conexión: " + ultimaCon
            );
        }
    }

    private void aplicarTemaVisual() {
        String bgApp = colFondoApp();
        String bgCard = colFondoTarjeta();
        String bgSub = colFondoSubPanel();
        String borderCard = colBordeTarjeta();
        String txtPri = colTextoPrimario();
        String txtSec = colTextoSecundario();

        getWindow().setStatusBarColor(Color.parseColor(bgApp));
        getWindow().setNavigationBarColor(Color.parseColor(bgApp));
        if (frameRoot != null) frameRoot.setBackgroundColor(Color.parseColor(bgApp));
        if (mainVertical != null) mainVertical.setBackgroundColor(Color.parseColor(bgApp));

        if (lblTituloApp != null) lblTituloApp.setTextColor(Color.parseColor(txtPri));

        // Panel principal (Tab 0)
        if (panelControlContainer != null) {
            panelControlContainer.setBackground(fondoRedondeadoConBorde(bgCard, borderCard, 12, 1));
        }
        if (cardTiempos != null) {
            cardTiempos.setBackground(fondoRedondeado(bgSub, 9));
        }
        if (btnCuenta != null) {
            btnCuenta.setBackground(fondoRedondeado(bgSub, 8));
            btnCuenta.setTextColor(Color.parseColor(txtPri));
        }
        if (btnOjoPrivacidad != null) {
            btnOjoPrivacidad.setBackground(fondoRedondeado(bgSub, 8));
        }
        if (lblTRef != null) lblTRef.setTextColor(Color.parseColor(txtPri));
        if (lblTRel != null) lblTRel.setTextColor(Color.parseColor(txtPri));
        if (lblRefrescoVal != null) lblRefrescoVal.setTextColor(Color.parseColor(txtPri));
        if (lblReloginVal != null) lblReloginVal.setTextColor(Color.parseColor(txtPri));
        if (webViewContainer != null) {
            webViewContainer.setBackground(fondoRedondeadoConBorde(bgCard, borderCard, 10, 1));
        }
        if (barraPestanasMulti != null) {
            barraPestanasMulti.setBackgroundColor(Color.parseColor(bgCard));
        }
        if (chromeToolbar != null) {
            chromeToolbar.setBackground(fondoRedondeado(bgCard, 8));
        }
        if (omniboxPill != null) {
            omniboxPill.setBackground(fondoRedondeado(bgSub, 16));
        }
        if (edtUrlBar != null) {
            edtUrlBar.setTextColor(Color.parseColor(txtPri));
            edtUrlBar.setHintTextColor(Color.parseColor(txtSec));
        }
        if (btnChromeZoom != null) {
            btnChromeZoom.setBackground(fondoRedondeado(bgCard, 10));
        }
        if (btnChromeBack != null) {
            btnChromeBack.setImageDrawable(crearIconoVectorial("BACK", txtPri, 14));
            btnChromeBack.setBackground(fondoRedondeado(bgCard, 14));
        }
        if (btnChromeReload != null) {
            btnChromeReload.setImageDrawable(crearIconoVectorial("RELOAD", txtPri, 14));
            btnChromeReload.setBackground(fondoRedondeado(bgCard, 14));
        }
        if (btnChromeNet != null) {
            btnChromeNet.setImageDrawable(crearIconoVectorial("SIGNAL", txtPri, 14));
            btnChromeNet.setBackground(fondoRedondeado(bgCard, 14));
        }
        if (escenarioMultiWeb != null) {
            escenarioMultiWeb.setBackgroundColor(Color.parseColor(bgCard));
        }
        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            if (sesiones[i] != null && sesiones[i].barraCabeceraMini != null) {
                sesiones[i].barraCabeceraMini.setBackgroundColor(Color.parseColor(bgSub));
            }
            if (sesiones[i] != null && sesiones[i].btnMontoMini != null) {
                sesiones[i].btnMontoMini.setTextColor(Color.parseColor(temaActual == 2 ? "#15803D" : "#4ADE80"));
                sesiones[i].btnMontoMini.setBackground(fondoRedondeadoConBorde(
                        temaActual == 2 ? "#DCFCE7" : "#14532D",
                        temaActual == 2 ? "#16A34A" : "#22C55E",
                        6, 1));
            }
        }
        actualizarBordesSeleccionCuentas();
        actualizarTextoBotonUsuario();
        actualizarEstilosIndicadoresNeon();

        // Historial (Tab 1)
        if (lblHistBig != null) lblHistBig.setTextColor(Color.parseColor(txtPri));
        if (lblHistSub != null) lblHistSub.setTextColor(Color.parseColor(txtSec));
        if (btnLimpiarHist != null) {
            btnLimpiarHist.setBackground(fondoRedondeadoConBorde(bgSub, borderCard, 8, 1));
            btnLimpiarHist.setTextColor(Color.parseColor(txtPri));
        }
        if (scrollHistorialConsola != null) {
            scrollHistorialConsola.setBackground(fondoRedondeadoConBorde(colFondoConsola(), borderCard, 12, 1));
        }
        if (txtHistorialConsola != null) {
            txtHistorialConsola.setTextColor(Color.parseColor(temaActual == 2 ? "#0F172A" : (temaActual == 1 ? "#7DD3FC" : "#E4E4E7")));
        }
        if (lblTituloComprasExitosas != null) {
            lblTituloComprasExitosas.setTextColor(Color.parseColor(temaActual == 2 ? "#15803D" : "#4ADE80"));
        }
        if (lblSubComprasExitosas != null) {
            lblSubComprasExitosas.setTextColor(Color.parseColor(txtSec));
        }

        // Ajustes (Tab 2)
        if (lblAjustesBig != null) lblAjustesBig.setTextColor(Color.parseColor(txtPri));
        if (lblAjustesSub != null) lblAjustesSub.setTextColor(Color.parseColor(txtSec));
        if (cardTemaAjustes != null) cardTemaAjustes.setBackground(fondoRedondeadoConBorde(bgCard, borderCard, 16, 1));
        if (cardAlertasAjustes != null) cardAlertasAjustes.setBackground(fondoRedondeadoConBorde(bgCard, borderCard, 16, 1));
        if (lblSubTema != null) lblSubTema.setTextColor(Color.parseColor(txtPri));
        if (lblDescTema != null) lblDescTema.setTextColor(Color.parseColor(txtSec));
        if (lblSubAlertas != null) lblSubAlertas.setTextColor(Color.parseColor(txtPri));
        if (lblDescAlertas != null) lblDescAlertas.setTextColor(Color.parseColor(txtSec));

        String bgSubAj = (temaActual == 1) ? "#162C56" : (temaActual == 2 ? "#F8FAFC" : "#202227");
        if (panelBarraGlass != null) panelBarraGlass.setBackground(fondoRedondeadoConBorde(bgSubAj, borderCard, 14, 1));
        if (panelItemTurbo != null) panelItemTurbo.setBackground(fondoRedondeadoConBorde(bgSubAj, borderCard, 14, 1));
        if (panelItemOrd != null) panelItemOrd.setBackground(fondoRedondeadoConBorde(bgSubAj, borderCard, 14, 1));
        if (panelItemCompra != null) panelItemCompra.setBackground(fondoRedondeadoConBorde(bgSubAj, borderCard, 14, 1));
        if (panelItemVib != null) panelItemVib.setBackground(fondoRedondeadoConBorde(bgSubAj, borderCard, 14, 1));

        if (lblItemBarraGlass != null) lblItemBarraGlass.setTextColor(Color.parseColor(txtPri));
        if (lblDescItemBarraGlass != null) lblDescItemBarraGlass.setTextColor(Color.parseColor(txtSec));
        if (lblItemTurbo != null) lblItemTurbo.setTextColor(Color.parseColor(txtPri));
        if (lblDescItemTurbo != null) lblDescItemTurbo.setTextColor(Color.parseColor(txtSec));
        if (lblItemOrd != null) lblItemOrd.setTextColor(Color.parseColor(txtPri));
        if (lblDescItemOrd != null) lblDescItemOrd.setTextColor(Color.parseColor(txtSec));
        if (lblItemCompra != null) lblItemCompra.setTextColor(Color.parseColor(txtPri));
        if (lblDescItemCompra != null) lblDescItemCompra.setTextColor(Color.parseColor(txtSec));
        if (lblItemVib != null) lblItemVib.setTextColor(Color.parseColor(txtPri));
        if (lblDescItemVib != null) lblDescItemVib.setTextColor(Color.parseColor(txtSec));

        // Perfil (Tab 3)
        if (cardPerfilPrincipal != null) cardPerfilPrincipal.setBackground(fondoRedondeadoConBorde(bgCard, borderCard, 18, 1));
        if (lblNombrePerfil != null) lblNombrePerfil.setTextColor(Color.parseColor(txtPri));
        if (boxPerfilDevice != null) boxPerfilDevice.setBackground(fondoRedondeadoConBorde(bgSubAj, borderCard, 12, 1));
        if (boxPerfilCuentas != null) boxPerfilCuentas.setBackground(fondoRedondeadoConBorde(bgSubAj, borderCard, 12, 1));
        if (boxPerfilClave != null) boxPerfilClave.setBackground(fondoRedondeadoConBorde(bgSubAj, borderCard, 12, 1));
        if (lblValorClavePerfil != null) lblValorClavePerfil.setTextColor(Color.parseColor(txtPri));

        actualizarTarjetasPreviewTema();
        actualizarBotonesAjustes();
        actualizarEstiloBarraFlotante();
        actualizarEfectoBlurBarraGlass();
        reconstruirListaComprasExitosas();
        refrescarDatosVistaPerfil();
        if (pestanaInferiorActual == 1) {
            reconstruirFiltrosHistorial();
        }
    }

    private void actualizarTarjetasPreviewTema() {
        if (imgPrevOscuro == null) return;
        imgPrevOscuro.setImageBitmap(crearImagenPreviewTema(0, temaActual == 0));
        imgPrevZafiro.setImageBitmap(crearImagenPreviewTema(1, temaActual == 1));
        imgPrevClaro.setImageBitmap(crearImagenPreviewTema(2, temaActual == 2));

        if (panelBarraGlass != null) {
            View vImg = panelBarraGlass.findViewWithTag("IMG_GLASS_PREVIEW");
            if (vImg instanceof ImageView) {
                ((ImageView) vImg).setImageBitmap(crearImagenPreviewBarraGlass(barraGlassActiva));
            }
        }

        String bgSub = (temaActual == 1) ? "#162C56" : (temaActual == 2 ? "#F8FAFC" : "#202227");
        String borderInact = colBordeTarjeta();
        String txtPri = colTextoPrimario();
        String txtSec = colTextoSecundario();

        if (temaActual == 0) {
            cardPrevOscuro.setBackground(fondoRedondeadoConBorde("#1E1B4B", "#6366F1", 14, 2));
            txtPrevOscuro.setTextColor(Color.parseColor("#FFFFFF"));
        } else {
            cardPrevOscuro.setBackground(fondoRedondeadoConBorde(bgSub, borderInact, 14, 1));
            txtPrevOscuro.setTextColor(Color.parseColor(txtSec));
        }

        if (temaActual == 1) {
            cardPrevZafiro.setBackground(fondoRedondeadoConBorde("#172554", "#38BDF8", 14, 2));
            txtPrevZafiro.setTextColor(Color.parseColor("#38BDF8"));
        } else {
            cardPrevZafiro.setBackground(fondoRedondeadoConBorde(bgSub, borderInact, 14, 1));
            txtPrevZafiro.setTextColor(Color.parseColor(txtSec));
        }

        if (temaActual == 2) {
            cardPrevClaro.setBackground(fondoRedondeadoConBorde("#E0F2FE", "#0284C7", 14, 2));
            txtPrevClaro.setTextColor(Color.parseColor(txtPri));
        } else {
            cardPrevClaro.setBackground(fondoRedondeadoConBorde(bgSub, borderInact, 14, 1));
            txtPrevClaro.setTextColor(Color.parseColor(txtSec));
        }
    }

    private void actualizarBotonesAjustes() {
        configurarBotonInterruptor(btnToggleBarraGlass, barraGlassActiva);
        configurarBotonInterruptor(btnToggleTurbo, modoTurboSinImagenes);
        configurarBotonInterruptor(btnToggleOrd, alertaOrdinariaActiva);
        configurarBotonInterruptor(btnToggleCompra, alertaCompraActiva);
    }

    private void configurarBotonInterruptor(Button b, boolean activo) {
        if (b == null) return;
        if (activo) {
            b.setText("ACTIVADO");
            if (temaActual == 1) {
                b.setTextColor(Color.parseColor("#38BDF8"));
                b.setBackground(fondoRedondeadoConBorde("#1E3A8A", "#38BDF8", 10, 1));
            } else if (temaActual == 2) {
                b.setTextColor(Color.parseColor("#FFFFFF"));
                b.setBackground(fondoRedondeadoConBorde("#0284C7", "#0369A1", 10, 1));
            } else {
                b.setTextColor(Color.parseColor("#4ADE80"));
                b.setBackground(fondoRedondeadoConBorde("#14532D", "#22C55E", 10, 1));
            }
        } else {
            b.setText("DESACTIVADO");
            if (temaActual == 2) {
                b.setTextColor(Color.parseColor("#64748B"));
                b.setBackground(fondoRedondeadoConBorde("#E2E8F0", "#CBD5E1", 10, 1));
            } else {
                b.setTextColor(Color.parseColor("#FCA5A5"));
                b.setBackground(fondoRedondeadoConBorde("#450A0A", "#EF4444", 10, 1));
            }
        }
    }

    private void cambiarPestanaInferior(int nuevaPestana) {
        pestanaInferiorActual = Math.max(0, Math.min(3, nuevaPestana));
        velocidadScrollSuavizada = 0f;
        mostrarUOCultarBarraFlotante(false);

        if (vistaPrincipalCuentas != null) {
            vistaPrincipalCuentas.setTranslationX(0f);
            vistaPrincipalCuentas.setVisibility(pestanaInferiorActual == 0 ? View.VISIBLE : View.GONE);
        }
        if (vistaHistorialScroll != null) {
            vistaHistorialScroll.setTranslationX(0f);
            vistaHistorialScroll.setVisibility(pestanaInferiorActual == 1 ? View.VISIBLE : View.GONE);
        }
        if (vistaAjustesScroll != null) {
            vistaAjustesScroll.setTranslationX(0f);
            vistaAjustesScroll.setVisibility(pestanaInferiorActual == 2 ? View.VISIBLE : View.GONE);
        }
        if (vistaPerfilScroll != null) {
            vistaPerfilScroll.setTranslationX(0f);
            vistaPerfilScroll.setVisibility(pestanaInferiorActual == 3 ? View.VISIBLE : View.GONE);
        }

        if (badgeEstado != null) {
            badgeEstado.setVisibility(pestanaInferiorActual == 0 ? View.VISIBLE : View.GONE);
        }

        if (pestanaInferiorActual == 1) {
            reconstruirFiltrosHistorial();
            refrescarVistaHistorial();
            reconstruirListaComprasExitosas();
        } else if (pestanaInferiorActual == 3) {
            refrescarDatosVistaPerfil();
        }
        actualizarEstiloBarraFlotante();
        handler.postDelayed(this::actualizarEfectoBlurBarraGlass, 45);
    }

    private void actualizarEstiloBarraFlotante() {
        String bgCard = colFondoTarjeta();
        String borderCard = colBordeTarjeta();
        String txtInact = barraGlassActiva
                ? (temaActual == 2 ? "#334155" : "#CBD5E1")
                : colTextoSecundario();
        String acento = colAcentoTema();

        boolean enCuentas = (pestanaInferiorActual == 0);
        boolean enHist = (pestanaInferiorActual == 1);
        boolean enAjustes = (pestanaInferiorActual == 2);
        boolean enPerfil = (pestanaInferiorActual == 3);

        if (barraFlotante != null) {
            if (barraGlassActiva) {
                barraFlotante.setBackground(fondoCristalIphone(temaActual == 2));
                if (imgFondoBlurGlass != null) imgFondoBlurGlass.setVisibility(View.VISIBLE);
            } else {
                barraFlotante.setBackground(fondoRedondeadoConBorde(bgCard, borderCard, 22, 1));
                if (imgFondoBlurGlass != null) imgFondoBlurGlass.setVisibility(View.GONE);
            }
        }

        if (indicadorDeslizanteBarra != null) {
            indicadorDeslizanteBarra.setBackground(barraGlassActiva
                    ? fondoCapsulaActivaGlass(temaActual == 2)
                    : fondoRedondeado(acento, 16));
            indicadorDeslizanteBarra.animate()
                    .translationX(pestanaInferiorActual * dp(71))
                    .setDuration(190)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }

        navBtnCuentas.setBackgroundColor(Color.TRANSPARENT);
        navIconCuentas.setImageDrawable(crearIconoVectorial("USERS", enCuentas ? "#FFFFFF" : txtInact, 15));
        navTxtCuentas.setTextColor(Color.parseColor(enCuentas ? "#FFFFFF" : txtInact));

        navBtnHistorial.setBackgroundColor(Color.TRANSPARENT);
        navIconHistorial.setImageDrawable(crearIconoVectorial("HISTORY", enHist ? "#FFFFFF" : txtInact, 15));
        navTxtHistorial.setTextColor(Color.parseColor(enHist ? "#FFFFFF" : txtInact));

        navBtnAjustes.setBackgroundColor(Color.TRANSPARENT);
        navIconAjustes.setImageDrawable(crearIconoVectorial("SETTINGS", enAjustes ? "#FFFFFF" : txtInact, 15));
        navTxtAjustes.setTextColor(Color.parseColor(enAjustes ? "#FFFFFF" : txtInact));

        if (navBtnPerfil != null) {
            navBtnPerfil.setBackgroundColor(Color.TRANSPARENT);
            navIconPerfil.setImageDrawable(crearIconoVectorial("PROFILE", enPerfil ? "#FFFFFF" : txtInact, 15));
            navTxtPerfil.setTextColor(Color.parseColor(enPerfil ? "#FFFFFF" : txtInact));
        }
    }

    // =========================================================================================
    // INICIALIZACIÓN DE LOS 4 NAVEGADORES AISLADOS (CON BOTÓN DE MONTO POR CUENTA Y MODO TURBO)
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

            // Pequeño botón en la esquinita de cada cuenta para definir su monto de compra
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
            ws.setBlockNetworkLoads(false);
            ws.setTextZoom(nivelZoom);
            if (modoTurboSinImagenes) {
                ws.setBlockNetworkImage(true);
                ws.setLoadsImagesAutomatically(false);
            }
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

            wv.setWebViewClient(crearWebViewClientParaSesion(sesion, modoTurboSinImagenes));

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

            wv.loadUrl(URL_LOGIN);
        }

        edtUrlBar.setText(URL_LOGIN);
        reorganizarVistasNavegadores();
        log("[SISTEMA] Motor listo.");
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
        String acento = colAcentoTema();
        String bgSub = colFondoSubPanel();
        String txtSec = colTextoSecundario();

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
            ponerIconoYTexto(btnTabMosaico, crearIconoVectorial("GRID", slotEnfocado == -1 ? "#FFFFFF" : txtSec, 11), "Todas (" + cantActivas + ")");
            btnTabMosaico.setBackground(fondoRedondeado(slotEnfocado == -1 ? acento : bgSub, 6));
            btnTabMosaico.setTextColor(Color.parseColor(slotEnfocado == -1 ? "#FFFFFF" : txtSec));
        }

        for (int i = 0; i < MAX_CUENTAS_SIMULTANEAS; i++) {
            SesionBot s = sesiones[i];
            if (s == null || s.lblTituloMini == null) continue;
            boolean corriendo = s.estaCorriendo();
            Drawable dotNeon = crearCirculoNeon(corriendo, pulsoNeon, 9);
            String colorTextoPanel = corriendo ? "#4ADE80" : txtSec;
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
                s.btnTabSelector.setTextColor(Color.parseColor(slotEnfocado == i ? "#FFFFFF" : txtSec));
                s.btnTabSelector.setGravity(Gravity.CENTER);
                s.btnTabSelector.setVisibility(s.activa || (activas.isEmpty() && i == 0) ? View.VISIBLE : View.GONE);

                boolean tabSeleccionada = (slotEnfocado == i);
                if (tabSeleccionada) {
                    s.btnTabSelector.setBackground(fondoRedondeadoConBorde(temaActual == 2 ? "#0284C7" : "#1E293B", acento, 6, 1));
                } else {
                    s.btnTabSelector.setBackground(fondoRedondeado(bgSub, 6));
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

        // Si hay una cuenta marcada con el borde verde oscuro neón, DETENER opera solo sobre esa cuenta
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
                    LinearLayout.LayoutParams lpFull = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                    filaMosaicoSup.addView(s.tarjetaCompleta, lpFull);
                } else {
                    LinearLayout.LayoutParams lpBg = new LinearLayout.LayoutParams(1, 1);
                    filaMosaicoSup.addView(s.tarjetaCompleta, lpBg);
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
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(1), dp(1), dp(1), dp(1));
                filaMosaicoSup.addView(s.tarjetaCompleta, lp);
            }
        } else if (n == 3) {
            filaMosaicoSup.setVisibility(View.VISIBLE);
            filaMosaicoInf.setVisibility(View.VISIBLE);
            for (int i = 0; i < 2; i++) {
                SesionBot s = activas.get(i);
                s.barraCabeceraMini.setVisibility(View.VISIBLE);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(1), dp(1), dp(1), dp(1));
                filaMosaicoSup.addView(s.tarjetaCompleta, lp);
            }
            SesionBot s2 = activas.get(2);
            s2.barraCabeceraMini.setVisibility(View.VISIBLE);
            LinearLayout.LayoutParams lpInf = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            lpInf.setMargins(dp(1), dp(1), dp(1), dp(1));
            filaMosaicoInf.addView(s2.tarjetaCompleta, lpInf);
        } else {
            filaMosaicoSup.setVisibility(View.VISIBLE);
            filaMosaicoInf.setVisibility(View.VISIBLE);
            for (int i = 0; i < 2; i++) {
                SesionBot s = activas.get(i);
                s.barraCabeceraMini.setVisibility(View.VISIBLE);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(1), dp(1), dp(1), dp(1));
                filaMosaicoSup.addView(s.tarjetaCompleta, lp);
            }
            for (int i = 2; i < 4; i++) {
                SesionBot s = activas.get(i);
                s.barraCabeceraMini.setVisibility(View.VISIBLE);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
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
            handler.postDelayed(() -> iv.setBackground(fondoRedondeado(colFondoTarjeta(), 14)), 180);
            if (accion != null) accion.run();
        });
        return iv;
    }

    private void toggleBarraZoomChrome() {
        if (barraZoomDesplegable.getVisibility() == View.VISIBLE) {
            barraZoomDesplegable.setVisibility(View.GONE);
        } else {
            barraZoomDesplegable.setVisibility(View.VISIBLE);
        }
    }

    private void forzarRecargaCuentaSeleccionada() {
        if (!hayInternetDisponible()) {
            log("[RED] Sin internet en el telefono. Las paginas se mantienen quietas.");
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

    private void retrocederSesionIndividual(final SesionBot s) {
        if (s == null || s.webView == null) return;
        s.webView.stopLoading();
        if (s.webView.canGoBack()) {
            s.webView.goBack();
            logCuenta(s, "[NAV] Retrocediendo a la pagina anterior...");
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
        log("[ZOOM] Zoom ajustado a: " + nivelZoom + "%");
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

    // =========================================================================================
    // CONTROL DE RED INDIVIDUAL POR NAVEGADOR
    // =========================================================================================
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
                            if (sesiones[i].webView != null) {
                                sesiones[i].webView.stopLoading();
                            }
                        }
                        if (!avisoSinInternetMostrado) {
                            avisoSinInternetMostrado = true;
                            log("[RED] Internet desconectado. Cuentas en espera sin error.");
                        }
                    });
                }

                @Override
                public void onAvailable(Network network) {
                    runOnUiThread(() -> {
                        if (avisoSinInternetMostrado) {
                            avisoSinInternetMostrado = false;
                            log("[RED] Internet restablecido. Retomando vigilancia...");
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
        logCuenta(s, "[RED] Reiniciando conexion interna solo para esta cuenta...");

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
            logCuenta(s, "[RED] Conexion interna restablecida.");
        }, 1400);
    }

    private void mantenerPaginaQuietaSinError(WebView view) {
        try {
            view.stopLoading();
            if (view.canGoBack()) {
                view.goBack();
            }
        } catch (Exception ignored) {}
    }

    private void actualizarDistribucionAlturas() {
        LinearLayout.LayoutParams lpPanel = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpPanel.setMargins(dp(8), dp(2), dp(8), dp(4));
        panelControlContainer.setLayoutParams(lpPanel);

        // El navegador web ocupa todo el espacio disponible hasta justo encima de la barra flotante
        LinearLayout.LayoutParams lpWeb = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        lpWeb.setMargins(dp(8), dp(2), dp(8), dp(58));
        webViewContainer.setLayoutParams(lpWeb);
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

    // =========================================================================================
    // GESTIÓN DE CUENTAS ("X Cuentas Registradas") CON MONTO INDEPENDIENTE POR CUENTA
    // =========================================================================================
    private void togglePrivacidadUsuario() {
        usuarioOculto = !usuarioOculto;
        actualizarTextoBotonUsuario();
        actualizarEstilosIndicadoresNeon();
    }

    private void actualizarTextoBotonUsuario() {
        if (btnCuenta == null || btnOjoPrivacidad == null) return;
        ArrayList<SesionBot> activas = obtenerSesionesActivas();
        int n = activas.size();
        String textoCont;
        if (n == 0) {
            textoCont = "0 Cuentas Registradas";
        } else if (n == 1) {
            textoCont = "1 Cuenta Registrada";
        } else {
            textoCont = n + " Cuentas Registradas";
        }
        ponerIconoYTexto(btnCuenta, crearIconoVectorial("USERS", "#38BDF8", 14), textoCont);
        ponerIconoYTexto(btnOjoPrivacidad, crearIconoVectorial(usuarioOculto ? "EYE_OFF" : "EYE", colTextoPrimario(), 14), "");
        refrescarDatosVistaPerfil();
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
            sesiones[i].montoCompra = 500;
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
                    int mCuenta = d.optInt("monto", 500);
                    sesiones[slot].montoCompra = esMontoValido(mCuenta) ? mCuenta : 500;
                    slot++;
                }
            }
        }

        actualizarTextoBotonUsuario();
        reorganizarVistasNavegadores();
        if (pestanaInferiorActual == 1) {
            reconstruirFiltrosHistorial();
        }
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
                int montoInfo = (objC != null && esMontoValido(objC.optInt("monto", 500))) ? objC.optInt("monto", 500) : 500;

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
                btnMontoFila.setOnClickListener(v -> mostrarPopupMontoGenerico(usrKey, usrKey, montoInfo, (nuevoMonto) -> {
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
            while (keys.hasNext()) { listaNombres.add(keys.next()); }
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
        btnTipoDoc.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Tipo de Documento")
                    .setItems(tiposDocArray, (d, which) -> {
                        tipoSeleccionado[0] = tiposDocArray[which];
                        btnTipoDoc.setText(tipoSeleccionado[0] + " ▼");
                    }).show();
        });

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
                log("[SISTEMA] Cuenta eliminada: " + sel);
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
            String t = tipoSeleccionado[0];
            if (u.isEmpty() || c.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "Completa Cédula, Usuario y Contraseña", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                int montoPrevio = 500;
                JSONObject existente = cuentasObj.optJSONObject(u);
                if (existente != null && esMontoValido(existente.optInt("monto", 500))) {
                    montoPrevio = existente.optInt("monto", 500);
                }
                JSONObject nuevo = new JSONObject();
                nuevo.put("tipo_doc", t);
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
                    int montoPrevio = 500;
                    JSONObject existente = cuentasObj.optJSONObject(uPend);
                    if (existente != null && esMontoValido(existente.optInt("monto", 500))) {
                        montoPrevio = existente.optInt("monto", 500);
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
            log("[SISTEMA] Cuentas registradas listas: " + activasSeleccionadas.size());
            dialog.dismiss();
        });
        layout.addView(btnAplicar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42)));
        dialog.show();
    }

    // =========================================================================================
    // HISTORIAL DE CONSOLA Y COMPRAS EXITOSAS (PESTAÑA HISTORIAL)
    // =========================================================================================
    private void cargarComprasExitosasGuardadas() {
        listaComprasExitosas.clear();
        try {
            JSONArray arr = new JSONArray(prefs.getString("compras_exitosas_json", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) {
                    listaComprasExitosas.add(new RegistroCompraExitosa(
                            o.optString("usuario", ""), o.optString("cedula", ""),
                            o.optString("fechaHora", ""), o.optString("montoUsd", "500$"),
                            o.optString("tasaBcv", "--"), o.optString("codigoOp", "--")));
                }
            }
        } catch (Exception ignored) {}
        reconstruirListaComprasExitosas();
    }

    private void guardarComprasExitosasPrefs() {
        JSONArray arr = new JSONArray();
        for (RegistroCompraExitosa r : listaComprasExitosas) {
            try {
                JSONObject o = new JSONObject();
                o.put("usuario", r.usuario);
                o.put("cedula", r.cedula);
                o.put("fechaHora", r.fechaHora);
                o.put("montoUsd", r.montoUsd);
                o.put("tasaBcv", r.tasaBcv);
                o.put("codigoOp", r.codigoOperacion);
                arr.put(o);
            } catch (Exception ignored) {}
        }
        prefs.edit().putString("compras_exitosas_json", arr.toString()).apply();
    }

    private void registrarNuevaCompraExitosa(final SesionBot s, final String montoFinalStr, final String tasaStr, final String codigoStr) {
        final String fechaHora = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(new Date());
        runOnUiThread(() -> {
            listaComprasExitosas.add(0, new RegistroCompraExitosa(
                    s.usuario, s.tipoDoc + "-" + s.cedula, fechaHora, montoFinalStr,
                    (tasaStr == null || tasaStr.isEmpty()) ? s.ultimaTasaLeida : tasaStr,
                    (codigoStr == null || codigoStr.isEmpty()) ? s.ultimoCodigoOpLeido : codigoStr));
            if (listaComprasExitosas.size() > 60) listaComprasExitosas.remove(listaComprasExitosas.size() - 1);
            guardarComprasExitosasPrefs();
            reconstruirListaComprasExitosas();
        });
    }

    private void reconstruirListaComprasExitosas() {
        if (contenedorComprasExitosas == null) return;
        contenedorComprasExitosas.removeAllViews();
        String bgCard = colFondoTarjeta();
        String bgSub = colFondoSubPanel();
        String borderCard = colBordeTarjeta();
        String txtPri = colTextoPrimario();
        String txtSec = colTextoSecundario();

        if (listaComprasExitosas.isEmpty()) {
            TextView tvVacio = crearTexto("Aún no hay compras registradas en este dispositivo.", txtSec, 11.5f, false);
            tvVacio.setPadding(dp(14), dp(14), dp(14), dp(14));
            tvVacio.setBackground(fondoRedondeadoConBorde(bgCard, borderCard, 12, 1));
            contenedorComprasExitosas.addView(tvVacio);
            return;
        }

        for (final RegistroCompraExitosa item : listaComprasExitosas) {
            LinearLayout cardCompra = new LinearLayout(this);
            cardCompra.setOrientation(LinearLayout.VERTICAL);
            cardCompra.setPadding(dp(12), dp(10), dp(12), dp(10));
            cardCompra.setBackground(fondoRedondeadoConBorde(bgCard, "#22C55E", 12, 1));
            LinearLayout.LayoutParams lpC = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpC.setMargins(0, 0, 0, dp(8));

            LinearLayout fila1 = new LinearLayout(this);
            fila1.setOrientation(LinearLayout.HORIZONTAL);
            fila1.setGravity(Gravity.CENTER_VERTICAL);
            TextView tvUser = crearTexto(item.usuario + " (" + item.cedula + ")", "#4ADE80", 13f, true);
            TextView tvMonto = crearTexto(item.montoUsd, "#00FF66", 13.5f, true);
            fila1.addView(tvUser, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            fila1.addView(tvMonto);
            cardCompra.addView(fila1);

            TextView tvDetalles = crearTexto("Código Op: #" + item.codigoOperacion + "   •   Tasa BCV: " + item.tasaBcv + " Bs/$", txtPri, 11.5f, true);
            tvDetalles.setPadding(0, dp(4), 0, dp(2));
            cardCompra.addView(tvDetalles);

            LinearLayout filaInf = new LinearLayout(this);
            filaInf.setOrientation(LinearLayout.HORIZONTAL);
            filaInf.setGravity(Gravity.CENTER_VERTICAL);
            TextView tvFecha = crearTexto("Fecha: " + item.fechaHora + "  •  Estado: APROBADO", txtSec, 10.5f, false);
            Button btnCopiarComprobante = crearBoton("Copiar", bgSub, "#38BDF8", 10f, () -> {
                String resumen = "Compra Ordinaria Aprobada - Banco del Tesoro\nCuenta: " + item.usuario + " (" + item.cedula + ")\nMonto Pactado: " + item.montoUsd + "\nTasa BCV: " + item.tasaBcv + "\nCódigo Operación: #" + item.codigoOperacion + "\nEmisión: " + item.fechaHora;
                ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cb != null) {
                    cb.setPrimaryClip(ClipData.newPlainText("Comprobante BT", resumen));
                    Toast.makeText(this, "Comprobante copiado al portapapeles", Toast.LENGTH_SHORT).show();
                }
            });
            filaInf.addView(tvFecha, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            filaInf.addView(btnCopiarComprobante, new LinearLayout.LayoutParams(dp(68), dp(26)));
            cardCompra.addView(filaInf);
            contenedorComprasExitosas.addView(cardCompra, lpC);
        }
    }

    private void reconstruirFiltrosHistorial() {
        if (barraFiltrosHistorial == null) return;
        barraFiltrosHistorial.removeAllViews();
        String acento = colAcentoTema();
        String bgInact = colFondoSubPanel();
        String txtInact = colTextoSecundario();

        Button btnAll = crearBoton("TODAS", filtroHistorialSlot == -1 ? acento : bgInact,
                filtroHistorialSlot == -1 ? "#FFFFFF" : txtInact, 10f, () -> {
                    filtroHistorialSlot = -1;
                    reconstruirFiltrosHistorial();
                    refrescarVistaHistorial();
                });
        LinearLayout.LayoutParams lpF = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(28));
        lpF.setMargins(0, 0, dp(6), 0);
        btnAll.setPadding(dp(12), 0, dp(12), 0);
        barraFiltrosHistorial.addView(btnAll, lpF);

        for (SesionBot s : obtenerSesionesActivas()) {
            boolean sel = (filtroHistorialSlot == s.slotIndex);
            Button bUsr = crearBoton(s.nombreMostrado(), sel ? acento : bgInact, sel ? "#FFFFFF" : txtInact, 10f, () -> {
                filtroHistorialSlot = s.slotIndex;
                reconstruirFiltrosHistorial();
                refrescarVistaHistorial();
            });
            bUsr.setPadding(dp(12), 0, dp(12), 0);
            barraFiltrosHistorial.addView(bUsr, lpF);
        }
    }

    private void refrescarVistaHistorial() {
        if (txtHistorialConsola == null) return;
        StringBuilder sb = new StringBuilder();
        for (EntradaLog e : historialGlobalLogs) {
            if (filtroHistorialSlot == -1 || filtroHistorialSlot == e.slotIndex) {
                String nombre = (e.slotIndex >= 0 && e.slotIndex < MAX_CUENTAS_SIMULTANEAS)
                        ? sesiones[e.slotIndex].nombreMostrado()
                        : e.usuario;
                sb.append("[").append(e.hora).append("] [").append(nombre).append("] ").append(e.mensaje).append("\n");
            }
        }
        txtHistorialConsola.setText(sb.toString());
        if (scrollHistorialConsola != null) {
            scrollHistorialConsola.post(() -> scrollHistorialConsola.fullScroll(View.FOCUS_DOWN));
        }
    }

    private void log(String msg) {
        final String hora = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        final String limpio = msg.replaceAll("[\\uD800-\\uDBFF][\\uDC00-\\uDFFF]|[\\u2600-\\u27BF]", "").trim();
        runOnUiThread(() -> {
            historialGlobalLogs.add(new EntradaLog(-1, "SISTEMA", hora, limpio));
            if (historialGlobalLogs.size() > 500) historialGlobalLogs.remove(0);
            if (pestanaInferiorActual == 1 && filtroHistorialSlot == -1 && txtHistorialConsola != null) {
                txtHistorialConsola.append("[" + hora + "] [SISTEMA] " + limpio + "\n");
                scrollHistorialConsola.post(() -> scrollHistorialConsola.fullScroll(View.FOCUS_DOWN));
            }
        });
    }

    private void logCuenta(final SesionBot s, String msg) {
        final String hora = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        final String limpio = msg.replaceAll("[\\uD800-\\uDBFF][\\uDC00-\\uDFFF]|[\\u2600-\\u27BF]", "").trim();
        runOnUiThread(() -> {
            historialGlobalLogs.add(new EntradaLog(s.slotIndex, s.usuario, hora, limpio));
            if (historialGlobalLogs.size() > 500) historialGlobalLogs.remove(0);
            if (pestanaInferiorActual == 1 && (filtroHistorialSlot == -1 || filtroHistorialSlot == s.slotIndex) && txtHistorialConsola != null) {
                txtHistorialConsola.append("[" + hora + "] [" + s.nombreMostrado() + "] " + limpio + "\n");
                scrollHistorialConsola.post(() -> scrollHistorialConsola.fullScroll(View.FOCUS_DOWN));
            }
        });
    }

    // =========================================================================================
    // ESTADOS, ENCENDIDO Y DETENCIÓN SELECTIVA (POR BORDE VERDE NEÓN O GLOBAL)
    // =========================================================================================
    private void cambiarEstado(SesionBot s, EstadoBot nuevoEstado) {
        s.estadoActual = nuevoEstado;
        s.tiempoEstadoMs = System.currentTimeMillis();
        s.accionEnCurso = false;

        String txtEst = nombreCortoEstado(nuevoEstado);
        String colHex;
        if (nuevoEstado == EstadoBot.DETENIDO) {
            colHex = "#9CA3AF";
        } else if (nuevoEstado == EstadoBot.VIGILANDO || nuevoEstado == EstadoBot.COMPRANDO) {
            colHex = "#4ADE80";
        } else {
            colHex = "#38BDF8";
        }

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
            log("[ERROR] Registra y selecciona al menos 1 cuenta antes de iniciar.");
            mostrarPopupCuenta();
            return;
        }

        if (slotSeleccionadoBorde >= 0 && slotSeleccionadoBorde < MAX_CUENTAS_SIMULTANEAS && sesiones[slotSeleccionadoBorde].activa) {
            SesionBot s = sesiones[slotSeleccionadoBorde];
            slotInspeccionadoUrl = s.slotIndex;
            iniciarSesionIndividual(s);
            logCuenta(s, "[SISTEMA] Cuenta iniciada individualmente.");
        } else if (slotEnfocado >= 0 && slotEnfocado < MAX_CUENTAS_SIMULTANEAS && sesiones[slotEnfocado].activa) {
            SesionBot s = sesiones[slotEnfocado];
            slotInspeccionadoUrl = s.slotIndex;
            iniciarSesionIndividual(s);
            logCuenta(s, "[SISTEMA] Cuenta iniciada individualmente.");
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
            logCuenta(s, "[SISTEMA] Cuenta detenida individualmente. Las demas siguen operando.");
        } else {
            for (SesionBot s : activas) {
                detenerSesionIndividual(s);
            }
            lblReloginVal.setText(minutosRelogin + " min (--:--)");
            log("[SISTEMA] Todas las cuentas han sido detenidas.");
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
        if (s.webView != null) {
            s.webView.stopLoading();
        }
        actualizarBarraCargaDeSesion(s);
        cambiarEstado(s, EstadoBot.DETENIDO);
    }

    private void evaluarJS(SesionBot s, String script, ValueCallback<String> callback) {
        if (s == null || s.webView == null) return;
        s.webView.evaluateJavascript("(function() { try { " + script + " } catch(e) { return 'ERR:' + e.message; } })()", callback);
    }

    private void ocultarTecladoSuave() {
        try {
            View v = getCurrentFocus();
            if (v != null && (v instanceof WebView)) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
            }
        } catch (Exception ignored) {}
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

                for (SesionBot s : activas) {
                    aplicarZoomASesion(s);
                    if (internetOk && !s.microCortePropio) {
                        inspeccionarEstadoYUrlReal(s, s.estaCorriendo());
                    } else if (!internetOk) {
                        s.tiempoEstadoMs = System.currentTimeMillis();
                    }
                }

                if (hayAlgunaCuentaCorriendo()) {
                    verificarTiemposDeSesionIndependientes(activas);
                } else if (lblReloginVal != null) {
                    lblReloginVal.setText(minutosRelogin + " min (--:--)");
                }
                handler.postDelayed(this, 600);
            }
        }, 600);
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
                if (menorRestante == -1 || restante < menorRestante) {
                    menorRestante = restante;
                }
                if (transcurridoSeg >= totalSeg) {
                    logCuenta(s, "[SESION] Tiempo de sesion cumplido. Cerrando sesion en 1 intento...");
                    s.intentoLogout = 0;
                    cambiarEstado(s, EstadoBot.CERRANDO_SESION);
                }
            }
        }

        if (menorRestante >= 0) {
            long mins = menorRestante / 60;
            long secs = menorRestante % 60;
            lblReloginVal.setText(String.format(Locale.getDefault(), "%d min (%02d:%02d)", minutosRelogin, mins, secs));
        } else {
            lblReloginVal.setText(minutosRelogin + " min (--:--)");
        }
    }

    // =========================================================================================
    // MOTOR DE INSPECCIÓN Y MÁQUINA DE ESTADOS DEL BOT
    // =========================================================================================
    private void inspeccionarEstadoYUrlReal(final SesionBot sesion, final boolean ejecutarBot) {
        if (sesion == null || sesion.webView == null) return;
        final long ahora = System.currentTimeMillis();

        String jsInspector =
                "if(document.body){ document.body.style.zoom = '" + nivelZoom + "%'; }" +
                "var ready = (document.readyState === 'complete');" +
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
                "if (tablaIntLista) {" +
                "  realUrl = 'https://tesoroenlinea.bt.com.ve/int';" +
                "  if (window.location.pathname !== '/int') { try { history.replaceState(null, '', '/int'); } catch(e){} }" +
                "} else if (inicioListo) {" +
                "  if (window.location.pathname.indexOf('/lg') !== -1 || window.location.pathname === '/') {" +
                "    realUrl = 'https://tesoroenlinea.bt.com.ve/ini';" +
                "    try { history.replaceState(null, '', '/ini'); } catch(e){}" +
                "  }" +
                "} else if (visPass) {" +
                "  realUrl = 'https://tesoroenlinea.bt.com.ve/lg/cl';" +
                "  if (window.location.pathname !== '/lg/cl') { try { history.replaceState(null, '', '/lg/cl'); } catch(e){} }" +
                "} else if (visDoc) {" +
                "  realUrl = 'https://tesoroenlinea.bt.com.ve/lg';" +
                "  if (window.location.pathname !== '/lg') { try { history.replaceState(null, '', '/lg'); } catch(e){} }" +
                "}" +
                "var codTabla = ''; var tasaTabla = '';" +
                "try { var primeraFila = document.querySelector('table tbody tr'); if (primeraFila) { var celdas = primeraFila.querySelectorAll('td'); if (celdas.length >= 6) { codTabla = (celdas[0].innerText || '').trim(); tasaTabla = (celdas[5].innerText || '').trim(); } } } catch(e){}" +
                "var inconv = (bodyTxt.indexOf('presentando inconvenientes') !== -1 || bodyTxt.indexOf('no podemos procesar su solicitud') !== -1);" +
                "var exito = bodyTxt.indexOf('registrada exitosamente') !== -1;" +
                "var sinCupo = bodyTxt.indexOf('no hay asignación disponible') !== -1;" +
                "var sesionActivaErr = (bodyTxt.indexOf('sesión activa') !== -1 || bodyTxt.indexOf('sesion activa') !== -1 || bodyTxt.indexOf('posee una sesión') !== -1);" +
                "return JSON.stringify({" +
                "  url: realUrl," +
                "  ready: ready," +
                "  cargando: cargandoTxt," +
                "  doc: visDoc," +
                "  pass: visPass," +
                "  inicio: inicioListo," +
                "  tablaInt: tablaIntLista," +
                "  monto: visMonto," +
                "  ord: visOrd," +
                "  modalLogout: modalLogout," +
                "  logoutOk: !!window.__vbt_logout_ok," +
                "  csrf: csrfActual || ''," +
                "  codOp: codTabla || ''," +
                "  tasaBcv: tasaTabla || ''," +
                "  inconv: inconv, exito: exito, sinCupo: sinCupo, sesionActivaErr: sesionActivaErr" +
                "});";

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
                if (!liveUrl.isEmpty()) {
                    actualizarUrlDeSesion(sesion, liveUrl);
                }
                String csrfDet = st.optString("csrf", "");
                if (!csrfDet.isEmpty()) sesion.csrfTokenGuardado = csrfDet;
                String codOp = st.optString("codOp", "");
                if (!codOp.isEmpty()) sesion.ultimoCodigoOpLeido = codOp;
                String tasaBcv = st.optString("tasaBcv", "");
                if (!tasaBcv.isEmpty()) sesion.ultimaTasaLeida = tasaBcv;

                if (!ejecutarBot || !sesion.estaCorriendo()) return;

                boolean nav100 = !sesion.cargandoWeb && (sesion.progresoWeb >= 100);
                boolean ready = st.optBoolean("ready") && nav100;
                boolean cargando = st.optBoolean("cargando");

                procesarEstadoConDatos(
                        sesion,
                        ahora,
                        ready && !cargando,
                        st.optBoolean("doc"),
                        st.optBoolean("pass"),
                        st.optBoolean("inicio"),
                        st.optBoolean("tablaInt"),
                        st.optBoolean("monto"),
                        st.optBoolean("ord"),
                        st.optBoolean("logoutOk"),
                        st.optBoolean("inconv"),
                        st.optBoolean("exito"),
                        st.optBoolean("sinCupo"),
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
                    logCuenta(s, "[OK] Formulario detectado en pantalla. Estabilizando 2s...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_FORM);
                    return;
                }
                if (paginaCompleta && visInicioCompleto) {
                    s.tiempoInicioSesionMs = ahora;
                    logCuenta(s, "[OK] Pagina de inicio detectada. Estabilizando 2s...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_INICIO);
                    return;
                }
                if (paginaCompleta && visPass) {
                    logCuenta(s, "[OK] Pantalla de contrasena cargada. Estabilizando 2s...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_PASS);
                    return;
                }
                if (paginaCompleta && visDoc) {
                    logCuenta(s, "[OK] Login cargado completo. Esperando 2s para estabilizar...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_LOGIN);
                    return;
                }
                if (ahora - s.tiempoEstadoMs > 25000) {
                    s.tiempoEstadoMs = ahora;
                    logCuenta(s, "[INFO] Esperando carga completa del login...");
                    s.webView.stopLoading();
                    s.webView.loadUrl(URL_LOGIN);
                }
                break;

            case ESPERANDO_ESTABILIZAR_LOGIN:
                if (!visDoc) {
                    cambiarEstado(s, EstadoBot.CARGANDO_LOGIN);
                    return;
                }
                if (ahora - s.tiempoEstadoMs >= 2000) {
                    cambiarEstado(s, EstadoBot.ENVIANDO_FASE1);
                }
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
                            "      setTimeout(function(){ typeStr(el, str, i+1, cb); }, 35);" +
                            "    } else { el.dispatchEvent(new Event('change', {bubbles:true})); if(cb) cb(); }" +
                            "  }" +
                            "  typeStr(d, '" + cedSafe + "', 0, function() {" +
                            "    setTimeout(function() {" +
                            "      typeStr(u, '" + usrSafe + "', 0, function() {" +
                            "        setTimeout(function() { var btn = document.querySelector(\"button[type='submit'], .btn-primary\"); if(btn) btn.click(); }, 350);" +
                            "      });" +
                            "    }, 250);" +
                            "  });" +
                            "}";
                    evaluarJS(s, jsFase1, null);
                    cambiarEstado(s, EstadoBot.ESPERANDO_CARGA_PASS);
                }
                break;

            case ESPERANDO_CARGA_PASS:
                if (paginaCompleta && visPass) {
                    logCuenta(s, "[OK] Fase 2 cargada. Esperando 2s para estabilizar...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_PASS);
                    return;
                }
                if (ahora - s.tiempoEstadoMs > 18000 && paginaCompleta && visDoc) {
                    logCuenta(s, "[INFO] No avanzo a contrasena. Reintentando Fase 1...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_LOGIN);
                }
                break;

            case ESPERANDO_ESTABILIZAR_PASS:
                if (!visPass) {
                    cambiarEstado(s, EstadoBot.ESPERANDO_CARGA_PASS);
                    return;
                }
                if (ahora - s.tiempoEstadoMs >= 2000) {
                    cambiarEstado(s, EstadoBot.ENVIANDO_FASE2);
                }
                break;

            case ENVIANDO_FASE2:
                if (!s.accionEnCurso) {
                    s.accionEnCurso = true;
                    ocultarTecladoSuave();
                    logCuenta(s, "[FASE 2] Escribiendo Contrasena y enviando...");
                    String jsFase2 =
                            "if(document.activeElement && document.activeElement.blur){document.activeElement.blur();}" +
                            "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                            "var p = document.querySelector('#password');" +
                            "if(p) {" +
                            "  setter.call(p, '');" +
                            "  function typeStr(el, str, i, cb) {" +
                            "    if(i < str.length) {" +
                            "      setter.call(el, str.substring(0, i + 1)); el.dispatchEvent(new Event('input', {bubbles:true}));" +
                            "      setTimeout(function(){ typeStr(el, str, i+1, cb); }, 35);" +
                            "    } else { el.dispatchEvent(new Event('change', {bubbles:true})); if(cb) cb(); }" +
                            "  }" +
                            "  typeStr(p, '" + clvSafe + "', 0, function() {" +
                            "    setTimeout(function() { var btn = document.querySelector(\"button[type='submit'], .btn-primary\"); if(btn) btn.click(); }, 350);" +
                            "  });" +
                            "}";
                    evaluarJS(s, jsFase2, null);
                    logCuenta(s, "[INFO] Esperando carga de Inicio completa...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_CARGA_INICIO);
                }
                break;

            case ESPERANDO_CARGA_INICIO:
                if (paginaCompleta && visInicioCompleto) {
                    s.tiempoInicioSesionMs = ahora;
                    logCuenta(s, "[OK] Inicio cargado al 100%. Estabilizando 2s...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_INICIO);
                    return;
                }
                if (haySesionActivaErr) {
                    logCuenta(s, "[ALERTA] El banco indica sesion activa. Reintentando...");
                    s.tiempoEstadoMs = ahora;
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_LOGIN);
                    return;
                }
                if (ahora - s.tiempoEstadoMs > 10000 && paginaCompleta && visDoc) {
                    logCuenta(s, "[INFO] Regreso al login. Reintentando...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_LOGIN);
                }
                break;

            case ESPERANDO_ESTABILIZAR_INICIO:
                if (ahora - s.tiempoEstadoMs >= 2000) {
                    cambiarEstado(s, EstadoBot.NAVEGANDO_MENU);
                }
                break;

            case NAVEGANDO_MENU:
                if (paginaCompleta && visTablaInt) {
                    logCuenta(s, "[OK] Seccion de Intervencion cargada. Vigilando...");
                    cambiarEstado(s, EstadoBot.VIGILANDO);
                    return;
                }
                if (!s.accionEnCurso) {
                    s.accionEnCurso = true;
                    logCuenta(s, "[MENU] Abriendo Operaciones Divisas -> Intervencion...");
                    irAIntervencionJS(s);
                } else if (ahora - s.tiempoEstadoMs > 8000 && paginaCompleta) {
                    s.tiempoEstadoMs = ahora;
                    irAIntervencionJS(s);
                }
                break;

            case VIGILANDO:
                if (paginaCompleta && visDoc) {
                    logCuenta(s, "[SESION] Sesion cerrada detectada. Reingresando...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_LOGIN);
                    return;
                }
                if (paginaCompleta && visMonto) {
                    logCuenta(s, "[OK] Formulario detectado abierto. Estabilizando 2s...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_FORM);
                    return;
                }
                if (paginaCompleta && visOrd) {
                    logCuenta(s, "[ALERTA] BOTON ORDINARIA DETECTADO");
                    if (!yaAvisoApertura) {
                        yaAvisoApertura = true;
                        sonarAlertaOrdinaria();
                    }
                    logCuenta(s, "[ACCION] Intento 1: Dando clic en Ordinaria...");
                    clicarOrdinariaJS(s);
                    cambiarEstado(s, EstadoBot.ESPERANDO_FORM_INTENTO1);
                    return;
                }
                if (paginaCompleta && (ahora - s.tiempoEstadoMs >= intervaloRefresco * 1000L)) {
                    s.tiempoEstadoMs = ahora;
                    s.vueltaActual++;
                    logCuenta(s, "[Vuelta " + s.vueltaActual + "] Refrescando Intervencion...");
                    irAIntervencionJS(s);
                }
                break;

            case ESPERANDO_FORM_INTENTO1:
                if (paginaCompleta && visMonto && !hayInconv) {
                    logCuenta(s, "[OK] Formulario cargado en Intento 1. Estabilizando 2s...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_FORM);
                    return;
                }
                if (hayInconv || (paginaCompleta && ahora - s.tiempoEstadoMs > 4500)) {
                    logCuenta(s, "[AVISO] Error en Intento 1. Limpiando vista para Intento 2...");
                    irAIntervencionJS(s);
                    cambiarEstado(s, EstadoBot.LIMPIANDO_PANTALLA);
                }
                break;

            case LIMPIANDO_PANTALLA:
                if (paginaCompleta && visTablaInt && (ahora - s.tiempoEstadoMs >= 2500)) {
                    logCuenta(s, "[ACCION] Intento 2: Dando clic en Ordinaria...");
                    clicarOrdinariaJS(s);
                    cambiarEstado(s, EstadoBot.ESPERANDO_FORM_INTENTO2);
                } else if (ahora - s.tiempoEstadoMs > 10000) {
                    clicarOrdinariaJS(s);
                    cambiarEstado(s, EstadoBot.ESPERANDO_FORM_INTENTO2);
                }
                break;

            case ESPERANDO_FORM_INTENTO2:
                if (paginaCompleta && visMonto && !hayInconv) {
                    logCuenta(s, "[OK] Formulario cargado en Intento 2. Estabilizando 2s...");
                    sonarAlertaOrdinaria();
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_FORM);
                    return;
                }
                if (hayInconv || (paginaCompleta && ahora - s.tiempoEstadoMs > 5000)) {
                    logCuenta(s, "[ERROR] Ambos intentos fallaron. Cerrando sesion en 1 intento...");
                    s.intentoLogout = 0;
                    cambiarEstado(s, EstadoBot.CERRANDO_SESION);
                }
                break;

            case ESPERANDO_ESTABILIZAR_FORM:
                if (ahora - s.tiempoEstadoMs >= 2000) {
                    cambiarEstado(s, EstadoBot.LLENANDO_COMPRA);
                }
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

                    logCuenta(s, "[COMPRA] Rellenando formulario con monto " + montoFormateado + "...");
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
                            "      setTimeout(function(){ escribirPaso(idx + 1); }, 80);" +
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
                            "        }, 900);" +
                            "      }, 600);" +
                            "    }" +
                            "  }" +
                            "  setTimeout(function(){ escribirPaso(0); }, 250);" +
                            "}";
                    evaluarJS(s, jsCompra, null);
                    cambiarEstado(s, EstadoBot.COMPRANDO);
                }
                break;

            case COMPRANDO:
                if (hayExito) {
                    logCuenta(s, "[EXITO] ORDEN REGISTRADA CON EXITO (" + s.montoCompra + "$)");
                    registrarNuevaCompraExitosa(s, s.montoCompra + ".00$", s.ultimaTasaLeida, s.ultimoCodigoOpLeido);
                    sonarAlertaCompraExitosa();
                    s.compraCompletada = true;
                    s.corriendo = false;
                    cambiarEstado(s, EstadoBot.DETENIDO);
                    verificarSiTodasCompraron();
                    return;
                }
                if (haySinCupo) {
                    logCuenta(s, "[AVISO] Sin asignacion disponible en este intento.");
                    cambiarEstado(s, EstadoBot.VIGILANDO);
                    return;
                }
                if (hayInconv) {
                    logCuenta(s, "[AVISO] El banco indico inconvenientes. Reintentando...");
                    cambiarEstado(s, EstadoBot.ESPERANDO_ESTABILIZAR_FORM);
                    return;
                }
                if (ahora - s.tiempoEstadoMs > 10000) {
                    logCuenta(s, "[OK] Orden procesada. Retomando vigilancia...");
                    sonarAlertaCompraExitosa();
                    cambiarEstado(s, EstadoBot.VIGILANDO);
                }
                break;

            // CIERRE DE SESIÓN EN UN SOLO INTENTO (DIRECTO AL ENDPOINT /logout)
            case CERRANDO_SESION:
                if (logoutOk || (paginaCompleta && (visDoc || visPass))) {
                    evaluarJS(s, "window.__vbt_logout_ok = false;", null);
                    logCuenta(s, "[SESION] Sesion cerrada en 1 intento. Reingresando...");
                    if (!visDoc) {
                        s.webView.loadUrl(URL_LOGIN);
                    }
                    cambiarEstado(s, EstadoBot.CARGANDO_LOGIN);
                    return;
                }
                if (!s.accionEnCurso) {
                    s.accionEnCurso = true;
                    s.intentoLogout = 1;
                    s.tiempoEstadoMs = ahora;
                    logCuenta(s, "[SESION] Cerrando sesion en 1 intento...");
                    ejecutarScriptLogoutDirecto(s);
                } else if (ahora - s.tiempoEstadoMs > 2500) {
                    s.tiempoEstadoMs = ahora;
                    s.webView.loadUrl(URL_LOGIN);
                    cambiarEstado(s, EstadoBot.CARGANDO_LOGIN);
                }
                break;

            case REINICIANDO_RED:
                if (!s.microCortePropio && (ahora - s.tiempoEstadoMs >= 1600)) {
                    cambiarEstado(s, EstadoBot.CERRANDO_SESION);
                }
                break;
        }
    }

    private void verificarSiTodasCompraron() {
        for (SesionBot s : obtenerSesionesActivas()) {
            if (!s.compraCompletada) return;
        }
        log("[EXITO] TODAS LAS CUENTAS REGISTRADAS COMPRARON CON EXITO");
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
                "  try { history.replaceState(null, '', '/int'); } catch(e){}" +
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
                "    try { history.replaceState(null, '', '/int'); } catch(e){}" +
                "  }, 650);" +
                "}";
        evaluarJS(s, jsMenu, null);
    }
}
