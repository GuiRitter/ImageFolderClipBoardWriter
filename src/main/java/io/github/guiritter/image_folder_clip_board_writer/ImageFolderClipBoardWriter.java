package io.github.guiritter.image_folder_clip_board_writer;

import static io.github.guiritter.graphical_user_interface.LabelledComponentFactory.buildFileChooser;
import static io.github.guiritter.graphical_user_interface.LabelledComponentFactory.buildLabelledComponent;
import static java.lang.System.out;
import static javax.swing.JOptionPane.ERROR_MESSAGE;
import static javax.swing.JOptionPane.showMessageDialog;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

import javax.imageio.ImageIO;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import io.github.guiritter.graphical_user_interface.FileChooserResponse;

public class ImageFolderClipBoardWriter {

	private static final String COMBO_BOX_CHANGED_ACTION_COMMAND = "comboBoxChanged";

	private static final JButton copyNextButton = new JButton("Copy Next");

	private static final AtomicReference<File> file = new AtomicReference<>();

	private static final JFrame frame;

	private static final int HALF_PADDING = 5;

	private static final JComboBox<String> imageFileComboBox = new JComboBox<>(new String[]{""});

	private static final int FULL_PADDING = 2 * HALF_PADDING;

	private static final JProgressBar progressBar = new JProgressBar();

	static {
		JFrame.setDefaultLookAndFeelDecorated(true);
		JDialog.setDefaultLookAndFeelDecorated(true);

		frame = new JFrame("Image Folder ClipBoard Writer");

		progressBar.setIndeterminate(true);
	}

	private static final GridBagConstraints buildGBC(int y, int topPadding, int bottomPadding) {
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.gridy = y;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.insets = new Insets(topPadding, FULL_PADDING, bottomPadding, FULL_PADDING);
		return gbc;
	}

	private static final void comboBoxActionPerformed(ActionEvent actionEvent) {
		if (actionEvent.getActionCommand() != COMBO_BOX_CHANGED_ACTION_COMMAND) {
			return;
		}

		var selectedIndex = imageFileComboBox.getSelectedIndex();
		// var itemCount = imageFileComboBox.getItemCount();
		// out.println("comboBoxActionPerformed; selectedIndexNext: " + selectedIndex + "; itemCount: " + itemCount);

		progressBar.setValue(selectedIndex);
	}

	/**
	 * TODO: treat files being deleted after the folder has been selected
	 * TODO: treat the folder also having files other than images
	 */
	private static void copyNext() {
		if (file.get() == null) {
			return;
		}

		var selectedIndexOld = imageFileComboBox.getSelectedIndex();
		var selectedIndexNew = selectedIndexOld + 1;
		var itemCount = imageFileComboBox.getItemCount();

		if (selectedIndexNew < itemCount) {
			imageFileComboBox.setSelectedIndex(selectedIndexNew);
		}

		var selectedItem = imageFileComboBox.getItemAt(selectedIndexOld);
		var imageFile = file.get().toPath().resolve(selectedItem).toFile();

		try {
			var image = ImageIO.read(imageFile);

			if (image != null) {
				if (image.getColorModel().hasAlpha()) {
					var opaqueImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
					Graphics2D graphics = opaqueImage.createGraphics();
					graphics.setColor(Color.WHITE);
					graphics.fillRect(0, 0, opaqueImage.getWidth(), opaqueImage.getHeight());
					graphics.drawImage(image, 0, 0, null);
					graphics.dispose();
					image = opaqueImage;
				}

				Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new ImageSelection(image), null);
			}
		} catch (IOException exception) {
			exception.printStackTrace();
			showMessageDialog(frame, exception.getMessage(), "Error", ERROR_MESSAGE);
		}
	}

	private static void treatSelectedFile(FileChooserResponse response) {
		if (
			(response.state != JFileChooser.APPROVE_OPTION)
			|| (response.selectedFile == null)
		) {
			return;
		}

		var selectedFile = response.selectedFile;

		var fileList = selectedFile.listFiles();

		if (fileList.length < 1) {
			return;
		}

		file.set(selectedFile);

		var fileNameList = Arrays.stream(fileList).map(File::getName).toArray(String[]::new);

		imageFileComboBox.setModel(new DefaultComboBoxModel<>(fileNameList));

		progressBar.setMaximum(fileList.length - 1);
		progressBar.setValue(0);
		progressBar.setIndeterminate(false);
	}

	public static void main(String args[]) {
		out.println("Image Folder ClipBoard Writer");

		SwingUtilities.invokeLater(() -> {
			frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			frame.getContentPane().setLayout(new GridBagLayout());

			int y = 0;

			frame.getContentPane().add(buildFileChooser(
					"Select Folder With Images",
					SwingConstants.CENTER,
					SwingConstants.LEFT,
					0,
					JFileChooser.DIRECTORIES_ONLY,
					(FileChooserResponse response) -> treatSelectedFile(response)
			), buildGBC(y++, FULL_PADDING, HALF_PADDING));

			imageFileComboBox.addActionListener(ImageFolderClipBoardWriter::comboBoxActionPerformed);
			frame.getContentPane().add(buildLabelledComponent(
					"Image File",
					imageFileComboBox,
					SwingConstants.CENTER,
					SwingConstants.LEFT,
					0
			), buildGBC(y++, HALF_PADDING, HALF_PADDING));

			frame.getContentPane().add(progressBar, buildGBC(y++, HALF_PADDING, HALF_PADDING));

			copyNextButton.addActionListener((ActionEvent event) -> copyNext());
			frame.getContentPane().add(copyNextButton, buildGBC(y++, HALF_PADDING, FULL_PADDING));

			frame.setVisible(true);
			frame.pack();
			frame.setLocationRelativeTo(null);
		});
	}
}
