package com.examen.parking.ui;

import com.examen.parking.service.ParkingSystemService;
import com.examen.parking.exception.ParkingException;
import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private JLabel totalSpacesLabel;
    private JLabel availableSpacesLabel;
    private JLabel occupiedSpacesLabel;
    private JLabel vehicleCountLabel;
    private JLabel percentageLabel;
    private JButton refreshButton;
    private JTextArea statsArea;
    private ParkingSystemService service;

    public DashboardPanel(ParkingSystemService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top panel with stats
        JPanel topPanel = new JPanel(new GridLayout(2, 3, 10, 10));

        // Total Spaces
        totalSpacesLabel = new JLabel("Total Places: 100");
        totalSpacesLabel.setFont(new Font("Arial", Font.BOLD, 18));
        totalSpacesLabel.setHorizontalAlignment(SwingConstants.CENTER);
        totalSpacesLabel.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));
        topPanel.add(totalSpacesLabel);

        // Available Spaces
        availableSpacesLabel = new JLabel("Places Disponibles: 100");
        availableSpacesLabel.setFont(new Font("Arial", Font.BOLD, 18));
        availableSpacesLabel.setHorizontalAlignment(SwingConstants.CENTER);
        availableSpacesLabel.setBorder(BorderFactory.createLineBorder(Color.GREEN, 2));
        topPanel.add(availableSpacesLabel);

        // Occupied Spaces
        occupiedSpacesLabel = new JLabel("Places Occupées: 0");
        occupiedSpacesLabel.setFont(new Font("Arial", Font.BOLD, 18));
        occupiedSpacesLabel.setHorizontalAlignment(SwingConstants.CENTER);
        occupiedSpacesLabel.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        topPanel.add(occupiedSpacesLabel);

        // Vehicle Count
        vehicleCountLabel = new JLabel("Véhicules Présents: 0");
        vehicleCountLabel.setFont(new Font("Arial", Font.BOLD, 18));
        vehicleCountLabel.setHorizontalAlignment(SwingConstants.CENTER);
        vehicleCountLabel.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 2));
        topPanel.add(vehicleCountLabel);

        // Percentage
        percentageLabel = new JLabel("Taux d'occupation: 0%");
        percentageLabel.setFont(new Font("Arial", Font.BOLD, 18));
        percentageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        percentageLabel.setBorder(BorderFactory.createLineBorder(new Color(102, 51, 153), 2));
        topPanel.add(percentageLabel);

        // Refresh Button
        refreshButton = new JButton("🔄 Actualiser");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 14));
        refreshButton.setBackground(new Color(70, 130, 180));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> rafraichir());
        topPanel.add(refreshButton);

        add(topPanel, BorderLayout.NORTH);

        // Bottom panel with detailed stats
        statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        statsArea.setBorder(BorderFactory.createTitledBorder("Informations Détaillées"));
        JScrollPane scrollPane = new JScrollPane(statsArea);
        add(scrollPane, BorderLayout.CENTER);

        // Initial update
        rafraichir();

        // Auto-refresh every 3 seconds
        javax.swing.Timer timer = new javax.swing.Timer(3000, e -> rafraichir());
        timer.start();
    }

    private void rafraichir() {
        try {
            int total = service.obtenirCapaciteTotale();
            int occupied = service.obtenirPlacesOccupees();
            int available = service.obtenirPlacesDisponibles();
            double percentage = service.obtenirPourcentageOccupation();

            totalSpacesLabel.setText("Total Places: " + total);
            availableSpacesLabel.setText("Places Disponibles: " + available);
            occupiedSpacesLabel.setText("Places Occupées: " + occupied);
            vehicleCountLabel.setText("Véhicules Présents: " + occupied);
            percentageLabel.setText(String.format("Taux d'occupation: %.1f%%", percentage));

            statsArea.setText(service.obtenirStatistiques());
        } catch (ParkingException e) {
            statsArea.setText("❌ Erreur: " + e.getMessage());
        }
    }
}
