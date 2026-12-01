/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2006 Joel McNary
 */
package org.ldram.desktop.ui.util;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.util.Arrays;
import java.util.Enumeration;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.event.TreeWillExpandListener;
import javax.swing.filechooser.FileSystemView;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.ExpandVetoException;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;

public class DirectoryChooser extends JTree
		implements TreeSelectionListener,
		MouseListener {
	/**
	 * 
	 */
	private static final long serialVersionUID = 456466725406494505L;
	/**
	 * Used to indicate that the user has temporarily selected a directory, but
	 * browsing should not terminate
	 */
	public static final String DIR_SELECTED = "dirSelected";
	/**
	 * Used to indicate that the user has made their final decision, and browsing
	 * should terminate
	 */
	public static final String DIR_CHOSEN = "dirChosen";
	protected static final FileSystemView fsv = FileSystemView.getFileSystemView();
	protected TreeSelectionModel treeSelectionModel;
	protected boolean nodeExpansionInProcess;
	private Timer disableTreeSelectionTimer;
	private boolean cancelled;

	/*--- Begin Public API -----*/

	/* --constructors */
	public DirectoryChooser() {
		this(null);
	}

	public DirectoryChooser(File dir) {
		super(new DirNode(null));
		addTreeWillExpandListener(new MyTreeWillExpandListener());
		getSelectionModel()
				.setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
		setSelectedDirectory(dir);
		addTreeSelectionListener(this);
		addMouseListener(this);
		this.setRootVisible(false);
		this.setShowsRootHandles(true);
	}

	protected void enableTreeSelection() {
		if (treeSelectionModel != null) {
			setSelectionModel(treeSelectionModel);
			treeSelectionModel = null;
		}
	}

	protected void disableTreeSelection() {
		disableTreeSelectionTimer = new javax.swing.Timer(100,
				new ActionListener() {
					public void actionPerformed(ActionEvent evt) {
						if (nodeExpansionInProcess
								&& (treeSelectionModel == null)) {
							treeSelectionModel = DirectoryChooser.this
									.getSelectionModel();

							DirectoryChooser.this.setSelectionModel(null);
						} else {
							DirectoryChooser.this.stopTimer();
						}
					}
				});
		disableTreeSelectionTimer.start();
	}

	protected void stopTimer() {
		if (disableTreeSelectionTimer != null) {
			disableTreeSelectionTimer.stop();
		}
	}

	public void setSelectedDirectory(File dir) {
		if (dir == null) {
			dir = fsv.getDefaultDirectory();
		}
		if (!dir.exists()) {
			if (!dir.mkdirs()) {
				dir = null;
			}
		}

		setSelectionPath(mkPath(dir));
		this.expandPath(this.getSelectionPath());
		this.revalidate();

	}

	/*
	 * (non-Javadoc)
	 * @see javax.swing.JTree#setSelectionPath(javax.swing.tree.TreePath)
	 */
	public void setSelectionPath(TreePath path) {
		if (path != null) {
			super.setSelectionPath(path);
		}
	}

	public File getSelectedDirectory() {
		DirNode node = (DirNode) getLastSelectedPathComponent();

		if (node != null) {
			File dir = node.getDir();

			if (fsv.isFileSystem(dir)) {
				return dir;
			}
		}

		return null;
	}

	public void addActionListener(ActionListener l) {
		listenerList.add(ActionListener.class, l);
	}

	public void removeActionListener(ActionListener l) {
		listenerList.remove(ActionListener.class, l);
	}

	public ActionListener[] getActionListeners() {
		return (ActionListener[]) listenerList.getListeners(ActionListener.class);
	}

	/*--- End Public API -----*/

	/*--- TreeSelectionListener Interface -----*/
	public void valueChanged(TreeSelectionEvent ev) {
		File oldDir = null;
		TreePath oldPath = ev.getOldLeadSelectionPath();

		if (oldPath != null) {
			oldDir = ((DirNode) oldPath.getLastPathComponent()).getDir();

			if (!fsv.isFileSystem(oldDir)) {
				oldDir = null;
			}
		}

		File newDir = getSelectedDirectory();
		firePropertyChange("selectedDirectory", oldDir, newDir);
	}

	/*--- MouseListener Interface -----*/
	public void mousePressed(MouseEvent e) {
		TreePath path = getPathForLocation(e.getX(), e.getY());

		if ((path != null) && path.equals(getSelectionPath())
				&& (getSelectedDirectory() != null)) {

			if (e.getClickCount() == 2) {
				fireActionPerformed(DIR_CHOSEN, e);
			} else if (e.getClickCount() == 1) {
				fireActionPerformed(DIR_SELECTED, e);
			}
		}
	}

	public void mouseReleased(MouseEvent e) {
		return;
	}

	public void mouseClicked(MouseEvent e) {
		return;
	}

	public void mouseEntered(MouseEvent e) {
		return;
	}

	public void mouseExited(MouseEvent e) {
		return;
	}

	/*--- Private Section ------*/
	private TreePath mkPath(File dir) {
		if (dir == null) {
			return new TreePath(this.getModel().getRoot());
		}

		TreePath parentPath = mkPath(fsv.getParentDirectory(dir));
		// TreePath parentPath = mkPath(dir.getParentFile());
		if (parentPath == null) {
			return null;
		}
		DirNode parentNode = (DirNode) parentPath.getLastPathComponent();
		Enumeration<TreeNode> enumeration = parentNode.children();

		while (enumeration.hasMoreElements()) {
			DirNode child = (DirNode) enumeration.nextElement();

			if (child.getDir().equals(dir)) {
				return parentPath.pathByAddingChild(child);
			}
		}

		return null;
	}

	private void fireActionPerformed(String command, InputEvent evt) {
		ActionEvent e = new ActionEvent(this, ActionEvent.ACTION_PERFORMED,
				command, evt.getWhen(), evt.getModifiersEx());
		ActionListener[] listeners = getActionListeners();

		for (int i = listeners.length - 1; i >= 0; i--) {
			listeners[i].actionPerformed(e);
		}
	}

	private static class DirNode extends DefaultMutableTreeNode {
		/**
		 * 
		 */
		private static final long serialVersionUID = -530440539641242453L;
		private boolean chlidrenLoaded = false;
		private int childrenCount = 0;

		DirNode(File dir) {
			super(dir);
		}

		public File getDir() {
			return (File) userObject;
		}

		public boolean areChildrenLoaded() {
			return chlidrenLoaded;
		}

		public int getChildCount() {
			if (!chlidrenLoaded) {
				populateChildren();
				childrenCount = super.getChildCount();
				chlidrenLoaded = true;
			}

			return childrenCount;
		}

		public Enumeration<TreeNode> children() {
			if (!chlidrenLoaded) {
				populateChildren();
				childrenCount = super.getChildCount();
				chlidrenLoaded = true;
			}

			return super.children();
		}

		public boolean isLeaf() {
			return false;
		}

		private void populateChildren() {
			if (children == null) {
				File[] files;
				if (userObject == null) {
					// files = File.listRoots();
					files = fsv.getRoots();
				} else {
					files = fsv.getFiles(getDir(), false);
				}
				Arrays.sort(files);

				for (int i = 0; i < files.length; i++) {
					File f = files[i];

					if (fsv.isTraversable(f).booleanValue()) {
						insert(new DirNode(f),
								(children == null) ? 0 : children.size());
					}
				}
			}
		}

		public String toString() {
			return fsv.getSystemDisplayName(getDir());
		}

		public boolean equals(Object o) {
			return (o instanceof DirNode
					&& ((userObject == null && ((DirNode) o).userObject == null)
							|| (userObject != null && userObject.equals(((DirNode) o).userObject))));
		}

		public int hashCode() {
			if (userObject == null) {
				return 37;
			} else {
				return userObject.hashCode();
			}
		}
	}

	private class MyTreeWillExpandListener implements TreeWillExpandListener {
		private NodeExpansionThread nodeExpansionThread;

		public void treeWillExpand(TreeExpansionEvent evt)
				throws ExpandVetoException {
			if (nodeExpansionInProcess) {
				throw new ExpandVetoException(evt);
			}

			final DirectoryChooser tree = DirectoryChooser.this;
			tree.setCursor(new Cursor(Cursor.WAIT_CURSOR));

			final TreePath path = evt.getPath();
			DirNode node = (DirNode) path.getLastPathComponent();
			boolean areChildrenLoaded = node.areChildrenLoaded();

			if (!areChildrenLoaded) {
				nodeExpansionThread = new NodeExpansionThread(path);
				nodeExpansionThread.start();
				nodeExpansionInProcess = true;
				tree.disableTreeSelection();
				throw new ExpandVetoException(evt);
			}

			tree.enableTreeSelection();
			tree.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
			SwingUtilities.invokeLater(new Runnable() {

				public void run() {
					int row = tree.getRowForPath(path);
					tree.scrollRowToVisible(row + 1);
					// tree.scrollPathToVisible(path);
				}

			});
		}

		public void treeWillCollapse(TreeExpansionEvent evt)
				throws ExpandVetoException {
			if (nodeExpansionInProcess) {
				throw new ExpandVetoException(evt);
			}
		}
	}

	private class NodeExpansionThread extends SwingWorker {
		TreePath treePath = null;

		public NodeExpansionThread(TreePath path) {
			this.treePath = path;
		}

		public Object construct() {
			DirNode node = (DirNode) treePath.getLastPathComponent();
			node.children();
			nodeExpansionInProcess = false;
			SwingUtilities.invokeLater(new Runnable() {
				public void run() {
					DirectoryChooser.this.expandPath(treePath);
				}
			});

			return node;
		}
	}

	public static void main(String argv[]) {
		File selectedDir = DirectoryChooser.getDirectory(null);
		if (selectedDir != null) {
			System.out.println("You selected " + selectedDir.getAbsolutePath());
		}
		System.exit(0);
	}

	public static File getDirectory(File initialDir) {
		return DirectoryChooser.getDirectory(initialDir, null);
	}

	public static File getDirectory(File initialDir, String title) {
		if (title == null || "".equals(title.trim())) {
			title = "Select Directory";
		}
		final JDialog dialog = new JDialog((JFrame) null, true);
		final DirectoryChooser dc = new DirectoryChooser(initialDir);
		final JButton okButton = new JButton("OK");
		final JButton cancelButton = new JButton("Cancel");
		final File[] selectedDir = new File[] { null };
		final JTextField currentDir = new JTextField();

		dialog.setTitle(title);
		dialog.getContentPane().add(currentDir, BorderLayout.NORTH);
		dialog.getContentPane().add(new JScrollPane(dc), BorderLayout.CENTER);

		JPanel buttonPanel = new JPanel();
		buttonPanel.add(okButton);
		buttonPanel.add(cancelButton);
		dialog.getContentPane().add(buttonPanel, BorderLayout.SOUTH);

		ActionListener actionListener = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				Object c = e.getSource();

				if (c == currentDir) {
					File aFile = new File(currentDir.getText());
					if (aFile.exists()) {
						dc.setSelectedDirectory(aFile);
					}
				} else {
					if ((c == okButton) || (c == dc)) {
						selectedDir[0] = dc.getSelectedDirectory();
						currentDir.setText(selectedDir[0].getAbsolutePath());
					}
					if (c == cancelButton) {
						dc.setCancelled();
					}

					if (!(c == dc && DirectoryChooser.DIR_SELECTED.equals(e.getActionCommand()))) {
						dialog.setVisible(false);
					}
				}
			}
		};

		dc.addActionListener(actionListener);
		okButton.addActionListener(actionListener);
		cancelButton.addActionListener(actionListener);
		currentDir.addActionListener(actionListener);

		dc.addPropertyChangeListener(new PropertyChangeListener() {
			public void propertyChange(PropertyChangeEvent ev) {
				if (ev.getPropertyName().equals("selectedDirectory")) {
					okButton.setEnabled(dc.getSelectedDirectory() != null);
				}
			}
		});

		// dialog.setBounds(200, 200, 300, 350);
		dialog.pack();
		if (initialDir != null) {
			currentDir.setText(initialDir.getAbsolutePath());
		}

		java.awt.Dimension screenSize = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
		dialog.setLocation((screenSize.width - dialog.getWidth()) / 2, (screenSize.height - dialog.getHeight()) / 2);

		dc.scrollRowToVisible(Math.max(0, dc.getMinSelectionRow() - 4));
		dialog.setVisible(true);
		if (dc.wasCancelled()) {
			return null;
		}
		return selectedDir[0];
	}

	// Works around a bug in the Nimbus LAF where the textfield does not have
	// focus
	// by default.
	public static JFileChooser getNewFileChooser() {
		final JFileChooser jfc = new JFileChooser();
		javax.swing.LookAndFeel laf = UIManager.getLookAndFeel();
		if ("Nimbus".equals(laf.getName())) {
			jfc.addHierarchyListener(new java.awt.event.HierarchyListener() {
				public void hierarchyChanged(java.awt.event.HierarchyEvent he) {
					this.grabFocusForTextField(jfc.getComponents());
				}

				private void grabFocusForTextField(Component[] c) {
					for (Component k : c) {
						if (k instanceof javax.swing.JTextField) {
							javax.swing.JTextField jt = (javax.swing.JTextField) k;
							jt.requestFocusInWindow();
							break;
						} else if (k instanceof JPanel) {
							JPanel jp = (JPanel) k;
							grabFocusForTextField(jp.getComponents());
						}
					}
				}
			});
		}
		return jfc;
	}

	private boolean wasCancelled() {
		return cancelled;
	}

	protected void setCancelled() {
		cancelled = true;

	}

}
