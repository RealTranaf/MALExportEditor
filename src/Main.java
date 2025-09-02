import org.w3c.dom.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.awt.*;
import java.io.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class Main{

    private static JComboBox<String> animeDropdown;
    private static JTextField titleField, episodesField, watchedField, scoreField;
    private static JComboBox<String> typeBox, statusBox;

    private static JButton saveButton;
    private static Map<String, Element> animeMap = new LinkedHashMap<>();
    private static File currentFile;
    private static Document currentDoc;

    public static void createAndShowGUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        JFrame frame = new JFrame();

        frame.setTitle("Anime XML Updater");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout());
        frame.setSize(600, 400);
        frame.setResizable(false);
        frame.setLayout(new BorderLayout());
        // Top panel
        JPanel topPanel = new JPanel(new FlowLayout());
        JButton selectButton = new JButton("Select XML File");

        animeDropdown = new JComboBox<>();
        animeDropdown.setPreferredSize(new Dimension(300, 25));
        animeDropdown.addActionListener(e -> displaySelectedAnimeInfo());


        topPanel.add(selectButton);
        topPanel.add(animeDropdown);

        // Bottom panel using GridBagLayout
        JPanel bottomPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 10, 5, 10); // spacing
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.weighty = 0;

        int row = 0;
// Title
        gbc.gridx = 0; gbc.gridy = row;
        bottomPanel.add(new JLabel("Title:"), gbc);
        row++;
        gbc.gridy = row;
        titleField = new JTextField();
        titleField.setEditable(false);
        bottomPanel.add(titleField, gbc);
// Type
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        bottomPanel.add(new JLabel("Type:"), gbc);
        row++;
        gbc.gridy = row;
        typeBox = new JComboBox<>(new String[]{"TV", "Movie", "OVA", "ONA", "Special"});
        bottomPanel.add(typeBox, gbc);
// Episodes
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        bottomPanel.add(new JLabel("Episodes:"), gbc);
        row++;
        gbc.gridy = row;
        episodesField = new JTextField();
        bottomPanel.add(episodesField, gbc);
// Watched Episodes
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        bottomPanel.add(new JLabel("Watched Episodes:"), gbc);
        row++;
        gbc.gridy = row;
        watchedField = new JTextField();
        bottomPanel.add(watchedField, gbc);
// Score
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        bottomPanel.add(new JLabel("Score:"), gbc);
        row++;
        gbc.gridy = row;
        scoreField = new JTextField();
        bottomPanel.add(scoreField, gbc);
// Status
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        bottomPanel.add(new JLabel("Status:"), gbc);
        row++;
        gbc.gridy = row;
        statusBox = new JComboBox<>(new String[]{"Completed", "Watching", "On-Hold", "Dropped", "Plan to Watch"});
        bottomPanel.add(statusBox, gbc);
// Save Button (spanning both columns, centered)
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        saveButton = new JButton("Save Changes");
        saveButton.addActionListener(e -> saveChanges());
        bottomPanel.add(saveButton, gbc);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(bottomPanel, BorderLayout.CENTER);

        selectButton.addActionListener(e -> chooseAndUpdateFile(frame));

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void chooseAndUpdateFile(JFrame parent) {
        JFileChooser fileChooser = new JFileChooser("C:\\Users\\Admin\\Downloads");
        fileChooser.setDialogTitle("Select XML file");
        FileNameExtensionFilter filter = new FileNameExtensionFilter("XML Files", "xml");
        fileChooser.setFileFilter(filter);

        int userSelection = fileChooser.showOpenDialog(null);
        if (userSelection != JFileChooser.APPROVE_OPTION) {
            JOptionPane.showMessageDialog(null, "No file selected. Exiting.");
            return;
        }
        currentFile = fileChooser.getSelectedFile();
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            dbFactory.setIgnoringElementContentWhitespace(true);
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();

            currentDoc= dBuilder.parse(currentFile);
            currentDoc.getDocumentElement().normalize();

            animeMap.clear();
            animeDropdown.removeAllItems();

            NodeList animeList = currentDoc.getElementsByTagName("anime");
            for (int i = 0; i < animeList.getLength(); i++) {
                Node animeNode = animeList.item(i);
                if (animeNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element animeElement = (Element) animeNode;

                    String title = animeElement.getElementsByTagName("series_title").item(0).getTextContent().trim();

                    animeMap.put(title, animeElement);
                    animeDropdown.addItem(title);
                }
            }
            JOptionPane.showMessageDialog(parent,
                    "XML loaded successfully!\nFile: " + currentFile.getAbsolutePath(),
                    "Loaded", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void displaySelectedAnimeInfo() {
        String selectedTitle = (String) animeDropdown.getSelectedItem();
        if (selectedTitle == null || !animeMap.containsKey(selectedTitle)) return;

        Element animeElement = animeMap.get(selectedTitle);

        titleField.setText(animeElement.getElementsByTagName("series_title").item(0).getTextContent().trim());
        typeBox.setSelectedItem(animeElement.getElementsByTagName("series_type").item(0).getTextContent().trim());
        episodesField.setText(animeElement.getElementsByTagName("series_episodes").item(0).getTextContent().trim());
        watchedField.setText(animeElement.getElementsByTagName("my_watched_episodes").item(0).getTextContent().trim());
        scoreField.setText(animeElement.getElementsByTagName("my_score").item(0).getTextContent().trim());
        statusBox.setSelectedItem(animeElement.getElementsByTagName("my_status").item(0).getTextContent().trim());
    }

    private static void saveChanges() {
        String selectedTitle = (String) animeDropdown.getSelectedItem();
        if (selectedTitle == null || !animeMap.containsKey(selectedTitle)) return;

        Element animeElement = animeMap.get(selectedTitle);

        String newEpisodes = episodesField.getText().trim();
        String newWatched = watchedField.getText().trim();
        String newScore = scoreField.getText().trim();

        if (!newEpisodes.matches("\\d*") || !newWatched.matches("\\d*") || !newScore.matches("\\d*")) {
            JOptionPane.showMessageDialog(null,
                    "Episodes, Watched, and Score must be numbers.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!newScore.isEmpty()) {
            int score = Integer.parseInt(newScore);
            if (score < 0 || score > 10) {
                JOptionPane.showMessageDialog(null,
                        "Score must be between 0 and 10.",
                        "Invalid Score", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        animeElement.getElementsByTagName("series_type").item(0).setTextContent((String) typeBox.getSelectedItem());
        animeElement.getElementsByTagName("series_episodes").item(0).setTextContent(newEpisodes);
        animeElement.getElementsByTagName("my_watched_episodes").item(0).setTextContent(newWatched);
        animeElement.getElementsByTagName("my_score").item(0).setTextContent(newScore);
        animeElement.getElementsByTagName("my_status").item(0).setTextContent((String) statusBox.getSelectedItem());

        try {
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");

            DOMSource source = new DOMSource(currentDoc);
            StreamResult result = new StreamResult(currentFile);
            transformer.transform(source, result);

            displaySelectedAnimeInfo();
            JOptionPane.showMessageDialog(null,
                    "Changes saved successfully!\nFile updated at:\n" + currentFile.getAbsolutePath(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Error while saving: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createAndShowGUI);
    }
}
