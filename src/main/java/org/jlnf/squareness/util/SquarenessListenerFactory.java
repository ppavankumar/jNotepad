package org.jlnf.squareness.util;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.AbstractButton;

import org.jlnf.squareness.SquarenessConstants;

/**
 * SquarenessListenerFactory is a static factory that creates and manages all
 * general purpose listeners used by the Look And Feel such as the button
 * rollover listener.
 */
public class SquarenessListenerFactory {
	public static MouseListener getButtonRolloverMouseListener() {
		if (_buttonRolloverMouseListener == null) {
			_buttonRolloverMouseListener = new ButtonRolloverMouseListener();
		}

		return _buttonRolloverMouseListener;
	}

	private static MouseListener _buttonRolloverMouseListener;

	private static class ButtonRolloverMouseListener extends MouseAdapter {
		/**
		 * Invoked when the mouse enters a component.
		 */
		public void mouseEntered(MouseEvent e) {
			AbstractButton button = ((AbstractButton) e.getSource());
			button.putClientProperty(SquarenessConstants.ROLLOVER_CLENT_PROPERTY_KEY, Boolean.TRUE);
			button.repaint();
		}

		/**
		 * Invoked when the mouse exits a component.
		 */
		public void mouseExited(MouseEvent e) {
			AbstractButton button = ((AbstractButton) e.getSource());
			button.putClientProperty(SquarenessConstants.ROLLOVER_CLENT_PROPERTY_KEY, Boolean.FALSE);
			button.repaint();
		}
	}
}