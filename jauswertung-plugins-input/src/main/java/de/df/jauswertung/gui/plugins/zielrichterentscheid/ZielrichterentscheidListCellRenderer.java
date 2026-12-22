package de.df.jauswertung.gui.plugins.zielrichterentscheid;

import java.awt.Component;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.Zielrichterentscheid;
import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.util.SchwimmerUtils;
import de.df.jauswertung.util.valueobjects.LaufInfo;

class ZielrichterentscheidListCellRenderer extends DefaultListCellRenderer {

    public ZielrichterentscheidListCellRenderer() {
        // Nothing to do
    }

    @SuppressWarnings("unchecked")
    @Override
    public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
            boolean cellHasFocus) {
        if (!(value instanceof Zielrichterentscheid)) {
            return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        }

        Zielrichterentscheid<ASchwimmer> ze = (Zielrichterentscheid<ASchwimmer>) value;
        ASchwimmer s = ze.getSchwimmer().getFirst();
        LaufInfo li = SchwimmerUtils.getLaufInfo(s.getWettkampf(), s, ze.getDisziplin());
        String lauf = li == null ? null :li.getLauf();
        return super.getListCellRendererComponent(list,
                                                  I18n.get("ZielrichterentscheidListLabel", lauf,
                                                           s.getAK().getDisziplin(ze.getDisziplin(), s.isMaennlich()), s.getName()),
                                                  index,
                                                  isSelected, cellHasFocus);
    }
}
