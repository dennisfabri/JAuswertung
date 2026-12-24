package de.df.jauswertung.gui.plugins.check;

import javax.swing.JButton;
import javax.swing.JMenuItem;

import de.df.jauswertung.core.zeiteingabe.ZeiteingabeService;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.plugins.editor.FEditorPlugin;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.i18n.I18n;
import de.df.jutils.gui.util.ModalFrameUtil;
import de.df.jutils.plugin.ANullPlugin;
import de.df.jutils.plugin.ButtonInfo;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.MenuInfo;
import de.df.jutils.plugin.UpdateEvent;

public class MMissingInputPlugin extends ANullPlugin {

    private JMenuItem[] menu;
    private MenuInfo[] minfo;

    private JButton button;

    private SessionPlugin core;
    private FEditorPlugin editor;
    private ZeiteingabeService zeiteingabe;

    private JMissingInputFrame frame = null;

    public MMissingInputPlugin() {
        button = new JButton(IconManager.getSmallIcon("check"));
        button.setToolTipText(I18n.getToolTip("CheckInput"));
        button.addActionListener(arg0 -> {
            showWindow();
        });

        menu = new JMenuItem[1];
        menu[0] = new JMenuItem(I18n.get("CheckInput"), IconManager.getSmallIcon("check"));
        menu[0].setToolTipText(I18n.getToolTip("CheckInput"));
        menu[0].setEnabled(false);
        menu[0].addActionListener(arg0 -> {
            showWindow();
        });
        menu[0].setAccelerator(I18n.getKeyStroke("checkdata"));

        minfo = new MenuInfo[1];
        minfo[0] = new MenuInfo(I18n.get("Prepare"), 510, menu, 2000);
    }

    void showWindow() {
        frame = new JMissingInputFrame(getController().getWindow(), core, editor, zeiteingabe, f -> notifiyChange());
        ModalFrameUtil.showAsModal(frame, getController().getWindow());
    }

    @Override
    public MenuInfo[] getMenues() {
        return minfo;
    }

    @Override
    public ButtonInfo[] getQuickButtons() {
        return new ButtonInfo[] { new ButtonInfo(button, 900) };
    }

    @Override
    public void setController(IPluginManager plugincontroller, String pluginuid) {
        super.setController(plugincontroller, pluginuid);
        core = (SessionPlugin) plugincontroller.getFeature("de.df.jauswertung.core", pluginuid);
        editor = (FEditorPlugin) plugincontroller.getFeature("de.df.jauswertung.editor", pluginuid);
        zeiteingabe = core.createZeiteingabeService(this);
    }

    @Override
    public void dataUpdated(UpdateEvent due) {
        boolean b = core.getWettkampf().hasSchwimmer();
        menu[0].setEnabled(b);
        button.setEnabled(b);
        if ((frame != null) && (frame.isVisible())) {
            frame.dataUpdate();
        }
    }

    void notifiyChange() {
        UpdateEvent ue = frame.getUpdateEvent(this);
        if (ue != null) {
            getController().sendDataUpdateEvent(ue);
        }
    }
}