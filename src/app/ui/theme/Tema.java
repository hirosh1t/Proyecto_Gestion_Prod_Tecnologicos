package app.ui.theme;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.UIManager;
import java.awt.Font;
import java.util.HashMap;
import java.util.Map;
import java.util.prefs.Preferences;

public final class Tema {

    private static final String PREFERENCIA_OSCURO = "temaOscuro";
    private static final Preferences PREFERENCIAS = Preferences.userNodeForPackage(Tema.class);

    private static boolean oscuro;

    private Tema() {
    }

    public static void instalar() {
        oscuro = PREFERENCIAS.getBoolean(PREFERENCIA_OSCURO, false);
        JFrame.setDefaultLookAndFeelDecorated(true);
        JDialog.setDefaultLookAndFeelDecorated(true);
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
        aplicar();
    }

    public static void alternar() {
        FlatAnimatedLafChange.showSnapshot();
        oscuro = !oscuro;
        PREFERENCIAS.putBoolean(PREFERENCIA_OSCURO, oscuro);
        aplicar();
        FlatLaf.updateUI();
        FlatAnimatedLafChange.hideSnapshotWithAnimation();
    }

    public static boolean esOscuro() {
        return oscuro;
    }

    private static void aplicar() {
        Map<String, String> valores = new HashMap<>(Paleta.COMUN);
        valores.putAll(oscuro ? Paleta.OSCURA : Paleta.CLARA);
        FlatLaf.setGlobalExtraDefaults(valores);
        if (oscuro) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }
    }
}
