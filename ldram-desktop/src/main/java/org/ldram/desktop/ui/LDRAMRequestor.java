/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop.ui;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.UIManager.LookAndFeelInfo;
import javax.swing.UnsupportedLookAndFeelException;

import org.ldram.desktop.LDRAMParameters;
import org.ldram.desktop.LDRAMUnifiedProcessor;
import org.ldram.desktop.ui.datapanel.LDRAMParametersPanel;
import org.ldram.desktop.ui.datapanel.LDRAMRequestorPanel;
import org.ldram.desktop.ui.util.ApplicationData;
import org.ldram.desktop.ui.util.SwingWorker;
import org.ldram.grammar.ParseException;
import org.ldram.pce.exception.InterpreterRuntimeException;

public class LDRAMRequestor {

	public static void runRequestor(LDRAMUnifiedProcessor ldramProcessor, LDRAMParameters params) {

		try {
			for (LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
				if ("Nimbus".equals(info.getName())) {
					UIManager.setLookAndFeel(info.getClassName());
					break;
				}
			}
		} catch (ClassNotFoundException | InstantiationException | IllegalAccessException
				| UnsupportedLookAndFeelException e) {
			// If Nimbus is not available, you can set the GUI to another look and
			// feel.
		}

		LDRAMRequestorPanel aPanel = new LDRAMRequestorPanel(new ApplicationData());
		PrintStream printStream = new PrintStream(aPanel.getTextAreaOutputStream(), true, StandardCharsets.UTF_8);
		System.setOut(printStream);
		System.setErr(printStream);
		JFrame aFrame = new JFrame();
		LDRAMRequestor.initPanelToFrame(ldramProcessor, aPanel, aFrame);

		aPanel.setData(params);

		aFrame.setVisible(true);
	}

	public static void initPanelToFrame(final LDRAMUnifiedProcessor ldramProcessor, final LDRAMParametersPanel aPanel,
			JFrame aFrame) {
		JPanel outerPanel = new JPanel();
		final JButton runButton = new JButton();
		outerPanel.setLayout(new GridBagLayout());
		outerPanel.add(aPanel, new GridBagConstraints(1, 1, 1, 1, 1.0, 1.0, GridBagConstraints.CENTER,
				GridBagConstraints.BOTH, new java.awt.Insets(0, 0, 0, 0), 0, 0));
		outerPanel.add(runButton, new GridBagConstraints(1, 2, 1, 1, 0.0, 0.0, GridBagConstraints.CENTER,
				GridBagConstraints.NONE, new java.awt.Insets(10, 0, 0, 0), 0, 0));
		runButton.setAction(new AbstractAction() {

			private static final long serialVersionUID = 9180825799647469561L;

			@Override
			public void actionPerformed(ActionEvent e) {
				LDRAMRequestor.runMovieCreation(ldramProcessor, aPanel, runButton);
			}
		});
		runButton.setText("Create Movie");
		aFrame.getContentPane().add(outerPanel, java.awt.BorderLayout.CENTER);
		java.awt.Dimension screenSize = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
		aFrame.pack();
		java.awt.Insets insets = aFrame.getInsets();
		aFrame.setSize(aPanel.getPreferredSize());
		aFrame.setSize(aFrame.getWidth() + insets.left + insets.right, aFrame.getHeight() + insets.top + insets.bottom);
		aFrame.setLocation((screenSize.width - aFrame.getWidth()) / 2, (screenSize.height - aFrame.getHeight()) / 2);
		aFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		aFrame.setTitle("LDRAM Parameters");
	}

	protected static void runMovieCreation(final LDRAMUnifiedProcessor ldramProcessor, final LDRAMParametersPanel aPanel,
			final JButton runButton) {
		SwingWorker worker = new SwingWorker() {

			@Override
			public Object construct() {
				try {
					runButton.setEnabled(false);
					LDRAMParameters params = aPanel.getData();
					ldramProcessor.run(params);
				} catch (IOException | ParseException
						| InterpreterRuntimeException e1) {
					e1.printStackTrace();
				} finally {
					runButton.setEnabled(true);
				}
				return Void.TYPE;
			}
		};
		worker.start();
	}

}
