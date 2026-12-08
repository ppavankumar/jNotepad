package org.jlnf.squareness.delegate;

import java.awt.Graphics;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;

import org.jlnf.squareness.SquarenessConstants;
import org.jlnf.squareness.util.SquarenessBorderFactory;
import org.jlnf.squareness.util.SquarenessButtonPainter;
import org.jlnf.squareness.util.SquarenessListenerFactory;

/**
 * The Squareness Button UI delegate.
 */
public class SquarenessButtonUI extends BasicButtonUI {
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
	 * Uninstall the UI delegate
	 *
	 * @param component
	 *            The component from which to uninstall the UI delegate.
	 */
	public void uninstallUI(JComponent component) {
		component.removeMouseListener(SquarenessListenerFactory.getButtonRolloverMouseListener());
		super.uninstallUI(component);
	}

	/**
	 * Paint the component.
	 * 
	 * @param graphics
	 *            The graphics resource used to paint the component
	 * @param component
	 *            The component to paint.
	 */
	public void paint(Graphics graphics, JComponent component) {
		if (!"yes".equals(component.getClientProperty(SquarenessConstants.CHECKED_FOR_JEDIT_ROLLOVER))) {
			component.putClientProperty(SquarenessConstants.CHECKED_FOR_JEDIT_ROLLOVER, "yes");
			boolean jEditRolloverButton = false;
			Class currentClass = component.getClass();
			String currentClassName = currentClass.getName();
			while (!jEditRolloverButton && currentClass != null
					&& !(currentClassName.startsWith("java.") || currentClassName.startsWith("javax."))) {
				if ("org.gjt.sp.jedit.gui.RolloverButton".equals(currentClass.getName())) {
					jEditRolloverButton = true;
				} else {
					currentClass = currentClass.getSuperclass();
				}
			}
			if (jEditRolloverButton) {
				component.setBorder(SquarenessBorderFactory.getButtonRolloverBorder());
			}
		}

		SquarenessButtonPainter.paintButton(graphics, (AbstractButton) component);
		super.paint(graphics, component);
	}

	/**
	 * One instance handles all buttons.
	 */
	private static SquarenessButtonUI _buttonUI = new SquarenessButtonUI();
}