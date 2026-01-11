package com.examen.parking.ui;

import com.examen.parking.service.ParkingSystemService;
import com.examen.parking.model.Vehicule;
import com.examen.parking.model.Voiture;
import com.examen.parking.model.Moto;
import com.examen.parking.model.ParkingTicket;
import com.examen.parking.exception.ParkingException;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;

public class EntryVehiclePanel extends JPanel {
    private JTextField plateTextField;
    private JComboBox<String> vehicleTypeCombo;
    private JButton enterButton;
    private JTextArea messageArea;
    private JLabel capacityLabel;
    private ParkingSystemService service;

    public EntryVehiclePanel(ParkingSystemService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        
        inputPanel.add(new JLabel("Plaque d'immatriculation:"));
        plateTextField = new JTextField();
        plateTextField.setFont(new Font("Arial", Font.PLAIN, 14));
        inputPanel.add(plateTextField);

        inputPanel.add(new JLabel("Type de véhicule:"));
        vehicleTypeCombo = new JComboBox<>(new String[]{"🚗 Voiture", "🏍️ Moto"});
        vehicleTypeCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        inputPanel.add(vehicleTypeCombo);

        inputPanel.add(new JLabel("Capacité du parking:"));
        capacityLabel = new JLabel("100/100 places libres");
        capacityLabel.setFont(new Font("Arial", Font.BOLD, 12));
        capacityLabel.setForeground(new Color(34, 139, 34));
        inputPanel.add(capacityLabel);

        inputPanel.add(new JLabel(""));
        enterButton = new JButton("✅ Entrée Véhicule");
        enterButton.setFont(new Font("Arial", Font.BOLD, 14));
        enterButton.setBackground(new Color(34, 139, 34));
        enterButton.setForeground(Color.WHITE);
        enterButton.addActionListener(e -> handleEntry());
        inputPanel.add(enterButton);

        add(inputPanel, BorderLayout.NORTH);

        // Message Area
        messageArea = new JTextArea();
        messageArea.setEditable(false);
        messageArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        messageArea.setBorder(BorderFactory.createTitledBorder("Résultat de l'opération"));
        JScrollPane scrollPane = new JScrollPane(messageArea);
        add(scrollPane, BorderLayout.CENTER);

        // Actualiser capacité
        actualiserCapacite();
    }

    private void actualiserCapacite() {
        try {
            int occupied = service.obtenirPlacesOccupees();
            int available = service.obtenirPlacesDisponibles();
            capacityLabel.setText(available + "/" + service.obtenirCapaciteTotale() + " places libres");
            
            if (available < 10) {
                capacityLabel.setForeground(Color.RED);
            } else if (available < 30) {
                capacityLabel.setForeground(new Color(255, 165, 0));
            } else {
                capacityLabel.setForeground(new Color(34, 139, 34));
            }
        } catch (ParkingException e) {
            capacityLabel.setText("Erreur: " + e.getMessage());
        }
    }

    private void handleEntry() {
        String plate = plateTextField.getText().trim().toUpperCase();
        String typeDisplay = (String) vehicleTypeCombo.getSelectedItem();
        String type = typeDisplay.contains("Voiture") ? "Voiture" : "Moto";

        if (plate.isEmpty()) {
            messageArea.setText("❌ ERREUR: Veuillez entrer une plaque d'immatriculation");
            return;
        }

        try {
            // Créer le véhicule
            Vehicule vehicule;
            if ("Voiture".equals(type)) {
                vehicule = new Voiture(plate);
            } else {
                vehicule = new Moto(plate);
            }

            // Ajouter au parking
            service.ajouterVehicule(vehicule);

            // Enregistrer le ticket dans le registre central AVANT de notifier
            LocalDateTime entryTime = LocalDateTime.now();
            ParkingTicket ticket = new ParkingTicket("T-" + plate + "-" + System.currentTimeMillis(), 
                                                     plate, type, entryTime);
            ParkingEventManager.getInstance().registerTicket(plate, ticket);

            messageArea.setText(
                "✅ SUCCÈS - Véhicule enregistré\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                "Type: " + type + "\n" +
                "Plaque: " + plate + "\n" +
                "Heure d'entrée: " + entryTime.format(
                    java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")) + "\n\n" +
                "✅ Billet créé et place assignée"
            );
            plateTextField.setText("");
            actualiserCapacite();

            // Notifier tous les panneaux APRÈS avoir enregistré le ticket
            ParkingEventManager.getInstance().notifyVehicleEntered(plate, type);
        } catch (ParkingException e) {
            messageArea.setText("❌ ERREUR:\n" + e.getMessage());
        }
    }
}
