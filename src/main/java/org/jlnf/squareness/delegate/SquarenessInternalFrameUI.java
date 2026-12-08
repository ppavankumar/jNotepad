package org.jlnf.squareness.delegate;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyVetoException;

import javax.swing.JComponent;
import javax.swing.JInternalFrame;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicInternalFrameUI;

import org.jlnf.squareness.util.SquarenessTitlePane;

/**
 * The Squareness Internal Frame UI delegate.
 */
public class SquarenessInternalFrameUI extends BasicInternalFrameUI {
	/**
	 * Create the UI delegate for the given component
	 * 
	 * @param component
	 *            The component for which to create the ui delegate
	 * @return The created ui delegate
	 */
	public static ComponentUI createUI(JComponent component) {
		return new SquarenessInternalFrameUI((JInternalFrame) component);
	}

	/**
	 * Create the UI delegate.
	 *
	 * @param internalFrame
	 *            The internal frame this delegate will be used for.
	 */
	public SquarenessInternalFrameUI(JInternalFrame internalFrame) {
		super(internalFrame);
	}

	/**
	 * Create the title bar of the internal frame.
	 *
	 * @param internalFrame
	 *            The internalframe for which to create the title bar.
	 * @return The created title bar.
	 */
	protected JComponent createNorthPane(JInternalFrame internalFrame) {
		_titlePane = new SquarenessInternalFrameTitlePane(internalFrame);
		return _titlePane;
	}

	/**
	 * The class for title bars of internal frames.
	 */
	protected static class SquarenessInternalFrameTitlePane extends SquarenessTitlePane {
		public SquarenessInternalFrameTitlePane(JInternalFrame frame) {
			_frame = frame;
			_frame.addPropertyChangeListener(new PropertyChangeListener() {
				public void propertyChange(PropertyChangeEvent evt) {
					update();
					_frame.revalidate();
					_frame.repaint();
				}
			});
		}

		public boolean isLeftToRight() {
			return _frame.getComponentOrientation().isLeftToRight();
		}

		protected boolean isIconifiable() {
			return _frame.isIconifiable();
		}

		protected boolean isMaximizable() {
			return _frame.isMaximizable();
		}

		protected boolean isClosable() {
			return _frame.isClosable();
		}

		protected void close() {
			if (isClosable()) {
				_frame.doDefaultCloseAction();
			}
		}

		protected void iconify() {
			if (isIconifiable()) {
				if (!isIconified()) {
					try {
						_frame.setIcon(true);
					} catch (PropertyVetoException e1) {
					}
				} else {
					try {
						_frame.setIcon(false);
					} catch (PropertyVetoException e1) {
					}
				}
			}
		}

		protected void maximize() {
			if (isMaximizable()) {
				if (!isMaximized()) {
					try {
						_frame.setMaximum(true);
					} catch (PropertyVetoException e5) {
					}
				} else {
					try {
						_frame.setMaximum(false);
					} catch (PropertyVetoException e6) {
					}
				}
			}
		}

		protected void restore() {
			if (isMaximizable() && isMaximized()) {
				try {
					_frame.setMaximum(false);
				} catch (PropertyVetoException e4) {
				}
			} else if (isIconifiable() && isIconified()) {
				try {
					_frame.setIcon(false);
				} catch (PropertyVetoException e4) {
				}
			}
		}

		protected boolean isMaximized() {
			return _frame.isMaximum();
		}

		protected boolean isIconified() {
			return _frame.isIcon();
		}

		protected String getTitle() {
			return _frame.getTitle();
		}

		private JInternalFrame _frame;
	}

	private SquarenessInternalFrameTitlePane _titlePane;
}