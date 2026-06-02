import edu.uci.ics.jung.algorithms.layout.CircleLayout;
import edu.uci.ics.jung.graph.Graph;
import edu.uci.ics.jung.graph.SparseMultigraph;
import edu.uci.ics.jung.visualization.VisualizationViewer;
import org.apache.commons.collections15.Transformer;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class GUI {
    private JFrame frame;
    private Registry registry;

    public GUI(Registry registry) {
        this.registry = registry;
        setupMainPage();
    }

    private void setupMainPage() {
        frame = new JFrame("Find Suspect");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 200);
        frame.setLayout(new BorderLayout());

        JPanel searchPanel = new JPanel(new FlowLayout());
        JTextField searchField = new JTextField("Please enter suspect's name");
        JButton searchButton = new JButton("Search");
        JButton visualizeButton = new JButton("Visualize Network");

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(visualizeButton);
        frame.add(searchPanel, BorderLayout.CENTER);

        searchButton.addActionListener(e -> {
            String name = searchField.getText().trim();
            Suspect suspect = registry.findSuspectByName(name);
            if (suspect != null) {
                setupSuspectPage(suspect);
            } else {
                JOptionPane.showMessageDialog(frame, "Suspect not found!", "Message", JOptionPane.ERROR_MESSAGE);
            }
        });

        visualizeButton.addActionListener(e -> {
            String name = searchField.getText().trim();
            Suspect suspect = registry.findSuspectByName(name);
            if (suspect != null) {
                visualizeNetwork(suspect);
            } else {
                JOptionPane.showMessageDialog(frame, "Suspect not found!", "Message", JOptionPane.ERROR_MESSAGE);
            }
        });

        frame.setVisible(true);
    }

    private void setupSuspectPage(Suspect suspect) {
        frame.getContentPane().removeAll();
        frame.setSize(900, 700);
        frame.setLayout(new BorderLayout());

        // Suspect details
        JPanel topPanel = new JPanel(new GridLayout(1, 3));
        JTextField nameField = new JTextField(suspect.getName());
        nameField.setEditable(false);
        JTextField codeNameField = new JTextField(suspect.getCodeName());
        codeNameField.setEditable(false);
        topPanel.add(nameField);
        topPanel.add(codeNameField);

        // Phone numbers
        DefaultListModel<String> phoneListModel = new DefaultListModel<>();
        for (String phone : suspect.getPhoneNumbers()) {
            phoneListModel.addElement(phone);
        }
        JList<String> phoneList = new JList<>(phoneListModel);
        topPanel.add(new JScrollPane(phoneList));

        // SMS search
        JPanel smsPanel = new JPanel(new BorderLayout());
        JTextField smsField = new JTextField();
        JButton smsButton = new JButton("Find SMS");
        JTextArea smsArea = new JTextArea(10, 30);
        smsArea.setEditable(false);
        smsPanel.add(smsField, BorderLayout.NORTH);
        smsPanel.add(smsButton, BorderLayout.EAST);
        smsPanel.add(new JScrollPane(smsArea), BorderLayout.CENTER);

        smsButton.addActionListener(e -> {
            String number = smsField.getText().trim();
            ArrayList<SMS> messages = registry.getMessagesBetween(number, suspect.getPhoneNumbers());
            smsArea.setText("");
            for (SMS sms : messages) {
                smsArea.append(sms.getMessage() + "\n");
            }
        });

        // Partners
        JPanel partnersPanel = new JPanel(new BorderLayout());
        DefaultListModel<String> partnersListModel = new DefaultListModel<>();
        for (Suspect partner : suspect.getPartners()) {
            partnersListModel.addElement(partner.getName() + ", " + partner.getCodeName());
        }
        JList<String> partnersList = new JList<>(partnersListModel);
        partnersPanel.add(new JLabel("Partners"), BorderLayout.WEST);
        partnersPanel.add(new JScrollPane(partnersList), BorderLayout.CENTER);

        // Suggested partners
        JPanel suggestedPanel = new JPanel(new BorderLayout());
        DefaultListModel<String> suggestedListModel = new DefaultListModel<>();
        for (Suspect suggested : suspect.getSuggestedPartners()) {
            suggestedListModel.addElement(suggested.getName() + ", " + suggested.getCodeName());
        }
        JList<String> suggestedList = new JList<>(suggestedListModel);
        suggestedPanel.add(new JLabel("Suggested Partners--->"), BorderLayout.WEST);
        suggestedPanel.add(new JScrollPane(suggestedList), BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new GridLayout(5, 5));
        centerPanel.add(smsPanel);
        centerPanel.add(partnersPanel);
        centerPanel.add(suggestedPanel);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(centerPanel, BorderLayout.CENTER);

        // Back button
        JButton backButton = new JButton("Back to Search Screen");
        backButton.addActionListener(e -> {
            frame.dispose();
            setupMainPage();
        });

        frame.add(backButton, BorderLayout.SOUTH);

        frame.revalidate();
        frame.repaint();
    }

    private void visualizeNetwork(Suspect suspect) {
        Graph<String, String> graph = new SparseMultigraph<>();
        String suspectCodeName = suspect.getCodeName();

        // Παιρνω τους συνεργάτες από τους partners και τους suggested partners
        Set<Suspect> allPartners = new HashSet<>(suspect.getPartners());
        allPartners.addAll(suspect.getSuggestedPartners());

        for (Suspect partner : allPartners) {
            graph.addEdge(suspectCodeName + "-" + partner.getCodeName(), suspectCodeName, partner.getCodeName());
        }

        JFrame networkFrame = new JFrame("Suspects Network");
        networkFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        networkFrame.setSize(600, 600);

        VisualizationViewer<String, String> vv = new VisualizationViewer<>(new CircleLayout<>(graph));
        vv.setPreferredSize(new Dimension(550, 550));

        
        vv.getRenderContext().setVertexLabelTransformer((Transformer<String, String>) s -> s);

      
        networkFrame.add(vv, BorderLayout.CENTER);

        // Graph diameter
        JPanel diameterPanel = new JPanel();
        JLabel diameterLabel = new JLabel("Graph Diameter: " + (graph.getVertexCount() - 1)); // Approximation
        diameterPanel.add(diameterLabel);
        networkFrame.add(diameterPanel, BorderLayout.SOUTH);

        networkFrame.setVisible(true);
    }
}
