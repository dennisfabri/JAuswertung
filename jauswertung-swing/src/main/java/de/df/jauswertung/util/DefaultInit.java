package de.df.jauswertung.util;

import de.df.jauswertung.gui.util.I18n;
import de.df.jutils.print.PrintManager;
import org.jdesktop.swinghelper.debug.CheckThreadViolationRepaintManager;
import org.lisasp.swing.filechooser.platform.PlatformFileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.bridge.SLF4JBridgeHandler;
import skt.swing.scroll.ScrollGestureRecognizer;

import javax.swing.*;
import java.awt.*;
import java.text.MessageFormat;

/**
 * Muss von jedem Auswertungsprogramm beim Programmstart aufgerufen werden.
 */
public final class DefaultInit {

    static final Logger logger = LoggerFactory.getLogger(DefaultInit.class);

    private DefaultInit() {
        // Hide
    }

    private static boolean initialized = false;

    public static synchronized void init() {
        logger.debug("init()");

        if (initialized) {
            return;
        }
        initialized = true;

        logger.info("JAuswertung {}, Java {} ({}), {} {} ({})", I18n.get("Version"),
                System.getProperty("java.runtime.version"), System.getProperty("java.vendor"),
                System.getProperty("os.name"), System.getProperty("os.version"), System.getProperty("os.arch"));

        if (BetaFeature.EDT_CHECKS.isEnabled()) {
            CheckThreadViolationRepaintManager.init();
            // EventDispatchThreadHangMonitor.initMonitoring();
        }
        SLF4JBridgeHandler.removeHandlersForRootLogger();
        SLF4JBridgeHandler.install();

        logger.debug("Initializing file chooser");
        PlatformFileChooser.initialize();
        logger.debug("File chooser initialized");

        SwingUtilities.invokeLater(() -> {
            try {
                logger.debug("Initializing scroll gestures");
                ScrollGestureRecognizer.getInstance();
                logger.debug("Initializing print manager");
                initPrintManager();
                logger.debug("Print manager initialized");
            } catch (RuntimeException re) {
                logger.error("Initialising scroll gestures or the print manager failed", re);
            }
        });
    }

    static void initPrintManager() {
        // Init headers and footers
        MessageFormat leftFooter = new MessageFormat(I18n.get("StateAtTime"));
        MessageFormat centerFooter = new MessageFormat(I18n.get("PrintFooter"));
        MessageFormat rightFooter = new MessageFormat(I18n.get("ProgrammerShortInfo"));

        MessageFormat rightHeader = new MessageFormat(I18n.get("HeaderRight"));
        MessageFormat leftHeader = new MessageFormat(I18n.get("HeaderLeft"));

        PrintManager.setHeaderMessages(leftHeader, rightHeader);
        PrintManager.setFooterMessages(leftFooter, centerFooter, rightFooter);

        // Init font
        Font font = null;
        Font[] fonts = GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts();
        for (Font font1 : fonts) {
            String fontname = font1.getName();
            if (fontname.equals("DLRG Univers 55 Roman")) {
                font = font1;
                break;
            }
            if (fontname.equals("DLRG-Jugend Sans")) {
                font = font1;
            }
        }
        if (font != null) {
            font = font.deriveFont(Font.PLAIN, 10);
        }
        if (font != null) {
            PrintManager.setFont(font);
        }
    }
}
