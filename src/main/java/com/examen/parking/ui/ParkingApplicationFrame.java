package com.examen.parking.ui;

import com.examen.parking.service.ParkingSystemService;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class ParkingApplicationFrame extends JFrame {
    private JTabbedPane tabbedPane;
    private DashboardPanel dashboardPanel;
    private EntryVehiclePanel entryPanel;
    private ExitVehiclePanel exitPanel;
    private TicketManagementPanel ticketPanel;
    private ParkingSpotPanel spotPanel;
    private HistoryPanel historyPanel;

    public ParkingApplicationFrame(ParkingSystemService service) {
        setTitle("🅿️ Système de Gestion de Parking - Version 2.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setIconImage(createIcon());

        // Create Tabbed Pane
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 12));

        // Panel 1: Dashboard
        dashboardPanel = new DashboardPanel(service);
        tabbedPane.addTab("📊 Dashboard", dashboardPanel);

        // Panel 2: Entry Vehicle
        entryPanel = new EntryVehiclePanel(service);
        tabbedPane.addTab("🚗 Entrée Véhicule", entryPanel);

        // Panel 3: Exit Vehicle
        exitPanel = new ExitVehiclePanel(service);
        tabbedPane.addTab("🚪 Sortie Véhicule", exitPanel);

        // Panel 4: Ticket Management
        ticketPanel = new TicketManagementPanel(service);
        tabbedPane.addTab("🎫 Gestion Tickets", ticketPanel);

        // Panel 5: Parking Spot Management
        spotPanel = new ParkingSpotPanel(service);
        tabbedPane.addTab("📍 Gestion Places", spotPanel);

        // Panel 6: History & Statistics
        historyPanel = new HistoryPanel(service);
        tabbedPane.addTab("📈 Historique", historyPanel);

        add(tabbedPane);
        setVisible(true);
    }

    private Image createIcon() {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(new Color(70, 130, 180));
        g2d.fillRect(0, 0, 16, 16);
        g2d.dispose();
        return image;
    }
}
