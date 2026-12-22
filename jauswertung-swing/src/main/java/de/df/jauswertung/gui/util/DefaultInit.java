package de.df.jauswertung.gui.util;

import org.jdesktop.swinghelper.debug.CheckThreadViolationRepaintManager;
import org.lisasp.swing.filechooser.platform.FileChooserUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.bridge.SLF4JBridgeHandler;
import skt.swing.scroll.ScrollGestureRecognizer;

import javax.swing.*;
import java.text.MessageFormat;

import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.util.BetaFeature;

/**
 * Muss von jedem Auswertungsprogramm beim Programmstart aufgerufen werden.
 */
public final class DefaultInit {

    static final Logger logger = LoggerFactory.getLogger(DefaultInit.class);

    private DefaultInit() {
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
        }
        SLF4JBridgeHandler.removeHandlersForRootLogger();
        SLF4JBridgeHandler.install();

        logger.debug("Initializing file chooser");
        FileChooserUtils.initialize();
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
        MessageFormat leftFooter = new MessageFormat(I18n.get("StateAtTime"));
        MessageFormat centerFooter = new MessageFormat(I18n.get("PrintFooter"));
        MessageFormat rightFooter = new MessageFormat(I18n.get("ProgrammerShortInfo"));

        MessageFormat rightHeader = new MessageFormat(I18n.get("HeaderRight"));
        MessageFormat leftHeader = new MessageFormat(I18n.get("HeaderLeft"));

        PrintManager.setHeaderMessages(leftHeader, rightHeader);
        PrintManager.setFooterMessages(leftFooter, centerFooter, rightFooter);
    }
}
