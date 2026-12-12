package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableModel;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.TableHeatUtils;
import de.df.jauswertung.print.PrintUtils;
import de.df.jauswertung.util.SearchUtils;
import de.df.jutils.gui.jtable.ExtendedTableModel;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.blocks.PrintBlock;
import de.df.jutils.print.PrintManager;
import de.df.jutils.print.printables.JTablePrintable;

class LaufeinteilungPrinter extends APrinter<Integer> {

    private CorePlugin core;

    private JPanel panel;
    private JButton print;
    private JButton preview;
    private JComboBox<String> selection;

    public LaufeinteilungPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, I18n.get("Heatarrangement"));
        core = plugin;
        initGUI();
    }

    private void initGUI() {
        print = createPrintButton();
        print.setEnabled(false);

        preview = createPreviewButton();
        preview.setEnabled(false);

        selection = new JComboBox<>(new String[] { I18n.get("Heats"), I18n.get("AgeGroups"),
                I18n.get("Organization"), I18n.get("Compact") });

        FormLayout layout = new FormLayout(
                "4dlu:grow,fill:default,4dlu,fill:default,4dlu,fill:default,4dlu,fill:default,4dlu",
                "4dlu,fill:default,4dlu");
        panel = new JPanel(layout);

        panel.add(new JLabel(I18n.get("GroupedBy")), CC.xy(2, 2));
        panel.add(selection, CC.xy(4, 2));
        panel.add(preview, CC.xy(6, 2));
        panel.add(print, CC.xy(8, 2));
    }

    @SuppressWarnings("rawtypes")
    void checkLaufliste(AWettkampf wk) {
        boolean b = wk.hasSchwimmer() && wk.hasLaufliste() && !wk.isHeatBased();

        print.setEnabled(b);
        preview.setEnabled(b);
        selection.setEnabled(b);
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public String getName() {
        return I18n.get("Heatarrangement");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        checkLaufliste(wk);
    }

    Printable getPrintable(int selectedIndex) {
        Printable internal = null;
        switch (selectedIndex) {
        case 1: {
            AWettkampf<?> wk = core.getWettkampf();
            JTable[] tables = TableHeatUtils.getLaufeinteilungTabellenJeAK(wk);
            PrintBlock[] titles = new PrintBlock[tables.length];
            int ak = 0;
            int male = -1;
            for (int x = 0; x < tables.length; x++) {
                boolean first = true;
                while (first || SearchUtils.getSchwimmer(wk, wk.getRegelwerk().getAk(ak), male == 1).isEmpty()) {
                    first = false;
                    male++;
                    if (male > 1) {
                        male = 0;
                        ak++;
                    }
                }
                TableModel tm = tables[x].getModel();
                if (tm instanceof ExtendedTableModel) {
                    titles[x] = PrintUtils.createHeaderBlock(wk.getRegelwerk(), wk.getRegelwerk().getAk(ak), male == 1,
                            false, true);
                } else {
                    titles[x] = null;
                }
            }
            internal = PrintManager.getPrintable(tables, titles, JTablePrintable.OPT_ALL, true, true);
            break;
        }
        case 2: {
            AWettkampf<?> wk = core.getWettkampf();
            JTable[] tables = TableHeatUtils.getLaufeinteilungTabellenJeGliederung(wk);
            String[] titles = new String[tables.length];
            for (int x = 0; x < tables.length; x++) {
                ExtendedTableModel etm = (ExtendedTableModel) tables[x].getModel();
                titles[x] = etm.getName();
            }
            internal = PrintManager.getPrintable(tables, titles, JTablePrintable.OPT_ALL, true, true);
            break;
        }
        case 3: {
            AWettkampf<?> wk = core.getWettkampf();
            JTable table = TableHeatUtils.getLaufeinteilungTabelle(wk);
            internal = PrintManager.getPrintable(table, (String) null, JTablePrintable.OPT_ALL, true, true);
            break;
        }
        default: {
            JTable[] tables = TableHeatUtils.getLaufeinteilungTabellen(core.getWettkampf());
            internal = LaufTabellenPrintable.aus(tables);
            break;
        }
        }
        return PrintManager.getFinalPrintable(internal, core.getLastChangedDate(), I18n.get("Heatarrangement"),
                I18n.get("Heatarrangement"));
    }

    @Override
    protected Integer captureSelection() {
        return selection.getSelectedIndex();
    }

    @Override
    protected Printable create(Integer selection) {
        return getPrintable(selection);
    }
}
