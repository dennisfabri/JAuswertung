package de.df.jauswertung.gui.plugins;

import java.awt.Color;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import de.df.jauswertung.core.events.UpdateEventConstants;
import de.df.jauswertung.gui.util.DefaultInit;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.gui.util.StartupWatchdog;
import de.df.jauswertung.gui.util.UIPreferences;
import de.df.jauswertung.io.util.PrinterInit;
import de.df.jauswertung.util.BetaFeature;
import de.df.jauswertung.util.Utils;
import de.df.jutils.gui.awt.ProgressSplashWindow;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.gui.util.DesignInit;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.gui.util.UIStateUtils;
import de.df.jutils.plugin.PluginManager;
import de.df.jutils.plugin.RemoteAction;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.plugin.exception.MissingPluginDependencyException;
import de.df.jutils.plugin.exception.PluginLoadException;
import de.df.jutils.util.TimeMeasurement;
import lombok.extern.slf4j.Slf4j;

/**
 * Starts an application built from plugins (JAuswertung, JTeams): splash window, command line, plugin manager and main
 * window.
 */
@Slf4j
public final class PluginApplicationLauncher {

    private static final Color BANNER_TEXT = new Color(30, 20, 190);
    // Free area in banner.png below the baseline of the wordmark (ink ends at row 41) and left of the descender of
    // its "g" (starts at column 383).
    private static final int VERSION_TOP = 44;
    private static final int VERSION_RIGHT = 377;

    private PluginApplicationLauncher() {
    }

    /**
     * @param windowKey key under which the size and position of the main window are remembered
     */
    public static void launch(String name, String pluginDirectory, String windowKey, boolean singleDisplayMode,
            String[] args) {
        StartupWatchdog watchdog = new StartupWatchdog();
        watchdog.start();

        DefaultInit.init();

        TimeMeasurement tm = new TimeMeasurement(log::debug, 5);

        tm.start("Loading " + name);

        PrinterInit.init();
        tm.start("Initializing look and feel");
        DesignInit.init(Utils.getPreferences().getBoolean("MayUseSystemLaF", true), UIPreferences.getUIPerformanceMode());
        tm.quit("Look and feel initialized");

        tm.start("Loading Splashscreen");
        ProgressSplashWindow splash = new ProgressSplashWindow(getBanner(), 4, false);
        splash.setBackground(Color.WHITE);
        splash.setForeground(BANNER_TEXT);
        splash.setVisible(true);
        splash.setStatus(I18n.get("Init"));
        tm.quit("Splashscreen loaded");

        tm.start("Processing commandline");
        RemoteAction[] actions = processCommandline(args);
        tm.quit("Processing finished");

        UpdateEvent.installReasonChecker(new JAuswertungReasonChecker());
        Preferences prefs = Utils.getPreferences();
        SwingUtilities.invokeLater(() -> {
            PluginManager japm;
            try {
                japm = new PluginManager(name, IconManager.getTitleImages(), tm, splash, singleDisplayMode,
                        prefs.getBoolean("ForceSingleInstance", false), pluginDirectory);
            } catch (MissingPluginDependencyException e) {
                log.error("Cannot start {}: plugin {} needs the missing plugin {}", name, e.getPluginId(),
                        e.getDependencyId(), e);
                exitAfterFailedStart(splash, I18n.get("MissingPluginDependency", e.getPluginId(), e.getDependencyId()));
                return;
            } catch (PluginLoadException e) {
                log.error("Cannot start {}: plugin {} could not be loaded", name, e.getPluginId(), e);
                exitAfterFailedStart(splash, I18n.get("PluginLoadFailed", e.getPluginId()));
                return;
            }
            japm.setVerbose(BetaFeature.VERBOSE_PLUGIN_MANAGER.isEnabled());
            tm.start("Updating plugins");
            japm.sendDataUpdateEvent("Init",
                    UpdateEventConstants.REASON_EVERYTHING_CHANGED | UpdateEventConstants.REASON_STARTUP, null);
            tm.quit("Plugins updated");

            tm.start("Showing main window");
            japm.getWindow().setExtendedState(Frame.MAXIMIZED_BOTH);

            UIStateUtils.uistatemanage(japm.getWindow(), windowKey);

            japm.start(actions);
            EDTUtils.setVisible(splash, false);
            tm.quit("Main window shown");

            tm.quit(name + " loaded");
            watchdog.finished();
        });
    }

    private static void exitAfterFailedStart(ProgressSplashWindow splash, String reason) {
        EDTUtils.setVisible(splash, false);
        DialogUtils.error(null, I18n.get("StartFailed"), reason, I18n.get("MissingPluginDependency.Note"));
        System.exit(1);
    }

    /**
     * Turns pairs of {@code -verb value} into remote actions; a pair whose verb does not start with "-" is skipped.
     */
    static RemoteAction[] processCommandline(String[] args) {
        if (args == null) {
            return new RemoteAction[0];
        }
        List<RemoteAction> actions = new ArrayList<>();
        for (int x = 0; x + 1 < args.length; x += 2) {
            if ((args[x] != null) && (args[x + 1] != null)) {
                String verb = args[x].trim();
                if (verb.startsWith("-")) {
                    actions.add(new RemoteAction(verb.substring(1).trim(), args[x + 1].trim()));
                }
            }
        }
        return actions.toArray(new RemoteAction[0]);
    }

    private static Image getBanner() {
        try {
            BufferedImage bix = ImageIO.read(new File(Utils.getUserDir() + "images/banner.png"));
            Font f = (Font) UIManager.get("Label.font");
            if (f == null) {
                f = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
            }
            f = f.deriveFont(12.0f);
            String version = I18n.get("Version");
            Rectangle text = f.createGlyphVector(new FontRenderContext(null, true, true), version).getPixelBounds(null, 0, 0);
            int x = VERSION_RIGHT - text.width - text.x;
            int y = VERSION_TOP - text.y;

            BufferedImage bi = new BufferedImage(bix.getWidth(), Math.max(bix.getHeight(), VERSION_TOP + text.height + 1),
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = bi.createGraphics();
            g.drawImage(bix, 0, 0, null);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g.setFont(f);
            g.setColor(BANNER_TEXT);
            g.drawString(version, x, y);
            g.dispose();
            return bi;
        } catch (IOException e) {
            log.warn("Banner could not be loaded", e);
            return null;
        }
    }
}
