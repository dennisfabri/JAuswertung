# Heat arrangement printers repeat the same panel builder

`LaufeinteilungPrinter` (`:169`) and `LaufeinteilungKompaktPrinter` (`:106`) in
`jauswertung-plugins-print` each have a private `createHeatPanels(JTable[])` with the same body: it sets the print
font on every table and its header, calls `JPrintTable.initPrintableJTable`, and stacks header and table in a
`FormLayout` panel. The loop was duplicated inline before; moving the Swing work to the EDT
(`feature/druck-edt`) turned both copies into methods without merging them. A change to how a heat table is laid out
for printing (font, spacing, header) has to be made twice, and the two printouts drift apart when one copy is missed.

## Done when

Both printers use one shared builder, for example a package-private static method in `jauswertung-plugins-print`
or a method next to `TableHeatUtils`, and it still runs on the EDT.
