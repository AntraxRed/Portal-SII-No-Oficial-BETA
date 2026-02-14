package com.example.pruebaanuncios1

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.*
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

class MainActivity : AppCompatActivity() {

    private lateinit var myWebView: WebView
    private lateinit var scrollViewMenu: ScrollView
    private lateinit var switchModoPC: SwitchCompat
    private lateinit var btnVerCalificaciones: Button

    private val PREFS_NAME = "MisNotasSII"
    private val KEY_MATERIAS = "lista_materias"

    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null

    private val fileUploadLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val results = WebChromeClient.FileChooserParams.parseResult(
                    result.resultCode,
                    result.data
                )
                fileUploadCallback?.onReceiveValue(results)
            } else {
                fileUploadCallback?.onReceiveValue(null)
            }
            fileUploadCallback = null
        }

    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // --- ADS ---
        MobileAds.initialize(this) {}
        findViewById<AdView>(R.id.adViewTop).loadAd(AdRequest.Builder().build())
        findViewById<AdView>(R.id.adViewBottom).loadAd(AdRequest.Builder().build())

        // --- UI ---
        scrollViewMenu = findViewById(R.id.scrollViewMenu)
        myWebView = findViewById(R.id.myWebView)
        switchModoPC = findViewById(R.id.switchModoPC)
        btnVerCalificaciones = findViewById(R.id.btnVerCalificaciones)

        val btnSII = findViewById<Button>(R.id.btnSII)
        val btnModalidad = findViewById<Button>(R.id.btnModalidad)
        val btnNotas = findViewById<Button>(R.id.btnNotas)
        val btnHorario = findViewById<Button>(R.id.btnHorario)
        val btnAgenda = findViewById<Button>(R.id.btnAgenda)

        // --- CONFIG WEBVIEW ---
        val settings = myWebView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.setSupportZoom(true)
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = false
        settings.loadsImagesAutomatically = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

        myWebView.addJavascriptInterface(WebAppInterface(this), "Android")

        myWebView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)

                // --- MODO ESCRITORIO ---
                if (switchModoPC.isChecked) {
                    val jsViewport = """
                        (function(){
                            var meta = document.querySelector('meta[name=viewport]');
                            if(meta){
                                meta.setAttribute('content','width=1024, initial-scale=1.0');
                            } else {
                                var m = document.createElement('meta');
                                m.name = 'viewport';
                                m.content = 'width=1024, initial-scale=1.0';
                                document.head.appendChild(m);
                            }
                        })();
                    """.trimIndent()
                    view?.evaluateJavascript(jsViewport, null)
                }

                // --- ESPERA PARA QUE PRIMEFACES TERMINE ---
                view?.postDelayed({

                    val jsEspia = """
                        (function() {
                            try {
                                var datos = [];
                                var paneles = document.querySelectorAll('.ui-accordion-content');

                                function limpiarNota(texto) {
                                    if (!texto) return "-";
                                    texto = texto.trim();

                                    if (texto.includes("NA") || texto.toLowerCase().includes("sin acreditar")) 
                                        return "NA";

                                    var match = texto.match(/(\d+(\.\d+)?)/);
                                    if (match) {
                                        var num = parseFloat(match[0]);
                                        if (num >= 0 && num <= 10) {
                                            return num.toString();
                                        }
                                    }
                                    return "-";
                                }

                                for (var p = 0; p < paneles.length; p++) {

                                    var panel = paneles[p];
                                    var header = panel.previousElementSibling;
                                    var nombrePeriodo = header ? header.innerText.trim() : "Periodo Escolar";

                                    var filas = panel.querySelectorAll('tbody tr');

                                    for (var i = 0; i < filas.length; i++) {

                                        var fila = filas[i];
                                        var celdas = fila.querySelectorAll('td');

                                        if (celdas.length > 3) {

                                            var nombre = celdas[0].innerText.trim();
                                            var profesor = celdas[1].innerText.trim();
                                            var promedio = celdas[celdas.length - 1].innerText.trim();

                                            var unidades = [];

                                            // 🔥 DETECCIÓN DINÁMICA DE UNIDADES
                                            for (var u = 2; u < celdas.length - 1; u++) {

                                                var notaTexto = celdas[u].innerText.trim();
                                                var notaLimpia = limpiarNota(notaTexto);

                                                if (notaLimpia !== "-") {
                                                    unidades.push(notaLimpia);
                                                }
                                            }

                                            if (unidades.length === 0) {
                                                unidades.push("-");
                                            }

                                            datos.push({
                                                nombre: nombre,
                                                profesor: profesor,
                                                promedio: promedio,
                                                periodo: nombrePeriodo,
                                                unidades: unidades
                                            });
                                        }
                                    }
                                }

                                if (datos.length > 0) {
                                    window.Android.guardarCalificaciones(JSON.stringify(datos));
                                }

                            } catch(e) {
                                console.log("Error extraccion: " + e);
                            }
                        })();
                    """.trimIndent()

                    view?.evaluateJavascript(jsEspia, null)

                }, 1500) // espera 1.5 segundos
            }
        }

        // --- FILE UPLOAD ---
        myWebView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {

                fileUploadCallback = filePathCallback
                val intent = fileChooserParams?.createIntent()

                return try {
                    fileUploadLauncher.launch(intent)
                    true
                } catch (e: Exception) {
                    fileUploadCallback = null
                    false
                }
            }
        }

        fun configurarModoNavegador(usarPC: Boolean) {
            if (usarPC) {
                settings.userAgentString =
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36"
            } else {
                settings.userAgentString = WebSettings.getDefaultUserAgent(this)
            }
            myWebView.reload()
        }

        // --- BOTONES ---
        btnVerCalificaciones.setOnClickListener {
            startActivity(Intent(this, CalificacionesActivity::class.java))
        }

        btnSII.setOnClickListener {
            scrollViewMenu.visibility = View.GONE
            myWebView.visibility = View.VISIBLE
            configurarModoNavegador(switchModoPC.isChecked)
            myWebView.loadUrl("http://siip.utxj.edu.mx/sii2")
        }

        btnModalidad.setOnClickListener {
            scrollViewMenu.visibility = View.GONE
            myWebView.visibility = View.VISIBLE
            configurarModoNavegador(switchModoPC.isChecked)
            myWebView.loadUrl("https://mmixta.dgutyp.mx/")
        }

        btnNotas.setOnClickListener {
            startActivity(Intent(this, NotesActivity::class.java))
        }

        btnHorario.setOnClickListener {
            startActivity(Intent(this, ScheduleActivity::class.java))
        }

        btnAgenda.setOnClickListener {
            startActivity(Intent(this, AgendaActivity::class.java))
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (myWebView.visibility == View.VISIBLE) {
                    if (myWebView.canGoBack()) {
                        myWebView.goBack()
                    } else {
                        myWebView.visibility = View.GONE
                        scrollViewMenu.visibility = View.VISIBLE
                        myWebView.loadUrl("about:blank")
                    }
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    inner class WebAppInterface(private val context: Context) {
        @JavascriptInterface
        fun guardarCalificaciones(jsonString: String) {
            val sharedPref = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            sharedPref.edit().putString(KEY_MATERIAS, jsonString).apply()

            runOnUiThread {
                Toast.makeText(context, "✅ Calificaciones actualizadas", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
