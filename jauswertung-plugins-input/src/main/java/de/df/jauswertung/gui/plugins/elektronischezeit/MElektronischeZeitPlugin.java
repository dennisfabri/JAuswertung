package de.df.jauswertung.gui.plugins.elektronischezeit;

import java.util.Random;

import javax.swing.JMenuItem;

import de.df.jauswertung.core.events.UpdateEventConstants;
import de.df.jauswertung.core.zeiteingabe.ZeiteingabeService;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.editor.MOptionenPlugin;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.plugins.editor.FEditorPlugin;
import de.df.jauswertung.i18n.I18n;
import de.df.jutils.gui.util.ModalFrameUtil;
import de.df.jutils.plugin.ANullPlugin;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.MenuInfo;
import de.df.jutils.plugin.UpdateEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MElektronischeZeitPlugin extends ANullPlugin {

    private SessionPlugin core = null;
    private ZeiteingabeService zeiteingabe = null;
    MOptionenPlugin optionen = null;
    private FEditorPlugin editor = null;

    private final long dummySeed = new Random().nextLong();

    private MenuInfo[] menu = null;
    private JMenuItem item = null;

    @Override
    public void setController(IPluginManager plugincontroller, String pluginuid) {
        super.setController(plugincontroller, pluginuid);
        core = (SessionPlugin) plugincontroller.getFeature("de.df.jauswertung.core", pluginuid);
        zeiteingabe = core.createZeiteingabeService(this);
        optionen = (MOptionenPlugin) plugincontroller.getPlugin("de.df.jauswertung.options", pluginuid);
        editor = (FEditorPlugin) plugincontroller.getFeature("de.df.jauswertung.editor", pluginuid);

        optionen.addOptionsPlugin(new ETimeOptionsPlugin(this));
    }

    ZeiteingabeService getZeiteingabe() {
        return zeiteingabe;
    }

    long getDummySeed() {
        return dummySeed;
    }

    @Override
    protected IPluginManager getController() {
        return super.getController();
    }

    @Override
    public MenuInfo[] getMenues() {
        if (menu == null) {
            item = new JMenuItem(I18n.get("ElektronischeZeitnahme"));
            item.setToolTipText(I18n.getToolTip("ElektronischeZeitnahme"));
            item.addActionListener(arg0 -> {
                showWindow();
            });
            item.setAccelerator(I18n.getKeyStroke("ElektronischeZeitnahme"));

            menu = new MenuInfo[1];
            menu[0] = new MenuInfo(I18n.get("Execute"), 520, item, 999);
            dataUpdated(null);
        }
        return menu;
    }

    @Override
    public void dataUpdated(UpdateEvent due) {
        if (menu == null) {
            return;
        }
        @SuppressWarnings("rawtypes")
        AWettkampf wk = core.getWettkampf();
        boolean isEnabled = false;
        if (wk.hasSchwimmer()) {
            if (wk.isHeatBased()) {
                isEnabled = !wk.getLauflisteOW().isEmpty();
            } else
                isEnabled = !wk.getLaufliste().isEmpty();
        }

        item.setEnabled(isEnabled);
    }

    @SuppressWarnings({ "unchecked" })
    <T extends ASchwimmer> void showWindow() {
        JElektronischeZeit<T> jm = new JElektronischeZeit<>(getController().getWindow(),
                (AWettkampf<T>) core.getWettkampf(), this);
        ModalFrameUtil.showAsModal(jm, getController().getWindow());
    }

    @SuppressWarnings("rawtypes")
    void notifyChange(JElektronischeZeit jm) {
        if (jm.hasChanged()) {
            getController().sendDataUpdateEvent("ElektronischeZeitnahme",
                    UpdateEventConstants.REASON_POINTS_CHANGED | UpdateEventConstants.REASON_PENALTY,
                    this);
        }
    }
}