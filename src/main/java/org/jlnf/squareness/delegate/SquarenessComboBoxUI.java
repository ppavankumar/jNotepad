package org.jlnf.squareness.delegate;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicComboBoxUI;

import org.jlnf.squareness.SquarenessConstants;
import org.jlnf.squareness.util.SquarenessBorderFactory;

/**
 * The Squareness Combo Box UI delegate.
 */
public class SquarenessComboBoxUI extends BasicComboBoxUI {
	/**
	 * Create the UI delegate for the given component
	 * 
	 * @param component
	 *            The component for which to create the ui delegate
	 * @return The created ui delegate
	 */
	public static ComponentUI createUI(JComponent component) {
		return new SquarenessComboBoxUI();
	}

	/**
	 * Create the arrow button for the combo box.
	 *
	 * @return The created arrow button.
	 */
	protected JButton createArrowButton() {
		UIDefaults defaults = UIManager.getDefaults();
		JButton button = new JButton(defaults.getIcon(SquarenessConstants.SCROLL_ARROW_DOWN_KEY));
		button.setBorder(SquarenessBorderFactory.getNonSpacingControlBorderWithMargin());
		return button;
	}
}