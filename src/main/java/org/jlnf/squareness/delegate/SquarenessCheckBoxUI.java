package org.jlnf.squareness.delegate;

import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicCheckBoxUI;

import org.jlnf.squareness.SquarenessConstants;
import org.jlnf.squareness.util.SquarenessListenerFactory;

/**
 * The Squareness Check Box UI delegate.
 */
public class SquarenessCheckBoxUI extends BasicCheckBoxUI {
	/**
	 * Create the UI delegate for the given component
	 * 
	 * @param component
	 *            The component for which to create the ui delegate
	 * @return The created ui delegate
	 */
	public static ComponentUI createUI(JComponent component) {
		return _buttonUI;
	}

	/**
	 * Install the UI delegate for the given component
	 * 
	 * @param component
	 *            The component for which to install the ui delegate.
	 */
	public void installUI(JComponent component) {
		component.putClientProperty(SquarenessConstants.ROLLOVER_CLENT_PROPERTY_KEY, Boolean.FALSE);
		component.addMouseListener(SquarenessListenerFactory.getButtonRolloverMouseListener());
		super.installUI(component);
	}

	/**
	 * Uninstall the UI delegate.
	 *
	 * @param component
	 *            The component from which to uninstall the UI delegate.
	 */
	public void uninstallUI(JComponent component) {
		component.removeMouseListener(SquarenessListenerFactory.getButtonRolloverMouseListener());
		super.uninstallUI(component);
	}

	private static SquarenessCheckBoxUI _buttonUI = new SquarenessCheckBoxUI();
}