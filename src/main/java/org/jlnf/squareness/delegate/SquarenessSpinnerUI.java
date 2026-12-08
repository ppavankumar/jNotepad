package org.jlnf.squareness.delegate;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.MouseListener;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicSpinnerUI;

import org.jlnf.squareness.SquarenessConstants;

/**
 * The Squareness Spinner UI Delegate.
 */
public class SquarenessSpinnerUI extends BasicSpinnerUI {
	/**
	 * Create the UI delegate for the given component
	 * 
	 * @param component
	 *            The component for which to create the ui delegate
	 * @return The created ui delegate
	 */
	public static ComponentUI createUI(JComponent component) {
		return new SquarenessSpinnerUI();
	}

	/**
	 * Install the UI delegate for the given component.
	 *
	 * @param component
	 *            The component for which to install the UI delegate.
	 */
	public void installUI(JComponent component) {
		super.installUI(component);
		_nextButton.addActionListener(SwingUtilities.getUIActionMap(spinner).get("increment"));
		_nextButton.addMouseListener((MouseListener) SwingUtilities.getUIActionMap(spinner).get("increment"));
		_previousButton.addActionListener(SwingUtilities.getUIActionMap(spinner).get("decrement"));
		_previousButton.addMouseListener((MouseListener) SwingUtilities.getUIActionMap(spinner).get("decrement"));
	}

	/**
	 * Create the button which increases the value of the spinner.
	 *
	 * @return The created button
	 */
	protected Component createNextButton() {
		_nextButton = new JButton(UIManager.getIcon(SquarenessConstants.SPIN_UP_KEY));
		_nextButton.setPreferredSize(new Dimension(16, 16));
		_nextButton.setMinimumSize(new Dimension(5, 5));
		_nextButton.setHorizontalAlignment(SwingConstants.CENTER);
		_nextButton.setVerticalAlignment(SwingConstants.CENTER);
		return _nextButton;

	}

	/**
	 * Create the button which decreases the value of the spinner.
	 *
	 * @return The create button
	 */
	protected Component createPreviousButton() {
		_previousButton = new JButton(UIManager.getIcon(SquarenessConstants.SPIN_DOWN_KEY));
		_previousButton.setPreferredSize(new Dimension(16, 16));
		_previousButton.setMinimumSize(new Dimension(5, 5));
		_previousButton.setHorizontalAlignment(SwingConstants.CENTER);
		_previousButton.setVerticalAlignment(SwingConstants.CENTER);
		return _previousButton;
	}

	private JButton _previousButton;
	private JButton _nextButton;

}