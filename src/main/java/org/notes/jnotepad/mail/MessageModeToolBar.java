/*
 * MessageModeToolBar.java
 *
 * Copyright (C) 2000-2004 Peter Graves
 * $Id: MessageModeToolBar.java 11325 2009-10-17 17:27:16Z kkrouse $
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package org.notes.jnotepad.mail;

import static org.notes.jnotepad.ToolBarIcon.ICON_CLOSE;
import static org.notes.jnotepad.ToolBarIcon.ICON_EXIT;
import static org.notes.jnotepad.ToolBarIcon.ICON_HOME;
import static org.notes.jnotepad.ToolBarIcon.ICON_MAIL_NEXT;
import static org.notes.jnotepad.ToolBarIcon.ICON_MAIL_PREVIOUS;
import static org.notes.jnotepad.ToolBarIcon.ICON_MAIL_REPLY_ALL;
import static org.notes.jnotepad.ToolBarIcon.ICON_MAIL_REPLY_SENDER;
import static org.notes.jnotepad.ToolBarIcon.ICON_NEW;
import static org.notes.jnotepad.ToolBarIcon.ICON_OPEN;
import static org.notes.jnotepad.ToolBarIcon.ICON_SAVE;

import org.notes.jnotepad.Frame;
import org.notes.jnotepad.ToolBar;

/*package*/ final class MessageModeToolBar extends ToolBar {
	/* package */ MessageModeToolBar(Frame frame) {
		super(frame);
		addButton("New", ICON_NEW, "newBuffer");
		addButton("Open", ICON_OPEN, "openFile");
		addButton("Save", ICON_SAVE, "saveFile", false);
		addButton("Close", ICON_CLOSE, "killBuffer");
		addSeparator();
		addButton("Reply", ICON_MAIL_REPLY_SENDER, "messageReplyToSender");
		addButton("Reply All", ICON_MAIL_REPLY_ALL, "messageReplyToGroup");
		addSeparator();
		addButton("Previous", ICON_MAIL_PREVIOUS, "messagePrevious");
		addButton("Next", ICON_MAIL_NEXT, "messageNext");
		addSeparator();
		addButton("Home", ICON_HOME, "dirHomeDir");
		maybeAddInboxButton();
		addSeparator();
		addButton("Exit", ICON_EXIT, "quit");
	}
}
