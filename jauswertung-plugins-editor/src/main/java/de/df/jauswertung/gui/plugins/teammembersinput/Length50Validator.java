package de.df.jauswertung.gui.plugins.teammembersinput;

import de.df.jutils.gui.JWarningTextField;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Length50Validator implements JWarningTextField.Validator {

    @Override
    public boolean validate(String value) {
        try {
            if (value == null) {
                return true;
            }
            if (value.length() <= 50) {
                return true;
            }
            return false;
        } catch (Exception ex) {
            // if error return true
            log.debug("Value is not a valid length", ex);
            return true;
        }
    }
}