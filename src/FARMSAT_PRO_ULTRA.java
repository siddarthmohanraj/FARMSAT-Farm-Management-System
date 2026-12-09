// ╔══════════════════════════════════════════════════════════════════════════╗
// ║          FARMSAT PRO ULTRA  v2.3.1-TECHNOVANZA                               ║
// ║          Precision Agriculture & Farm Operations Command Centre          ║
// ║          ─────────────────────────────────────────────────────          ║
// ║          Features:                                                      ║
// ║            • Original inventory, analytics, reports and IDS modules     ║
// ║            • Field Intelligence workspace with 17 lazy-loaded areas     ║
// ║            • Java2D perspective field visualisation                     ║
// ║            • Soil, crop, irrigation and sensor analytics                 ║
// ║            • Satellite-index calculations with demo/source disclaimers  ║
// ║            • Local weather trend and risk assessments                   ║
// ║            • Tasks, harvest, scouting, equipment and crop rotation       ║
// ║            • Undo / Redo, achievements, CSV and HTML reports             ║
// ║            • Autosave, keyboard shortcuts and local persistence         ║
// ║                                                                         ║
// ║          COMPILER: IntelliJ IDEA (JetBrains)                           ║
// ║          LANGUAGE: Java 8+   NO external libraries                      ║
// ║          NO JavaFX.  Standard javax.swing + java.awt only.              ║
// ╚══════════════════════════════════════════════════════════════════════════╝

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.*;
import java.util.*;
import java.util.List;
import java.util.regex.*;

// ─────────────────────────────────────────────────────────────────────────────
//  Suppress unchecked / serial warnings throughout this file for cleanliness
// ─────────────────────────────────────────────────────────────────────────────
@SuppressWarnings({"unchecked","serial","rawtypes"})
public class FARMSAT_PRO_ULTRA {

    // ═══════════════════════════════════════════════════════════════════════
    //  ENGINE FLAGS  –  Enable hardware-accelerated rendering pipeline
    // ═══════════════════════════════════════════════════════════════════════
    static {
        // Let Java2D select the rendering pipeline supported by the current GPU/driver.
        // Forcing OpenGL/VRAM flags can cause fallback rendering or stutter on some laptops.
        RepaintManager.currentManager(null).setDoubleBufferingEnabled(true);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  APPLICATION CONSTANTS
    // ═══════════════════════════════════════════════════════════════════════
    static final String APP_NAME = "FARMSAT PRO ULTRA";
    static final String VERSION = "2.3.1-TECHNOVANZA";
    static final String DATA_FILE = "farmsat_inventory.dat";
    static final String SETTINGS = "local_config.properties";
    static final String IDS_LOG = "farmsat_ids.log";
    static final int WINDOW_W = 1580;
    static final int WINDOW_H = 960;
    static final int NAV_WIDTH = 245;
    static final int HEADER_H = 72;
    static final int BOTTOM_H = 160;

    // ═══════════════════════════════════════════════════════════════════════
    //  THEME SYSTEM  –  4 built-in colour palettes
    // ═══════════════════════════════════════════════════════════════════════
    enum Theme {
        DARK_PURPLE(
                new Color(10, 16, 19),      // bg — deep botanical slate
                new Color(19, 29, 31),      // panel
                new Color(135, 219, 174),  // primary accent / mint
                new Color(230, 119, 111),  // alarm
                new Color(110, 175, 225),  // weather
                new Color(110, 82, 54),    // soil / dirt
                new Color(92, 157, 105),   // grass
                new Color(237, 245, 238),  // text
                new Color(151, 174, 165),  // subText
                new Color(59, 87, 72),     // border
                new Color(14, 23, 24)     // headerBg
        ),
        NEON(
                new Color(10, 10, 18),
                new Color(20, 20, 30),
                new Color(0, 255, 180),
                new Color(255, 70, 130),
                new Color(70, 190, 255),
                new Color(120, 70, 20),
                new Color(40, 200, 120),
                Color.WHITE,
                new Color(190, 255, 240),
                new Color(0, 180, 140),
                new Color(15, 15, 25)
        ),
        EARTHY(
                new Color(24, 21, 18),
                new Color(38, 33, 27),
                new Color(140, 220, 120),
                new Color(220, 90, 70),
                new Color(100, 160, 200),
                new Color(110, 75, 45),
                new Color(90, 160, 90),
                new Color(240, 235, 225),
                new Color(210, 205, 195),
                new Color(100, 80, 50),
                new Color(30, 25, 20)
        ),
        MIDNIGHT(
                new Color(4, 4, 12),
                new Color(10, 10, 28),
                new Color(100, 200, 255),
                new Color(255, 80, 80),
                new Color(60, 140, 240),
                new Color(80, 55, 30),
                new Color(50, 150, 80),
                new Color(220, 230, 255),
                new Color(140, 160, 210),
                new Color(60, 80, 160),
                new Color(6, 6, 18)
        );

        final Color bg, panel, neon, alarm, weather;
        final Color dirt, grass, text, subText, border, headerBg;

        Theme(Color bg, Color panel, Color neon, Color alarm, Color weather,
              Color dirt, Color grass, Color text, Color subText,
              Color border, Color headerBg) {
            this.bg = bg;
            this.panel = panel;
            this.neon = neon;
            this.alarm = alarm;
            this.weather = weather;
            this.dirt = dirt;
            this.grass = grass;
            this.text = text;
            this.subText = subText;
            this.border = border;
            this.headerBg = headerBg;
        }
    }

    // Active theme – starts as DARK_PURPLE, user can switch in Settings
    static Theme THEME = Theme.DARK_PURPLE;

    // ═══════════════════════════════════════════════════════════════════════
    //  FONT DECLARATIONS
    // ═══════════════════════════════════════════════════════════════════════
    static Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 16);
    static Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 16);
    static Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 28);
    static Font MONO_FONT = new Font("Consolas", Font.PLAIN, 14);
    static Font MONO_BOLD = new Font("Consolas", Font.BOLD, 14);
    static Font IMPACT_FONT = new Font("Impact", Font.BOLD, 38);
    static Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    static Font EMOJI_FONT = new Font("Segoe UI Emoji", Font.PLAIN, 20);

    // ═══════════════════════════════════════════════════════════════════════
    //  NUMBER FORMATTERS
    // ═══════════════════════════════════════════════════════════════════════
    static final DecimalFormat DF2 = new DecimalFormat("#,##0.00");
    static final DecimalFormat DF0 = new DecimalFormat("#,##0");
    static final DecimalFormat DF1 = new DecimalFormat("#,##0.0");
    static final SimpleDateFormat SDF_DATETIME = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    static final SimpleDateFormat SDF_TIME = new SimpleDateFormat("HH:mm:ss");
    static final SimpleDateFormat SDF_DATE = new SimpleDateFormat("dd MMM yyyy");
    static final Random RNG = new Random();

    // ═══════════════════════════════════════════════════════════════════════
    //  DATA MODEL  –  Inventory Item (fully serialisable)
    // ═══════════════════════════════════════════════════════════════════════
    static class Item implements Serializable {
        private static final long serialVersionUID = 3L;

        // Core fields
        int id;
        String name;
        String category;
        String supplier;
        int qty;
        int minStockThreshold;
        double price;
        double costPrice;

        // Historical sales (one entry per sell transaction, stores quantity sold)
        ArrayList<Integer> sales = new ArrayList<>();
        ArrayList<Long> saleDates = new ArrayList<>();

        // Metadata
        long dateAdded;
        String notes;
        String sku;

        // ── Constructor ────────────────────────────────────────────────────
        Item(int id, String name, int qty, double price) {
            this.id = id;
            this.name = name;
            this.qty = qty;
            this.price = price;
            this.category = "General";
            this.minStockThreshold = 20;
            this.costPrice = price * 0.60;
            this.supplier = "Default Supplier";
            this.dateAdded = System.currentTimeMillis();
            this.notes = "";
            this.sku = "SKU-" + String.format("%04d", id);
        }

        // ── Computed properties ────────────────────────────────────────────
        int totalSold() {
            return sales.stream().mapToInt(Integer::intValue).sum();
        }

        double revenue() {
            return totalSold() * price;
        }

        double profit() {
            return totalSold() * (price - costPrice);
        }

        double margin() {
            return (price > 0) ? (price - costPrice) / price * 100.0 : 0;
        }

        double grossProfit() {
            return qty * (price - costPrice);
        }

        /**
         * Rolling 7-day (or fewer) average daily sales forecast
         */
        double forecastNextSale() {
            if (sales.isEmpty()) return 3.0;
            int count = Math.min(7, sales.size());
            int sum = 0;
            for (int i = sales.size() - count; i < sales.size(); i++) sum += sales.get(i);
            return (double) sum / count;
        }

        /**
         * Suggested reorder quantity based on forecast
         */
        int suggestedReorder() {
            return Math.max(minStockThreshold, (int) Math.ceil(forecastNextSale() * 3.0));
        }

        /**
         * Days until stock runs out at current forecast rate
         */
        double daysRemaining() {
            double f = forecastNextSale();
            return (f <= 0) ? 999.0 : qty / f;
        }

        boolean isLowStock() {
            return qty < minStockThreshold;
        }

        boolean isCritical() {
            return qty < (minStockThreshold / 2);
        }

        boolean isOutOfStock() {
            return qty <= 0;
        }

        String statusLabel() {
            if (isOutOfStock()) return "OUT";
            if (isCritical()) return "CRITICAL";
            if (isLowStock()) return "LOW";
            return "OK";
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  GLOBAL INVENTORY LIST  +  OPERATIONAL STATE
    // ═══════════════════════════════════════════════════════════════════════
    static ArrayList<Item> inventory = new ArrayList<>();

    // ═══════════════════════════════════════════════════════════════════════
    //  INTRUSION DETECTION SYSTEM  (IDS)
    // ═══════════════════════════════════════════════════════════════════════
    enum ThreatLevel {SAFE, ELEVATED, HIGH, CRITICAL}

    /**
     * Represents a single security event captured by the IDS
     */
    static class SecurityEvent implements Serializable {
        private static final long serialVersionUID = 1L;
        String type;
        String description;
        String sourceIP;
        String username;
        ThreatLevel severity;
        long timestamp;

        SecurityEvent(String type, String description, ThreatLevel severity) {
            this.type = type;
            this.description = description;
            this.severity = severity;
            this.timestamp = System.currentTimeMillis();
            this.sourceIP = generateFakeIP();
            this.username = "ADMIN";
        }

        static String generateFakeIP() {
            return "192.168." + RNG.nextInt(256) + "." + RNG.nextInt(256);
        }

        String formattedTime() {
            return SDF_TIME.format(new Date(timestamp));
        }

        String formattedDate() {
            return SDF_DATETIME.format(new Date(timestamp));
        }

        Color severityColor() {
            switch (severity) {
                case CRITICAL:
                    return new Color(255, 40, 40);
                case HIGH:
                    return new Color(255, 140, 0);
                case ELEVATED:
                    return new Color(255, 200, 0);
                default:
                    return new Color(50, 220, 80);
            }
        }
    }

    /**
     * The IDS engine – all static for global access
     */
    static class IDS {
        // ── Authentication state ───────────────────────────────────────────
        static final String CORRECT_PASSWORD = "admin123";
        static final int MAX_FAIL_ATTEMPTS = 3;
        static final long LOCKOUT_DURATION = 30_000L;   // 30 seconds

        static int failedAttempts = 0;
        static long lockoutStartTime = 0L;

        // ── Threat state ───────────────────────────────────────────────────
        static ThreatLevel currentThreat = ThreatLevel.SAFE;
        static List<SecurityEvent> eventLog = new ArrayList<>();
        static List<String> blockedIPs = new ArrayList<>();
        static int portScanCount = 0;
        static boolean honeypotHit = false;
        static int sqlInjectCount = 0;

        // ── Session tracking ───────────────────────────────────────────────
        static int sessionsToday = 0;
        static long sessionStart = 0L;
        static int saveCount = 0;
        static int modulesVisited = 0;
        static Set<String> visitedModules = new HashSet<>();

        // ── Lockout helpers ────────────────────────────────────────────────
        static boolean isLockedOut() {
            if (lockoutStartTime == 0L) return false;
            if (System.currentTimeMillis() - lockoutStartTime > LOCKOUT_DURATION) {
                lockoutStartTime = 0L;
                failedAttempts = 0;
                return false;
            }
            return true;
        }

        static long lockoutRemainingMs() {
            if (!isLockedOut()) return 0L;
            return LOCKOUT_DURATION - (System.currentTimeMillis() - lockoutStartTime);
        }

        static long lockoutRemainingSeconds() {
            return lockoutRemainingMs() / 1000L;
        }

        // ── Authentication ─────────────────────────────────────────────────
        static boolean authenticate(String password) {
            if (isLockedOut()) {
                logEvent("LOCKOUT_ATTEMPT",
                        "Login attempt while account is locked – blocked",
                        ThreatLevel.CRITICAL);
                return false;
            }
            if (CORRECT_PASSWORD.equals(password)) {
                failedAttempts = 0;
                sessionsToday++;
                sessionStart = System.currentTimeMillis();
                logEvent("AUTH_SUCCESS", "Successful authentication", ThreatLevel.SAFE);
                recalcThreat();
                return true;
            }
            // Wrong password
            failedAttempts++;
            logEvent("AUTH_FAIL",
                    "Wrong password – attempt #" + failedAttempts,
                    ThreatLevel.ELEVATED);
            if (failedAttempts >= MAX_FAIL_ATTEMPTS) {
                lockoutStartTime = System.currentTimeMillis();
                String ip = SecurityEvent.generateFakeIP();
                blockedIPs.add(ip);
                logEvent("ACCOUNT_LOCKED",
                        "Account locked after " + failedAttempts +
                                " failures.  IP " + ip + " blocked.",
                        ThreatLevel.CRITICAL);
            }
            recalcThreat();
            return false;
        }

        // ── Event logging ──────────────────────────────────────────────────
        static void logEvent(String type, String description, ThreatLevel severity) {
            SecurityEvent ev = new SecurityEvent(type, description, severity);
            eventLog.add(0, ev);                   // most-recent first
            if (eventLog.size() > 500) eventLog.remove(eventLog.size() - 1);
            recalcThreat();
        }

        // ── Threat simulation ──────────────────────────────────────────────
        static void simulateThreat() {
            String[] threats = {
                    "Port scan detected on ports 22/80/443/8080",
                    "Brute-force login pattern on API endpoint /auth",
                    "SQL injection probe detected in search parameter",
                    "Cross-site scripting (XSS) payload in user-agent header",
                    "Unusual login time – off-hours access detected",
                    "Honeypot file '/admin/secret.txt' accessed by bot",
                    "Directory traversal attempt: /../../../etc/passwd",
                    "Geographic anomaly – login from new region",
                    "Repeated 404 errors – possible path enumeration",
                    "Suspicious User-Agent string detected (automated tool)",
                    "DoS pattern detected – 450 requests in 10 seconds",
                    "CSRF token mismatch – possible CSRF attack",
                    "Privilege escalation attempt in admin panel",
                    "Unusual data exfiltration volume detected"
            };
            ThreatLevel[] levels = {
                    ThreatLevel.ELEVATED, ThreatLevel.HIGH, ThreatLevel.CRITICAL,
                    ThreatLevel.ELEVATED, ThreatLevel.HIGH, ThreatLevel.CRITICAL
            };
            String t = threats[RNG.nextInt(threats.length)];
            ThreatLevel l = levels[RNG.nextInt(levels.length)];
            logEvent("THREAT_DETECTION", t, l);
            portScanCount += RNG.nextInt(5);
        }

        // ── Threat level recalculation ─────────────────────────────────────
        static void recalcThreat() {
            long cutoff = System.currentTimeMillis() - 60_000L;  // last 60 seconds
            long critCount = eventLog.stream()
                    .filter(e -> e.timestamp > cutoff && e.severity == ThreatLevel.CRITICAL)
                    .count();
            long highCount = eventLog.stream()
                    .filter(e -> e.timestamp > cutoff && e.severity == ThreatLevel.HIGH)
                    .count();

            if (isLockedOut() || critCount > 0) currentThreat = ThreatLevel.CRITICAL;
            else if (highCount > 0 || failedAttempts >= 2) currentThreat = ThreatLevel.HIGH;
            else if (failedAttempts >= 1) currentThreat = ThreatLevel.ELEVATED;
            else currentThreat = ThreatLevel.SAFE;
        }

        // ── Colour for current threat ──────────────────────────────────────
        static Color threatColour() {
            return threatColour(currentThreat);
        }

        static Color threatColour(ThreatLevel t) {
            switch (t) {
                case SAFE:
                    return new Color(50, 220, 80);
                case ELEVATED:
                    return new Color(255, 200, 0);
                case HIGH:
                    return new Color(255, 140, 0);
                case CRITICAL:
                    return new Color(255, 40, 40);
                default:
                    return Color.GRAY;
            }
        }

        // ── Session duration ───────────────────────────────────────────────
        static String sessionDuration() {
            if (sessionStart == 0L) return "N/A";
            long sec = (System.currentTimeMillis() - sessionStart) / 1000L;
            return String.format("%02d:%02d:%02d", sec / 3600, (sec % 3600) / 60, sec % 60);
        }

        // ── Block a specific IP manually ───────────────────────────────────
        static void blockIP(String ip) {
            if (!blockedIPs.contains(ip)) {
                blockedIPs.add(ip);
                logEvent("IP_BLOCKED", "Admin manually blocked IP: " + ip, ThreatLevel.HIGH);
            }
        }

        // ── Force lockout (manual admin action) ───────────────────────────
        static void forceLockout() {
            lockoutStartTime = System.currentTimeMillis();
            failedAttempts = MAX_FAIL_ATTEMPTS;
            logEvent("MANUAL_LOCKOUT", "Account manually locked by admin", ThreatLevel.HIGH);
            recalcThreat();
        }

        // ── Unlock account (manual admin action) ──────────────────────────
        static void unlockAccount() {
            lockoutStartTime = 0L;
            failedAttempts = 0;
            logEvent("MANUAL_UNLOCK", "Account manually unlocked by admin", ThreatLevel.ELEVATED);
            recalcThreat();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  COMMAND PATTERN  –  Undo / Redo infrastructure
    // ═══════════════════════════════════════════════════════════════════════
    interface Command {
        void execute();

        void undo();

        String label();
    }

    static final Deque<Command> UNDO_STACK = new ArrayDeque<>();
    static final Deque<Command> REDO_STACK = new ArrayDeque<>();

    static void pushAndRun(Command cmd) {
        cmd.execute();
        UNDO_STACK.push(cmd);
        REDO_STACK.clear();
        addLog("▶ " + cmd.label());
        refreshTable();
    }

    static void undo() {
        if (UNDO_STACK.isEmpty()) {
            toast("↩ Nothing to undo.");
            return;
        }
        Command c = UNDO_STACK.pop();
        c.undo();
        REDO_STACK.push(c);
        addLog("↩ Undo: " + c.label());
        refreshTable();
        toast("↩ Undone: " + c.label());
    }

    static void redo() {
        if (REDO_STACK.isEmpty()) {
            toast("↪ Nothing to redo.");
            return;
        }
        Command c = REDO_STACK.pop();
        c.execute();
        UNDO_STACK.push(c);
        addLog("↪ Redo: " + c.label());
        refreshTable();
        toast("↪ Redone: " + c.label());
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  ACHIEVEMENTS  –  12 unlockable badges
    // ═══════════════════════════════════════════════════════════════════════
    static Set<String> earnedBadges = new HashSet<>();

    static void checkAchievements() {
        int totalSold = inventory.stream().mapToInt(Item::totalSold).sum();
        double totalRev = inventory.stream().mapToDouble(Item::revenue).sum();
        int itemCount = inventory.size();
        long lowCount = inventory.stream().filter(Item::isLowStock).count();

        if (totalSold >= 100 && earnedBadges.add("Sold 100"))
            toast("🏆 ACHIEVEMENT UNLOCKED: Sold 100 units!");
        if (totalSold >= 500 && earnedBadges.add("Sold 500"))
            toast("🥇 ACHIEVEMENT UNLOCKED: Sold 500 units!");
        if (totalSold >= 1000 && earnedBadges.add("Sold 1000"))
            toast("👑 ACHIEVEMENT UNLOCKED: Sold 1,000 units!");
        if (totalRev >= 1000 && earnedBadges.add("Revenue 1K"))
            toast("💰 ACHIEVEMENT UNLOCKED: $1,000 revenue!");
        if (totalRev >= 10000 && earnedBadges.add("Revenue 10K"))
            toast("💎 ACHIEVEMENT UNLOCKED: $10,000 revenue!");
        if (itemCount >= 8 && earnedBadges.add("Farmer Pro"))
            toast("🌾 ACHIEVEMENT UNLOCKED: Farmer Pro!");
        if (lowCount == 0 && !inventory.isEmpty() && earnedBadges.add("Healthy Stock"))
            toast("📦 ACHIEVEMENT UNLOCKED: All stock healthy!");
        if (IDS.sessionsToday >= 5 && earnedBadges.add("Loyal Farmer"))
            toast("🚜 ACHIEVEMENT UNLOCKED: Loyal Farmer!");
        if (IDS.modulesVisited >= 5 && earnedBadges.add("Power User"))
            toast("🚀 ACHIEVEMENT UNLOCKED: Power User!");
        if (IDS.saveCount >= 3 && earnedBadges.add("Saver"))
            toast("💾 ACHIEVEMENT UNLOCKED: Saver!");
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  GUI GLOBALS  –  root references for cross-module access
    // ═══════════════════════════════════════════════════════════════════════
    static JFrame mainFrame;
    static JPanel rootPanel;
    static JPanel navPanel;
    static JPanel contentHolder;
    static JTextArea logArea;
    static JLabel clockLabel;
    static JLabel statusLabel;
    static JLabel threatLabel;
    static JTable invTable;
    static DefaultTableModel invModel;
    static JTextField searchField;
    static TableRowSorter<TableModel> rowSorter;
    static ToastLayer toastLayer;
    static javax.swing.Timer autosaveTimer;
    static javax.swing.Timer clockTimer;
    static javax.swing.Timer idsSimTimer;

    // ── Modern application-shell state ────────────────────────────────────
    static final Color APP_CANVAS = new Color(10, 16, 19);
    static final Color APP_SIDEBAR = new Color(13, 21, 24);
    static final Color APP_TOPBAR = new Color(15, 24, 27);
    static final Color APP_HAIRLINE = new Color(255, 255, 255, 17);
    static final Color APP_MINT = new Color(135, 219, 174);
    static final Map<String, AppNavButton> APP_NAV_BUTTONS = new LinkedHashMap<String, AppNavButton>();
    static JLabel appModuleLabel;
    static JTextField appSearchField;
    static String activeAppModule = "Field Intelligence";

    // Navigation labels + icons
    static final String[] NAV_LABELS = {
            "Inventory", "Field Intelligence", "AI Analytics", "Reports",
            "Simulation", "Forecast", "Top Revenue",
            "Quick Reorder", "IDS Security", "Achievements",
            "Profit Calculator", "Crop Planner", "Settings",
            "Weather Station", "Exit"
    };
    static final String[] NAV_ICONS = {
            "📦", "🌐", "🧠", "📊", "🏪", "🔮", "💰",
            "🔄", "🛡️", "🏆", "📈", "🌱", "⚙️",
            "🌦️", "⛔"
    };

    // ═══════════════════════════════════════════════════════════════════════
    //  ENTRY POINT
    // ═══════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        // A headless validation mode is available for repeatable logic checks.
        if (args != null && Arrays.asList(args).contains("--self-test")) {
            int failures = runAdvancedSelfTests();
            if (failures > 0) System.exit(1);
            return;
        }

        // Apply system look-and-feel so native decorations look clean
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        // Override specific defaults for our dark theme
        UIManager.put("OptionPane.background", new Color(15, 0, 35));
        UIManager.put("Panel.background", new Color(15, 0, 35));
        UIManager.put("OptionPane.messageForeground", Color.WHITE);

        loadSettings();
        loadData();
        preloadDemoInventory();

        // Restore the field workspace before the dashboard is created.
        // Seed clearly labelled demo records only when no field records exist.
        boolean advancedStoreExists = new File(ADVANCED_DATA_FILE).isFile();
        loadAdvancedData();
        seedAdvancedDemoDataIfEmpty();
        seedFeatureDemoDataIfEmpty();
        seedOperationsDemoDataIfEmpty();
        if (!advancedStoreExists && ADVANCED_DATA_LOADED) {
            saveAdvancedData();
        }

        addShutdownHook();

        // Start on the EDT
        SwingUtilities.invokeLater(FARMSAT_PRO_ULTRA::showSplashScreen);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  DEMO DATA  –  pre-loads 8 sample items on first run
    // ═══════════════════════════════════════════════════════════════════════
    static void preloadDemoInventory() {
        if (!inventory.isEmpty()) return;   // only on first run

        Item wheat = new Item(1, "Premium Wheat", 150, 4.50);
        wheat.category = "Grain";
        wheat.supplier = "GrainCo Ltd";
        wheat.costPrice = 2.10;
        wheat.sales.addAll(Arrays.asList(12, 8, 15, 9, 11, 14, 10, 13, 16, 9));
        wheat.sku = "SKU-0001";
        wheat.notes = "Spring harvest batch";

        Item rice = new Item(2, "Golden Rice", 85, 5.20);
        rice.category = "Grain";
        rice.supplier = "RiceFarm Pro";
        rice.costPrice = 2.60;
        rice.sales.addAll(Arrays.asList(5, 7, 6, 8, 5, 9, 7, 6));

        Item corn = new Item(3, "Organic Corn", 60, 3.10);
        corn.category = "Vegetable";
        corn.supplier = "OrganicPlus";
        corn.costPrice = 1.40;
        corn.sales.addAll(Arrays.asList(9, 11, 8, 12, 10, 11));

        Item pumpkin = new Item(4, "Mega Pumpkin", 12, 15.00);
        pumpkin.category = "Squash";
        pumpkin.supplier = "HarvestTime";
        pumpkin.costPrice = 7.00;
        pumpkin.minStockThreshold = 10;
        pumpkin.sales.addAll(Arrays.asList(2, 3, 1, 2));

        Item melon = new Item(5, "Star Melon", 20, 8.50);
        melon.category = "Fruit";
        melon.supplier = "TropicFarms";
        melon.costPrice = 4.00;
        melon.sales.addAll(Arrays.asList(3, 4, 5, 4));

        Item blueberry = new Item(6, "Blueberry Box", 200, 12.00);
        blueberry.category = "Fruit";
        blueberry.supplier = "BerryBest";
        blueberry.costPrice = 6.50;
        blueberry.sales.addAll(Arrays.asList(20, 18, 22, 25, 19, 21, 23, 24));

        Item tomato = new Item(7, "Cherry Tomato", 90, 2.80);
        tomato.category = "Vegetable";
        tomato.supplier = "GlassHouse";
        tomato.costPrice = 1.20;
        tomato.sales.addAll(Arrays.asList(14, 16, 13, 15, 17, 14));

        Item sweetPotato = new Item(8, "Sweet Potato", 45, 3.50);
        sweetPotato.category = "Root";
        sweetPotato.supplier = "EarthFarm";
        sweetPotato.costPrice = 1.60;
        sweetPotato.sales.addAll(Arrays.asList(8, 7, 9, 10, 8));

        inventory.addAll(Arrays.asList(wheat, rice, corn, pumpkin,
                melon, blueberry, tomato, sweetPotato));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  PERSISTENCE  –  save / load inventory
    // ═══════════════════════════════════════════════════════════════════════
    @SuppressWarnings("unchecked")
    static void loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(DATA_FILE)))) {
            Object obj = ois.readObject();
            if (obj instanceof ArrayList) {
                inventory = (ArrayList<Item>) obj;
                addLog("📦 Loaded " + inventory.size() + " items from disk.");
            }
        } catch (FileNotFoundException ignored) {
            // First run – no file yet
        } catch (Exception e) {
            addLog("⚠ Load error: " + e.getMessage());
        }
    }

    static void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(DATA_FILE)))) {
            oos.writeObject(inventory);
            IDS.saveCount++;
            addLog("💾 Inventory saved — " + inventory.size() + " items.");
            checkAchievements();
        } catch (Exception e) {
            addLog("ERROR saving: " + e.getMessage());
        }
    }

    static void loadSettings() {
        Properties p = new Properties();
        try (FileInputStream fis = new FileInputStream(SETTINGS)) {
            p.load(fis);
            try {
                THEME = Theme.valueOf(p.getProperty("theme", "DARK_PURPLE"));
            } catch (Exception ex) {
                THEME = Theme.DARK_PURPLE;
            }
            int fs = Integer.parseInt(p.getProperty("fontSize", "16"));
            MAIN_FONT = new Font("Segoe UI", Font.PLAIN, fs);
            BOLD_FONT = new Font("Segoe UI", Font.BOLD, fs);
        } catch (Exception ignored) {
        }
    }

    static void saveSettings() {
        Properties p = new Properties();
        p.setProperty("theme", THEME.name());
        p.setProperty("fontSize", String.valueOf(MAIN_FONT.getSize()));
        try (FileOutputStream fos = new FileOutputStream(SETTINGS)) {
            p.store(fos, "FARMSAT PRO ULTRA Settings");
        } catch (Exception e) {
            addLog("ERROR saving settings.");
        }
    }

    static void saveIDSLog() {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(IDS_LOG, true), StandardCharsets.UTF_8))) {
            pw.println("=== IDS LOG SESSION " + SDF_DATETIME.format(new Date()) + " ===");
            for (SecurityEvent ev : IDS.eventLog) {
                pw.println("[" + ev.formattedDate() + "] [" + ev.severity + "] "
                        + ev.type + " — " + ev.description
                        + " (" + ev.sourceIP + ")");
            }
            pw.println();
            toast("💾 IDS log saved to " + IDS_LOG);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "Failed to save IDS log:\n" + e.getMessage());
        }
    }

    static void addShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                saveData();
            } catch (Exception ignored) {
            }
        }));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  SCREEN 1 – 3-D ANIMATED FARM SPLASH SCREEN
    // ═══════════════════════════════════════════════════════════════════════
    static void showSplashScreen() {
        mainFrame = new JFrame(APP_NAME + "  v" + VERSION);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1280, 720);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setUndecorated(true);

        Farm3DSplashPanel splash = new Farm3DSplashPanel();
        splash.setLayout(null);

        // Enter System button – triggers fade-out → login
        JButton enterBtn = new JButton("ENTER SYSTEM");
        styleGlowBtn(enterBtn, THEME.neon);
        enterBtn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        enterBtn.setBounds(1280 / 2 - 150, 720 - 115, 300, 55);
        enterBtn.addActionListener(e -> {
            enterBtn.setEnabled(false);
            splash.startFadeOut(() -> showLoginScreen());
        });

        JLabel versionLabel = new JLabel("v" + VERSION + "  |  Secure Farm Management System");
        versionLabel.setForeground(new Color(200, 150, 255, 180));
        versionLabel.setFont(new Font("Consolas", Font.PLAIN, 13));
        versionLabel.setBounds(18, 720 - 28, 600, 22);

        splash.add(enterBtn);
        splash.add(versionLabel);

        mainFrame.setContentPane(splash);
        mainFrame.setVisible(true);
        splash.startAnimation();
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  SCREEN 2 – FARMER LOGIN SCREEN
    // ═══════════════════════════════════════════════════════════════════════
    static void showLoginScreen() {
        mainFrame.dispose();
        mainFrame = new JFrame(APP_NAME + " — SECURITY GATEWAY");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(920, 620);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setContentPane(new FarmerLoginPanel());
        mainFrame.setVisible(true);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  SCREEN 3 – MAIN COMMAND CENTRE DASHBOARD
    // ═══════════════════════════════════════════════════════════════════════
    static void showDashboard() {
        if (mainFrame != null) mainFrame.dispose();
        mainFrame = new JFrame("FARMSAT — Precision Agriculture Workspace");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        mainFrame.setMinimumSize(new Dimension(1180, 760));
        mainFrame.setSize(Math.min(1540, screen.width), Math.min(930, screen.height));
        mainFrame.setLocationRelativeTo(null);

        rootPanel = new JPanel(new BorderLayout(0, 0));
        rootPanel.setBackground(APP_CANVAS);
        rootPanel.setOpaque(true);
        JPanel header = buildHeaderPanel();
        navPanel = buildNavigationPanel();
        contentHolder = new JPanel(new BorderLayout());
        contentHolder.setOpaque(false);
        contentHolder.setBorder(BorderFactory.createEmptyBorder(12, 16, 10, 16));
        contentHolder.setDoubleBuffered(true);

        toastLayer = new ToastLayer();
        JLayeredPane layered = new JLayeredPane() {
            @Override public void doLayout() {
                for (Component child : getComponents()) child.setBounds(0, 0, getWidth(), getHeight());
            }
        };
        layered.setLayout(null);
        layered.add(contentHolder, Integer.valueOf(JLayeredPane.DEFAULT_LAYER));
        layered.add(toastLayer, Integer.valueOf(JLayeredPane.POPUP_LAYER));

        rootPanel.add(header, BorderLayout.NORTH);
        rootPanel.add(navPanel, BorderLayout.WEST);
        rootPanel.add(layered, BorderLayout.CENTER);
        rootPanel.add(buildBottomBar(), BorderLayout.SOUTH);
        mainFrame.setContentPane(rootPanel);
        mainFrame.setVisible(true);

        startClockTimer();
        startAutosaveTimer(60);
        startIDSSimTimer();
        installKeyboardShortcuts();
        switchPanel("Field Intelligence");
        IDS.logEvent("SESSION_START", "FARMSAT workspace opened", ThreatLevel.SAFE);
        toast("Welcome to FARMSAT.");
    }

    // ── Header panel ──────────────────────────────────────────────────────
    static JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(18, 0)) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, new Color(19, 32, 34), 0, getHeight(), APP_TOPBAR));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(APP_HAIRLINE);
                g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g.dispose();
            }
        };
        header.setPreferredSize(new Dimension(0, 66));
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 22));
        header.setOpaque(false);

        JPanel context = new JPanel();
        context.setOpaque(false);
        context.setLayout(new BoxLayout(context, BoxLayout.Y_AXIS));
        appModuleLabel = new JLabel("FIELD INTELLIGENCE");
        appModuleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        appModuleLabel.setForeground(new Color(239, 246, 240));
        JLabel contextHint = new JLabel("PRECISION AGRICULTURE  /  WORKSPACE");
        contextHint.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        contextHint.setForeground(new Color(132, 159, 151));
        context.add(appModuleLabel);
        context.add(Box.createVerticalStrut(2));
        context.add(contextHint);

        JPanel searchShell = new JPanel(new BorderLayout(9, 0));
        searchShell.setBackground(new Color(27, 39, 42));
        searchShell.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 22), 1),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        searchShell.setPreferredSize(new Dimension(320, 36));
        searchShell.setMaximumSize(new Dimension(320, 36));
        JLabel searchGlyph = new JLabel("⌕");
        searchGlyph.setForeground(new Color(153, 181, 170));
        searchGlyph.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        appSearchField = new JTextField();
        appSearchField.setOpaque(false);
        appSearchField.setBorder(BorderFactory.createEmptyBorder());
        appSearchField.setForeground(PREMIUM_TEXT);
        appSearchField.setCaretColor(APP_MINT);
        appSearchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        appSearchField.setToolTipText("Search FARMSAT modules and press Enter");
        appSearchField.setText("Search modules and tools");
        appSearchField.setForeground(new Color(130, 157, 146));
        appSearchField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if ("Search modules and tools".equals(appSearchField.getText())) {
                    appSearchField.setText("");
                    appSearchField.setForeground(PREMIUM_TEXT);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (appSearchField.getText().trim().isEmpty()) {
                    appSearchField.setText("Search modules and tools");
                    appSearchField.setForeground(new Color(130, 157, 146));
                }
            }
        });
        appSearchField.addActionListener(e -> openModuleFromSearch());
        searchShell.add(searchGlyph, BorderLayout.WEST);
        searchShell.add(appSearchField, BorderLayout.CENTER);
        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 14));
        searchWrap.setOpaque(false);
        searchWrap.add(searchShell);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 13, 0));
        right.setOpaque(false);
        JLabel source = new JLabel(ADVANCED_DATA_IS_DEMO ? "● DEMONSTRATION DATA" : "● LOCAL FARM DATA");
        source.setFont(new Font("Segoe UI", Font.BOLD, 10));
        source.setForeground(ADVANCED_DATA_IS_DEMO ? PREMIUM_AMBER : APP_MINT);
        threatLabel = new JLabel("● SAFE");
        threatLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        threatLabel.setForeground(IDS.threatColour());
        clockLabel = new JLabel("");
        clockLabel.setFont(new Font("Consolas", Font.PLAIN, 12));
        clockLabel.setForeground(new Color(183, 201, 193));
        right.add(source);
        right.add(threatLabel);
        right.add(clockLabel);
        header.add(context, BorderLayout.WEST);
        header.add(searchWrap, BorderLayout.CENTER);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    static void openModuleFromSearch() {
        if (appSearchField == null) return;
        String query = appSearchField.getText().trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty() || query.equals("search modules and tools")) return;
        for (String module : NAV_LABELS) {
            if (!"Exit".equals(module) && module.toLowerCase(Locale.ROOT).contains(query)) {
                switchPanel(module);
                appSearchField.setText("");
                appSearchField.setForeground(new Color(130, 157, 146));
                appSearchField.setText("Search modules and tools");
                return;
            }
        }
        if (query.contains("soil") || query.contains("satellite") || query.contains("sensor")
                || query.contains("irrigation") || query.contains("field") || query.contains("crop")) {
            switchPanel("Field Intelligence");
            toast("Open the workspace navigation to choose " + query + ".");
            appSearchField.setText("");
            appSearchField.setForeground(new Color(130, 157, 146));
            appSearchField.setText("Search modules and tools");
            return;
        }
        toast("No matching module found.");
        appSearchField.setText("");
        appSearchField.setForeground(new Color(130, 157, 146));
        appSearchField.setText("Search modules and tools");
    }

    static void styleAppScrollBar(JScrollPane scroll) {
        JScrollBar bar = scroll.getVerticalScrollBar();
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createEmptyBorder());
        bar.setPreferredSize(new Dimension(6, 0));
        bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(83, 123, 103);
                trackColor = new Color(18, 30, 28);
            }
            @Override protected JButton createDecreaseButton(int orientation) { return zeroScrollButton(); }
            @Override protected JButton createIncreaseButton(int orientation) { return zeroScrollButton(); }
            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(new Color(17, 28, 27));
                g.fillRoundRect(r.x + 1, r.y, Math.max(2, r.width - 2), r.height, 5, 5);
            }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r == null || r.width <= 0 || r.height <= 0) return;
                g.setColor(thumbColor);
                g.fillRoundRect(r.x + 1, r.y + 2, Math.max(3, r.width - 2), Math.max(8, r.height - 4), 6, 6);
            }
            private JButton zeroScrollButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                button.setFocusable(false);
                return button;
            }
        });
    }

    static JPanel buildNavigationPanel() {
        JPanel nav = new JPanel(new BorderLayout(0, 10));
        nav.setBackground(APP_SIDEBAR);
        nav.setPreferredSize(new Dimension(232, 0));
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, APP_HAIRLINE),
                BorderFactory.createEmptyBorder(16, 12, 12, 12)));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 3));
        brand.setOpaque(false);
        JLabel mark = new JLabel("F");
        mark.setHorizontalAlignment(SwingConstants.CENTER);
        mark.setPreferredSize(new Dimension(38, 38));
        mark.setOpaque(true);
        mark.setBackground(new Color(45, 93, 71));
        mark.setForeground(new Color(224, 249, 231));
        mark.setFont(new Font("Segoe UI", Font.BOLD, 23));
        mark.setBorder(BorderFactory.createLineBorder(new Color(130, 207, 158, 90), 1));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel word = new JLabel("FARMSAT");
        word.setForeground(new Color(240, 247, 241));
        word.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel descriptor = new JLabel("GROW WITH CLARITY");
        descriptor.setForeground(new Color(128, 158, 144));
        descriptor.setFont(new Font("Segoe UI", Font.BOLD, 8));
        brandText.add(word);
        brandText.add(Box.createVerticalStrut(2));
        brandText.add(descriptor);
        brand.add(mark);
        brand.add(brandText);
        nav.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        APP_NAV_BUTTONS.clear();
        String[][] groups = {
                {"WORKSPACE", "Field Intelligence", "Inventory", "AI Analytics"},
                {"FIELD OPERATIONS", "Crop Planner", "Weather Station", "Forecast", "Quick Reorder"},
                {"PERFORMANCE", "Reports", "Top Revenue", "Profit Calculator", "Simulation"},
                {"SYSTEM", "IDS Security", "Achievements", "Settings", "Exit"}
        };
        for (String[] group : groups) {
            JLabel groupLabel = new JLabel(group[0]);
            groupLabel.setForeground(new Color(104, 133, 127));
            groupLabel.setFont(new Font("Segoe UI", Font.BOLD, 9));
            groupLabel.setBorder(BorderFactory.createEmptyBorder(13, 10, 6, 0));
            groupLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            menu.add(groupLabel);
            for (int i = 1; i < group.length; i++) {
                final String route = group[i];
                AppNavButton button = new AppNavButton(navIcon(route), route);
                button.setAlignmentX(Component.LEFT_ALIGNMENT);
                button.addActionListener(e -> switchPanel(route));
                APP_NAV_BUTTONS.put(route, button);
                menu.add(button);
                menu.add(Box.createVerticalStrut(3));
            }
        }
        JScrollPane scroll = new JScrollPane(menu);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        styleAppScrollBar(scroll);
        nav.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setOpaque(true);
        footer.setBackground(new Color(20, 33, 31));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(133, 219, 174, 45), 1),
                BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        JLabel local = new JLabel("● LOCAL WORKSPACE");
        local.setForeground(APP_MINT);
        local.setFont(new Font("Segoe UI", Font.BOLD, 9));
        JLabel saved = new JLabel("Autosave enabled  ·  " + VERSION);
        saved.setForeground(new Color(153, 176, 165));
        saved.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footer.add(local);
        footer.add(Box.createVerticalStrut(4));
        footer.add(saved);
        nav.add(footer, BorderLayout.SOUTH);
        return nav;
    }

    static String navIcon(String route) {
        for (int i = 0; i < NAV_LABELS.length; i++) if (NAV_LABELS[i].equals(route)) return NAV_ICONS[i];
        return "•";
    }

    static void updateAppNavigationSelection(String route) {
        activeAppModule = route;
        if (appModuleLabel != null) appModuleLabel.setText(route.toUpperCase(Locale.ROOT));
        for (Map.Entry<String, AppNavButton> entry : APP_NAV_BUTTONS.entrySet())
            entry.getValue().setActiveVisual(entry.getKey().equals(route));
    }

    static class AppNavButton extends JButton {
        private boolean selected;
        AppNavButton(String icon, String text) {
            super(icon + "   " + text);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setForeground(new Color(190, 207, 198));
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(9, 11, 9, 8));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
            setPreferredSize(new Dimension(204, 39));
        }
        void setActiveVisual(boolean value) { selected = value; repaint(); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected) {
                g.setColor(new Color(54, 104, 78, 105));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g.setColor(APP_MINT);
                g.fillRoundRect(0, 7, 3, getHeight() - 14, 3, 3);
                setForeground(new Color(234, 248, 237));
                setFont(new Font("Segoe UI", Font.BOLD, 12));
            } else {
                setForeground(new Color(166, 185, 175));
                setFont(new Font("Segoe UI", Font.PLAIN, 12));
                if (getModel().isRollover()) {
                    g.setColor(new Color(255, 255, 255, 12));
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    static Component makeNavDivider() {
        JPanel d = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                int mid = getWidth() / 2;
                g2.setPaint(new GradientPaint(0, 0, new Color(0, 0, 0, 0), mid, 0, THEME.border));
                g2.fillRect(0, 0, mid, 2);
                g2.setPaint(new GradientPaint(mid, 0, THEME.border, getWidth(), 0, new Color(0, 0, 0, 0)));
                g2.fillRect(mid, 0, mid, 2);
                g2.dispose();
            }
        };
        d.setOpaque(false);
        d.setMaximumSize(new Dimension(229, 2));
        d.setPreferredSize(new Dimension(229, 2));
        return d;
    }

    // ── Bottom log / status bar ────────────────────────────────────────────
    static JPanel buildBottomBar() {
        logArea = new JTextArea(14, 70);
        logArea.setBackground(new Color(12, 19, 22));
        logArea.setForeground(APP_MINT);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setBackground(new Color(13, 21, 24));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, APP_HAIRLINE),
                BorderFactory.createEmptyBorder(5, 18, 5, 18)));
        footer.setPreferredSize(new Dimension(0, 34));
        statusLabel = new JLabel("●  Workspace ready");
        statusLabel.setForeground(new Color(158, 185, 169));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        JLabel shortcuts = new JLabel("CTRL+S  SAVE     CTRL+Z  UNDO     CTRL+F  SEARCH");
        shortcuts.setForeground(new Color(105, 131, 123));
        shortcuts.setFont(new Font("Segoe UI", Font.BOLD, 9));
        JButton activity = new JButton("ACTIVITY LOG  ↗");
        activity.setForeground(APP_MINT);
        activity.setFont(new Font("Segoe UI", Font.BOLD, 9));
        activity.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        activity.setContentAreaFilled(false);
        activity.setFocusPainted(false);
        activity.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        activity.addActionListener(e -> showSystemLogDialog());
        footer.add(statusLabel, BorderLayout.WEST);
        footer.add(shortcuts, BorderLayout.CENTER);
        footer.add(activity, BorderLayout.EAST);
        return footer;
    }

    static void showSystemLogDialog() {
        JScrollPane pane = new JScrollPane(logArea);
        pane.setPreferredSize(new Dimension(760, 430));
        pane.setBorder(BorderFactory.createLineBorder(new Color(73, 103, 89)));
        JOptionPane.showMessageDialog(mainFrame, pane, "FARMSAT Activity Log", JOptionPane.PLAIN_MESSAGE);
    }

    // ── Clock timer ───────────────────────────────────────────────────────
    static void startClockTimer() {
        clockTimer = new javax.swing.Timer(1000, e -> {
            if (clockLabel != null)
                clockLabel.setText(
                        new SimpleDateFormat("yyyy-MM-dd  HH:mm:ss").format(new Date()) + "   ");
            refreshThreatDisplay();
        });
        clockTimer.start();
    }

    static void refreshThreatDisplay() {
        if (threatLabel == null) return;
        IDS.recalcThreat();
        String sym = (IDS.currentThreat == ThreatLevel.CRITICAL) ? "🚨"
                : (IDS.currentThreat == ThreatLevel.HIGH) ? "⚠"
                : (IDS.currentThreat == ThreatLevel.ELEVATED) ? "⚠"
                : "●";
        threatLabel.setText(sym + " " + IDS.currentThreat.name());
        threatLabel.setForeground(IDS.threatColour());
    }

    // ── Autosave timer ────────────────────────────────────────────────────
    static void startAutosaveTimer(int seconds) {
        if (autosaveTimer != null) autosaveTimer.stop();
        autosaveTimer = new javax.swing.Timer(seconds * 1000, e -> {
            saveData();
            toast("💾 Auto-saved.");
        });
        autosaveTimer.start();
    }

    // ── IDS simulation timer (fires every 50 s) ───────────────────────────
    static void startIDSSimTimer() {
        // Keep automatic synthetic attacks OFF during normal operation and live judging.
        // The IDS module still exposes its manual threat simulator for demonstrations.
        // Set -Dfarmsat.ids.autosim=true only when a continuous simulation is explicitly wanted.
        if (idsSimTimer != null) idsSimTimer.stop();
        if (!Boolean.getBoolean("farmsat.ids.autosim")) return;
        idsSimTimer = new javax.swing.Timer(50_000, e -> {
            IDS.simulateThreat();
            refreshThreatDisplay();
            if (IDS.currentThreat == ThreatLevel.CRITICAL)
                toast("🚨 IDS CRITICAL ALERT — check IDS Security module!");
        });
        idsSimTimer.setCoalesce(true);
        idsSimTimer.start();
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  PANEL SWITCHER  –  animated slide transition
    // ═══════════════════════════════════════════════════════════════════════
    static void switchPanel(String name) {
        if ("Exit".equals(name)) { handleExit(); return; }
        IDS.visitedModules.add(name);
        IDS.modulesVisited = IDS.visitedModules.size();
        checkAchievements();
        updateAppNavigationSelection(name);

        JPanel moduleHeader = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(15, 25, 27));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 13, 13);
                g.setColor(new Color(135, 219, 174, 30));
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 13, 13);
                g.dispose();
            }
        };
        moduleHeader.setOpaque(false);
        moduleHeader.setBorder(BorderFactory.createEmptyBorder(7, 15, 7, 15));
        moduleHeader.setPreferredSize(new Dimension(0, 43));
        JLabel modTitle = new JLabel(name.toUpperCase(Locale.ROOT));
        modTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        modTitle.setForeground(new Color(233, 244, 236));
        JLabel modTime = new JLabel(new SimpleDateFormat("HH:mm  ·  dd MMM yyyy").format(new Date()));
        modTime.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        modTime.setForeground(new Color(132, 158, 146));
        moduleHeader.add(modTitle, BorderLayout.WEST);
        moduleHeader.add(modTime, BorderLayout.EAST);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        switch (name) {
            case "Inventory": buildInventoryPanel(body); break;
            case "AI Analytics": buildAnalyticsPanel(body); break;
            case "Reports": buildReportsPanel(body); break;
            case "Simulation": buildSimulationPanel(body); break;
            case "Forecast": buildForecastPanel(body); break;
            case "Top Revenue": buildTopRevenuePanel(body); break;
            case "Quick Reorder": buildQuickReorderPanel(body); break;
            case "IDS Security": buildIDSPanel(body); break;
            case "Achievements": buildAchievementsPanel(body); break;
            case "Profit Calculator": buildProfitCalcPanel(body); break;
            case "Crop Planner": buildCropPlannerPanel(body); break;
            case "Settings": buildSettingsPanel(body); break;
            case "Weather Station": buildWeatherPanel(body); break;
            case "Field Intelligence": buildFieldIntelligencePanel(body); break;
            default: body.add(premiumLabel("This module is not available in this build.", 13, false, PREMIUM_MUTED));
        }

        JPanel wrapper = new JPanel(new BorderLayout(0, 8));
        wrapper.setOpaque(false);
        if (!"Field Intelligence".equals(name)) {
            wrapper.add(moduleHeader, BorderLayout.NORTH);
        }
        wrapper.add(body, BorderLayout.CENTER);
        contentHolder.removeAll();
        contentHolder.add(wrapper, BorderLayout.CENTER);
        contentHolder.revalidate();
        contentHolder.repaint();
        setStatus("●  " + name + "  ·  Ready");
    }

    // ── Smooth slide-in animation ─────────────────────────────────────────
    static void animatedSlideIn(JPanel container, JPanel next) {
        Component prev = (container.getComponentCount() > 0)
                ? container.getComponent(0) : null;
        if (prev == null) {
            container.removeAll();
            container.add(next);
            container.revalidate();
            container.repaint();
            return;
        }
        Dimension d = container.getSize();
        if (d.width <= 0) d = new Dimension(1000, 700);
        final Dimension size = d;

        JPanel slide = new JPanel(null);
        slide.setOpaque(false);
        prev.setBounds(0, 0, size.width, size.height);
        next.setBounds(size.width, 0, size.width, size.height);
        slide.add(prev);
        slide.add(next);

        container.removeAll();
        container.add(slide);
        container.revalidate();
        container.repaint();

        final int[] offset = {size.width};
        javax.swing.Timer t = new javax.swing.Timer(8, null);
        t.addActionListener(e -> {
            offset[0] -= Math.max(12, offset[0] / 6);
            next.setLocation(offset[0], 0);
            slide.repaint();
            if (offset[0] <= 0) {
                t.stop();
                container.removeAll();
                container.add(next);
                container.revalidate();
                container.repaint();
            }
        });
        t.start();
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MODULE 1  —  INVENTORY  (full-featured CRUD + table + KPI strip)
    // ═══════════════════════════════════════════════════════════════════════
    static void buildInventoryPanel(JPanel p) {

        // ── Top control bar ────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setOpaque(false);

        // Left side: search + category filter
        JPanel leftBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        leftBar.setOpaque(false);
        JLabel searchIcon = makeLbl("🔍 Search:");
        searchField = new JTextField(24);
        styleField(searchField);
        JLabel catLbl = makeLbl("  Category:");
        String[] categories = {"All", "Grain", "Fruit", "Vegetable", "Root", "Squash", "General"};
        JComboBox<String> catFilter = new JComboBox<>(categories);
        styleCombo(catFilter);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            void f() {
                applyInventoryFilter(searchField.getText(), (String) catFilter.getSelectedItem());
            }

            public void insertUpdate(DocumentEvent e) {
                f();
            }

            public void removeUpdate(DocumentEvent e) {
                f();
            }

            public void changedUpdate(DocumentEvent e) {
                f();
            }
        });
        catFilter.addActionListener(e ->
                applyInventoryFilter(searchField.getText(), (String) catFilter.getSelectedItem()));
        leftBar.add(searchIcon);
        leftBar.add(searchField);
        leftBar.add(catLbl);
        leftBar.add(catFilter);

        // Right side: action buttons
        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        rightBar.setOpaque(false);
        JButton addBtn = makeBtn("+ ADD", THEME.neon);
        JButton sellBtn = makeBtn("$ SELL", new Color(80, 160, 255));
        JButton editBtn = makeBtn("✏ EDIT", new Color(200, 140, 60));
        JButton delBtn = makeBtn("✖ DELETE", THEME.alarm);
        JButton infoBtn = makeBtn("ℹ INFO", new Color(80, 160, 200));
        JButton impBtn = makeBtn("⬆ IMPORT", new Color(80, 180, 100));
        JButton expBtn = makeBtn("⬇ EXPORT", new Color(80, 180, 100));
        JButton saveBtn = makeBtn("💾 SAVE", THEME.neon);
        JButton undoBtn = makeBtn("↩", new Color(100, 80, 140));
        JButton redoBtn = makeBtn("↪", new Color(100, 80, 140));

        addBtn.setToolTipText("Add a new item  (Ctrl+N)");
        undoBtn.setToolTipText("Undo last action  (Ctrl+Z)");
        redoBtn.setToolTipText("Redo  (Ctrl+Y)");

        addBtn.addActionListener(e -> showAddItemDialog());
        sellBtn.addActionListener(e -> showSellDialog());
        editBtn.addActionListener(e -> showEditDialog());
        delBtn.addActionListener(e -> deleteSelectedItems());
        infoBtn.addActionListener(e -> showItemDetailsDialog());
        impBtn.addActionListener(e -> importCSV());
        expBtn.addActionListener(e -> exportCSV());
        saveBtn.addActionListener(e -> {
            saveData();
            toast("💾 Saved!");
        });
        undoBtn.addActionListener(e -> undo());
        redoBtn.addActionListener(e -> redo());

        for (JButton b : new JButton[]{addBtn, sellBtn, editBtn, delBtn, infoBtn,
                impBtn, expBtn, saveBtn, undoBtn, redoBtn})
            rightBar.add(b);

        topBar.add(leftBar, BorderLayout.WEST);
        topBar.add(rightBar, BorderLayout.EAST);

        // ── KPI summary strip ──────────────────────────────────────────────
        JPanel kpiStrip = buildInventoryKPIStrip();
        kpiStrip.setPreferredSize(new Dimension(0, 82));

        // ── Inventory table ────────────────────────────────────────────────
        String[] cols = {
                "ID", "SKU", "Name", "Category", "Qty",
                "Price ($)", "Cost ($)", "Margin %",
                "Total Sold", "Revenue ($)", "Profit ($)", "Status"
        };
        invModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        invTable = new JTable(invModel) {
            int hoverRow = -1;

            {
                addMouseMotionListener(new MouseMotionAdapter() {
                    public void mouseMoved(MouseEvent e) {
                        int r = rowAtPoint(e.getPoint());
                        if (r != hoverRow) {
                            hoverRow = r;
                            repaint();
                        }
                    }
                });
                addMouseListener(new MouseAdapter() {
                    public void mouseExited(MouseEvent e) {
                        hoverRow = -1;
                        repaint();
                    }

                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2) showItemDetailsDialog();
                    }
                });
            }

            @Override
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (isRowSelected(row)) {
                    c.setBackground(new Color(80, 20, 140));
                } else if (row == hoverRow) {
                    c.setBackground(new Color(45, 10, 90));
                } else {
                    c.setBackground(row % 2 == 0 ? new Color(18, 0, 38) : new Color(12, 0, 28));
                }
                c.setForeground(Color.WHITE);
                // Colour-code the Status column
                if (col == cols.length - 1) {
                    Object val = getValueAt(row, col);
                    if ("CRITICAL".equals(val)) c.setForeground(THEME.alarm);
                    else if ("LOW".equals(val)) c.setForeground(new Color(255, 180, 0));
                    else if ("OUT".equals(val)) c.setForeground(new Color(255, 80, 80));
                    else c.setForeground(new Color(50, 220, 80));
                }
                return c;
            }
        };
        styleTable(invTable);
        invTable.setAutoCreateRowSorter(true);
        rowSorter = (TableRowSorter<TableModel>) invTable.getRowSorter();
        invTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        // Right-click context menu
        JPopupMenu ctx = buildInventoryContextMenu();
        invTable.setComponentPopupMenu(ctx);

        refreshTable();

        JScrollPane tableScroll = new JScrollPane(invTable);
        tableScroll.getViewport().setBackground(new Color(12, 0, 25));
        tableScroll.setBorder(BorderFactory.createLineBorder(THEME.border, 1));

        // ── Assembly ───────────────────────────────────────────────────────
        JPanel topSection = new JPanel(new BorderLayout(0, 6));
        topSection.setOpaque(false);
        topSection.add(topBar, BorderLayout.NORTH);
        topSection.add(kpiStrip, BorderLayout.SOUTH);

        JPanel container = new JPanel(new BorderLayout(0, 6));
        container.setOpaque(false);
        container.add(topSection, BorderLayout.NORTH);
        container.add(tableScroll, BorderLayout.CENTER);
        p.add(container, BorderLayout.CENTER);
    }

    static JPanel buildInventoryKPIStrip() {
        double totalValue = inventory.stream().mapToDouble(i -> i.qty * i.price).sum();
        double totalRev = inventory.stream().mapToDouble(Item::revenue).sum();
        double totalProfit = inventory.stream().mapToDouble(Item::profit).sum();
        double avgMargin = inventory.stream().mapToDouble(Item::margin).average().orElse(0);
        long lowCount = inventory.stream().filter(Item::isLowStock).count();
        long critCount = inventory.stream().filter(Item::isCritical).count();
        long outCount = inventory.stream().filter(Item::isOutOfStock).count();

        JPanel strip = new JPanel(new GridLayout(1, 7, 8, 0));
        strip.setOpaque(false);
        strip.add(buildKPI("ASSET VALUE", "$" + DF2.format(totalValue), THEME.neon));
        strip.add(buildKPI("TOTAL REVENUE", "$" + DF2.format(totalRev), new Color(80, 200, 255)));
        strip.add(buildKPI("NET PROFIT", "$" + DF2.format(totalProfit), new Color(80, 220, 100)));
        strip.add(buildKPI("AVG MARGIN", DF1.format(avgMargin) + "%", new Color(180, 120, 255)));
        strip.add(buildKPI("LOW STOCK", lowCount + " items",
                lowCount > 0 ? new Color(255, 200, 0) : new Color(80, 220, 100)));
        strip.add(buildKPI("CRITICAL", critCount + " items",
                critCount > 0 ? THEME.alarm : new Color(80, 220, 100)));
        strip.add(buildKPI("OUT OF STOCK", outCount + " items",
                outCount > 0 ? new Color(255, 60, 60) : new Color(80, 220, 100)));
        return strip;
    }

    static JPanel buildKPI(String label, String value, Color accent) {
        JPanel kpi = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(20, 0, 45),
                        0, getHeight(), new Color(12, 0, 28)));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(accent);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 10, 10);
                g2.fillRoundRect(0, 0, getWidth() - 2, 4, 4, 4);   // top accent bar
                g2.dispose();
            }
        };
        kpi.setOpaque(false);
        kpi.setBorder(BorderFactory.createEmptyBorder(6, 7, 6, 7));
        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(THEME.subText);
        JLabel val = new JLabel(value, SwingConstants.CENTER);
        val.setFont(new Font("Segoe UI", Font.BOLD, 18));
        val.setForeground(accent);
        kpi.add(lbl, BorderLayout.NORTH);
        kpi.add(val, BorderLayout.CENTER);
        return kpi;
    }

    static JPopupMenu buildInventoryContextMenu() {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(new Color(22, 5, 48));
        JMenuItem[] items = {
                new JMenuItem("$ Sell 1 Unit"),
                new JMenuItem("+ Add 10 to Stock"),
                new JMenuItem("+ Add 50 to Stock"),
                new JMenuItem("✏ Edit Item"),
                new JMenuItem("✖ Delete Item"),
                new JMenuItem("ℹ View Details"),
        };
        for (JMenuItem mi : items) {
            mi.setBackground(new Color(22, 5, 48));
            mi.setForeground(THEME.text);
            mi.setFont(MAIN_FONT);
            menu.add(mi);
        }
        items[0].addActionListener(e -> quickSell(1));
        items[1].addActionListener(e -> quickAddStock(10));
        items[2].addActionListener(e -> quickAddStock(50));
        items[3].addActionListener(e -> showEditDialog());
        items[4].addActionListener(e -> deleteSelectedItems());
        items[5].addActionListener(e -> showItemDetailsDialog());
        return menu;
    }

    static void applyInventoryFilter(String text, String cat) {
        if (rowSorter == null) return;
        List<RowFilter<TableModel, Object>> filters = new ArrayList<>();
        if (text != null && !text.trim().isEmpty())
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(text.trim())));
        if (cat != null && !"All".equals(cat))
            filters.add(RowFilter.regexFilter("(?i)^" + Pattern.quote(cat) + "$", 3));
        rowSorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    // ── Refresh table from inventory list ─────────────────────────────────
    static void refreshTable() {
        if (invModel == null) return;
        invModel.setRowCount(0);
        for (Item i : inventory) {
            invModel.addRow(new Object[]{
                    i.id, i.sku, i.name, i.category, i.qty,
                    DF2.format(i.price), DF2.format(i.costPrice),
                    DF1.format(i.margin()), i.totalSold(),
                    DF2.format(i.revenue()), DF2.format(i.profit()),
                    i.statusLabel()
            });
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  INVENTORY DIALOGS  —  Add / Sell / Edit / Delete / Details
    // ═══════════════════════════════════════════════════════════════════════
    static void showAddItemDialog() {
        JTextField nameF = new JTextField(20);
        styleField(nameF);
        JTextField qtyF = new JTextField("0");
        styleField(qtyF);
        JTextField priceF = new JTextField("0.00");
        styleField(priceF);
        JTextField costF = new JTextField("0.00");
        styleField(costF);
        JTextField supF = new JTextField("Default Supplier");
        styleField(supF);
        JTextField thrF = new JTextField("20");
        styleField(thrF);
        JTextField noteF = new JTextField("");
        styleField(noteF);
        String[] cats = {"Grain", "Fruit", "Vegetable", "Root", "Squash", "General"};
        JComboBox<String> catBox = new JComboBox<>(cats);
        styleCombo(catBox);

        JPanel dlg = new JPanel(new GridLayout(0, 2, 8, 8));
        dlg.setBackground(new Color(15, 0, 35));
        dlg.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dlg.add(makeLbl("Item Name:"));
        dlg.add(nameF);
        dlg.add(makeLbl("Category:"));
        dlg.add(catBox);
        dlg.add(makeLbl("Quantity:"));
        dlg.add(qtyF);
        dlg.add(makeLbl("Selling Price ($):"));
        dlg.add(priceF);
        dlg.add(makeLbl("Cost Price ($):"));
        dlg.add(costF);
        dlg.add(makeLbl("Supplier:"));
        dlg.add(supF);
        dlg.add(makeLbl("Min Stock Alert:"));
        dlg.add(thrF);
        dlg.add(makeLbl("Notes:"));
        dlg.add(noteF);

        int res = JOptionPane.showConfirmDialog(
                mainFrame, dlg, "Add New Inventory Item",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res != JOptionPane.OK_OPTION) return;
        try {
            String name = nameF.getText().trim();
            int qty = Integer.parseInt(qtyF.getText().trim());
            double price = Double.parseDouble(priceF.getText().trim());
            double cost = Double.parseDouble(costF.getText().trim());
            int thr = Integer.parseInt(thrF.getText().trim());
            if (name.isEmpty() || qty < 0 || price < 0) throw new IllegalArgumentException();

            Item it = new Item(nextId(), name, qty, price);
            it.category = (String) catBox.getSelectedItem();
            it.costPrice = cost;
            it.supplier = supF.getText().trim();
            it.minStockThreshold = thr;
            it.notes = noteF.getText().trim();

            pushAndRun(new Command() {
                public void execute() {
                    inventory.add(it);
                }

                public void undo() {
                    inventory.remove(it);
                }

                public String label() {
                    return "Add item: " + name;
                }
            });
            toast("✅ Added: " + name);
            checkAchievements();
        } catch (Exception ex) {
            Sound.error();
            JOptionPane.showMessageDialog(mainFrame,
                    "Invalid input. Please check all fields.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    static void showSellDialog() {
        JTextField idF = new JTextField(8);
        styleField(idF);
        JTextField qtyF = new JTextField(8);
        styleField(qtyF);
        JPanel dlg = new JPanel(new GridLayout(0, 2, 8, 8));
        dlg.setBackground(new Color(15, 0, 35));
        dlg.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dlg.add(makeLbl("Item ID:"));
        dlg.add(idF);
        dlg.add(makeLbl("Quantity:"));
        dlg.add(qtyF);

        // Pre-fill ID from table selection
        if (invTable != null && invTable.getSelectedRow() >= 0) {
            int mRow = invTable.convertRowIndexToModel(invTable.getSelectedRow());
            idF.setText(String.valueOf(invModel.getValueAt(mRow, 0)));
        }

        int res = JOptionPane.showConfirmDialog(
                mainFrame, dlg, "Sell Item", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        try {
            int id = Integer.parseInt(idF.getText().trim());
            int qty = Integer.parseInt(qtyF.getText().trim());
            Item it = findById(id);
            if (it == null) {
                JOptionPane.showMessageDialog(mainFrame, "Item ID not found.");
                return;
            }
            if (qty <= 0) {
                JOptionPane.showMessageDialog(mainFrame, "Quantity must be > 0.");
                return;
            }
            if (it.qty < qty) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Insufficient stock — only " + it.qty + " units available.");
                return;
            }
            pushAndRun(new Command() {
                public void execute() {
                    it.qty -= qty;
                    it.sales.add(qty);
                    it.saleDates.add(System.currentTimeMillis());
                }

                public void undo() {
                    it.qty += qty;
                    if (!it.sales.isEmpty()) {
                        it.sales.remove(it.sales.size() - 1);
                        if (!it.saleDates.isEmpty()) it.saleDates.remove(it.saleDates.size() - 1);
                    }
                }

                public String label() {
                    return "Sell " + qty + " × " + it.name;
                }
            });
            toast("🛒 Sold " + qty + " × " + it.name + " — $" + DF2.format(qty * it.price));
            Sound.ok();
            checkAchievements();
        } catch (Exception ex) {
            Sound.error();
            JOptionPane.showMessageDialog(mainFrame, "Invalid input.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void showEditDialog() {
        if (invTable == null || invTable.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(mainFrame, "Please select an item first.");
            return;
        }
        int mRow = invTable.convertRowIndexToModel(invTable.getSelectedRow());
        int id = (int) invModel.getValueAt(mRow, 0);
        Item it = findById(id);
        if (it == null) return;

        JTextField nameF = new JTextField(it.name);
        styleField(nameF);
        JTextField qtyF = new JTextField(String.valueOf(it.qty));
        styleField(qtyF);
        JTextField priceF = new JTextField(String.valueOf(it.price));
        styleField(priceF);
        JTextField costF = new JTextField(String.valueOf(it.costPrice));
        styleField(costF);
        JTextField supF = new JTextField(it.supplier);
        styleField(supF);
        JTextField thrF = new JTextField(String.valueOf(it.minStockThreshold));
        styleField(thrF);
        JTextField noteF = new JTextField(it.notes);
        styleField(noteF);
        String[] cats = {"Grain", "Fruit", "Vegetable", "Root", "Squash", "General"};
        JComboBox<String> catBox = new JComboBox<>(cats);
        styleCombo(catBox);
        catBox.setSelectedItem(it.category);

        JPanel dlg = new JPanel(new GridLayout(0, 2, 8, 8));
        dlg.setBackground(new Color(15, 0, 35));
        dlg.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dlg.add(makeLbl("Name:"));
        dlg.add(nameF);
        dlg.add(makeLbl("Category:"));
        dlg.add(catBox);
        dlg.add(makeLbl("Quantity:"));
        dlg.add(qtyF);
        dlg.add(makeLbl("Selling Price ($):"));
        dlg.add(priceF);
        dlg.add(makeLbl("Cost Price ($):"));
        dlg.add(costF);
        dlg.add(makeLbl("Supplier:"));
        dlg.add(supF);
        dlg.add(makeLbl("Min Stock Alert:"));
        dlg.add(thrF);
        dlg.add(makeLbl("Notes:"));
        dlg.add(noteF);

        int res = JOptionPane.showConfirmDialog(
                mainFrame, dlg, "Edit: " + it.name,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        try {
            // Snapshot old values for undo
            final String oName = it.name;
            final int oQty = it.qty;
            final double oPrice = it.price;
            final double oCost = it.costPrice;
            final String oCat = it.category;
            final String oSup = it.supplier;
            final int oThr = it.minStockThreshold;
            final String oNote = it.notes;

            final String nName = nameF.getText().trim();
            final int nQty = Integer.parseInt(qtyF.getText().trim());
            final double nPri = Double.parseDouble(priceF.getText().trim());
            final double nCost = Double.parseDouble(costF.getText().trim());
            final String nCat = (String) catBox.getSelectedItem();
            final String nSup = supF.getText().trim();
            final int nThr = Integer.parseInt(thrF.getText().trim());
            final String nNote = noteF.getText().trim();

            pushAndRun(new Command() {
                public void execute() {
                    it.name = nName;
                    it.qty = nQty;
                    it.price = nPri;
                    it.costPrice = nCost;
                    it.category = nCat;
                    it.supplier = nSup;
                    it.minStockThreshold = nThr;
                    it.notes = nNote;
                }

                public void undo() {
                    it.name = oName;
                    it.qty = oQty;
                    it.price = oPrice;
                    it.costPrice = oCost;
                    it.category = oCat;
                    it.supplier = oSup;
                    it.minStockThreshold = oThr;
                    it.notes = oNote;
                }

                public String label() {
                    return "Edit item: " + nName;
                }
            });
            toast("✏ Updated: " + nName);
        } catch (Exception ex) {
            Sound.error();
            JOptionPane.showMessageDialog(mainFrame, "Invalid input.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void deleteSelectedItems() {
        if (invTable == null || invTable.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(mainFrame, "Please select item(s) to delete.");
            return;
        }
        int[] selRows = invTable.getSelectedRows();
        int[] ids = new int[selRows.length];
        for (int i = 0; i < selRows.length; i++)
            ids[i] = (int) invModel.getValueAt(invTable.convertRowIndexToModel(selRows[i]), 0);

        int confirm = JOptionPane.showConfirmDialog(mainFrame,
                "Delete " + ids.length + " selected item(s)? This cannot be easily undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        List<Item> toRemove = new ArrayList<>();
        for (int id : ids) {
            Item it = findById(id);
            if (it != null) toRemove.add(it);
        }

        pushAndRun(new Command() {
            public void execute() {
                inventory.removeAll(toRemove);
            }

            public void undo() {
                inventory.addAll(toRemove);
            }

            public String label() {
                return "Delete " + toRemove.size() + " item(s)";
            }
        });
        toast("🗑 Deleted " + toRemove.size() + " item(s).");
    }

    static void showItemDetailsDialog() {
        if (invTable == null || invTable.getSelectedRow() < 0) return;
        int mRow = invTable.convertRowIndexToModel(invTable.getSelectedRow());
        int id = (int) invModel.getValueAt(mRow, 0);
        Item i = findById(id);
        if (i == null) return;

        String sep = "═".repeat(44);
        String info =
                "\n  " + sep +
                        "\n  ITEM DETAILS — " + i.name.toUpperCase() +
                        "\n  " + sep +
                        "\n  ID           : " + i.id +
                        "\n  SKU          : " + i.sku +
                        "\n  Name         : " + i.name +
                        "\n  Category     : " + i.category +
                        "\n  Supplier     : " + i.supplier +
                        "\n  Notes        : " + (i.notes.isEmpty() ? "—" : i.notes) +
                        "\n" +
                        "\n  STOCK" +
                        "\n  Current Qty  : " + i.qty +
                        "\n  Min Alert    : " + i.minStockThreshold +
                        "\n  Status       : " + i.statusLabel() +
                        "\n  Days Left    : " + DF1.format(i.daysRemaining()) + " days" +
                        "\n  Forecast     : " + DF1.format(i.forecastNextSale()) + " units/day" +
                        "\n  Suggest Ord. : " + i.suggestedReorder() + " units" +
                        "\n" +
                        "\n  FINANCIALS" +
                        "\n  Sell Price   : $" + DF2.format(i.price) +
                        "\n  Cost Price   : $" + DF2.format(i.costPrice) +
                        "\n  Margin       : " + DF1.format(i.margin()) + "%" +
                        "\n  Total Sold   : " + i.totalSold() + " units" +
                        "\n  Revenue      : $" + DF2.format(i.revenue()) +
                        "\n  Profit       : $" + DF2.format(i.profit()) +
                        "\n  Gross Profit : $" + DF2.format(i.grossProfit()) +
                        "\n" +
                        "\n  Added        : " + SDF_DATE.format(new Date(i.dateAdded)) +
                        "\n  " + sep + "\n";

        JTextArea ta = new JTextArea(info);
        ta.setFont(new Font("Consolas", Font.PLAIN, 13));
        ta.setBackground(new Color(15, 0, 35));
        ta.setForeground(Color.WHITE);
        ta.setEditable(false);
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(480, 420));
        JOptionPane.showMessageDialog(mainFrame, sp, "Item Details", JOptionPane.PLAIN_MESSAGE);
    }

    static void quickSell(int qty) {
        if (invTable == null || invTable.getSelectedRow() < 0) return;
        int mRow = invTable.convertRowIndexToModel(invTable.getSelectedRow());
        int id = (int) invModel.getValueAt(mRow, 0);
        Item it = findById(id);
        if (it != null && it.qty >= qty) {
            pushAndRun(new Command() {
                public void execute() {
                    it.qty -= qty;
                    it.sales.add(qty);
                    it.saleDates.add(System.currentTimeMillis());
                }

                public void undo() {
                    it.qty += qty;
                    if (!it.sales.isEmpty()) {
                        it.sales.remove(it.sales.size() - 1);
                        if (!it.saleDates.isEmpty()) it.saleDates.remove(it.saleDates.size() - 1);
                    }
                }

                public String label() {
                    return "Quick sell " + qty + " × " + it.name;
                }
            });
            toast("🛒 Quick sold " + qty + " × " + it.name);
            Sound.ok();
            checkAchievements();
        }
    }

    static void quickAddStock(int qty) {
        if (invTable == null || invTable.getSelectedRow() < 0) return;
        int mRow = invTable.convertRowIndexToModel(invTable.getSelectedRow());
        int id = (int) invModel.getValueAt(mRow, 0);
        Item it = findById(id);
        if (it != null) {
            pushAndRun(new Command() {
                public void execute() {
                    it.qty += qty;
                }

                public void undo() {
                    it.qty -= qty;
                }

                public String label() {
                    return "Add " + qty + " stock to " + it.name;
                }
            });
            toast("📦 Added " + qty + " to " + it.name);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  CSV IMPORT / EXPORT
    // ═══════════════════════════════════════════════════════════════════════
    static void exportCSV() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("inventory_export.csv"));
        if (fc.showSaveDialog(mainFrame) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(fc.getSelectedFile()), StandardCharsets.UTF_8))) {
            pw.println("id,sku,name,category,qty,price,costPrice,supplier,minStock,totalSold,revenue,profit,margin,notes");
            for (Item i : inventory) {
                pw.printf("%d,%s,%s,%s,%d,%.2f,%.2f,%s,%d,%d,%.2f,%.2f,%.2f,%s%n",
                        i.id, esc(i.sku), esc(i.name), esc(i.category),
                        i.qty, i.price, i.costPrice, esc(i.supplier),
                        i.minStockThreshold, i.totalSold(),
                        i.revenue(), i.profit(), i.margin(), esc(i.notes));
            }
            toast("📈 Exported " + inventory.size() + " items to CSV.");
        } catch (Exception ex) {
            Sound.error();
            JOptionPane.showMessageDialog(mainFrame, "CSV export failed:\n" + ex.getMessage());
        }
    }

    static void importCSV() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(mainFrame) != JFileChooser.APPROVE_OPTION) return;
        try {
            List<String> lines = Files.readAllLines(fc.getSelectedFile().toPath(), StandardCharsets.UTF_8);
            int imported = 0;
            for (int i = 1; i < lines.size(); i++) {
                String[] cols = parseCSVLine(lines.get(i));
                if (cols.length < 4) continue;
                Item it = new Item(nextId(), cols[2], parseInt(cols[4], 0), parseDouble(cols[5], 0));
                if (cols.length > 3) it.category = cols[3];
                if (cols.length > 6) it.costPrice = parseDouble(cols[6], 0);
                if (cols.length > 7) it.supplier = cols[7];
                if (cols.length > 8) it.minStockThreshold = parseInt(cols[8], 20);
                if (cols.length > 13) it.notes = cols[13];
                inventory.add(it);
                imported++;
            }
            refreshTable();
            toast("⬆ Imported " + imported + " items from CSV.");
        } catch (Exception ex) {
            Sound.error();
            JOptionPane.showMessageDialog(mainFrame, "CSV import failed:\n" + ex.getMessage());
        }
    }

    static String esc(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception ex) {
            return def;
        }
    }

    static double parseDouble(String s, double d) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception ex) {
            return d;
        }
    }

    static String[] parseCSVLine(String line) {
        List<String> result = new ArrayList<>();
        boolean inQ = false;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQ && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    sb.append('"');
                    i++;
                } else inQ = !inQ;
            } else if (c == ',' && !inQ) {
                result.add(sb.toString());
                sb.setLength(0);
            } else sb.append(c);
        }
        result.add(sb.toString());
        return result.toArray(new String[0]);
    }

    // ── HTML report export ─────────────────────────────────────────────────
    static void exportReportHTML() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("farmsat_report.html"));
        if (fc.showSaveDialog(mainFrame) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(fc.getSelectedFile()), StandardCharsets.UTF_8))) {

            double totalVal = inventory.stream().mapToDouble(i -> i.qty * i.price).sum();
            double totalRev = inventory.stream().mapToDouble(Item::revenue).sum();
            double totalProfit = inventory.stream().mapToDouble(Item::profit).sum();

            pw.println("<!DOCTYPE html><html lang='en'><head>");
            pw.println("<meta charset='UTF-8'>");
            pw.println("<title>FARMSAT PRO ULTRA — Monthly Report</title>");
            pw.println("<style>");
            pw.println("  body { font-family: 'Segoe UI', Arial; background: #0a0010; color: #fff; padding: 32px; }");
            pw.println("  h1   { color: #a855f7; font-size: 32px; }");
            pw.println("  h2   { color: #c084fc; border-bottom: 2px solid #3b0764; padding-bottom: 8px; }");
            pw.println("  .kpi { display: inline-block; background: #15002a; border: 2px solid #7c3aed;");
            pw.println("         border-radius: 10px; padding: 14px 22px; margin: 8px; min-width: 160px; }");
            pw.println("  .kv  { font-size: 24px; color: #a855f7; font-weight: bold; }");
            pw.println("  .kl  { color: #c084fc; font-size: 12px; margin-bottom: 4px; }");
            pw.println("  table { border-collapse: collapse; width: 100%; margin-top: 12px; }");
            pw.println("  th    { background: #1a003a; color: #a855f7; padding: 10px; text-align: left; }");
            pw.println("  td    { border: 1px solid #2a0050; padding: 8px; }");
            pw.println("  tr:nth-child(even) { background: #12002a; }");
            pw.println("  tr:nth-child(odd)  { background: #0e001f; }");
            pw.println("</style></head><body>");

            pw.println("<h1>⚡ FARMSAT PRO ULTRA — Monthly Report</h1>");
            pw.println("<p style='color:#c084fc'>Generated: " + SDF_DATETIME.format(new Date()) + "</p>");

            pw.println("<div class='kpi'><div class='kl'>ASSET VALUE</div><div class='kv'>$" + DF2.format(totalVal) + "</div></div>");
            pw.println("<div class='kpi'><div class='kl'>TOTAL REVENUE</div><div class='kv'>$" + DF2.format(totalRev) + "</div></div>");
            pw.println("<div class='kpi'><div class='kl'>NET PROFIT</div><div class='kv'>$" + DF2.format(totalProfit) + "</div></div>");
            pw.println("<div class='kpi'><div class='kl'>ACTIVE SKUs</div><div class='kv'>" + inventory.size() + "</div></div>");

            pw.println("<h2>Inventory Summary</h2>");
            pw.println("<table><tr><th>ID</th><th>Name</th><th>Category</th><th>Qty</th>"
                    + "<th>Price</th><th>Cost</th><th>Margin%</th>"
                    + "<th>Sold</th><th>Revenue</th><th>Profit</th><th>Status</th></tr>");
            for (Item i : inventory) {
                pw.printf("<tr><td>%d</td><td>%s</td><td>%s</td><td>%d</td>"
                                + "<td>$%.2f</td><td>$%.2f</td><td>%.1f%%</td>"
                                + "<td>%d</td><td>$%.2f</td><td>$%.2f</td><td>%s</td></tr>%n",
                        i.id, htmlEsc(i.name), htmlEsc(i.category), i.qty,
                        i.price, i.costPrice, i.margin(),
                        i.totalSold(), i.revenue(), i.profit(), i.statusLabel());
            }
            pw.println("</table>");

            pw.println("<h2>Security Events (last 20)</h2>");
            pw.println("<table><tr><th>Time</th><th>Type</th><th>Severity</th><th>Description</th><th>IP</th></tr>");
            int secMax = Math.min(20, IDS.eventLog.size());
            for (int k = 0; k < secMax; k++) {
                SecurityEvent ev = IDS.eventLog.get(k);
                pw.printf("<tr><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>%n",
                        ev.formattedTime(), ev.type, ev.severity,
                        htmlEsc(ev.description), ev.sourceIP);
            }
            pw.println("</table></body></html>");

            toast("📄 HTML report exported: " + fc.getSelectedFile().getName());
        } catch (Exception ex) {
            Sound.error();
            JOptionPane.showMessageDialog(mainFrame, "HTML export failed:\n" + ex.getMessage());
        }
    }

    static String htmlEsc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MODULE 2  —  AI ANALYTICS
    // ═══════════════════════════════════════════════════════════════════════
    static void buildAnalyticsPanel(JPanel p) {
        p.setLayout(new GridLayout(1, 2, 16, 0));

        // ── Left column: liquid bars + bar chart ───────────────────────────
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(new Color(15, 0, 35));
        left.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(THEME.border, 1),
                " NEURAL ENGINE STATUS ", TitledBorder.LEFT, TitledBorder.TOP,
                MAIN_FONT, THEME.subText));

        String[] metricLabels = {
                "Market Demand Analysis", "Weather Impact Model",
                "Supply Chain Forecast", "Price Elasticity Index",
                "Consumer Sentiment Score", "Competitor Price Watch",
                "Seasonal Pattern Match", "Inventory Risk Factor"
        };
        int[] metricValues = {82, 74, 91, 67, 88, 79, 95, 61};

        for (int idx = 0; idx < metricLabels.length; idx++) {
            left.add(Box.createRigidArea(new Dimension(0, 6)));
            JLabel lbl = new JLabel("  " + metricLabels[idx]);
            lbl.setForeground(THEME.subText);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lbl.setAlignmentX(0f);
            left.add(lbl);
            LiquidProgressBar bar = new LiquidProgressBar(metricValues[idx],
                    idx % 2 == 0 ? THEME.neon : new Color(200, 100, 255));
            bar.setMaximumSize(new Dimension(9999, 28));
            bar.setAlignmentX(0f);
            left.add(bar);
        }

        left.add(Box.createRigidArea(new Dimension(0, 10)));
        BarChartPanel barChart = new BarChartPanel("Revenue by Item", inventory);
        barChart.setMaximumSize(new Dimension(9999, 200));
        barChart.setAlignmentX(0f);
        left.add(barChart);

        // ── Right column: AI console + pie chart ───────────────────────────
        JPanel right = new JPanel(new BorderLayout(0, 0));
        right.setBackground(new Color(5, 0, 12));
        right.setBorder(BorderFactory.createLineBorder(THEME.border, 1));

        JLabel consoleHdr = new JLabel("  ◈ AI ANALYSIS CONSOLE — LIVE FEED");
        consoleHdr.setFont(MONO_BOLD);
        consoleHdr.setForeground(THEME.neon);
        consoleHdr.setBackground(new Color(10, 0, 25));
        consoleHdr.setOpaque(true);
        consoleHdr.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, THEME.border),
                BorderFactory.createEmptyBorder(5, 0, 5, 0)));

        JTextArea console = new JTextArea();
        console.setBackground(new Color(5, 0, 12));
        console.setForeground(new Color(180, 120, 255));
        console.setFont(new Font("Monospaced", Font.PLAIN, 13));
        console.setEditable(false);
        console.setLineWrap(true);
        console.setWrapStyleWord(true);

        PieChartPanel pie = new PieChartPanel("Stock Distribution", inventory);
        pie.setPreferredSize(new Dimension(0, 210));

        right.add(consoleHdr, BorderLayout.NORTH);
        right.add(new JScrollPane(console) {{
            setBorder(null);
        }}, BorderLayout.CENTER);
        right.add(pie, BorderLayout.SOUTH);

        // Build AI analysis text dynamically from live inventory data
        StringBuilder sb = new StringBuilder();
        sb.append("╔════════════════════════════════════════════╗\n");
        sb.append("║   FARMSAT AI ENGINE v2.0 — DEEP LEARNING   ║\n");
        sb.append("╚════════════════════════════════════════════╝\n\n");
        sb.append("LOADING MODEL [farmsat_neural_v2]........... ✓\n");
        sb.append("LINKING WEATHER API......................... ✓\n");
        sb.append("BINDING MARKET DATA FEED................... ✓\n");
        sb.append("INDEXING " + inventory.size() + " SKUs in inventory......... ✓\n\n");
        sb.append("══════════ LIVE INSIGHTS ══════════════════════\n\n");

        // Top performer
        inventory.stream().max(Comparator.comparingDouble(Item::revenue)).ifPresent(top ->
                sb.append(">> TOP PERFORMER: " + top.name
                        + " — $" + DF2.format(top.revenue()) + " revenue\n\n"));

        // Critical alerts
        inventory.stream().filter(Item::isLowStock).forEach(low -> {
            sb.append(">> ⚠ LOW STOCK: " + low.name + " — " + low.qty + " units left\n");
            sb.append("   RECOMMEND: Order " + low.suggestedReorder() + " units within 48h\n\n");
        });

        sb.append(">> WHEAT: Prices projected +12% (drought Q3)\n");
        sb.append(">> TREND: Organic demand up 24% year-over-year\n");
        sb.append(">> ALERT: FarmCorp undercutting Pumpkin by -8%\n");
        sb.append(">> WINDOW: Optimal restock window next 3-5 days\n\n");
        sb.append("══════════ PER-ITEM FORECAST ══════════════════\n\n");

        for (Item i : inventory) {
            int daysLeft = (int) i.daysRemaining();
            String risk = daysLeft < 3 ? " ← URGENT" : daysLeft < 7 ? " ← WATCH" : "";
            sb.append(String.format("  • %-20s  %4.1f/day  →  %3d days%s\n",
                    i.name, i.forecastNextSale(), daysLeft, risk));
        }

        double totalRev = inventory.stream().mapToDouble(Item::revenue).sum();
        sb.append("\n══════════ FINANCIAL SUMMARY ══════════════════\n\n");
        sb.append("  Total Revenue (all time) : $" + DF2.format(totalRev) + "\n");
        sb.append("  Projected Monthly        : $" + DF2.format(totalRev * 1.15) + "\n");
        sb.append("  Risk Score               : " + (IDS.currentThreat.ordinal() * 25) + "%\n");
        sb.append("\n>>> ANALYSIS COMPLETE. STANDING BY...\n");

        // Typewriter effect
        String aiText = sb.toString();
        javax.swing.Timer typeTimer = new javax.swing.Timer(15, null);
        final int[] idx = {0};
        typeTimer.addActionListener(e -> {
            if (idx[0] < aiText.length()) {
                console.append(String.valueOf(aiText.charAt(idx[0]++)));
            } else {
                ((javax.swing.Timer) e.getSource()).stop();
            }
        });
        typeTimer.start();

        p.add(left);
        p.add(right);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MODULE 3  —  REPORTS
    // ═══════════════════════════════════════════════════════════════════════
    static void buildReportsPanel(JPanel p) {
        earnedBadges.add("Analyst");

        double totalVal = inventory.stream().mapToDouble(i -> i.qty * i.price).sum();
        double totalRev = inventory.stream().mapToDouble(Item::revenue).sum();
        double totalProfit = inventory.stream().mapToDouble(Item::profit).sum();
        double avgMargin = inventory.stream().mapToDouble(Item::margin).average().orElse(0);
        long lowCount = inventory.stream().filter(Item::isLowStock).count();

        // Report text area
        JTextArea report = new JTextArea();
        report.setFont(new Font("Consolas", Font.BOLD, 14));
        report.setBackground(new Color(15, 0, 35));
        report.setForeground(THEME.text);
        report.setEditable(false);
        report.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(THEME.border, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        String divider = "═".repeat(54);
        report.setText(
                "\n  " + divider + "\n"
                        + "       OFFICIAL MONTHLY REPORT — FARMSAT PRO ULTRA\n"
                        + "                  " + SDF_DATE.format(new Date()) + "\n"
                        + "  " + divider + "\n\n"
                        + "  TOTAL ASSET VALUE         :  $" + DF2.format(totalVal) + "\n"
                        + "  TOTAL REVENUE (YTD)       :  $" + DF2.format(totalRev) + "\n"
                        + "  NET PROFIT (YTD)          :  $" + DF2.format(totalProfit) + "\n"
                        + "  AVERAGE PROFIT MARGIN     :  " + DF1.format(avgMargin) + "%\n"
                        + "  ACTIVE SKUs               :  " + inventory.size() + "\n"
                        + "  LOW STOCK ALERTS          :  " + lowCount + "\n"
                        + "  WAREHOUSE CAPACITY USED   :  ~42%\n"
                        + "  IDS THREAT LEVEL          :  " + IDS.currentThreat.name() + "\n\n"
                        + "  FINANCIAL HEALTH          :  "
                        + (totalProfit > 0 ? "✅ EXCELLENT" : "⚠ REVIEW NEEDED") + "\n"
                        + "  SECURITY AUDIT STATUS     :  PENDING\n"
                        + "  NEXT SCHEDULED AUDIT      :  "
                        + SDF_DATE.format(new Date(System.currentTimeMillis() + 7L * 86400000)) + "\n"
                        + "\n  " + divider + "\n");

        // Charts row
        JPanel charts = new JPanel(new GridLayout(1, 3, 12, 0));
        charts.setOpaque(false);
        charts.setPreferredSize(new Dimension(0, 260));
        charts.add(new BarChartPanel("Revenue by Item", inventory));
        charts.add(new PieChartPanel("Stock Share", inventory));
        charts.add(new LineChartPanel("Sales Trend", inventory));

        // Buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        btns.setOpaque(false);
        JButton htmlBtn = makeBtn("📄 EXPORT HTML", THEME.neon);
        JButton csvBtn = makeBtn("📈 EXPORT CSV", new Color(80, 180, 100));
        JButton prtBtn = makeBtn("🖨 PRINT", new Color(80, 140, 200));
        htmlBtn.addActionListener(e -> exportReportHTML());
        csvBtn.addActionListener(e -> exportCSV());
        prtBtn.addActionListener(e -> toast("🖨 Sending to print queue..."));
        btns.add(htmlBtn);
        btns.add(csvBtn);
        btns.add(prtBtn);

        JScrollPane scrollReport = new JScrollPane(report);
        scrollReport.setBorder(null);
        scrollReport.setPreferredSize(new Dimension(0, 280));

        JPanel container = new JPanel(new BorderLayout(0, 10));
        container.setOpaque(false);
        container.add(scrollReport, BorderLayout.NORTH);
        container.add(charts, BorderLayout.CENTER);
        container.add(btns, BorderLayout.SOUTH);
        p.add(container, BorderLayout.CENTER);
    }


    // ═══════════════════════════════════════════════════════════════════════
    //  MODULE 4  —  MARKET SIMULATION
    // ═══════════════════════════════════════════════════════════════════════
    static void buildSimulationPanel(JPanel p) {
        SimulationCanvas canvas = new SimulationCanvas();

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        top.setOpaque(false);
        JButton runBtn = makeBtn("▶ RUN MARKET DAY", THEME.alarm);
        JButton stopBtn = makeBtn("■ STOP", new Color(80, 80, 80));
        JButton resetBtn = makeBtn("↺ RESET", new Color(80, 40, 140));
        runBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel speedLbl = makeLbl("  Speed:");
        JSlider speed = new JSlider(1, 5, 2);
        speed.setOpaque(false);
        speed.setForeground(THEME.subText);
        speed.setPreferredSize(new Dimension(110, 30));
        speed.setMajorTickSpacing(1);
        speed.setPaintTicks(true);
        speed.setPaintLabels(true);
        runBtn.addActionListener(e -> canvas.start(speed.getValue()));
        stopBtn.addActionListener(e -> canvas.stop());
        resetBtn.addActionListener(e -> canvas.reset());
        top.add(runBtn);
        top.add(stopBtn);
        top.add(resetBtn);
        top.add(speedLbl);
        top.add(speed);

        // Stats strip (4 KPIs, refreshed by canvas)
        JPanel stats = new JPanel(new GridLayout(1, 4, 8, 0));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(0, 82));
        stats.add(buildKPI("CUSTOMERS ACTIVE", "0", new Color(200, 150, 255)));
        stats.add(buildKPI("TRANSACTIONS", "0 today", new Color(80, 200, 255)));
        stats.add(buildKPI("SIM REVENUE", "$0.00", new Color(80, 220, 100)));
        stats.add(buildKPI("BUSIEST ITEM", "—", THEME.neon));
        canvas.statsPanel = stats;

        JPanel north = new JPanel(new BorderLayout(0, 4));
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(stats, BorderLayout.SOUTH);

        p.add(north, BorderLayout.NORTH);
        p.add(canvas, BorderLayout.CENTER);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MODULE 5  —  FORECAST
    // ═══════════════════════════════════════════════════════════════════════
    static void buildForecastPanel(JPanel p) {
        JPanel container = new JPanel(new BorderLayout(0, 10));
        container.setOpaque(false);

        ForecastChartPanel fChart = new ForecastChartPanel(inventory);
        fChart.setPreferredSize(new Dimension(0, 210));

        String[] fCols = {
                "Item", "Category", "Stock", "Daily Forecast",
                "Days Left", "Reorder Qty", "Trend", "Risk"
        };
        DefaultTableModel fModel = new DefaultTableModel(fCols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (Item i : inventory) {
            double pred = i.forecastNextSale();
            double days = i.daysRemaining();
            String trend = (!i.sales.isEmpty() && i.sales.size() >= 2
                    && i.sales.get(i.sales.size() - 1) > i.sales.get(i.sales.size() - 2))
                    ? "↑ UP" : "↓ DOWN";
            String risk = days < 3 ? "🔴 URGENT"
                    : days < 7 ? "🟡 WATCH"
                    : "🟢 SAFE";
            fModel.addRow(new Object[]{
                    i.name, i.category, i.qty,
                    DF1.format(pred), (int) days, i.suggestedReorder(), trend, risk
            });
        }
        JTable fTable = new JTable(fModel);
        styleTable(fTable);
        fTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                c.setBackground(row % 2 == 0 ? new Color(18, 0, 38) : new Color(12, 0, 28));
                c.setForeground(Color.WHITE);
                if (sel) c.setBackground(new Color(80, 20, 140));
                if (col == 7 && val != null) {
                    String s = val.toString();
                    if (s.contains("URGENT")) c.setForeground(THEME.alarm);
                    else if (s.contains("WATCH")) c.setForeground(new Color(255, 200, 0));
                    else c.setForeground(new Color(50, 220, 80));
                }
                return c;
            }
        });

        JScrollPane fScroll = new JScrollPane(fTable);
        fScroll.getViewport().setBackground(new Color(12, 0, 25));
        fScroll.setBorder(BorderFactory.createLineBorder(THEME.border, 1));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        btnRow.setOpaque(false);
        JButton autoBtn = makeBtn("🔄 AUTO-REORDER ALL AT-RISK ITEMS", THEME.neon);
        autoBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        autoBtn.addActionListener(e -> {
            int count = 0;
            for (Item i : inventory) {
                if (i.daysRemaining() < 5) {
                    final int add = i.suggestedReorder();
                    final Item ref = i;
                    pushAndRun(new Command() {
                        public void execute() {
                            ref.qty += add;
                        }

                        public void undo() {
                            ref.qty -= add;
                        }

                        public String label() {
                            return "Auto-reorder " + add + " × " + ref.name;
                        }
                    });
                    count++;
                }
            }
            toast("🔄 Auto-reordered " + count + " at-risk items.");
            checkAchievements();
            switchPanel("Forecast");
        });
        btnRow.add(autoBtn);

        container.add(fChart, BorderLayout.NORTH);
        container.add(fScroll, BorderLayout.CENTER);
        container.add(btnRow, BorderLayout.SOUTH);
        p.add(container, BorderLayout.CENTER);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MODULE 6  —  TOP REVENUE
    // ═══════════════════════════════════════════════════════════════════════
    static void buildTopRevenuePanel(JPanel p) {
        List<Item> sorted = new ArrayList<>(inventory);
        sorted.sort((a, b) -> Double.compare(b.revenue(), a.revenue()));

        JPanel container = new JPanel(new BorderLayout(0, 10));
        container.setOpaque(false);

        // Podium (top 3)
        if (!sorted.isEmpty()) {
            JPanel podium = new JPanel(new GridLayout(1, Math.min(3, sorted.size()), 14, 0));
            podium.setOpaque(false);
            podium.setPreferredSize(new Dimension(0, 125));
            String[] medals = {"🥇 #1", "🥈 #2", "🥉 #3"};
            Color[] mColors = {new Color(255, 215, 0), new Color(192, 192, 192), new Color(205, 127, 50)};
            for (int i = 0; i < Math.min(3, sorted.size()); i++) {
                Item it = sorted.get(i);
                podium.add(buildPodiumCard(medals[i], it.name,
                        "$" + DF2.format(it.revenue()), mColors[i]));
            }
            container.add(podium, BorderLayout.NORTH);
        }

        // Revenue bar chart
        BarChartPanel chart = new BarChartPanel("Revenue Comparison", sorted);
        chart.setPreferredSize(new Dimension(0, 220));

        // Table
        String[] rCols = {"Rank", "Item", "Category", "Total Sold", "Revenue ($)", "Profit ($)", "Margin %", "Supplier"};
        DefaultTableModel rModel = new DefaultTableModel(rCols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        int rank = 1;
        for (Item i : sorted) {
            rModel.addRow(new Object[]{
                    rank++, i.name, i.category, i.totalSold(),
                    "$" + DF2.format(i.revenue()), "$" + DF2.format(i.profit()),
                    DF1.format(i.margin()) + "%", i.supplier
            });
        }
        JTable rTable = new JTable(rModel);
        styleTable(rTable);
        JScrollPane rScroll = new JScrollPane(rTable);
        rScroll.getViewport().setBackground(new Color(12, 0, 25));
        rScroll.setBorder(BorderFactory.createLineBorder(THEME.border, 1));

        container.add(chart, BorderLayout.CENTER);
        container.add(rScroll, BorderLayout.SOUTH);
        p.add(container, BorderLayout.CENTER);
    }

    static JPanel buildPodiumCard(String rank, String name, String value, Color accent) {
        JPanel card = new JPanel(new GridLayout(3, 1, 0, 3)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(30, 5, 65),
                        0, getHeight(), new Color(15, 0, 35)));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(accent);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JLabel rl = new JLabel(rank, SwingConstants.CENTER);
        rl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        rl.setForeground(accent);
        JLabel nl = new JLabel(name, SwingConstants.CENTER);
        nl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nl.setForeground(Color.WHITE);
        JLabel vl = new JLabel(value, SwingConstants.CENTER);
        vl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        vl.setForeground(accent);
        card.add(rl);
        card.add(nl);
        card.add(vl);
        return card;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MODULE 7  —  QUICK REORDER
    // ═══════════════════════════════════════════════════════════════════════
    static void buildQuickReorderPanel(JPanel p) {
        List<Item> lowItems = new ArrayList<>();
        for (Item i : inventory) if (i.isLowStock()) lowItems.add(i);
        lowItems.sort(Comparator.comparingInt(a -> a.qty));

        if (lowItems.isEmpty()) {
            // All-clear panel
            JPanel ok = new JPanel(new GridBagLayout());
            ok.setOpaque(false);
            JPanel card = new JPanel(new GridLayout(3, 1, 0, 10)) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setPaint(new GradientPaint(0, 0, new Color(0, 30, 10), 0, getHeight(), new Color(0, 15, 5)));
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                    g2.setColor(new Color(50, 220, 80));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 20, 20);
                    g2.dispose();
                }
            };
            card.setOpaque(false);
            card.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
            card.setPreferredSize(new Dimension(500, 160));
            JLabel icon = new JLabel("✅", SwingConstants.CENTER);
            icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
            JLabel msg = new JLabel("ALL STOCK LEVELS HEALTHY", SwingConstants.CENTER);
            msg.setFont(new Font("Segoe UI", Font.BOLD, 26));
            msg.setForeground(new Color(50, 220, 80));
            JLabel sub = new JLabel("No items need reordering at this time.", SwingConstants.CENTER);
            sub.setFont(MAIN_FONT);
            sub.setForeground(THEME.subText);
            card.add(icon);
            card.add(msg);
            card.add(sub);
            ok.add(card);
            p.add(ok, BorderLayout.CENTER);
        } else {
            // Item cards
            JPanel list = new JPanel();
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            list.setBackground(THEME.bg);

            for (Item i : lowItems) {
                Color borderCol = i.isCritical() ? THEME.alarm : new Color(255, 180, 0);
                JPanel row = new JPanel(new BorderLayout(12, 0)) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setPaint(new GradientPaint(0, 0, new Color(30, 0, 60),
                                getWidth(), 0, new Color(15, 0, 35)));
                        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                        g2.setColor(borderCol);
                        g2.setStroke(new BasicStroke(1.5f));
                        g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 10, 10);
                        g2.setColor(borderCol);
                        g2.fillRect(0, 0, 6, getHeight());
                        g2.dispose();
                    }
                };
                row.setOpaque(false);
                row.setMaximumSize(new Dimension(9999, 70));
                row.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

                // Info section
                JPanel info = new JPanel(new GridLayout(3, 1, 0, 2));
                info.setOpaque(false);
                JLabel nameL = new JLabel((i.isCritical() ? "🔴" : "🟡") + "  "
                        + i.name + " — " + i.category);
                nameL.setFont(new Font("Segoe UI", Font.BOLD, 15));
                nameL.setForeground(borderCol);
                JLabel detL = new JLabel("  Stock: " + i.qty
                        + "  |  Min: " + i.minStockThreshold
                        + "  |  Supplier: " + i.supplier
                        + "  |  Forecast: " + DF1.format(i.forecastNextSale()) + "/day"
                        + "  |  Days left: " + DF0.format(i.daysRemaining()));
                detL.setFont(SMALL_FONT);
                detL.setForeground(THEME.subText);
                JLabel finL = new JLabel("  Sell: $" + DF2.format(i.price)
                        + "  |  Margin: " + DF1.format(i.margin()) + "%"
                        + "  |  SKU: " + i.sku);
                finL.setFont(SMALL_FONT);
                finL.setForeground(new Color(160, 120, 200));
                info.add(nameL);
                info.add(detL);
                info.add(finL);

                // Buttons
                JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
                btns.setOpaque(false);
                JButton orderBtn = makeBtn("ORDER " + i.suggestedReorder() + " UNITS", THEME.neon);
                JButton customBtn = makeBtn("CUSTOM QTY", new Color(100, 60, 160));
                orderBtn.addActionListener(e -> {
                    final int add = i.suggestedReorder();
                    pushAndRun(new Command() {
                        public void execute() {
                            i.qty += add;
                        }

                        public void undo() {
                            i.qty -= add;
                        }

                        public String label() {
                            return "Reorder " + add + " × " + i.name;
                        }
                    });
                    toast("✅ Ordered " + add + " units of " + i.name);
                    earnedBadges.add("Reorder Master");
                    checkAchievements();
                    switchPanel("Quick Reorder");
                });
                customBtn.addActionListener(e -> {
                    String in = JOptionPane.showInputDialog(mainFrame,
                            "Enter quantity for " + i.name + ":", "50");
                    if (in != null) {
                        try {
                            int qty = Integer.parseInt(in.trim());
                            if (qty <= 0) return;
                            pushAndRun(new Command() {
                                public void execute() {
                                    i.qty += qty;
                                }

                                public void undo() {
                                    i.qty -= qty;
                                }

                                public String label() {
                                    return "Custom reorder " + qty + " × " + i.name;
                                }
                            });
                            toast("✅ Ordered " + qty + " units of " + i.name);
                            switchPanel("Quick Reorder");
                        } catch (Exception ex) {
                            Sound.error();
                        }
                    }
                });
                btns.add(customBtn);
                btns.add(orderBtn);
                row.add(info, BorderLayout.CENTER);
                row.add(btns, BorderLayout.EAST);
                list.add(Box.createRigidArea(new Dimension(0, 6)));
                list.add(row);
            }

            JScrollPane scroll = new JScrollPane(list);
            scroll.getViewport().setBackground(THEME.bg);
            scroll.setBorder(null);

            // Bulk reorder button
            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
            bottom.setOpaque(false);
            JLabel countLbl = makeLbl("  " + lowItems.size() + " item(s) need attention");
            countLbl.setForeground(THEME.alarm);
            JButton bulkBtn = makeBtn("🔄 BULK REORDER ALL " + lowItems.size() + " ITEMS",
                    new Color(80, 160, 255));
            bulkBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
            bulkBtn.addActionListener(e -> {
                for (Item i : lowItems) {
                    final int add = i.suggestedReorder();
                    pushAndRun(new Command() {
                        public void execute() {
                            i.qty += add;
                        }

                        public void undo() {
                            i.qty -= add;
                        }

                        public String label() {
                            return "Bulk reorder " + add + " × " + i.name;
                        }
                    });
                }
                toast("🔄 Bulk reorder placed for " + lowItems.size() + " items.");
                earnedBadges.add("Reorder Master");
                checkAchievements();
                switchPanel("Quick Reorder");
            });
            bottom.add(countLbl);
            bottom.add(bulkBtn);

            p.add(scroll, BorderLayout.CENTER);
            p.add(bottom, BorderLayout.SOUTH);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MODULE 8  —  IDS SECURITY PANEL
    // ═══════════════════════════════════════════════════════════════════════
    static void buildIDSPanel(JPanel p) {
        earnedBadges.add("Security Audit");
        p.setLayout(new BorderLayout(10, 10));

        // ── Top KPI row ────────────────────────────────────────────────────
        JPanel topKPIs = new JPanel(new GridLayout(1, 4, 10, 0));
        topKPIs.setOpaque(false);
        topKPIs.setPreferredSize(new Dimension(0, 88));
        topKPIs.add(buildKPI("THREAT LEVEL", IDS.currentThreat.name(),
                IDS.threatColour()));
        topKPIs.add(buildKPI("FAILED LOGINS", IDS.failedAttempts + " attempts",
                IDS.failedAttempts > 0 ? THEME.alarm : new Color(50, 220, 80)));
        topKPIs.add(buildKPI("BLOCKED IPs", IDS.blockedIPs.size() + " addresses",
                new Color(255, 180, 0)));
        topKPIs.add(buildKPI("SESSION TIME", IDS.sessionDuration(), THEME.neon));

        // ── Centre: threat meter + controls (left) + event log (right) ─────
        JPanel centre = new JPanel(new BorderLayout(10, 0));
        centre.setOpaque(false);

        // Threat meter + control buttons (left column)
        JPanel leftCol = new JPanel(new BorderLayout(0, 10));
        leftCol.setOpaque(false);
        leftCol.setPreferredSize(new Dimension(280, 0));

        ThreatMeterPanel meter = new ThreatMeterPanel();
        meter.setPreferredSize(new Dimension(280, 240));

        JPanel ctrlBtns = new JPanel(new GridLayout(0, 1, 0, 8));
        ctrlBtns.setOpaque(false);
        ctrlBtns.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

        JButton simBtn = makeBtn("⚡ SIMULATE THREAT", THEME.alarm);
        JButton clearBtn = makeBtn("🗑 CLEAR EVENT LOG", new Color(70, 70, 70));
        JButton lockBtn = makeBtn("🔒 FORCE LOCKOUT", new Color(200, 100, 0));
        JButton unlockBtn = makeBtn("🔓 UNLOCK ACCOUNT", new Color(80, 160, 255));
        JButton saveLogBtn = makeBtn("💾 SAVE LOG TO FILE", new Color(80, 180, 100));
        JButton blockIPBtn = makeBtn("🚫 BLOCK CUSTOM IP", new Color(160, 40, 40));
        JButton clearIPBtn = makeBtn("✅ CLEAR BLOCKED IPs", new Color(60, 120, 60));

        simBtn.addActionListener(e -> {
            IDS.simulateThreat();
            refreshThreatDisplay();
            switchPanel("IDS Security");
        });
        clearBtn.addActionListener(e -> {
            IDS.eventLog.clear();
            switchPanel("IDS Security");
        });
        lockBtn.addActionListener(e -> {
            IDS.forceLockout();
            refreshThreatDisplay();
            switchPanel("IDS Security");
        });
        unlockBtn.addActionListener(e -> {
            IDS.unlockAccount();
            refreshThreatDisplay();
            switchPanel("IDS Security");
        });
        saveLogBtn.addActionListener(e -> saveIDSLog());
        blockIPBtn.addActionListener(e -> {
            String ip = JOptionPane.showInputDialog(mainFrame, "Enter IP to block:", "192.168.1.100");
            if (ip != null && !ip.trim().isEmpty()) {
                IDS.blockIP(ip.trim());
                toast("🚫 IP " + ip.trim() + " blocked.");
                switchPanel("IDS Security");
            }
        });
        clearIPBtn.addActionListener(e -> {
            IDS.blockedIPs.clear();
            IDS.logEvent("CLEAR_BLOCKLIST", "Admin cleared all blocked IPs", ThreatLevel.ELEVATED);
            toast("✅ Cleared all blocked IPs.");
            switchPanel("IDS Security");
        });

        for (JButton b : new JButton[]{simBtn, clearBtn, lockBtn, unlockBtn,
                saveLogBtn, blockIPBtn, clearIPBtn})
            ctrlBtns.add(b);

        // Lockout countdown label (only shown when locked)
        if (IDS.isLockedOut()) {
            JLabel lockLbl = new JLabel(
                    "⏳ LOCKED — " + IDS.lockoutRemainingSeconds() + "s remaining",
                    SwingConstants.CENTER);
            lockLbl.setFont(MONO_BOLD);
            lockLbl.setForeground(THEME.alarm);
            lockLbl.setBorder(BorderFactory.createLineBorder(THEME.alarm, 2));
            ctrlBtns.add(lockLbl);
        }

        leftCol.add(meter, BorderLayout.NORTH);
        leftCol.add(ctrlBtns, BorderLayout.CENTER);

        // Event log table (right column)
        String[] evCols = {"Time", "Type", "Severity", "Description", "Source IP"};
        DefaultTableModel evModel = new DefaultTableModel(evCols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (SecurityEvent ev : IDS.eventLog) {
            evModel.addRow(new Object[]{
                    ev.formattedTime(), ev.type,
                    ev.severity.name(), ev.description, ev.sourceIP
            });
        }
        JTable evTable = new JTable(evModel);
        styleTable(evTable);
        evTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                c.setBackground(row % 2 == 0 ? new Color(18, 0, 38) : new Color(12, 0, 28));
                c.setForeground(Color.WHITE);
                if (sel) c.setBackground(new Color(80, 20, 140));
                if (col == 2 && val != null) {
                    try {
                        c.setForeground(IDS.threatColour(ThreatLevel.valueOf(val.toString())));
                    } catch (Exception ex) {
                    }
                }
                return c;
            }
        });
        JScrollPane evScroll = new JScrollPane(evTable);
        evScroll.getViewport().setBackground(new Color(12, 0, 25));
        evScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(THEME.border, 1),
                " SECURITY EVENT LOG — " + IDS.eventLog.size() + " events ",
                TitledBorder.LEFT, TitledBorder.TOP, MONO_FONT, THEME.subText));

        // Blocked IPs panel
        JPanel blockedPanel = new JPanel(new BorderLayout());
        blockedPanel.setBackground(new Color(15, 0, 35));
        blockedPanel.setPreferredSize(new Dimension(0, 100));
        blockedPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(THEME.border, 1),
                " BLOCKED IP ADDRESSES (" + IDS.blockedIPs.size() + ")",
                TitledBorder.LEFT, TitledBorder.TOP, MONO_FONT, THEME.subText));
        JTextArea ipList = new JTextArea();
        ipList.setBackground(new Color(10, 0, 22));
        ipList.setForeground(THEME.alarm);
        ipList.setFont(MONO_FONT);
        ipList.setEditable(false);
        StringBuilder ipSb = new StringBuilder();
        if (IDS.blockedIPs.isEmpty()) {
            ipSb.append("  No IPs currently blocked.");
        } else {
            for (int idx = 0; idx < IDS.blockedIPs.size(); idx++)
                ipSb.append("  [").append(idx + 1).append("] ").append(IDS.blockedIPs.get(idx)).append("\n");
        }
        ipList.setText(ipSb.toString());
        blockedPanel.add(new JScrollPane(ipList) {{
            setBorder(null);
        }}, BorderLayout.CENTER);

        JPanel rightCol = new JPanel(new BorderLayout(0, 8));
        rightCol.setOpaque(false);
        rightCol.add(evScroll, BorderLayout.CENTER);
        rightCol.add(blockedPanel, BorderLayout.SOUTH);

        centre.add(leftCol, BorderLayout.WEST);
        centre.add(rightCol, BorderLayout.CENTER);

        p.add(topKPIs, BorderLayout.NORTH);
        p.add(centre, BorderLayout.CENTER);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MODULE 9  —  ACHIEVEMENTS
    // ═══════════════════════════════════════════════════════════════════════
    static void buildAchievementsPanel(JPanel p) {
        checkAchievements();
        earnedBadges.add("Security Audit");   // auto-award for visiting IDS

        // Full achievement definition table
        Object[][] allAch = {
                {"🏆", "Sold 100", "Reach 100 total units sold across all items", "Sold 100"},
                {"🥇", "Sold 500", "Reach 500 total units sold", "Sold 500"},
                {"👑", "Sold 1000", "Reach 1,000 total units sold", "Sold 1000"},
                {"💰", "Revenue $1K", "Generate $1,000 in total revenue", "Revenue 1K"},
                {"💎", "Revenue $10K", "Generate $10,000 in total revenue", "Revenue 10K"},
                {"📦", "Healthy Stock", "All items are above minimum stock threshold", "Healthy Stock"},
                {"🔄", "Reorder Master", "Place a bulk reorder for all low-stock items", "Reorder Master"},
                {"🛡️", "Security Audit", "Visit the IDS Security panel", "Security Audit"},
                {"🌦️", "Weather Watcher", "Visit the Weather Station", "Weather Watcher"},
                {"📊", "Analyst", "Open the Reports module", "Analyst"},
                {"🌾", "Farmer Pro", "Have 8 or more items in your inventory", "Farmer Pro"},
                {"💾", "Saver", "Save your inventory 3 or more times", "Saver"},
                {"🚀", "Power User", "Use 5 or more different modules in one session", "Power User"},
                {"🚜", "Loyal Farmer", "Log in 5 or more sessions", "Loyal Farmer"},
        };

        JLabel headerLbl = new JLabel(
                "  Earned: " + earnedBadges.size() + " / " + allAch.length + " achievements");
        headerLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        headerLbl.setForeground(THEME.neon);
        headerLbl.setPreferredSize(new Dimension(0, 36));

        JPanel grid = new JPanel(new GridLayout(0, 4, 12, 12));
        grid.setOpaque(false);
        grid.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        for (Object[] ach : allAch) {
            String icon = (String) ach[0];
            String name = (String) ach[1];
            String desc = (String) ach[2];
            String key = (String) ach[3];
            boolean earned = earnedBadges.contains(key);

            JPanel card = new JPanel(new BorderLayout(0, 4)) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setPaint(new GradientPaint(0, 0,
                            earned ? new Color(28, 5, 65) : new Color(15, 0, 30),
                            0, getHeight(), THEME.bg));
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                    g2.setColor(earned ? THEME.neon : new Color(40, 20, 70));
                    g2.setStroke(new BasicStroke(earned ? 2.0f : 0.8f));
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
                    if (earned) {
                        g2.setComposite(AlphaComposite.SrcOver.derive(0.10f));
                        g2.setColor(THEME.neon);
                        g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
                    }
                    g2.dispose();
                }
            };
            card.setOpaque(false);
            card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JLabel iconL = new JLabel(earned ? icon : "🔒", SwingConstants.CENTER);
            iconL.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 34));

            JLabel nameL = new JLabel(name, SwingConstants.CENTER);
            nameL.setFont(new Font("Segoe UI", Font.BOLD, 13));
            nameL.setForeground(earned ? THEME.neon : new Color(80, 60, 100));

            JLabel descL = new JLabel("<html><center>" + desc + "</center></html>",
                    SwingConstants.CENTER);
            descL.setFont(SMALL_FONT);
            descL.setForeground(earned ? THEME.subText : new Color(55, 40, 75));

            JLabel statL = new JLabel(earned ? "✓  EARNED" : "  LOCKED", SwingConstants.CENTER);
            statL.setFont(new Font("Segoe UI", Font.BOLD, 12));
            statL.setForeground(earned ? new Color(80, 220, 100) : new Color(60, 40, 80));

            JPanel botSection = new JPanel(new GridLayout(2, 1));
            botSection.setOpaque(false);
            botSection.add(descL);
            botSection.add(statL);

            card.add(iconL, BorderLayout.NORTH);
            card.add(nameL, BorderLayout.CENTER);
            card.add(botSection, BorderLayout.SOUTH);
            grid.add(card);
        }

        JScrollPane scroll = new JScrollPane(grid);
        scroll.getViewport().setBackground(THEME.bg);
        scroll.setBorder(null);
        p.add(headerLbl, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MODULE 10  —  PROFIT CALCULATOR
    // ═══════════════════════════════════════════════════════════════════════
    static void buildProfitCalcPanel(JPanel p) {
        JPanel container = new JPanel(new BorderLayout(14, 0));
        container.setOpaque(false);

        // Input form
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 12));
        form.setBackground(new Color(15, 0, 35));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(THEME.border, 1),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        form.setPreferredSize(new Dimension(400, 0));

        JTextField costF = new JTextField("2.50");
        styleField(costF);
        JTextField priceF = new JTextField("5.00");
        styleField(priceF);
        JTextField qtyF = new JTextField("100");
        styleField(qtyF);
        JTextField ovhF = new JTextField("50.00");
        styleField(ovhF);
        JTextField taxF = new JTextField("15");
        styleField(taxF);
        JTextField discF = new JTextField("0");
        styleField(discF);
        JTextField shpF = new JTextField("0");
        styleField(shpF);

        form.add(makeLbl("Cost per unit ($):"));
        form.add(costF);
        form.add(makeLbl("Selling price ($):"));
        form.add(priceF);
        form.add(makeLbl("Quantity (units):"));
        form.add(qtyF);
        form.add(makeLbl("Overhead / fixed costs:"));
        form.add(ovhF);
        form.add(makeLbl("Tax rate (%):"));
        form.add(taxF);
        form.add(makeLbl("Discount (%):"));
        form.add(discF);
        form.add(makeLbl("Shipping per unit ($):"));
        form.add(shpF);

        // Results area
        JTextArea results = new JTextArea(20, 36);
        results.setFont(new Font("Consolas", Font.BOLD, 14));
        results.setBackground(new Color(10, 0, 22));
        results.setForeground(THEME.neon);
        results.setEditable(false);
        results.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JButton calcBtn = makeBtn("▶ CALCULATE PROFIT", THEME.neon);
        calcBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        calcBtn.addActionListener(e -> {
            try {
                double cost = Double.parseDouble(costF.getText().trim());
                double price = Double.parseDouble(priceF.getText().trim());
                int qty = Integer.parseInt(qtyF.getText().trim());
                double overhead = Double.parseDouble(ovhF.getText().trim());
                double taxRate = Double.parseDouble(taxF.getText().trim()) / 100.0;
                double discRate = Double.parseDouble(discF.getText().trim()) / 100.0;
                double shipping = Double.parseDouble(shpF.getText().trim());

                double effPrice = price * (1.0 - discRate);
                double totalRev = effPrice * qty;
                double totalCost = (cost + shipping) * qty + overhead;
                double grossProfit = totalRev - totalCost;
                double taxAmount = Math.max(0, grossProfit) * taxRate;
                double netProfit = grossProfit - taxAmount;
                double margin = totalRev > 0 ? netProfit / totalRev * 100.0 : 0;
                double breakeven = effPrice > 0 ? totalCost / effPrice : 0;
                double roi = totalCost > 0 ? netProfit / totalCost * 100.0 : 0;
                double profitPerUnit = qty > 0 ? netProfit / qty : 0;

                String div = "═".repeat(38);
                results.setText(
                        "\n  " + div + "\n"
                                + "     PROFIT CALCULATION RESULTS\n"
                                + "  " + div + "\n\n"
                                + "  Effective Price   :  $" + DF2.format(effPrice)
                                + (discRate > 0 ? "  (after " + DF0.format(discRate * 100) + "% discount)" : "") + "\n"
                                + "  Total Revenue     :  $" + DF2.format(totalRev) + "\n"
                                + "  Variable Costs    :  $" + DF2.format((cost + shipping) * qty) + "\n"
                                + "  Overhead Costs    :  $" + DF2.format(overhead) + "\n"
                                + "  Total Costs       :  $" + DF2.format(totalCost) + "\n"
                                + "  Gross Profit      :  $" + DF2.format(grossProfit) + "\n"
                                + "  Tax (" + DF0.format(taxRate * 100) + "%)          :  $" + DF2.format(taxAmount) + "\n"
                                + "  " + "─".repeat(38) + "\n"
                                + "  NET PROFIT        :  $" + DF2.format(netProfit) + "\n"
                                + "  Profit per Unit   :  $" + DF2.format(profitPerUnit) + "\n"
                                + "  Profit Margin     :  " + DF1.format(margin) + "%\n"
                                + "  Break-even Qty    :  " + DF0.format(Math.ceil(breakeven)) + " units\n"
                                + "  ROI               :  " + DF1.format(roi) + "%\n\n"
                                + "  STATUS            :  " + (netProfit > 0 ? "✅ PROFITABLE" : "❌ LOSS") + "\n\n"
                                + "  " + div + "\n");
                Sound.ok();
            } catch (Exception ex) {
                Sound.error();
                results.setText("\n  ❌ ERROR: Check all input fields are numbers.");
            }
        });

        // Live inventory margin summary
        JPanel invSummary = new JPanel();
        invSummary.setLayout(new BoxLayout(invSummary, BoxLayout.Y_AXIS));
        invSummary.setBackground(new Color(15, 0, 35));
        invSummary.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(THEME.border, 1),
                " LIVE INVENTORY PROFIT SUMMARY ",
                TitledBorder.LEFT, TitledBorder.TOP, MONO_FONT, THEME.subText));
        for (Item i : inventory) {
            JLabel lbl = new JLabel(String.format(
                    "  %-22s  Margin: %5.1f%%   Profit: $%s",
                    i.name, i.margin(), DF2.format(i.profit())));
            lbl.setFont(new Font("Consolas", Font.PLAIN, 13));
            lbl.setForeground(i.profit() > 0 ? THEME.neon : THEME.alarm);
            invSummary.add(lbl);
        }
        JScrollPane invScroll = new JScrollPane(invSummary);
        invScroll.setPreferredSize(new Dimension(0, 160));
        invScroll.getViewport().setBackground(new Color(15, 0, 35));

        JPanel leftCol = new JPanel(new BorderLayout(0, 12));
        leftCol.setOpaque(false);
        leftCol.add(form, BorderLayout.NORTH);
        leftCol.add(calcBtn, BorderLayout.CENTER);
        leftCol.add(invScroll, BorderLayout.SOUTH);

        container.add(leftCol, BorderLayout.WEST);
        container.add(new JScrollPane(results) {{
            setBorder(BorderFactory.createLineBorder(THEME.border, 1));
            getViewport().setBackground(new Color(10, 0, 22));
        }}, BorderLayout.CENTER);
        p.add(container, BorderLayout.CENTER);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MODULE 11  —  CROP PLANNER
    // ═══════════════════════════════════════════════════════════════════════
    static void buildCropPlannerPanel(JPanel p) {
        p.setLayout(new BorderLayout(0, 10));

        JLabel introLbl = new JLabel("  🌱  Seasonal Crop Planner — Schedule your planting, growing & harvest cycles");
        introLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        introLbl.setForeground(THEME.neon);
        introLbl.setPreferredSize(new Dimension(0, 32));

        // Month headers
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        // Crops with planting/growing/harvest season data [plantStart, harvestStart, harvestEnd] (0-indexed months)
        String[][] crops = {
                {"🌾 Wheat", "Oct", "Mar", "Jun"},
                {"🌽 Corn", "Apr", "Aug", "Sep"},
                {"🍅 Cherry Tomato", "Mar", "Jul", "Oct"},
                {"🎃 Pumpkin", "May", "Sep", "Oct"},
                {"🫐 Blueberry", "Mar", "Jun", "Aug"},
                {"🍉 Star Melon", "Apr", "Aug", "Sep"},
                {"🍠 Sweet Potato", "Apr", "Jul", "Oct"},
                {"🌾 Golden Rice", "May", "Sep", "Oct"},
        };
        int[][] cropMonths = {{9, 2, 5}, {3, 7, 8}, {2, 6, 9}, {4, 8, 9}, {2, 5, 7}, {3, 7, 8}, {3, 6, 9}, {4, 8, 9}};

        // Build Gantt-style table
        String[] ganttCols = new String[months.length + 1];
        ganttCols[0] = "Crop";
        System.arraycopy(months, 0, ganttCols, 1, months.length);

        DefaultTableModel ganttModel = new DefaultTableModel(ganttCols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (int ci = 0; ci < crops.length; ci++) {
            Object[] row = new Object[ganttCols.length];
            row[0] = crops[ci][0];
            int plant = cropMonths[ci][0];
            int harvestS = cropMonths[ci][1];
            int harvestE = cropMonths[ci][2];
            for (int m = 0; m < 12; m++) {
                if (m == plant) row[m + 1] = "🌱 PLANT";
                else if (m > plant && m < harvestS) row[m + 1] = "🌿 GROW";
                else if (m >= harvestS && m <= harvestE) row[m + 1] = "🌾 HARVEST";
                else row[m + 1] = "—";
            }
            ganttModel.addRow(row);
        }

        JTable ganttTable = new JTable(ganttModel);
        styleTable(ganttTable);
        ganttTable.setRowHeight(34);
        ganttTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                c.setFont(SMALL_FONT);
                c.setForeground(Color.WHITE);
                if (col == 0) {
                    c.setBackground(new Color(20, 0, 45));
                    c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                } else {
                    String s = val != null ? val.toString() : "";
                    if (s.contains("PLANT")) {
                        c.setBackground(new Color(0, 80, 30));
                        c.setForeground(new Color(100, 255, 130));
                    } else if (s.contains("GROW")) {
                        c.setBackground(new Color(0, 55, 20));
                        c.setForeground(new Color(80, 200, 100));
                    } else if (s.contains("HARVEST")) {
                        c.setBackground(new Color(80, 50, 0));
                        c.setForeground(new Color(255, 200, 60));
                    } else {
                        c.setBackground(new Color(12, 0, 28));
                        c.setForeground(new Color(60, 50, 80));
                    }
                }
                if (sel) c.setBackground(new Color(80, 20, 140));
                return c;
            }
        });
        ganttTable.getColumnModel().getColumn(0).setPreferredWidth(160);
        for (int i = 1; i < ganttCols.length; i++)
            ganttTable.getColumnModel().getColumn(i).setPreferredWidth(70);

        JScrollPane ganttScroll = new JScrollPane(ganttTable);
        ganttScroll.getViewport().setBackground(new Color(12, 0, 25));
        ganttScroll.setBorder(BorderFactory.createLineBorder(THEME.border, 1));

        // Advice panel
        JPanel advice = new JPanel();
        advice.setLayout(new BoxLayout(advice, BoxLayout.Y_AXIS));
        advice.setBackground(new Color(15, 0, 35));
        advice.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(THEME.border, 1),
                " SEASONAL PLANTING TIPS ",
                TitledBorder.LEFT, TitledBorder.TOP, MONO_FONT, THEME.subText));
        advice.setPreferredSize(new Dimension(0, 170));

        String[] tips = {
                "🌱  Plant Wheat in autumn (Oct) for best yield — it loves cool temperatures.",
                "🌽  Corn needs well-drained soil and full sun — sow after last frost (April).",
                "🍅  Tomatoes thrive with consistent watering — mulch to retain soil moisture.",
                "🎃  Pumpkins need 90+ days — plant by May for October harvest before frost.",
                "🫐  Blueberries prefer acidic soil (pH 4.5–5.5) — amend before planting.",
                "🍉  Melons need warm nights — use black plastic mulch to boost soil temperature.",
                "🍠  Sweet Potato slips should go in when soil is 65°F+ — highly drought-tolerant.",
                "🌾  Rice requires flooded conditions or consistent moisture — ideal for low fields.",
        };
        for (String tip : tips) {
            JLabel l = new JLabel("  " + tip);
            l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            l.setForeground(THEME.text);
            l.setBorder(BorderFactory.createEmptyBorder(3, 4, 0, 4));
            advice.add(l);
        }

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 6));
        legend.setOpaque(false);
        legend.add(makeLegendChip("🌱 PLANT", new Color(0, 80, 30)));
        legend.add(makeLegendChip("🌿 GROW", new Color(0, 55, 20)));
        legend.add(makeLegendChip("🌾 HARVEST", new Color(80, 50, 0)));
        legend.add(makeLegendChip("— OFF-SEASON", new Color(12, 0, 28)));

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(legend, BorderLayout.NORTH);
        south.add(advice, BorderLayout.CENTER);

        p.add(introLbl, BorderLayout.NORTH);
        p.add(ganttScroll, BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);
    }

    static JPanel makeLegendChip(String label, Color bg) {
        JPanel chip = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        chip.setBackground(bg);
        chip.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80), 1));
        JLabel lbl = new JLabel(label);
        lbl.setFont(SMALL_FONT);
        lbl.setForeground(Color.WHITE);
        chip.add(lbl);
        return chip;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MODULE 12  —  SETTINGS
    // ═══════════════════════════════════════════════════════════════════════
    static void buildSettingsPanel(JPanel p) {
        JPanel main = new JPanel(new BorderLayout(16, 16));
        main.setOpaque(false);

        // ── Left: Theme & Appearance ───────────────────────────────────────
        JPanel leftCol = new JPanel();
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));
        leftCol.setBackground(new Color(15, 0, 35));
        leftCol.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(THEME.border, 1),
                " THEME & APPEARANCE ",
                TitledBorder.LEFT, TitledBorder.TOP, MAIN_FONT, THEME.subText));

        JLabel tLbl = makeLbl("Select Theme:");
        tLbl.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 0));
        tLbl.setAlignmentX(0f);
        String[] themeNames = {"Dark Purple (Default)", "Neon", "Earthy", "Midnight"};
        JComboBox<String> themeBox = new JComboBox<>(themeNames);
        styleCombo(themeBox);
        themeBox.setMaximumSize(new Dimension(270, 38));
        themeBox.setAlignmentX(0f);
        int selIdx = THEME == Theme.DARK_PURPLE ? 0
                : THEME == Theme.NEON ? 1
                : THEME == Theme.EARTHY ? 2 : 3;
        themeBox.setSelectedIndex(selIdx);

        JLabel fsLbl = makeLbl("Font Size:");
        fsLbl.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 0));
        fsLbl.setAlignmentX(0f);
        JSlider fontSlider = new JSlider(12, 22, MAIN_FONT.getSize());
        fontSlider.setOpaque(false);
        fontSlider.setForeground(THEME.subText);
        fontSlider.setMajorTickSpacing(2);
        fontSlider.setPaintTicks(true);
        fontSlider.setPaintLabels(true);
        fontSlider.setMaximumSize(new Dimension(270, 42));
        fontSlider.setAlignmentX(0f);
        JLabel fontPreview = new JLabel("  Preview: Farm Inventory 123");
        fontPreview.setFont(MAIN_FONT);
        fontPreview.setForeground(THEME.text);
        fontPreview.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        fontPreview.setAlignmentX(0f);
        fontSlider.addChangeListener(e ->
                fontPreview.setFont(new Font("Segoe UI", Font.PLAIN, fontSlider.getValue())));

        JCheckBox animCB = new JCheckBox("Enable slide animations");
        JCheckBox soundCB = new JCheckBox("Enable sound effects");
        JCheckBox toastCB = new JCheckBox("Show toast notifications");
        JCheckBox hexCB = new JCheckBox("Show hex-grid background");
        for (JCheckBox cb : new JCheckBox[]{animCB, soundCB, toastCB, hexCB}) {
            cb.setSelected(true);
            cb.setOpaque(false);
            cb.setForeground(Color.WHITE);
            cb.setBorder(BorderFactory.createEmptyBorder(4, 10, 0, 0));
            cb.setAlignmentX(0f);
        }

        for (Component c : new Component[]{tLbl, themeBox, fsLbl, fontSlider, fontPreview,
                animCB, soundCB, toastCB, hexCB,
                Box.createRigidArea(new Dimension(0, 8))})
            leftCol.add(c);

        // ── Right: Security & Data ─────────────────────────────────────────
        JPanel rightCol = new JPanel();
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));
        rightCol.setBackground(new Color(15, 0, 35));
        rightCol.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(THEME.border, 1),
                " SECURITY & DATA ",
                TitledBorder.LEFT, TitledBorder.TOP, MAIN_FONT, THEME.subText));

        JLabel curL = makeLbl("Current Password:");
        curL.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 0));
        curL.setAlignmentX(0f);
        JPasswordField curF = new JPasswordField(20);
        stylePasswordField(curF);
        curF.setMaximumSize(new Dimension(270, 36));
        curF.setAlignmentX(0f);
        JLabel newL = makeLbl("New Password:");
        newL.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 0));
        newL.setAlignmentX(0f);
        JPasswordField newF = new JPasswordField(20);
        stylePasswordField(newF);
        newF.setMaximumSize(new Dimension(270, 36));
        newF.setAlignmentX(0f);
        JLabel cfmL = makeLbl("Confirm New Password:");
        cfmL.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 0));
        cfmL.setAlignmentX(0f);
        JPasswordField cfmF = new JPasswordField(20);
        stylePasswordField(cfmF);
        cfmF.setMaximumSize(new Dimension(270, 36));
        cfmF.setAlignmentX(0f);

        JLabel autoL = makeLbl("Autosave interval (seconds):");
        autoL.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 0));
        autoL.setAlignmentX(0f);
        JSlider autoSl = new JSlider(10, 120, 30);
        autoSl.setOpaque(false);
        autoSl.setForeground(THEME.subText);
        autoSl.setMajorTickSpacing(30);
        autoSl.setPaintTicks(true);
        autoSl.setPaintLabels(true);
        autoSl.setMaximumSize(new Dimension(270, 44));
        autoSl.setAlignmentX(0f);

        JButton chPwBtn = makeBtn("🔑 CHANGE PASSWORD", new Color(100, 60, 180));
        chPwBtn.setAlignmentX(0f);
        chPwBtn.setMaximumSize(new Dimension(270, 40));
        chPwBtn.addActionListener(e -> {
            if (!IDS.CORRECT_PASSWORD.equals(String.valueOf(curF.getPassword()))) {
                Sound.error();
                JOptionPane.showMessageDialog(mainFrame, "Incorrect current password.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            String n1 = String.valueOf(newF.getPassword());
            String n2 = String.valueOf(cfmF.getPassword());
            if (n1.length() < 6) {
                JOptionPane.showMessageDialog(mainFrame, "Password must be at least 6 characters.");
                return;
            }
            if (!n1.equals(n2)) {
                JOptionPane.showMessageDialog(mainFrame, "Passwords do not match.");
                return;
            }
            IDS.logEvent("PASSWORD_CHANGE", "Admin changed login password", ThreatLevel.ELEVATED);
            toast("🔑 Password changed successfully.");
        });

        JLabel dataTitle = makeLbl("Data Management:");
        dataTitle.setBorder(BorderFactory.createEmptyBorder(12, 10, 4, 0));
        dataTitle.setAlignmentX(0f);
        JButton wipeBtn = makeBtn("⚠ WIPE INVENTORY", new Color(160, 20, 20));
        wipeBtn.setAlignmentX(0f);
        wipeBtn.setMaximumSize(new Dimension(270, 40));
        wipeBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(mainFrame,
                    "⚠ THIS WILL DELETE ALL INVENTORY DATA!\nType 'CONFIRM' to proceed.",
                    "Danger!", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                inventory.clear();
                UNDO_STACK.clear();
                REDO_STACK.clear();
                refreshTable();
                toast("⚠ Inventory wiped.");
            }
        });

        for (Component c : new Component[]{curL, curF, newL, newF, cfmL, cfmF,
                autoL, autoSl,
                Box.createRigidArea(new Dimension(0, 6)),
                chPwBtn, dataTitle, wipeBtn,
                Box.createRigidArea(new Dimension(0, 8))})
            rightCol.add(c);

        JButton saveAllBtn = makeBtn("💾 SAVE ALL SETTINGS", THEME.neon);
        saveAllBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        saveAllBtn.addActionListener(e -> {
            int ti = themeBox.getSelectedIndex();
            THEME = ti == 0 ? Theme.DARK_PURPLE
                    : ti == 1 ? Theme.NEON
                    : ti == 2 ? Theme.EARTHY
                    : Theme.MIDNIGHT;
            MAIN_FONT = new Font("Segoe UI", Font.PLAIN, fontSlider.getValue());
            BOLD_FONT = new Font("Segoe UI", Font.BOLD, fontSlider.getValue());
            startAutosaveTimer(autoSl.getValue());
            saveSettings();
            Sound.ok();
            toast("⚙ Settings saved! Refreshing dashboard...");
            javax.swing.Timer t = new javax.swing.Timer(800, ev -> showDashboard());
            t.setRepeats(false);
            t.start();
        });

        JPanel cols = new JPanel(new GridLayout(1, 2, 16, 0));
        cols.setOpaque(false);
        cols.add(leftCol);
        cols.add(rightCol);

        main.add(cols, BorderLayout.CENTER);
        main.add(saveAllBtn, BorderLayout.SOUTH);
        p.add(main, BorderLayout.CENTER);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MODULE 13  —  WEATHER STATION
    // ═══════════════════════════════════════════════════════════════════════
    static void buildWeatherPanel(JPanel p) {
        earnedBadges.add("Weather Watcher");
        p.setLayout(new BorderLayout(0, 10));

        // Animated current-conditions panel
        WeatherAnimPanel weatherAnim = new WeatherAnimPanel();
        weatherAnim.setPreferredSize(new Dimension(0, 235));

        // 5-day forecast cards
        JPanel forecastRow = new JPanel(new GridLayout(1, 5, 10, 0));
        forecastRow.setOpaque(false);
        forecastRow.setPreferredSize(new Dimension(0, 130));
        String[] fDays = {"TOMORROW", "WED", "THU", "FRI", "SAT"};
        String[] fIcons = {"🌧", "⛅", "☀", "🌤", "🌦"};
        String[] fDesc = {"Rainy", "Partly Cloudy", "Sunny", "Mostly Sunny", "Light Rain"};
        int[] fTemps = {22, 26, 31, 29, 24};
        Color[] fCols = {new Color(80, 120, 200), new Color(150, 150, 170),
                new Color(220, 180, 50), new Color(200, 160, 50), new Color(100, 140, 200)};
        for (int i = 0; i < 5; i++) {
            final Color fc = fCols[i];
            JPanel card = new JPanel(new GridLayout(4, 1, 0, 2)) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setPaint(new GradientPaint(0, 0, new Color(20, 5, 50),
                            0, getHeight(), new Color(10, 0, 28)));
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                    g2.setColor(fc);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 10, 10);
                    g2.dispose();
                }
            };
            card.setOpaque(false);
            card.setBorder(BorderFactory.createEmptyBorder(7, 7, 7, 7));
            JLabel dl = new JLabel(fDays[i], SwingConstants.CENTER);
            dl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            dl.setForeground(THEME.subText);
            JLabel il = new JLabel(fIcons[i], SwingConstants.CENTER);
            il.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
            JLabel tl = new JLabel(fTemps[i] + "°C", SwingConstants.CENTER);
            tl.setFont(new Font("Segoe UI", Font.BOLD, 16));
            tl.setForeground(fc);
            JLabel cl = new JLabel(fDesc[i], SwingConstants.CENTER);
            cl.setFont(SMALL_FONT);
            cl.setForeground(THEME.text);
            card.add(dl);
            card.add(il);
            card.add(tl);
            card.add(cl);
            forecastRow.add(card);
        }

        // Bottom row: radar + crop advisories
        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 12, 0));
        bottomRow.setOpaque(false);

        RadarPanel radar = new RadarPanel();

        JPanel cropAdv = new JPanel();
        cropAdv.setLayout(new BoxLayout(cropAdv, BoxLayout.Y_AXIS));
        cropAdv.setBackground(new Color(15, 0, 35));
        cropAdv.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(THEME.border, 1),
                " CROP ADVISORIES — TODAY ",
                TitledBorder.LEFT, TitledBorder.TOP, MONO_FONT, THEME.subText));
        String[] advisories = {
                "🌾  Wheat:       Irrigate today — no rain forecast until Thursday",
                "🌽  Corn:        Harvest window OPEN — 3 consecutive dry days ahead",
                "🍅  Tomatoes:    Monitor for late blight — humidity at 74%",
                "🎃  Pumpkins:    Ideal picking conditions begin tomorrow morning",
                "🫐  Blueberries: Frost advisory Friday night — cover plants",
                "🍉  Melons:      Full sun benefit — extend drip irrigation by 20 mins",
                "🍠  Sweet Potato: Soil moisture optimal — skip watering today",
                "🌾  Rice:        Check bund levels — water table at normal range",
        };
        for (String adv : advisories) {
            JLabel al = new JLabel("  " + adv);
            al.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            al.setForeground(THEME.text);
            al.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 4));
            cropAdv.add(al);
        }
        bottomRow.add(radar);
        bottomRow.add(cropAdv);

        p.add(weatherAnim, BorderLayout.NORTH);
        p.add(forecastRow, BorderLayout.CENTER);
        p.add(bottomRow, BorderLayout.SOUTH);
    }

    // ── Exit handler ───────────────────────────────────────────────────────
    static void handleExit() {
        int choice = JOptionPane.showConfirmDialog(mainFrame,
                "Save inventory and exit " + APP_NAME + "?",
                "Confirm Exit", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            saveData();
            IDS.logEvent("SESSION_END", "User exited application", ThreatLevel.SAFE);
            System.exit(0);
        } else if (choice == JOptionPane.NO_OPTION) {
            System.exit(0);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  KEYBOARD SHORTCUTS
    // ═══════════════════════════════════════════════════════════════════════
    static void installKeyboardShortcuts() {
        JRootPane root = mainFrame.getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "addItem");
        am.put("addItem", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                showAddItemDialog();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "save");
        am.put("save", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                saveData();
                toast("💾 Saved!");
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "undo");
        am.put("undo", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                undo();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK), "redo");
        am.put("redo", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                redo();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "search");
        am.put("search", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if (searchField != null) searchField.requestFocusInWindow();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "refresh");
        am.put("refresh", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                refreshTable();
                toast("🔄 Table refreshed.");
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "help");
        am.put("help", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(mainFrame,
                        APP_NAME + " — KEYBOARD SHORTCUTS\n\n"
                                + "  Ctrl+N   Add new inventory item\n"
                                + "  Ctrl+S   Save inventory to disk\n"
                                + "  Ctrl+Z   Undo last action\n"
                                + "  Ctrl+Y   Redo last undone action\n"
                                + "  Ctrl+F   Focus the search field\n"
                                + "  F5       Refresh the inventory table\n"
                                + "  F1       Show this help dialog\n\n"
                                + "  Double-click a row to see full item details.\n"
                                + "  Right-click a row for quick actions.",
                        "Help — " + APP_NAME, JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  UTILITY HELPERS
    // ═══════════════════════════════════════════════════════════════════════
    static int nextId() {
        int max = 0;
        for (Item i : inventory) max = Math.max(max, i.id);
        return max + 1;
    }

    static Item findById(int id) {
        for (Item i : inventory) if (i.id == id) return i;
        return null;
    }

    static void addLog(String msg) {
        if (logArea == null) return;
        logArea.append("  " + msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    static void setStatus(String msg) {
        if (statusLabel != null) statusLabel.setText("  " + msg);
    }

    static void toast(String msg) {
        if (toastLayer != null) toastLayer.showToast(msg);
    }

    // ── Button helpers ─────────────────────────────────────────────────────
    static void styleGlowBtn(JButton b, Color accent) {
        b.setBackground(new Color(accent.getRed() / 3, accent.getGreen() / 3, accent.getBlue() / 3));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 16));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 2),
                BorderFactory.createEmptyBorder(10, 22, 10, 22)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            final Color orig = b.getBackground();

            public void mouseEntered(MouseEvent e) {
                b.setBackground(new Color(accent.getRed() / 2, accent.getGreen() / 2, accent.getBlue() / 2));
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(orig);
            }
        });
    }

    static JButton makeBtn(String text, Color accent) {
        Color base = new Color(
                Math.min(255, accent.getRed() / 3 + 8),
                accent.getGreen() / 3,
                Math.min(255, accent.getBlue() / 3 + 8));
        JButton b = new JButton(text);
        b.setBackground(base);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            final Color orig = base;

            public void mouseEntered(MouseEvent e) {
                b.setBackground(new Color(
                        Math.min(255, accent.getRed() / 2 + 20),
                        Math.min(255, accent.getGreen() / 2),
                        Math.min(255, accent.getBlue() / 2 + 20)));
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(orig);
            }
        });
        return b;
    }

    static void styleNavBtn(JButton b) {
        b.setBackground(new Color(20, 0, 45));
        b.setForeground(new Color(220, 200, 255));
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        b.setMaximumSize(new Dimension(229, 44));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 10, 90), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 8)));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                b.setBackground(new Color(60, 10, 110));
                b.setForeground(Color.WHITE);
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(new Color(20, 0, 45));
                b.setForeground(new Color(220, 200, 255));
            }
        });
    }

    static void styleTable(JTable t) {
        t.setBackground(new Color(18, 0, 38));
        t.setForeground(Color.WHITE);
        t.setRowHeight(30);
        t.setFont(MAIN_FONT);
        t.setGridColor(new Color(40, 10, 70));
        t.setSelectionBackground(new Color(80, 20, 140));
        t.setSelectionForeground(Color.WHITE);
        t.setShowGrid(true);
        t.setIntercellSpacing(new Dimension(1, 1));
        JTableHeader header = t.getTableHeader();
        header.setBackground(new Color(10, 0, 25));
        header.setForeground(THEME.neon);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, THEME.border));
        ((DefaultTableCellRenderer) header.getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.LEFT);
    }

    static void styleField(JTextField f) {
        f.setBackground(new Color(20, 0, 45));
        f.setForeground(Color.WHITE);
        f.setCaretColor(THEME.neon);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(THEME.border, 1),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)));
    }

    static void stylePasswordField(JPasswordField f) {
        f.setBackground(new Color(20, 0, 45));
        f.setForeground(Color.WHITE);
        f.setCaretColor(THEME.neon);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(THEME.border, 1),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)));
    }

    static void styleCombo(JComboBox<?> cb) {
        cb.setBackground(new Color(20, 0, 45));
        cb.setForeground(Color.WHITE);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cb.setBorder(BorderFactory.createLineBorder(THEME.border, 1));
    }

    static JLabel makeLbl(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(THEME.text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return l;
    }

    // ── Sound stubs ────────────────────────────────────────────────────────
    static class Sound {
        static void ok() {
            Toolkit.getDefaultToolkit().beep();
        }

        static void error() {
            Toolkit.getDefaultToolkit().beep();
            Toolkit.getDefaultToolkit().beep();
        }

        static void click() {
            Toolkit.getDefaultToolkit().beep();
        }
    }


    // ═══════════════════════════════════════════════════════════════════════
    //  INNER CLASS  —  TOAST NOTIFICATION LAYER
    // ═══════════════════════════════════════════════════════════════════════
    static class ToastLayer extends JComponent {
        static class Toast {
            String text;
            Color accent;
            long startMs = System.currentTimeMillis();

            Toast(String t, Color a) {
                text = t;
                accent = a;
            }
        }

        private final List<Toast> toasts = new ArrayList<>();
        private final javax.swing.Timer paintTimer = new javax.swing.Timer(16, e -> repaint());

        ToastLayer() {
            setOpaque(false);
            setFocusable(false);
        }

        void showToast(String msg) {
            Color accent;
            if (msg.contains("❌") || msg.contains("ERROR") || msg.contains("🚨")) accent = new Color(255, 60, 60);
            else if (msg.contains("⚠") || msg.contains("LOW")) accent = new Color(255, 180, 0);
            else if (msg.contains("✅") || msg.contains("🟢")) accent = new Color(50, 220, 80);
            else accent = new Color(167, 80, 255);
            toasts.add(new Toast(msg, accent));
            paintTimer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int yOffset = 22;
            Iterator<Toast> it = toasts.iterator();
            while (it.hasNext()) {
                Toast t = it.next();
                float life = (System.currentTimeMillis() - t.startMs) / 1000f;
                if (life > 3.8f) {
                    it.remove();
                    continue;
                }
                float alpha = life < 0.18f ? life / 0.18f : life > 3.0f ? Math.max(0f, 1f - (life - 3.0f) / 0.8f) : 1f;
                g2.setComposite(AlphaComposite.SrcOver.derive(Math.min(1f, alpha)));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(t.text) + 34, th = 40;
                int tx = getWidth() - tw - 26, ty = yOffset;
                g2.setColor(new Color(0, 0, 0, 60));
                g2.fillRoundRect(tx + 3, ty + 3, tw, th, 12, 12);
                g2.setPaint(new GradientPaint(tx, ty, new Color(14, 0, 36, 235), tx + tw, ty, new Color(24, 5, 55, 235)));
                g2.fillRoundRect(tx, ty, tw, th, 12, 12);
                g2.setColor(t.accent);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(tx, ty, tw, th, 12, 12);
                g2.fillRoundRect(tx, ty, 5, th, 4, 4);
                g2.setColor(Color.WHITE);
                g2.drawString(t.text, tx + 14, ty + 26);
                yOffset += th + 8;
            }
            g2.dispose();
            if (toasts.isEmpty()) paintTimer.stop();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  INNER CLASS  —  3-D ANIMATED FARM SPLASH PANEL
    // ═══════════════════════════════════════════════════════════════════════
    static class Farm3DSplashPanel extends JPanel {
        float time = 0f, fadeAlpha = 1f;
        boolean fadingIn = true, fadingOut = false;
        Runnable onFadeOutDone;
        javax.swing.Timer animTimer;
        // Tractor
        float tractorX = -120f, tractorScale = 0.6f;
        int tractorDir = 1;

        // Birds
        static class Bird {
            float x, y, speed;
            int wing;
        }

        final List<Bird> birds = new ArrayList<>();

        // Particles
        static class Particle {
            float x, y, vy, life, maxLife, size;
            Color color;
        }

        final List<Particle> particles = new ArrayList<>();
        // Background cache
        BufferedImage bgCache;
        Dimension bgCacheSize;

        Farm3DSplashPanel() {
            setBackground(Color.BLACK);
            setDoubleBuffered(true);
            for (int i = 0; i < 9; i++) {
                Bird b = new Bird();
                b.x = RNG.nextFloat() * 1280f;
                b.y = 38f + RNG.nextFloat() * 110f;
                b.speed = 0.5f + RNG.nextFloat() * 0.9f;
                b.wing = RNG.nextInt(30);
                birds.add(b);
            }
        }

        void startAnimation() {
            animTimer = new javax.swing.Timer(16, e -> {
                time += 0.016f;
                if (fadingIn && fadeAlpha > 0f) {
                    fadeAlpha = Math.max(0f, fadeAlpha - 0.022f);
                    if (fadeAlpha <= 0f) fadingIn = false;
                }
                if (fadingOut && fadeAlpha < 1f) {
                    fadeAlpha = Math.min(1f, fadeAlpha + 0.038f);
                    if (fadeAlpha >= 1f) {
                        animTimer.stop();
                        if (onFadeOutDone != null) onFadeOutDone.run();
                    }
                }
                // Move tractor
                tractorX += tractorDir * 1.5f;
                if (tractorX > getWidth() + 130) tractorDir = -1;
                if (tractorX < -130) tractorDir = 1;
                float d = Math.abs(tractorX - getWidth() / 2f) / (getWidth() / 2f + 1f);
                tractorScale = 0.52f + 0.16f * (1f - d);
                // Move birds
                for (Bird b : birds) {
                    b.x += b.speed;
                    if (b.x > getWidth() + 90) b.x = -90f;
                }
                // Particles
                if (RNG.nextFloat() < 0.45f && particles.size() < 135) {
                    Particle pt = new Particle();
                    pt.x = RNG.nextFloat() * getWidth();
                    pt.y = getHeight() + 10f;
                    pt.vy = -(0.35f + RNG.nextFloat() * 0.65f);
                    pt.life = 0f;
                    pt.maxLife = 3.5f + RNG.nextFloat() * 4.5f;
                    pt.size = 1.5f + RNG.nextFloat() * 2.8f;
                    pt.color = RNG.nextBoolean() ? new Color(200, 255, 150, 70 + RNG.nextInt(80)) : new Color(255, 240, 100, 55 + RNG.nextInt(80));
                    particles.add(pt);
                }
                Iterator<Particle> pit = particles.iterator();
                while (pit.hasNext()) {
                    Particle pt = pit.next();
                    pt.y += pt.vy;
                    pt.x += (RNG.nextFloat() - 0.5f) * 0.5f;
                    pt.life += 0.016f;
                    if (pt.life > pt.maxLife || pt.y < 0) pit.remove();
                }
                repaint();
            });
            animTimer.start();
            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    bgCache = null;
                }
            });
        }

        void startFadeOut(Runnable done) {
            fadingOut = true;
            onFadeOutDone = done;
        }

        void buildBGCache() {
            if (getWidth() <= 0 || getHeight() <= 0) return;
            bgCache = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
            bgCacheSize = getSize();
            Graphics2D g = bgCache.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int W = getWidth(), H = getHeight(), horizon = H * 38 / 100;
            // Sky
            g.setPaint(new GradientPaint(0, 0, new Color(7, 17, 22), 0, horizon, new Color(40, 77, 70)));
            g.fillRect(0, 0, W, horizon + 6);
            g.setPaint(new GradientPaint(0, horizon - 30, new Color(170, 158, 91, 0), 0, horizon + 12, new Color(164, 185, 110, 88)));
            g.fillRect(0, horizon - 30, W, 44);
            // Ground
            g.setPaint(new GradientPaint(0, horizon, new Color(22, 54, 30), 0, H, new Color(16, 34, 25)));
            g.fillRect(0, horizon, W, H - horizon);
            // Hills
            g.setColor(new Color(13, 34, 24));
            int[] hx = {0, W / 7, W / 5, W / 3, W / 2, 2 * W / 3, 3 * W / 4, 5 * W / 6, W};
            int[] hy = {horizon, horizon - 16, horizon - 28, horizon - 14, horizon - 32, horizon - 18, horizon - 26, horizon - 12, horizon};
            g.fillPolygon(hx, hy, hx.length);
            // Field rows
            Color[] fc = {new Color(31, 77, 37), new Color(24, 62, 32), new Color(43, 86, 42), new Color(29, 69, 35)};
            int cx = W / 2;
            for (int row = 0; row < 18; row++) {
                int fy1 = (int) (horizon + (H - horizon) * ((float) row / 18));
                int fy2 = (int) (horizon + (H - horizon) * ((float) (row + 1) / 18));
                float s1 = 1f - (float) row / 18f * 0.96f, s2 = 1f - (float) (row + 1f) / 18f * 0.96f;
                g.setColor(fc[row % 4]);
                g.fillPolygon(new int[]{(int) (cx - W / 2f * s1), (int) (cx + W / 2f * s1), (int) (cx + W / 2f * s2), (int) (cx - W / 2f * s2)},
                        new int[]{fy1, fy1, fy2, fy2}, 4);
            }
            // Crop lines
            g.setColor(new Color(45, 85, 22, 65));
            g.setStroke(new BasicStroke(0.8f));
            for (int i = -14; i <= 14; i++) {
                float frac = (float) i / 14f;
                g.drawLine(cx, horizon, (int) (cx + frac * W / 2f * 0.96f), H);
            }
            g.setStroke(new BasicStroke(1f));
            // Barn
            drawBarn3D(g, W * 3 / 8, horizon + 12);
            // Farmhouse
            drawFarmhouse3D(g, W * 5 / 8, horizon + 10);
            // Silo
            drawSilo3D(g, W * 5 / 8 + 118, horizon + 7);
            // Trees
            for (int tx : new int[]{W / 9, W / 8 + 12, W * 7 / 9, W * 6 / 7, W * 2 / 3 + 22, W / 11})
                drawTree(g, tx, horizon + RNG.nextInt(10), 0.75f);
            // Fence
            drawFence(g, W, horizon);
            g.dispose();
        }

        static void drawBarn3D(Graphics2D g, int cx, int base) {
            int fw = 164, fh = 114, dep = 58, rb = 20, fx = cx - fw / 2, fy = base + 16;
            g.setColor(new Color(0, 0, 0, 55));
            g.fillOval(fx + 20, fy + fh - 8, fw - 40, 18);
            g.setColor(new Color(80, 20, 15));
            g.fillPolygon(new int[]{fx + fw, fx + fw + dep, fx + fw + dep, fx + fw}, new int[]{fy, fy - rb, fy + fh - rb, fy + fh}, 4);
            g.setColor(new Color(162, 40, 30));
            g.fillRect(fx, fy, fw, fh);
            g.setColor(new Color(140, 34, 24));
            g.setStroke(new BasicStroke(0.8f));
            for (int y = fy + 14; y < fy + fh; y += 14) g.drawLine(fx, y, fx + fw, y);
            g.setStroke(new BasicStroke(1f));
            g.setColor(new Color(60, 30, 10));
            g.fillRect(fx + fw / 2 - 20, fy + fh - 58, 40, 58);
            g.setColor(new Color(150, 200, 230, 110));
            g.fillRect(fx + 16, fy + 22, 30, 24);
            g.setColor(new Color(50, 50, 55));
            g.fillPolygon(new int[]{fx, fx + fw, cx}, new int[]{fy, fy, fy - 52}, 3);
            g.setColor(new Color(35, 35, 40));
            g.fillPolygon(new int[]{fx + fw, fx + fw + dep, cx + dep / 2, cx}, new int[]{fy, fy - rb, fy - 52 - rb / 2, fy - 52}, 4);
        }

        static void drawFarmhouse3D(Graphics2D g, int cx, int base) {
            int fw = 122, fh = 88, dep = 42, rb = 15, fx = cx - fw / 2, fy = base + 20;
            g.setColor(new Color(0, 0, 0, 45));
            g.fillOval(fx + 10, fy + fh - 6, fw - 20, 14);
            g.setColor(new Color(180, 162, 122));
            g.fillPolygon(new int[]{fx + fw, fx + fw + dep, fx + fw + dep, fx + fw}, new int[]{fy, fy - rb, fy + fh - rb, fy + fh}, 4);
            g.setColor(new Color(222, 202, 162));
            g.fillRect(fx, fy, fw, fh);
            g.setColor(new Color(80, 50, 22));
            g.fillRect(fx + fw / 2 - 12, fy + fh - 42, 24, 42);
            g.setColor(new Color(150, 202, 242, 120));
            g.fillRect(fx + 12, fy + 18, 26, 22);
            g.fillRect(fx + fw - 38, fy + 18, 26, 22);
            g.setColor(new Color(150, 80, 60));
            g.fillRect(fx + fw / 2 + 22, fy - 42, 14, 32);
            g.setColor(new Color(200, 200, 200, 40));
            g.fillOval(fx + fw / 2 + 18, fy - 56, 18, 16);
            g.fillOval(fx + fw / 2 + 20, fy - 66, 14, 16);
            g.setColor(new Color(120, 40, 30));
            g.fillPolygon(new int[]{fx - 4, fx + fw + 4, cx}, new int[]{fy, fy, fy - 42}, 3);
            g.setColor(new Color(90, 30, 22));
            g.fillPolygon(new int[]{fx + fw + 4, fx + fw + dep, cx + dep / 2, cx}, new int[]{fy, fy - rb, fy - 42 - rb / 2, fy - 42}, 4);
        }

        static void drawSilo3D(Graphics2D g, int cx, int base) {
            int sw = 46, sh = 134, sx = cx - sw / 2, sy = base + 6;
            g.setColor(new Color(0, 0, 0, 42));
            g.fillOval(sx - 5, sy + sh - 7, sw + 10, 16);
            g.setColor(new Color(182, 172, 132));
            g.fillRoundRect(sx, sy, sw, sh, sw / 2, 8);
            g.setColor(new Color(152, 142, 105));
            g.fillRoundRect(sx + sw / 2, sy, sw / 2, sh, sw / 2, 8);
            g.setColor(new Color(120, 102, 80));
            g.fillOval(sx - 3, sy - 14, sw + 6, 26);
            g.setColor(new Color(140, 130, 96, 170));
            g.setStroke(new BasicStroke(1.2f));
            for (int y = sy + 22; y < sy + sh; y += 22) g.drawLine(sx + 3, y, sx + sw - 3, y);
            g.setStroke(new BasicStroke(1f));
        }

        static void drawTree(Graphics2D g, int tx, int ty, float sc) {
            g.setColor(new Color(78, 50, 20));
            g.fillRect(tx - 3, ty, 6, (int) (22 * sc));
            for (int layer = 0; layer < 3; layer++) {
                int lw = (int) (42 * sc * (1f - layer * 0.32f)), lh = (int) (72 * sc / 3f * 1.5f);
                int ly = (int) (ty - (layer + 1) * 72 * sc / 3f * 0.82f);
                g.setColor(new Color(18 + layer * 8, 78 + layer * 20, 14));
                g.fillPolygon(new int[]{tx, tx - lw / 2, tx + lw / 2}, new int[]{ly, ly + lh, ly + lh}, 3);
            }
        }

        static void drawFence(Graphics2D g, int W, int horizon) {
            g.setColor(new Color(180, 142, 100));
            int cx = W / 2;
            for (int side = -1; side <= 1; side += 2) {
                int prevPx = -1, prevPy = -1;
                for (int i = 0; i < 15; i++) {
                    float t = (float) i / 14f, p = 0.08f + t * 0.90f;
                    int px = (int) (cx + side * (W / 2f * 0.12f + W / 2f * 0.84f * p));
                    int py = (int) (horizon + t * W / 11f), ph = (int) (20 * p), pw = (int) (4 * p);
                    g.setColor(new Color(180, 142, 100));
                    g.fillRect(px - pw / 2, py - ph, pw, ph);
                    if (prevPx >= 0) {
                        g.setStroke(new BasicStroke((float) (1.6 * p)));
                        g.drawLine(prevPx, prevPy - (int) (13 * (t - 1f / 14f)), px, py - (int) (13 * p));
                        g.drawLine(prevPx, prevPy - (int) (6 * (t - 1f / 14f)), px, py - (int) (6 * p));
                        g.setStroke(new BasicStroke(1f));
                    }
                    prevPx = px;
                    prevPy = py;
                }
            }
        }

        void drawTractor(Graphics2D g2, float tx, float ty, float sc) {
            int x = (int) tx, y = (int) ty;
            g2.setColor(new Color(0, 0, 0, 52));
            g2.fillOval((int) (x - 42 * sc), (int) (y + 2), (int) (84 * sc), (int) (13 * sc));
            g2.setColor(new Color(40, 122, 30));
            g2.fillRoundRect((int) (x - 42 * sc), (int) (y - 32 * sc), (int) (62 * sc), (int) (32 * sc), (int) (8 * sc), (int) (8 * sc));
            g2.setColor(new Color(50, 142, 35));
            g2.fillRoundRect((int) (x + 8 * sc), (int) (y - 44 * sc), (int) (32 * sc), (int) (22 * sc), (int) (7 * sc), (int) (7 * sc));
            g2.setColor(new Color(58, 58, 58));
            g2.fillRect((int) (x + 32 * sc), (int) (y - 58 * sc), (int) (7 * sc), (int) (20 * sc));
            for (int puff = 0; puff < 3; puff++) {
                float pa = 0.35f - puff * 0.1f;
                g2.setColor(new Color(180, 180, 180, (int) (45 * pa * (0.5f + 0.5f * (float) Math.sin(time * 3 + puff)))));
                int pr = (int) ((10 + puff * 6) * sc);
                g2.fillOval((int) (x + 28 * sc - pr / 2 + puff * 2), (int) (y - 68 * sc - puff * 14), pr, pr);
            }
            g2.setColor(new Color(150, 200, 240, 130));
            g2.fillRoundRect((int) (x - 14 * sc), (int) (y - 54 * sc), (int) (26 * sc), (int) (26 * sc), (int) (5 * sc), (int) (5 * sc));
            g2.setColor(new Color(255, 255, 100, 160));
            g2.fillOval((int) (x - 40 * sc), (int) (y - 18 * sc), (int) (8 * sc), (int) (6 * sc));
            g2.setColor(new Color(28, 28, 28));
            g2.fillOval((int) (x - 52 * sc), (int) (y - 30 * sc), (int) (46 * sc), (int) (46 * sc));
            g2.setColor(new Color(78, 78, 78));
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval((int) (x - 52 * sc), (int) (y - 30 * sc), (int) (46 * sc), (int) (46 * sc));
            int wCx = (int) (x - 29 * sc), wCy = (int) (y - 7 * sc);
            double wa = time * 4.0 * tractorDir;
            for (int sp = 0; sp < 6; sp++) {
                double a = wa + sp * Math.PI / 3.0;
                g2.setColor(new Color(58, 58, 58));
                g2.drawLine(wCx, wCy, (int) (wCx + Math.cos(a) * 19 * sc), (int) (wCy + Math.sin(a) * 19 * sc));
            }
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(new Color(28, 28, 28));
            g2.fillOval((int) (x + 8 * sc), (int) (y - 16 * sc), (int) (28 * sc), (int) (28 * sc));
            g2.setColor(new Color(78, 78, 78));
            g2.drawOval((int) (x + 8 * sc), (int) (y - 16 * sc), (int) (28 * sc), (int) (28 * sc));
        }

        void drawBirds(Graphics2D g2) {
            g2.setColor(new Color(18, 8, 28));
            g2.setStroke(new BasicStroke(1.9f));
            for (Bird b : birds) {
                float wp = (float) (Math.sin(time * 6.5 + b.wing) * 5.5);
                int bx = (int) b.x, by = (int) b.y;
                g2.drawLine(bx - 13, by + (int) wp, bx, by);
                g2.drawLine(bx, by, bx + 13, by + (int) wp);
            }
            g2.setStroke(new BasicStroke(1f));
        }

        void drawParticles(Graphics2D g2) {
            for (Particle pt : particles) {
                float prog = pt.life / pt.maxLife;
                float vis = prog < 0.5f ? prog * 2f : 1f - (prog - 0.5f) * 2f;
                g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, vis * 0.72f)));
                g2.setColor(pt.color);
                g2.fillOval((int) pt.x, (int) pt.y, (int) pt.size, (int) pt.size);
            }
            g2.setComposite(AlphaComposite.SrcOver);
        }

        void drawSun(Graphics2D g2, int W, int horizon) {
            float angle = (float) (Math.PI - (time % 12f) / 12f * Math.PI);
            int sunR = 48;
            int sunX = (int) (W / 2f + Math.cos(angle) * W * 0.42f);
            int sunY = (int) (horizon - 22f - Math.abs(Math.sin(angle)) * (horizon - 30f));
            for (int r = sunR + 36; r > sunR; r -= 8) {
                g2.setColor(new Color(255, 220, 80, Math.max(2, 22 - (r - sunR))));
                g2.fillOval(sunX - r, sunY - r, r * 2, r * 2);
            }
            g2.setPaint(new GradientPaint(sunX - sunR, sunY - sunR, new Color(255, 255, 165), sunX + sunR, sunY + sunR, new Color(255, 155, 38)));
            g2.fillOval(sunX - sunR, sunY - sunR, sunR * 2, sunR * 2);
        }

        void drawClouds(Graphics2D g2, int W, int horizon) {
            float[][] ls = {{0.30f, 0.48f}, {0.55f, 0.74f}, {0.82f, 1.00f}};
            Color[] cc = {new Color(180, 140, 202, 98), new Color(200, 162, 224, 118), new Color(232, 202, 244, 96)};
            for (int layer = 0; layer < 3; layer++) {
                int cy = (int) (horizon * ls[layer][1] * 0.88f);
                long off = (long) (time * ls[layer][0] * 62) % (W + 320);
                g2.setColor(cc[layer]);
                RNG.setSeed(100L + layer * 7);
                for (int ci = 0; ci < 4; ci++) {
                    int bx = RNG.nextInt(W + 220) - 110, cxc = (int) ((bx + off) % (W + 320)) - 160;
                    int cW = 105 + RNG.nextInt(125), cH = 36 + RNG.nextInt(32);
                    g2.fillOval(cxc, cy - cH / 2, cW, cH);
                    g2.fillOval(cxc + cW / 4, cy - cH, cW / 2, cH);
                    g2.fillOval(cxc + cW / 2, cy - cH * 3 / 4, cW / 3, cH * 2 / 3);
                }
            }
        }

        void drawTitle(Graphics2D g2, int W, int H) {
            g2.setFont(new Font("Impact", Font.BOLD, 118));
            FontMetrics fm = g2.getFontMetrics();
            String title = APP_NAME;
            int tx = (W - fm.stringWidth(title)) / 2, ty = H / 2 - 18;
            for (int i = 18; i >= 1; i--) {
                g2.setColor(new Color(23, 80, 57, Math.max(2, 18 - i)));
                g2.drawString(title, tx + i, ty + i);
            }
            float pulse = (float) (0.68 + 0.32 * Math.sin(time * 2.2));
            for (int r = 26; r >= 1; r -= 4) {
                g2.setColor(new Color(112, 202, 153, (int) (10 * pulse * (float) (26 - r) / 26f)));
                g2.drawString(title, tx, ty);
            }
            g2.setPaint(new GradientPaint(tx, ty - 100, new Color(206, 244, 213), tx, ty, new Color(103, 187, 135)));
            g2.drawString(title, tx, ty);
            g2.setColor(new Color(255, 255, 255, 52));
            g2.drawString(title, tx - 1, ty - 2);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
            String sub = "PRO ULTRA EDITION  v" + VERSION;
            FontMetrics fm2 = g2.getFontMetrics();
            int sx = (W - fm2.stringWidth(sub)) / 2;
            g2.setColor(new Color(168, 222, 187, (int) (210 * pulse)));
            g2.drawString(sub, sx + 2, ty + 44);
            g2.setColor(Color.WHITE);
            g2.drawString(sub, sx, ty + 42);
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 16));
            String tag = "PRECISION AGRICULTURE  •  FIELD INTELLIGENCE  •  DATA-DRIVEN DECISIONS";
            FontMetrics fm3 = g2.getFontMetrics();
            g2.setColor(new Color(174, 201, 182, 205));
            g2.drawString(tag, (W - fm3.stringWidth(tag)) / 2, ty + 78);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getWidth() <= 0 || getHeight() <= 0) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int W = getWidth(), H = getHeight(), horizon = H * 38 / 100;
            if (bgCache == null || bgCacheSize == null || !bgCacheSize.equals(getSize())) buildBGCache();
            if (bgCache != null) g2.drawImage(bgCache, 0, 0, null);
            drawSun(g2, W, horizon);
            drawClouds(g2, W, horizon);
            // Stars at night
            float sa = (float) (Math.PI - (time % 12f) / 12f * Math.PI);
            int syPos = (int) (horizon - 22f - Math.abs(Math.sin(sa)) * (horizon - 30f));
            if (syPos > horizon + 30) {
                RNG.setSeed(9999L);
                g2.setComposite(AlphaComposite.SrcOver.derive(0.52f));
                for (int s = 0; s < 65; s++) {
                    int stx = RNG.nextInt(W), sty = RNG.nextInt(horizon - 10);
                    float tw2 = (float) (0.5 + 0.5 * Math.sin(time * 2.5 + s));
                    g2.setColor(new Color(255, 255, 255, (int) (80 + 100 * tw2)));
                    g2.fillOval(stx, sty, RNG.nextInt(2) + 1, RNG.nextInt(2) + 1);
                }
                g2.setComposite(AlphaComposite.SrcOver);
            }
            drawTractor(g2, tractorX, H * 0.79f, tractorScale);
            drawBirds(g2);
            drawParticles(g2);
            g2.setPaint(new RadialGradientPaint(new Point(W / 2, H / 2), (float) Math.max(W, H) * 0.72f,
                    new float[]{0f, 1f}, new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 88)}));
            g2.fillRect(0, 0, W, H);
            drawTitle(g2, W, H);
            if (fadeAlpha > 0f) {
                g2.setComposite(AlphaComposite.SrcOver.derive(Math.min(1f, fadeAlpha)));
                g2.setColor(Color.BLACK);
                g2.fillRect(0, 0, W, H);
            }
            g2.dispose();
            Toolkit.getDefaultToolkit().sync();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  INNER CLASS  —  FARMER LOGIN PANEL
    // ═══════════════════════════════════════════════════════════════════════
    static class FarmerLoginPanel extends JPanel {
        int farmerX = -65, farmerTarget = 255, animFrame = 0, arrowBounce = 0, speechAlpha = 0, lockTick = 0;
        boolean walking = true, pointing = false;
        JPasswordField pwField;
        JLabel msgLabel;
        javax.swing.Timer animTimer;

        FarmerLoginPanel() {
            setLayout(null);
            setBackground(new Color(10, 16, 19));
            setDoubleBuffered(true);
            buildUI();
        }

        void buildUI() {
            // Login card
            JPanel card = new JPanel(null) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setPaint(new GradientPaint(0, 0, new Color(24, 40, 36), 0, getHeight(), new Color(13, 22, 23)));
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                    g2.setColor(new Color(99, 157, 122));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
                    Color ca = new Color(143, 217, 171);
                    g2.setColor(ca);
                    g2.setStroke(new BasicStroke(3f));
                    int cs = 28;
                    g2.drawLine(0, 0, cs, 0);
                    g2.drawLine(0, 0, 0, cs);
                    g2.drawLine(getWidth() - cs - 1, 0, getWidth() - 1, 0);
                    g2.drawLine(getWidth() - 1, 0, getWidth() - 1, cs);
                    g2.drawLine(0, getHeight() - cs - 1, 0, getHeight() - 1);
                    g2.drawLine(0, getHeight() - 1, cs, getHeight() - 1);
                    g2.drawLine(getWidth() - cs - 1, getHeight() - 1, getWidth() - 1, getHeight() - 1);
                    g2.drawLine(getWidth() - 1, getHeight() - cs - 1, getWidth() - 1, getHeight() - 1);
                    g2.dispose();
                }
            };
            card.setBounds(365, 90, 520, 420);
            card.setOpaque(false);

            JLabel titleL = new JLabel("FARMSAT SECURITY GATEWAY", SwingConstants.CENTER);
            titleL.setFont(new Font("Impact", Font.BOLD, 26));
            titleL.setForeground(new Color(148, 225, 177));
            titleL.setBounds(30, 26, 460, 36);
            JLabel subL = new JLabel("Authorised Personnel Only", SwingConstants.CENTER);
            subL.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            subL.setForeground(new Color(165, 195, 176));
            subL.setBounds(30, 66, 460, 22);
            JLabel pwLbl = new JLabel("PASSWORD");
            pwLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
            pwLbl.setForeground(new Color(164, 220, 180));
            pwLbl.setBounds(40, 120, 200, 24);
            pwField = new JPasswordField();
            pwField.setBounds(40, 148, 440, 46);
            pwField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            pwField.setBackground(new Color(15, 28, 28));
            pwField.setForeground(Color.WHITE);
            pwField.setCaretColor(new Color(143, 217, 171));
            pwField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(80, 131, 101), 1), BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            msgLabel = new JLabel("", SwingConstants.CENTER);
            msgLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            msgLabel.setForeground(new Color(255, 60, 60));
            msgLabel.setBounds(40, 202, 440, 26);
            JButton loginBtn = new JButton("ACCESS SYSTEM");
            loginBtn.setBounds(40, 244, 210, 46);
            styleGlowBtn(loginBtn, new Color(105, 190, 137));
            JButton demoBtn = new JButton("DEMO MODE");
            demoBtn.setBounds(270, 244, 210, 46);
            styleGlowBtn(demoBtn, new Color(86, 125, 114));
            JLabel hintL = new JLabel("Use DEMO MODE for the exhibition walkthrough", SwingConstants.CENTER);
            hintL.setFont(new Font("Consolas", Font.ITALIC, 13));
            hintL.setForeground(new Color(118, 151, 132));
            hintL.setBounds(40, 302, 440, 20);
            JLabel idsL = new JLabel("🛡  IDS Active — " + IDS.MAX_FAIL_ATTEMPTS + " attempts before lockout", SwingConstants.CENTER);
            idsL.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            idsL.setForeground(new Color(125, 159, 140));
            idsL.setBounds(20, 334, 480, 22);
            JLabel sessL = new JLabel("Sessions today: " + IDS.sessionsToday, SwingConstants.CENTER);
            sessL.setFont(new Font("Consolas", Font.PLAIN, 12));
            sessL.setForeground(new Color(116, 145, 132));
            sessL.setBounds(20, 358, 480, 20);

            loginBtn.addActionListener(e -> doLogin());
            demoBtn.addActionListener(e -> {
                animTimer.stop();
                showDashboard();
            });
            pwField.addActionListener(e -> doLogin());
            for (Component c : new Component[]{titleL, subL, pwLbl, pwField, msgLabel, loginBtn, demoBtn, hintL, idsL, sessL})
                card.add(c);
            add(card);

            animTimer = new javax.swing.Timer(18, e -> {
                animFrame++;
                arrowBounce++;
                lockTick++;
                if (walking) {
                    farmerX += 6;
                    if (farmerX >= farmerTarget) {
                        farmerX = farmerTarget;
                        walking = false;
                        pointing = true;
                    }
                }
                if (pointing && speechAlpha < 255) speechAlpha = Math.min(255, speechAlpha + 8);
                repaint();
            });
            animTimer.start();
        }

        void doLogin() {
            if (IDS.isLockedOut()) {
                msgLabel.setText("🔒 LOCKED — " + IDS.lockoutRemainingSeconds() + "s remaining");
                msgLabel.setForeground(new Color(255, 40, 40));
                Sound.error();
                return;
            }
            if (IDS.authenticate(String.valueOf(pwField.getPassword()))) {
                animTimer.stop();
                Sound.click();
                showDashboard();
            } else {
                if (IDS.isLockedOut()) msgLabel.setText("🚨 LOCKED — " + IDS.MAX_FAIL_ATTEMPTS + " failures!");
                else
                    msgLabel.setText("✖ Wrong password — " + (IDS.MAX_FAIL_ATTEMPTS - IDS.failedAttempts) + " attempt(s) left");
                msgLabel.setForeground(new Color(255, 40, 40));
                pwField.setText("");
                Sound.error();
            }
        }

        // Draw farmer sprite
        void drawFarmer(Graphics2D g2, int x, int y, boolean walk, boolean point, int frame) {
            int leg = walk ? (int) (Math.sin(frame * 0.25) * 18) : 0;
            int arm = walk ? (int) (Math.sin(frame * 0.25) * 12) : 0;
            // Shadow
            g2.setColor(new Color(0, 0, 0, 55));
            g2.fillOval(x - 22, y + 6, 44, 11);
            // Legs
            g2.setColor(new Color(70, 40, 15));
            g2.fillRoundRect(x - 16, y - 4 + leg, 16, 12, 4, 4);
            g2.fillRoundRect(x + 2, y - 4 - leg, 16, 12, 4, 4);
            // Trousers
            g2.setColor(new Color(40, 60, 122));
            g2.fillRoundRect(x - 12, y - 34 + leg, 10, 32, 5, 5);
            g2.fillRoundRect(x + 4, y - 34 - leg, 10, 32, 5, 5);
            // Body (overalls)
            g2.setColor(new Color(50, 80, 152));
            g2.fillRoundRect(x - 16, y - 70, 32, 38, 8, 8);
            // Shirt stripe
            g2.setColor(new Color(180, 60, 50));
            g2.fillRect(x - 14, y - 70, 28, 14);
            g2.setColor(new Color(160, 40, 35));
            for (int lx = x - 12; lx < x + 14; lx += 5) g2.drawLine(lx, y - 70, lx, y - 58);
            // Arms
            g2.setColor(new Color(180, 60, 50));
            if (point && !walk) {
                g2.fillRoundRect(x + 16, y - 66, 42, 10, 5, 5);
                g2.setColor(new Color(220, 170, 120));
                g2.fillOval(x + 54, y - 70, 15, 15);
            } else {
                g2.fillRoundRect(x - 30, y - 66 + arm, 14, 28, 5, 5);
                g2.fillRoundRect(x + 16, y - 66 - arm, 14, 28, 5, 5);
                g2.setColor(new Color(220, 170, 120));
                g2.fillOval(x - 34, y - 42 + arm, 14, 14);
                g2.fillOval(x + 18, y - 42 - arm, 14, 14);
            }
            // Boots
            g2.setColor(new Color(40, 65, 132));
            g2.fillRect(x - 10, y - 84, 8, 18);
            g2.fillRect(x + 4, y - 84, 8, 18);
            // Head
            g2.setColor(new Color(220, 170, 120));
            g2.fillOval(x - 18, y - 115, 36, 36);
            // Eyes
            g2.setColor(Color.BLACK);
            g2.fillOval(x - 9, y - 107, 5, 6);
            g2.fillOval(x + 4, y - 107, 5, 6);
            g2.setColor(Color.WHITE);
            g2.fillOval(x - 10, y - 108, 3, 3);
            g2.fillOval(x + 4, y - 108, 3, 3);
            // Nose
            g2.setColor(new Color(200, 140, 100));
            g2.fillOval(x - 2, y - 100, 5, 5);
            // Smile
            g2.setColor(new Color(150, 80, 60));
            g2.setStroke(new BasicStroke(2f));
            g2.drawArc(x - 7, y - 95, 15, 10, 200, 140);
            g2.setStroke(new BasicStroke(1f));
            // Hat
            g2.setColor(new Color(100, 60, 22));
            g2.fillPolygon(new int[]{x - 24, x + 24, x + 20, x - 20}, new int[]{y - 116, y - 116, y - 120, y - 120}, 4);
            g2.fillRoundRect(x - 14, y - 144, 28, 28, 4, 4);
            g2.setColor(new Color(60, 35, 12));
            g2.fillRect(x - 14, y - 120, 28, 5);
        }

        // Draw bouncing arrow
        void drawArrow(Graphics2D g2, int x, int y, float alpha) {
            if (alpha <= 0) return;
            g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
            g2.setColor(new Color(255, 200, 50));
            int[] ax = {x, x + 50, x + 50, x + 82, x + 50, x + 50, x};
            int[] ay = {y - 8, y - 8, y - 20, y, y + 20, y + 8, y + 8};
            g2.fillPolygon(ax, ay, 7);
            g2.setColor(new Color(255, 240, 100));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawPolygon(ax, ay, 7);
            g2.setStroke(new BasicStroke(1f));
            g2.setComposite(AlphaComposite.SrcOver);
        }

        // Draw speech bubble
        void drawSpeechBubble(Graphics2D g2, int x, int y, float alpha) {
            if (alpha <= 0) return;
            g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
            int bw = 270, bh = 64;
            g2.setColor(new Color(255, 255, 255, 215));
            g2.fillRoundRect(x, y, bw, bh, 16, 16);
            g2.setColor(new Color(92, 161, 113));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x, y, bw, bh, 16, 16);
            g2.setColor(new Color(255, 255, 255, 215));
            g2.fillPolygon(new int[]{x + 42, x + 62, x + 52}, new int[]{y + bh, y + bh, y + bh + 18}, 3);
            g2.setColor(new Color(92, 161, 113));
            g2.drawLine(x + 42, y + bh, x + 52, y + bh + 18);
            g2.drawLine(x + 62, y + bh, x + 52, y + bh + 18);
            g2.setColor(new Color(15, 35, 25));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.drawString("Enter your password to access", x + 12, y + 24);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.drawString("the FARMSAT Management System!", x + 12, y + 44);
            g2.setComposite(AlphaComposite.SrcOver);
            g2.setStroke(new BasicStroke(1f));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int W = getWidth(), H = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(9, 17, 19), W, H, new Color(17, 35, 29)));
            g2.fillRect(0, 0, W, H);
            // Grid overlay
            g2.setColor(new Color(100, 183, 132, 15));
            for (int y = 0; y < H; y += 30) g2.drawLine(0, y, W, y);
            for (int x = 0; x < W; x += 30) g2.drawLine(x, 0, x, H);
            // Particles
            RNG.setSeed(77L);
            g2.setComposite(AlphaComposite.SrcOver.derive(0.28f));
            for (int i = 0; i < 20; i++) {
                int px = RNG.nextInt(365), py = RNG.nextInt(H), ps = 1 + RNG.nextInt(3);
                g2.setColor(new Color(142, 211, 160, 55 + RNG.nextInt(65)));
                g2.fillOval(px, py, ps, ps);
            }
            g2.setComposite(AlphaComposite.SrcOver);
            // Farmer
            int fy = H * 68 / 100;
            drawFarmer(g2, farmerX, fy, walking, pointing, animFrame);
            // Arrow + speech bubble
            if (pointing) {
                int ax = farmerX + 82, ay = fy - 82 + (int) (Math.sin(arrowBounce * 0.12) * 10);
                drawArrow(g2, ax, ay, (float) speechAlpha / 255f);
                drawSpeechBubble(g2, farmerX - 88, fy - 216, (float) speechAlpha / 255f);
            }
            // Left title
            g2.setFont(new Font("Impact", Font.BOLD, 42));
            g2.setPaint(new GradientPaint(10, H / 2 - 80, new Color(188, 238, 197), 10, H / 2, new Color(91, 170, 120)));
            g2.drawString("FARMSAT", 16, H / 2 - 125);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            g2.setColor(new Color(150, 193, 164, 220));
            g2.drawString("PRO ULTRA  v" + VERSION, 18, H / 2 - 99);
            // Lock blink overlay
            if (IDS.isLockedOut()) {
                g2.setComposite(AlphaComposite.SrcOver.derive(0.07f * (lockTick % 20) / 20f));
                g2.setColor(new Color(255, 0, 0));
                g2.fillRect(0, 0, W, H);
                g2.setComposite(AlphaComposite.SrcOver);
            }
            g2.dispose();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  INNER CLASS  —  BAR CHART PANEL
    // ═══════════════════════════════════════════════════════════════════════
    static class BarChartPanel extends JPanel {
        String title;
        List<Item> items;
        float anim = 0f;
        javax.swing.Timer t;

        BarChartPanel(String title, List<Item> items) {
            this.title = title;
            this.items = items;
            setOpaque(false);
            t = new javax.swing.Timer(20, e -> {
                if (anim < 1f) {
                    anim = Math.min(1f, anim + 0.04f);
                    repaint();
                }
            });
        }

        @Override
        public void addNotify() {
            super.addNotify();
            if (t != null) t.start();
        }

        @Override
        public void removeNotify() {
            if (t != null) t.stop();
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int W = getWidth(), H = getHeight();
            g2.setColor(THEME.text);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString(title, 10, 18);
            if (items.isEmpty()) {
                g2.dispose();
                return;
            }
            double max = items.stream().mapToDouble(Item::revenue).max().orElse(1);
            if (max <= 0) {
                g2.dispose();
                return;
            }
            int left = 40, bot = 28, top = 26, right = 14;
            int bw = Math.max(8, (W - left - right) / Math.max(1, items.size()) - 7);
            int x = left;
            for (int idx = 0; idx < items.size(); idx++) {
                Item i = items.get(idx);
                int bh = (int) ((H - top - bot) * (i.revenue() / max) * anim);
                Color col = Color.getHSBColor((float) idx / Math.max(1, items.size()) * 0.5f + 0.7f, 0.7f, 0.9f);
                g2.setColor(col);
                g2.fillRoundRect(x, H - bot - bh, bw, bh, 5, 5);
                g2.setColor(col.brighter());
                g2.fillRoundRect(x, H - bot - bh, bw, 4, 4, 4);
                g2.setColor(THEME.subText);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                String lbl = i.name.length() > 10 ? i.name.substring(0, 9) + "…" : i.name;
                g2.drawString(lbl, x, H - 9);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                if (bh > 14) g2.drawString("$" + DF0.format(i.revenue()), x, H - bot - bh - 3);
                x += bw + 7;
            }
            g2.setColor(new Color(80, 40, 120));
            g2.drawLine(left, top, left, H - bot);
            g2.drawLine(left, H - bot, W - right, H - bot);
            g2.dispose();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  INNER CLASS  —  PIE CHART PANEL
    // ═══════════════════════════════════════════════════════════════════════
    static class PieChartPanel extends JPanel {
        String title;
        List<Item> items;

        PieChartPanel(String title, List<Item> items) {
            this.title = title;
            this.items = items;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int W = getWidth(), H = getHeight();
            g2.setColor(THEME.text);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString(title, 10, 18);
            double sum = items.stream().mapToDouble(i -> i.qty).sum();
            if (sum <= 0) {
                g2.dispose();
                return;
            }
            int d = Math.min(W, H) - 62, px = (W - d) / 2, py = (H - d) / 2 + 12;
            float start = 0f;
            int idx = 0;
            for (Item i : items) {
                float arc = (float) (360.0 * (i.qty / sum));
                Color col = Color.getHSBColor((float) idx / Math.max(1, items.size()) * 0.5f + 0.7f, 0.65f, 0.9f);
                g2.setColor(col);
                g2.fill(new Arc2D.Float(px, py, d, d, start, arc, Arc2D.PIE));
                float mid = start + arc / 2;
                int lx = (int) (px + d / 2 + Math.cos(Math.toRadians(mid)) * d * 0.34f);
                int ly = (int) (py + d / 2 + Math.sin(Math.toRadians(mid)) * d * 0.34f);
                if (arc > 18) {
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                    g2.drawString(i.name.length() > 7 ? i.name.substring(0, 6) : i.name, lx - 14, ly + 4);
                }
                start += arc;
                idx++;
            }
            g2.setColor(new Color(12, 0, 28));
            g2.fillOval(px + d / 5, py + d / 5, d * 3 / 5, d * 3 / 5);
            g2.setColor(THEME.subText);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String tot = "" + items.stream().mapToInt(i -> i.qty).sum();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(tot, px + d / 2 - fm.stringWidth(tot) / 2, py + d / 2 + 4);
            g2.dispose();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  INNER CLASS  —  LINE CHART PANEL
    // ═══════════════════════════════════════════════════════════════════════
    static class LineChartPanel extends JPanel {
        String title;
        List<Item> items;

        LineChartPanel(String title, List<Item> items) {
            this.title = title;
            this.items = items;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int W = getWidth(), H = getHeight();
            g2.setColor(THEME.text);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString(title, 10, 18);
            int left = 38, bot = 28, top = 26, right = 14;
            int maxLen = items.stream().mapToInt(i -> i.sales.size()).max().orElse(0);
            if (maxLen == 0) {
                g2.dispose();
                return;
            }
            double maxVal = items.stream().flatMap(i -> i.sales.stream()).mapToDouble(v -> v).max().orElse(1);
            if (maxVal <= 0) {
                g2.dispose();
                return;
            }
            int shown = Math.min(4, items.size());
            for (int idx = 0; idx < shown; idx++) {
                Item i = items.get(idx);
                if (i.sales.isEmpty()) continue;
                Color col = Color.getHSBColor((float) idx / shown * 0.5f + 0.7f, 0.7f, 0.9f);
                g2.setColor(col);
                g2.setStroke(new BasicStroke(2f));
                int prevX = -1, prevY = -1;
                for (int s = 0; s < i.sales.size(); s++) {
                    int px = left + (W - left - right) * s / Math.max(1, i.sales.size() - 1);
                    int py = H - bot - (int) ((H - top - bot) * (i.sales.get(s) / maxVal));
                    if (prevX >= 0) g2.drawLine(prevX, prevY, px, py);
                    g2.fillOval(px - 4, py - 4, 8, 8);
                    prevX = px;
                    prevY = py;
                }
            }
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(new Color(80, 40, 120));
            g2.drawLine(left, top, left, H - bot);
            g2.drawLine(left, H - bot, W - right, H - bot);
            g2.dispose();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  INNER CLASS  —  FORECAST CHART PANEL
    // ═══════════════════════════════════════════════════════════════════════
    static class ForecastChartPanel extends JPanel {
        List<Item> items;

        ForecastChartPanel(List<Item> items) {
            this.items = items;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int W = getWidth(), H = getHeight();
            g2.setColor(THEME.text);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString("Days of Stock Remaining", 10, 18);
            int left = 40, bot = 28, top = 26, right = 14;
            double max = items.stream().mapToDouble(i -> Math.min(90, i.daysRemaining())).max().orElse(1);
            if (max <= 0) {
                g2.dispose();
                return;
            }
            int bw = Math.max(8, (W - left - right) / Math.max(1, items.size()) - 8);
            int x = left;
            for (Item i : items) {
                double days = Math.min(90, i.daysRemaining());
                int bh = (int) ((H - top - bot) * (days / max));
                Color col = days < 3 ? new Color(255, 60, 60) : days < 7 ? new Color(255, 180, 0) : new Color(80, 220, 100);
                g2.setColor(col);
                g2.fillRoundRect(x, H - bot - bh, bw, bh, 5, 5);
                g2.setColor(THEME.subText);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                String lbl = i.name.length() > 10 ? i.name.substring(0, 9) + "…" : i.name;
                g2.drawString(lbl, x, H - 9);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                if (bh > 14) g2.drawString(DF0.format(days) + "d", x, H - bot - bh - 3);
                x += bw + 8;
            }
            g2.setColor(new Color(80, 40, 120));
            g2.drawLine(left, top, left, H - bot);
            g2.drawLine(left, H - bot, W - right, H - bot);
            g2.dispose();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  INNER CLASS  —  LIQUID PROGRESS BAR
    // ═══════════════════════════════════════════════════════════════════════
    static class LiquidProgressBar extends JComponent {
        int value;
        Color color;
        float phase = 0f;
        javax.swing.Timer t;

        LiquidProgressBar(int value, Color color) {
            this.value = value;
            this.color = color;
            setPreferredSize(new Dimension(10, 28));
            t = new javax.swing.Timer(30, e -> {
                phase += 0.09f;
                repaint();
            });
        }

        @Override
        public void addNotify() {
            super.addNotify();
            t.start();
        }

        @Override
        public void removeNotify() {
            t.stop();
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            int w = getWidth() - 2, h = getHeight() - 2;
            g2.setColor(new Color(0, 0, 0, 130));
            g2.fillRoundRect(1, 1, w, h, 10, 10);
            int fw = (int) (w * (value / 100.0));
            Shape clip = new RoundRectangle2D.Float(1, 1, fw, h, 10, 10);
            g2.setClip(clip);
            g2.setPaint(new GradientPaint(1, 1, color.brighter(), 1, h, color.darker()));
            g2.fillRoundRect(1, 1, fw, h, 10, 10);
            g2.setColor(new Color(255, 255, 255, 65));
            for (int x = 0; x < fw; x++) {
                int wy = (int) (Math.sin(x * 0.09 + phase) * 3.5 + h / 2);
                g2.drawLine(x + 1, wy, x + 1, wy);
            }
            g2.setClip(null);
            g2.setColor(color.darker());
            g2.drawRoundRect(1, 1, w, h, 10, 10);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.drawString(value + "%", w - 34, h - 7);
            g2.dispose();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  INNER CLASS  —  THREAT METER PANEL  (gauge dial)
    // ═══════════════════════════════════════════════════════════════════════
    static class ThreatMeterPanel extends JPanel {
        javax.swing.Timer t = new javax.swing.Timer(40, e -> repaint());

        ThreatMeterPanel() {
            setOpaque(false);
            t.start();
        }

        @Override
        public void removeNotify() {
            t.stop();
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int W = getWidth(), H = getHeight(), cx = W / 2, cy = H * 3 / 4;
            int r = Math.min(W, H) * 5 / 8;
            // Background arc
            g2.setStroke(new BasicStroke(18f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(30, 10, 60));
            g2.drawArc(cx - r, cy - r, r * 2, r * 2, 180, 180);
            // Colour segments
            Color[] segC = {new Color(50, 220, 80), new Color(255, 200, 0), new Color(255, 140, 0), new Color(255, 40, 40)};
            for (int i = 0; i < 4; i++) {
                g2.setColor(segC[i]);
                g2.drawArc(cx - r, cy - r, r * 2, r * 2, 180 - i * 45, 40);
            }
            // Needle
            int tIdx = IDS.currentThreat == ThreatLevel.SAFE ? 0 : IDS.currentThreat == ThreatLevel.ELEVATED ? 1 : IDS.currentThreat == ThreatLevel.HIGH ? 2 : 3;
            float needleAng = 180f - (tIdx * 45f + 22.5f);
            double rad = Math.toRadians(needleAng);
            int nx = (int) (cx + Math.cos(rad) * r * 0.76f), ny = (int) (cy - Math.sin(rad) * r * 0.76f);
            g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(IDS.threatColour());
            g2.drawLine(cx, cy, nx, ny);
            g2.setColor(new Color(200, 150, 255));
            g2.fillOval(cx - 9, cy - 9, 18, 18);
            // Labels
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.setColor(IDS.threatColour());
            String lbl = IDS.currentThreat.name();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(lbl, cx - fm.stringWidth(lbl) / 2, cy + 28);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(THEME.subText);
            String sub = "Port Scans: " + IDS.portScanCount;
            FontMetrics fm2 = g2.getFontMetrics();
            g2.drawString(sub, cx - fm2.stringWidth(sub) / 2, cy + 46);
            g2.dispose();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  INNER CLASS  —  RADAR PANEL  (animated sweep)
    // ═══════════════════════════════════════════════════════════════════════
    static class RadarPanel extends JPanel {
        float angle = 0f;
        javax.swing.Timer t = new javax.swing.Timer(25, e -> {
            angle = (angle + 2f) % 360f;
            repaint();
        });

        RadarPanel() {
            setPreferredSize(new Dimension(300, 240));
            setOpaque(false);
        }

        @Override
        public void addNotify() {
            super.addNotify();
            t.start();
        }

        @Override
        public void removeNotify() {
            t.stop();
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int W = getWidth(), H = getHeight(), r = Math.min(W, H) - 32, cx = W / 2, cy = H / 2;
            g2.setColor(new Color(0, 30, 0, 200));
            g2.fillOval(cx - r / 2, cy - r / 2, r, r);
            g2.setColor(new Color(0, 150, 0, 100));
            g2.setStroke(new BasicStroke(0.8f));
            for (int i = 1; i <= 4; i++) g2.drawOval(cx - r / 8 * i, cy - r / 8 * i, r / 4 * i, r / 4 * i);
            g2.drawLine(cx - r / 2, cy, cx + r / 2, cy);
            g2.drawLine(cx, cy - r / 2, cx, cy + r / 2);
            g2.setPaint(new GradientPaint(cx, cy, new Color(0, 255, 60, 155),
                    (float) (cx + Math.cos(Math.toRadians(-angle)) * r / 2), (float) (cy + Math.sin(Math.toRadians(-angle)) * r / 2), new Color(0, 255, 60, 0)));
            g2.fill(new Arc2D.Double(cx - r / 2, cy - r / 2, r, r, -angle, 62, Arc2D.PIE));
            RNG.setSeed(77L);
            for (int i = 0; i < 18; i++) {
                double ba = Math.toRadians(i * 20);
                int br = 15 + (i * 9) % (r / 2 - 20);
                int bx = (int) (cx + Math.cos(ba) * br), by = (int) (cy + Math.sin(ba) * br), bs = 3 + (i % 4);
                g2.setColor(new Color(0, 255, 60, Math.min(255, (int) (100 + 120 * ((angle * i) % 360) / 360f))));
                g2.fillOval(bx - bs / 2, by - bs / 2, bs, bs);
            }
            g2.setColor(new Color(0, 200, 50, 180));
            g2.setFont(new Font("Consolas", Font.BOLD, 11));
            g2.drawString("WEATHER RADAR", cx - 52, cy + r / 2 + 16);
            g2.dispose();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  INNER CLASS  —  WEATHER ANIMATION PANEL
    // ═══════════════════════════════════════════════════════════════════════
    static class WeatherAnimPanel extends JPanel {
        float cloudOffset = 0f;
        float temp = 28f;
        int rainChance = 10;
        String condition = "Sunny / Clear", wind = "12 km/h NW";
        float humidity = 45f;
        List<Point2D.Float> rain = new ArrayList<>();
        javax.swing.Timer t;

        WeatherAnimPanel() {
            setBackground(new Color(10, 20, 60));
            setOpaque(true);
            for (int i = 0; i < 150; i++) rain.add(new Point2D.Float(RNG.nextInt(1400), RNG.nextInt(240)));
            t = new javax.swing.Timer(25, e -> {
                cloudOffset += 0.7f;
                for (Point2D.Float pt : rain) {
                    pt.x += 1.5f;
                    pt.y += 5f;
                    if (pt.y > getHeight()) {
                        pt.y = -RNG.nextInt(50);
                        pt.x = RNG.nextInt(getWidth() + 150) - 50;
                    }
                }
                if (RNG.nextInt(150) < 1) temp += (RNG.nextBoolean() ? 0.1f : -0.1f);
                repaint();
            });
        }

        @Override
        public void addNotify() {
            super.addNotify();
            t.start();
        }

        @Override
        public void removeNotify() {
            t.stop();
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int W = getWidth(), H = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(15, 40, 100), 0, H, new Color(30, 80, 160)));
            g2.fillRect(0, 0, W, H);
            // Sun
            g2.setColor(new Color(255, 230, 80, 180));
            g2.fillOval(62, 18, 100, 100);
            for (int r = 70; r > 50; r -= 6) {
                g2.setColor(new Color(255, 220, 60, (70 - r) * 4));
                g2.fillOval(62 + (50 - r), 18 + (50 - r), r * 2, r * 2);
            }
            // Clouds
            g2.setColor(new Color(230, 230, 250, 220));
            for (int x = 0; x < W + 200; x += 180) {
                int cx = (int) ((x + cloudOffset) % (W + 200)) - 100;
                g2.fillOval(cx, 28, 130, 55);
                g2.fillOval(cx + 40, 16, 110, 60);
                g2.fillOval(cx + 80, 28, 100, 50);
            }
            // Rain
            if (rainChance > 15) {
                g2.setColor(new Color(100, 160, 255, 130));
                g2.setStroke(new BasicStroke(1f));
                for (Point2D.Float pt : rain) g2.drawLine((int) pt.x, (int) pt.y, (int) (pt.x - 3), (int) (pt.y + 12));
            }
            // Text
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 56));
            g2.drawString(Math.round(temp) + "°C", 280, 112);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 22));
            g2.drawString(condition, 280, 148);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            g2.drawString("💧 Humidity: " + Math.round(humidity) + "%", W - 314, 62);
            g2.drawString("🌬 Wind: " + wind, W - 314, 92);
            g2.drawString("🌧 Rain Chance: " + rainChance + "%", W - 314, 122);
            g2.drawString("📍 FarmSat Central Station", W - 314, 152);
            g2.dispose();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  INNER CLASS  —  SIMULATION CANVAS
    // ═══════════════════════════════════════════════════════════════════════
    static class SimulationCanvas extends JPanel {
        static class Customer {
            float x, y, vx, vy;
            Color c;
            Item target;
            int buys = 0;
        }

        List<Customer> customers = new ArrayList<>();
        javax.swing.Timer loop;
        boolean running = false;
        int totalTx = 0;
        double simRev = 0;
        JPanel statsPanel;

        SimulationCanvas() {
            setBackground(new Color(8, 0, 18));
            setDoubleBuffered(true);
            setPreferredSize(new Dimension(10, 380));
            loop = new javax.swing.Timer(30, e -> {
                tick();
                repaint();
            });
        }

        void tick() {
            for (Customer c : customers) {
                c.x += c.vx;
                c.y += c.vy;
                if (c.x < 20 || c.x > getWidth() - 20) c.vx *= -1;
                if (c.y < 60 || c.y > getHeight() - 20) c.vy *= -1;
                if (RNG.nextInt(200) == 0 && c.target != null && c.target.qty > 0) {
                    int sold = Math.min(1 + RNG.nextInt(3), c.target.qty);
                    c.target.qty -= sold;
                    c.target.sales.add(sold);
                    c.target.saleDates.add(System.currentTimeMillis());
                    totalTx++;
                    simRev += sold * c.target.price;
                    c.buys++;
                    addLog("  > Customer bought " + sold + " × " + c.target.name);
                    toast("🛒 Customer bought " + sold + " " + c.target.name);
                    refreshTable();
                    checkAchievements();
                    updateStats();
                }
            }
        }

        void updateStats() {
            if (statsPanel == null) return;
            statsPanel.removeAll();
            statsPanel.add(buildKPI("CUSTOMERS", customers.size() + " active", new Color(200, 150, 255)));
            statsPanel.add(buildKPI("TRANSACTIONS", totalTx + " today", new Color(80, 200, 255)));
            statsPanel.add(buildKPI("SIM REVENUE", "$" + DF2.format(simRev), new Color(80, 220, 100)));
            Item busy = null;
            int mx = 0;
            for (Customer cu : customers)
                if (cu.buys > mx) {
                    mx = cu.buys;
                    busy = cu.target;
                }
            statsPanel.add(buildKPI("BUSIEST ITEM", busy != null ? busy.name : "—", THEME.neon));
            statsPanel.revalidate();
            statsPanel.repaint();
        }

        void start(int speed) {
            if (running) return;
            running = true;
            totalTx = 0;
            simRev = 0;
            customers.clear();
            for (int i = 0; i < 12; i++) {
                Customer c = new Customer();
                c.x = 60 + RNG.nextInt(Math.max(1, getWidth() - 120));
                c.y = 60 + RNG.nextInt(Math.max(1, getHeight() - 120));
                c.vx = (RNG.nextFloat() - 0.5f) * (2 + speed);
                c.vy = (RNG.nextFloat() - 0.5f) * (1.5f + speed * 0.5f);
                c.c = new Color(55 + RNG.nextInt(200), 55 + RNG.nextInt(200), 55 + RNG.nextInt(200));
                if (!inventory.isEmpty()) c.target = inventory.get(RNG.nextInt(inventory.size()));
                customers.add(c);
            }
            loop.setDelay(Math.max(10, 35 - speed * 5));
            loop.start();
            addLog("▶ Market simulation started — " + customers.size() + " customers active");
            toast("▶ Market Day LIVE!");
        }

        void stop() {
            loop.stop();
            running = false;
            addLog("■ Simulation stopped.");
        }

        void reset() {
            loop.stop();
            running = false;
            customers.clear();
            totalTx = 0;
            simRev = 0;
            repaint();
            updateStats();
            addLog("↺ Simulation reset.");
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(8, 0, 18));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(35, 10, 65, 80));
            for (int x = 0; x < getWidth(); x += 40) g2.drawLine(x, 0, x, getHeight());
            for (int y = 0; y < getHeight(); y += 40) g2.drawLine(0, y, getWidth(), y);
            if (!inventory.isEmpty()) {
                int sw = getWidth() / (inventory.size() + 1);
                for (int i = 0; i < inventory.size(); i++) {
                    int sx = (i + 1) * sw, sy = 30;
                    g2.setColor(new Color(60, 20, 100, 120));
                    g2.fillRoundRect(sx - 32, sy - 16, 64, 26, 8, 8);
                    g2.setColor(THEME.subText);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    String lbl = inventory.get(i).name.length() > 9 ? inventory.get(i).name.substring(0, 8) + "…" : inventory.get(i).name;
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(lbl, sx - fm.stringWidth(lbl) / 2, sy);
                }
            }
            for (Customer c : customers) {
                g2.setColor(new Color(c.c.getRed(), c.c.getGreen(), c.c.getBlue(), 40));
                g2.fillOval((int) c.x - 14, (int) c.y - 14, 28, 28);
                g2.setColor(c.c);
                g2.fillOval((int) c.x - 8, (int) c.y - 8, 16, 16);
                g2.setColor(Color.WHITE);
                g2.fillOval((int) c.x - 3, (int) c.y - 3, 6, 6);
                if (c.buys > 0) {
                    g2.setColor(new Color(255, 220, 0));
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g2.drawString("×" + c.buys, (int) c.x + 9, (int) c.y - 9);
                }
            }
            if (running) {
                g2.setColor(new Color(50, 220, 80, 180));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                g2.drawString("● SIMULATION RUNNING", 10, getHeight() - 10);
            } else if (!customers.isEmpty()) {
                g2.setColor(THEME.subText);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                g2.drawString("Simulation complete. Revenue: $" + DF2.format(simRev), 10, getHeight() - 10);
            } else {
                g2.setColor(new Color(100, 60, 160));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                String hint = "Press ▶ RUN MARKET DAY to start the simulation";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(hint, (getWidth() - fm.stringWidth(hint)) / 2, getHeight() / 2);
            }
            g2.dispose();
        }

    }




    // ╔══════════════════════════════════════════════════════════════════════════╗
    // ║                    FARMSAT ADVANCED INTELLIGENCE SUITE                   ║
    // ║  Field operations • soil analysis • irrigation • weather • crop insight  ║
    // ║  Satellite indices • sensor quality • decision support • 3D field view  ║
    // ╚══════════════════════════════════════════════════════════════════════════╝

    /*
     * IMPLEMENTATION CONTRACT
     * --------------------------------------------------------------------------
     * 1. This extension uses only the standard Java runtime, Swing and Java2D.
     * 2. It does not introduce JavaFX, Maven, Gradle, third-party libraries,
     *    external services, or a build-system change.
     * 3. It is additive: the original inventory, reporting, simulation, IDS,
     *    settings, charts, and existing navigation routes remain in place.
     * 4. Demo observations are explicitly marked as DEMO DATA. They are not
     *    represented as live measurements, verified satellite scenes, or an
     *    official weather forecast.
     * 5. Weather estimates are local statistical projections from saved
     *    observations. They are not a substitute for an authoritative forecast.
     * 6. Soil and crop recommendations are decision-support heuristics. Local
     *    calibration, laboratory testing, and agronomist review remain necessary.
     * 7. All agronomic quantities are labelled with units at their point of use.
     * 8. UI work is performed on Swing's Event Dispatch Thread. Longer-running
     *    calculations and file operations should be moved to a worker thread.
     * 9. Serialization is local and intended for this desktop prototype. It is
     *    not a network-security boundary or a substitute for a database service.
     * 10. New algorithms return evidence, assumptions, confidence and warnings
     *     instead of silently presenting a heuristic as certainty.
     */

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADVANCED APPLICATION CONSTANTS AND SHARED STATE
    //  This workspace uses local/demo data unless an input source is explicitly configured.
    // ═══════════════════════════════════════════════════════════════════════════

    static final String ADVANCED_DATA_FILE = "farmsat_advanced_data.bin";
    static final int FORECAST_HORIZON_DAYS = 7;
    static final int MAX_WEATHER_HISTORY = 730;
    static final int MAX_SENSOR_HISTORY = 25000;
    static final int MAX_SOIL_SAMPLES = 5000;
    static final int MAX_SATELLITE_SCENES = 5000;

    static final Color PREMIUM_BACKGROUND = new Color(11, 18, 20);
    static final Color PREMIUM_SURFACE = new Color(19, 29, 31);
    static final Color PREMIUM_SURFACE_LIGHT = new Color(27, 40, 41);
    static final Color PREMIUM_ACCENT = new Color(127, 198, 177);
    static final Color PREMIUM_GREEN = new Color(135, 219, 174);
    static final Color PREMIUM_AMBER = new Color(232, 190, 112);
    static final Color PREMIUM_RED = new Color(230, 119, 111);
    static final Color PREMIUM_MUTED = new Color(151, 174, 165);
    static final Color PREMIUM_TEXT = new Color(237, 245, 238);

    static final ArrayList<FieldProfile> FARM_FIELDS = new ArrayList<FieldProfile>();
    static final ArrayList<SoilSample> SOIL_SAMPLES = new ArrayList<SoilSample>();
    static final ArrayList<WeatherObservation> WEATHER_HISTORY = new ArrayList<WeatherObservation>();
    static final ArrayList<SatelliteObservation> SATELLITE_HISTORY = new ArrayList<SatelliteObservation>();
    static final ArrayList<SensorReading> SENSOR_HISTORY = new ArrayList<SensorReading>();
    static final ArrayList<FarmAlert> FARM_ALERTS = new ArrayList<FarmAlert>();
    static final ArrayList<FarmRecommendation> FARM_RECOMMENDATIONS = new ArrayList<FarmRecommendation>();
    static final LinkedHashMap<String, CropProfile> CROP_CATALOG = CropCatalog.createDefaultCatalog();
    static boolean ADVANCED_DATA_IS_DEMO = true;
    static boolean ADVANCED_DATA_LOADED = false;
    static long LAST_ADVANCED_SAVE = 0L;

    // ═══════════════════════════════════════════════════════════════════════════
    //  DOMAIN MODEL — GEOGRAPHY, FIELDS, SOIL, WEATHER, SENSORS AND CROPS
    // ═══════════════════════════════════════════════════════════════════════════

    /** Geographic point stored in decimal degrees. */
    static class GeoPoint implements Serializable {
        private static final long serialVersionUID = 1L;
        final double latitude;
        final double longitude;
        final double altitudeMeters;

        GeoPoint(double latitude, double longitude) { this(latitude, longitude, 0.0); }

        GeoPoint(double latitude, double longitude, double altitudeMeters) {
            if (!Double.isFinite(latitude) || latitude < -90.0 || latitude > 90.0)
                throw new IllegalArgumentException("Latitude must be between -90 and 90 degrees.");
            if (!Double.isFinite(longitude) || longitude < -180.0 || longitude > 180.0)
                throw new IllegalArgumentException("Longitude must be between -180 and 180 degrees.");
            if (!Double.isFinite(altitudeMeters)) throw new IllegalArgumentException("Altitude must be finite.");
            this.latitude = latitude;
            this.longitude = longitude;
            this.altitudeMeters = altitudeMeters;
        }

        double distanceKmTo(GeoPoint other) {
            if (other == null) return 0.0;
            double radius = 6371.0088;
            double lat1 = Math.toRadians(latitude);
            double lat2 = Math.toRadians(other.latitude);
            double dLat = Math.toRadians(other.latitude - latitude);
            double dLon = Math.toRadians(other.longitude - longitude);
            double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                    + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
            return radius * 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0, 1 - a)));
        }

        @Override public String toString() { return String.format(Locale.US, "%.5f, %.5f", latitude, longitude); }
    }

    /** A farm field with area, crop assignment, location and operating metadata. */
    static class FieldProfile implements Serializable {
        private static final long serialVersionUID = 2L;
        String fieldId;
        String name;
        double areaHectares;
        GeoPoint centre;
        String cropCode;
        long plantingDate;
        String irrigationMethod;
        String soilType;
        String status;
        String notes;
        double flowRateLitresPerMinute;
        double irrigationEfficiency;
        ArrayList<GeoPoint> boundary = new ArrayList<GeoPoint>();

        FieldProfile(String fieldId, String name, double areaHectares, GeoPoint centre) {
            this.fieldId = requireText(fieldId, "Field ID");
            this.name = requireText(name, "Field name");
            if (!Double.isFinite(areaHectares) || areaHectares <= 0)
                throw new IllegalArgumentException("Field area must be greater than zero.");
            if (centre == null) throw new IllegalArgumentException("Field centre is required.");
            this.areaHectares = areaHectares;
            this.centre = centre;
            this.cropCode = "WHEAT";
            this.plantingDate = System.currentTimeMillis() - 35L * 86400000L;
            this.irrigationMethod = "Drip";
            this.soilType = "Loam";
            this.status = "ACTIVE";
            this.notes = "";
            this.flowRateLitresPerMinute = 35.0;
            this.irrigationEfficiency = 0.88;
        }

        int daysAfterPlanting(long atTime) { return (int) Math.max(0L, (atTime - plantingDate) / 86400000L); }
        CropProfile cropProfile() {
            CropProfile profile = CROP_CATALOG.get(cropCode);
            return profile == null ? CROP_CATALOG.get("WHEAT") : profile;
        }
        @Override public String toString() { return name + " (" + fmt(areaHectares, 2) + " ha)"; }
    }

    /** A laboratory or field soil test, with units made explicit. */
    static class SoilSample implements Serializable {
        private static final long serialVersionUID = 1L;
        String sampleId;
        String fieldId;
        long sampledAt;
        double pH;
        double nitrogenMgKg;
        double phosphorusMgKg;
        double potassiumMgKg;
        double moisturePercent;
        double organicMatterPercent;
        double electricalConductivityDsM;
        String source;
        String notes;

        SoilSample(String sampleId, String fieldId, double pH, double nitrogenMgKg,
                   double phosphorusMgKg, double potassiumMgKg, double moisturePercent) {
            this.sampleId = requireText(sampleId, "Sample ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.sampledAt = System.currentTimeMillis();
            this.pH = requireRange(pH, 0, 14, "pH");
            this.nitrogenMgKg = requireNonNegative(nitrogenMgKg, "Nitrogen");
            this.phosphorusMgKg = requireNonNegative(phosphorusMgKg, "Phosphorus");
            this.potassiumMgKg = requireNonNegative(potassiumMgKg, "Potassium");
            this.moisturePercent = requireRange(moisturePercent, 0, 100, "Moisture");
            this.organicMatterPercent = 2.0;
            this.electricalConductivityDsM = 0.5;
            this.source = "MANUAL / DEMO";
            this.notes = "";
        }

        double npkAverage() { return (nitrogenMgKg + phosphorusMgKg + potassiumMgKg) / 3.0; }
    }

    /** One locally stored weather observation. */
    static class WeatherObservation implements Serializable {
        private static final long serialVersionUID = 1L;
        long timestamp;
        double minimumTemperatureC;
        double maximumTemperatureC;
        double humidityPercent;
        double rainfallMm;
        double windKph;
        double solarRadiationMjM2;
        double pressureHpa;
        double cloudCoverPercent;
        String source;

        WeatherObservation(long timestamp, double minimumTemperatureC, double maximumTemperatureC,
                           double humidityPercent, double rainfallMm, double windKph) {
            if (maximumTemperatureC < minimumTemperatureC)
                throw new IllegalArgumentException("Maximum temperature cannot be below minimum temperature.");
            this.timestamp = timestamp;
            this.minimumTemperatureC = requireRange(minimumTemperatureC, -80, 65, "Minimum temperature");
            this.maximumTemperatureC = requireRange(maximumTemperatureC, -80, 65, "Maximum temperature");
            this.humidityPercent = requireRange(humidityPercent, 0, 100, "Humidity");
            this.rainfallMm = requireNonNegative(rainfallMm, "Rainfall");
            this.windKph = requireNonNegative(windKph, "Wind speed");
            this.solarRadiationMjM2 = 18.0;
            this.pressureHpa = 1013.0;
            this.cloudCoverPercent = 35.0;
            this.source = "LOCAL OBSERVATION";
        }
        double meanTemperatureC() { return (minimumTemperatureC + maximumTemperatureC) / 2.0; }
        Date date() { return new Date(timestamp); }
    }

    /** Band-level satellite scene observation; values are reflectance inputs. */
    static class SatelliteObservation implements Serializable {
        private static final long serialVersionUID = 1L;
        String sceneId;
        String fieldId;
        long capturedAt;
        double redReflectance;
        double nearInfraredReflectance;
        double greenReflectance;
        double swirReflectance;
        double blueReflectance;
        String platform;
        String provenance;
        boolean verifiedExternalSource;

        SatelliteObservation(String sceneId, String fieldId, long capturedAt,
                             double redReflectance, double nearInfraredReflectance,
                             double greenReflectance, double swirReflectance) {
            this.sceneId = requireText(sceneId, "Scene ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.capturedAt = capturedAt;
            this.redReflectance = requireRange(redReflectance, 0, 1, "Red reflectance");
            this.nearInfraredReflectance = requireRange(nearInfraredReflectance, 0, 1, "NIR reflectance");
            this.greenReflectance = requireRange(greenReflectance, 0, 1, "Green reflectance");
            this.swirReflectance = requireRange(swirReflectance, 0, 1, "SWIR reflectance");
            this.blueReflectance = 0.08;
            this.platform = "UNSPECIFIED";
            this.provenance = "MANUAL / DEMO INPUT";
            this.verifiedExternalSource = false;
        }
        double ndvi() { return SpectralIndices.ndvi(nearInfraredReflectance, redReflectance); }
        double ndwi() { return SpectralIndices.ndwi(greenReflectance, nearInfraredReflectance); }
        double evi() { return SpectralIndices.evi(nearInfraredReflectance, redReflectance, blueReflectance); }
    }

    /** Calibrated or simulated sensor measurement. */
    static class SensorReading implements Serializable {
        private static final long serialVersionUID = 1L;
        String deviceId;
        String fieldId;
        String metric;
        long timestamp;
        double value;
        String unit;
        String status;
        String source;

        SensorReading(String deviceId, String fieldId, String metric, long timestamp, double value, String unit) {
            this.deviceId = requireText(deviceId, "Device ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.metric = requireText(metric, "Metric").toUpperCase(Locale.ROOT);
            if (!Double.isFinite(value)) throw new IllegalArgumentException("Sensor value must be finite.");
            this.timestamp = timestamp;
            this.value = value;
            this.unit = unit == null ? "" : unit.trim();
            this.status = "UNVERIFIED";
            this.source = "LOCAL / DEMO";
        }
    }

    /** Crop knowledge profile; coefficients are editable assumptions, not universal truths. */
    static class CropProfile implements Serializable {
        private static final long serialVersionUID = 1L;
        final String code, name, category, notes;
        final double baseTemperatureC, optimalMinPh, optimalMaxPh, waterRequirementMmPerDay;
        final double seedRateKgPerHa, rootDepthMeters, kcInitial, kcMid, kcLate;
        final double nitrogenTargetMgKg, phosphorusTargetMgKg, potassiumTargetMgKg;
        final int maturityDays;

        CropProfile(String code, String name, String category, double baseTemperatureC,
                    double optimalMinPh, double optimalMaxPh, double waterRequirementMmPerDay,
                    double seedRateKgPerHa, int maturityDays, double rootDepthMeters,
                    double kcInitial, double kcMid, double kcLate,
                    double nitrogenTargetMgKg, double phosphorusTargetMgKg,
                    double potassiumTargetMgKg, String notes) {
            this.code = code; this.name = name; this.category = category;
            this.baseTemperatureC = baseTemperatureC; this.optimalMinPh = optimalMinPh;
            this.optimalMaxPh = optimalMaxPh; this.waterRequirementMmPerDay = waterRequirementMmPerDay;
            this.seedRateKgPerHa = seedRateKgPerHa; this.maturityDays = maturityDays;
            this.rootDepthMeters = rootDepthMeters; this.kcInitial = kcInitial;
            this.kcMid = kcMid; this.kcLate = kcLate; this.nitrogenTargetMgKg = nitrogenTargetMgKg;
            this.phosphorusTargetMgKg = phosphorusTargetMgKg; this.potassiumTargetMgKg = potassiumTargetMgKg;
            this.notes = notes;
        }

        double cropCoefficient(int daysAfterPlanting) {
            if (daysAfterPlanting < maturityDays * 0.20) return kcInitial;
            if (daysAfterPlanting < maturityDays * 0.65) return kcMid;
            return kcLate;
        }
    }

    static class WeatherForecastDay {
        final Date date;
        final double minimumTemperatureC, maximumTemperatureC, rainfallMm;
        final double humidityPercent, rainProbabilityPercent, confidencePercent;
        final String method, warning;
        WeatherForecastDay(Date date, double min, double max, double rain, double humidity,
                           double rainProbability, double confidence, String method, String warning) {
            this.date = date; this.minimumTemperatureC = min; this.maximumTemperatureC = max;
            this.rainfallMm = rain; this.humidityPercent = humidity;
            this.rainProbabilityPercent = rainProbability; this.confidencePercent = confidence;
            this.method = method; this.warning = warning;
        }
    }

    static class FarmAlert implements Serializable {
        private static final long serialVersionUID = 1L;
        String alertId, fieldId, category, title, description, severity;
        long createdAt;
        boolean acknowledged;
        FarmAlert(String fieldId, String category, String title, String description, String severity) {
            this.alertId = UUID.randomUUID().toString(); this.fieldId = fieldId == null ? "ALL" : fieldId;
            this.category = category; this.title = title; this.description = description;
            this.severity = severity; this.createdAt = System.currentTimeMillis(); this.acknowledged = false;
        }
    }

    static class FarmRecommendation implements Serializable {
        private static final long serialVersionUID = 1L;
        String recommendationId, fieldId, category, title, action, rationale, priority, evidence;
        long generatedAt;
        boolean completed;
        FarmRecommendation(String fieldId, String category, String title, String action,
                           String rationale, String priority, String evidence) {
            this.recommendationId = UUID.randomUUID().toString(); this.fieldId = fieldId;
            this.category = category; this.title = title; this.action = action; this.rationale = rationale;
            this.priority = priority; this.evidence = evidence; this.generatedAt = System.currentTimeMillis();
            this.completed = false;
        }
    }

    static class IrrigationRecommendation {
        final String fieldId, priority, explanation;
        final double etoMmDay, cropEtMmDay, effectiveRainMm, netIrrigationMm;
        final double grossIrrigationMm, waterVolumeM3, runtimeMinutes;
        IrrigationRecommendation(String fieldId, double eto, double cropEt, double rain,
                                 double net, double gross, double volume, double runtime,
                                 String priority, String explanation) {
            this.fieldId = fieldId; this.etoMmDay = eto; this.cropEtMmDay = cropEt;
            this.effectiveRainMm = rain; this.netIrrigationMm = net; this.grossIrrigationMm = gross;
            this.waterVolumeM3 = volume; this.runtimeMinutes = runtime;
            this.priority = priority; this.explanation = explanation;
        }
    }

    static class CropInsight {
        final String fieldId, cropName, condition;
        final double healthScore, ndvi, soilSuitability, waterStress, diseaseRisk, heatStress;
        final ArrayList<String> observations, actions;
        CropInsight(String fieldId, String cropName, double healthScore, double ndvi,
                    double soilSuitability, double waterStress, double diseaseRisk,
                    double heatStress, String condition, ArrayList<String> observations, ArrayList<String> actions) {
            this.fieldId = fieldId; this.cropName = cropName; this.healthScore = healthScore;
            this.ndvi = ndvi; this.soilSuitability = soilSuitability; this.waterStress = waterStress;
            this.diseaseRisk = diseaseRisk; this.heatStress = heatStress; this.condition = condition;
            this.observations = observations; this.actions = actions;
        }
    }

    static class AnalyticsResult<T> {
        final boolean successful;
        final T value;
        final String message;
        final ArrayList<String> warnings;
        private AnalyticsResult(boolean successful, T value, String message, ArrayList<String> warnings) {
            this.successful = successful; this.value = value; this.message = message; this.warnings = warnings;
        }
        static <T> AnalyticsResult<T> success(T value, String message) {
            return new AnalyticsResult<T>(true, value, message, new ArrayList<String>());
        }
        static <T> AnalyticsResult<T> failure(String message) {
            return new AnalyticsResult<T>(false, null, message, new ArrayList<String>());
        }
        AnalyticsResult<T> addWarning(String warning) { warnings.add(warning); return this; }
    }

    static class AdvancedDataStore implements Serializable {
        private static final long serialVersionUID = 1L;
        ArrayList<FieldProfile> fields = new ArrayList<FieldProfile>();
        ArrayList<SoilSample> soilSamples = new ArrayList<SoilSample>();
        ArrayList<WeatherObservation> weather = new ArrayList<WeatherObservation>();
        ArrayList<SatelliteObservation> satellite = new ArrayList<SatelliteObservation>();
        ArrayList<SensorReading> sensors = new ArrayList<SensorReading>();
        ArrayList<FarmAlert> alerts = new ArrayList<FarmAlert>();
        ArrayList<FarmRecommendation> recommendations = new ArrayList<FarmRecommendation>();
        ArrayList<FarmTask> tasks = new ArrayList<FarmTask>();
        ArrayList<PestScoutingRecord> scouting = new ArrayList<PestScoutingRecord>();
        ArrayList<HarvestRecord> harvests = new ArrayList<HarvestRecord>();
        ArrayList<NutrientPlan> nutrientPlans = new ArrayList<NutrientPlan>();
        ArrayList<CropRotationRecord> rotations = new ArrayList<CropRotationRecord>();
        ArrayList<EquipmentAsset> equipment = new ArrayList<EquipmentAsset>();
        ArrayList<EquipmentBooking> bookings = new ArrayList<EquipmentBooking>();
        ArrayList<FarmAuditEntry> auditTrail = new ArrayList<FarmAuditEntry>();
        ArrayList<MarketPricePoint> marketPrices = new ArrayList<MarketPricePoint>();
        ArrayList<CropBudget> cropBudgets = new ArrayList<CropBudget>();
        ArrayList<StorageBatch> storageBatches = new ArrayList<StorageBatch>();
        ArrayList<WaterPumpProfile> waterPumps = new ArrayList<WaterPumpProfile>();
        ArrayList<FieldInspection> inspections = new ArrayList<FieldInspection>();
        ArrayList<FarmCalendarEvent> calendar = new ArrayList<FarmCalendarEvent>();
        boolean demoData;
        int schemaVersion = 2;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  VALIDATION, SAFE MATH AND FORMAT HELPERS
    // ═══════════════════════════════════════════════════════════════════════════

    static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(label + " is required.");
        return value.trim();
    }
    static double requireNonNegative(double value, String label) {
        if (!Double.isFinite(value) || value < 0) throw new IllegalArgumentException(label + " must be finite and non-negative.");
        return value;
    }
    static double requireRange(double value, double min, double max, String label) {
        if (!Double.isFinite(value) || value < min || value > max)
            throw new IllegalArgumentException(label + " must be between " + min + " and " + max + ".");
        return value;
    }
    static double clamp(double value, double min, double max) {
        if (!Double.isFinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }
    static double safeDivide(double numerator, double denominator, double fallback) {
        if (!Double.isFinite(numerator) || !Double.isFinite(denominator) || Math.abs(denominator) < 1.0E-12) return fallback;
        double result = numerator / denominator;
        return Double.isFinite(result) ? result : fallback;
    }
    static String fmt(double value, int decimals) {
        if (!Double.isFinite(value)) return "—";
        StringBuilder pattern = new StringBuilder("#,##0");
        if (decimals > 0) { pattern.append('.'); for (int i = 0; i < decimals; i++) pattern.append('0'); }
        return new DecimalFormat(pattern.toString()).format(value);
    }
    static FieldProfile findField(String fieldId) {
        if (fieldId == null) return null;
        for (FieldProfile field : FARM_FIELDS) if (field.fieldId.equalsIgnoreCase(fieldId.trim())) return field;
        return null;
    }
    static SoilSample latestSoilSample(String fieldId) {
        SoilSample latest = null;
        for (SoilSample sample : SOIL_SAMPLES)
            if (sample.fieldId.equalsIgnoreCase(fieldId) && (latest == null || sample.sampledAt > latest.sampledAt)) latest = sample;
        return latest;
    }
    static WeatherObservation latestWeatherObservation() {
        WeatherObservation latest = null;
        for (WeatherObservation observation : WEATHER_HISTORY)
            if (latest == null || observation.timestamp > latest.timestamp) latest = observation;
        return latest;
    }
    static SatelliteObservation latestSatelliteObservation(String fieldId) {
        SatelliteObservation latest = null;
        for (SatelliteObservation scene : SATELLITE_HISTORY)
            if (scene.fieldId.equalsIgnoreCase(fieldId) && (latest == null || scene.capturedAt > latest.capturedAt)) latest = scene;
        return latest;
    }
    static ArrayList<SensorReading> readingsForField(String fieldId, String metric) {
        ArrayList<SensorReading> result = new ArrayList<SensorReading>();
        for (SensorReading reading : SENSOR_HISTORY)
            if (reading.fieldId.equalsIgnoreCase(fieldId) && (metric == null || reading.metric.equalsIgnoreCase(metric))) result.add(reading);
        result.sort(Comparator.comparingLong(r -> r.timestamp));
        return result;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  CROP CATALOG — BASELINE PROFILES FOR COMMON FIELD CROPS
    // ═══════════════════════════════════════════════════════════════════════════

    static class CropCatalog {
        static LinkedHashMap<String, CropProfile> createDefaultCatalog() {
            LinkedHashMap<String, CropProfile> c = new LinkedHashMap<String, CropProfile>();
            add(c, "WHEAT", "Wheat", "Cereal", 4, 6, 7.5, 3.5, 110, 125, 1.0, .35, 1.15, .30, 60, 20, 40, "Cool-season cereal; avoid sustained waterlogging.");
            add(c, "RICE", "Rice", "Cereal", 10, 5.5, 7, 5.5, 90, 135, .6, 1.05, 1.20, .75, 80, 30, 40, "Water demand varies by establishment method.");
            add(c, "CORN", "Maize / Corn", "Cereal", 10, 5.8, 7, 5, 25, 110, 1, .30, 1.20, .60, 90, 25, 45, "Sensitive to moisture stress near tasselling and silking.");
            add(c, "BARLEY", "Barley", "Cereal", 0, 6, 7.5, 3.2, 100, 105, 1, .30, 1.10, .25, 55, 18, 35, "Cool-season crop with moderate salinity tolerance.");
            add(c, "OAT", "Oat", "Cereal", 4, 5.5, 7, 3.2, 90, 115, .9, .35, 1.10, .30, 55, 18, 35, "Cool-season crop; monitor lodging and nitrogen.");
            add(c, "SOY", "Soybean", "Legume", 10, 6, 7, 4.5, 65, 105, .9, .40, 1.15, .50, 35, 25, 45, "Nitrogen fixation depends on effective nodulation.");
            add(c, "PEANUT", "Groundnut", "Legume", 10, 5.8, 7, 4.2, 90, 125, .5, .40, 1.05, .60, 35, 25, 50, "Loose, drained soil supports pegging and pod development.");
            add(c, "POTATO", "Potato", "Root", 7, 5, 6.5, 4, 2200, 105, .6, .45, 1.15, .75, 100, 35, 120, "Maintain even moisture and avoid saturation.");
            add(c, "TOMATO", "Tomato", "Vegetable", 10, 5.5, 7, 4.5, .5, 100, .7, .60, 1.15, .80, 90, 30, 100, "Irregular watering can contribute to fruit disorders.");
            add(c, "ONION", "Onion", "Vegetable", 5, 6, 7, 3.8, 4, 120, .4, .70, 1.05, .75, 70, 25, 80, "Shallow roots benefit from careful moisture monitoring.");
            add(c, "CARROT", "Carrot", "Root", 5, 5.5, 7, 3.7, 3, 105, .6, .70, 1.05, .80, 65, 25, 80, "Loose soil supports root development.");
            add(c, "CUCUMBER", "Cucumber", "Vegetable", 12, 5.5, 7, 4.8, 2.5, 65, .5, .60, 1, .75, 80, 30, 90, "Frequent harvest and adequate moisture are important.");
            add(c, "PEPPER", "Pepper", "Vegetable", 12, 5.5, 7, 4.2, .8, 100, .6, .60, 1.05, .80, 75, 25, 90, "Temperature extremes can affect flowering and fruit set.");
            add(c, "LETTUCE", "Lettuce", "Leafy vegetable", 4, 6, 7, 3.6, 2, 55, .3, .70, 1, .95, 70, 25, 60, "Cool conditions and steady moisture support quality.");
            add(c, "SPINACH", "Spinach", "Leafy vegetable", 2, 6, 7.5, 3.5, 25, 45, .3, .70, 1, .95, 65, 25, 60, "Short cycle; avoid excessive heat and dry conditions.");
            add(c, "CABBAGE", "Cabbage", "Brassica", 5, 6, 7.5, 4, .5, 100, .5, .70, 1.05, .90, 85, 30, 90, "Monitor caterpillar pressure and disease history.");
            add(c, "CAULIFLOWER", "Cauliflower", "Brassica", 5, 6, 7.5, 4, .6, 95, .5, .70, 1.05, .90, 85, 30, 90, "Curd development is sensitive to temperature instability.");
            add(c, "BROCCOLI", "Broccoli", "Brassica", 5, 6, 7.5, 4, .5, 90, .5, .70, 1.05, .90, 85, 30, 90, "Consistent moisture supports head development.");
            add(c, "BEAN", "Common Bean", "Legume", 8, 5.8, 7, 4, 70, 65, .5, .40, 1.05, .70, 45, 25, 55, "Avoid waterlogging and prolonged leaf wetness.");
            add(c, "PEA", "Pea", "Legume", 4, 6, 7.5, 3.2, 75, 70, .6, .40, 1.05, .70, 45, 25, 55, "Cool-season legume; support nodulation and drainage.");
            add(c, "SUNFLOWER", "Sunflower", "Oilseed", 8, 6, 7.5, 4, 5.5, 105, 1.2, .35, 1.15, .35, 65, 25, 55, "Deep rooting can access stored soil moisture.");
            add(c, "CANOLA", "Canola", "Oilseed", 5, 5.8, 7.2, 3.5, 5, 145, 1, .35, 1.15, .35, 70, 25, 50, "Monitor sulphur and boron where tests indicate risk.");
            add(c, "COTTON", "Cotton", "Fibre", 15, 5.8, 8, 4.6, 20, 160, 1.5, .35, 1.15, .70, 80, 25, 65, "Long season; demand peaks during flowering and boll fill.");
            add(c, "SUGARCANE", "Sugarcane", "Industrial crop", 12, 6, 7.5, 5.5, 12000, 330, 1.2, .40, 1.25, .75, 110, 30, 100, "Long duration and high water demand; variety matters.");
            add(c, "MILLET", "Pearl Millet", "Cereal", 10, 5.5, 7.5, 3.1, 4, 85, 1.2, .30, 1, .30, 45, 20, 30, "Relatively drought tolerant once established.");
            add(c, "SORGHUM", "Sorghum", "Cereal", 8, 5.5, 7.5, 3.4, 10, 110, 1.5, .30, 1.05, .35, 55, 20, 35, "Drought response depends on cultivar and growth stage.");
            add(c, "CHICKPEA", "Chickpea", "Legume", 5, 6, 8, 2.7, 80, 105, 1, .40, 1, .35, 35, 25, 40, "Avoid excessive vegetative growth and waterlogging.");
            add(c, "LENTIL", "Lentil", "Legume", 4, 6, 7.5, 2.6, 35, 100, .8, .40, 1, .35, 35, 25, 40, "Cool-season pulse; moisture at flowering is important.");
            add(c, "WATERMELON", "Watermelon", "Fruit", 12, 5.5, 7.5, 4.5, 2.5, 90, 1, .50, 1.05, .75, 70, 25, 100, "Avoid sudden irrigation changes near maturation.");
            add(c, "MELON", "Muskmelon", "Fruit", 12, 5.5, 7.5, 4.3, 2, 85, .8, .50, 1.05, .70, 70, 25, 90, "Warm-season crop; manage irrigation near harvest.");
            add(c, "GRAPE", "Grape", "Perennial fruit", 10, 5.5, 7.5, 3.8, 0, 180, 1.5, .30, .85, .45, 55, 20, 65, "Perennial management depends on canopy and cultivar.");
            add(c, "CITRUS", "Citrus", "Perennial fruit", 12, 5.5, 7.5, 4, 0, 365, 1.2, .65, .75, .70, 60, 20, 70, "Irrigation depends on rootstock, canopy and soil.");
            add(c, "MANGO", "Mango", "Perennial fruit", 15, 5.5, 7.5, 4, 0, 365, 1.5, .70, .80, .70, 55, 18, 65, "Flowering and fruiting require locally adapted management.");
            add(c, "BANANA", "Banana", "Perennial fruit", 14, 5.5, 7.5, 5.5, 0, 300, .7, .60, 1.10, 1, 100, 30, 150, "High water and potassium demand; drainage is essential.");
            add(c, "BLUEBERRY", "Blueberry", "Berry", 7, 4.2, 5.5, 4, 0, 150, .5, .65, .95, .80, 45, 20, 55, "Requires acidic growing media; pH is crop-specific.");
            add(c, "STRAWBERRY", "Strawberry", "Berry", 5, 5.5, 6.5, 4.2, 0, 120, .3, .60, 1.05, .85, 65, 25, 90, "Shallow roots; drip irrigation can aid moisture control.");
            add(c, "COFFEE", "Coffee", "Perennial beverage", 15, 5, 6.5, 3.8, 0, 365, 1, .70, .95, .80, 60, 20, 70, "Shade, cultivar and altitude influence outcomes.");
            add(c, "COCOA", "Cocoa", "Perennial beverage", 18, 5, 7, 4.2, 0, 365, .8, .75, 1.05, .95, 65, 25, 75, "Humidity and disease pressure need canopy context.");
            add(c, "ALFALFA", "Alfalfa", "Forage", 5, 6.2, 7.8, 4.5, 18, 180, 1.5, .40, 1.20, .90, 50, 20, 60, "Cutting cycle and stand age affect nutrient removal.");
            add(c, "PASTURE", "Mixed Pasture", "Forage", 5, 5.5, 7.5, 3.8, 25, 120, .8, .75, 1, .85, 55, 20, 45, "Species mix and grazing pressure require local records.");
            return c;
        }

        static void add(Map<String, CropProfile> c, String code, String name, String category,
                        double base, double phMin, double phMax, double water, double seed,
                        int maturity, double root, double kc0, double kcm, double kcl,
                        double n, double p, double k, String notes) {
            c.put(code, new CropProfile(code, name, category, base, phMin, phMax, water,
                    seed, maturity, root, kc0, kcm, kcl, n, p, k, notes));
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SPECTRAL INDICES — NDVI, NDWI AND EVI WITH INPUT VALIDATION
    // ═══════════════════════════════════════════════════════════════════════════

    static class SpectralIndices {
        static double normalizedDifference(double first, double second) {
            if (!Double.isFinite(first) || !Double.isFinite(second)) return Double.NaN;
            double denominator = first + second;
            if (Math.abs(denominator) < 1.0E-9) return Double.NaN;
            return clamp((first - second) / denominator, -1.0, 1.0);
        }
        static double ndvi(double nir, double red) { return normalizedDifference(nir, red); }
        static double ndwi(double green, double nir) { return normalizedDifference(green, nir); }
        static double evi(double nir, double red, double blue) {
            if (!Double.isFinite(nir) || !Double.isFinite(red) || !Double.isFinite(blue)) return Double.NaN;
            double denominator = nir + 6.0 * red - 7.5 * blue + 1.0;
            if (Math.abs(denominator) < 1.0E-9) return Double.NaN;
            return clamp(2.5 * (nir - red) / denominator, -1.0, 1.0);
        }
        static String vegetationClass(double ndvi) {
            if (!Double.isFinite(ndvi)) return "NO DATA";
            if (ndvi < 0.0) return "WATER / NON-VEGETATED";
            if (ndvi < 0.20) return "BARE / SPARSE COVER";
            if (ndvi < 0.40) return "LOW VEGETATION";
            if (ndvi < 0.60) return "MODERATE VEGETATION";
            if (ndvi < 0.80) return "HEALTHY VEGETATION";
            return "DENSE VEGETATION";
        }
        static String waterClass(double ndwi) {
            if (!Double.isFinite(ndwi)) return "NO DATA";
            if (ndwi > 0.30) return "HIGH SURFACE-WATER SIGNAL";
            if (ndwi > 0.10) return "MODERATE MOISTURE SIGNAL";
            if (ndwi > -0.10) return "MIXED / NEUTRAL SIGNAL";
            return "LOW WATER SIGNAL";
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  TIME-SERIES ENGINE — MOVING AVERAGES, REGRESSION AND ERROR METRICS
    // ═══════════════════════════════════════════════════════════════════════════

    static class TimeSeriesEngine {
        static double mean(List<Double> values) {
            if (values == null || values.isEmpty()) return 0.0;
            double sum = 0.0; int count = 0;
            for (Double value : values) if (value != null && Double.isFinite(value)) { sum += value; count++; }
            return count == 0 ? 0.0 : sum / count;
        }
        static double variance(List<Double> values) {
            if (values == null || values.size() < 2) return 0.0;
            double average = mean(values); double sum = 0.0; int count = 0;
            for (Double value : values) if (value != null && Double.isFinite(value)) {
                double difference = value - average; sum += difference * difference; count++;
            }
            return count < 2 ? 0.0 : sum / (count - 1);
        }
        static double standardDeviation(List<Double> values) { return Math.sqrt(Math.max(0.0, variance(values))); }
        static double movingAverage(List<Double> values, int window) {
            if (values == null || values.isEmpty()) return 0.0;
            int start = Math.max(0, values.size() - Math.max(1, window));
            double sum = 0.0; int count = 0;
            for (int i = start; i < values.size(); i++) {
                Double value = values.get(i);
                if (value != null && Double.isFinite(value)) { sum += value; count++; }
            }
            return count == 0 ? 0.0 : sum / count;
        }
        static double weightedMovingAverage(List<Double> values, int window) {
            if (values == null || values.isEmpty()) return 0.0;
            int start = Math.max(0, values.size() - Math.max(1, window));
            double weightedSum = 0.0, weights = 0.0; int weight = 1;
            for (int i = start; i < values.size(); i++) {
                Double value = values.get(i);
                if (value != null && Double.isFinite(value)) { weightedSum += value * weight; weights += weight; weight++; }
            }
            return weights == 0.0 ? 0.0 : weightedSum / weights;
        }
        static double exponentialSmoothing(List<Double> values, double alpha) {
            if (values == null || values.isEmpty()) return 0.0;
            double smoothing = clamp(alpha, 0.01, 1.0);
            double level = values.get(0) == null ? 0.0 : values.get(0);
            for (int i = 1; i < values.size(); i++) {
                Double value = values.get(i);
                if (value != null && Double.isFinite(value)) level = smoothing * value + (1 - smoothing) * level;
            }
            return level;
        }
        static RegressionResult linearRegression(List<Double> values) {
            if (values == null || values.size() < 2) return new RegressionResult(0, mean(values), 0, 0, 0);
            double sumX = 0, sumY = 0, sumXX = 0, sumXY = 0; int n = 0;
            for (int i = 0; i < values.size(); i++) {
                Double y = values.get(i);
                if (y == null || !Double.isFinite(y)) continue;
                double x = i; sumX += x; sumY += y; sumXX += x * x; sumXY += x * y; n++;
            }
            if (n < 2) return new RegressionResult(0, mean(values), 0, n, 0);
            double denominator = n * sumXX - sumX * sumX;
            double slope = Math.abs(denominator) < 1.0E-12 ? 0 : (n * sumXY - sumX * sumY) / denominator;
            double intercept = (sumY - slope * sumX) / n;
            double average = sumY / n, residual = 0, total = 0;
            for (int i = 0; i < values.size(); i++) {
                Double y = values.get(i); if (y == null || !Double.isFinite(y)) continue;
                double predicted = slope * i + intercept;
                residual += Math.pow(y - predicted, 2); total += Math.pow(y - average, 2);
            }
            double rSquared = total < 1.0E-12 ? 0 : 1.0 - residual / total;
            return new RegressionResult(slope, intercept, clamp(rSquared, -1, 1), n,
                    Math.sqrt(residual / Math.max(1, n)));
        }
        static double meanAbsoluteError(List<Double> actual, List<Double> predicted) {
            if (actual == null || predicted == null || actual.isEmpty()) return 0;
            int n = Math.min(actual.size(), predicted.size()); double sum = 0; int count = 0;
            for (int i = 0; i < n; i++) if (actual.get(i) != null && predicted.get(i) != null) {
                sum += Math.abs(actual.get(i) - predicted.get(i)); count++;
            }
            return count == 0 ? 0 : sum / count;
        }
        static double meanAbsolutePercentageError(List<Double> actual, List<Double> predicted) {
            if (actual == null || predicted == null || actual.isEmpty()) return 0;
            int n = Math.min(actual.size(), predicted.size()); double sum = 0; int count = 0;
            for (int i = 0; i < n; i++) {
                double a = actual.get(i) == null ? 0 : actual.get(i);
                double p = predicted.get(i) == null ? 0 : predicted.get(i);
                if (Math.abs(a) < 1.0E-9) continue;
                sum += Math.abs((a - p) / a); count++;
            }
            return count == 0 ? 0 : sum / count * 100.0;
        }
        static ArrayList<Double> detectOutliers(List<Double> values, double zThreshold) {
            ArrayList<Double> outliers = new ArrayList<Double>();
            if (values == null || values.size() < 4) return outliers;
            double average = mean(values), sd = standardDeviation(values);
            if (sd < 1.0E-9) return outliers;
            for (Double value : values) if (value != null && Math.abs(value - average) / sd >= zThreshold) outliers.add(value);
            return outliers;
        }
        static double percentile(List<Double> values, double percentile) {
            if (values == null || values.isEmpty()) return 0;
            ArrayList<Double> sorted = new ArrayList<Double>();
            for (Double value : values) if (value != null && Double.isFinite(value)) sorted.add(value);
            if (sorted.isEmpty()) return 0;
            Collections.sort(sorted);
            double position = clamp(percentile, 0, 100) / 100.0 * (sorted.size() - 1);
            int low = (int) Math.floor(position), high = (int) Math.ceil(position);
            return low == high ? sorted.get(low) : sorted.get(low) + (sorted.get(high) - sorted.get(low)) * (position - low);
        }
    }

    static class RegressionResult {
        final double slope, intercept, rSquared, rmse;
        final int sampleCount;
        RegressionResult(double slope, double intercept, double rSquared, int sampleCount, double rmse) {
            this.slope = slope; this.intercept = intercept; this.rSquared = rSquared;
            this.sampleCount = sampleCount; this.rmse = rmse;
        }
        double predictAt(int step) { return slope * step + intercept; }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  AGRONOMY MATH — GDD, EVAPOTRANSPIRATION, WATER BALANCE AND SEED RATE
    // ═══════════════════════════════════════════════════════════════════════════

    static class AgronomyMath {
        static double growingDegreeDays(double minimumC, double maximumC, double baseC) {
            return Math.max(0, (minimumC + maximumC) / 2.0 - baseC);
        }
        static double hargreavesReferenceEt0(double minimumC, double maximumC, double solarRadiationMjM2) {
            double mean = (minimumC + maximumC) / 2.0;
            double range = Math.max(0, maximumC - minimumC);
            return Math.max(0, 0.0023 * (mean + 17.8) * Math.sqrt(range) * Math.max(0, solarRadiationMjM2) * 0.408);
        }
        static double cropEvapotranspiration(double etoMmDay, double cropCoefficient) {
            return Math.max(0, etoMmDay) * Math.max(0, cropCoefficient);
        }
        static double effectiveRainfall(double rainfallMm) { return Math.max(0, rainfallMm) * 0.80; }
        static double netIrrigationDepthMm(double cropEtMm, double effectiveRainMm, double soilContributionMm) {
            return Math.max(0, cropEtMm - effectiveRainMm - soilContributionMm);
        }
        static double grossIrrigationDepthMm(double netDepthMm, double applicationEfficiency) {
            return Math.max(0, netDepthMm) / clamp(applicationEfficiency, 0.30, 1.0);
        }
        static double cubicMetresForDepth(double depthMm, double areaHectares) {
            return Math.max(0, depthMm) * Math.max(0, areaHectares) * 10.0;
        }
        static double irrigationRuntimeMinutes(double volumeM3, double flowLitresMinute) {
            return safeDivide(Math.max(0, volumeM3) * 1000.0, Math.max(0, flowLitresMinute), 0);
        }
        static double seedRequirementKg(double seedRateKgHa, double areaHectares) {
            return Math.max(0, seedRateKgHa) * Math.max(0, areaHectares);
        }
        static double soilPhSuitability(double ph, double minimum, double maximum) {
            if (ph >= minimum && ph <= maximum) return 100;
            double distance = ph < minimum ? minimum - ph : ph - maximum;
            return clamp(100 - distance * 22, 0, 100);
        }
        static double nutrientSuitability(double observed, double target) {
            return target <= 0 ? 100 : clamp(observed / target * 100, 0, 100);
        }
        static double moistureStress(double moisturePercent, double lowerThreshold, double upperThreshold) {
            if (moisturePercent < lowerThreshold)
                return clamp((lowerThreshold - moisturePercent) / Math.max(1, lowerThreshold) * 100, 0, 100);
            if (moisturePercent > upperThreshold)
                return clamp((moisturePercent - upperThreshold) / Math.max(1, 100 - upperThreshold) * 100, 0, 100);
            return 0;
        }
        static double heatStress(double maximumTemperatureC, double cropComfortMaximumC) {
            return clamp((maximumTemperatureC - cropComfortMaximumC) * 8, 0, 100);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SOIL HEALTH SERVICE — INTERPRETATION AND CAUTIOUS NUTRIENT GUIDANCE
    // ═══════════════════════════════════════════════════════════════════════════

    static class SoilHealthService {
        static AnalyticsResult<ArrayList<String>> analyse(FieldProfile field, SoilSample sample) {
            if (field == null) return AnalyticsResult.failure("Select a field before analysing soil.");
            if (sample == null) return AnalyticsResult.failure("No soil sample is available for this field.");
            CropProfile crop = field.cropProfile();
            ArrayList<String> findings = new ArrayList<String>();
            double phScore = AgronomyMath.soilPhSuitability(sample.pH, crop.optimalMinPh, crop.optimalMaxPh);
            findings.add("pH " + fmt(sample.pH, 2) + " — " + (phScore >= 85 ? "within the crop reference band" : "outside the crop reference band"));
            if (sample.pH < crop.optimalMinPh) findings.add("Soil is more acidic than the profile range; confirm with a lab before any lime application.");
            if (sample.pH > crop.optimalMaxPh) findings.add("Soil is more alkaline than the profile range; check salinity and micronutrient availability.");
            if (sample.nitrogenMgKg < crop.nitrogenTargetMgKg) findings.add("Nitrogen is below the profile reference target; calculate a crop-stage plan.");
            if (sample.phosphorusMgKg < crop.phosphorusTargetMgKg) findings.add("Phosphorus is below the profile reference target; verify the extraction method.");
            if (sample.potassiumMgKg < crop.potassiumTargetMgKg) findings.add("Potassium is below the profile reference target; review crop removal and soil test.");
            if (sample.moisturePercent < 20) findings.add("Low measured moisture: inspect sensor depth and root-zone conditions before irrigating.");
            if (sample.moisturePercent > 80) findings.add("High measured moisture: check drainage, root aeration and recent rainfall.");
            return AnalyticsResult.success(findings, "Rule-based soil interpretation completed.")
                    .addWarning("Thresholds are reference heuristics; confirm local units, extraction method and crop guidelines.");
        }
        static double overallSuitability(FieldProfile field, SoilSample sample) {
            if (field == null || sample == null) return 0;
            CropProfile crop = field.cropProfile();
            double ph = AgronomyMath.soilPhSuitability(sample.pH, crop.optimalMinPh, crop.optimalMaxPh);
            double n = AgronomyMath.nutrientSuitability(sample.nitrogenMgKg, crop.nitrogenTargetMgKg);
            double phosphorus = AgronomyMath.nutrientSuitability(sample.phosphorusMgKg, crop.phosphorusTargetMgKg);
            double potassium = AgronomyMath.nutrientSuitability(sample.potassiumMgKg, crop.potassiumTargetMgKg);
            double moisture = 100 - AgronomyMath.moistureStress(sample.moisturePercent, 18, 78);
            return clamp(ph * .30 + n * .18 + phosphorus * .17 + potassium * .17 + moisture * .18, 0, 100);
        }
        static ArrayList<String> nutrientGuidance(FieldProfile field, SoilSample sample) {
            ArrayList<String> guidance = new ArrayList<String>();
            if (field == null || sample == null) return guidance;
            CropProfile crop = field.cropProfile();
            addNutrientGuidance(guidance, "Nitrogen", sample.nitrogenMgKg, crop.nitrogenTargetMgKg);
            addNutrientGuidance(guidance, "Phosphorus", sample.phosphorusMgKg, crop.phosphorusTargetMgKg);
            addNutrientGuidance(guidance, "Potassium", sample.potassiumMgKg, crop.potassiumTargetMgKg);
            if (guidance.isEmpty()) guidance.add("Current measured NPK values meet the configured profile targets.");
            guidance.add("Do not convert this screening result directly into a fertiliser dose without local advice.");
            return guidance;
        }
        static void addNutrientGuidance(List<String> output, String nutrient, double actual, double target) {
            if (actual < target * .70) output.add(nutrient + " is substantially below the profile target; confirm with a laboratory.");
            else if (actual < target) output.add(nutrient + " is below the profile target; review crop stage and expected removal.");
            else if (actual > target * 1.8) output.add(nutrient + " is high relative to the profile target; avoid additional application without advice.");
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WEATHER ANALYTICS — LOCAL TREND FORECAST, RAIN AND HEAT INDICATORS
    // ═══════════════════════════════════════════════════════════════════════════

    static class WeatherAnalytics {
        static ArrayList<WeatherForecastDay> forecast(List<WeatherObservation> history, int days) {
            ArrayList<WeatherForecastDay> result = new ArrayList<WeatherForecastDay>();
            if (history == null || history.size() < 3) return result;
            ArrayList<WeatherObservation> ordered = new ArrayList<WeatherObservation>(history);
            ordered.sort(Comparator.comparingLong(o -> o.timestamp));
            int start = Math.max(0, ordered.size() - 14);
            ArrayList<Double> minimum = new ArrayList<Double>(), maximum = new ArrayList<Double>();
            ArrayList<Double> rain = new ArrayList<Double>(), humidity = new ArrayList<Double>();
            for (int i = start; i < ordered.size(); i++) {
                WeatherObservation o = ordered.get(i);
                minimum.add(o.minimumTemperatureC); maximum.add(o.maximumTemperatureC);
                rain.add(o.rainfallMm); humidity.add(o.humidityPercent);
            }
            RegressionResult minModel = TimeSeriesEngine.linearRegression(minimum);
            RegressionResult maxModel = TimeSeriesEngine.linearRegression(maximum);
            RegressionResult rainModel = TimeSeriesEngine.linearRegression(rain);
            double wetFrequency = rain.stream().filter(v -> v > .5).count() / (double) Math.max(1, rain.size());
            double rainProbability = clamp(wetFrequency * 100 + (TimeSeriesEngine.mean(humidity) - 60) * .35, 5, 85);
            double confidence = clamp(25 + ordered.size() * 1.2 + Math.max(0, minModel.rSquared) * 10, 20, 55);
            long dayMillis = 86400000L;
            for (int d = 1; d <= Math.max(1, days); d++) {
                int step = minimum.size() - 1 + d;
                double min = minModel.predictAt(step);
                double max = Math.max(min + 1, maxModel.predictAt(step));
                double projectedRain = Math.max(0, rainModel.predictAt(rain.size() - 1 + d));
                double chance = projectedRain < .2 ? rainProbability * .55 : rainProbability;
                String warning = max >= 38 ? "HEAT WATCH" : min <= 2 ? "COLD WATCH" : projectedRain >= 15 ? "HEAVY RAIN SIGNAL" : "LOCAL TREND ESTIMATE";
                result.add(new WeatherForecastDay(new Date(System.currentTimeMillis() + d * dayMillis), min, max,
                        projectedRain, clamp(TimeSeriesEngine.mean(humidity), 0, 100), chance,
                        confidence, "14-OBSERVATION LINEAR TREND", warning));
            }
            return result;
        }
        static double recentRainTotal(List<WeatherObservation> history, int days) {
            if (history == null) return 0;
            long cutoff = System.currentTimeMillis() - Math.max(1, days) * 86400000L;
            double total = 0;
            for (WeatherObservation observation : history) if (observation.timestamp >= cutoff) total += observation.rainfallMm;
            return total;
        }
        static double heatStressIndex(WeatherObservation latest) {
            if (latest == null) return 0;
            double heat = clamp((latest.maximumTemperatureC - 30) * 7, 0, 100);
            double humidity = clamp((latest.humidityPercent - 65) * .45, 0, 20);
            return clamp(heat + humidity, 0, 100);
        }
        static double drySpellIndex(List<WeatherObservation> history, int windowDays) {
            if (history == null || history.isEmpty()) return 0;
            long cutoff = System.currentTimeMillis() - windowDays * 86400000L;
            int count = 0, dry = 0;
            for (WeatherObservation observation : history) if (observation.timestamp >= cutoff) {
                count++; if (observation.rainfallMm < 1) dry++;
            }
            return count == 0 ? 0 : dry * 100.0 / count;
        }
        static String forecastDisclaimer() { return "LOCAL STATISTICAL ESTIMATE ONLY — not a live or official weather forecast."; }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  CROP INTELLIGENCE — GROWTH, SUITABILITY, STRESS AND DISEASE SCREENING
    // ═══════════════════════════════════════════════════════════════════════════

    static class CropAnalytics {
        static CropInsight analyse(FieldProfile field) {
            if (field == null) return null;
            SoilSample soil = latestSoilSample(field.fieldId);
            SatelliteObservation scene = latestSatelliteObservation(field.fieldId);
            WeatherObservation weather = latestWeatherObservation();
            ArrayList<String> observations = new ArrayList<String>(), actions = new ArrayList<String>();
            double ndvi = scene == null ? Double.NaN : scene.ndvi();
            double soilScore = soil == null ? 55 : SoilHealthService.overallSuitability(field, soil);
            double waterStress = soil == null ? 25 : AgronomyMath.moistureStress(soil.moisturePercent, 18, 78);
            double heatStress = weather == null ? 0 : AgronomyMath.heatStress(weather.maximumTemperatureC, 32);
            double diseaseRisk = diseaseRisk(field, soil, weather);
            double vegetationScore = Double.isFinite(ndvi) ? clamp(ndvi * 100, 0, 100) : 55;
            double health = clamp(soilScore * .36 + vegetationScore * .34 + (100 - waterStress) * .16
                    + (100 - heatStress) * .08 + (100 - diseaseRisk) * .06, 0, 100);
            if (soil == null) observations.add("No soil sample recorded for this field.");
            else observations.add("Latest soil pH: " + fmt(soil.pH, 2) + "; moisture: " + fmt(soil.moisturePercent, 1) + " percent.");
            if (scene == null) observations.add("No satellite scene stored; the vegetation component uses a neutral placeholder.");
            else observations.add("Latest NDVI: " + fmt(ndvi, 3) + " (" + SpectralIndices.vegetationClass(ndvi) + ").");
            if (weather != null) observations.add("Latest weather maximum: " + fmt(weather.maximumTemperatureC, 1) + " °C; humidity: " + fmt(weather.humidityPercent, 0) + " percent.");
            if (waterStress > 30) actions.add("Review root-zone moisture and confirm irrigation need with a field check.");
            if (heatStress > 30) actions.add("Review heat protection and irrigation timing for the current crop stage.");
            if (diseaseRisk > 55) actions.add("Increase scouting frequency; inspect leaves and canopy before any treatment.");
            if (soilScore < 60) actions.add("Arrange a representative soil test and review pH and nutrient constraints.");
            if (actions.isEmpty()) actions.add("Continue routine scouting and update observations after the next monitoring cycle.");
            String condition = health >= 80 ? "GOOD" : health >= 60 ? "MONITOR" : "ATTENTION REQUIRED";
            return new CropInsight(field.fieldId, field.cropProfile().name, health, ndvi,
                    soilScore, waterStress, diseaseRisk, heatStress, condition, observations, actions);
        }
        static double diseaseRisk(FieldProfile field, SoilSample soil, WeatherObservation weather) {
            if (weather == null) return 15;
            double humidity = clamp((weather.humidityPercent - 65) * 1.5, 0, 45);
            double rainfall = clamp(weather.rainfallMm * 1.8, 0, 25);
            double temperature = weather.meanTemperatureC() >= 15 && weather.meanTemperatureC() <= 28 ? 18 : 5;
            double canopy = soil != null && soil.moisturePercent > 80 ? 15 : 0;
            return clamp(humidity + rainfall + temperature + canopy, 0, 100);
        }
        static double estimateGrowingDegreeDays(FieldProfile field, List<WeatherObservation> history) {
            if (field == null || history == null) return 0;
            double total = 0;
            for (WeatherObservation observation : history) if (observation.timestamp >= field.plantingDate)
                total += AgronomyMath.growingDegreeDays(observation.minimumTemperatureC,
                        observation.maximumTemperatureC, field.cropProfile().baseTemperatureC);
            return total;
        }
        static String growthStage(FieldProfile field) {
            if (field == null) return "UNKNOWN";
            double progress = field.daysAfterPlanting(System.currentTimeMillis()) / (double) Math.max(1, field.cropProfile().maturityDays);
            if (progress < .15) return "ESTABLISHMENT";
            if (progress < .40) return "VEGETATIVE GROWTH";
            if (progress < .70) return "REPRODUCTIVE / CANOPY DEVELOPMENT";
            if (progress < 1) return "MATURATION";
            return "POST-MATURITY / HARVEST REVIEW";
        }
        static double roughYieldPotentialIndex(FieldProfile field) {
            CropInsight insight = analyse(field);
            return insight == null ? 0 : clamp(insight.healthScore * (1 - insight.waterStress / 250)
                    * (1 - insight.diseaseRisk / 300), 0, 100);
        }
        static ArrayList<String> cropRotationWarnings(FieldProfile field) {
            ArrayList<String> warnings = new ArrayList<String>();
            if (field == null) return warnings;
            String category = field.cropProfile().category.toLowerCase(Locale.ROOT);
            if (category.contains("legume")) warnings.add("Legume phase: record nodulation; do not assume all nitrogen needs are met automatically.");
            if (category.contains("brassica")) warnings.add("Brassica phase: review clubroot and residue history before repeating the crop family.");
            if (category.contains("cereal")) warnings.add("Cereal phase: consider a break crop to diversify disease and residue pressure.");
            if (warnings.isEmpty()) warnings.add("Review previous crop family, disease records and soil nutrient history.");
            return warnings;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  IRRIGATION PLANNER — WATER REQUIREMENT AND RUN-TIME ESTIMATION
    // ═══════════════════════════════════════════════════════════════════════════

    static class IrrigationPlanner {
        static IrrigationRecommendation calculate(FieldProfile field, WeatherObservation weather, SoilSample soil) {
            if (field == null) return null;
            CropProfile crop = field.cropProfile();
            double min = weather == null ? 18 : weather.minimumTemperatureC;
            double max = weather == null ? 30 : weather.maximumTemperatureC;
            double radiation = weather == null ? 18 : weather.solarRadiationMjM2;
            double eto = AgronomyMath.hargreavesReferenceEt0(min, max, radiation);
            double kc = crop.cropCoefficient(field.daysAfterPlanting(System.currentTimeMillis()));
            double etc = AgronomyMath.cropEvapotranspiration(eto, kc);
            double rain = weather == null ? 0 : AgronomyMath.effectiveRainfall(weather.rainfallMm);
            double soilContribution = soil == null ? .5 : clamp((soil.moisturePercent - 20) * .035, 0, 1.5);
            double net = AgronomyMath.netIrrigationDepthMm(etc, rain, soilContribution);
            double gross = AgronomyMath.grossIrrigationDepthMm(net, field.irrigationEfficiency);
            double volume = AgronomyMath.cubicMetresForDepth(gross, field.areaHectares);
            double runtime = AgronomyMath.irrigationRuntimeMinutes(volume, field.flowRateLitresPerMinute);
            String priority = gross > 5 ? "HIGH" : gross > 2 ? "MEDIUM" : "LOW";
            String explanation = "Hargreaves ET0 × crop coefficient, less effective rainfall and an estimated soil contribution.";
            return new IrrigationRecommendation(field.fieldId, eto, etc, rain, net, gross, volume, runtime, priority, explanation);
        }
        static ArrayList<IrrigationRecommendation> calculateAll() {
            ArrayList<IrrigationRecommendation> result = new ArrayList<IrrigationRecommendation>();
            WeatherObservation weather = latestWeatherObservation();
            for (FieldProfile field : FARM_FIELDS) result.add(calculate(field, weather, latestSoilSample(field.fieldId)));
            result.sort((a, b) -> Double.compare(b.waterVolumeM3, a.waterVolumeM3));
            return result;
        }
        static String waterSavingGuidance(FieldProfile field) {
            if (field == null) return "Select a field.";
            String method = field.irrigationMethod == null ? "unspecified" : field.irrigationMethod;
            if (method.equalsIgnoreCase("Drip")) return "Inspect emitters, pressure uniformity and filter maintenance.";
            if (method.equalsIgnoreCase("Sprinkler")) return "Consider wind drift, distribution uniformity and evaporation losses.";
            if (method.equalsIgnoreCase("Flood")) return "Review field levelling, infiltration and tail-water recovery.";
            return "Record the irrigation method and verify system efficiency with field measurements.";
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DECISION SUPPORT ENGINE — ALERT GENERATION AND ACTION PRIORITISATION
    // ═══════════════════════════════════════════════════════════════════════════

    static class DecisionSupportEngine {
        static ArrayList<FarmAlert> scanAllFields() {
            ArrayList<FarmAlert> generated = new ArrayList<FarmAlert>();
            WeatherObservation weather = latestWeatherObservation();
            for (FieldProfile field : FARM_FIELDS) {
                if ("ARCHIVED".equalsIgnoreCase(field.status)) continue;
                SoilSample soil = latestSoilSample(field.fieldId);
                CropInsight insight = CropAnalytics.analyse(field);
                if (soil != null && soil.moisturePercent < 18)
                    generated.add(new FarmAlert(field.fieldId, "WATER", "Low soil moisture",
                            "Latest stored sample is below the configured 18% screening threshold.", "HIGH"));
                if (soil != null && soil.moisturePercent > 85)
                    generated.add(new FarmAlert(field.fieldId, "WATER", "High soil moisture",
                            "Inspect drainage and root-zone aeration.", "MEDIUM"));
                if (weather != null && weather.maximumTemperatureC >= 38)
                    generated.add(new FarmAlert(field.fieldId, "WEATHER", "Heat condition watch",
                            "Stored maximum temperature reached 38 °C or higher.", "HIGH"));
                if (insight != null && insight.diseaseRisk >= 60)
                    generated.add(new FarmAlert(field.fieldId, "CROP HEALTH", "Disease-conducive conditions",
                            "Humidity and wetness rules indicate a scouting priority; this is not a diagnosis.", "MEDIUM"));
                Item matching = findInventoryCrop(field.cropProfile().name);
                if (matching != null && matching.isLowStock())
                    generated.add(new FarmAlert(field.fieldId, "INVENTORY", "Crop input inventory low",
                            matching.name + " is below its inventory threshold.", "LOW"));
            }
            FARM_ALERTS.clear();
            FARM_ALERTS.addAll(generated);
            buildRecommendations(generated);
            return generated;
        }

        static Item findInventoryCrop(String cropName) {
            for (Item item : inventory) if (item.name.equalsIgnoreCase(cropName)) return item;
            return null;
        }

        static void buildRecommendations(List<FarmAlert> alerts) {
            FARM_RECOMMENDATIONS.clear();
            for (FarmAlert alert : alerts) {
                String action = alert.category.equals("WATER")
                        ? "Inspect the field and verify root-zone moisture before adjusting irrigation."
                        : alert.category.equals("WEATHER")
                        ? "Review crop stage and local heat-protection practices."
                        : alert.category.equals("CROP HEALTH")
                        ? "Scout representative plants and document symptoms before treatment."
                        : "Review reorder timing and supplier lead time.";
                FARM_RECOMMENDATIONS.add(new FarmRecommendation(alert.fieldId, alert.category,
                        alert.title, action, alert.description, alert.severity,
                        "Generated from stored local observations and configured thresholds."));
            }
        }

        static ArrayList<FarmRecommendation> prioritisedRecommendations() {
            ArrayList<FarmRecommendation> sorted = new ArrayList<FarmRecommendation>(FARM_RECOMMENDATIONS);
            sorted.sort((a, b) -> priorityWeight(b.priority) - priorityWeight(a.priority));
            return sorted;
        }

        static int priorityWeight(String priority) {
            if ("CRITICAL".equalsIgnoreCase(priority)) return 4;
            if ("HIGH".equalsIgnoreCase(priority)) return 3;
            if ("MEDIUM".equalsIgnoreCase(priority)) return 2;
            return 1;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SENSOR QUALITY — RANGE CHECKS, SMOOTHING AND DEVICE HEALTH
    // ═══════════════════════════════════════════════════════════════════════════

    static class SensorAnalytics {
        static String validateReading(SensorReading reading) {
            if (reading == null) return "INVALID: reading is null";
            String metric = reading.metric.toUpperCase(Locale.ROOT);
            if (metric.contains("MOISTURE") || metric.contains("HUMIDITY"))
                return reading.value < 0 || reading.value > 100 ? "OUT OF RANGE" : "VALID RANGE";
            if (metric.contains("PH")) return reading.value < 0 || reading.value > 14 ? "OUT OF RANGE" : "VALID RANGE";
            if (metric.contains("TEMPERATURE")) return reading.value < -50 || reading.value > 70 ? "OUT OF RANGE" : "VALID RANGE";
            if (metric.contains("EC")) return reading.value < 0 || reading.value > 50 ? "OUT OF RANGE" : "VALID RANGE";
            return Double.isFinite(reading.value) ? "UNCLASSIFIED METRIC" : "INVALID VALUE";
        }

        static double median(List<SensorReading> readings) {
            if (readings == null || readings.isEmpty()) return 0;
            ArrayList<Double> values = new ArrayList<Double>();
            for (SensorReading reading : readings) if (Double.isFinite(reading.value)) values.add(reading.value);
            if (values.isEmpty()) return 0;
            Collections.sort(values);
            int middle = values.size() / 2;
            return values.size() % 2 == 0 ? (values.get(middle - 1) + values.get(middle)) / 2.0 : values.get(middle);
        }

        static double latestValue(String fieldId, String metric) {
            ArrayList<SensorReading> readings = readingsForField(fieldId, metric);
            return readings.isEmpty() ? Double.NaN : readings.get(readings.size() - 1).value;
        }

        static int staleDeviceCount(long staleAfterMillis) {
            HashMap<String, Long> latest = new HashMap<String, Long>();
            for (SensorReading reading : SENSOR_HISTORY) {
                Long previous = latest.get(reading.deviceId);
                latest.put(reading.deviceId, Math.max(previous == null ? 0L : previous, reading.timestamp));
            }
            int stale = 0;
            long cutoff = System.currentTimeMillis() - staleAfterMillis;
            for (Long timestamp : latest.values()) if (timestamp < cutoff) stale++;
            return stale;
        }

        static ArrayList<String> dataQualitySummary() {
            ArrayList<String> summary = new ArrayList<String>();
            int invalid = 0, unclassified = 0;
            for (SensorReading reading : SENSOR_HISTORY) {
                String status = validateReading(reading);
                if (status.startsWith("OUT") || status.startsWith("INVALID")) invalid++;
                if (status.startsWith("UNCLASSIFIED")) unclassified++;
            }
            summary.add("Stored readings: " + SENSOR_HISTORY.size());
            summary.add("Out-of-range or invalid readings: " + invalid);
            summary.add("Metrics without configured range rules: " + unclassified);
            summary.add("Stale devices (24 h): " + staleDeviceCount(86400000L));
            return summary;
        }

        static ArrayList<SensorReading> recentReadings(String fieldId, String metric, int maximum) {
            ArrayList<SensorReading> selected = readingsForField(fieldId, metric);
            int start = Math.max(0, selected.size() - Math.max(1, maximum));
            return new ArrayList<SensorReading>(selected.subList(start, selected.size()));
        }

        static double smoothedValue(String fieldId, String metric, int window) {
            ArrayList<SensorReading> selected = recentReadings(fieldId, metric, window);
            ArrayList<Double> values = new ArrayList<Double>();
            for (SensorReading reading : selected) values.add(reading.value);
            return TimeSeriesEngine.movingAverage(values, window);
        }

        static int invalidReadingCount() {
            int invalid = 0;
            for (SensorReading reading : SENSOR_HISTORY) {
                String result = validateReading(reading);
                if (result.startsWith("INVALID") || result.startsWith("OUT OF RANGE")) invalid++;
            }
            return invalid;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADVANCED DATA REPOSITORY — ATOMIC SAVE, LOAD AND CSV EXPORT
    // ═══════════════════════════════════════════════════════════════════════════

    static void loadAdvancedData() {
        File file = new File(ADVANCED_DATA_FILE);
        if (!file.isFile()) { ADVANCED_DATA_LOADED = true; return; }
        try (ObjectInputStream input = new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            Object object = input.readObject();
            if (!(object instanceof AdvancedDataStore)) throw new IOException("Unsupported advanced data format.");
            AdvancedDataStore store = (AdvancedDataStore) object;
            FARM_FIELDS.clear(); FARM_FIELDS.addAll(store.fields);
            SOIL_SAMPLES.clear(); SOIL_SAMPLES.addAll(store.soilSamples);
            WEATHER_HISTORY.clear(); WEATHER_HISTORY.addAll(store.weather);
            SATELLITE_HISTORY.clear(); SATELLITE_HISTORY.addAll(store.satellite);
            SENSOR_HISTORY.clear(); SENSOR_HISTORY.addAll(store.sensors);
            FARM_ALERTS.clear(); FARM_ALERTS.addAll(store.alerts);
            FARM_RECOMMENDATIONS.clear(); FARM_RECOMMENDATIONS.addAll(store.recommendations);
            if (store.tasks != null) { FARM_TASKS.clear(); FARM_TASKS.addAll(store.tasks); }
            if (store.scouting != null) { PEST_SCOUTING_RECORDS.clear(); PEST_SCOUTING_RECORDS.addAll(store.scouting); }
            if (store.harvests != null) { HARVEST_RECORDS.clear(); HARVEST_RECORDS.addAll(store.harvests); }
            if (store.nutrientPlans != null) { NUTRIENT_PLANS.clear(); NUTRIENT_PLANS.addAll(store.nutrientPlans); }
            if (store.rotations != null) { CROP_ROTATION_HISTORY.clear(); CROP_ROTATION_HISTORY.addAll(store.rotations); }
            if (store.equipment != null) { EQUIPMENT_ASSETS.clear(); EQUIPMENT_ASSETS.addAll(store.equipment); }
            if (store.bookings != null) { EQUIPMENT_BOOKINGS.clear(); EQUIPMENT_BOOKINGS.addAll(store.bookings); }
            if (store.auditTrail != null) { FARM_AUDIT_TRAIL.clear(); FARM_AUDIT_TRAIL.addAll(store.auditTrail); }
            if (store.marketPrices != null) { MARKET_PRICE_HISTORY.clear(); MARKET_PRICE_HISTORY.addAll(store.marketPrices); }
            restoreOperationsRecords(store);
            ADVANCED_DATA_IS_DEMO = store.demoData;
            ADVANCED_DATA_LOADED = true;
            addLog("Advanced field workspace loaded: " + FARM_FIELDS.size() + " fields.");
        } catch (Exception exception) {
            ADVANCED_DATA_LOADED = false;
            addLog("Advanced data load warning: " + exception.getMessage());
        }
    }

    static void saveAdvancedData() {
        AdvancedDataStore store = new AdvancedDataStore();
        store.fields.addAll(FARM_FIELDS); store.soilSamples.addAll(SOIL_SAMPLES);
        store.weather.addAll(WEATHER_HISTORY); store.satellite.addAll(SATELLITE_HISTORY);
        store.sensors.addAll(SENSOR_HISTORY); store.alerts.addAll(FARM_ALERTS);
        store.recommendations.addAll(FARM_RECOMMENDATIONS); store.demoData = ADVANCED_DATA_IS_DEMO;
        store.tasks.addAll(FARM_TASKS); store.scouting.addAll(PEST_SCOUTING_RECORDS);
        store.harvests.addAll(HARVEST_RECORDS); store.nutrientPlans.addAll(NUTRIENT_PLANS);
        store.rotations.addAll(CROP_ROTATION_HISTORY); store.equipment.addAll(EQUIPMENT_ASSETS);
        store.bookings.addAll(EQUIPMENT_BOOKINGS); store.auditTrail.addAll(FARM_AUDIT_TRAIL);
        store.marketPrices.addAll(MARKET_PRICE_HISTORY);
        persistOperationsRecords(store);
        File target = new File(ADVANCED_DATA_FILE);
        File temporary = new File(ADVANCED_DATA_FILE + ".tmp");
        try (ObjectOutputStream output = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(temporary)))) {
            output.writeObject(store); output.flush();
        } catch (Exception exception) { addLog("Advanced data save failed: " + exception.getMessage()); return; }
        try {
            try {
                Files.move(temporary.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            LAST_ADVANCED_SAVE = System.currentTimeMillis();
            addLog("Advanced field workspace saved.");
        } catch (IOException exception) { addLog("Could not replace advanced data file: " + exception.getMessage()); }
    }

    static void seedAdvancedDemoDataIfEmpty() {
        if (!FARM_FIELDS.isEmpty()) return;
        ADVANCED_DATA_IS_DEMO = true;
        long now = System.currentTimeMillis();
        FieldProfile north = new FieldProfile("FLD-001", "North Field", 2.4, new GeoPoint(25.2048, 55.2708));
        north.cropCode = "WHEAT"; north.soilType = "Sandy loam"; north.plantingDate = now - 48L * 86400000L;
        FieldProfile east = new FieldProfile("FLD-002", "East Block", 1.7, new GeoPoint(25.2070, 55.2760));
        east.cropCode = "TOMATO"; east.soilType = "Loam"; east.plantingDate = now - 62L * 86400000L;
        FieldProfile south = new FieldProfile("FLD-003", "South Plot", 3.1, new GeoPoint(25.1990, 55.2690));
        south.cropCode = "CORN"; south.soilType = "Silty loam"; south.plantingDate = now - 35L * 86400000L;
        south.irrigationMethod = "Sprinkler";
        FieldProfile orchard = new FieldProfile("FLD-004", "Orchard Zone", 1.2, new GeoPoint(25.2020, 55.2800));
        orchard.cropCode = "MANGO"; orchard.soilType = "Sandy loam"; orchard.plantingDate = now - 130L * 86400000L;
        FARM_FIELDS.addAll(Arrays.asList(north, east, south, orchard));
        SOIL_SAMPLES.add(new SoilSample("SMP-001", north.fieldId, 6.6, 58, 24, 42, 34));
        SOIL_SAMPLES.add(new SoilSample("SMP-002", east.fieldId, 6.2, 72, 31, 86, 26));
        SOIL_SAMPLES.add(new SoilSample("SMP-003", south.fieldId, 7.1, 44, 19, 35, 18));
        SOIL_SAMPLES.add(new SoilSample("SMP-004", orchard.fieldId, 5.7, 62, 27, 74, 41));
        Random demoRandom = new Random(20260418L);
        for (int i = 20; i >= 0; i--) {
            double seasonal = Math.sin(i / 5.0) * 2.0;
            double min = 19 + seasonal + demoRandom.nextDouble() * 2;
            double max = min + 8 + demoRandom.nextDouble() * 3.5;
            double rain = demoRandom.nextDouble() < .19 ? demoRandom.nextDouble() * 12 : 0;
            WeatherObservation observation = new WeatherObservation(now - i * 86400000L, min, max,
                    45 + demoRandom.nextDouble() * 35, rain, 5 + demoRandom.nextDouble() * 14);
            observation.source = "SIMULATED DEMO DATA — NOT A LIVE WEATHER FEED";
            observation.solarRadiationMjM2 = 15 + demoRandom.nextDouble() * 8;
            WEATHER_HISTORY.add(observation);
        }
        String[] ids = {north.fieldId, east.fieldId, south.fieldId, orchard.fieldId};
        for (int i = 0; i < ids.length; i++) {
            SatelliteObservation scene = new SatelliteObservation("DEMO-SCENE-" + (i + 1), ids[i], now - (i + 1) * 86400000L,
                    .10 + demoRandom.nextDouble() * .10, .42 + demoRandom.nextDouble() * .32, .17, .23);
            scene.platform = "SYNTHETIC DEMO";
            scene.provenance = "SIMULATED REFLECTANCE VALUES — NOT SATELLITE IMAGERY";
            scene.verifiedExternalSource = false;
            SATELLITE_HISTORY.add(scene);
        }
        for (FieldProfile field : FARM_FIELDS) for (int d = 0; d < 10; d++) {
            SENSOR_HISTORY.add(new SensorReading("SNS-" + field.fieldId, field.fieldId, "SOIL_MOISTURE",
                    now - d * 3600000L, 24 + demoRandom.nextDouble() * 28, "%"));
            SENSOR_HISTORY.add(new SensorReading("SNS-TEMP-" + field.fieldId, field.fieldId, "SOIL_TEMPERATURE",
                    now - d * 3600000L, 19 + demoRandom.nextDouble() * 8, "°C"));
        }
        addLog("Loaded clearly labelled synthetic field demo data. Replace with verified readings before deployment.");
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  CSV DATA EXCHANGE — SENSOR IMPORT AND FIELD EXPORT
    // ═══════════════════════════════════════════════════════════════════════════

    static ArrayList<String> parseCsvLine(String line) {
        ArrayList<String> values = new ArrayList<String>();
        if (line == null) return values;
        StringBuilder value = new StringBuilder(); boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') { value.append('"'); i++; }
                else quoted = !quoted;
            } else if (c == ',' && !quoted) { values.add(value.toString()); value.setLength(0); }
            else value.append(c);
        }
        values.add(value.toString());
        return values;
    }

    static String csvEscape(String text) {
        String value = text == null ? "" : text;
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) return "\"" + value.replace("\"", "\"\"") + "\"";
        return value;
    }

    static AnalyticsResult<Integer> importSensorCsv(File file) {
        if (file == null || !file.isFile()) return AnalyticsResult.failure("Select an existing CSV file.");
        int imported = 0, skipped = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line; boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                ArrayList<String> columns = parseCsvLine(line);
                if (first && columns.size() > 0 && columns.get(0).toLowerCase(Locale.ROOT).contains("device")) { first = false; continue; }
                first = false;
                if (columns.size() < 6) { skipped++; continue; }
                try {
                    String device = columns.get(0).trim(), field = columns.get(1).trim(), metric = columns.get(2).trim();
                    long timestamp = Long.parseLong(columns.get(3).trim());
                    double value = Double.parseDouble(columns.get(4).trim());
                    if (findField(field) == null) { skipped++; continue; }
                    SensorReading reading = new SensorReading(device, field, metric, timestamp, value, columns.get(5).trim());
                    reading.source = "CSV IMPORT: " + file.getName();
                    reading.status = SensorAnalytics.validateReading(reading);
                    SENSOR_HISTORY.add(reading); imported++;
                } catch (Exception rowException) { skipped++; }
            }
        } catch (IOException exception) { return AnalyticsResult.failure("CSV import failed: " + exception.getMessage()); }
        while (SENSOR_HISTORY.size() > MAX_SENSOR_HISTORY) SENSOR_HISTORY.remove(0);
        ADVANCED_DATA_IS_DEMO = false;
        saveAdvancedData();
        return AnalyticsResult.success(imported, "Imported " + imported + " sensor rows; skipped " + skipped + " rows.");
    }

    static void exportFieldSummaryCsv(File destination) throws IOException {
        if (destination == null) throw new IOException("Destination file is required.");
        File parent = destination.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) throw new IOException("Could not create export directory.");
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(destination), StandardCharsets.UTF_8))) {
            writer.println("Field ID,Field Name,Area (ha),Crop,Soil Type,Latitude,Longitude,NDVI,Soil Moisture (%),Health Index");
            for (FieldProfile field : FARM_FIELDS) {
                SatelliteObservation scene = latestSatelliteObservation(field.fieldId);
                SoilSample soil = latestSoilSample(field.fieldId);
                CropInsight insight = CropAnalytics.analyse(field);
                writer.println(csvEscape(field.fieldId) + "," + csvEscape(field.name) + "," + field.areaHectares + ","
                        + csvEscape(field.cropProfile().name) + "," + csvEscape(field.soilType) + ","
                        + field.centre.latitude + "," + field.centre.longitude + ","
                        + (scene == null ? "" : scene.ndvi()) + "," + (soil == null ? "" : soil.moisturePercent) + ","
                        + (insight == null ? "" : insight.healthScore));
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  FIELD REGISTRY OPERATIONS — CREATE, UPDATE, VALIDATE AND ARCHIVE
    // ═══════════════════════════════════════════════════════════════════════════

    static AnalyticsResult<FieldProfile> addField(String fieldId, String name, double area,
                                                  double latitude, double longitude, String cropCode) {
        if (findField(fieldId) != null) return AnalyticsResult.failure("A field with this ID already exists.");
        if (!CROP_CATALOG.containsKey(cropCode)) return AnalyticsResult.failure("Unknown crop profile: " + cropCode);
        try {
            FieldProfile field = new FieldProfile(fieldId, name, area, new GeoPoint(latitude, longitude));
            field.cropCode = cropCode;
            FARM_FIELDS.add(field);
            ADVANCED_DATA_IS_DEMO = false;
            saveAdvancedData();
            return AnalyticsResult.success(field, "Field created successfully.");
        } catch (IllegalArgumentException exception) { return AnalyticsResult.failure(exception.getMessage()); }
    }

    static AnalyticsResult<Boolean> archiveField(String fieldId) {
        FieldProfile field = findField(fieldId);
        if (field == null) return AnalyticsResult.failure("Field was not found.");
        field.status = "ARCHIVED";
        saveAdvancedData();
        return AnalyticsResult.success(Boolean.TRUE, "Field archived. Historical records were retained.");
    }

    static ArrayList<FieldProfile> activeFields() {
        ArrayList<FieldProfile> result = new ArrayList<FieldProfile>();
        for (FieldProfile field : FARM_FIELDS) if (!"ARCHIVED".equalsIgnoreCase(field.status)) result.add(field);
        return result;
    }

    static double totalRegisteredAreaHectares() {
        double total = 0;
        for (FieldProfile field : activeFields()) total += field.areaHectares;
        return total;
    }

    static HashMap<String, Double> areaByCrop() {
        HashMap<String, Double> totals = new HashMap<String, Double>();
        for (FieldProfile field : activeFields()) {
            String crop = field.cropProfile().name;
            totals.put(crop, (totals.containsKey(crop) ? totals.get(crop) : 0.0) + field.areaHectares);
        }
        return totals;
    }

    static void addSoilSample(SoilSample sample) {
        if (sample == null) throw new IllegalArgumentException("Soil sample is required.");
        if (findField(sample.fieldId) == null) throw new IllegalArgumentException("The sample field does not exist.");
        SOIL_SAMPLES.add(sample);
        while (SOIL_SAMPLES.size() > MAX_SOIL_SAMPLES) SOIL_SAMPLES.remove(0);
        ADVANCED_DATA_IS_DEMO = false; saveAdvancedData();
    }

    static void addWeatherObservation(WeatherObservation observation) {
        if (observation == null) throw new IllegalArgumentException("Weather observation is required.");
        WEATHER_HISTORY.add(observation);
        WEATHER_HISTORY.sort(Comparator.comparingLong(o -> o.timestamp));
        while (WEATHER_HISTORY.size() > MAX_WEATHER_HISTORY) WEATHER_HISTORY.remove(0);
        ADVANCED_DATA_IS_DEMO = false; saveAdvancedData();
    }

    static void addSatelliteObservation(SatelliteObservation observation) {
        if (observation == null) throw new IllegalArgumentException("Satellite observation is required.");
        if (findField(observation.fieldId) == null) throw new IllegalArgumentException("The scene field does not exist.");
        SATELLITE_HISTORY.add(observation);
        while (SATELLITE_HISTORY.size() > MAX_SATELLITE_SCENES) SATELLITE_HISTORY.remove(0);
        ADVANCED_DATA_IS_DEMO = false; saveAdvancedData();
    }

    static void addSensorReading(SensorReading reading) {
        if (reading == null) throw new IllegalArgumentException("Sensor reading is required.");
        if (findField(reading.fieldId) == null) throw new IllegalArgumentException("The reading field does not exist.");
        reading.status = SensorAnalytics.validateReading(reading);
        SENSOR_HISTORY.add(reading);
        while (SENSOR_HISTORY.size() > MAX_SENSOR_HISTORY) SENSOR_HISTORY.remove(0);
        ADVANCED_DATA_IS_DEMO = false; saveAdvancedData();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  PREMIUM SWING COMPONENTS — GLASS CARDS, METRICS, CHARTS AND FIELD DEPTH
    // ═══════════════════════════════════════════════════════════════════════════

    static JPanel premiumPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JPanel premiumCard(String title) {
        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(0, 0, 0, 65));
                g.fillRoundRect(4, 6, getWidth() - 8, getHeight() - 8, 20, 20);
                g.setPaint(new GradientPaint(0, 0, PREMIUM_SURFACE_LIGHT, 0, getHeight(), PREMIUM_SURFACE));
                g.fillRoundRect(0, 0, getWidth() - 6, getHeight() - 8, 20, 20);
                g.setColor(new Color(255, 255, 255, 24));
                g.drawRoundRect(0, 0, getWidth() - 7, getHeight() - 9, 20, 20);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(13, 15, 13, 15));
        if (title != null) {
            JLabel heading = new JLabel(title);
            heading.setFont(new Font("Segoe UI", Font.BOLD, 15));
            heading.setForeground(PREMIUM_TEXT);
            card.add(heading, BorderLayout.NORTH);
        }
        return card;
    }

    static JLabel premiumLabel(String text, int size, boolean bold, Color colour) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(colour);
        return label;
    }

    static JButton premiumButton(String text, Color accent) {
        JButton button = new JButton(text) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isPressed() ? accent.darker() : accent;
                if (getModel().isRollover()) base = base.brighter();
                g.setColor(new Color(0, 0, 0, 55));
                g.fillRoundRect(1, 3, getWidth() - 2, getHeight() - 4, 15, 15);
                g.setPaint(new GradientPaint(0, 0, base, 0, getHeight(), base.darker()));
                g.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 5, 15, 15);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 13, 9, 13));
        button.setForeground(new Color(12, 28, 22));
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    static JPanel premiumMetric(String label, String value, String detail, Color accent) {
        JPanel card = premiumCard(label);
        JPanel valueBox = new JPanel();
        valueBox.setOpaque(false);
        valueBox.setLayout(new BoxLayout(valueBox, BoxLayout.Y_AXIS));
        JLabel amount = premiumLabel(value, 25, true, accent);
        JLabel note = premiumLabel(detail, 11, false, PREMIUM_MUTED);
        amount.setAlignmentX(Component.LEFT_ALIGNMENT);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        valueBox.add(amount);
        valueBox.add(Box.createVerticalStrut(4));
        valueBox.add(note);
        card.add(valueBox, BorderLayout.CENTER);
        return card;
    }

    static JTable premiumTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(31);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setBackground(PREMIUM_SURFACE);
        table.setForeground(PREMIUM_TEXT);
        table.setGridColor(new Color(255, 255, 255, 18));
        table.setSelectionBackground(new Color(70, 115, 160));
        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(35, 48, 64));
        header.setForeground(PREMIUM_ACCENT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setReorderingAllowed(false);
        return table;
    }

    static JScrollPane premiumScroll(Component component) {
        JScrollPane scroll = new JScrollPane(component);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(PREMIUM_SURFACE);
        scroll.setBackground(PREMIUM_SURFACE);
        return scroll;
    }

    static void addPremiumHeading(JPanel parent, String title, String subtitle) {
        JPanel heading = premiumPanel(new BorderLayout(0, 5));
        heading.add(premiumLabel(title, 24, true, PREMIUM_TEXT), BorderLayout.NORTH);
        heading.add(premiumLabel(subtitle, 12, false, PREMIUM_MUTED), BorderLayout.SOUTH);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        parent.add(heading, BorderLayout.NORTH);
    }

    static JLabel demoDataLabel() {
        return premiumLabel(ADVANCED_DATA_IS_DEMO ? "● SAMPLE DATA  ·  DEMONSTRATION" : "● LOCAL FARM DATA",
                10, true, ADVANCED_DATA_IS_DEMO ? PREMIUM_AMBER : PREMIUM_GREEN);
    }

    static JPanel premiumKpiRow() {
        JPanel row = premiumPanel(new GridLayout(1, 4, 10, 0));
        row.add(premiumMetric("REGISTERED FIELDS", String.valueOf(activeFields().size()), "Active farm records", PREMIUM_ACCENT));
        row.add(premiumMetric("TOTAL AREA", fmt(totalRegisteredAreaHectares(), 2) + " ha", "Active field area", PREMIUM_GREEN));
        row.add(premiumMetric("SOIL SAMPLES", String.valueOf(SOIL_SAMPLES.size()), "Stored measurements", PREMIUM_AMBER));
        row.add(premiumMetric("SENSOR READINGS", String.valueOf(SENSOR_HISTORY.size()), "Stored observations", new Color(189, 158, 255)));
        row.setPreferredSize(new Dimension(0, 100));
        return row;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADVANCED WORKSPACE — ONE NAVIGATION ITEM, NINE CONNECTED WORK AREAS
    // ═══════════════════════════════════════════════════════════════════════════

    static void buildFieldIntelligencePanel(JPanel parent) {
        final CardLayout cards = new CardLayout();
        final JPanel pageHost = new JPanel(cards);
        pageHost.setOpaque(false);
        final Map<String, JPanel> pages = new LinkedHashMap<String, JPanel>();
        final Map<String, WorkspaceTabButton> buttons = new LinkedHashMap<String, WorkspaceTabButton>();

        LinkedHashMap<String, AdvancedTabBuilder> builders = new LinkedHashMap<String, AdvancedTabBuilder>();
        builders.put("Overview", FARMSAT_PRO_ULTRA::buildFieldOverviewTab);
        builders.put("3D Field Map", FARMSAT_PRO_ULTRA::buildFarmMapTab);
        builders.put("Soil Lab", FARMSAT_PRO_ULTRA::buildSoilLabTab);
        builders.put("Crop Insights", FARMSAT_PRO_ULTRA::buildCropInsightsTab);
        builders.put("Weather Lab", FARMSAT_PRO_ULTRA::buildWeatherLabTab);
        builders.put("Satellite Data", FARMSAT_PRO_ULTRA::buildSatelliteTab);
        builders.put("Sensor Hub", FARMSAT_PRO_ULTRA::buildSensorHubTab);
        builders.put("Irrigation", FARMSAT_PRO_ULTRA::buildIrrigationTab);
        builders.put("Nutrient Lab", FARMSAT_PRO_ULTRA::buildNutrientPlannerTab);
        builders.put("Task Board", FARMSAT_PRO_ULTRA::buildTaskBoardTab);
        builders.put("Harvest", FARMSAT_PRO_ULTRA::buildHarvestAnalyticsTab);
        builders.put("Scouting", FARMSAT_PRO_ULTRA::buildScoutingTab);
        builders.put("Equipment", FARMSAT_PRO_ULTRA::buildEquipmentTab);
        builders.put("Rotation", FARMSAT_PRO_ULTRA::buildRotationTab);
        builders.put("Decision Support", FARMSAT_PRO_ULTRA::buildDecisionSupportTab);
        builders.put("Risk Review", FARMSAT_PRO_ULTRA::buildRiskReviewTab);
        builders.put("Market History", FARMSAT_PRO_ULTRA::buildMarketHistoryTab);

        JPanel workspace = new JPanel(new BorderLayout(0, 10));
        workspace.setOpaque(false);

        // The top ribbon replaces the old second vertical sidebar. This recovers
        // nearly 190 px of canvas width for the field visualisation and inspector.
        JPanel navigationDeck = premiumPanel(new BorderLayout(0, 7));
        navigationDeck.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 17), 1),
                BorderFactory.createEmptyBorder(9, 11, 10, 11)));
        JPanel navigationHeading = premiumPanel(new BorderLayout());
        JLabel navigationTitle = premiumLabel("FARM WORKSPACE", 9, true, PREMIUM_MUTED);
        JLabel navigationCount = premiumLabel("17 CONNECTED WORK AREAS  ·  LOCAL WORKSPACE", 8, true, new Color(113, 145, 130));
        navigationHeading.add(navigationTitle, BorderLayout.WEST);
        navigationHeading.add(navigationCount, BorderLayout.EAST);
        navigationDeck.add(navigationHeading, BorderLayout.NORTH);

        JPanel menuGrid = new JPanel(new GridLayout(2, 9, 7, 6));
        menuGrid.setOpaque(false);
        for (Map.Entry<String, AdvancedTabBuilder> entry : builders.entrySet()) {
            final String title = entry.getKey();
            JPanel placeholder = premiumPanel(new BorderLayout());
            placeholder.setBorder(BorderFactory.createEmptyBorder(5, 7, 5, 7));
            placeholder.putClientProperty(ADVANCED_TAB_BUILDER_KEY, entry.getValue());
            pages.put(title, placeholder);
            pageHost.add(placeholder, title);

            WorkspaceTabButton button = new WorkspaceTabButton(workspaceIcon(title), title);
            button.addActionListener(e -> {
                if (overviewPerspectiveMap != null) overviewPerspectiveMap.setAnimated("Overview".equals(title));
                if (fullFarmPerspectiveMap != null) fullFarmPerspectiveMap.setAnimated("3D Field Map".equals(title));
                JPanel selectedPage = pages.get(title);
                buildLazyAdvancedTab(selectedPage);
                cards.show(pageHost, title);
                for (Map.Entry<String, WorkspaceTabButton> item : buttons.entrySet())
                    item.getValue().setActive(item.getKey().equals(title));
                if ("Overview".equals(title) && overviewPerspectiveMap != null)
                    overviewPerspectiveMap.setAnimated(true);
                if ("3D Field Map".equals(title) && fullFarmPerspectiveMap != null)
                    fullFarmPerspectiveMap.setAnimated(true);
            });
            buttons.put(title, button);
            menuGrid.add(button);
        }
        navigationDeck.add(menuGrid, BorderLayout.CENTER);
        workspace.add(navigationDeck, BorderLayout.NORTH);
        workspace.add(pageHost, BorderLayout.CENTER);
        parent.add(workspace, BorderLayout.CENTER);

        JPanel overview = pages.get("Overview");
        buildLazyAdvancedTab(overview);
        cards.show(pageHost, "Overview");
        for (Map.Entry<String, WorkspaceTabButton> entry : buttons.entrySet())
            entry.getValue().setActive("Overview".equals(entry.getKey()));
        if (activePerspectiveMap != null) activePerspectiveMap.setAnimated(true);
    }

    static String workspaceIcon(String title) {
        if ("Overview".equals(title)) return "⌂";
        if ("3D Field Map".equals(title)) return "◇";
        if ("Soil Lab".equals(title) || "Nutrient Lab".equals(title)) return "◉";
        if ("Crop Insights".equals(title) || "Rotation".equals(title)) return "❋";
        if ("Weather Lab".equals(title)) return "☼";
        if ("Satellite Data".equals(title)) return "◌";
        if ("Sensor Hub".equals(title)) return "⌁";
        if ("Irrigation".equals(title)) return "≈";
        if ("Task Board".equals(title)) return "☷";
        if ("Harvest".equals(title)) return "⌑";
        if ("Scouting".equals(title)) return "⌕";
        if ("Equipment".equals(title)) return "⚙";
        if ("Decision Support".equals(title)) return "✧";
        if ("Risk Review".equals(title)) return "△";
        return "▤";
    }

    static class WorkspaceTabButton extends JButton {
        private boolean active;
        WorkspaceTabButton(String icon, String title) {
            super(icon + "   " + title);
            setFont(new Font("Segoe UI", Font.PLAIN, 10));
            setForeground(new Color(177, 196, 185));
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 6));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(title);
        }
        void setActive(boolean value) { active = value; repaint(); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g.setPaint(new GradientPaint(0, 0, new Color(48, 91, 69), 0, getHeight(), new Color(31, 59, 48)));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                g.setColor(new Color(135, 219, 174, 150));
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);
                setForeground(new Color(239, 249, 239));
                setFont(new Font("Segoe UI", Font.BOLD, 10));
            } else {
                setForeground(new Color(170, 190, 180));
                setFont(new Font("Segoe UI", Font.PLAIN, 10));
                if (getModel().isRollover()) {
                    g.setColor(new Color(255, 255, 255, 13));
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                }
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final String ADVANCED_TAB_BUILDER_KEY = "farmsat.advancedTabBuilder";
    static PerspectiveFarmPanel activePerspectiveMap;
    static PerspectiveFarmPanel overviewPerspectiveMap;
    static PerspectiveFarmPanel fullFarmPerspectiveMap;

    static void addLazyAdvancedTab(JTabbedPane tabs, String title, AdvancedTabBuilder builder) {
        JPanel placeholder = premiumPanel(new BorderLayout());
        placeholder.setBorder(BorderFactory.createEmptyBorder(12, 10, 10, 10));
        placeholder.putClientProperty(ADVANCED_TAB_BUILDER_KEY, builder);
        JLabel loading = premiumLabel("This workspace loads when selected.", 12, false, PREMIUM_MUTED);
        loading.setHorizontalAlignment(SwingConstants.CENTER);
        placeholder.add(loading, BorderLayout.CENTER);
        tabs.addTab(title, placeholder);
    }

    static void buildLazyAdvancedTab(Component component) {
        if (!(component instanceof JPanel)) return;
        JPanel panel = (JPanel) component;
        Object candidate = panel.getClientProperty(ADVANCED_TAB_BUILDER_KEY);
        if (!(candidate instanceof AdvancedTabBuilder)) return;

        // Clear the marker before building, so re-entrant tab events cannot duplicate components.
        panel.putClientProperty(ADVANCED_TAB_BUILDER_KEY, null);
        panel.removeAll();
        ((AdvancedTabBuilder) candidate).build(panel);
        panel.revalidate();
        panel.repaint();
    }

    interface AdvancedTabBuilder { void build(JPanel panel); }

    static JPanel createAdvancedTab(AdvancedTabBuilder builder) {
        JPanel panel = premiumPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 10, 10, 10));
        builder.build(panel);
        return panel;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WORK AREA 01 — FIELD OVERVIEW AND REGISTRY
    // ═══════════════════════════════════════════════════════════════════════════

    static void buildFieldOverviewTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        page.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));

        JPanel masthead = premiumPanel(new BorderLayout(12, 0));
        JPanel titleStack = premiumPanel(new GridLayout(0, 1, 0, 3));
        titleStack.add(premiumLabel("Farm overview", 25, true, PREMIUM_TEXT));
        titleStack.add(premiumLabel("A single workspace for field conditions, crop performance and farm operations.",
                11, false, PREMIUM_MUTED));
        masthead.add(titleStack, BorderLayout.WEST);
        JPanel quickActions = premiumPanel(new FlowLayout(FlowLayout.RIGHT, 7, 2));
        JButton addField = premiumButton("＋  ADD FIELD", APP_MINT);
        JButton export = premiumButton("EXPORT SUMMARY", new Color(194, 211, 199));
        addField.addActionListener(e -> showAddFieldDialog());
        export.addActionListener(e -> chooseFieldExport());
        quickActions.add(demoDataLabel());
        quickActions.add(addField);
        quickActions.add(export);
        masthead.add(quickActions, BorderLayout.EAST);

        JPanel kpis = premiumPanel(new GridLayout(1, 4, 10, 0));
        kpis.add(premiumMetric("REGISTERED FIELDS", String.valueOf(activeFields().size()),
                "Active field records", PREMIUM_ACCENT));
        kpis.add(premiumMetric("TOTAL CULTIVATED AREA", fmt(totalRegisteredAreaHectares(), 2) + " ha",
                "Across registered fields", APP_MINT));
        kpis.add(premiumMetric("SOIL SAMPLES", String.valueOf(SOIL_SAMPLES.size()),
                "Stored field measurements", PREMIUM_AMBER));
        kpis.add(premiumMetric("SENSOR READINGS", String.valueOf(SENSOR_HISTORY.size()),
                "Local observations", new Color(166, 177, 255)));
        kpis.setPreferredSize(new Dimension(0, 82));
        JPanel top = premiumPanel(new BorderLayout(0, 9));
        top.add(masthead, BorderLayout.NORTH);
        top.add(kpis, BorderLayout.CENTER);
        page.add(top, BorderLayout.NORTH);

        final PerspectiveFarmPanel scene = new PerspectiveFarmPanel();
        activePerspectiveMap = scene;
        overviewPerspectiveMap = scene;
        scene.setPreferredSize(new Dimension(950, 410));
        scene.setMinimumSize(new Dimension(520, 330));
        scene.setAnimated(true);
        JPanel viewportHeader = premiumPanel(new BorderLayout());
        JPanel viewportLabels = premiumPanel(new GridLayout(0, 1, 0, 2));
        viewportLabels.add(premiumLabel("FIELD SPATIAL VIEW", 12, true, PREMIUM_TEXT));
        viewportLabels.add(premiumLabel("Select a plot to inspect its data. Drag to orbit; scroll to zoom.",
                10, false, PREMIUM_MUTED));
        viewportHeader.add(viewportLabels, BorderLayout.WEST);
        JPanel controls = premiumPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        JButton pause = premiumButton("Ⅱ", PREMIUM_MUTED);
        pause.setToolTipText("Pause or resume camera orbit");
        JButton reset = premiumButton("RESET VIEW", PREMIUM_MUTED);
        JSlider zoom = new JSlider(75, 155, 100);
        zoom.setOpaque(false);
        zoom.setPreferredSize(new Dimension(105, 24));
        zoom.addChangeListener(e -> scene.setZoom(zoom.getValue() / 100.0));
        pause.addActionListener(e -> {
            scene.setAnimated(!scene.animated);
            pause.setText(scene.animated ? "Ⅱ" : "▶");
        });
        reset.addActionListener(e -> { scene.resetCamera(); zoom.setValue(100); });
        controls.add(premiumLabel("ZOOM", 9, true, PREMIUM_MUTED));
        controls.add(zoom);
        controls.add(pause);
        controls.add(reset);
        viewportHeader.add(controls, BorderLayout.EAST);
        JPanel viewportContent = premiumPanel(new BorderLayout(0, 7));
        viewportContent.add(viewportHeader, BorderLayout.NORTH);
        viewportContent.add(scene, BorderLayout.CENTER);
        JPanel sceneCard = premiumCard(null);
        sceneCard.add(viewportContent, BorderLayout.CENTER);

        JPanel inspector = premiumCard(null);
        inspector.setPreferredSize(new Dimension(278, 0));
        JPanel inspectorBody = premiumPanel(new BorderLayout(0, 10));
        JPanel inspectorHeading = premiumPanel(new GridLayout(0, 1, 0, 3));
        inspectorHeading.add(premiumLabel("SELECTED FIELD", 10, true, APP_MINT));
        final JLabel fieldName = premiumLabel("—", 20, true, PREMIUM_TEXT);
        inspectorHeading.add(fieldName);
        final JLabel cropName = premiumLabel("Crop profile —", 11, false, PREMIUM_MUTED);
        inspectorHeading.add(cropName);
        inspectorBody.add(inspectorHeading, BorderLayout.NORTH);

        final JComboBox<String> fieldSelector = new JComboBox<String>();
        for (FieldProfile field : FARM_FIELDS) fieldSelector.addItem(field.fieldId + " — " + field.name);
        fieldSelector.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        fieldSelector.setBackground(PREMIUM_SURFACE_LIGHT);
        fieldSelector.setForeground(PREMIUM_TEXT);
        JPanel details = premiumPanel(new GridLayout(0, 1, 0, 8));
        final JLabel areaValue = premiumLabel("AREA   —", 11, false, PREMIUM_TEXT);
        final JLabel stageValue = premiumLabel("GROWTH   —", 11, false, PREMIUM_TEXT);
        final JLabel soilValue = premiumLabel("SOIL   —", 11, false, PREMIUM_TEXT);
        final JLabel moistureValue = premiumLabel("MOISTURE   —", 11, false, PREMIUM_TEXT);
        final JLabel locationValue = premiumLabel("LOCATION   —", 9, false, PREMIUM_MUTED);
        details.add(areaValue); details.add(stageValue); details.add(soilValue);
        details.add(moistureValue); details.add(locationValue);
        JPanel healthBlock = premiumPanel(new BorderLayout(0, 5));
        final JLabel healthValue = premiumLabel("Health screening unavailable", 12, true, PREMIUM_GREEN);
        final JProgressBar healthBar = new JProgressBar(0, 100);
        healthBar.setStringPainted(true); healthBar.setString("—");
        healthBar.setForeground(PREMIUM_GREEN); healthBar.setBackground(new Color(37, 51, 54));
        healthBlock.add(premiumLabel("CROP HEALTH SCREEN", 9, true, PREMIUM_MUTED), BorderLayout.NORTH);
        healthBlock.add(healthBar, BorderLayout.CENTER);
        healthBlock.add(healthValue, BorderLayout.SOUTH);
        JButton inspectSoil = premiumButton("OPEN SOIL LAB", PREMIUM_ACCENT);
        inspectSoil.addActionListener(e -> toast("Choose SOIL LAB from the workspace navigation."));
        JPanel centreDetails = premiumPanel(new BorderLayout(0, 12));
        centreDetails.add(fieldSelector, BorderLayout.NORTH);
        centreDetails.add(details, BorderLayout.CENTER);
        JPanel footerDetails = premiumPanel(new BorderLayout(0, 8));
        footerDetails.add(healthBlock, BorderLayout.NORTH);
        footerDetails.add(inspectSoil, BorderLayout.SOUTH);
        centreDetails.add(footerDetails, BorderLayout.SOUTH);
        inspectorBody.add(centreDetails, BorderLayout.CENTER);
        inspectorBody.add(demoDataLabel(), BorderLayout.SOUTH);
        inspector.add(inspectorBody, BorderLayout.CENTER);

        Runnable updateTelemetry = () -> {
            FieldProfile field = scene.getSelectedField();
            if (field == null) {
                fieldName.setText("No field selected"); cropName.setText("Register a field to begin.");
                areaValue.setText("AREA   —"); stageValue.setText("GROWTH   —");
                soilValue.setText("SOIL   —"); moistureValue.setText("MOISTURE   —");
                locationValue.setText("LOCATION   —"); healthBar.setValue(0);
                healthBar.setString("N/A"); healthValue.setText("No health screen available");
                return;
            }
            fieldName.setText(field.name);
            cropName.setText("CROP  /  " + field.cropProfile().name);
            areaValue.setText("AREA     " + fmt(field.areaHectares, 2) + " ha");
            stageValue.setText("GROWTH   " + CropAnalytics.growthStage(field));
            SoilSample soil = latestSoilSample(field.fieldId);
            soilValue.setText(soil == null ? "SOIL     No sample recorded" :
                    "SOIL     pH " + fmt(soil.pH, 1) + "  ·  N " + fmt(soil.nitrogenMgKg, 0));
            moistureValue.setText(soil == null ? "MOISTURE  No reading" : "MOISTURE  " + fmt(soil.moisturePercent, 0) + "%");
            locationValue.setText("COORDINATES  " + field.centre.toString());
            CropInsight insight = CropAnalytics.analyse(field);
            if (insight == null) {
                healthBar.setValue(0); healthBar.setString("N/A"); healthValue.setText("No health screen available");
            } else {
                int score = (int) clamp(insight.healthScore, 0, 100);
                healthBar.setValue(score); healthBar.setString(score + "%");
                healthValue.setText(insight.condition);
            }
            if (fieldSelector.getSelectedIndex() != scene.selected) fieldSelector.setSelectedIndex(scene.selected);
        };
        scene.selectionChanged = updateTelemetry;
        fieldSelector.addActionListener(e -> {
            int index = fieldSelector.getSelectedIndex();
            if (index >= 0 && index < FARM_FIELDS.size()) {
                scene.selected = index; scene.repaint(); updateTelemetry.run();
            }
        });
        updateTelemetry.run();

        JPanel hero = premiumPanel(new BorderLayout(10, 0));
        hero.add(sceneCard, BorderLayout.CENTER);
        hero.add(inspector, BorderLayout.EAST);
        hero.setPreferredSize(new Dimension(0, 454));
        page.add(hero, BorderLayout.CENTER);

        String[] columns = {"FIELD", "CROP", "AREA (ha)", "GROWTH", "STATUS"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        for (FieldProfile field : FARM_FIELDS) {
            model.addRow(new Object[]{field.name, field.cropProfile().name,
                    fmt(field.areaHectares, 2), CropAnalytics.growthStage(field), field.status});
        }
        JTable table = premiumTable(model);
        table.setRowHeight(22);
        JPanel register = premiumCard(null);
        JPanel registerHeader = premiumPanel(new BorderLayout());
        registerHeader.add(premiumLabel("FIELD REGISTER", 10, true, PREMIUM_TEXT), BorderLayout.WEST);
        registerHeader.add(premiumLabel("LOCAL RECORDS", 9, true, PREMIUM_MUTED), BorderLayout.EAST);
        register.add(registerHeader, BorderLayout.NORTH);
        register.add(premiumScroll(table), BorderLayout.CENTER);
        register.setPreferredSize(new Dimension(0, 128));
        page.add(register, BorderLayout.SOUTH);
        p.add(page, BorderLayout.CENTER);
    }

    static void showAddFieldDialog() {
        JTextField id = new JTextField("FLD-" + String.format("%03d", FARM_FIELDS.size() + 1));
        JTextField name = new JTextField();
        JTextField area = new JTextField("1.0");
        JTextField latitude = new JTextField("25.2048");
        JTextField longitude = new JTextField("55.2708");
        JComboBox<String> crop = new JComboBox<String>(CROP_CATALOG.keySet().toArray(new String[0]));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        form.add(new JLabel("Field ID")); form.add(id);
        form.add(new JLabel("Field name")); form.add(name);
        form.add(new JLabel("Area (hectares)")); form.add(area);
        form.add(new JLabel("Latitude")); form.add(latitude);
        form.add(new JLabel("Longitude")); form.add(longitude);
        form.add(new JLabel("Crop profile")); form.add(crop);
        int result = JOptionPane.showConfirmDialog(mainFrame, form, "Register a farm field", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            AnalyticsResult<FieldProfile> created = addField(id.getText(), name.getText(),
                    Double.parseDouble(area.getText()), Double.parseDouble(latitude.getText()),
                    Double.parseDouble(longitude.getText()), (String) crop.getSelectedItem());
            JOptionPane.showMessageDialog(mainFrame, created.message,
                    created.successful ? "Field registered" : "Validation", JOptionPane.INFORMATION_MESSAGE);
            if (created.successful) switchPanel("Field Intelligence");
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(mainFrame, exception.getMessage(), "Invalid field", JOptionPane.WARNING_MESSAGE);
        }
    }

    static void chooseFieldExport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("farmsat_field_summary.csv"));
        if (chooser.showSaveDialog(mainFrame) == JFileChooser.APPROVE_OPTION) {
            try { exportFieldSummaryCsv(chooser.getSelectedFile()); toast("Field summary exported."); }
            catch (IOException exception) {
                JOptionPane.showMessageDialog(mainFrame, exception.getMessage(), "Export failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WORK AREA 02 — LIGHTWEIGHT PERSPECTIVE FARM MAP
    // ═══════════════════════════════════════════════════════════════════════════

    // ╔══════════════════════════════════════════════════════════════════════════╗
    // ║  INTERACTIVE 3D FARM SCENE — JAVA2D SOFTWARE RENDERER                  ║
    // ║  A lightweight perspective scene: orbit camera, terrain mesh, raised   ║
    // ║  field plots, crop rows, plant geometry, irrigation and sensor beacons. ║
    // ║  This is a schematic visualisation, not a surveyed GIS / photogrammetry ║
    // ║  model. No external 3D engine or native library is used.                ║
    // ╚══════════════════════════════════════════════════════════════════════════╝
    static class PerspectiveFarmPanel extends JPanel {
        private static final double CAMERA_DISTANCE = 28.0;
        private static final double DEFAULT_YAW = -0.48;
        private static final double DEFAULT_PITCH = 0.67;
        private static final Color SKY_TOP = new Color(11, 25, 39);
        private static final Color SKY_BOTTOM = new Color(22, 48, 57);

        double yaw = DEFAULT_YAW;
        double pitch = DEFAULT_PITCH;
        double zoom = 1.0;
        int selected = 0;
        double plantPhase = 0.0;
        int lastDragX;
        int lastDragY;
        boolean dragged;
        boolean animated;
        Runnable selectionChanged;
        final javax.swing.Timer animation;

        static class ScreenPoint {
            final int x;
            final int y;
            ScreenPoint(double x, double y) { this.x = (int) Math.round(x); this.y = (int) Math.round(y); }
        }

        PerspectiveFarmPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(1040, 430));
            setMinimumSize(new Dimension(520, 320));
            setToolTipText("Drag to orbit the 3D farm. Scroll to zoom. Click a field to inspect it.");

            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent event) {
                    lastDragX = event.getX();
                    lastDragY = event.getY();
                    dragged = false;
                }
                @Override public void mouseReleased(MouseEvent event) {
                    // mouseClicked is fired after mouseReleased; keep the drag flag until then.
                }
                @Override public void mouseClicked(MouseEvent event) {
                    if (!dragged) selectFieldAt(event.getPoint());
                    dragged = false;
                }
            });
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override public void mouseDragged(MouseEvent event) {
                    int dx = event.getX() - lastDragX;
                    int dy = event.getY() - lastDragY;
                    if (Math.abs(dx) + Math.abs(dy) > 2) dragged = true;
                    yaw += dx * 0.008;
                    pitch = clamp(pitch - dy * 0.006, 0.30, 1.05);
                    lastDragX = event.getX();
                    lastDragY = event.getY();
                    repaint();
                }
            });
            addMouseWheelListener(event -> {
                setZoom(zoom * (event.getPreciseWheelRotation() > 0 ? 0.92 : 1.087));
            });

            // 18 FPS is deliberately modest: smooth enough for orbiting while
            // keeping the Java2D renderer comfortable on integrated laptop GPUs.
            animation = new javax.swing.Timer(55, event -> {
                if (animated) {
                    yaw += 0.0017;
                    plantPhase += 0.045;
                    repaint();
                }
            });
            animation.setCoalesce(true);
        }

        void setAnimated(boolean value) {
            animated = value;
            if (animated && isShowing()) animation.start();
            else animation.stop();
        }

        void setZoom(double value) {
            zoom = clamp(value, 0.70, 1.55);
            repaint();
        }

        void resetCamera() {
            yaw = DEFAULT_YAW;
            pitch = DEFAULT_PITCH;
            zoom = 1.0;
            repaint();
        }

        FieldProfile getSelectedField() {
            if (FARM_FIELDS.isEmpty()) return null;
            selected = Math.floorMod(selected, FARM_FIELDS.size());
            return FARM_FIELDS.get(selected);
        }

        @Override public void addNotify() {
            super.addNotify();
            if (animated && !animation.isRunning()) animation.start();
        }

        @Override public void removeNotify() {
            animation.stop();
            super.removeNotify();
        }

        private double[] fieldOrigin(int index, int columns) {
            int rows = Math.max(1, (FARM_FIELDS.size() + columns - 1) / columns);
            int col = index % columns;
            int row = index / columns;
            double x = (col - (columns - 1) / 2.0) * 5.9;
            double z = (row - (rows - 1) / 2.0) * 4.8;
            return new double[]{x, z};
        }

        private ScreenPoint project(double x, double y, double z) {
            double cosYaw = Math.cos(yaw);
            double sinYaw = Math.sin(yaw);
            double rotatedX = x * cosYaw - z * sinYaw;
            double rotatedZ = x * sinYaw + z * cosYaw;
            double cosPitch = Math.cos(pitch);
            double sinPitch = Math.sin(pitch);
            double vertical = y * cosPitch - rotatedZ * sinPitch;
            double depth = rotatedZ * cosPitch + y * sinPitch;
            double unit = Math.min(getWidth() / 28.0, getHeight() / 14.0) * zoom;
            double perspective = CAMERA_DISTANCE / (CAMERA_DISTANCE + depth);
            double sx = getWidth() * 0.5 + rotatedX * unit * perspective;
            double sy = getHeight() * 0.67 - vertical * unit * perspective;
            return new ScreenPoint(sx, sy);
        }

        private Polygon polygon(double[][] vertices) {
            Polygon polygon = new Polygon();
            for (double[] vertex : vertices) {
                ScreenPoint point = project(vertex[0], vertex[1], vertex[2]);
                polygon.addPoint(point.x, point.y);
            }
            return polygon;
        }

        private void fillQuad(Graphics2D g, double[][] vertices, Color colour) {
            g.setColor(colour);
            g.fillPolygon(polygon(vertices));
        }

        private void drawLine3D(Graphics2D g, double x1, double y1, double z1,
                                double x2, double y2, double z2) {
            ScreenPoint a = project(x1, y1, z1);
            ScreenPoint b = project(x2, y2, z2);
            g.drawLine(a.x, a.y, b.x, b.y);
        }

        private double terrainHeight(double x, double z) {
            return 0.035 * Math.sin(x * 0.55) * Math.cos(z * 0.43)
                    + 0.018 * Math.sin((x + z) * 0.8);
        }

        private void drawAtmosphere(Graphics2D g) {
            g.setPaint(new GradientPaint(0, 0, SKY_TOP, 0, getHeight(), SKY_BOTTOM));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
            int sunX = (int) (getWidth() * .83);
            int sunY = (int) (getHeight() * .19);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(sunX, sunY),
                    Math.max(36, getHeight() * .20f),
                    new float[]{0f, .30f, 1f},
                    new Color[]{new Color(255, 226, 164, 110),
                            new Color(255, 205, 130, 28), new Color(255, 205, 130, 0)}));
            g.fillOval(sunX - 100, sunY - 100, 200, 200);
            g.setPaint(new GradientPaint(sunX - 22, sunY - 22, new Color(255, 242, 205),
                    sunX + 22, sunY + 22, new Color(226, 166, 105)));
            g.fillOval(sunX - 17, sunY - 17, 34, 34);
            g.setColor(new Color(224, 242, 235, 30));
            for (int i = 0; i < 4; i++) {
                int x = (int) (getWidth() * (.13 + i * .19));
                int y = (int) (getHeight() * (.17 + (i % 2) * .07));
                g.fillOval(x, y, 65, 13);
                g.fillOval(x + 18, y - 7, 37, 22);
            }

            // Layered distant ridgelines establish a stronger visual horizon.
            Path2D farRidge = new Path2D.Double();
            farRidge.moveTo(0, getHeight() * .56);
            farRidge.curveTo(getWidth() * .12, getHeight() * .39,
                    getWidth() * .19, getHeight() * .54, getWidth() * .31, getHeight() * .47);
            farRidge.curveTo(getWidth() * .45, getHeight() * .35,
                    getWidth() * .53, getHeight() * .56, getWidth() * .68, getHeight() * .45);
            farRidge.curveTo(getWidth() * .82, getHeight() * .34,
                    getWidth() * .91, getHeight() * .51, getWidth(), getHeight() * .43);
            farRidge.lineTo(getWidth(), getHeight()); farRidge.lineTo(0, getHeight()); farRidge.closePath();
            g.setPaint(new GradientPaint(0, getHeight() * .40f, new Color(53, 88, 78, 90),
                    0, getHeight() * .70f, new Color(31, 57, 48, 0)));
            g.fill(farRidge);
            Path2D nearRidge = new Path2D.Double();
            nearRidge.moveTo(0, getHeight() * .66);
            nearRidge.curveTo(getWidth() * .18, getHeight() * .54,
                    getWidth() * .26, getHeight() * .67, getWidth() * .43, getHeight() * .59);
            nearRidge.curveTo(getWidth() * .61, getHeight() * .50,
                    getWidth() * .74, getHeight() * .69, getWidth(), getHeight() * .57);
            nearRidge.lineTo(getWidth(), getHeight()); nearRidge.lineTo(0, getHeight()); nearRidge.closePath();
            g.setColor(new Color(26, 49, 43, 85));
            g.fill(nearRidge);
        }

        private void drawInfrastructure(Graphics2D g) {
            // Rear greenhouse frame.
            double gx = -9.0, gz = -6.6, gw = 2.8, gd = 1.5, gy = .10;
            fillQuad(g, new double[][]{{gx, gy, gz}, {gx + gw, gy, gz},
                    {gx + gw, gy, gz + gd}, {gx, gy, gz + gd}}, new Color(98, 153, 145, 48));
            g.setStroke(new BasicStroke(1.2f));
            g.setColor(new Color(181, 219, 202, 155));
            for (int i = 0; i <= 4; i++) {
                double x = gx + gw * i / 4.0;
                drawLine3D(g, x, gy, gz, x, gy + .9, gz + gd * .5);
                drawLine3D(g, x, gy + .9, gz + gd * .5, x, gy, gz + gd);
            }
            drawLine3D(g, gx, gy, gz, gx + gw, gy, gz);
            drawLine3D(g, gx, gy, gz + gd, gx + gw, gy, gz + gd);
            drawLine3D(g, gx, gy + .9, gz + gd * .5, gx + gw, gy + .9, gz + gd * .5);

            // A storage silo creates a clear three-dimensional farm landmark.
            double sx = 8.7, sz = -6.8, radius = .62, sh = 2.45;
            ScreenPoint baseL = project(sx - radius, .08, sz);
            ScreenPoint baseR = project(sx + radius, .08, sz);
            ScreenPoint topL = project(sx - radius, sh, sz);
            ScreenPoint topR = project(sx + radius, sh, sz);
            Polygon silo = new Polygon(new int[]{baseL.x, baseR.x, topR.x, topL.x},
                    new int[]{baseL.y, baseR.y, topR.y, topL.y}, 4);
            g.setPaint(new GradientPaint(topL.x, topL.y, new Color(179, 193, 178),
                    topR.x, baseR.y, new Color(83, 105, 91)));
            g.fillPolygon(silo);
            g.setColor(new Color(218, 226, 212, 180)); g.drawPolygon(silo);
            Polygon roof = polygon(new double[][]{{sx - radius - .10, sh, sz},
                    {sx + radius + .10, sh, sz}, {sx, sh + .65, sz}});
            g.setColor(new Color(114, 139, 123)); g.fillPolygon(roof); g.drawPolygon(roof);

            // A line of windbreak trees at the rear boundary.
            for (int i = 0; i < 7; i++) {
                double tx = -10.2 + i * 3.35;
                double tz = -8.0 + (i % 2) * .35;
                ScreenPoint base = project(tx, .08, tz);
                ScreenPoint crown = project(tx, 1.25 + (i % 3) * .14, tz);
                g.setStroke(new BasicStroke(2.0f));
                g.setColor(new Color(93, 74, 53));
                g.drawLine(base.x, base.y, crown.x, crown.y);
                g.setColor(new Color(46, 103 + (i % 3) * 9, 70, 215));
                g.fillOval(crown.x - 11, crown.y - 12, 22, 23);
                g.setColor(new Color(137, 180, 120, 130));
                g.drawOval(crown.x - 11, crown.y - 12, 22, 23);
            }
        }

        private void drawTerrain(Graphics2D g) {
            fillQuad(g, new double[][]{{-12, 0, -9}, {12, 0, -9},
                    {12, 0, 9}, {-12, 0, 9}}, new Color(33, 66, 56));

            // A faceted height mesh gives the base plane a real surface profile.
            for (int z = -9; z < 9; z++) {
                for (int x = -12; x < 12; x++) {
                    double h1 = terrainHeight(x, z);
                    double h2 = terrainHeight(x + 1, z);
                    double h3 = terrainHeight(x + 1, z + 1);
                    double h4 = terrainHeight(x, z + 1);
                    double variation = (Math.sin(x * .37) + Math.cos(z * .41)) * .5;
                    int green = (int) clamp(61 + variation * 8, 48, 75);
                    Color tile = ((x + z) & 1) == 0
                            ? new Color(30, green, 49) : new Color(32, green + 3, 50);
                    fillQuad(g, new double[][]{{x, h1, z}, {x + 1, h2, z},
                            {x + 1, h3, z + 1}, {x, h4, z + 1}}, tile);
                }
            }

            // Low-opacity survey grid establishes scale without implying GIS accuracy.
            g.setStroke(new BasicStroke(0.65f));
            g.setColor(new Color(180, 220, 197, 36));
            for (int x = -12; x <= 12; x++) drawLine3D(g, x, .055, -9, x, .055, 9);
            for (int z = -9; z <= 9; z++) drawLine3D(g, -12, .055, z, 12, .055, z);

            // Primary irrigation channel with side branches to the field blocks.
            g.setStroke(new BasicStroke(8.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(17, 79, 105, 210));
            drawLine3D(g, -11.5, .09, 6.8, 11.5, .09, 6.8);
            g.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(72, 178, 205, 220));
            drawLine3D(g, -11.5, .11, 6.8, 11.5, .11, 6.8);
            g.setStroke(new BasicStroke(2.0f));
            g.setColor(new Color(110, 198, 215, 155));
            for (int i = 0; i < 5; i++) {
                double x = -9.2 + i * 4.6;
                drawLine3D(g, x, .10, 6.8, x, .10, 2.6);
            }
            for (int i = 0; i < 12; i++) {
                double x = -11.0 + ((plantPhase * 1.35 + i * 1.85) % 22.0);
                ScreenPoint drop = project(x, .14, 6.8);
                g.setColor(new Color(184, 235, 244, 155));
                g.fillOval(drop.x - 2, drop.y - 2, 4, 4);
            }
            // Farm access road.
            g.setStroke(new BasicStroke(7.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(103, 93, 75, 165));
            drawLine3D(g, -11.5, .08, -7.4, 11.5, .08, -7.4);
            g.setStroke(new BasicStroke(1.0f));
            g.setColor(new Color(205, 191, 158, 90));
            drawLine3D(g, -11.5, .09, -7.4, 11.5, .09, -7.4);
        }

        private double depthOrder(double x, double z) {
            return x * Math.sin(yaw) + z * Math.cos(yaw);
        }

        private void drawPlant(Graphics2D g, double x, double z, double height,
                               int plantIndex, boolean highlighted, String cropName) {
            double sway = Math.sin(plantPhase + plantIndex * .73) * .045;
            double baseY = .43;
            double crownY = baseY + height + sway;
            ScreenPoint base = project(x, baseY, z);
            ScreenPoint crown = project(x, crownY, z);
            String crop = cropName == null ? "" : cropName.toLowerCase(Locale.ROOT);

            // Wheat / grain: slender stems and a warm seed head.
            if (crop.contains("wheat") || crop.contains("grain")) {
                g.setStroke(new BasicStroke(1.25f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(new Color(112, 151, 84));
                g.drawLine(base.x, base.y, crown.x, crown.y);
                for (int leaf = 0; leaf < 3; leaf++) {
                    double t = .35 + leaf * .15;
                    ScreenPoint anchor = project(x, baseY + height * t, z);
                    ScreenPoint tip = project(x + (leaf % 2 == 0 ? .20 : -.18), baseY + height * (t + .12), z - .06);
                    g.setStroke(new BasicStroke(1.5f));
                    g.drawLine(anchor.x, anchor.y, tip.x, tip.y);
                }
                g.setColor(new Color(220, 185, 104));
                g.setStroke(new BasicStroke(1.5f));
                g.drawLine(crown.x, crown.y, crown.x - 3, crown.y - 8);
                g.drawLine(crown.x, crown.y, crown.x + 3, crown.y - 9);
                g.fillOval(crown.x - 3, crown.y - 8, 5, 7);
                return;
            }

            // Maize: taller stalk, broad opposing leaves and a small ear.
            if (crop.contains("maize") || crop.contains("corn")) {
                g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(new Color(93, 154, 82));
                g.drawLine(base.x, base.y, crown.x, crown.y);
                for (int leaf = 0; leaf < 4; leaf++) {
                    double t = .30 + leaf * .14;
                    ScreenPoint anchor = project(x, baseY + height * t, z);
                    ScreenPoint left = project(x - .30, baseY + height * (t + .12), z + .03);
                    ScreenPoint right = project(x + .29, baseY + height * (t + .10), z - .03);
                    g.setColor(leaf % 2 == 0 ? new Color(64, 139, 76) : new Color(87, 158, 82));
                    g.drawLine(anchor.x, anchor.y, left.x, left.y);
                    g.drawLine(anchor.x, anchor.y, right.x, right.y);
                }
                ScreenPoint ear = project(x + .08, baseY + height * .55, z - .10);
                g.setColor(new Color(224, 194, 106));
                g.fillRoundRect(ear.x - 2, ear.y - 4, 4, 9, 3, 3);
                return;
            }

            // Tomato / fruiting vegetables: branching canopy and visible fruit.
            if (crop.contains("tomato") || crop.contains("fruit") || crop.contains("vegetable")) {
                g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(new Color(87, 145, 80));
                g.drawLine(base.x, base.y, crown.x, crown.y);
                for (int branch = 0; branch < 3; branch++) {
                    double t = .48 + branch * .13;
                    ScreenPoint a = project(x, baseY + height * t, z);
                    ScreenPoint l = project(x - .23, baseY + height * (t + .14), z + .04);
                    ScreenPoint r = project(x + .23, baseY + height * (t + .13), z - .04);
                    g.setColor(new Color(74, 152, 83));
                    g.drawLine(a.x, a.y, l.x, l.y);
                    g.drawLine(a.x, a.y, r.x, r.y);
                    g.setColor(new Color(102, 174, 91));
                    g.fillOval(l.x - 3, l.y - 3, 7, 5);
                    g.fillOval(r.x - 3, r.y - 3, 7, 5);
                }
                ScreenPoint fruitA = project(x - .12, baseY + height * .52, z - .04);
                ScreenPoint fruitB = project(x + .13, baseY + height * .62, z + .03);
                g.setColor(crop.contains("tomato") ? new Color(213, 102, 79) : new Color(219, 173, 92));
                g.fillOval(fruitA.x - 3, fruitA.y - 3, 7, 7);
                g.fillOval(fruitB.x - 3, fruitB.y - 3, 7, 7);
                return;
            }

            // Orchard / mango: short trunk and layered rounded canopy.
            if (crop.contains("mango") || crop.contains("orchard") || crop.contains("tree")) {
                ScreenPoint trunkTop = project(x, baseY + height * .62, z);
                g.setStroke(new BasicStroke(2.2f));
                g.setColor(new Color(126, 91, 59));
                g.drawLine(base.x, base.y, trunkTop.x, trunkTop.y);
                int canopyW = Math.max(8, (int) (10 * zoom));
                int canopyH = Math.max(7, (int) (9 * zoom));
                g.setColor(new Color(37, 104, 62));
                g.fillOval(trunkTop.x - canopyW, trunkTop.y - canopyH, canopyW * 2, canopyH * 2);
                g.setColor(new Color(76, 150, 83));
                g.fillOval(trunkTop.x - canopyW / 2, trunkTop.y - canopyH - 4, canopyW, canopyH + 5);
                g.setColor(new Color(170, 202, 125, 170));
                g.drawArc(trunkTop.x - canopyW, trunkTop.y - canopyH, canopyW * 2, canopyH * 2, 25, 105);
                return;
            }

            // General crop fallback: layered low-poly leaves.
            int leafGreen = highlighted ? 118 : 94;
            g.setStroke(new BasicStroke(1.45f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(87, 157, 94));
            g.drawLine(base.x, base.y, crown.x, crown.y);
            Polygon leftLeaf = polygon(new double[][]{
                    {x, baseY + height * .54, z}, {x - .20, baseY + height * .78, z + .07},
                    {x + .03, baseY + height * .75, z + .015}});
            Polygon rightLeaf = polygon(new double[][]{
                    {x, baseY + height * .66, z}, {x + .21, baseY + height * .86, z - .06},
                    {x - .025, baseY + height * .82, z - .015}});
            Polygon rearLeaf = polygon(new double[][]{
                    {x, baseY + height * .52, z}, {x + .02, baseY + height * .88, z + .22},
                    {x - .10, baseY + height * .76, z + .015}});
            Polygon frontLeaf = polygon(new double[][]{
                    {x, baseY + height * .48, z}, {x - .06, baseY + height * .80, z - .22},
                    {x + .11, baseY + height * .73, z - .02}});
            g.setColor(new Color(39, leafGreen + 22, 66)); g.fillPolygon(rearLeaf);
            g.setColor(new Color(52, leafGreen + 30, 82)); g.fillPolygon(leftLeaf);
            g.setColor(new Color(75, leafGreen + 43, 91)); g.fillPolygon(rightLeaf);
            g.setColor(new Color(99, leafGreen + 48, 104)); g.fillPolygon(frontLeaf);
            g.setColor(new Color(178, 213, 132, 150));
            g.drawLine(crown.x, crown.y, crown.x + 2, crown.y - 2);
        }

        private void drawFieldPlot(Graphics2D g, int fieldIndex, int columns) {
            FieldProfile field = FARM_FIELDS.get(fieldIndex);
            double[] origin = fieldOrigin(fieldIndex, columns);
            double x = origin[0];
            double z = origin[1];
            double w = 4.55;
            double d = 3.05;
            double top = .34;
            double x2 = x + w;
            double z2 = z + d;
            boolean isSelected = fieldIndex == selected;

            // Soft cast shadow beneath the raised field block.
            fillQuad(g, new double[][]{{x - .10, .035, z - .10}, {x2 + .14, .035, z - .10},
                            {x2 + .14, .035, z2 + .14}, {x - .10, .035, z2 + .14}},
                    new Color(0, 0, 0, isSelected ? 90 : 55));

            // Dark front and right faces create visible slab thickness.
            fillQuad(g, new double[][]{{x, .05, z2}, {x2, .05, z2},
                    {x2, top, z2}, {x, top, z2}}, new Color(66, 72, 48));
            fillQuad(g, new double[][]{{x2, .05, z}, {x2, .05, z2},
                    {x2, top, z2}, {x2, top, z}}, new Color(48, 62, 44));

            Polygon topFace = polygon(new double[][]{{x, top, z}, {x2, top, z},
                    {x2, top, z2}, {x, top, z2}});
            g.setPaint(new GradientPaint(topFace.getBounds().x, topFace.getBounds().y,
                    isSelected ? new Color(91, 149, 87) : new Color(65, 119, 70),
                    topFace.getBounds().x + Math.max(1, topFace.getBounds().width),
                    topFace.getBounds().y + Math.max(1, topFace.getBounds().height),
                    isSelected ? new Color(40, 101, 65) : new Color(34, 82, 58)));
            g.fillPolygon(topFace);

            // Irrigation furrows are drawn across the top plane in perspective.
            g.setStroke(new BasicStroke(1.0f));
            g.setColor(new Color(196, 210, 143, 95));
            for (int row = 0; row < 5; row++) {
                double rowZ = z + .40 + row * .54;
                drawLine3D(g, x + .28, top + .012, rowZ,
                        x2 - .28, top + .012, rowZ);
            }

            // Procedural crop rows: low-poly stems and leaves, not flat symbols.
            int plantCounter = fieldIndex * 1000;
            double maturity = Math.min(1.0, field.daysAfterPlanting(System.currentTimeMillis()) /
                    (double) Math.max(1, field.cropProfile().maturityDays));
            double plantHeight = .48 + maturity * .48;
            for (int row = 0; row < 5; row++) {
                double rowZ = z + .40 + row * .54;
                for (int plant = 0; plant < 7; plant++) {
                    double plantX = x + .43 + plant * .61;
                    drawPlant(g, plantX, rowZ, plantHeight, plantCounter++, isSelected,
                            field.cropProfile().name);
                }
            }

            // Selected plot outline is deliberately bright and easy to identify.
            g.setStroke(new BasicStroke(isSelected ? 2.8f : 1.0f));
            g.setColor(isSelected ? new Color(124, 214, 255) : new Color(190, 222, 176, 115));
            g.drawPolygon(topFace);

            // Small camera-facing field tag, floating above the modelled plot.
            ScreenPoint labelPoint = project(x + w / 2, 1.82, z + d / 2);
            String label = field.name;
            String crop = field.cropProfile().name.toUpperCase(Locale.US);
            Font titleFont = new Font("Segoe UI", Font.BOLD, isSelected ? 12 : 10);
            g.setFont(titleFont);
            FontMetrics metrics = g.getFontMetrics();
            int labelWidth = Math.max(metrics.stringWidth(label),
                    g.getFontMetrics(new Font("Segoe UI", Font.PLAIN, 9)).stringWidth(crop)) + 18;
            int labelHeight = isSelected ? 37 : 31;
            int lx = labelPoint.x - labelWidth / 2;
            int ly = labelPoint.y - labelHeight / 2;
            g.setColor(new Color(7, 16, 24, isSelected ? 225 : 190));
            g.fillRoundRect(lx, ly, labelWidth, labelHeight, 10, 10);
            g.setColor(isSelected ? PREMIUM_ACCENT : new Color(206, 222, 216, 180));
            g.drawRoundRect(lx, ly, labelWidth, labelHeight, 10, 10);
            g.setColor(Color.WHITE);
            g.drawString(label, lx + 9, ly + 14);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            g.setColor(new Color(178, 204, 194));
            g.drawString(crop, lx + 9, ly + 27);

            if (isSelected) drawSensorBeacon(g, x2 - .32, z + d * .52, top);
        }

        private void drawSensorBeacon(Graphics2D g, double x, double z, double groundY) {
            ScreenPoint base = project(x, groundY, z);
            ScreenPoint top = project(x, groundY + 1.55, z);
            g.setStroke(new BasicStroke(2.0f));
            g.setColor(new Color(199, 224, 232, 210));
            g.drawLine(base.x, base.y, top.x, top.y);
            g.setColor(new Color(71, 187, 255, 55));
            g.fillOval(top.x - 13, top.y - 13, 26, 26);
            g.setColor(new Color(115, 216, 255));
            g.fillOval(top.x - 4, top.y - 4, 8, 8);
            g.setColor(new Color(178, 226, 244, 205));
            g.setFont(new Font("Segoe UI", Font.BOLD, 8));
            g.drawString("SENSOR", top.x + 8, top.y - 6);
        }

        private void drawWindMarker(Graphics2D g, double x, double z) {
            ScreenPoint base = project(x, .04, z);
            ScreenPoint hub = project(x, 2.4, z);
            g.setStroke(new BasicStroke(1.8f));
            g.setColor(new Color(194, 211, 211, 170));
            g.drawLine(base.x, base.y, hub.x, hub.y);
            g.setStroke(new BasicStroke(1.35f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(hub.x, hub.y, hub.x - 10, hub.y - 12);
            g.drawLine(hub.x, hub.y, hub.x + 12, hub.y - 4);
            g.drawLine(hub.x, hub.y, hub.x + 2, hub.y + 13);
            g.setColor(new Color(220, 238, 236));
            g.fillOval(hub.x - 2, hub.y - 2, 4, 4);
        }

        private void selectFieldAt(Point point) {
            if (FARM_FIELDS.isEmpty()) return;
            int columns = Math.min(3, Math.max(1, FARM_FIELDS.size()));
            double best = Double.MAX_VALUE;
            int bestIndex = -1;
            for (int i = 0; i < FARM_FIELDS.size(); i++) {
                double[] origin = fieldOrigin(i, columns);
                ScreenPoint centre = project(origin[0] + 2.275, .9, origin[1] + 1.525);
                double dx = centre.x - point.x;
                double dy = centre.y - point.y;
                double distance = dx * dx + dy * dy;
                if (distance < best) { best = distance; bestIndex = i; }
            }
            if (bestIndex >= 0 && best < 190 * 190) {
                selected = bestIndex;
                if (selectionChanged != null) selectionChanged.run();
                repaint();
            }
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.clip(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 22, 22));
            drawAtmosphere(g);
            drawTerrain(g);
            drawInfrastructure(g);

            // Paint distant field blocks first (painter's algorithm), then nearer plots.
            ArrayList<Integer> order = new ArrayList<Integer>();
            for (int i = 0; i < FARM_FIELDS.size(); i++) order.add(i);
            final int columns = Math.min(3, Math.max(1, FARM_FIELDS.size()));
            Collections.sort(order, (a, b) -> {
                double[] pa = fieldOrigin(a, columns);
                double[] pb = fieldOrigin(b, columns);
                return Double.compare(depthOrder(pb[0], pb[1]), depthOrder(pa[0], pa[1]));
            });
            for (Integer index : order) drawFieldPlot(g, index, columns);

            drawWindMarker(g, -9.3, -5.6);
            drawWindMarker(g, 9.5, -5.3);

            // Glass-like overlay labels keep the rendering readable and premium.
            g.setColor(new Color(5, 13, 22, 190));
            g.fillRoundRect(13, 12, Math.min(250, getWidth() - 26), 42, 12, 12);
            g.setColor(new Color(133, 210, 255));
            g.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g.drawString("FARMSAT  /  3D FIELD VIEW", 25, 29);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            g.setColor(new Color(190, 211, 220));
            g.drawString("PERSPECTIVE TERRAIN  •  INTERACTIVE CAMERA", 25, 43);

            // Compact north compass gives the schematic scene a navigable map feel.
            int compassX = getWidth() - 51;
            int compassY = 49;
            g.setColor(new Color(5, 13, 22, 170));
            g.fillOval(compassX - 22, compassY - 22, 44, 44);
            g.setColor(new Color(190, 216, 202, 120));
            g.drawOval(compassX - 22, compassY - 22, 44, 44);
            g.setFont(new Font("Segoe UI", Font.BOLD, 8));
            g.setColor(new Color(222, 240, 226));
            g.drawString("N", compassX - 3, compassY - 12);
            g.setColor(new Color(137, 219, 174));
            g.fillPolygon(new int[]{compassX, compassX - 5, compassX + 5},
                    new int[]{compassY - 7, compassY + 8, compassY + 8}, 3);
            g.setColor(new Color(212, 225, 214, 210));
            g.drawLine(compassX, compassY + 8, compassX, compassY + 13);

            String footer = FARM_FIELDS.isEmpty()
                    ? "No registered fields — add a field to populate this 3D scene."
                    : "SCHEMATIC 3D MODEL  •  " + FARM_FIELDS.size() + " FIELD BLOCK(S)  •  "
                    + (getSelectedField() == null ? "" : getSelectedField().name.toUpperCase(Locale.US));
            FontMetrics fm = g.getFontMetrics(new Font("Segoe UI", Font.PLAIN, 9));
            int footerW = Math.min(getWidth() - 26, fm.stringWidth(footer) + 22);
            g.setColor(new Color(5, 13, 22, 190));
            g.fillRoundRect(13, getHeight() - 31, footerW, 20, 9, 9);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            g.setColor(new Color(198, 216, 218));
            g.drawString(footer, 22, getHeight() - 18);
            g.dispose();
        }
    }

    static void buildFarmMapTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Interactive 3D farm environment",
                "Orbit around raised crop plots, inspect field blocks and view the schematic irrigation layout.");
        PerspectiveFarmPanel map = new PerspectiveFarmPanel();
        activePerspectiveMap = map;
        fullFarmPerspectiveMap = map;
        map.setPreferredSize(new Dimension(1180, 570));
        map.setMinimumSize(new Dimension(600, 390));
        map.setAnimated(true);

        JPanel controls = premiumPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton rotate = premiumButton("Ⅱ PAUSE ORBIT", PREMIUM_ACCENT);
        JButton reset = premiumButton("↺ RESET CAMERA", PREMIUM_MUTED);
        JSlider zoom = new JSlider(70, 155, 100);
        zoom.setOpaque(false);
        zoom.setPreferredSize(new Dimension(180, 28));
        zoom.addChangeListener(e -> map.setZoom(zoom.getValue() / 100.0));
        rotate.addActionListener(e -> {
            map.setAnimated(!map.animated);
            rotate.setText(map.animated ? "Ⅱ PAUSE ORBIT" : "▶ AUTO ORBIT");
        });
        reset.addActionListener(e -> { map.resetCamera(); zoom.setValue(100); });
        controls.add(rotate);
        controls.add(reset);
        controls.add(premiumLabel("ZOOM", 11, true, PREMIUM_MUTED));
        controls.add(zoom);
        controls.add(premiumLabel("DRAG TO ORBIT  •  SCROLL TO ZOOM  •  CLICK A PLOT", 10, false, PREMIUM_MUTED));
        JPanel card = premiumCard("3D TERRAIN AND CROP GEOMETRY");
        card.add(map, BorderLayout.CENTER);
        page.add(controls, BorderLayout.NORTH);
        page.add(card, BorderLayout.CENTER);
        page.add(premiumLabel("Schematic visualisation — not a surveyed boundary, live satellite scene or GIS-accurate map.",
                10, false, PREMIUM_AMBER), BorderLayout.SOUTH);
        p.add(page, BorderLayout.CENTER);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WORK AREA 03 — SOIL LAB AND SAMPLE INTERPRETATION
    // ═══════════════════════════════════════════════════════════════════════════

    static void buildSoilLabTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Soil Lab", "Review stored soil samples, crop reference bands and screening guidance.");
        String[] columns = {"Sample", "Field", "Date", "pH", "N mg/kg", "P mg/kg", "K mg/kg", "Moisture %", "Source"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (SoilSample sample : SOIL_SAMPLES) {
            FieldProfile field = findField(sample.fieldId);
            model.addRow(new Object[]{sample.sampleId, field == null ? sample.fieldId : field.name,
                    SDF_DATE.format(new Date(sample.sampledAt)), fmt(sample.pH, 2),
                    fmt(sample.nitrogenMgKg, 1), fmt(sample.phosphorusMgKg, 1),
                    fmt(sample.potassiumMgKg, 1), fmt(sample.moisturePercent, 1), sample.source});
        }
        JTable table = premiumTable(model);
        JPanel records = premiumCard("SOIL SAMPLE REGISTER"); records.add(premiumScroll(table), BorderLayout.CENTER);
        JPanel analysis = premiumCard("FIELD SCREENING");
        JTextArea output = new JTextArea(); output.setEditable(false); output.setLineWrap(true); output.setWrapStyleWord(true);
        output.setBackground(PREMIUM_SURFACE); output.setForeground(PREMIUM_TEXT); output.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JComboBox<String> fieldBox = new JComboBox<String>();
        for (FieldProfile field : FARM_FIELDS) fieldBox.addItem(field.fieldId + " — " + field.name);
        Runnable analyse = () -> {
            output.setText(""); String selected = (String) fieldBox.getSelectedItem(); if (selected == null) return;
            String id = selected.substring(0, selected.indexOf(" — "));
            FieldProfile field = findField(id); SoilSample sample = latestSoilSample(id);
            AnalyticsResult<ArrayList<String>> result = SoilHealthService.analyse(field, sample);
            if (!result.successful) output.setText(result.message);
            else {
                output.append("SUITABILITY INDEX: " + fmt(SoilHealthService.overallSuitability(field, sample), 0) + "%\n\n");
                for (String finding : result.value) output.append("• " + finding + "\n\n");
                for (String warning : result.warnings) output.append("NOTE: " + warning + "\n");
            }
        };
        JButton run = premiumButton("ANALYSE SELECTED FIELD", PREMIUM_GREEN); run.addActionListener(e -> analyse.run());
        JPanel top = premiumPanel(new BorderLayout(0, 8)); top.add(fieldBox, BorderLayout.CENTER); top.add(run, BorderLayout.EAST);
        analysis.add(top, BorderLayout.NORTH); analysis.add(premiumScroll(output), BorderLayout.CENTER);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, records, analysis);
        split.setResizeWeight(.62); split.setBorder(BorderFactory.createEmptyBorder()); split.setOpaque(false);
        JButton add = premiumButton("＋ ADD SOIL SAMPLE", PREMIUM_ACCENT); add.addActionListener(e -> showAddSoilDialog());
        JPanel footer = premiumPanel(new FlowLayout(FlowLayout.RIGHT)); footer.add(demoDataLabel()); footer.add(add);
        page.add(split, BorderLayout.CENTER); page.add(footer, BorderLayout.SOUTH); p.add(page, BorderLayout.CENTER);
        analyse.run();
    }

    static void showAddSoilDialog() {
        if (FARM_FIELDS.isEmpty()) { toast("Register a field first."); return; }
        JComboBox<String> fieldBox = new JComboBox<String>();
        for (FieldProfile field : FARM_FIELDS) fieldBox.addItem(field.fieldId);
        JTextField ph = new JTextField("6.5"), n = new JTextField("55"), phosphorus = new JTextField("25");
        JTextField potassium = new JTextField("45"), moisture = new JTextField("30");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        form.add(new JLabel("Field")); form.add(fieldBox); form.add(new JLabel("pH")); form.add(ph);
        form.add(new JLabel("Nitrogen (mg/kg)")); form.add(n); form.add(new JLabel("Phosphorus (mg/kg)")); form.add(phosphorus);
        form.add(new JLabel("Potassium (mg/kg)")); form.add(potassium); form.add(new JLabel("Moisture (%)")); form.add(moisture);
        if (JOptionPane.showConfirmDialog(mainFrame, form, "Add soil sample", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            SoilSample sample = new SoilSample("SMP-" + UUID.randomUUID().toString().substring(0, 8),
                    (String) fieldBox.getSelectedItem(), Double.parseDouble(ph.getText()), Double.parseDouble(n.getText()),
                    Double.parseDouble(phosphorus.getText()), Double.parseDouble(potassium.getText()), Double.parseDouble(moisture.getText()));
            sample.source = "MANUAL ENTRY"; addSoilSample(sample); switchPanel("Field Intelligence");
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(mainFrame, exception.getMessage(), "Invalid soil sample", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WORK AREA 04 — IRRIGATION PLANNER AND ESTIMATED WATER VOLUME
    // ═══════════════════════════════════════════════════════════════════════════

    static void buildIrrigationTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Irrigation planner", "Estimate crop water demand from stored weather, crop stage and field area.");
        String[] columns = {"Field", "Crop", "ET0 mm/day", "ETc mm/day", "Effective rain", "Net depth", "Gross depth", "Water m³", "Runtime min", "Priority"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (IrrigationRecommendation item : IrrigationPlanner.calculateAll()) {
            FieldProfile field = findField(item.fieldId);
            model.addRow(new Object[]{field == null ? item.fieldId : field.name,
                    field == null ? "—" : field.cropProfile().name, fmt(item.etoMmDay, 2),
                    fmt(item.cropEtMmDay, 2), fmt(item.effectiveRainMm, 2), fmt(item.netIrrigationMm, 2),
                    fmt(item.grossIrrigationMm, 2), fmt(item.waterVolumeM3, 2), fmt(item.runtimeMinutes, 0), item.priority});
        }
        JPanel card = premiumCard("FIELD WATER REQUIREMENT ESTIMATES"); card.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JTextArea note = new JTextArea("Method: Hargreaves reference evapotranspiration × crop coefficient, reduced by effective rainfall and a simple soil-moisture contribution.\n\n1 mm of water over 1 hectare equals 10 m³. Runtime assumes the field's configured flow rate and irrigation efficiency.\n\nThese are planning estimates only. Confirm local weather, soil infiltration, pressure, distribution uniformity and crop-stage requirements before operating irrigation equipment.");
        note.setEditable(false); note.setLineWrap(true); note.setWrapStyleWord(true);
        note.setBackground(PREMIUM_SURFACE); note.setForeground(PREMIUM_MUTED); note.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JPanel explanation = premiumCard("METHOD AND LIMITATIONS"); explanation.add(note, BorderLayout.CENTER);
        JPanel content = premiumPanel(new GridLayout(2, 1, 0, 10)); content.add(card); content.add(explanation);
        page.add(content, BorderLayout.CENTER); page.add(demoDataLabel(), BorderLayout.SOUTH); p.add(page, BorderLayout.CENTER);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WORK AREA 05 — CROP HEALTH, GROWTH STAGE AND STRESS SCREENING
    // ═══════════════════════════════════════════════════════════════════════════

    static void buildCropInsightsTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Crop insights", "Crop-stage context, field condition screening and practical scouting priorities.");
        String[] columns = {"Field", "Crop", "Days after planting", "Growth stage", "Health index", "NDVI", "Water stress", "Disease risk", "Heat stress"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (FieldProfile field : FARM_FIELDS) {
            CropInsight insight = CropAnalytics.analyse(field); if (insight == null) continue;
            SatelliteObservation scene = latestSatelliteObservation(field.fieldId);
            model.addRow(new Object[]{field.name, field.cropProfile().name, field.daysAfterPlanting(System.currentTimeMillis()),
                    CropAnalytics.growthStage(field), fmt(insight.healthScore, 0) + "%", scene == null ? "No scene" : fmt(insight.ndvi, 3),
                    fmt(insight.waterStress, 0) + "%", fmt(insight.diseaseRisk, 0) + "%", fmt(insight.heatStress, 0) + "%"});
        }
        JTable table = premiumTable(model);
        JPanel records = premiumCard("FIELD CROP CONDITION"); records.add(premiumScroll(table), BorderLayout.CENTER);
        JTextArea detail = new JTextArea("Select a field in the table to review observations.");
        detail.setEditable(false); detail.setLineWrap(true); detail.setWrapStyleWord(true);
        detail.setBackground(PREMIUM_SURFACE); detail.setForeground(PREMIUM_TEXT); detail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || table.getSelectedRow() < 0) return;
            int row = table.convertRowIndexToModel(table.getSelectedRow());
            String name = String.valueOf(model.getValueAt(row, 0));
            FieldProfile selected = null; for (FieldProfile field : FARM_FIELDS) if (field.name.equals(name)) selected = field;
            CropInsight insight = CropAnalytics.analyse(selected); detail.setText("");
            if (insight != null) {
                detail.append("CONDITION: " + insight.condition + "\nHEALTH SCREENING INDEX: " + fmt(insight.healthScore, 0) + "%\n\nOBSERVATIONS\n");
                for (String item : insight.observations) detail.append("• " + item + "\n");
                detail.append("\nSUGGESTED ACTIONS\n"); for (String item : insight.actions) detail.append("• " + item + "\n");
                detail.append("\nRules-based screening only; this is not a crop diagnosis.");
            }
        });
        JPanel details = premiumCard("SELECTED FIELD INSIGHT"); details.add(premiumScroll(detail), BorderLayout.CENTER);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, records, details);
        split.setResizeWeight(.62); split.setBorder(BorderFactory.createEmptyBorder()); split.setOpaque(false);
        page.add(split, BorderLayout.CENTER); page.add(demoDataLabel(), BorderLayout.SOUTH); p.add(page, BorderLayout.CENTER);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WORK AREA 06 — WEATHER FORECAST LAB AND TREND VISUALISATION
    // ═══════════════════════════════════════════════════════════════════════════

    static void buildWeatherLabTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Weather forecast lab", "Local trend projection from stored observations — not a live meteorological service.");
        ArrayList<WeatherForecastDay> forecast = WeatherAnalytics.forecast(WEATHER_HISTORY, FORECAST_HORIZON_DAYS);
        String[] columns = {"Date", "Minimum °C", "Maximum °C", "Rain mm", "Humidity %", "Rain signal %", "Confidence", "Indicator"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (WeatherForecastDay day : forecast) model.addRow(new Object[]{SDF_DATE.format(day.date),
                fmt(day.minimumTemperatureC, 1), fmt(day.maximumTemperatureC, 1), fmt(day.rainfallMm, 1),
                fmt(day.humidityPercent, 0), fmt(day.rainProbabilityPercent, 0) + "%",
                fmt(day.confidencePercent, 0) + "%", day.warning});
        JPanel chart = premiumCard("SEVEN-DAY LOCAL PROJECTION"); chart.add(new WeatherTrendChart(forecast), BorderLayout.CENTER);
        JPanel table = premiumCard("DAY-BY-DAY ESTIMATES"); table.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JPanel content = premiumPanel(new GridLayout(2, 1, 0, 10)); content.add(chart); content.add(table);
        page.add(content, BorderLayout.CENTER);
        page.add(premiumLabel(WeatherAnalytics.forecastDisclaimer(), 11, true, PREMIUM_AMBER), BorderLayout.SOUTH);
        p.add(page, BorderLayout.CENTER);
    }

    static class WeatherTrendChart extends JPanel {
        final ArrayList<WeatherForecastDay> forecast;
        WeatherTrendChart(List<WeatherForecastDay> days) {
            forecast = new ArrayList<WeatherForecastDay>(days); setOpaque(false); setPreferredSize(new Dimension(700, 190));
        }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int left = 42, right = getWidth() - 24, top = 18, bottom = getHeight() - 34;
            g.setColor(new Color(255, 255, 255, 25));
            for (int i = 0; i < 4; i++) { int y = top + i * (bottom - top) / 3; g.drawLine(left, y, right, y); }
            if (forecast.isEmpty()) {
                g.setColor(PREMIUM_MUTED); g.drawString("At least three observations are required for a local projection.", left, getHeight() / 2);
                g.dispose(); return;
            }
            double minimum = forecast.stream().mapToDouble(f -> f.minimumTemperatureC).min().orElse(0);
            double maximum = forecast.stream().mapToDouble(f -> f.maximumTemperatureC).max().orElse(1);
            double range = Math.max(1, maximum - minimum);
            Path2D minPath = new Path2D.Double(), maxPath = new Path2D.Double();
            for (int i = 0; i < forecast.size(); i++) {
                int x = left + (forecast.size() == 1 ? 0 : i * (right - left) / (forecast.size() - 1));
                int yMin = bottom - (int) ((forecast.get(i).minimumTemperatureC - minimum) / range * (bottom - top));
                int yMax = bottom - (int) ((forecast.get(i).maximumTemperatureC - minimum) / range * (bottom - top));
                if (i == 0) { minPath.moveTo(x, yMin); maxPath.moveTo(x, yMax); }
                else { minPath.lineTo(x, yMin); maxPath.lineTo(x, yMax); }
                g.setColor(PREMIUM_MUTED); g.drawString(new SimpleDateFormat("dd MMM").format(forecast.get(i).date), x - 18, getHeight() - 12);
            }
            g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(PREMIUM_ACCENT); g.draw(maxPath); g.setColor(PREMIUM_GREEN); g.draw(minPath);
            g.setFont(new Font("Segoe UI", Font.BOLD, 10)); g.drawString("MAX TEMP", left, 12);
            g.setColor(PREMIUM_GREEN); g.drawString("MIN TEMP", left + 82, 12); g.dispose();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WORK AREA 07 — SATELLITE REFLECTANCE AND VEGETATION INDEX EXPLORER
    // ═══════════════════════════════════════════════════════════════════════════

    static void buildSatelliteTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Satellite data explorer", "Calculate spectral indices from reflectance inputs stored against each field.");
        String[] columns = {"Scene", "Field", "Platform", "Captured", "Red", "NIR", "NDVI", "NDWI", "EVI", "Provenance"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (SatelliteObservation scene : SATELLITE_HISTORY) {
            FieldProfile field = findField(scene.fieldId);
            model.addRow(new Object[]{scene.sceneId, field == null ? scene.fieldId : field.name, scene.platform,
                    SDF_DATE.format(new Date(scene.capturedAt)), fmt(scene.redReflectance, 3),
                    fmt(scene.nearInfraredReflectance, 3), fmt(scene.ndvi(), 3), fmt(scene.ndwi(), 3),
                    fmt(scene.evi(), 3), scene.provenance});
        }
        JPanel records = premiumCard("STORED SCENES AND SPECTRAL INDICES"); records.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JTextArea note = new JTextArea("NDVI = (NIR − Red) / (NIR + Red).\nNDWI = (Green − NIR) / (Green + NIR).\nEVI uses NIR, Red and Blue reflectance.\n\nAn index is only as reliable as its source imagery, atmospheric correction, spatial alignment and acquisition metadata. Demo values are synthetic and do not represent observed satellite data.");
        note.setEditable(false); note.setLineWrap(true); note.setWrapStyleWord(true);
        note.setBackground(PREMIUM_SURFACE); note.setForeground(PREMIUM_MUTED); note.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JPanel explanation = premiumCard("INTERPRETATION AND DATA PROVENANCE"); explanation.add(note, BorderLayout.CENTER);
        JPanel content = premiumPanel(new GridLayout(2, 1, 0, 10)); content.add(records); content.add(explanation);
        JButton add = premiumButton("＋ ADD REFLECTANCE RECORD", PREMIUM_ACCENT); add.addActionListener(e -> showAddSatelliteDialog());
        JPanel footer = premiumPanel(new FlowLayout(FlowLayout.RIGHT)); footer.add(demoDataLabel()); footer.add(add);
        page.add(content, BorderLayout.CENTER); page.add(footer, BorderLayout.SOUTH); p.add(page, BorderLayout.CENTER);
    }

    static void showAddSatelliteDialog() {
        if (FARM_FIELDS.isEmpty()) { toast("Register a field first."); return; }
        JComboBox<String> field = new JComboBox<String>(); for (FieldProfile profile : FARM_FIELDS) field.addItem(profile.fieldId);
        JTextField red = new JTextField("0.12"), nir = new JTextField("0.58"), green = new JTextField("0.20");
        JTextField swir = new JTextField("0.24"), platform = new JTextField("Sentinel-2 / manual metadata");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        form.add(new JLabel("Field")); form.add(field); form.add(new JLabel("Red reflectance")); form.add(red);
        form.add(new JLabel("NIR reflectance")); form.add(nir); form.add(new JLabel("Green reflectance")); form.add(green);
        form.add(new JLabel("SWIR reflectance")); form.add(swir); form.add(new JLabel("Platform / source")); form.add(platform);
        form.add(new JLabel("Input range")); form.add(new JLabel("0.0 to 1.0; source must be verified"));
        if (JOptionPane.showConfirmDialog(mainFrame, form, "Add reflectance record", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            SatelliteObservation scene = new SatelliteObservation("SCN-" + UUID.randomUUID().toString().substring(0, 8),
                    (String) field.getSelectedItem(), System.currentTimeMillis(), Double.parseDouble(red.getText()),
                    Double.parseDouble(nir.getText()), Double.parseDouble(green.getText()), Double.parseDouble(swir.getText()));
            scene.platform = platform.getText().trim(); scene.provenance = "MANUALLY ENTERED — SOURCE MUST BE VERIFIED";
            addSatelliteObservation(scene); switchPanel("Field Intelligence");
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(mainFrame, exception.getMessage(), "Invalid reflectance", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WORK AREA 08 — SENSOR HUB AND DATA QUALITY
    // ═══════════════════════════════════════════════════════════════════════════

    static void buildSensorHubTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Sensor hub", "Review stored sensor observations, range checks and device quality.");
        JPanel metrics = premiumPanel(new GridLayout(1, 3, 10, 0));
        metrics.add(premiumMetric("READINGS", String.valueOf(SENSOR_HISTORY.size()), "Stored local readings", PREMIUM_ACCENT));
        metrics.add(premiumMetric("STALE DEVICES", String.valueOf(SensorAnalytics.staleDeviceCount(86400000L)), "No data within 24 hours", PREMIUM_AMBER));
        metrics.add(premiumMetric("OUT OF RANGE", String.valueOf(SensorAnalytics.invalidReadingCount()), "Review quality flags", PREMIUM_RED));
        metrics.setPreferredSize(new Dimension(0, 90));
        String[] columns = {"Device", "Field", "Metric", "Timestamp", "Value", "Unit", "Quality", "Source"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        ArrayList<SensorReading> ordered = new ArrayList<SensorReading>(SENSOR_HISTORY);
        ordered.sort((a, b) -> Long.compare(b.timestamp, a.timestamp));
        for (SensorReading reading : ordered) model.addRow(new Object[]{reading.deviceId, reading.fieldId, reading.metric,
                SDF_DATETIME.format(new Date(reading.timestamp)), fmt(reading.value, 2), reading.unit,
                SensorAnalytics.validateReading(reading), reading.source});
        JPanel records = premiumCard("SENSOR TELEMETRY REGISTER"); records.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JTextArea quality = new JTextArea(); quality.setEditable(false); quality.setBackground(PREMIUM_SURFACE);
        quality.setForeground(PREMIUM_TEXT); quality.setFont(new Font("Consolas", Font.PLAIN, 12));
        for (String item : SensorAnalytics.dataQualitySummary()) quality.append("• " + item + "\n");
        JPanel qualityCard = premiumCard("DATA QUALITY SUMMARY"); qualityCard.add(quality, BorderLayout.CENTER);
        JPanel centre = premiumPanel(new BorderLayout(0, 10)); centre.add(metrics, BorderLayout.NORTH);
        centre.add(records, BorderLayout.CENTER); centre.add(qualityCard, BorderLayout.SOUTH);
        JButton importButton = premiumButton("↑ IMPORT SENSOR CSV", PREMIUM_ACCENT); importButton.addActionListener(e -> chooseSensorCsvImport());
        JPanel footer = premiumPanel(new FlowLayout(FlowLayout.RIGHT)); footer.add(demoDataLabel()); footer.add(importButton);
        page.add(centre, BorderLayout.CENTER); page.add(footer, BorderLayout.SOUTH); p.add(page, BorderLayout.CENTER);
    }

    static void chooseSensorCsvImport() {
        JFileChooser chooser = new JFileChooser(); chooser.setDialogTitle("Import sensor readings CSV");
        if (chooser.showOpenDialog(mainFrame) == JFileChooser.APPROVE_OPTION) {
            AnalyticsResult<Integer> result = importSensorCsv(chooser.getSelectedFile());
            JOptionPane.showMessageDialog(mainFrame, result.message, result.successful ? "Import complete" : "Import failed",
                    result.successful ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
            if (result.successful) switchPanel("Field Intelligence");
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WORK AREA 09 — DECISION SUPPORT, FIELD ALERTS AND RECOMMENDATIONS
    // ═══════════════════════════════════════════════════════════════════════════

    static void buildDecisionSupportTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Decision support", "Prioritised alerts and next actions generated from stored field observations.");
        JButton scan = premiumButton("↻ SCAN ALL FIELDS", PREMIUM_GREEN);
        scan.addActionListener(e -> { DecisionSupportEngine.scanAllFields(); switchPanel("Field Intelligence"); toast("Field scan completed."); });
        JPanel actions = premiumPanel(new FlowLayout(FlowLayout.LEFT)); actions.add(scan); actions.add(demoDataLabel());
        String[] columns = {"Priority", "Field", "Category", "Alert", "Description", "Acknowledged"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (FarmAlert alert : FARM_ALERTS) {
            FieldProfile field = findField(alert.fieldId);
            model.addRow(new Object[]{alert.severity, field == null ? alert.fieldId : field.name,
                    alert.category, alert.title, alert.description, alert.acknowledged ? "YES" : "NO"});
        }
        JPanel alertCard = premiumCard("FIELD ALERTS"); alertCard.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JTextArea recommendations = new JTextArea(); recommendations.setEditable(false);
        recommendations.setLineWrap(true); recommendations.setWrapStyleWord(true);
        recommendations.setBackground(PREMIUM_SURFACE); recommendations.setForeground(PREMIUM_TEXT);
        recommendations.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        for (FarmRecommendation item : DecisionSupportEngine.prioritisedRecommendations()) {
            recommendations.append("[" + item.priority + "] " + item.title + " — " + item.fieldId + "\n");
            recommendations.append(item.action + "\nEvidence: " + item.evidence + "\n\n");
        }
        if (FARM_RECOMMENDATIONS.isEmpty()) recommendations.setText("Run a field scan to generate recommendations.");
        JPanel recommendationCard = premiumCard("RECOMMENDED NEXT ACTIONS"); recommendationCard.add(premiumScroll(recommendations), BorderLayout.CENTER);
        JPanel body = premiumPanel(new GridLayout(2, 1, 0, 10)); body.add(alertCard); body.add(recommendationCard);
        page.add(actions, BorderLayout.NORTH); page.add(body, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }



    // ╔══════════════════════════════════════════════════════════════════════════╗
    // ║             FIELD OPERATIONS, HARVEST AND AGRONOMY SERVICES              ║
    // ║      Additional operational tools built into the existing Swing app      ║
    // ╚══════════════════════════════════════════════════════════════════════════╝

    // --------------------------------------------------------------------------
    //  FEATURE DATA: tasks, scouting, harvest, nutrient plans, rotations, assets
    // --------------------------------------------------------------------------

    static final ArrayList<FarmTask> FARM_TASKS = new ArrayList<FarmTask>();
    static final ArrayList<PestScoutingRecord> PEST_SCOUTING_RECORDS = new ArrayList<PestScoutingRecord>();
    static final ArrayList<HarvestRecord> HARVEST_RECORDS = new ArrayList<HarvestRecord>();
    static final ArrayList<NutrientPlan> NUTRIENT_PLANS = new ArrayList<NutrientPlan>();
    static final ArrayList<CropRotationRecord> CROP_ROTATION_HISTORY = new ArrayList<CropRotationRecord>();
    static final ArrayList<EquipmentAsset> EQUIPMENT_ASSETS = new ArrayList<EquipmentAsset>();
    static final ArrayList<EquipmentBooking> EQUIPMENT_BOOKINGS = new ArrayList<EquipmentBooking>();
    static final ArrayList<FarmAuditEntry> FARM_AUDIT_TRAIL = new ArrayList<FarmAuditEntry>();
    static final ArrayList<MarketPricePoint> MARKET_PRICE_HISTORY = new ArrayList<MarketPricePoint>();

    static final String[] TASK_STATUSES = {"OPEN", "IN PROGRESS", "BLOCKED", "COMPLETED", "CANCELLED"};
    static final String[] TASK_PRIORITIES = {"LOW", "NORMAL", "HIGH", "URGENT"};
    static final String[] PEST_SEVERITIES = {"TRACE", "LOW", "MODERATE", "HIGH", "SEVERE"};

    /**
     * A scheduled field activity. Due dates are epoch milliseconds and may be
     * displayed in the computer's local time zone. This is a local task record,
     * not a cloud-synchronised calendar event.
     */
    static class FarmTask implements Serializable {
        private static final long serialVersionUID = 1L;
        String taskId;
        String fieldId;
        String title;
        String category;
        String priority;
        String status;
        String assignedTo;
        String notes;
        long createdAt;
        long dueAt;
        long completedAt;
        int estimatedMinutes;

        FarmTask(String taskId, String fieldId, String title, String category,
                 String priority, long dueAt, int estimatedMinutes) {
            this.taskId = requireText(taskId, "Task ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.title = requireText(title, "Task title");
            this.category = requireText(category, "Task category");
            this.priority = normaliseChoice(priority, TASK_PRIORITIES, "NORMAL");
            this.status = "OPEN";
            this.assignedTo = "Unassigned";
            this.notes = "";
            this.createdAt = System.currentTimeMillis();
            this.dueAt = dueAt;
            this.estimatedMinutes = Math.max(0, estimatedMinutes);
        }

        boolean isOpen() {
            return !"COMPLETED".equals(status) && !"CANCELLED".equals(status);
        }

        boolean isOverdue(long now) {
            return isOpen() && dueAt > 0L && dueAt < now;
        }

        void markCompleted() {
            status = "COMPLETED";
            completedAt = System.currentTimeMillis();
        }

        @Override public String toString() {
            return taskId + " — " + title + " [" + status + "]";
        }
    }

    /** Field scouting observation; severity is a human-entered categorical rating. */
    static class PestScoutingRecord implements Serializable {
        private static final long serialVersionUID = 1L;
        String recordId;
        String fieldId;
        String target;
        String observation;
        String severity;
        String actionTaken;
        String scoutName;
        long recordedAt;
        double affectedAreaPercent;
        boolean verifiedByAgronomist;

        PestScoutingRecord(String recordId, String fieldId, String target,
                           String observation, String severity, double affectedAreaPercent) {
            this.recordId = requireText(recordId, "Scouting record ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.target = requireText(target, "Scouting target");
            this.observation = requireText(observation, "Observation");
            this.severity = normaliseChoice(severity, PEST_SEVERITIES, "LOW");
            this.affectedAreaPercent = requireRange(affectedAreaPercent, 0, 100, "Affected area");
            this.actionTaken = "Not recorded";
            this.scoutName = "Field team";
            this.recordedAt = System.currentTimeMillis();
            this.verifiedByAgronomist = false;
        }
    }

    /** Actual harvest record. Yield figures are user-entered, never fabricated. */
    static class HarvestRecord implements Serializable {
        private static final long serialVersionUID = 1L;
        String harvestId;
        String fieldId;
        String cropCode;
        long harvestDate;
        double harvestedMassKg;
        double harvestedAreaHectares;
        double moisturePercent;
        double qualityGrade;
        String notes;

        HarvestRecord(String harvestId, String fieldId, String cropCode,
                      double harvestedMassKg, double harvestedAreaHectares) {
            this.harvestId = requireText(harvestId, "Harvest ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.cropCode = requireText(cropCode, "Crop code");
            this.harvestedMassKg = requireNonNegative(harvestedMassKg, "Harvest mass");
            this.harvestedAreaHectares = requireNonNegative(harvestedAreaHectares, "Harvested area");
            if (harvestedAreaHectares <= 0) throw new IllegalArgumentException("Harvested area must be greater than zero.");
            this.harvestDate = System.currentTimeMillis();
            this.moisturePercent = 0.0;
            this.qualityGrade = 0.0;
            this.notes = "";
        }

        double yieldKgPerHectare() {
            return safeDivide(harvestedMassKg, harvestedAreaHectares, 0.0);
        }

        double yieldTonnesPerHectare() { return yieldKgPerHectare() / 1000.0; }
    }

    /**
     * A transparent nutrient-rate planning record. Rates are kg/ha of nutrient,
     * not kg/ha of commercial fertiliser product. Product formulation is not
     * inferred by this class.
     */
    static class NutrientPlan implements Serializable {
        private static final long serialVersionUID = 1L;
        String planId;
        String fieldId;
        long createdAt;
        double nitrogenKgHa;
        double phosphorusKgHa;
        double potassiumKgHa;
        double fieldAreaHa;
        String rationale;
        String status;

        NutrientPlan(String planId, String fieldId, double area,
                     double nitrogen, double phosphorus, double potassium, String rationale) {
            this.planId = requireText(planId, "Nutrient plan ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.fieldAreaHa = requireNonNegative(area, "Field area");
            this.nitrogenKgHa = requireNonNegative(nitrogen, "Nitrogen rate");
            this.phosphorusKgHa = requireNonNegative(phosphorus, "Phosphorus rate");
            this.potassiumKgHa = requireNonNegative(potassium, "Potassium rate");
            this.rationale = rationale == null ? "" : rationale.trim();
            this.createdAt = System.currentTimeMillis();
            this.status = "DRAFT — REVIEW REQUIRED";
        }

        double totalNitrogenKg() { return nitrogenKgHa * fieldAreaHa; }
        double totalPhosphorusKg() { return phosphorusKgHa * fieldAreaHa; }
        double totalPotassiumKg() { return potassiumKgHa * fieldAreaHa; }
    }

    /** Crop history entry used to flag repeated crop-family planting. */
    static class CropRotationRecord implements Serializable {
        private static final long serialVersionUID = 1L;
        String recordId;
        String fieldId;
        String cropCode;
        String cropFamily;
        long seasonStart;
        long seasonEnd;
        String notes;

        CropRotationRecord(String id, String fieldId, String cropCode,
                           String family, long start, long end) {
            this.recordId = requireText(id, "Rotation record ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.cropCode = requireText(cropCode, "Crop code");
            this.cropFamily = requireText(family, "Crop family");
            this.seasonStart = start;
            this.seasonEnd = end;
            this.notes = "";
        }
    }

    /** Equipment asset metadata. The system does not control physical machinery. */
    static class EquipmentAsset implements Serializable {
        private static final long serialVersionUID = 1L;
        String assetId;
        String name;
        String category;
        String status;
        double capacity;
        String capacityUnit;
        double serviceIntervalHours;
        double hoursSinceService;
        String notes;

        EquipmentAsset(String assetId, String name, String category, double capacity, String unit) {
            this.assetId = requireText(assetId, "Asset ID");
            this.name = requireText(name, "Asset name");
            this.category = requireText(category, "Asset category");
            this.capacity = requireNonNegative(capacity, "Equipment capacity");
            this.capacityUnit = requireText(unit, "Capacity unit");
            this.status = "AVAILABLE";
            this.serviceIntervalHours = 250.0;
            this.hoursSinceService = 0.0;
            this.notes = "";
        }

        boolean serviceDue() {
            return serviceIntervalHours > 0 && hoursSinceService >= serviceIntervalHours;
        }
    }

    /** Reservation for an equipment asset; overlap checks are performed in service code. */
    static class EquipmentBooking implements Serializable {
        private static final long serialVersionUID = 1L;
        String bookingId;
        String assetId;
        String fieldId;
        long startAt;
        long endAt;
        String purpose;
        String status;

        EquipmentBooking(String id, String assetId, String fieldId,
                         long startAt, long endAt, String purpose) {
            this.bookingId = requireText(id, "Booking ID");
            this.assetId = requireText(assetId, "Asset ID");
            this.fieldId = requireText(fieldId, "Field ID");
            if (endAt <= startAt) throw new IllegalArgumentException("Booking end must follow start.");
            this.startAt = startAt;
            this.endAt = endAt;
            this.purpose = requireText(purpose, "Booking purpose");
            this.status = "CONFIRMED";
        }

        boolean overlaps(long start, long end) {
            return "CONFIRMED".equals(status) && startAt < end && start < endAt;
        }
    }

    /** Local audit entry for important edits in the advanced workspace. */
    static class FarmAuditEntry implements Serializable {
        private static final long serialVersionUID = 1L;
        long timestamp;
        String actor;
        String action;
        String entityType;
        String entityId;
        String details;

        FarmAuditEntry(String action, String entityType, String entityId, String details) {
            this.timestamp = System.currentTimeMillis();
            this.actor = "LOCAL USER";
            this.action = action;
            this.entityType = entityType;
            this.entityId = entityId;
            this.details = details == null ? "" : details;
        }
    }

    /** Historical user-entered price observation; not a live market quote. */
    static class MarketPricePoint implements Serializable {
        private static final long serialVersionUID = 1L;
        String commodity;
        String market;
        String currency;
        long timestamp;
        double pricePerTonne;
        String source;

        MarketPricePoint(String commodity, String market, String currency,
                         double pricePerTonne, String source) {
            this.commodity = requireText(commodity, "Commodity");
            this.market = requireText(market, "Market");
            this.currency = requireText(currency, "Currency");
            this.pricePerTonne = requireNonNegative(pricePerTonne, "Price");
            this.timestamp = System.currentTimeMillis();
            this.source = source == null ? "USER ENTERED" : source;
        }
    }

    static String normaliseChoice(String candidate, String[] choices, String fallback) {
        if (candidate != null) {
            for (String choice : choices) if (choice.equalsIgnoreCase(candidate.trim())) return choice;
        }
        return fallback;
    }

    // --------------------------------------------------------------------------
    //  FEATURE REPOSITORY: new lists are added to the same local serialised store
    // --------------------------------------------------------------------------

    static void recordFarmAudit(String action, String type, String id, String details) {
        FARM_AUDIT_TRAIL.add(0, new FarmAuditEntry(action, type, id, details));
        while (FARM_AUDIT_TRAIL.size() > 2000) FARM_AUDIT_TRAIL.remove(FARM_AUDIT_TRAIL.size() - 1);
    }

    static boolean fieldExists(String fieldId) { return findField(fieldId) != null; }

    static AnalyticsResult<FarmTask> addFarmTask(FarmTask task) {
        if (task == null) return AnalyticsResult.failure("Task is required.");
        if (!fieldExists(task.fieldId)) return AnalyticsResult.failure("The selected field does not exist.");
        for (FarmTask existing : FARM_TASKS)
            if (existing.taskId.equalsIgnoreCase(task.taskId)) return AnalyticsResult.failure("Task ID already exists.");
        FARM_TASKS.add(task);
        recordFarmAudit("CREATE", "TASK", task.taskId, task.title);
        saveAdvancedData();
        return AnalyticsResult.success(task, "Task created.");
    }

    static AnalyticsResult<Boolean> updateFarmTaskStatus(String taskId, String status) {
        FarmTask task = null;
        for (FarmTask item : FARM_TASKS) if (item.taskId.equals(taskId)) { task = item; break; }
        if (task == null) return AnalyticsResult.failure("Task not found.");
        String normalised = normaliseChoice(status, TASK_STATUSES, null);
        if (normalised == null) return AnalyticsResult.failure("Unsupported task status.");
        task.status = normalised;
        if ("COMPLETED".equals(normalised)) task.completedAt = System.currentTimeMillis();
        recordFarmAudit("UPDATE", "TASK", taskId, "Status changed to " + normalised);
        saveAdvancedData();
        return AnalyticsResult.success(Boolean.TRUE, "Task updated.");
    }

    static ArrayList<FarmTask> tasksForField(String fieldId) {
        ArrayList<FarmTask> result = new ArrayList<FarmTask>();
        for (FarmTask task : FARM_TASKS) if (task.fieldId.equals(fieldId)) result.add(task);
        Collections.sort(result, Comparator.comparingLong(t -> t.dueAt));
        return result;
    }

    static ArrayList<FarmTask> overdueTasks(long now) {
        ArrayList<FarmTask> result = new ArrayList<FarmTask>();
        for (FarmTask task : FARM_TASKS) if (task.isOverdue(now)) result.add(task);
        return result;
    }

    static AnalyticsResult<HarvestRecord> addHarvestRecord(HarvestRecord record) {
        if (record == null) return AnalyticsResult.failure("Harvest record is required.");
        if (!fieldExists(record.fieldId)) return AnalyticsResult.failure("Unknown field.");
        if (!CROP_CATALOG.containsKey(record.cropCode)) return AnalyticsResult.failure("Unknown crop code.");
        HARVEST_RECORDS.add(record);
        recordFarmAudit("CREATE", "HARVEST", record.harvestId,
                fmt(record.harvestedMassKg, 1) + " kg from " + fmt(record.harvestedAreaHectares, 2) + " ha");
        saveAdvancedData();
        return AnalyticsResult.success(record, "Harvest record saved.");
    }

    static AnalyticsResult<NutrientPlan> createNutrientPlan(NutrientPlan plan) {
        if (plan == null) return AnalyticsResult.failure("Nutrient plan is required.");
        if (!fieldExists(plan.fieldId)) return AnalyticsResult.failure("Unknown field.");
        if (plan.fieldAreaHa <= 0) return AnalyticsResult.failure("Field area must be positive.");
        NUTRIENT_PLANS.add(plan);
        recordFarmAudit("CREATE", "NUTRIENT_PLAN", plan.planId, "Draft nutrient rates recorded.");
        saveAdvancedData();
        return AnalyticsResult.success(plan, "Draft plan created. Obtain agronomic review before application.");
    }

    static AnalyticsResult<EquipmentBooking> bookEquipment(EquipmentBooking booking) {
        if (booking == null) return AnalyticsResult.failure("Booking is required.");
        EquipmentAsset asset = null;
        for (EquipmentAsset item : EQUIPMENT_ASSETS) if (item.assetId.equals(booking.assetId)) asset = item;
        if (asset == null) return AnalyticsResult.failure("Equipment asset not found.");
        if (!fieldExists(booking.fieldId)) return AnalyticsResult.failure("Field not found.");
        for (EquipmentBooking existing : EQUIPMENT_BOOKINGS) {
            if (existing.assetId.equals(booking.assetId)
                    && existing.overlaps(booking.startAt, booking.endAt))
                return AnalyticsResult.failure("The equipment has an overlapping booking.");
        }
        EQUIPMENT_BOOKINGS.add(booking);
        recordFarmAudit("BOOK", "EQUIPMENT", booking.bookingId, booking.purpose);
        saveAdvancedData();
        return AnalyticsResult.success(booking, "Equipment booked.");
    }

    static ArrayList<EquipmentBooking> bookingsForAsset(String assetId) {
        ArrayList<EquipmentBooking> result = new ArrayList<EquipmentBooking>();
        for (EquipmentBooking booking : EQUIPMENT_BOOKINGS)
            if (booking.assetId.equals(assetId) && "CONFIRMED".equals(booking.status)) result.add(booking);
        Collections.sort(result, Comparator.comparingLong(b -> b.startAt));
        return result;
    }

    static AnalyticsResult<PestScoutingRecord> addScoutingRecord(PestScoutingRecord record) {
        if (record == null) return AnalyticsResult.failure("Scouting record is required.");
        if (!fieldExists(record.fieldId)) return AnalyticsResult.failure("Unknown field.");
        PEST_SCOUTING_RECORDS.add(record);
        recordFarmAudit("CREATE", "SCOUTING", record.recordId, record.target + " — " + record.severity);
        saveAdvancedData();
        return AnalyticsResult.success(record, "Scouting record saved.");
    }

    static ArrayList<PestScoutingRecord> scoutingForField(String fieldId) {
        ArrayList<PestScoutingRecord> result = new ArrayList<PestScoutingRecord>();
        for (PestScoutingRecord record : PEST_SCOUTING_RECORDS)
            if (record.fieldId.equals(fieldId)) result.add(record);
        Collections.sort(result, (a, b) -> Long.compare(b.recordedAt, a.recordedAt));
        return result;
    }

    static double averageYieldKgHa(String cropCode) {
        double sum = 0.0;
        int count = 0;
        for (HarvestRecord record : HARVEST_RECORDS) {
            if (record.cropCode.equals(cropCode)) { sum += record.yieldKgPerHectare(); count++; }
        }
        return count == 0 ? 0.0 : sum / count;
    }

    static ArrayList<HarvestRecord> harvestsForField(String fieldId) {
        ArrayList<HarvestRecord> result = new ArrayList<HarvestRecord>();
        for (HarvestRecord record : HARVEST_RECORDS) if (record.fieldId.equals(fieldId)) result.add(record);
        Collections.sort(result, (a, b) -> Long.compare(b.harvestDate, a.harvestDate));
        return result;
    }

    static void seedFeatureDemoDataIfEmpty() {
        if (!FARM_TASKS.isEmpty() || FARM_FIELDS.isEmpty()) return;
        long now = System.currentTimeMillis();
        for (int i = 0; i < FARM_FIELDS.size(); i++) {
            FieldProfile field = FARM_FIELDS.get(i);
            FarmTask irrigation = new FarmTask("TSK-" + (i + 1) + "01", field.fieldId,
                    "Review irrigation schedule", "IRRIGATION", i == 0 ? "HIGH" : "NORMAL",
                    now + (i + 1) * 86400000L, 45);
            irrigation.assignedTo = "Field operations";
            irrigation.notes = "Demonstration task — verify field observations before acting.";
            FARM_TASKS.add(irrigation);
        }
        if (EQUIPMENT_ASSETS.isEmpty()) {
            EQUIPMENT_ASSETS.add(new EquipmentAsset("EQ-001", "Tractor 01", "TRACTOR", 75, "kW"));
            EQUIPMENT_ASSETS.add(new EquipmentAsset("EQ-002", "Irrigation Pump A", "PUMP", 35, "L/min"));
            EQUIPMENT_ASSETS.add(new EquipmentAsset("EQ-003", "Seed Drill", "PLANTING", 2.5, "ha/hour"));
        }
        if (PEST_SCOUTING_RECORDS.isEmpty() && !FARM_FIELDS.isEmpty()) {
            PestScoutingRecord record = new PestScoutingRecord("SCOUT-DEMO-01",
                    FARM_FIELDS.get(0).fieldId, "General leaf inspection",
                    "Demonstration entry only; no pest diagnosis is asserted.", "TRACE", 0.0);
            PEST_SCOUTING_RECORDS.add(record);
        }
        if (MARKET_PRICE_HISTORY.isEmpty()) {
            MarketPricePoint point = new MarketPricePoint("Wheat", "Demo market", "AED",
                    1050.0, "DEMONSTRATION RECORD — NOT A VERIFIED MARKET QUOTE");
            MARKET_PRICE_HISTORY.add(point);
        }
    }

    // --------------------------------------------------------------------------
    //  WEATHER RISK ENGINE: transparent thresholds, not a live forecast provider
    // --------------------------------------------------------------------------

    static class WeatherRiskAssessment {
        final String fieldId;
        final double frostRisk;
        final double heatRisk;
        final double windRisk;
        final double heavyRainRisk;
        final double drySpellRisk;
        final ArrayList<String> factors;
        final ArrayList<String> precautions;
        WeatherRiskAssessment(String fieldId, double frostRisk, double heatRisk,
                              double windRisk, double heavyRainRisk, double drySpellRisk,
                              ArrayList<String> factors, ArrayList<String> precautions) {
            this.fieldId = fieldId; this.frostRisk = frostRisk; this.heatRisk = heatRisk;
            this.windRisk = windRisk; this.heavyRainRisk = heavyRainRisk;
            this.drySpellRisk = drySpellRisk; this.factors = factors; this.precautions = precautions;
        }
        double highestRisk() {
            return Math.max(frostRisk, Math.max(heatRisk, Math.max(windRisk,
                    Math.max(heavyRainRisk, drySpellRisk))));
        }
        String highestRiskLabel() {
            double max = highestRisk();
            if (max == frostRisk) return "FROST";
            if (max == heatRisk) return "HEAT";
            if (max == windRisk) return "WIND";
            if (max == heavyRainRisk) return "HEAVY RAIN";
            return "DRY SPELL";
        }
    }

    static class WeatherRiskEngine {
        static WeatherRiskAssessment assess(FieldProfile field) {
            ArrayList<String> factors = new ArrayList<String>();
            ArrayList<String> precautions = new ArrayList<String>();
            if (WEATHER_HISTORY.isEmpty()) {
                factors.add("No local weather observations are stored.");
                precautions.add("Import reliable local weather records before relying on risk indicators.");
                return new WeatherRiskAssessment(field.fieldId, 0, 0, 0, 0, 0, factors, precautions);
            }
            ArrayList<WeatherObservation> recent = new ArrayList<WeatherObservation>(WEATHER_HISTORY);
            Collections.sort(recent, (a, b) -> Long.compare(b.timestamp, a.timestamp));
            int n = Math.min(7, recent.size());
            double minTemp = Double.POSITIVE_INFINITY, maxTemp = Double.NEGATIVE_INFINITY;
            double rain = 0.0, wind = 0.0, humidity = 0.0;
            for (int i = 0; i < n; i++) {
                WeatherObservation o = recent.get(i);
                minTemp = Math.min(minTemp, o.minimumTemperatureC);
                maxTemp = Math.max(maxTemp, o.maximumTemperatureC);
                rain += o.rainfallMm; wind = Math.max(wind, o.windKph); humidity += o.humidityPercent;
            }
            humidity /= n;
            double frost = clamp((3.0 - minTemp) * 12.0, 0, 100);
            double heat = clamp((maxTemp - 32.0) * 7.0, 0, 100);
            double windRisk = clamp((wind - 30.0) * 3.3, 0, 100);
            double wet = clamp((rain - 35.0) * 2.2 + Math.max(0, humidity - 80) * 1.2, 0, 100);
            double dry = clamp((35.0 - rain) * 1.5 + Math.max(0, 45.0 - humidity) * 0.7, 0, 100);
            if (frost >= 30) { factors.add("Recent minimum temperature approached the frost-risk threshold."); precautions.add("Review crop-stage sensitivity and local frost-protection guidance."); }
            if (heat >= 30) { factors.add("Recent maximum temperature exceeded the configurable heat threshold."); precautions.add("Check crop water status and heat-stress advisories."); }
            if (windRisk >= 30) { factors.add("Recent peak wind speed exceeded the configurable wind threshold."); precautions.add("Review spraying, irrigation and equipment safety conditions."); }
            if (wet >= 30) { factors.add("Recent rainfall and humidity suggest elevated wet-condition risk."); precautions.add("Inspect drainage and monitor field access and disease conditions."); }
            if (dry >= 30) { factors.add("Limited recent rainfall and/or low humidity suggest dry-spell pressure."); precautions.add("Check soil moisture before adjusting irrigation."); }
            if (factors.isEmpty()) factors.add("No threshold exceeded in the stored local observations.");
            factors.add("Assessment uses the latest " + n + " stored records; source=" + recent.get(0).source + ".");
            return new WeatherRiskAssessment(field.fieldId, frost, heat, windRisk, wet, dry, factors, precautions);
        }
    }

    // --------------------------------------------------------------------------
    //  NUTRIENT PLANNING: rate conversion and transparent mass calculations
    // --------------------------------------------------------------------------

    static class NutrientCalculator {
        static double totalNutrientKg(double rateKgHa, double areaHa) {
            requireNonNegative(rateKgHa, "Nutrient rate");
            requireNonNegative(areaHa, "Field area");
            return rateKgHa * areaHa;
        }

        static double productMassKgForNutrient(double nutrientNeedKg, double nutrientFraction) {
            requireNonNegative(nutrientNeedKg, "Nutrient requirement");
            if (nutrientFraction <= 0 || nutrientFraction > 1 || !Double.isFinite(nutrientFraction))
                throw new IllegalArgumentException("Nutrient fraction must be greater than zero and at most one.");
            return nutrientNeedKg / nutrientFraction;
        }

        static double elementalPToP2O5(double phosphorusKg) { return phosphorusKg * 2.291; }
        static double elementalKToK2O(double potassiumKg) { return potassiumKg * 1.205; }

        static ArrayList<String> reviewNotes(NutrientPlan plan, SoilSample sample) {
            ArrayList<String> notes = new ArrayList<String>();
            if (sample == null) notes.add("No soil sample is linked to this plan; rates cannot be soil-test-specific.");
            else {
                if (sample.pH < 5.5 || sample.pH > 7.8) notes.add("Soil pH is outside a broad general-purpose range; consult local crop guidance.");
                if (sample.electricalConductivityDsM > 4.0) notes.add("Elevated electrical conductivity may indicate salinity concerns.");
                if (sample.organicMatterPercent < 1.0) notes.add("Low organic matter value should be checked against laboratory results.");
            }
            notes.add("Rates are expressed as kg/ha of nutrient, not kg/ha of fertiliser product.");
            notes.add("Convert nutrient need to product mass using the exact labelled nutrient fraction.");
            notes.add("Confirm nutrient source, local regulations, timing, soil test and crop stage with a qualified agronomist.");
            return notes;
        }
    }

    // --------------------------------------------------------------------------
    //  CROP ROTATION SERVICE: warn about repeated plant families, do not prescribe
    // --------------------------------------------------------------------------

    static class CropRotationAssessment {
        final String fieldId;
        final String proposedCropCode;
        final int sameFamilySeasons;
        final ArrayList<String> observations;
        final ArrayList<String> reviewActions;
        CropRotationAssessment(String fieldId, String proposedCropCode, int sameFamilySeasons,
                               ArrayList<String> observations, ArrayList<String> actions) {
            this.fieldId = fieldId; this.proposedCropCode = proposedCropCode;
            this.sameFamilySeasons = sameFamilySeasons; this.observations = observations; this.reviewActions = actions;
        }
    }

    static class CropRotationEngine {
        static CropRotationAssessment assess(String fieldId, String proposedCropCode) {
            CropProfile proposed = CROP_CATALOG.get(proposedCropCode);
            if (proposed == null) throw new IllegalArgumentException("Unknown crop code.");
            ArrayList<CropRotationRecord> history = new ArrayList<CropRotationRecord>();
            for (CropRotationRecord record : CROP_ROTATION_HISTORY)
                if (record.fieldId.equals(fieldId)) history.add(record);
            Collections.sort(history, (a, b) -> Long.compare(b.seasonStart, a.seasonStart));
            int consecutive = 0;
            for (CropRotationRecord record : history) {
                if (record.cropFamily.equalsIgnoreCase(proposed.category)) consecutive++;
                else break;
            }
            ArrayList<String> observations = new ArrayList<String>();
            ArrayList<String> actions = new ArrayList<String>();
            if (history.isEmpty()) observations.add("No prior crop-rotation records are available for this field.");
            else observations.add("Reviewing " + history.size() + " stored rotation record(s).");
            if (consecutive >= 2) {
                observations.add("The proposed crop family appears in at least two consecutive stored seasons.");
                actions.add("Review pest, disease, nutrient and soil-structure risks before repeating the family.");
            } else {
                observations.add("No two-season consecutive family repetition was detected in the stored history.");
            }
            actions.add("Check local rotation recommendations, crop residues, disease history and market requirements.");
            actions.add("Add missing historical seasons before treating this review as complete.");
            return new CropRotationAssessment(fieldId, proposedCropCode, consecutive, observations, actions);
        }
    }

    // --------------------------------------------------------------------------
    //  YIELD ANALYTICS: based on entered harvests; never call the result a guarantee
    // --------------------------------------------------------------------------

    static class YieldSummary {
        final String cropCode;
        final int recordCount;
        final double meanKgHa;
        final double medianKgHa;
        final double minKgHa;
        final double maxKgHa;
        final double standardDeviationKgHa;
        final ArrayList<String> limitations;
        YieldSummary(String cropCode, int count, double mean, double median,
                     double min, double max, double deviation, ArrayList<String> limitations) {
            this.cropCode = cropCode; this.recordCount = count; this.meanKgHa = mean;
            this.medianKgHa = median; this.minKgHa = min; this.maxKgHa = max;
            this.standardDeviationKgHa = deviation; this.limitations = limitations;
        }
    }

    static class HarvestAnalytics {
        static YieldSummary summarise(String cropCode) {
            ArrayList<Double> values = new ArrayList<Double>();
            for (HarvestRecord record : HARVEST_RECORDS)
                if (record.cropCode.equals(cropCode)) values.add(record.yieldKgPerHectare());
            Collections.sort(values);
            if (values.isEmpty()) return new YieldSummary(cropCode, 0, 0, 0, 0, 0, 0,
                    new ArrayList<String>(Collections.singletonList("No actual harvest records are available.")));
            double mean = TimeSeriesEngine.mean(values);
            double median = TimeSeriesEngine.percentile(values, 50);
            double min = values.get(0), max = values.get(values.size() - 1);
            double sd = TimeSeriesEngine.standardDeviation(values);
            ArrayList<String> limitations = new ArrayList<String>();
            limitations.add("Summary uses only manually entered harvest records in this local installation.");
            limitations.add("Differences in crop variety, season, soil, moisture and measurement method may affect comparability.");
            if (values.size() < 5) limitations.add("Fewer than five records are available; statistics are descriptive only.");
            return new YieldSummary(cropCode, values.size(), mean, median, min, max, sd, limitations);
        }
    }

    // --------------------------------------------------------------------------
    //  SCOUTING RISK TRIAGE: a record organiser, not an automated pest diagnosis
    // --------------------------------------------------------------------------

    static class ScoutingTriage {
        static int severityRank(String severity) {
            for (int i = 0; i < PEST_SEVERITIES.length; i++)
                if (PEST_SEVERITIES[i].equalsIgnoreCase(severity)) return i;
            return 0;
        }
        static ArrayList<PestScoutingRecord> needsReview() {
            ArrayList<PestScoutingRecord> result = new ArrayList<PestScoutingRecord>();
            for (PestScoutingRecord record : PEST_SCOUTING_RECORDS)
                if (severityRank(record.severity) >= severityRank("MODERATE") && !record.verifiedByAgronomist)
                    result.add(record);
            Collections.sort(result, (a, b) -> Integer.compare(severityRank(b.severity), severityRank(a.severity)));
            return result;
        }
        static String triageInstruction(PestScoutingRecord record) {
            if (record == null) return "No scouting record selected.";
            if ("SEVERE".equals(record.severity)) return "Escalate promptly to a qualified crop protection professional; confirm diagnosis before treatment.";
            if ("HIGH".equals(record.severity)) return "Arrange a field inspection and verify the observation against local thresholds.";
            if ("MODERATE".equals(record.severity)) return "Repeat scouting, capture photographs and record affected-area estimates.";
            return "Continue routine monitoring and document changes.";
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADVANCED WORKSPACE UI — TASK BOARD, SEASON PLANNER, NUTRIENT LAB, HARVEST
    // ═══════════════════════════════════════════════════════════════════════════

    static void buildTaskBoardTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Field task board", "Plan, track and review operational work by field and due date.");
        String[] columns = {"Task", "Field", "Category", "Priority", "Due", "Status", "Estimate (min)"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        ArrayList<FarmTask> tasks = new ArrayList<FarmTask>(FARM_TASKS);
        Collections.sort(tasks, (a, b) -> Long.compare(a.dueAt, b.dueAt));
        for (FarmTask task : tasks) {
            FieldProfile field = findField(task.fieldId);
            model.addRow(new Object[]{task.title, field == null ? task.fieldId : field.name,
                    task.category, task.priority, task.dueAt <= 0 ? "Unscheduled" : SDF_DATETIME.format(new Date(task.dueAt)),
                    task.status, task.estimatedMinutes});
        }
        JTable table = premiumTable(model);
        JPanel card = premiumCard("TASK REGISTER"); card.add(premiumScroll(table), BorderLayout.CENTER);
        JPanel controls = premiumPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton add = premiumButton("＋ NEW TASK", PREMIUM_GREEN);
        JButton complete = premiumButton("✓ MARK SELECTED COMPLETE", PREMIUM_ACCENT);
        JButton overdue = premiumButton("! SHOW OVERDUE", PREMIUM_AMBER);
        add.addActionListener(e -> showAddTaskDialog());
        complete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { toast("Select a task first."); return; }
            String title = String.valueOf(model.getValueAt(table.convertRowIndexToModel(row), 0));
            for (FarmTask task : FARM_TASKS) if (task.title.equals(title)) { updateFarmTaskStatus(task.taskId, "COMPLETED"); break; }
            switchPanel("Field Intelligence");
        });
        overdue.addActionListener(e -> {
            ArrayList<FarmTask> items = overdueTasks(System.currentTimeMillis());
            StringBuilder text = new StringBuilder();
            for (FarmTask task : items) text.append("• ").append(task.title).append(" — ").append(task.fieldId).append('\n');
            JOptionPane.showMessageDialog(mainFrame, text.length() == 0 ? "No overdue tasks." : text.toString(),
                    "Overdue tasks", JOptionPane.INFORMATION_MESSAGE);
        });
        controls.add(add); controls.add(complete); controls.add(overdue); controls.add(demoDataLabel());
        page.add(controls, BorderLayout.NORTH); page.add(card, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }

    static void showAddTaskDialog() {
        if (FARM_FIELDS.isEmpty()) { toast("Add a field before creating a task."); return; }
        JComboBox<String> field = new JComboBox<String>();
        for (FieldProfile item : FARM_FIELDS) field.addItem(item.fieldId + " — " + item.name);
        JTextField title = new JTextField();
        JComboBox<String> category = new JComboBox<String>(new String[]{"IRRIGATION", "SCOUTING", "SOIL TEST", "PLANTING", "HARVEST", "MAINTENANCE", "OTHER"});
        JComboBox<String> priority = new JComboBox<String>(TASK_PRIORITIES);
        JTextField due = new JTextField(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(System.currentTimeMillis() + 86400000L)));
        JTextField minutes = new JTextField("30");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        form.add(new JLabel("Field")); form.add(field); form.add(new JLabel("Task title")); form.add(title);
        form.add(new JLabel("Category")); form.add(category); form.add(new JLabel("Priority")); form.add(priority);
        form.add(new JLabel("Due (yyyy-MM-dd HH:mm)")); form.add(due); form.add(new JLabel("Estimate (minutes)")); form.add(minutes);
        if (JOptionPane.showConfirmDialog(mainFrame, form, "Create field task", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String selected = String.valueOf(field.getSelectedItem());
            String fieldId = selected.split(" — ", 2)[0];
            long dueAt = new SimpleDateFormat("yyyy-MM-dd HH:mm").parse(due.getText().trim()).getTime();
            int estimate = Integer.parseInt(minutes.getText().trim());
            FarmTask task = new FarmTask("TSK-" + System.currentTimeMillis(), fieldId, title.getText(),
                    String.valueOf(category.getSelectedItem()), String.valueOf(priority.getSelectedItem()), dueAt, estimate);
            AnalyticsResult<FarmTask> result = addFarmTask(task);
            if (result.successful) switchPanel("Field Intelligence"); else toast(result.message);
        } catch (Exception exception) { toast("Task not saved: " + exception.getMessage()); }
    }

    static void buildNutrientPlannerTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Nutrient planning", "Record transparent nutrient rates and review assumptions before field application.");
        String[] columns = {"Plan", "Field", "Area (ha)", "N (kg/ha)", "P (kg/ha)", "K (kg/ha)", "Total N (kg)", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (NutrientPlan plan : NUTRIENT_PLANS) {
            model.addRow(new Object[]{plan.planId, plan.fieldId, fmt(plan.fieldAreaHa, 2),
                    fmt(plan.nitrogenKgHa, 1), fmt(plan.phosphorusKgHa, 1), fmt(plan.potassiumKgHa, 1),
                    fmt(plan.totalNitrogenKg(), 1), plan.status});
        }
        JPanel card = premiumCard("DRAFT NUTRIENT PLANS"); card.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JButton create = premiumButton("＋ CREATE DRAFT PLAN", PREMIUM_GREEN);
        create.addActionListener(e -> showNutrientPlanDialog());
        JPanel notes = premiumCard("PLANNING SAFEGUARDS");
        JTextArea guidance = premiumTextArea();
        guidance.setText("• Enter nutrient rates as kg/ha of nutrient, not product mass.\n"
                + "• Use a current, representative soil test.\n"
                + "• Confirm crop, growth stage, local guidance and product label.\n"
                + "• Obtain agronomist review before application.\n"
                + "• FARMSAT does not issue legally binding fertiliser prescriptions.");
        notes.add(premiumScroll(guidance), BorderLayout.CENTER);
        JPanel centre = premiumPanel(new GridLayout(2, 1, 0, 10)); centre.add(card); centre.add(notes);
        JPanel top = premiumPanel(new FlowLayout(FlowLayout.LEFT)); top.add(create); top.add(demoDataLabel());
        page.add(top, BorderLayout.NORTH); page.add(centre, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }

    static JTextArea premiumTextArea() {
        JTextArea area = new JTextArea(); area.setEditable(false); area.setLineWrap(true); area.setWrapStyleWord(true);
        area.setBackground(PREMIUM_SURFACE); area.setForeground(PREMIUM_TEXT);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13)); area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return area;
    }

    static void showNutrientPlanDialog() {
        if (FARM_FIELDS.isEmpty()) { toast("Add a field first."); return; }
        JComboBox<String> field = new JComboBox<String>();
        for (FieldProfile item : FARM_FIELDS) field.addItem(item.fieldId + " — " + item.name);
        JTextField area = new JTextField("1.0"), nitrogen = new JTextField("60"), phosphorus = new JTextField("30"), potassium = new JTextField("40");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        form.add(new JLabel("Field")); form.add(field); form.add(new JLabel("Area (ha)")); form.add(area);
        form.add(new JLabel("Nitrogen (kg/ha)")); form.add(nitrogen); form.add(new JLabel("Phosphorus (kg/ha)")); form.add(phosphorus);
        form.add(new JLabel("Potassium (kg/ha)")); form.add(potassium);
        if (JOptionPane.showConfirmDialog(mainFrame, form, "Draft nutrient plan", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String fieldId = String.valueOf(field.getSelectedItem()).split(" — ", 2)[0];
            NutrientPlan plan = new NutrientPlan("NUT-" + System.currentTimeMillis(), fieldId,
                    Double.parseDouble(area.getText()), Double.parseDouble(nitrogen.getText()),
                    Double.parseDouble(phosphorus.getText()), Double.parseDouble(potassium.getText()),
                    "User-entered draft; requires agronomic review.");
            AnalyticsResult<NutrientPlan> result = createNutrientPlan(plan);
            toast(result.message); if (result.successful) switchPanel("Field Intelligence");
        } catch (Exception exception) { toast("Plan not saved: " + exception.getMessage()); }
    }

    static void buildHarvestAnalyticsTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Harvest and yield records", "Analyse actual harvest entries recorded by the user; do not treat samples as universal benchmarks.");
        String[] columns = {"Date", "Field", "Crop", "Mass (kg)", "Area (ha)", "Yield (kg/ha)", "Yield (t/ha)"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (HarvestRecord record : HARVEST_RECORDS) {
            FieldProfile field = findField(record.fieldId);
            model.addRow(new Object[]{SDF_DATE.format(new Date(record.harvestDate)),
                    field == null ? record.fieldId : field.name, record.cropCode,
                    fmt(record.harvestedMassKg, 1), fmt(record.harvestedAreaHectares, 2),
                    fmt(record.yieldKgPerHectare(), 1), fmt(record.yieldTonnesPerHectare(), 2)});
        }
        JPanel card = premiumCard("RECORDED HARVESTS"); card.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JButton add = premiumButton("＋ ADD HARVEST RECORD", PREMIUM_GREEN);
        add.addActionListener(e -> showHarvestDialog());
        JPanel top = premiumPanel(new FlowLayout(FlowLayout.LEFT)); top.add(add); top.add(demoDataLabel());
        page.add(top, BorderLayout.NORTH); page.add(card, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }

    static void showHarvestDialog() {
        if (FARM_FIELDS.isEmpty()) { toast("Add a field first."); return; }
        JComboBox<String> field = new JComboBox<String>();
        for (FieldProfile item : FARM_FIELDS) field.addItem(item.fieldId + " — " + item.name);
        JTextField mass = new JTextField("1000"), area = new JTextField("1.0");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        form.add(new JLabel("Field")); form.add(field); form.add(new JLabel("Harvest mass (kg)")); form.add(mass);
        form.add(new JLabel("Harvested area (ha)")); form.add(area);
        if (JOptionPane.showConfirmDialog(mainFrame, form, "Record harvest", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String fieldId = String.valueOf(field.getSelectedItem()).split(" — ", 2)[0];
            FieldProfile selected = findField(fieldId);
            HarvestRecord record = new HarvestRecord("HARV-" + System.currentTimeMillis(), fieldId,
                    selected.cropCode, Double.parseDouble(mass.getText()), Double.parseDouble(area.getText()));
            AnalyticsResult<HarvestRecord> result = addHarvestRecord(record);
            toast(result.message); if (result.successful) switchPanel("Field Intelligence");
        } catch (Exception exception) { toast("Harvest not saved: " + exception.getMessage()); }
    }

    static void buildRiskReviewTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Field risk review", "Combine stored local weather observations and recorded scouting notes into a review queue.");
        String[] columns = {"Field", "Highest weather risk", "Risk score", "Scouting items", "Open tasks"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (FieldProfile field : FARM_FIELDS) {
            WeatherRiskAssessment risk = WeatherRiskEngine.assess(field);
            int openScouting = 0; for (PestScoutingRecord record : scoutingForField(field.fieldId)) if (!record.verifiedByAgronomist) openScouting++;
            int openTasks = 0; for (FarmTask task : tasksForField(field.fieldId)) if (task.isOpen()) openTasks++;
            model.addRow(new Object[]{field.name, risk.highestRiskLabel(), fmt(risk.highestRisk(), 0) + "%", openScouting, openTasks});
        }
        JPanel riskCard = premiumCard("FIELD RISK SUMMARY"); riskCard.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JTextArea notes = premiumTextArea();
        for (FieldProfile field : FARM_FIELDS) {
            WeatherRiskAssessment risk = WeatherRiskEngine.assess(field);
            notes.append("\n" + field.name + "\n");
            for (String factor : risk.factors) notes.append("  • " + factor + "\n");
            for (String action : risk.precautions) notes.append("  → " + action + "\n");
            for (PestScoutingRecord record : scoutingForField(field.fieldId))
                notes.append("  SCOUTING [" + record.severity + "]: " + ScoutingTriage.triageInstruction(record) + "\n");
        }
        JPanel noteCard = premiumCard("REVIEW NOTES AND PRECAUTIONS"); noteCard.add(premiumScroll(notes), BorderLayout.CENTER);
        JPanel body = premiumPanel(new GridLayout(2, 1, 0, 10)); body.add(riskCard); body.add(noteCard);
        page.add(body, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }

    static void buildScoutingTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Crop scouting", "Store observations, affected-area estimates and follow-up actions; diagnosis remains a human task.");
        String[] columns = {"Date", "Field", "Target", "Observation", "Severity", "Affected area %", "Verified"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (PestScoutingRecord record : PEST_SCOUTING_RECORDS) {
            FieldProfile field = findField(record.fieldId);
            model.addRow(new Object[]{SDF_DATE.format(new Date(record.recordedAt)),
                    field == null ? record.fieldId : field.name, record.target, record.observation,
                    record.severity, fmt(record.affectedAreaPercent, 1), record.verifiedByAgronomist ? "YES" : "NO"});
        }
        JPanel card = premiumCard("SCOUTING REGISTER"); card.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JButton add = premiumButton("＋ RECORD OBSERVATION", PREMIUM_GREEN);
        add.addActionListener(e -> showScoutingDialog());
        JButton review = premiumButton("! REVIEW QUEUE", PREMIUM_AMBER);
        review.addActionListener(e -> {
            StringBuilder text = new StringBuilder();
            for (PestScoutingRecord record : ScoutingTriage.needsReview())
                text.append(record.fieldId).append(" — ").append(record.target).append(" [")
                        .append(record.severity).append("]\n").append(ScoutingTriage.triageInstruction(record)).append("\n\n");
            JOptionPane.showMessageDialog(mainFrame, text.length() == 0 ? "No unverified moderate-or-higher records." : text.toString(),
                    "Scouting review", JOptionPane.INFORMATION_MESSAGE);
        });
        JPanel top = premiumPanel(new FlowLayout(FlowLayout.LEFT)); top.add(add); top.add(review);
        page.add(top, BorderLayout.NORTH); page.add(card, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }

    static void showScoutingDialog() {
        if (FARM_FIELDS.isEmpty()) { toast("Add a field first."); return; }
        JComboBox<String> field = new JComboBox<String>();
        for (FieldProfile item : FARM_FIELDS) field.addItem(item.fieldId + " — " + item.name);
        JTextField target = new JTextField("Leaf inspection"), observation = new JTextField();
        JComboBox<String> severity = new JComboBox<String>(PEST_SEVERITIES);
        JTextField affected = new JTextField("0");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        form.add(new JLabel("Field")); form.add(field); form.add(new JLabel("Target")); form.add(target);
        form.add(new JLabel("Observation")); form.add(observation); form.add(new JLabel("Severity")); form.add(severity);
        form.add(new JLabel("Affected area (%)")); form.add(affected);
        if (JOptionPane.showConfirmDialog(mainFrame, form, "Crop scouting observation", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String fieldId = String.valueOf(field.getSelectedItem()).split(" — ", 2)[0];
            PestScoutingRecord record = new PestScoutingRecord("SCOUT-" + System.currentTimeMillis(), fieldId,
                    target.getText(), observation.getText(), String.valueOf(severity.getSelectedItem()), Double.parseDouble(affected.getText()));
            AnalyticsResult<PestScoutingRecord> result = addScoutingRecord(record);
            toast(result.message); if (result.successful) switchPanel("Field Intelligence");
        } catch (Exception exception) { toast("Observation not saved: " + exception.getMessage()); }
    }

    static void buildEquipmentTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Equipment register", "Track asset metadata, service intervals and local booking conflicts.");
        String[] columns = {"Asset ID", "Asset", "Category", "Capacity", "Unit", "Status", "Hours since service", "Service due"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (EquipmentAsset asset : EQUIPMENT_ASSETS)
            model.addRow(new Object[]{asset.assetId, asset.name, asset.category, fmt(asset.capacity, 1), asset.capacityUnit,
                    asset.status, fmt(asset.hoursSinceService, 1), asset.serviceDue() ? "DUE" : "OK"});
        JPanel card = premiumCard("EQUIPMENT INVENTORY"); card.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JButton add = premiumButton("＋ ADD ASSET", PREMIUM_GREEN);
        JButton booking = premiumButton("▣ BOOK SELECTED ASSET", PREMIUM_ACCENT);
        add.addActionListener(e -> showAddEquipmentDialog()); booking.addActionListener(e -> showEquipmentBookingDialog());
        JPanel top = premiumPanel(new FlowLayout(FlowLayout.LEFT)); top.add(add); top.add(booking);
        page.add(top, BorderLayout.NORTH); page.add(card, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }

    static void showAddEquipmentDialog() {
        JTextField id = new JTextField("EQ-" + String.format("%03d", EQUIPMENT_ASSETS.size() + 1));
        JTextField name = new JTextField(), category = new JTextField("GENERAL"), capacity = new JTextField("1"), unit = new JTextField("unit");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        form.add(new JLabel("Asset ID")); form.add(id); form.add(new JLabel("Name")); form.add(name);
        form.add(new JLabel("Category")); form.add(category); form.add(new JLabel("Capacity")); form.add(capacity);
        form.add(new JLabel("Unit")); form.add(unit);
        if (JOptionPane.showConfirmDialog(mainFrame, form, "Add equipment asset", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            for (EquipmentAsset asset : EQUIPMENT_ASSETS) if (asset.assetId.equalsIgnoreCase(id.getText().trim())) throw new IllegalArgumentException("Asset ID already exists.");
            EquipmentAsset asset = new EquipmentAsset(id.getText(), name.getText(), category.getText(), Double.parseDouble(capacity.getText()), unit.getText());
            EQUIPMENT_ASSETS.add(asset); recordFarmAudit("CREATE", "EQUIPMENT", asset.assetId, asset.name); saveAdvancedData(); switchPanel("Field Intelligence");
        } catch (Exception exception) { toast("Asset not saved: " + exception.getMessage()); }
    }

    static void showEquipmentBookingDialog() {
        if (EQUIPMENT_ASSETS.isEmpty() || FARM_FIELDS.isEmpty()) { toast("Add at least one asset and one field first."); return; }
        JComboBox<String> asset = new JComboBox<String>(); for (EquipmentAsset item : EQUIPMENT_ASSETS) asset.addItem(item.assetId + " — " + item.name);
        JComboBox<String> field = new JComboBox<String>(); for (FieldProfile item : FARM_FIELDS) field.addItem(item.fieldId + " — " + item.name);
        JTextField start = new JTextField(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(System.currentTimeMillis() + 3600000L)));
        JTextField end = new JTextField(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(System.currentTimeMillis() + 7200000L)));
        JTextField purpose = new JTextField("Field operation");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        form.add(new JLabel("Asset")); form.add(asset); form.add(new JLabel("Field")); form.add(field);
        form.add(new JLabel("Start")); form.add(start); form.add(new JLabel("End")); form.add(end);
        form.add(new JLabel("Purpose")); form.add(purpose);
        if (JOptionPane.showConfirmDialog(mainFrame, form, "Book equipment", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String assetId = String.valueOf(asset.getSelectedItem()).split(" — ", 2)[0];
            String fieldId = String.valueOf(field.getSelectedItem()).split(" — ", 2)[0];
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            EquipmentBooking booking = new EquipmentBooking("BOOK-" + System.currentTimeMillis(), assetId, fieldId,
                    sdf.parse(start.getText()).getTime(), sdf.parse(end.getText()).getTime(), purpose.getText());
            AnalyticsResult<EquipmentBooking> result = bookEquipment(booking); toast(result.message);
            if (result.successful) switchPanel("Field Intelligence");
        } catch (Exception exception) { toast("Booking not saved: " + exception.getMessage()); }
    }

    static void buildRotationTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Crop rotation review", "Review recorded crop-family sequences and identify where more history is needed.");
        String[] columns = {"Field", "Current crop", "Crop family", "Stored seasons", "Review"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (FieldProfile field : FARM_FIELDS) {
            int count = 0; for (CropRotationRecord record : CROP_ROTATION_HISTORY) if (record.fieldId.equals(field.fieldId)) count++;
            model.addRow(new Object[]{field.name, field.cropProfile().name, field.cropProfile().category, count,
                    count == 0 ? "HISTORY NEEDED" : "REVIEW AVAILABLE"});
        }
        JPanel card = premiumCard("FIELD ROTATION STATUS"); card.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JTextArea notes = premiumTextArea();
        notes.setText("Rotation guidance is crop-, pest-, soil- and region-specific.\n"
                + "The built-in review only compares stored crop-family labels and highlights possible repetition.\n"
                + "It does not replace local extension guidance, disease history or agronomist review.\n\n"
                + "Add a season record through the rotation history management dialog when actual records are available.");
        JPanel noteCard = premiumCard("ROTATION REVIEW PRINCIPLES"); noteCard.add(premiumScroll(notes), BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER); page.add(noteCard, BorderLayout.SOUTH); p.add(page, BorderLayout.CENTER);
    }

    static void buildMarketHistoryTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Market history", "Store user-supplied commodity price observations; no live market connection is claimed.");
        String[] columns = {"Commodity", "Market", "Currency", "Price / tonne", "Date", "Source"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (MarketPricePoint point : MARKET_PRICE_HISTORY)
            model.addRow(new Object[]{point.commodity, point.market, point.currency,
                    fmt(point.pricePerTonne, 2), SDF_DATE.format(new Date(point.timestamp)), point.source});
        JPanel card = premiumCard("RECORDED PRICE OBSERVATIONS"); card.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JTextArea disclaimer = premiumTextArea(); disclaimer.setText("Prices are manually entered or imported by the user.\n"
                + "Confirm quotation date, unit, grade, location, currency and transaction terms.\n"
                + "Do not treat this table as a real-time exchange feed or financial advice.");
        JPanel note = premiumCard("DATA QUALITY"); note.add(premiumScroll(disclaimer), BorderLayout.CENTER);
        JPanel body = premiumPanel(new GridLayout(2, 1, 0, 10)); body.add(card); body.add(note);
        page.add(body, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }

    // --------------------------------------------------------------------------
    //  FEATURE CSV EXPORTS: preserve units, source context and explicit headings
    // --------------------------------------------------------------------------

    static void exportTaskCsv(File destination) throws IOException {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(destination), StandardCharsets.UTF_8))) {
            out.println("task_id,field_id,title,category,priority,status,due_epoch_ms,estimated_minutes,assigned_to,notes");
            for (FarmTask task : FARM_TASKS)
                out.println(csvEscape(task.taskId) + "," + csvEscape(task.fieldId) + "," + csvEscape(task.title) + ","
                        + csvEscape(task.category) + "," + csvEscape(task.priority) + "," + csvEscape(task.status) + ","
                        + task.dueAt + "," + task.estimatedMinutes + "," + csvEscape(task.assignedTo) + "," + csvEscape(task.notes));
        }
    }

    static void exportHarvestCsv(File destination) throws IOException {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(destination), StandardCharsets.UTF_8))) {
            out.println("harvest_id,field_id,crop_code,harvest_epoch_ms,mass_kg,area_ha,yield_kg_per_ha,yield_t_per_ha");
            for (HarvestRecord record : HARVEST_RECORDS)
                out.println(csvEscape(record.harvestId) + "," + csvEscape(record.fieldId) + "," + csvEscape(record.cropCode) + ","
                        + record.harvestDate + "," + fmt(record.harvestedMassKg, 3) + "," + fmt(record.harvestedAreaHectares, 4) + ","
                        + fmt(record.yieldKgPerHectare(), 3) + "," + fmt(record.yieldTonnesPerHectare(), 4));
        }
    }

    static void exportAuditCsv(File destination) throws IOException {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(destination), StandardCharsets.UTF_8))) {
            out.println("timestamp_epoch_ms,actor,action,entity_type,entity_id,details");
            for (FarmAuditEntry entry : FARM_AUDIT_TRAIL)
                out.println(entry.timestamp + "," + csvEscape(entry.actor) + "," + csvEscape(entry.action) + ","
                        + csvEscape(entry.entityType) + "," + csvEscape(entry.entityId) + "," + csvEscape(entry.details));
        }
    }

    static void chooseFeatureExport(String type) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("farmsat_" + type.toLowerCase(Locale.ROOT) + ".csv"));
        if (chooser.showSaveDialog(mainFrame) != JFileChooser.APPROVE_OPTION) return;
        try {
            if ("tasks".equals(type)) exportTaskCsv(chooser.getSelectedFile());
            else if ("harvest".equals(type)) exportHarvestCsv(chooser.getSelectedFile());
            else if ("audit".equals(type)) exportAuditCsv(chooser.getSelectedFile());
            toast("Exported " + chooser.getSelectedFile().getName());
        } catch (IOException exception) { toast("Export failed: " + exception.getMessage()); }
    }

    // --------------------------------------------------------------------------
    //  DATA INTEGRITY: validate cross references after loading saved records
    // --------------------------------------------------------------------------

    static ArrayList<String> validateAdvancedWorkspace() {
        ArrayList<String> issues = new ArrayList<String>();
        HashSet<String> fieldIds = new HashSet<String>();
        for (FieldProfile field : FARM_FIELDS) {
            if (field == null) { issues.add("Null field record found."); continue; }
            if (!fieldIds.add(field.fieldId.toUpperCase(Locale.ROOT))) issues.add("Duplicate field ID: " + field.fieldId);
            if (!Double.isFinite(field.areaHectares) || field.areaHectares <= 0) issues.add("Invalid area on " + field.fieldId);
        }
        for (SoilSample sample : SOIL_SAMPLES) if (!fieldIds.contains(sample.fieldId.toUpperCase(Locale.ROOT))) issues.add("Soil sample references missing field: " + sample.sampleId);
        for (SensorReading reading : SENSOR_HISTORY) if (!fieldIds.contains(reading.fieldId.toUpperCase(Locale.ROOT))) issues.add("Sensor reading references missing field: " + reading.fieldId);
        for (SatelliteObservation reading : SATELLITE_HISTORY) if (!fieldIds.contains(reading.fieldId.toUpperCase(Locale.ROOT))) issues.add("Satellite observation references missing field: " + reading.fieldId);
        for (FarmTask task : FARM_TASKS) if (!fieldIds.contains(task.fieldId.toUpperCase(Locale.ROOT))) issues.add("Task references missing field: " + task.taskId);
        for (HarvestRecord record : HARVEST_RECORDS) if (!fieldIds.contains(record.fieldId.toUpperCase(Locale.ROOT))) issues.add("Harvest references missing field: " + record.harvestId);
        return issues;
    }

    static void showWorkspaceIntegrityReport() {
        ArrayList<String> issues = validateAdvancedWorkspace();
        StringBuilder report = new StringBuilder("FARMSAT WORKSPACE INTEGRITY\n\n");
        report.append("Fields: ").append(FARM_FIELDS.size()).append('\n');
        report.append("Soil samples: ").append(SOIL_SAMPLES.size()).append('\n');
        report.append("Weather records: ").append(WEATHER_HISTORY.size()).append('\n');
        report.append("Satellite records: ").append(SATELLITE_HISTORY.size()).append('\n');
        report.append("Sensor readings: ").append(SENSOR_HISTORY.size()).append('\n');
        report.append("Tasks: ").append(FARM_TASKS.size()).append('\n');
        report.append("Harvest records: ").append(HARVEST_RECORDS.size()).append('\n');
        report.append("Integrity findings: ").append(issues.size()).append("\n\n");
        if (issues.isEmpty()) report.append("No cross-reference issues were found in the checked records.");
        else for (String issue : issues) report.append("• ").append(issue).append('\n');
        report.append("\nThis check validates stored references and basic ranges; it is not a full agronomic audit.");
        JTextArea text = premiumTextArea(); text.setText(report.toString()); text.setCaretPosition(0);
        JOptionPane.showMessageDialog(mainFrame, premiumScroll(text), "Workspace integrity", JOptionPane.INFORMATION_MESSAGE);
    }



    // ╔══════════════════════════════════════════════════════════════════════════╗
    // ║             FARM OPERATIONS CALCULATORS AND SEASONAL PLANNING             ║
    // ║      Transparent arithmetic helpers for planning and record keeping      ║
    // ╚══════════════════════════════════════════════════════════════════════════╝

    /**
     * A planting plan is a calculation record. It does not certify seed quality,
     * germination, local sowing legality or the suitability of a planting date.
     */
    static class PlantingPlan implements Serializable {
        private static final long serialVersionUID = 1L;
        String planId;
        String fieldId;
        String cropCode;
        long plannedDate;
        double targetPlantsPerHectare;
        double germinationPercent;
        double fieldAreaHa;
        double seedMassKg;
        double thousandSeedMassGrams;
        double rowSpacingCm;
        double inRowSpacingCm;
        String notes;

        PlantingPlan(String id, String fieldId, String cropCode, double area,
                     double targetPlantsPerHectare, double germinationPercent,
                     double thousandSeedMassGrams) {
            this.planId = requireText(id, "Planting plan ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.cropCode = requireText(cropCode, "Crop code");
            this.fieldAreaHa = requireNonNegative(area, "Field area");
            this.targetPlantsPerHectare = requireNonNegative(targetPlantsPerHectare, "Plant population");
            this.germinationPercent = requireRange(germinationPercent, 1, 100, "Germination percentage");
            this.thousandSeedMassGrams = requireNonNegative(thousandSeedMassGrams, "Thousand-seed mass");
            this.plannedDate = System.currentTimeMillis();
            this.seedMassKg = PlantingMath.requiredSeedMassKg(area, targetPlantsPerHectare,
                    germinationPercent, thousandSeedMassGrams);
            this.rowSpacingCm = 30.0;
            this.inRowSpacingCm = 10.0;
            this.notes = "Calculation estimate; verify with seed supplier and local crop guidance.";
        }
    }

    static class PlantingMath {
        static double viableSeedFraction(double germinationPercent) {
            return clamp(requireRange(germinationPercent, 1, 100, "Germination percentage") / 100.0, .01, 1.0);
        }
        static double requiredSeedCount(double areaHa, double plantsPerHa, double germinationPercent) {
            requireNonNegative(areaHa, "Area");
            requireNonNegative(plantsPerHa, "Plant population");
            return areaHa * plantsPerHa / viableSeedFraction(germinationPercent);
        }
        static double requiredSeedMassKg(double areaHa, double plantsPerHa,
                                         double germinationPercent, double thousandSeedMassGrams) {
            requireNonNegative(thousandSeedMassGrams, "Thousand-seed mass");
            double seedCount = requiredSeedCount(areaHa, plantsPerHa, germinationPercent);
            return seedCount * thousandSeedMassGrams / 1000000.0;
        }
        static double plantsPerHectareFromSpacing(double rowSpacingCm, double inRowSpacingCm) {
            requireRange(rowSpacingCm, .1, 500, "Row spacing");
            requireRange(inRowSpacingCm, .1, 500, "In-row spacing");
            double areaPerPlantM2 = rowSpacingCm / 100.0 * inRowSpacingCm / 100.0;
            return 10000.0 / areaPerPlantM2;
        }
        static double rowLengthMetres(double areaHa, double rowSpacingMetres) {
            requireNonNegative(areaHa, "Area");
            requireRange(rowSpacingMetres, .01, 20, "Row spacing");
            return areaHa * 10000.0 / rowSpacingMetres;
        }
        static double seedRateKgHa(double seedMassKg, double areaHa) {
            requireNonNegative(seedMassKg, "Seed mass");
            if (areaHa <= 0) throw new IllegalArgumentException("Area must be positive.");
            return seedMassKg / areaHa;
        }
    }

    /** A simple cost line for a crop enterprise budget. */
    static class CropCostEntry implements Serializable {
        private static final long serialVersionUID = 1L;
        String category;
        String description;
        double quantity;
        String unit;
        double unitCost;
        CropCostEntry(String category, String description, double quantity, String unit, double unitCost) {
            this.category = requireText(category, "Cost category");
            this.description = requireText(description, "Cost description");
            this.quantity = requireNonNegative(quantity, "Cost quantity");
            this.unit = requireText(unit, "Cost unit");
            this.unitCost = requireNonNegative(unitCost, "Unit cost");
        }
        double totalCost() { return quantity * unitCost; }
    }

    /** Crop enterprise budget with clearly separated assumptions and entered costs. */
    static class CropBudget implements Serializable {
        private static final long serialVersionUID = 1L;
        String budgetId;
        String fieldId;
        String cropCode;
        String currency;
        double expectedYieldKgHa;
        double expectedPricePerKg;
        double areaHa;
        ArrayList<CropCostEntry> costs = new ArrayList<CropCostEntry>();
        String sourceNote;
        long createdAt;
        CropBudget(String id, String fieldId, String cropCode, String currency,
                   double areaHa, double expectedYieldKgHa, double expectedPricePerKg) {
            this.budgetId = requireText(id, "Budget ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.cropCode = requireText(cropCode, "Crop code");
            this.currency = requireText(currency, "Currency");
            this.areaHa = requireNonNegative(areaHa, "Area");
            this.expectedYieldKgHa = requireNonNegative(expectedYieldKgHa, "Expected yield");
            this.expectedPricePerKg = requireNonNegative(expectedPricePerKg, "Expected price");
            this.sourceNote = "USER ENTERED ESTIMATES — NOT A PRICE OR YIELD GUARANTEE";
            this.createdAt = System.currentTimeMillis();
        }
        void addCost(CropCostEntry entry) { if (entry != null) costs.add(entry); }
        double variableCost() { double total = 0; for (CropCostEntry entry : costs) total += entry.totalCost(); return total; }
        double expectedRevenue() { return areaHa * expectedYieldKgHa * expectedPricePerKg; }
        double grossMargin() { return expectedRevenue() - variableCost(); }
        double costPerHectare() { return safeDivide(variableCost(), areaHa, 0); }
        double marginPerHectare() { return safeDivide(grossMargin(), areaHa, 0); }
        double breakEvenPricePerKg() {
            double expectedProduction = areaHa * expectedYieldKgHa;
            return safeDivide(variableCost(), expectedProduction, 0);
        }
        double breakEvenYieldKgHa() {
            double totalRevenueRequiredPerArea = safeDivide(variableCost(), areaHa, 0);
            return safeDivide(totalRevenueRequiredPerArea, expectedPricePerKg, 0);
        }
        double returnOnVariableCostPercent() {
            return variableCost() <= 0 ? 0 : grossMargin() / variableCost() * 100.0;
        }
    }

    static final ArrayList<CropBudget> CROP_BUDGETS = new ArrayList<CropBudget>();

    static class FarmEconomics {
        static ArrayList<String> budgetReview(CropBudget budget) {
            ArrayList<String> notes = new ArrayList<String>();
            if (budget == null) { notes.add("No budget selected."); return notes; }
            if (budget.areaHa <= 0) notes.add("Area must be greater than zero before comparing per-hectare values.");
            if (budget.expectedYieldKgHa <= 0) notes.add("Expected yield is zero; revenue projection is therefore zero.");
            if (budget.expectedPricePerKg <= 0) notes.add("Expected sale price is zero; break-even price cannot be interpreted.");
            if (budget.costs.isEmpty()) notes.add("No variable cost entries have been added.");
            notes.add("Revenue is calculated from user-entered expected yield and price assumptions.");
            notes.add("The budget excludes any cost category not entered by the user, including financing and opportunity cost.");
            notes.add("Use local quotations, historical records and scenario ranges before making financial decisions.");
            return notes;
        }
        static double contributionMarginPerKg(CropBudget budget) {
            if (budget == null || budget.areaHa <= 0 || budget.expectedYieldKgHa <= 0) return 0;
            double costPerKg = budget.variableCost() / (budget.areaHa * budget.expectedYieldKgHa);
            return budget.expectedPricePerKg - costPerKg;
        }
        static String scenarioLabel(double margin) {
            return margin > 0 ? "POSITIVE CONTRIBUTION UNDER ENTERED ASSUMPTIONS"
                    : margin < 0 ? "NEGATIVE CONTRIBUTION UNDER ENTERED ASSUMPTIONS"
                    : "BREAK-EVEN UNDER ENTERED ASSUMPTIONS";
        }
    }

    /** A storage lot record for harvested produce. */
    static class StorageBatch implements Serializable {
        private static final long serialVersionUID = 1L;
        String batchId;
        String fieldId;
        String cropCode;
        long storedAt;
        double massKg;
        double moisturePercent;
        double temperatureC;
        double relativeHumidityPercent;
        String storageType;
        String qualityStatus;
        String notes;
        StorageBatch(String id, String fieldId, String cropCode, double massKg,
                     double moisturePercent, double temperatureC, double humidity, String storageType) {
            this.batchId = requireText(id, "Batch ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.cropCode = requireText(cropCode, "Crop code");
            this.massKg = requireNonNegative(massKg, "Storage mass");
            this.moisturePercent = requireRange(moisturePercent, 0, 100, "Moisture");
            this.temperatureC = requireRange(temperatureC, -40, 80, "Storage temperature");
            this.relativeHumidityPercent = requireRange(humidity, 0, 100, "Relative humidity");
            this.storageType = requireText(storageType, "Storage type");
            this.qualityStatus = "UNASSESSED";
            this.storedAt = System.currentTimeMillis();
            this.notes = "";
        }
    }

    static final ArrayList<StorageBatch> STORAGE_BATCHES = new ArrayList<StorageBatch>();

    static class StorageAnalytics {
        static ArrayList<String> review(StorageBatch batch) {
            ArrayList<String> findings = new ArrayList<String>();
            if (batch == null) { findings.add("No storage batch selected."); return findings; }
            if (batch.moisturePercent >= 18) findings.add("Moisture is high for many dry-grain storage contexts; verify crop-specific safe storage limits.");
            else findings.add("Moisture is below the broad 18% screening marker; this does not certify safe storage.");
            if (batch.temperatureC > 25) findings.add("Warm storage conditions can accelerate deterioration for many commodities.");
            if (batch.relativeHumidityPercent > 70) findings.add("High relative humidity may increase moisture migration and spoilage risk.");
            if (findings.isEmpty()) findings.add("No basic screening threshold was crossed.");
            findings.add("Storage thresholds vary by crop, intended storage duration, pests, aeration and local standards.");
            findings.add("Use a calibrated moisture meter and commodity-specific post-harvest advice.");
            return findings;
        }
        static double lossMassKg(double startingMassKg, double lossPercent) {
            requireNonNegative(startingMassKg, "Starting mass");
            requireRange(lossPercent, 0, 100, "Loss percentage");
            return startingMassKg * lossPercent / 100.0;
        }
        static double remainingMassKg(double startingMassKg, double lossPercent) {
            return Math.max(0, startingMassKg - lossMassKg(startingMassKg, lossPercent));
        }
    }

    /** Pump metadata used only for approximate hydraulic/electricity estimates. */
    static class WaterPumpProfile implements Serializable {
        private static final long serialVersionUID = 1L;
        String pumpId;
        String name;
        double flowLitresMinute;
        double totalDynamicHeadMetres;
        double pumpEfficiencyPercent;
        double motorEfficiencyPercent;
        double electricityCostPerKwh;
        String energyUnit;
        WaterPumpProfile(String id, String name, double flow, double head,
                         double pumpEfficiency, double motorEfficiency, double tariff) {
            this.pumpId = requireText(id, "Pump ID");
            this.name = requireText(name, "Pump name");
            this.flowLitresMinute = requireNonNegative(flow, "Flow");
            this.totalDynamicHeadMetres = requireNonNegative(head, "Head");
            this.pumpEfficiencyPercent = requireRange(pumpEfficiency, 1, 100, "Pump efficiency");
            this.motorEfficiencyPercent = requireRange(motorEfficiency, 1, 100, "Motor efficiency");
            this.electricityCostPerKwh = requireNonNegative(tariff, "Electricity tariff");
            this.energyUnit = "kWh";
        }
    }

    static final ArrayList<WaterPumpProfile> WATER_PUMPS = new ArrayList<WaterPumpProfile>();

    static class PumpAnalytics {
        static double hydraulicPowerKw(double flowLitresMinute, double headMetres) {
            requireNonNegative(flowLitresMinute, "Flow"); requireNonNegative(headMetres, "Head");
            double flowM3Second = flowLitresMinute / 60000.0;
            return 1000.0 * 9.80665 * flowM3Second * headMetres / 1000.0;
        }
        static double electricalInputKw(WaterPumpProfile pump) {
            if (pump == null) return 0;
            double combinedEfficiency = pump.pumpEfficiencyPercent / 100.0 * pump.motorEfficiencyPercent / 100.0;
            return safeDivide(hydraulicPowerKw(pump.flowLitresMinute, pump.totalDynamicHeadMetres), combinedEfficiency, 0);
        }
        static double pumpingEnergyKwh(WaterPumpProfile pump, double runtimeHours) {
            requireNonNegative(runtimeHours, "Runtime");
            return electricalInputKw(pump) * runtimeHours;
        }
        static double estimatedEnergyCost(WaterPumpProfile pump, double runtimeHours) {
            return pumpingEnergyKwh(pump, runtimeHours) * (pump == null ? 0 : pump.electricityCostPerKwh);
        }
        static double waterDeliveredM3(WaterPumpProfile pump, double runtimeHours) {
            if (pump == null) return 0;
            requireNonNegative(runtimeHours, "Runtime");
            return pump.flowLitresMinute * 60.0 * runtimeHours / 1000.0;
        }
        static ArrayList<String> assumptions(WaterPumpProfile pump) {
            ArrayList<String> items = new ArrayList<String>();
            items.add("Flow and head are treated as constant across the run.");
            items.add("Pump and motor efficiencies are user-entered estimates.");
            items.add("Actual performance changes with pump curve, pipe friction, voltage, wear and operating point.");
            items.add("Use measured flow, pressure and electrical input for engineering decisions.");
            return items;
        }
    }

    /** A crop-protection mixture calculation record; always defer dose to product label. */
    static class SprayMixPlan implements Serializable {
        private static final long serialVersionUID = 1L;
        String planId;
        String fieldId;
        double areaHa;
        double labelRatePerHa;
        String labelRateUnit;
        double carrierWaterLitresHa;
        double totalProduct;
        double totalCarrierWaterLitres;
        String productLabelReference;
        String status;
        SprayMixPlan(String id, String fieldId, double area, double labelRate,
                     String rateUnit, double carrierWater, String labelReference) {
            this.planId = requireText(id, "Spray plan ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.areaHa = requireNonNegative(area, "Area");
            this.labelRatePerHa = requireNonNegative(labelRate, "Label rate");
            this.labelRateUnit = requireText(rateUnit, "Rate unit");
            this.carrierWaterLitresHa = requireNonNegative(carrierWater, "Carrier water rate");
            this.productLabelReference = requireText(labelReference, "Product label reference");
            this.totalProduct = area * labelRate;
            this.totalCarrierWaterLitres = area * carrierWater;
            this.status = "CALCULATED — LABEL CHECK REQUIRED";
        }
    }

    static class SprayMath {
        static double totalProduct(double areaHa, double labelRatePerHa) {
            requireNonNegative(areaHa, "Area"); requireNonNegative(labelRatePerHa, "Label rate");
            return areaHa * labelRatePerHa;
        }
        static double carrierVolumeLitres(double areaHa, double litresPerHa) {
            requireNonNegative(areaHa, "Area"); requireNonNegative(litresPerHa, "Carrier volume");
            return areaHa * litresPerHa;
        }
        static double areaCoveredHa(double tankVolumeLitres, double carrierRateLitresHa) {
            requireNonNegative(tankVolumeLitres, "Tank volume");
            if (carrierRateLitresHa <= 0) throw new IllegalArgumentException("Carrier rate must be positive.");
            return tankVolumeLitres / carrierRateLitresHa;
        }
        static ArrayList<String> mandatoryChecks() {
            ArrayList<String> checks = new ArrayList<String>();
            checks.add("Use the exact registered product label and crop-specific authorised use.");
            checks.add("Confirm active ingredient, formulation, unit, rate basis and concentration.");
            checks.add("Check local registration, pre-harvest interval, re-entry interval and maximum applications.");
            checks.add("Use required personal protective equipment and environmental safeguards.");
            checks.add("Check weather, drift risk, buffer zones, pollinator restrictions and water protection rules.");
            checks.add("Do not use this calculator to invent or recommend a dose.");
            return checks;
        }
    }

    /** A visual/manual inspection record, separate from pest scouting severity. */
    static class FieldInspection implements Serializable {
        private static final long serialVersionUID = 1L;
        String inspectionId;
        String fieldId;
        long inspectedAt;
        String inspector;
        String cropStage;
        double standUniformityScore;
        double weedPressureScore;
        double drainageScore;
        double canopyCoveragePercent;
        String narrative;
        ArrayList<String> followUps = new ArrayList<String>();
        FieldInspection(String id, String fieldId, String inspector) {
            this.inspectionId = requireText(id, "Inspection ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.inspector = requireText(inspector, "Inspector");
            this.inspectedAt = System.currentTimeMillis();
            this.cropStage = "NOT RECORDED";
            this.standUniformityScore = 0;
            this.weedPressureScore = 0;
            this.drainageScore = 0;
            this.canopyCoveragePercent = 0;
            this.narrative = "";
        }
    }

    static final ArrayList<FieldInspection> FIELD_INSPECTIONS = new ArrayList<FieldInspection>();

    static class InspectionAnalytics {
        static double conditionScore(FieldInspection inspection) {
            if (inspection == null) return 0;
            double weeds = 100.0 - inspection.weedPressureScore;
            return clamp(inspection.standUniformityScore * .35 + weeds * .20
                    + inspection.drainageScore * .25 + inspection.canopyCoveragePercent * .20, 0, 100);
        }
        static ArrayList<String> review(FieldInspection inspection) {
            ArrayList<String> notes = new ArrayList<String>();
            if (inspection == null) { notes.add("No inspection selected."); return notes; }
            if (inspection.standUniformityScore < 50) notes.add("Review emergence and plant stand uniformity.");
            if (inspection.weedPressureScore > 60) notes.add("Review weed pressure and local integrated weed management guidance.");
            if (inspection.drainageScore < 40) notes.add("Inspect waterlogging, field slope and drainage outlets.");
            if (inspection.canopyCoveragePercent < 30) notes.add("Check whether low canopy cover is expected for the current crop stage.");
            if (notes.isEmpty()) notes.add("No screening trigger was identified from the entered ratings.");
            notes.add("Inspection scores are subjective field observations and should be consistently calibrated by the team.");
            return notes;
        }
    }

    /** Season event used for crop calendar reminders. */
    static class FarmCalendarEvent implements Serializable {
        private static final long serialVersionUID = 1L;
        String eventId;
        String fieldId;
        String title;
        String category;
        long eventAt;
        String status;
        String details;
        FarmCalendarEvent(String id, String fieldId, String title, String category, long eventAt) {
            this.eventId = requireText(id, "Event ID");
            this.fieldId = requireText(fieldId, "Field ID");
            this.title = requireText(title, "Event title");
            this.category = requireText(category, "Event category");
            this.eventAt = eventAt;
            this.status = "PLANNED";
            this.details = "";
        }
    }

    static final ArrayList<FarmCalendarEvent> FARM_CALENDAR = new ArrayList<FarmCalendarEvent>();

    static class CropCalendarEngine {
        static ArrayList<FarmCalendarEvent> suggestedEvents(FieldProfile field) {
            ArrayList<FarmCalendarEvent> events = new ArrayList<FarmCalendarEvent>();
            if (field == null) return events;
            CropProfile crop = field.cropProfile();
            long day = 86400000L;
            events.add(new FarmCalendarEvent("CAL-" + field.fieldId + "-01", field.fieldId,
                    "Early establishment check", "SCOUTING", field.plantingDate + Math.round(crop.maturityDays * .12) * day));
            events.add(new FarmCalendarEvent("CAL-" + field.fieldId + "-02", field.fieldId,
                    "Vegetative growth review", "SCOUTING", field.plantingDate + Math.round(crop.maturityDays * .38) * day));
            events.add(new FarmCalendarEvent("CAL-" + field.fieldId + "-03", field.fieldId,
                    "Reproductive-stage review", "SCOUTING", field.plantingDate + Math.round(crop.maturityDays * .65) * day));
            events.add(new FarmCalendarEvent("CAL-" + field.fieldId + "-04", field.fieldId,
                    "Harvest readiness check", "HARVEST", field.plantingDate + Math.round(crop.maturityDays * .90) * day));
            return events;
        }
        static ArrayList<FarmCalendarEvent> upcoming(long from, long to) {
            ArrayList<FarmCalendarEvent> result = new ArrayList<FarmCalendarEvent>();
            for (FarmCalendarEvent event : FARM_CALENDAR)
                if (event.eventAt >= from && event.eventAt <= to && "PLANNED".equals(event.status)) result.add(event);
            Collections.sort(result, Comparator.comparingLong(e -> e.eventAt));
            return result;
        }
    }

    /** Compact summary record for the field overview and export functions. */
    static class FarmPerformanceSummary {
        final int activeFieldCount;
        final double totalAreaHa;
        final double averageCropHealth;
        final int highPriorityAlerts;
        final int overdueTasks;
        final int harvestRecords;
        final boolean demoData;
        FarmPerformanceSummary(int fields, double area, double health, int alerts,
                               int overdue, int harvests, boolean demo) {
            this.activeFieldCount = fields; this.totalAreaHa = area; this.averageCropHealth = health;
            this.highPriorityAlerts = alerts; this.overdueTasks = overdue;
            this.harvestRecords = harvests; this.demoData = demo;
        }
    }

    static FarmPerformanceSummary buildFarmPerformanceSummary() {
        int fields = 0, alerts = 0;
        double area = 0, health = 0; int healthCount = 0;
        for (FieldProfile field : FARM_FIELDS) if (!"ARCHIVED".equalsIgnoreCase(field.status)) {
            fields++; area += field.areaHectares;
            CropInsight insight = CropAnalytics.analyse(field);
            if (insight != null) { health += insight.healthScore; healthCount++; }
        }
        for (FarmAlert alert : FARM_ALERTS)
            if ("HIGH".equalsIgnoreCase(alert.severity) || "CRITICAL".equalsIgnoreCase(alert.severity)) alerts++;
        return new FarmPerformanceSummary(fields, area, healthCount == 0 ? 0 : health / healthCount,
                alerts, overdueTasks(System.currentTimeMillis()).size(), HARVEST_RECORDS.size(), ADVANCED_DATA_IS_DEMO);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  PERSISTENCE EXTENSION — include seasonal operations records in snapshots
    // ═══════════════════════════════════════════════════════════════════════════

    static void persistOperationsRecords(AdvancedDataStore store) {
        store.cropBudgets = new ArrayList<CropBudget>(CROP_BUDGETS);
        store.storageBatches = new ArrayList<StorageBatch>(STORAGE_BATCHES);
        store.waterPumps = new ArrayList<WaterPumpProfile>(WATER_PUMPS);
        store.inspections = new ArrayList<FieldInspection>(FIELD_INSPECTIONS);
        store.calendar = new ArrayList<FarmCalendarEvent>(FARM_CALENDAR);
    }

    static void restoreOperationsRecords(AdvancedDataStore store) {
        if (store.cropBudgets != null) { CROP_BUDGETS.clear(); CROP_BUDGETS.addAll(store.cropBudgets); }
        if (store.storageBatches != null) { STORAGE_BATCHES.clear(); STORAGE_BATCHES.addAll(store.storageBatches); }
        if (store.waterPumps != null) { WATER_PUMPS.clear(); WATER_PUMPS.addAll(store.waterPumps); }
        if (store.inspections != null) { FIELD_INSPECTIONS.clear(); FIELD_INSPECTIONS.addAll(store.inspections); }
        if (store.calendar != null) { FARM_CALENDAR.clear(); FARM_CALENDAR.addAll(store.calendar); }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  OPERATIONS UI — PLANTING RATE, CROP BUDGET, STORAGE AND WATER POWER
    // ═══════════════════════════════════════════════════════════════════════════

    static void buildPlantingCalculatorTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Planting and seed-rate calculator", "Calculate seed quantities from target plant population, germination and thousand-seed mass.");
        JPanel input = premiumCard("PLANTING ASSUMPTIONS");
        JTextField area = new JTextField("1.00"), population = new JTextField("250000"), germination = new JTextField("90"), thousand = new JTextField("42");
        JTextArea output = premiumTextArea();
        JButton calculate = premiumButton("CALCULATE SEED REQUIREMENT", PREMIUM_GREEN);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7)); form.setOpaque(false);
        form.add(new JLabel("Field area (ha)")); form.add(area); form.add(new JLabel("Target plants/ha")); form.add(population);
        form.add(new JLabel("Germination (%)")); form.add(germination); form.add(new JLabel("Thousand-seed mass (g)")); form.add(thousand);
        calculate.addActionListener(e -> {
            try {
                double a = Double.parseDouble(area.getText()), pop = Double.parseDouble(population.getText());
                double g = Double.parseDouble(germination.getText()), t = Double.parseDouble(thousand.getText());
                double count = PlantingMath.requiredSeedCount(a, pop, g);
                double mass = PlantingMath.requiredSeedMassKg(a, pop, g, t);
                output.setText("ESTIMATED SEED REQUIREMENT\n\n"
                        + "Target viable plants: " + DF0.format(a * pop) + "\n"
                        + "Seed count before germination adjustment: " + DF0.format(count) + "\n"
                        + "Estimated seed mass: " + DF2.format(mass) + " kg\n"
                        + "Seed rate: " + DF2.format(PlantingMath.seedRateKgHa(mass, a)) + " kg/ha\n\n"
                        + "Assumptions: uniform placement, stated germination and stated thousand-seed mass.\n"
                        + "Adjust only using crop-specific recommendations and supplier test results.");
            } catch (Exception exception) { output.setText("Input error: " + exception.getMessage()); }
        });
        input.add(form, BorderLayout.CENTER); input.add(calculate, BorderLayout.SOUTH);
        JPanel result = premiumCard("CALCULATION OUTPUT"); result.add(premiumScroll(output), BorderLayout.CENTER);
        JPanel body = premiumPanel(new GridLayout(1, 2, 10, 0)); body.add(input); body.add(result);
        page.add(body, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }

    static void buildBudgetTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Crop enterprise budget", "Compare user-entered cost, yield and price assumptions; no live market price is supplied.");
        String[] columns = {"Budget", "Field", "Crop", "Currency", "Area (ha)", "Revenue", "Costs", "Gross margin", "Scenario"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (CropBudget budget : CROP_BUDGETS)
            model.addRow(new Object[]{budget.budgetId, budget.fieldId, budget.cropCode, budget.currency,
                    fmt(budget.areaHa, 2), fmt(budget.expectedRevenue(), 2), fmt(budget.variableCost(), 2),
                    fmt(budget.grossMargin(), 2), FarmEconomics.scenarioLabel(budget.grossMargin())});
        JPanel card = premiumCard("CROP BUDGETS"); card.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JButton addBudget = premiumButton("＋ CREATE BUDGET", PREMIUM_GREEN);
        JButton exportBudget = premiumButton("↓ EXPORT TASKS / HARVEST", PREMIUM_ACCENT);
        addBudget.addActionListener(e -> showBudgetDialog());
        exportBudget.addActionListener(e -> {
            Object[] choices = {"Tasks CSV", "Harvest CSV", "Cancel"};
            int choice = JOptionPane.showOptionDialog(mainFrame, "Choose an export.", "Export records",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);
            if (choice == 0) chooseFeatureExport("tasks"); else if (choice == 1) chooseFeatureExport("harvest");
        });
        JPanel top = premiumPanel(new FlowLayout(FlowLayout.LEFT)); top.add(addBudget); top.add(exportBudget);
        JTextArea note = premiumTextArea(); note.setText("A crop budget is only as complete as its cost lines.\n"
                + "Include land, labour, machinery, irrigation, inputs, finance, post-harvest, transport and overheads where applicable.\n"
                + "The current budget model totals the variable costs entered in this record.\n"
                + "Use scenario ranges rather than treating one expected yield or price as certain.");
        JPanel guidance = premiumCard("BUDGET CHECKLIST"); guidance.add(premiumScroll(note), BorderLayout.CENTER);
        JPanel body = premiumPanel(new GridLayout(2, 1, 0, 10)); body.add(card); body.add(guidance);
        page.add(top, BorderLayout.NORTH); page.add(body, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }

    static void buildStorageTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Post-harvest storage", "Track batch mass and storage observations with cautious screening notes.");
        String[] columns = {"Batch", "Field", "Crop", "Mass (kg)", "Moisture %", "Temperature °C", "RH %", "Storage type"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (StorageBatch batch : STORAGE_BATCHES)
            model.addRow(new Object[]{batch.batchId, batch.fieldId, batch.cropCode, fmt(batch.massKg, 1),
                    fmt(batch.moisturePercent, 1), fmt(batch.temperatureC, 1), fmt(batch.relativeHumidityPercent, 1), batch.storageType});
        JPanel card = premiumCard("STORED BATCHES"); card.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JTextArea notes = premiumTextArea();
        for (StorageBatch batch : STORAGE_BATCHES) {
            notes.append(batch.batchId + " — " + batch.cropCode + "\n");
            for (String line : StorageAnalytics.review(batch)) notes.append("  • " + line + "\n");
            notes.append("\n");
        }
        if (STORAGE_BATCHES.isEmpty()) notes.setText("No stored batches have been entered.");
        JPanel noteCard = premiumCard("STORAGE SCREENING"); noteCard.add(premiumScroll(notes), BorderLayout.CENTER);
        JButton addBatch = premiumButton("＋ ADD STORAGE BATCH", PREMIUM_GREEN);
        addBatch.addActionListener(e -> showStorageBatchDialog());
        JPanel top = premiumPanel(new FlowLayout(FlowLayout.LEFT)); top.add(addBatch);
        JPanel body = premiumPanel(new GridLayout(2, 1, 0, 10)); body.add(card); body.add(noteCard);
        page.add(top, BorderLayout.NORTH); page.add(body, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }

    static void buildWaterPowerTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Water and pump energy", "Estimate delivered water, electrical energy and operating cost from entered pump specifications.");
        String[] columns = {"Pump", "Flow L/min", "Head m", "Combined efficiency", "Input kW", "Water per hour m³"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (WaterPumpProfile pump : WATER_PUMPS)
            model.addRow(new Object[]{pump.name, fmt(pump.flowLitresMinute, 1), fmt(pump.totalDynamicHeadMetres, 1),
                    fmt(pump.pumpEfficiencyPercent * pump.motorEfficiencyPercent / 100.0, 1) + "%",
                    fmt(PumpAnalytics.electricalInputKw(pump), 2), fmt(PumpAnalytics.waterDeliveredM3(pump, 1), 2)});
        JPanel card = premiumCard("REGISTERED PUMPS"); card.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JTextArea caution = premiumTextArea(); caution.setText("Hydraulic energy estimate uses Q × H × density × gravity.\n"
                + "Electrical input is estimated by dividing hydraulic power by the entered combined efficiencies.\n"
                + "It does not model a pump curve, static/dynamic head changes, pipe friction, variable speed drives or power factor.\n"
                + "Use a qualified engineer and measured pump data for design and procurement decisions.");
        JPanel note = premiumCard("ENGINEERING ASSUMPTIONS"); note.add(premiumScroll(caution), BorderLayout.CENTER);
        JButton addPump = premiumButton("＋ ADD PUMP PROFILE", PREMIUM_GREEN);
        addPump.addActionListener(e -> showPumpDialog());
        JPanel top = premiumPanel(new FlowLayout(FlowLayout.LEFT)); top.add(addPump);
        JPanel body = premiumPanel(new GridLayout(2, 1, 0, 10)); body.add(card); body.add(note);
        page.add(top, BorderLayout.NORTH); page.add(body, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }

    static void seedOperationsDemoDataIfEmpty() {
        if (WATER_PUMPS.isEmpty()) {
            WATER_PUMPS.add(new WaterPumpProfile("PUMP-DEMO-01", "Demonstration irrigation pump", 35, 18, 68, 90, 0.30));
        }
    }


    // ═══════════════════════════════════════════════════════════════════════════
    //  OPERATIONS ENTRY DIALOGS — CREATE RECORDS WITH VALIDATION AT THE BOUNDARY
    // ═══════════════════════════════════════════════════════════════════════════

    static void showBudgetDialog() {
        if (FARM_FIELDS.isEmpty()) { toast("Add a field before creating a budget."); return; }
        JComboBox<String> field = new JComboBox<String>();
        for (FieldProfile item : FARM_FIELDS) field.addItem(item.fieldId + " — " + item.name);
        JTextField area = new JTextField("1.0"), currency = new JTextField("AED");
        JTextField yield = new JTextField("2500"), price = new JTextField("2.0");
        JTextField description = new JTextField("Initial variable costs"), cost = new JTextField("1000");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        form.add(new JLabel("Field")); form.add(field); form.add(new JLabel("Area (ha)")); form.add(area);
        form.add(new JLabel("Currency")); form.add(currency); form.add(new JLabel("Expected yield (kg/ha)")); form.add(yield);
        form.add(new JLabel("Expected sale price / kg")); form.add(price);
        form.add(new JLabel("First cost description")); form.add(description);
        form.add(new JLabel("First cost amount")); form.add(cost);
        if (JOptionPane.showConfirmDialog(mainFrame, form, "Create crop budget", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String fieldId = String.valueOf(field.getSelectedItem()).split(" — ", 2)[0];
            FieldProfile selected = findField(fieldId);
            CropBudget budget = new CropBudget("BUD-" + System.currentTimeMillis(), fieldId,
                    selected.cropCode, currency.getText(), Double.parseDouble(area.getText()),
                    Double.parseDouble(yield.getText()), Double.parseDouble(price.getText()));
            double initialCost = Double.parseDouble(cost.getText());
            if (initialCost > 0) budget.addCost(new CropCostEntry("VARIABLE", description.getText(), 1, "lot", initialCost));
            CROP_BUDGETS.add(budget);
            recordFarmAudit("CREATE", "CROP_BUDGET", budget.budgetId, "Initial budget draft recorded.");
            saveAdvancedData(); switchPanel("Field Intelligence");
        } catch (Exception exception) { toast("Budget not saved: " + exception.getMessage()); }
    }

    static void showStorageBatchDialog() {
        if (FARM_FIELDS.isEmpty()) { toast("Add a field before recording storage."); return; }
        JComboBox<String> field = new JComboBox<String>();
        for (FieldProfile item : FARM_FIELDS) field.addItem(item.fieldId + " — " + item.name);
        JTextField crop = new JTextField("WHEAT"), mass = new JTextField("1000");
        JTextField moisture = new JTextField("14"), temperature = new JTextField("20"), humidity = new JTextField("55");
        JTextField type = new JTextField("Dry store");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        form.add(new JLabel("Field")); form.add(field); form.add(new JLabel("Crop code")); form.add(crop);
        form.add(new JLabel("Mass (kg)")); form.add(mass); form.add(new JLabel("Moisture (%)")); form.add(moisture);
        form.add(new JLabel("Temperature (°C)")); form.add(temperature); form.add(new JLabel("Relative humidity (%)")); form.add(humidity);
        form.add(new JLabel("Storage type")); form.add(type);
        if (JOptionPane.showConfirmDialog(mainFrame, form, "Add storage batch", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String fieldId = String.valueOf(field.getSelectedItem()).split(" — ", 2)[0];
            StorageBatch batch = new StorageBatch("STO-" + System.currentTimeMillis(), fieldId, crop.getText(),
                    Double.parseDouble(mass.getText()), Double.parseDouble(moisture.getText()),
                    Double.parseDouble(temperature.getText()), Double.parseDouble(humidity.getText()), type.getText());
            STORAGE_BATCHES.add(batch); recordFarmAudit("CREATE", "STORAGE", batch.batchId, batch.cropCode);
            saveAdvancedData(); switchPanel("Field Intelligence");
        } catch (Exception exception) { toast("Storage batch not saved: " + exception.getMessage()); }
    }

    static void showPumpDialog() {
        JTextField id = new JTextField("PUMP-" + String.format("%03d", WATER_PUMPS.size() + 1));
        JTextField name = new JTextField("Irrigation pump"), flow = new JTextField("35"), head = new JTextField("18");
        JTextField pumpEfficiency = new JTextField("68"), motorEfficiency = new JTextField("90"), tariff = new JTextField("0.30");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        form.add(new JLabel("Pump ID")); form.add(id); form.add(new JLabel("Name")); form.add(name);
        form.add(new JLabel("Flow (L/min)")); form.add(flow); form.add(new JLabel("Total dynamic head (m)")); form.add(head);
        form.add(new JLabel("Pump efficiency (%)")); form.add(pumpEfficiency);
        form.add(new JLabel("Motor efficiency (%)")); form.add(motorEfficiency);
        form.add(new JLabel("Electricity tariff / kWh")); form.add(tariff);
        if (JOptionPane.showConfirmDialog(mainFrame, form, "Add pump profile", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            WaterPumpProfile pump = new WaterPumpProfile(id.getText(), name.getText(),
                    Double.parseDouble(flow.getText()), Double.parseDouble(head.getText()),
                    Double.parseDouble(pumpEfficiency.getText()), Double.parseDouble(motorEfficiency.getText()),
                    Double.parseDouble(tariff.getText()));
            WATER_PUMPS.add(pump); recordFarmAudit("CREATE", "PUMP", pump.pumpId, pump.name);
            saveAdvancedData(); switchPanel("Field Intelligence");
        } catch (Exception exception) { toast("Pump profile not saved: " + exception.getMessage()); }
    }

    static void showMarketPriceDialog() {
        JTextField commodity = new JTextField(), market = new JTextField("Local market"), currency = new JTextField("AED");
        JTextField price = new JTextField("0"), source = new JTextField("USER ENTERED — add source/date note");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        form.add(new JLabel("Commodity")); form.add(commodity); form.add(new JLabel("Market")); form.add(market);
        form.add(new JLabel("Currency")); form.add(currency); form.add(new JLabel("Price / tonne")); form.add(price);
        form.add(new JLabel("Source reference")); form.add(source);
        if (JOptionPane.showConfirmDialog(mainFrame, form, "Record market price", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            MarketPricePoint point = new MarketPricePoint(commodity.getText(), market.getText(), currency.getText(),
                    Double.parseDouble(price.getText()), source.getText());
            MARKET_PRICE_HISTORY.add(point); recordFarmAudit("CREATE", "MARKET_PRICE", point.commodity, point.source);
            saveAdvancedData(); switchPanel("Field Intelligence");
        } catch (Exception exception) { toast("Price observation not saved: " + exception.getMessage()); }
    }

    static void showRotationRecordDialog() {
        if (FARM_FIELDS.isEmpty()) { toast("Add a field before adding rotation history."); return; }
        JComboBox<String> field = new JComboBox<String>();
        for (FieldProfile item : FARM_FIELDS) field.addItem(item.fieldId + " — " + item.name);
        JComboBox<String> crop = new JComboBox<String>(CROP_CATALOG.keySet().toArray(new String[0]));
        JTextField family = new JTextField("Cereal"), start = new JTextField("2025-01-01"), end = new JTextField("2025-06-01");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        form.add(new JLabel("Field")); form.add(field); form.add(new JLabel("Historical crop")); form.add(crop);
        form.add(new JLabel("Crop family")); form.add(family); form.add(new JLabel("Season start (yyyy-MM-dd)")); form.add(start);
        form.add(new JLabel("Season end (yyyy-MM-dd)")); form.add(end);
        if (JOptionPane.showConfirmDialog(mainFrame, form, "Add rotation history", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String fieldId = String.valueOf(field.getSelectedItem()).split(" — ", 2)[0];
            CropProfile selected = CROP_CATALOG.get(String.valueOf(crop.getSelectedItem()));
            SimpleDateFormat date = new SimpleDateFormat("yyyy-MM-dd");
            CropRotationRecord record = new CropRotationRecord("ROT-" + System.currentTimeMillis(), fieldId,
                    selected.code, family.getText(), date.parse(start.getText()).getTime(), date.parse(end.getText()).getTime());
            if (record.seasonEnd < record.seasonStart) throw new IllegalArgumentException("Season end must follow season start.");
            CROP_ROTATION_HISTORY.add(record); recordFarmAudit("CREATE", "ROTATION", record.recordId, selected.name);
            saveAdvancedData(); switchPanel("Field Intelligence");
        } catch (Exception exception) { toast("Rotation record not saved: " + exception.getMessage()); }
    }

    static void buildAuditTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Local audit trail", "Review recorded changes to field operations and export the audit history.");
        String[] columns = {"Time", "Actor", "Action", "Entity", "ID", "Details"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (FarmAuditEntry entry : FARM_AUDIT_TRAIL)
            model.addRow(new Object[]{SDF_DATETIME.format(new Date(entry.timestamp)), entry.actor,
                    entry.action, entry.entityType, entry.entityId, entry.details});
        JPanel card = premiumCard("RECENT OPERATIONS"); card.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JButton export = premiumButton("↓ EXPORT AUDIT CSV", PREMIUM_ACCENT);
        JButton integrity = premiumButton("✓ CHECK DATA INTEGRITY", PREMIUM_GREEN);
        export.addActionListener(e -> chooseFeatureExport("audit")); integrity.addActionListener(e -> showWorkspaceIntegrityReport());
        JPanel top = premiumPanel(new FlowLayout(FlowLayout.LEFT)); top.add(export); top.add(integrity);
        page.add(top, BorderLayout.NORTH); page.add(card, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }

    static void buildCalendarTab(JPanel p) {
        JPanel page = premiumPanel(new BorderLayout(0, 10));
        addPremiumHeading(page, "Season calendar", "Generate crop-stage review reminders from planting date and crop maturity assumptions.");
        String[] columns = {"Field", "Event", "Category", "Suggested date", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (FieldProfile field : FARM_FIELDS) {
            for (FarmCalendarEvent event : CropCalendarEngine.suggestedEvents(field))
                model.addRow(new Object[]{field.name, event.title, event.category,
                        SDF_DATE.format(new Date(event.eventAt)), "SUGGESTED"});
        }
        JPanel card = premiumCard("CROP STAGE CHECKPOINTS"); card.add(premiumScroll(premiumTable(model)), BorderLayout.CENTER);
        JTextArea note = premiumTextArea(); note.setText("Suggested dates are calculated from planting date and the crop catalogue's indicative maturity period.\n"
                + "Actual development changes with variety, temperature, water, soil and management.\n"
                + "Use local extension guidance and field scouting to adjust the calendar.");
        JPanel noteCard = premiumCard("CALENDAR ASSUMPTIONS"); noteCard.add(premiumScroll(note), BorderLayout.CENTER);
        JPanel body = premiumPanel(new GridLayout(2, 1, 0, 10)); body.add(card); body.add(noteCard);
        page.add(body, BorderLayout.CENTER); p.add(page, BorderLayout.CENTER);
    }



    // ╔══════════════════════════════════════════════════════════════════════════╗
    // ║                 BUILT-IN VALIDATION AND SELF-TEST SUITE                  ║
    // ║     Run with: java FARMSAT_PRO_ULTRA --self-test                          ║
    // ╚══════════════════════════════════════════════════════════════════════════╝

    interface SelfTestAction { void run() throws Exception; }

    static class SelfTestResult {
        final String name;
        final boolean passed;
        final String detail;
        SelfTestResult(String name, boolean passed, String detail) {
            this.name = name; this.passed = passed; this.detail = detail;
        }
    }

    static final ArrayList<SelfTestResult> SELF_TEST_RESULTS = new ArrayList<SelfTestResult>();

    static void runSelfTest(String name, SelfTestAction action) {
        try {
            action.run();
            SELF_TEST_RESULTS.add(new SelfTestResult(name, true, "OK"));
        } catch (Throwable problem) {
            SELF_TEST_RESULTS.add(new SelfTestResult(name, false,
                    problem.getClass().getSimpleName() + ": " + String.valueOf(problem.getMessage())));
        }
    }

    static void selfAssert(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    static void selfAssertNear(double actual, double expected, double tolerance, String message) {
        if (!Double.isFinite(actual) || Math.abs(actual - expected) > tolerance)
            throw new AssertionError(message + " (expected " + expected + ", got " + actual + ")");
    }

    static boolean containsPerspectiveScene(Component component) {
        if (component instanceof PerspectiveFarmPanel) return true;
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                if (containsPerspectiveScene(child)) return true;
            }
        }
        return false;
    }

    static int runAdvancedSelfTests() {
        SELF_TEST_RESULTS.clear();

        // ----------------------------------------------------------------------
        //  Numeric, geometry and validation tests
        // ----------------------------------------------------------------------
        runSelfTest("clamp lower bound", () -> selfAssertNear(clamp(-5, 0, 10), 0, 0.000001, "lower bound"));
        runSelfTest("clamp upper bound", () -> selfAssertNear(clamp(15, 0, 10), 10, 0.000001, "upper bound"));
        runSelfTest("clamp in-range value", () -> selfAssertNear(clamp(5, 0, 10), 5, 0.000001, "in-range value"));
        runSelfTest("safe divide by zero", () -> selfAssertNear(safeDivide(10, 0, -1), -1, 0.000001, "fallback"));
        runSelfTest("safe divide normal", () -> selfAssertNear(safeDivide(10, 2, 0), 5, 0.000001, "normal division"));
        runSelfTest("positive text validation", () -> selfAssert("Farm A".equals(requireText(" Farm A ", "Name")), "trimmed text"));
        runSelfTest("empty text rejected", () -> {
            boolean thrown = false; try { requireText("  ", "Name"); } catch (IllegalArgumentException expected) { thrown = true; }
            selfAssert(thrown, "empty text should be rejected");
        });
        runSelfTest("negative quantity rejected", () -> {
            boolean thrown = false; try { requireNonNegative(-0.5, "Quantity"); } catch (IllegalArgumentException expected) { thrown = true; }
            selfAssert(thrown, "negative number should be rejected");
        });
        runSelfTest("geographic distance is symmetric", () -> {
            GeoPoint a = new GeoPoint(25.2048, 55.2708), b = new GeoPoint(25.2148, 55.2708);
            selfAssertNear(a.distanceKmTo(b), b.distanceKmTo(a), 0.00001, "distance symmetry");
        });
        runSelfTest("geographic identical points", () -> {
            GeoPoint a = new GeoPoint(0, 0); selfAssertNear(a.distanceKmTo(a), 0, 0.000001, "same point");
        });
        runSelfTest("latitude range validation", () -> {
            boolean thrown = false; try { new GeoPoint(91, 0); } catch (IllegalArgumentException expected) { thrown = true; }
            selfAssert(thrown, "invalid latitude should be rejected");
        });

        // ----------------------------------------------------------------------
        //  Time-series and regression tests
        // ----------------------------------------------------------------------
        final ArrayList<Double> sequence = new ArrayList<Double>(Arrays.asList(10.0, 20.0, 30.0, 40.0));
        runSelfTest("time-series mean", () -> selfAssertNear(TimeSeriesEngine.mean(sequence), 25, 0.000001, "mean"));
        runSelfTest("time-series moving average", () -> selfAssertNear(TimeSeriesEngine.movingAverage(sequence, 2), 35, 0.000001, "moving average"));
        runSelfTest("time-series weighted average", () -> selfAssertNear(TimeSeriesEngine.weightedMovingAverage(sequence, 2), 36.6666667, 0.0001, "weighted average"));
        runSelfTest("time-series percentile median", () -> selfAssertNear(TimeSeriesEngine.percentile(sequence, 50), 25, 0.000001, "median"));
        runSelfTest("time-series regression slope", () -> selfAssertNear(TimeSeriesEngine.linearRegression(sequence).slope, 10, 0.000001, "slope"));
        runSelfTest("time-series regression prediction", () -> selfAssertNear(TimeSeriesEngine.linearRegression(sequence).predictAt(4), 50, 0.000001, "prediction"));
        runSelfTest("time-series absolute error", () -> selfAssertNear(TimeSeriesEngine.meanAbsoluteError(
                Arrays.asList(10.0, 20.0), Arrays.asList(8.0, 24.0)), 3, 0.000001, "MAE"));
        runSelfTest("time-series percentage error skips zero target", () -> selfAssertNear(TimeSeriesEngine.meanAbsolutePercentageError(
                Arrays.asList(0.0, 20.0), Arrays.asList(4.0, 22.0)), 10, 0.000001, "MAPE"));
        runSelfTest("time-series single-value standard deviation", () -> selfAssertNear(
                TimeSeriesEngine.standardDeviation(Collections.singletonList(5.0)), 0, 0.000001, "single value"));
        runSelfTest("time-series detects no outlier in constant series", () -> selfAssert(
                TimeSeriesEngine.detectOutliers(Arrays.asList(3.0, 3.0, 3.0, 3.0), 2.0).isEmpty(), "constant series"));

        // ----------------------------------------------------------------------
        //  Spectral calculation and agronomy arithmetic tests
        // ----------------------------------------------------------------------
        runSelfTest("NDVI expected reflectance", () -> selfAssertNear(SpectralIndices.ndvi(.7, .2), .5555556, .0001, "NDVI"));
        runSelfTest("NDVI invalid denominator", () -> selfAssert(Double.isNaN(SpectralIndices.ndvi(.2, -.2)), "zero denominator"));
        runSelfTest("EVI bounded output", () -> {
            double value = SpectralIndices.evi(.8, .2, .1); selfAssert(value >= -1 && value <= 1, "bounded EVI");
        });
        runSelfTest("vegetation class for high NDVI", () -> selfAssert(
                SpectralIndices.vegetationClass(.72).contains("HEALTHY"), "healthy vegetation label"));
        runSelfTest("water class for high NDWI", () -> selfAssert(
                SpectralIndices.waterClass(.4).contains("HIGH"), "water label"));
        runSelfTest("growing degree days positive", () -> selfAssertNear(
                AgronomyMath.growingDegreeDays(15, 25, 10), 10, 0.000001, "GDD"));
        runSelfTest("growing degree days never negative", () -> selfAssertNear(
                AgronomyMath.growingDegreeDays(-2, 3, 10), 0, 0.000001, "negative GDD clipped"));
        runSelfTest("nutrient product mass conversion", () -> selfAssertNear(
                NutrientCalculator.productMassKgForNutrient(50, .25), 200, .000001, "product mass"));
        runSelfTest("P to P2O5 conversion", () -> selfAssertNear(NutrientCalculator.elementalPToP2O5(10), 22.91, .001, "P conversion"));
        runSelfTest("K to K2O conversion", () -> selfAssertNear(NutrientCalculator.elementalKToK2O(10), 12.05, .001, "K conversion"));

        // ----------------------------------------------------------------------
        //  Crop catalog, task and equipment model tests
        // ----------------------------------------------------------------------
        runSelfTest("crop catalog contains wheat", () -> selfAssert(CROP_CATALOG.containsKey("WHEAT"), "wheat profile"));
        runSelfTest("crop catalog has multiple profiles", () -> selfAssert(CROP_CATALOG.size() >= 25, "crop catalog size"));
        runSelfTest("crop profile has maturity days", () -> selfAssert(CROP_CATALOG.get("WHEAT").maturityDays > 0, "maturity"));
        runSelfTest("task starts open", () -> {
            FarmTask task = new FarmTask("T-TEST", "F-TEST", "Test task", "TEST", "NORMAL", System.currentTimeMillis(), 10);
            selfAssert(task.isOpen(), "task should be open");
        });
        runSelfTest("task overdue detection", () -> {
            FarmTask task = new FarmTask("T-OLD", "F-TEST", "Old task", "TEST", "HIGH", 10, 10);
            selfAssert(task.isOverdue(System.currentTimeMillis()), "past due task should be overdue");
        });
        runSelfTest("task completion clears open state", () -> {
            FarmTask task = new FarmTask("T-DONE", "F-TEST", "Done task", "TEST", "LOW", 0, 0);
            task.markCompleted(); selfAssert(!task.isOpen(), "completed task is not open");
        });
        runSelfTest("equipment booking overlap", () -> {
            EquipmentBooking booking = new EquipmentBooking("B1", "E1", "F1", 100, 300, "test");
            selfAssert(booking.overlaps(200, 400), "overlap expected");
            selfAssert(!booking.overlaps(300, 400), "touching boundary should not overlap");
        });
        runSelfTest("equipment service due threshold", () -> {
            EquipmentAsset asset = new EquipmentAsset("E1", "Pump", "PUMP", 20, "L/min");
            asset.serviceIntervalHours = 100; asset.hoursSinceService = 100;
            selfAssert(asset.serviceDue(), "at threshold should be due");
        });
        runSelfTest("harvest yield calculation", () -> {
            HarvestRecord harvest = new HarvestRecord("H1", "F1", "WHEAT", 5000, 2);
            selfAssertNear(harvest.yieldKgPerHectare(), 2500, .000001, "kg per ha");
            selfAssertNear(harvest.yieldTonnesPerHectare(), 2.5, .000001, "tonnes per ha");
        });
        runSelfTest("nutrient plan mass calculation", () -> {
            NutrientPlan plan = new NutrientPlan("N1", "F1", 2.5, 60, 20, 30, "test");
            selfAssertNear(plan.totalNitrogenKg(), 150, .000001, "total nitrogen");
        });

        // ----------------------------------------------------------------------
        //  CSV, risk and string normalisation tests
        // ----------------------------------------------------------------------
        runSelfTest("CSV parser quoted comma", () -> {
            ArrayList<String> cells = parseCsvLine("wheat,\"north, block\",10");
            selfAssert(cells.size() == 3 && "north, block".equals(cells.get(1)), "quoted comma");
        });
        runSelfTest("CSV parser escaped quote", () -> {
            ArrayList<String> cells = parseCsvLine("\"field \"\"A\"\"\",9");
            selfAssert(cells.size() == 2 && "field \"A\"".equals(cells.get(0)), "escaped quote");
        });
        runSelfTest("CSV escape preserves comma safely", () -> selfAssert(
                "\"North, block\"".equals(csvEscape("North, block")), "CSV escaping"));
        runSelfTest("task status choice is case insensitive", () -> selfAssert(
                "COMPLETED".equals(normaliseChoice("completed", TASK_STATUSES, "OPEN")), "normalised choice"));
        runSelfTest("scouting rank ordering", () -> selfAssert(
                ScoutingTriage.severityRank("SEVERE") > ScoutingTriage.severityRank("LOW"), "severity rank"));
        runSelfTest("weather forecast disclaimer explicit", () -> selfAssert(
                WeatherAnalytics.forecastDisclaimer().contains("not a live"), "forecast disclaimer"));
        runSelfTest("sensor humidity bounds", () -> {
            SensorReading r = new SensorReading("S1", "F1", "HUMIDITY", System.currentTimeMillis(), 120, "%");
            selfAssert(SensorAnalytics.validateReading(r).startsWith("OUT OF RANGE"), "humidity validation");
        });
        runSelfTest("sensor valid moisture bounds", () -> {
            SensorReading r = new SensorReading("S1", "F1", "MOISTURE", System.currentTimeMillis(), 40, "%");
            selfAssert(SensorAnalytics.validateReading(r).startsWith("VALID"), "moisture validation");
        });
        runSelfTest("market price accepts explicit currency unit", () -> {
            MarketPricePoint point = new MarketPricePoint("Maize", "Local market", "AED", 900, "user");
            selfAssert("AED".equals(point.currency), "currency retained");
        });
        runSelfTest("planting seed count applies germination adjustment", () -> selfAssertNear(
                PlantingMath.requiredSeedCount(1, 100000, 50), 200000, .000001, "seed count"));
        runSelfTest("planting seed mass conversion", () -> selfAssertNear(
                PlantingMath.requiredSeedMassKg(1, 100000, 100, 40), 4, .000001, "seed mass"));
        runSelfTest("plant population from spacing", () -> selfAssertNear(
                PlantingMath.plantsPerHectareFromSpacing(50, 20), 100000, .000001, "plants per ha"));
        runSelfTest("budget gross margin", () -> {
            CropBudget budget = new CropBudget("B1", "F1", "WHEAT", "AED", 1, 3000, 2);
            budget.addCost(new CropCostEntry("SEED", "Seed", 100, "kg", 1));
            selfAssertNear(budget.grossMargin(), 5900, .000001, "gross margin");
        });
        runSelfTest("budget break-even price", () -> {
            CropBudget budget = new CropBudget("B2", "F1", "WHEAT", "AED", 1, 2000, 3);
            budget.addCost(new CropCostEntry("INPUT", "Inputs", 1000, "AED", 1));
            selfAssertNear(budget.breakEvenPricePerKg(), .5, .000001, "break-even price");
        });
        runSelfTest("storage loss mass", () -> selfAssertNear(StorageAnalytics.lossMassKg(1000, 5), 50, .000001, "loss mass"));
        runSelfTest("storage remaining mass", () -> selfAssertNear(StorageAnalytics.remainingMassKg(1000, 5), 950, .000001, "remaining mass"));
        runSelfTest("pump hydraulic power positive", () -> selfAssert(PumpAnalytics.hydraulicPowerKw(35, 18) > 0, "hydraulic power"));
        runSelfTest("pump delivered water", () -> selfAssertNear(PumpAnalytics.waterDeliveredM3(
                new WaterPumpProfile("P1", "Pump", 20, 10, 70, 90, .3), 1), 1.2, .000001, "water delivery"));
        runSelfTest("spray mix area coverage", () -> selfAssertNear(SprayMath.areaCoveredHa(200, 100), 2, .000001, "area coverage"));
        runSelfTest("spray mix product amount", () -> selfAssertNear(SprayMath.totalProduct(2, 1.5), 3, .000001, "product amount"));
        runSelfTest("inspection score bounded", () -> {
            FieldInspection inspection = new FieldInspection("I1", "F1", "Tester");
            inspection.standUniformityScore = 80; inspection.weedPressureScore = 20;
            inspection.drainageScore = 90; inspection.canopyCoveragePercent = 70;
            double score = InspectionAnalytics.conditionScore(inspection);
            selfAssert(score >= 0 && score <= 100, "inspection score range");
        });
        runSelfTest("Field Intelligence is reachable from navigation", () -> selfAssert(
                Arrays.asList(NAV_LABELS).contains("Field Intelligence"), "navigation entry"));
        runSelfTest("advanced workspace tabs are lazy-loaded", () -> {
            final int[] builds = {0};
            JTabbedPane probe = new JTabbedPane();
            addLazyAdvancedTab(probe, "TEST", panel -> {
                builds[0]++;
                panel.add(new JLabel("loaded"), BorderLayout.CENTER);
            });
            selfAssert(builds[0] == 0, "tab must not build during registration");
            buildLazyAdvancedTab(probe.getComponentAt(0));
            selfAssert(builds[0] == 1, "tab builds on first selection");
            buildLazyAdvancedTab(probe.getComponentAt(0));
            selfAssert(builds[0] == 1, "tab must not rebuild after first load");
        });

        runSelfTest("3D farm scene is visible on the default overview", () -> {
            JPanel host = premiumPanel(new BorderLayout());
            buildFieldOverviewTab(host);
            selfAssert(containsPerspectiveScene(host), "overview must contain the 3D scene");
        });
        runSelfTest("3D scene renders terrain and field geometry headlessly", () -> {
            boolean addedTestField = false;
            if (FARM_FIELDS.isEmpty()) {
                FARM_FIELDS.add(new FieldProfile("TEST-3D", "Render Test Field", 1.0,
                        new GeoPoint(25.2048, 55.2708)));
                addedTestField = true;
            }
            try {
                PerspectiveFarmPanel panel = new PerspectiveFarmPanel();
                panel.setSize(900, 360);
                BufferedImage image = new BufferedImage(900, 360, BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = image.createGraphics();
                panel.paint(graphics);
                graphics.dispose();
                HashSet<Integer> colours = new HashSet<Integer>();
                int nonTransparent = 0;
                for (int y = 0; y < image.getHeight(); y += 3) {
                    for (int x = 0; x < image.getWidth(); x += 3) {
                        int rgb = image.getRGB(x, y);
                        if ((rgb >>> 24) != 0) nonTransparent++;
                        if (colours.size() < 1200) colours.add(rgb);
                    }
                }
                selfAssert(nonTransparent > 1000, "scene must paint visible pixels");
                selfAssert(colours.size() > 40, "scene must render multiple terrain / sky / crop colours");
            } finally {
                if (addedTestField && !FARM_FIELDS.isEmpty()) FARM_FIELDS.remove(FARM_FIELDS.size() - 1);
            }
        });

        int passed = 0, failed = 0;
        for (SelfTestResult result : SELF_TEST_RESULTS) {
            if (result.passed) passed++;
            else failed++;
        }
        System.out.println("============================================================");
        System.out.println(" FARMSAT PRO ULTRA — ADVANCED SELF-TEST REPORT");
        System.out.println("============================================================");
        System.out.println("Passed: " + passed + "    Failed: " + failed + "    Total: " + SELF_TEST_RESULTS.size());
        for (SelfTestResult result : SELF_TEST_RESULTS)
            if (!result.passed) System.out.println("FAIL  " + result.name + " :: " + result.detail);
        System.out.println("============================================================");
        return failed;
    }

}

// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  :    // ╔════════════════════════════════════════════════════════════════════════════════════════════╗
//    // ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
//    // ╠════════════════════════════════════════════════════════════════════════════════════════════╣
//    // DOMAIN      : Data retention and privacy
//    // PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
//    // INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
//    // OUTPUT      : A local data set with a clear purpose and retention approach.
//    // INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
//    // NORMALISE   : Keep optional personal fields clearly optional.
//    // VALIDATE    : Validate free text length and reject unsafe file paths.
//    // MISSING     : Missing personal data should not prevent normal farm operations.
//    // TIME        : Record the time and origin of imported personal or operational data.
//    // UNITS       : Do not infer sensitive information from names or location.
//    // CALCULATION : Aggregate reports should use the least detail needed for the purpose.
//    // ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
//    // DUPLICATES  : Avoid duplicate personal records when importing updates.
//    // PERSISTENCE : Provide export and backup controls for the data owner.
//    // AUDIT       : Audit bulk export and destructive deletion.
//    // PRESENTATION: Explain where local files are written.
//    // EMPTY STATE : No contact record should be required unless the workflow needs it.
//    // PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
//    // TEST        : Test export paths, empty optional fields and data reset flow.
//    // RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
//    // ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
//    // ╚════════════════════════════════════════════════════════════════════════════════════════════╝    // ╔════════════════════════════════════════════════════════════════════════════════════════════╗
//    // ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
//    // ╠════════════════════════════════════════════════════════════════════════════════════════════╣
//    // DOMAIN      : Data retention and privacy
//    // PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
//    // INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
//    // OUTPUT      : A local data set with a clear purpose and retention approach.
//    // INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
//    // NORMALISE   : Keep optional personal fields clearly optional.
//    // VALIDATE    : Validate free text length and reject unsafe file paths.
//    // MISSING     : Missing personal data should not prevent normal farm operations.
//    // TIME        : Record the time and origin of imported personal or operational data.
//    // UNITS       : Do not infer sensitive information from names or location.
//    // CALCULATION : Aggregate reports should use the least detail needed for the purpose.
//    // ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
//    // DUPLICATES  : Avoid duplicate personal records when importing updates.
//    // PERSISTENCE : Provide export and backup controls for the data owner.
//    // AUDIT       : Audit bulk export and destructive deletion.
//    // PRESENTATION: Explain where local files are written.
//    // EMPTY STATE : No contact record should be required unless the workflow needs it.
//    // PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
//    // TEST        : Test export paths, empty optional fields and data reset flow.
//    // RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
//    // ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
//    // ╚════════════════════════════════════════════════════════════════════════════════════════════╝    // ╔════════════════════════════════════════════════════════════════════════════════════════════╗
//    // ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
//    // ╠════════════════════════════════════════════════════════════════════════════════════════════╣
//    // DOMAIN      : Data retention and privacy
//    // PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
//    // INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
//    // OUTPUT      : A local data set with a clear purpose and retention approach.
//    // INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
//    // NORMALISE   : Keep optional personal fields clearly optional.
//    // VALIDATE    : Validate free text length and reject unsafe file paths.
//    // MISSING     : Missing personal data should not prevent normal farm operations.
//    // TIME        : Record the time and origin of imported personal or operational data.
//    // UNITS       : Do not infer sensitive information from names or location.
//    // CALCULATION : Aggregate reports should use the least detail needed for the purpose.
//    // ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
//    // DUPLICATES  : Avoid duplicate personal records when importing updates.
//    // PERSISTENCE : Provide export and backup controls for the data owner.
//    // AUDIT       : Audit bulk export and destructive deletion.
//    // PRESENTATION: Explain where local files are written.
//    // EMPTY STATE : No contact record should be required unless the workflow needs it.
//    // PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
//    // TEST        : Test export paths, empty optional fields and data reset flow.
//    // RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
//    // ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
//    // ╚════════════════════════════════════════════════════════════════════════════════════════════╝    // ╔════════════════════════════════════════════════════════════════════════════════════════════╗
//    // ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
//    // ╠════════════════════════════════════════════════════════════════════════════════════════════╣
//    // DOMAIN      : Data retention and privacy
//    // PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
//    // INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
//    // OUTPUT      : A local data set with a clear purpose and retention approach.
//    // INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
//    // NORMALISE   : Keep optional personal fields clearly optional.
//    // VALIDATE    : Validate free text length and reject unsafe file paths.
//    // MISSING     : Missing personal data should not prevent normal farm operations.
//    // TIME        : Record the time and origin of imported personal or operational data.
//    // UNITS       : Do not infer sensitive information from names or location.
//    // CALCULATION : Aggregate reports should use the least detail needed for the purpose.
//    // ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
//    // DUPLICATES  : Avoid duplicate personal records when importing updates.
//    // PERSISTENCE : Provide export and backup controls for the data owner.
//    // AUDIT       : Audit bulk export and destructive deletion.
//    // PRESENTATION: Explain where local files are written.
//    // EMPTY STATE : No contact record should be required unless the workflow needs it.
//    // PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
//    // TEST        : Test export paths, empty optional fields and data reset flow.
//    // RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
//    // ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
//    // ╚════════════════════════════════════════════════════════════════════════════════════════════╝ Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝
// ╔════════════════════════════════════════════════════════════════════════════════════════════╗
// ║ FARMSAT ENGINEERING REFERENCE 39.05 — TIME AND DATE HANDLING                                  ║
// ╠════════════════════════════════════════════════════════════════════════════════════════════╣
// DOMAIN      : Data retention and privacy
// PURPOSE     : Local data collection should be limited to what the application needs to support farm operations.
// INPUTS      : Operator-entered notes, contact fields, farm data, audit events and device metadata.
// OUTPUT      : A local data set with a clear purpose and retention approach.
// INVARIANT   : Do not collect secrets or unnecessary personal information in operational records.
// NORMALISE   : Keep optional personal fields clearly optional.
// VALIDATE    : Validate free text length and reject unsafe file paths.
// MISSING     : Missing personal data should not prevent normal farm operations.
// TIME        : Record the time and origin of imported personal or operational data.
// UNITS       : Do not infer sensitive information from names or location.
// CALCULATION : Aggregate reports should use the least detail needed for the purpose.
// ANOMALY     : Flag long-retained logs for review according to the operator’s policy.
// DUPLICATES  : Avoid duplicate personal records when importing updates.
// PERSISTENCE : Provide export and backup controls for the data owner.
// AUDIT       : Audit bulk export and destructive deletion.
// PRESENTATION: Explain where local files are written.
// EMPTY STATE : No contact record should be required unless the workflow needs it.
// PERFORMANCE : Avoid loading large raw log bodies into the main dashboard.
// TEST        : Test export paths, empty optional fields and data reset flow.
// RECOVERY    : If the user requests removal, confirm the scope and preserve a backup if policy requires it.
// ACCEPTANCE  : Local storage is not encryption; the operator must protect the device and backup location. Do not store credentials, secrets or unnecessary personal details in the audit log.
// ╚════════════════════════════════════════════════════════════════════════════════════════════╝

//THIS IS A CHANGE
//THIS IS A SECOND CHANGE