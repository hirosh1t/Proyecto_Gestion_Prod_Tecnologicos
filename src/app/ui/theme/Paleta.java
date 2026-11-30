package app.ui.theme;

import java.util.Map;

final class Paleta {

    static final Map<String, String> COMUN = Map.ofEntries(
            Map.entry("@accentColor", "#047857"),
            Map.entry("app.accent", "#047857"),
            Map.entry("app.accentHover", "#065f46"),
            Map.entry("app.sidebarHover", "#1e293b"),
            Map.entry("app.sidebarText", "#cbd5e1"),
            Map.entry("app.sidebarMuted", "#94a3b8"),
            Map.entry("app.sidebarHighlight", "#34d399"),
            Map.entry("Component.arc", "10"),
            Map.entry("Button.arc", "10"),
            Map.entry("TextComponent.arc", "10"),
            Map.entry("CheckBox.arc", "6"),
            Map.entry("Component.focusWidth", "2"),
            Map.entry("Component.innerFocusWidth", "0"),
            Map.entry("Button.margin", "7,14,7,14"),
            Map.entry("TextField.margin", "7,10,7,10"),
            Map.entry("PasswordField.margin", "7,10,7,10"),
            Map.entry("PasswordField.showRevealButton", "true"),
            Map.entry("ComboBox.padding", "6,8,6,8"),
            Map.entry("Spinner.padding", "6,8,6,8"),
            Map.entry("ScrollBar.width", "12"),
            Map.entry("ScrollBar.thumbArc", "999"),
            Map.entry("ScrollBar.thumbInsets", "2,2,2,2"),
            Map.entry("Table.rowHeight", "34"),
            Map.entry("Table.showHorizontalLines", "true"),
            Map.entry("TableHeader.height", "38"),
            Map.entry("TabbedPane.tabHeight", "40"),
            Map.entry("TitlePane.unifiedBackground", "true"));

    static final Map<String, String> CLARA = Map.ofEntries(
            Map.entry("@background", "#f8fafc"),
            Map.entry("app.sidebar", "#0f172a"),
            Map.entry("app.surface", "#ffffff"),
            Map.entry("Table.background", "#ffffff"),
            Map.entry("TableHeader.background", "#ffffff"),
            Map.entry("TabbedPane.background", "#ffffff"),
            Map.entry("app.muted", "#475569"),
            Map.entry("app.border", "#e2e8f0"),
            Map.entry("app.accentText", "#047857"),
            Map.entry("app.successBackground", "#ecfdf5"),
            Map.entry("app.successText", "#065f46"),
            Map.entry("app.warningBackground", "#fef3c7"),
            Map.entry("app.warningText", "#92400e"),
            Map.entry("app.errorBackground", "#fef2f2"),
            Map.entry("app.errorText", "#b91c1c"),
            Map.entry("app.infoBackground", "#eff6ff"),
            Map.entry("app.infoText", "#1d4ed8"),
            Map.entry("app.neutralBackground", "#f1f5f9"),
            Map.entry("app.neutralText", "#334155"));

    static final Map<String, String> OSCURA = Map.ofEntries(
            Map.entry("@background", "#111827"),
            Map.entry("@foreground", "#e5e7eb"),
            Map.entry("app.sidebar", "#0b1120"),
            Map.entry("app.surface", "#1f2937"),
            Map.entry("Table.background", "#1f2937"),
            Map.entry("TableHeader.background", "#1f2937"),
            Map.entry("TabbedPane.background", "#1f2937"),
            Map.entry("app.muted", "#9ca3af"),
            Map.entry("app.border", "#374151"),
            Map.entry("app.accentText", "#34d399"),
            Map.entry("app.successBackground", "#064e3b"),
            Map.entry("app.successText", "#a7f3d0"),
            Map.entry("app.warningBackground", "#451a03"),
            Map.entry("app.warningText", "#fde68a"),
            Map.entry("app.errorBackground", "#450a0a"),
            Map.entry("app.errorText", "#fecaca"),
            Map.entry("app.infoBackground", "#172554"),
            Map.entry("app.infoText", "#bfdbfe"),
            Map.entry("app.neutralBackground", "#374151"),
            Map.entry("app.neutralText", "#e5e7eb"));

    private Paleta() {
    }
}
