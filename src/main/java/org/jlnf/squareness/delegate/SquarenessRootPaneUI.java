package org.jlnf.squareness.delegate;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.LayoutManager2;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.LookAndFeel;
import javax.swing.SwingUtilities;
import javax.swing.event.MouseInputListener;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicRootPaneUI;

import org.jlnf.squareness.SquarenessLookAndFeel;
import org.jlnf.squareness.util.SquarenessTitlePane;

/**
 * <p>
 * The bigger part of this ui delegate is a copy of MetalRootPaneUI, which is
 * unfortunately not suited for subclassing.
 * </p>
 * <p>
 * The only Squareness-Part of this is the SquarenessFrameTitlePane which is
 * defined as an inner class of this one and is used in createTitlePane. Had the
 * original authors of MetalRootPaneUI thought of making that method protected
 * this ui delegate would look nice and crisp.
 * </p>
 */
public class SquarenessRootPaneUI extends BasicRootPaneUI {
	public static ComponentUI createUI(JComponent c) {
		return new SquarenessRootPaneUI();
	}

	/**
	 * Keys to lookup borders in defaults table.
	 */
	private static final String[] borderKeys = new String[] { null, "RootPane.frameBorder",
			"RootPane.plainDialogBorder", "RootPane.informationDialogBorder", "RootPane.errorDialogBorder",
			"RootPane.colorChooserDialogBorder", "RootPane.fileChooserDialogBorder", "RootPane.questionDialogBorder",
			"RootPane.warningDialogBorder" };
	/**
	 * The amount of space (in pixels) that the cursor is changed on.
	 */
	private static final int CORNER_DRAG_WIDTH = 16;

	/**
	 * Region from edges that dragging is active from.
	 */
	private static final int BORDER_DRAG_THICKNESS = 5;

	/**
	 * Window the <code>JRootPane</code> is in.
	 */
	private Window _window;

	/**
	 * <code>JComponent</code> providing _window decorations. This will be null
	 * if not providing _window decorations.
	 */
	private JComponent _titlePane;

	/**
	 * <code>MouseInputListener</code> that is added to the parent
	 * <code>Window</code> the <code>JRootPane</code> is contained in.
	 */
	private MouseInputListener _mouseInputListener;

	/**
	 * The <code>LayoutManager</code> that is set on the <code>JRootPane</code>.
	 */
	private LayoutManager _layoutManager;

	/**
	 * <code>LayoutManager</code> of the <code>JRootPane</code> before we
	 * replaced it.
	 */
	private LayoutManager _savedOldLayout;

	/**
	 * <code>JRootPane</code> providing the look and feel for.
	 */
	private JRootPane _root;

	/**
	 * <code>Cursor</code> used to track the cursor set by the user. This is
	 * initially <code>Cursor.DEFAULT_CURSOR</code>.
	 */
	private Cursor _lastCursor = Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR);

	/**
	 * Invokes supers implementation of <code>installUI</code> to install the
	 * necessary state onto the passed in <code>JRootPane</code> to render the
	 * metal look and feel implementation of <code>RootPaneUI</code>. If the
	 * <code>windowDecorationStyle</code> property of the <code>JRootPane</code>
	 * is other than <code>JRootPane.NONE</code>, this will add a custom
	 * <code>Component</code> to render the widgets to <code>JRootPane</code>,
	 * as well as installing a custom <code>Border</code> and
	 * <code>LayoutManager</code> on the <code>JRootPane</code>.
	 *
	 * @param c
	 *            the JRootPane to install state onto
	 */
	public void installUI(JComponent c) {
		super.installUI(c);
		_root = (JRootPane) c;
		int style = _root.getWindowDecorationStyle();
		if (style != JRootPane.NONE) {
			installClientDecorations(_root);
		}
	}

	/**
	 * Invokes supers implementation to uninstall any of its state. This will
	 * also reset the <code>LayoutManager</code> of the <code>JRootPane</code>.
	 * If a <code>Component</code> has been added to the <code>JRootPane</code>
	 * to render the _window decoration style, this method will remove it.
	 * Similarly, this will revert the Border and LayoutManager of the
	 * <code>JRootPane</code> to what it was before <code>installUI</code> was
	 * invoked.
	 *
	 * @param c
	 *            the JRootPane to uninstall state from
	 */
	public void uninstallUI(JComponent c) {
		super.uninstallUI(c);
		uninstallClientDecorations(_root);

		_layoutManager = null;
		_mouseInputListener = null;
		_root = null;
	}

	/**
	 * Installs the appropriate <code>Border</code> onto the
	 * <code>JRootPane</code>.
	 */
	void installBorder(JRootPane root) {
		int style = root.getWindowDecorationStyle();

		if (style == JRootPane.NONE) {
			LookAndFeel.uninstallBorder(root);
		} else {
			LookAndFeel.installBorder(root, borderKeys[style]);
		}
	}

	/**
	 * Removes any border that may have been installed.
	 */
	private void uninstallBorder(JRootPane root) {
		LookAndFeel.uninstallBorder(root);
	}

	/**
	 * Installs the necessary Listeners on the parent <code>Window</code>, if
	 * there is one.
	 * <p/>
	 * This takes the parent so that cleanup can be done from
	 * <code>removeNotify</code>, at which point the parent hasn't been reset
	 * yet.
	 *
	 * @param parent
	 *            The parent of the JRootPane
	 */
	private void installWindowListeners(JRootPane root, Component parent) {
		if (parent instanceof Window) {
			_window = (Window) parent;
		} else {
			_window = SwingUtilities.getWindowAncestor(parent);
		}
		if (_window != null) {
			if (_mouseInputListener == null) {
				_mouseInputListener = createWindowMouseInputListener();
			}
			_window.addMouseListener(_mouseInputListener);
			_window.addMouseMotionListener(_mouseInputListener);
		}
	}

	/**
	 * Uninstalls the necessary Listeners on the <code>Window</code> the
	 * Listeners were last installed on.
	 */
	private void uninstallWindowListeners() {
		if (_window != null) {
			_window.removeMouseListener(_mouseInputListener);
			_window.removeMouseMotionListener(_mouseInputListener);
		}
	}

	/**
	 * Installs the appropriate LayoutManager on the <code>JRootPane</code> to
	 * render the _window decorations.
	 */
	private void installLayout(JRootPane root) {
		if (_layoutManager == null) {
			_layoutManager = createLayoutManager();
		}
		_savedOldLayout = root.getLayout();
		root.setLayout(_layoutManager);
	}

	/**
	 * Uninstalls the previously installed <code>LayoutManager</code>.
	 */
	private void uninstallLayout(JRootPane root) {
		if (_savedOldLayout != null) {
			root.setLayout(_savedOldLayout);
			_savedOldLayout = null;
		}
	}

	/**
	 * Installs the necessary state onto the JRootPane to render client
	 * decorations. This is ONLY invoked if the <code>JRootPane</code> has a
	 * decoration style other than <code>JRootPane.NONE</code>.
	 */
	private void installClientDecorations(JRootPane root) {
		installBorder(root);

		JComponent titlePane = createTitlePane(root);

		setTitlePane(root, titlePane);
		installWindowListeners(root, root.getParent());
		installLayout(root);
		if (_window != null) {
			root.revalidate();
			root.repaint();
		}
	}

	/**
	 * Uninstalls any state that <code>installClientDecorations</code> has
	 * installed.
	 * <p/>
	 * NOTE: This may be called if you haven't installed client decorations yet
	 * (ie before <code>installClientDecorations</code> has been invoked).
	 */
	private void uninstallClientDecorations(JRootPane root) {
		uninstallBorder(root);
		uninstallWindowListeners();
		setTitlePane(root, null);
		uninstallLayout(root);
		// We have to revalidate/repaint _root if the style is JRootPane.NONE
		// only. When we needs to call revalidate/repaint with other styles
		// the installClientDecorations is always called after this method
		// imediatly and it will cause the revalidate/repaint at the proper
		// time.
		int style = root.getWindowDecorationStyle();
		if (style == JRootPane.NONE) {
			root.repaint();
			root.revalidate();
		}
		// Reset the cursor, as we may have changed it to a resize cursor
		if (_window != null) {
			_window.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
		}
		_window = null;
	}

	/**
	 * Returns the <code>JComponent</code> to render the _window decoration
	 * style.
	 */
	private JComponent createTitlePane(JRootPane root) {
		return new SquarenessFrameTitlePane(root);
	}

	/**
	 * Returns a <code>MouseListener</code> that will be added to the
	 * <code>Window</code> containing the <code>JRootPane</code>.
	 */
	private MouseInputListener createWindowMouseInputListener() {
		return new MouseInputHandler();
	}

	/**
	 * Returns a <code>LayoutManager</code> that will be set on the
	 * <code>JRootPane</code>.
	 */
	private LayoutManager createLayoutManager() {
		return new MetalRootLayout();
	}

	/**
	 * Sets the _window title pane -- the JComponent used to provide a plaf a
	 * way to override the native operating system's _window title pane with one
	 * whose look and feel are controlled by the plaf. The plaf creates and sets
	 * this value; the default is null, implying a native operating system
	 * _window title pane.
	 */
	private void setTitlePane(JRootPane root, JComponent titlePane) {
		JLayeredPane layeredPane = root.getLayeredPane();
		JComponent oldTitlePane = getTitlePane();

		if (oldTitlePane != null) {
			oldTitlePane.setVisible(false);
			layeredPane.remove(oldTitlePane);
		}
		if (titlePane != null) {
			layeredPane.add(titlePane, JLayeredPane.FRAME_CONTENT_LAYER);
			titlePane.setVisible(true);
		}
		this._titlePane = titlePane;
	}

	/**
	 * Returns the <code>JComponent</code> rendering the title pane. If this
	 * returns null, it implies there is no need to render _window decorations.
	 *
	 * @return the current _window title pane, or null
	 * @see #setTitlePane
	 */
	private JComponent getTitlePane() {
		return _titlePane;
	}

	/**
	 * Returns the <code>JRootPane</code> we're providing the look and feel for.
	 */
	private JRootPane getRootPane() {
		return _root;
	}

	/**
	 * Invoked when a property changes. <code>MetalRootPaneUI</code> is
	 * primarily interested in events originating from the
	 * <code>JRootPane</code> it has been installed on identifying the property
	 * <code>windowDecorationStyle</code>. If the
	 * <code>windowDecorationStyle</code> has changed to a value other than
	 * <code>JRootPane.NONE</code>, this will add a <code>Component</code> to
	 * the <code>JRootPane</code> to render the _window decorations, as well as
	 * installing a <code>Border</code> on the <code>JRootPane</code>. On the
	 * other hand, if the <code>windowDecorationStyle</code> has changed to
	 * <code>JRootPane.NONE</code>, this will remove the <code>Component</code>
	 * that has been added to the <code>JRootPane</code> as well resetting the
	 * Border to what it was before <code>installUI</code> was invoked.
	 *
	 * @param e
	 *            A PropertyChangeEvent object describing the event source and
	 *            the property that has changed.
	 */
	public void propertyChange(PropertyChangeEvent e) {
		super.propertyChange(e);

		String propertyName = e.getPropertyName();
		if (propertyName == null) {
			return;
		}

		if (propertyName.equals("windowDecorationStyle")) {
			JRootPane root = (JRootPane) e.getSource();
			int style = root.getWindowDecorationStyle();

			// This is potentially more than needs to be done,
			// but it rarely happens and makes the install/uninstall process
			// simpler. MetalTitlePane also assumes it will be recreated if
			// the decoration style changes.
			uninstallClientDecorations(root);
			if (style != JRootPane.NONE) {
				installClientDecorations(root);
			}
		} else if (propertyName.equals("ancestor")) {
			uninstallWindowListeners();
			if (((JRootPane) e.getSource()).getWindowDecorationStyle() != JRootPane.NONE) {
				installWindowListeners(_root, _root.getParent());
			}
		}
		return;
	}

	/**
	 * A custom layout manager that is responsible for the layout of
	 * layeredPane, glassPane, menuBar and _titlePane, if one has been
	 * installed.
	 */
	// NOTE: Ideally this would extends JRootPane.RootLayout, but that
	// would force this to be non-static.
	private static class MetalRootLayout implements LayoutManager2 {
		/**
		 * Returns the amount of space the layout would like to have.
		 *
		 * @param parent
		 *            the Container for which this layout manager is being used
		 * @return a Dimension object containing the layout's preferred size
		 */
		public Dimension preferredLayoutSize(Container parent) {
			Dimension cpd, mbd, tpd;
			int cpWidth = 0;
			int cpHeight = 0;
			int mbWidth = 0;
			int mbHeight = 0;
			int tpWidth = 0;
			int tpHeight = 0;
			Insets i = parent.getInsets();
			JRootPane root = (JRootPane) parent;

			if (root.getContentPane() != null) {
				cpd = root.getContentPane().getPreferredSize();
			} else {
				cpd = root.getSize();
			}
			if (cpd != null) {
				cpWidth = cpd.width;
				cpHeight = cpd.height;
			}

			if (root.getJMenuBar() != null) {
				mbd = root.getJMenuBar().getPreferredSize();
				if (mbd != null) {
					mbWidth = mbd.width;
					mbHeight = mbd.height;
				}
			}

			if (root.getWindowDecorationStyle() != JRootPane.NONE && (root.getUI() instanceof SquarenessRootPaneUI)) {
				JComponent titlePane = ((SquarenessRootPaneUI) root.getUI()).getTitlePane();
				if (titlePane != null) {
					tpd = titlePane.getPreferredSize();
					if (tpd != null) {
						tpWidth = tpd.width;
						tpHeight = tpd.height;
					}
				}
			}

			return new Dimension(Math.max(Math.max(cpWidth, mbWidth), tpWidth) + i.left + i.right,
					cpHeight + mbHeight + tpHeight + i.top + i.bottom);
		}

		/**
		 * Returns the minimum amount of space the layout needs.
		 *
		 * @param parent
		 *            the Container for which this layout manager is being used
		 * @return a Dimension object containing the layout's minimum size
		 */
		public Dimension minimumLayoutSize(Container parent) {
			Dimension cpd, mbd, tpd;
			int cpWidth = 0;
			int cpHeight = 0;
			int mbWidth = 0;
			int mbHeight = 0;
			int tpWidth = 0;
			Insets i = parent.getInsets();
			JRootPane root = (JRootPane) parent;

			if (root.getContentPane() != null) {
				cpd = root.getContentPane().getMinimumSize();
			} else {
				cpd = root.getSize();
			}
			if (cpd != null) {
				cpWidth = cpd.width;
				cpHeight = cpd.height;
			}

			if (root.getJMenuBar() != null) {
				mbd = root.getJMenuBar().getMinimumSize();
				if (mbd != null) {
					mbWidth = mbd.width;
					mbHeight = mbd.height;
				}
			}
			if (root.getWindowDecorationStyle() != JRootPane.NONE && (root.getUI() instanceof SquarenessRootPaneUI)) {
				JComponent titlePane = ((SquarenessRootPaneUI) root.getUI()).getTitlePane();
				if (titlePane != null) {
					tpd = titlePane.getMinimumSize();
					if (tpd != null) {
						tpWidth = tpd.width;
					}
				}
			}

			return new Dimension(Math.max(Math.max(cpWidth, mbWidth), tpWidth) + i.left + i.right,
					cpHeight + mbHeight + tpWidth + i.top + i.bottom);
		}

		/**
		 * Returns the maximum amount of space the layout can use.
		 *
		 * @param target
		 *            parent the Container for which this layout manager is
		 *            being used
		 * @return a Dimension object containing the layout's maximum size
		 */
		public Dimension maximumLayoutSize(Container target) {
			Dimension cpd, mbd, tpd;
			int cpWidth = Integer.MAX_VALUE;
			int cpHeight = Integer.MAX_VALUE;
			int mbWidth = Integer.MAX_VALUE;
			int mbHeight = Integer.MAX_VALUE;
			int tpWidth = Integer.MAX_VALUE;
			int tpHeight = Integer.MAX_VALUE;
			Insets i = target.getInsets();
			JRootPane root = (JRootPane) target;

			if (root.getContentPane() != null) {
				cpd = root.getContentPane().getMaximumSize();
				if (cpd != null) {
					cpWidth = cpd.width;
					cpHeight = cpd.height;
				}
			}

			if (root.getJMenuBar() != null) {
				mbd = root.getJMenuBar().getMaximumSize();
				if (mbd != null) {
					mbWidth = mbd.width;
					mbHeight = mbd.height;
				}
			}

			if (root.getWindowDecorationStyle() != JRootPane.NONE && (root.getUI() instanceof SquarenessRootPaneUI)) {
				JComponent titlePane = ((SquarenessRootPaneUI) root.getUI()).getTitlePane();
				if (titlePane != null) {
					tpd = titlePane.getMaximumSize();
					if (tpd != null) {
						tpWidth = tpd.width;
						tpHeight = tpd.height;
					}
				}
			}

			int maxHeight = Math.max(Math.max(cpHeight, mbHeight), tpHeight);
			// Only overflows if 3 real non-MAX_VALUE heights, sum to >
			// MAX_VALUE
			// Only will happen if sums to more than 2 billion units. Not
			// likely.
			if (maxHeight != Integer.MAX_VALUE) {
				maxHeight = cpHeight + mbHeight + tpHeight + i.top + i.bottom;
			}

			int maxWidth = Math.max(Math.max(cpWidth, mbWidth), tpWidth);
			// Similar overflow comment as above
			if (maxWidth != Integer.MAX_VALUE) {
				maxWidth += i.left + i.right;
			}

			return new Dimension(maxWidth, maxHeight);
		}

		/**
		 * Instructs the layout manager to perform the layout for the specified
		 * container.
		 *
		 * @param parent
		 *            the Container for which this layout manager is being used
		 */
		public void layoutContainer(Container parent) {
			JRootPane root = (JRootPane) parent;
			Rectangle b = root.getBounds();
			Insets i = root.getInsets();
			int nextY = 0;
			int w = b.width - i.right - i.left;
			int h = b.height - i.top - i.bottom;

			if (root.getLayeredPane() != null) {
				root.getLayeredPane().setBounds(i.left, i.top, w, h);
			}
			if (root.getGlassPane() != null) {
				root.getGlassPane().setBounds(i.left, i.top, w, h);
			}
			// Note: This is laying out the children in the layeredPane,
			// technically, these are not our children.
			if (root.getWindowDecorationStyle() != JRootPane.NONE && (root.getUI() instanceof SquarenessRootPaneUI)) {
				JComponent titlePane = ((SquarenessRootPaneUI) root.getUI()).getTitlePane();
				if (titlePane != null) {
					Dimension tpd = titlePane.getPreferredSize();
					if (tpd != null) {
						int tpHeight = tpd.height;
						titlePane.setBounds(0, 0, w, tpHeight);
						nextY += tpHeight;
					}
				}
			}
			if (root.getJMenuBar() != null) {
				Dimension mbd = root.getJMenuBar().getPreferredSize();
				root.getJMenuBar().setBounds(0, nextY, w, mbd.height);
				nextY += mbd.height;
			}
			if (root.getContentPane() != null) {
				root.getContentPane().setBounds(0, nextY, w, h < nextY ? 0 : h - nextY);
			}
		}

		public void addLayoutComponent(String name, Component comp) {
		}

		public void removeLayoutComponent(Component comp) {
		}

		public void addLayoutComponent(Component comp, Object constraints) {
		}

		public float getLayoutAlignmentX(Container target) {
			return 0.0f;
		}

		public float getLayoutAlignmentY(Container target) {
			return 0.0f;
		}

		public void invalidateLayout(Container target) {
		}
	}

	/**
	 * Maps from positions to cursor type. Refer to calculateCorner and
	 * calculatePosition for details of this.
	 */
	private static final int[] cursorMapping = new int[] { Cursor.NW_RESIZE_CURSOR, Cursor.NW_RESIZE_CURSOR,
			Cursor.N_RESIZE_CURSOR, Cursor.NE_RESIZE_CURSOR, Cursor.NE_RESIZE_CURSOR, Cursor.NW_RESIZE_CURSOR, 0, 0, 0,
			Cursor.NE_RESIZE_CURSOR, Cursor.W_RESIZE_CURSOR, 0, 0, 0, Cursor.E_RESIZE_CURSOR, Cursor.SW_RESIZE_CURSOR,
			0, 0, 0, Cursor.SE_RESIZE_CURSOR, Cursor.SW_RESIZE_CURSOR, Cursor.SW_RESIZE_CURSOR, Cursor.S_RESIZE_CURSOR,
			Cursor.SE_RESIZE_CURSOR, Cursor.SE_RESIZE_CURSOR };

	/**
	 * MouseInputHandler is responsible for handling resize/moving of the
	 * Window. It sets the cursor directly on the Window when then mouse moves
	 * over a hot spot.
	 */
	private class MouseInputHandler implements MouseInputListener {
		/**
		 * Set to true if the drag operation is moving the _window.
		 */
		private boolean isMovingWindow;

		/**
		 * Used to determine the corner the resize is occuring from.
		 */
		private int dragCursor;

		/**
		 * X location the mouse went down on for a drag operation.
		 */
		private int dragOffsetX;

		/**
		 * Y location the mouse went down on for a drag operation.
		 */
		private int dragOffsetY;

		/**
		 * Width of the _window when the drag started.
		 */
		private int dragWidth;

		/**
		 * Height of the _window when the drag started.
		 */
		private int dragHeight;

		public void mousePressed(MouseEvent ev) {
			JRootPane rootPane = getRootPane();

			if (rootPane.getWindowDecorationStyle() == JRootPane.NONE) {
				return;
			}
			Point dragWindowOffset = ev.getPoint();
			Window w = (Window) ev.getSource();
			if (w != null) {
				w.toFront();
			}
			Point convertedDragWindowOffset = SwingUtilities.convertPoint(w, dragWindowOffset, getTitlePane());

			Frame f = null;
			Dialog d = null;

			if (w instanceof Frame) {
				f = (Frame) w;
			} else if (w instanceof Dialog) {
				d = (Dialog) w;
			}

			int frameState = (f != null) ? f.getExtendedState() : 0;

			if (getTitlePane() != null && getTitlePane().contains(convertedDragWindowOffset)) {
				if ((f != null && ((frameState & Frame.MAXIMIZED_BOTH) == 0) || (d != null))
						&& dragWindowOffset.y >= BORDER_DRAG_THICKNESS && dragWindowOffset.x >= BORDER_DRAG_THICKNESS
						&& dragWindowOffset.x < w.getWidth() - BORDER_DRAG_THICKNESS) {
					isMovingWindow = true;
					dragOffsetX = dragWindowOffset.x;
					dragOffsetY = dragWindowOffset.y;
				}
			} else if (f != null && f.isResizable() && ((frameState & Frame.MAXIMIZED_BOTH) == 0)
					|| (d != null && d.isResizable())) {
				dragOffsetX = dragWindowOffset.x;
				dragOffsetY = dragWindowOffset.y;
				dragWidth = w.getWidth();
				dragHeight = w.getHeight();
				dragCursor = getCursor(calculateCorner(w, dragWindowOffset.x, dragWindowOffset.y));
			}
		}

		public void mouseReleased(MouseEvent ev) {
			if (dragCursor != 0 && _window != null && !_window.isValid()) {
				// Some Window systems validate as you resize, others won't,
				// thus the check for validity before repainting.
				_window.validate();
				getRootPane().repaint();
			}
			isMovingWindow = false;
			dragCursor = 0;
		}

		public void mouseMoved(MouseEvent ev) {
			JRootPane root = getRootPane();

			if (root.getWindowDecorationStyle() == JRootPane.NONE) {
				return;
			}

			Window w = (Window) ev.getSource();

			Frame f = null;
			Dialog d = null;

			if (w instanceof Frame) {
				f = (Frame) w;
			} else if (w instanceof Dialog) {
				d = (Dialog) w;
			}

			// Update the cursor
			int cursor = getCursor(calculateCorner(w, ev.getX(), ev.getY()));

			if (cursor != 0 && ((f != null && (f.isResizable() && (f.getExtendedState() & Frame.MAXIMIZED_BOTH) == 0))
					|| (d != null && d.isResizable()))) {
				w.setCursor(Cursor.getPredefinedCursor(cursor));
			} else {
				w.setCursor(_lastCursor);
			}
		}

		private void adjust(Rectangle bounds, Dimension min, int deltaX, int deltaY, int deltaWidth, int deltaHeight) {
			bounds.x += deltaX;
			bounds.y += deltaY;
			bounds.width += deltaWidth;
			bounds.height += deltaHeight;
			if (min != null) {
				if (bounds.width < min.width) {
					int correction = min.width - bounds.width;
					if (deltaX != 0) {
						bounds.x -= correction;
					}
					bounds.width = min.width;
				}
				if (bounds.height < min.height) {
					int correction = min.height - bounds.height;
					if (deltaY != 0) {
						bounds.y -= correction;
					}
					bounds.height = min.height;
				}
			}
		}

		public void mouseDragged(MouseEvent ev) {
			Window w = (Window) ev.getSource();
			Point pt = ev.getPoint();

			if (isMovingWindow) {
				Point windowPt = w.getLocationOnScreen();

				windowPt.x += pt.x - dragOffsetX;
				windowPt.y += pt.y - dragOffsetY;
				w.setLocation(windowPt);
			} else if (dragCursor != 0) {
				Rectangle r = w.getBounds();
				Rectangle startBounds = new Rectangle(r);
				Dimension min = w.getMinimumSize();

				switch (dragCursor) {
				case Cursor.E_RESIZE_CURSOR:
					adjust(r, min, 0, 0, pt.x + (dragWidth - dragOffsetX) - r.width, 0);
					break;
				case Cursor.S_RESIZE_CURSOR:
					adjust(r, min, 0, 0, 0, pt.y + (dragHeight - dragOffsetY) - r.height);
					break;
				case Cursor.N_RESIZE_CURSOR:
					adjust(r, min, 0, pt.y - dragOffsetY, 0, -(pt.y - dragOffsetY));
					break;
				case Cursor.W_RESIZE_CURSOR:
					adjust(r, min, pt.x - dragOffsetX, 0, -(pt.x - dragOffsetX), 0);
					break;
				case Cursor.NE_RESIZE_CURSOR:
					adjust(r, min, 0, pt.y - dragOffsetY, pt.x + (dragWidth - dragOffsetX) - r.width,
							-(pt.y - dragOffsetY));
					break;
				case Cursor.SE_RESIZE_CURSOR:
					adjust(r, min, 0, 0, pt.x + (dragWidth - dragOffsetX) - r.width,
							pt.y + (dragHeight - dragOffsetY) - r.height);
					break;
				case Cursor.NW_RESIZE_CURSOR:
					adjust(r, min, pt.x - dragOffsetX, pt.y - dragOffsetY, -(pt.x - dragOffsetX),
							-(pt.y - dragOffsetY));
					break;
				case Cursor.SW_RESIZE_CURSOR:
					adjust(r, min, pt.x - dragOffsetX, 0, -(pt.x - dragOffsetX),
							pt.y + (dragHeight - dragOffsetY) - r.height);
					break;
				default:
					break;
				}
				if (!r.equals(startBounds)) {
					w.setBounds(r);
					// Defer repaint/validate on mouseReleased unless dynamic
					// layout is active.
					if (Toolkit.getDefaultToolkit().isDynamicLayoutActive()) {
						w.validate();
						getRootPane().repaint();
					}
				}
			}
		}

		public void mouseEntered(MouseEvent ev) {
			Window w = (Window) ev.getSource();
			_lastCursor = w.getCursor();
			mouseMoved(ev);
		}

		public void mouseExited(MouseEvent ev) {
			Window w = (Window) ev.getSource();
			w.setCursor(_lastCursor);
		}

		public void mouseClicked(MouseEvent ev) {
			Window w = (Window) ev.getSource();
			Frame f = null;

			if (w instanceof Frame) {
				f = (Frame) w;
			} else {
				return;
			}

			Point convertedPoint = SwingUtilities.convertPoint(w, ev.getPoint(), getTitlePane());

			int state = f.getExtendedState();
			if (getTitlePane() != null && getTitlePane().contains(convertedPoint)) {
				if ((ev.getClickCount() % 2) == 0 && ((ev.getModifiers() & InputEvent.BUTTON1_MASK) != 0)) {
					if (f.isResizable()) {
						if ((state & Frame.MAXIMIZED_BOTH) != 0) {
							f.setExtendedState(state & ~Frame.MAXIMIZED_BOTH);
						} else {
							f.setExtendedState(state | Frame.MAXIMIZED_BOTH);
						}
						return;
					}
				}
			}
		}

		/**
		 * Returns the corner that contains the point <code>x</code>,
		 * <code>y</code>, or -1 if the position doesn't match a corner.
		 */
		private int calculateCorner(Component c, int x, int y) {
			int xPosition = calculatePosition(x, c.getWidth());
			int yPosition = calculatePosition(y, c.getHeight());

			if (xPosition == -1 || yPosition == -1) {
				return -1;
			}
			return yPosition * 5 + xPosition;
		}

		/**
		 * Returns the Cursor to render for the specified corner. This returns 0
		 * if the corner doesn't map to a valid Cursor
		 */
		private int getCursor(int corner) {
			if (corner == -1) {
				return 0;
			}
			return cursorMapping[corner];
		}

		/**
		 * Returns an integer indicating the position of <code>spot</code> in
		 * <code>width</code>. The return value will be: 0 if <
		 * BORDER_DRAG_THICKNESS 1 if < CORNER_DRAG_WIDTH 2 if >=
		 * CORNER_DRAG_WIDTH && < width - BORDER_DRAG_THICKNESS 3 if >= width -
		 * CORNER_DRAG_WIDTH 4 if >= width - BORDER_DRAG_THICKNESS 5 otherwise
		 */
		private int calculatePosition(int spot, int width) {
			if (spot < BORDER_DRAG_THICKNESS) {
				return 0;
			}
			if (spot < CORNER_DRAG_WIDTH) {
				return 1;
			}
			if (spot >= (width - BORDER_DRAG_THICKNESS)) {
				return 4;
			}
			if (spot >= (width - CORNER_DRAG_WIDTH)) {
				return 3;
			}
			return 2;
		}
	}

	/**
	 * The only Squareness part of this ui delegate - the one thing this is all
	 * about : the title pane.
	 */
	private static class SquarenessFrameTitlePane extends SquarenessTitlePane {
		public SquarenessFrameTitlePane(JRootPane rootPane) {
			_rootPane = rootPane;
		}

		public void addNotify() {
			super.addNotify();

			_window = SwingUtilities.getWindowAncestor(this);
			_window.addPropertyChangeListener(new PropertyChangeListener() {
				public void propertyChange(PropertyChangeEvent evt) {
					update();
					_window.repaint();
				}
			});
			_rootPane.addPropertyChangeListener(new PropertyChangeListener() {
				public void propertyChange(PropertyChangeEvent evt) {
					update();
					_window.repaint();
				}
			});
		}

		/**
		 * Calls the UI delegate's paint method, if the UI delegate is non-
		 * <code>null</code>. We pass the delegate a copy of the
		 * <code>Graphics</code> object to protect the rest of the paint code
		 * from irrevocable changes (for example,
		 * <code>Graphics.translate</code>).
		 * <p/>
		 * If you override this in a subclass you should not make permanent
		 * changes to the passed in <code>Graphics</code>. For example, you
		 * should not alter the clip <code>Rectangle</code> or modify the
		 * transform. If you need to do these operations you may find it easier
		 * to create a new <code>Graphics</code> from the passed in
		 * <code>Graphics</code> and manipulate it. Further, if you do not
		 * invoker super's implementation you must honor the opaque property,
		 * that is if this component is opaque, you must completely fill in the
		 * background in a non-opaque color. If you do not honor the opaque
		 * property you will likely see visual artifacts.
		 *
		 * @param g
		 *            the <code>Graphics</code> object to protect
		 * @see #paint
		 * @see javax.swing.plaf.ComponentUI
		 */
		protected void paintComponent(Graphics g) {
			update();
			Color oldColor = g.getColor();
			g.setColor(SquarenessLookAndFeel.getCurrentSquarenessTheme().getWindowBackgroundColor());
			g.fillRect(0, 0, getWidth(), getHeight());
			g.setColor(oldColor);
		}

		public boolean isLeftToRight() {
			return _window != null ? _window.getComponentOrientation().isLeftToRight() : true;
		}

		protected boolean isIconifiable() {
			return isFrame();
		}

		protected boolean isMaximizable() {
			return isFrame() && getFrame().isResizable();
		}

		protected boolean isClosable() {
			return true;
		}

		protected void close() {
			if (_window != null) {
				_window.dispatchEvent(new WindowEvent(_window, WindowEvent.WINDOW_CLOSING));
			}
		}

		protected void iconify() {
			if (isFrame()) {
				Frame frame = getFrame();

				frame.setExtendedState(getFrame().getExtendedState() | Frame.ICONIFIED);
			}

		}

		protected void maximize() {
			if (isFrame()) {
				Frame frame = getFrame();

				frame.setExtendedState(getFrame().getExtendedState() | Frame.MAXIMIZED_BOTH);
			}
		}

		protected void restore() {
			if (isFrame()) {
				Frame frame = getFrame();

				if (isIconified()) {
					frame.setExtendedState(getFrame().getExtendedState() & ~Frame.ICONIFIED);
				} else {
					frame.setExtendedState(getFrame().getExtendedState() & ~Frame.MAXIMIZED_BOTH);
				}
			}
		}

		protected boolean isMaximized() {
			return isFrame() && (getFrame().getExtendedState() & Frame.MAXIMIZED_BOTH) != 0;
		}

		protected boolean isIconified() {
			return isFrame() && (getFrame().getExtendedState() & Frame.ICONIFIED) != 0;
		}

		protected String getTitle() {
			String result = null;
			if (isFrame()) {
				result = getFrame().getTitle();
			} else if (isDialog()) {
				result = getDialog().getTitle();
			}
			return result;
		}

		protected boolean isFrame() {
			return _window instanceof Frame;
		}

		protected Frame getFrame() {
			return (Frame) _window;
		}

		protected boolean isDialog() {
			return _window instanceof JDialog;
		}

		protected JDialog getDialog() {
			return (JDialog) _window;
		}

		private JRootPane _rootPane;
		private Window _window;
	}
}