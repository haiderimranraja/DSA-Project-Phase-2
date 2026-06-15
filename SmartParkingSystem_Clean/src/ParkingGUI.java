import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ParkingGUI extends JFrame {

    private final ParkingManager manager;

    private MapPanel mapPanel;
    private final java.util.List<JTextArea> outputAreas = new java.util.ArrayList<>();
    private DefaultTableModel reportTableModel;
    private DefaultListModel<String> queueListModel;
    private DefaultListModel<String> historyListModel;
    private JComboBox<String> slotSelector;

    public ParkingGUI() {
        manager = new ParkingManager();

        setTitle("Smart Parking Allocation & Vehicle Routing System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Parking Map", buildMapTab());
        tabs.addTab("Vehicle Entry", buildEntryTab());
        tabs.addTab("Vehicle Exit", buildExitTab());
        tabs.addTab("Search Vehicle", buildSearchTab());
        tabs.addTab("Route Finder", buildRouteTab());
        tabs.addTab("Waiting Queue", buildQueueTab());
        tabs.addTab("Reports", buildReportsTab());
        tabs.addTab("Activity History", buildHistoryTab());

        add(tabs);
        refreshAll();
    }

    private JPanel buildMapTab() {
        JPanel panel = new JPanel(new BorderLayout());
        mapPanel = new MapPanel(manager);
        panel.add(mapPanel, BorderLayout.CENTER);

        JPanel legend = new JPanel();
        legend.add(makeLegendLabel("Vacant Slot", new Color(76, 175, 80)));
        legend.add(makeLegendLabel("Occupied Slot", new Color(229, 57, 53)));
        legend.add(makeLegendLabel("Reserved / VIP", new Color(255, 193, 7)));
        legend.add(makeLegendLabel("Intersection / Entrance", new Color(33, 150, 243)));
        panel.add(legend, BorderLayout.SOUTH);
        return panel;
    }

    private JLabel makeLegendLabel(String text, Color color) {
        JLabel label = new JLabel("  " + text + "  ");
        label.setOpaque(true);
        label.setBackground(color);
        label.setForeground(Color.WHITE);
        return label;
    }

    private JPanel buildEntryTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JTextField regField = new JTextField(15);
        JTextField ownerField = new JTextField(15);
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Car", "Bike", "VIP"});

        addRow(panel, c, 0, "Registration Number:", regField);
        addRow(panel, c, 1, "Owner Name:", ownerField);
        addRow(panel, c, 2, "Vehicle Type:", typeBox);

        JButton submit = new JButton("Park Vehicle");
        c.gridx = 1; c.gridy = 3;
        panel.add(submit, c);

        submit.addActionListener(e -> {
            String reg = regField.getText().trim();
            String owner = ownerField.getText().trim();
            if (reg.isEmpty() || owner.isEmpty()) {
                appendOutput("ERROR: Please fill in all fields.");
                return;
            }
            Vehicle vehicle = new Vehicle(reg, owner, (String) typeBox.getSelectedItem());
            String result = manager.registerVehicle(vehicle);
            appendOutput(result);
            regField.setText("");
            ownerField.setText("");
            refreshAll();
        });

        return wrapWithOutput(panel);
    }

    private JPanel buildExitTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JTextField regField = new JTextField(15);
        addRow(panel, c, 0, "Registration Number:", regField);

        JButton submit = new JButton("Exit Vehicle");
        c.gridx = 1; c.gridy = 1;
        panel.add(submit, c);

        submit.addActionListener(e -> {
            String reg = regField.getText().trim();
            if (reg.isEmpty()) {
                appendOutput("ERROR: Please enter a registration number.");
                return;
            }
            String result = manager.exitVehicle(reg);
            appendOutput(result);
            regField.setText("");
            refreshAll();
        });

        return wrapWithOutput(panel);
    }

    private JPanel buildSearchTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JTextField regField = new JTextField(15);
        addRow(panel, c, 0, "Registration Number:", regField);

        JButton hashSearch = new JButton("Search (HashMap - O(1))");
        JButton linearSearch = new JButton("Search (Linear Search - O(n))");

        c.gridx = 0; c.gridy = 1;
        panel.add(hashSearch, c);
        c.gridx = 1; c.gridy = 1;
        panel.add(linearSearch, c);

        hashSearch.addActionListener(e -> {
            Vehicle v = manager.searchVehicleHashMap(regField.getText().trim());
            appendOutput(v == null ? "Vehicle not found (HashMap lookup)." : "FOUND (HashMap): " + v);
        });

        linearSearch.addActionListener(e -> {
            Vehicle v = manager.searchVehicleLinear(regField.getText().trim());
            appendOutput(v == null ? "Vehicle not found (Linear Search)." : "FOUND (Linear Search): " + v);
        });

        return wrapWithOutput(panel);
    }

    private JPanel buildRouteTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        slotSelector = new JComboBox<>();
        for (String slotId : manager.getSlots().keySet()) {
            slotSelector.addItem(slotId);
        }
        addRow(panel, c, 0, "Select Allocated Slot:", slotSelector);

        JButton findRoute = new JButton("Find Shortest Route (Dijkstra)");
        JButton checkConnectivity = new JButton("Verify Layout Connectivity (DFS)");

        c.gridx = 0; c.gridy = 1;
        panel.add(findRoute, c);
        c.gridx = 1; c.gridy = 1;
        panel.add(checkConnectivity, c);

        findRoute.addActionListener(e -> {
            String slotId = (String) slotSelector.getSelectedItem();
            List<String> path = manager.findRouteToSlot(slotId);
            if (path.isEmpty()) {
                appendOutput("No route found to " + slotId);
            } else {
                int dist = manager.getRouteDistance(path);
                appendOutput("Shortest route to " + slotId + ": "
                        + String.join(" -> ", path) + "  | Total distance = " + dist + " m");
                mapPanel.setHighlightPath(path);
            }
        });

        checkConnectivity.addActionListener(e -> {
            List<String> visited = manager.verifyConnectivity();
            appendOutput("DFS Traversal from ENTRANCE (" + visited.size() + " nodes reachable): "
                    + String.join(" -> ", visited));
        });

        return wrapWithOutput(panel);
    }

    private JPanel buildQueueTab() {
        JPanel panel = new JPanel(new BorderLayout());
        queueListModel = new DefaultListModel<>();
        JList<String> queueList = new JList<>(queueListModel);
        panel.add(new JLabel("  Vehicles Waiting (FIFO Queue):"), BorderLayout.NORTH);
        panel.add(new JScrollPane(queueList), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel summary = new JLabel();
        summary.setName("summary");
        panel.add(summary, BorderLayout.NORTH);

        reportTableModel = new DefaultTableModel(
                new Object[]{"Slot ID", "Status", "Reserved", "Times Used"}, 0);
        JTable table = new JTable(reportTableModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh Report (Merge Sort by Usage)");
        refresh.addActionListener(e -> refreshAll());
        panel.add(refresh, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout());
        historyListModel = new DefaultListModel<>();
        JList<String> historyList = new JList<>(historyListModel);
        panel.add(new JLabel("  Recent Activity (most recent first - Stack):"), BorderLayout.NORTH);
        panel.add(new JScrollPane(historyList), BorderLayout.CENTER);
        return panel;
    }

    private void addRow(JPanel panel, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridx = 0; c.gridy = row;
        panel.add(new JLabel(label), c);
        c.gridx = 1; c.gridy = row;
        panel.add(field, c);
    }

    private JPanel wrapWithOutput(JPanel formPanel) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(formPanel, BorderLayout.NORTH);

        JTextArea outputArea = new JTextArea(10, 50);
        outputArea.setEditable(false);
        outputAreas.add(outputArea);

        JScrollPane scroll = new JScrollPane(outputArea);
        scroll.setBorder(BorderFactory.createTitledBorder("System Messages"));
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private void appendOutput(String message) {
        for (JTextArea area : outputAreas) {
            area.append(message + "\n");
            area.setCaretPosition(area.getDocument().getLength());
        }
    }

    private void refreshAll() {
        mapPanel.repaint();

        queueListModel.clear();
        for (Vehicle v : manager.getWaitingQueueSnapshot()) {
            queueListModel.addElement(v.toString());
        }

        historyListModel.clear();
        for (String entry : manager.getActivityHistory()) {
            historyListModel.addElement(entry);
        }

        reportTableModel.setRowCount(0);
        for (ParkingSlot slot : manager.getSlotsSortedByUsage()) {
            reportTableModel.addRow(new Object[]{
                    slot.getId(),
                    slot.isOccupied() ? "Occupied (" + slot.getAssignedVehicleRegNo() + ")" : "Vacant",
                    slot.isReserved() ? "Yes" : "No",
                    slot.getUsageCount()
            });
        }
    }

    private static class MapPanel extends JPanel {
        private final ParkingManager manager;
        private List<String> highlightPath;

        MapPanel(ParkingManager manager) {
            this.manager = manager;
            setBackground(Color.WHITE);
        }

        void setHighlightPath(List<String> path) {
            this.highlightPath = path;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Graph graph = manager.getGraph();

            g2.setStroke(new BasicStroke(2));
            for (String nodeId : graph.getAllNodeIds()) {
                Node from = graph.getNode(nodeId);
                for (Graph.Edge edge : graph.getNeighbors(nodeId)) {
                    Node to = graph.getNode(edge.to);
                    if (isHighlighted(nodeId, edge.to)) {
                        g2.setColor(Color.RED);
                        g2.setStroke(new BasicStroke(4));
                    } else {
                        g2.setColor(Color.LIGHT_GRAY);
                        g2.setStroke(new BasicStroke(2));
                    }
                    g2.drawLine(from.getX(), from.getY(), to.getX(), to.getY());

                    int mx = (from.getX() + to.getX()) / 2;
                    int my = (from.getY() + to.getY()) / 2;
                    g2.setColor(Color.GRAY);
                    g2.drawString(edge.weight + "m", mx, my - 5);
                }
            }

            for (String nodeId : graph.getAllNodeIds()) {
                Node node = graph.getNode(nodeId);
                Color fill;
                int size = 40;

                if (node.getType() == Node.Type.SLOT) {
                    ParkingSlot slot = manager.getSlots().get(nodeId);
                    if (slot.isReserved()) {
                        fill = new Color(255, 193, 7);
                    } else if (slot.isOccupied()) {
                        fill = new Color(229, 57, 53);
                    } else {
                        fill = new Color(76, 175, 80);
                    }
                    size = 36;
                } else {
                    fill = new Color(33, 150, 243);
                    size = 30;
                }

                g2.setColor(fill);
                g2.fillOval(node.getX() - size / 2, node.getY() - size / 2, size, size);
                g2.setColor(Color.BLACK);
                g2.drawOval(node.getX() - size / 2, node.getY() - size / 2, size, size);
                g2.drawString(node.getId(), node.getX() - 10, node.getY() + size / 2 + 15);
            }
        }

        private boolean isHighlighted(String a, String b) {
            if (highlightPath == null) return false;
            for (int i = 0; i < highlightPath.size() - 1; i++) {
                String x = highlightPath.get(i);
                String y = highlightPath.get(i + 1);
                if ((x.equals(a) && y.equals(b)) || (x.equals(b) && y.equals(a))) {
                    return true;
                }
            }
            return false;
        }
    }
}
