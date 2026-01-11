package com.examen.parking.ui;

import com.examen.parking.controller.ParkingController;
import com.examen.parking.model.Voiture;
import com.examen.parking.model.Moto;
import com.examen.parking.exception.ParkingException;

import javax.swing.*;
import java.awt.*;

/**
 * Parking System UI - Swing Desktop Application
 * 
 * This class provides the user interface for the parking system.
 * It ONLY communicates with ParkingController.
 * No business logic, no DAO, no database operations.
 */
public class ParkingFrame extends JFrame {
    private final ParkingController controller;
    
    private JTextField plateTextField;
    private JComboBox<String> vehicleTypeCombo;
    private JButton enterButton;
    private JButton exitButton;
    private JTextArea messageArea;

    public ParkingFrame(ParkingController controller) {
        this.controller = controller;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Système de Parking");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Input panel (North)
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Entrée/Sortie Véhicule"));

        inputPanel.add(new JLabel("Numéro de Matricule:"));
        plateTextField = new JTextField();
        inputPanel.add(plateTextField);

        inputPanel.add(new JLabel("Type de Véhicule:"));
        vehicleTypeCombo = new JComboBox<>(new String[]{"Voiture", "Moto"});
        inputPanel.add(vehicleTypeCombo);

        enterButton = new JButton("Entrée");
        inputPanel.add(enterButton);

        exitButton = new JButton("Sortie");
        inputPanel.add(exitButton);

        // Message area (Center)
        messageArea = new JTextArea();
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(messageArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Messages"));

        // Add panels to main frame
        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Button actions
        enterButton.addActionListener(e -> handleEnter());
        exitButton.addActionListener(e -> handleExit());

        add(mainPanel);
        setVisible(true);
    }

    /**
     * Handle Enter button action
     * Reads plate and vehicle type, delegates to controller
     */
    private void handleEnter() {
        try {
            String plate = plateTextField.getText().trim();
            if (plate.isEmpty()) {
                messageArea.setText("❌ Erreur: Entrez un numéro de matricule");
                return;
            }

            String vehicleType = (String) vehicleTypeCombo.getSelectedItem();
            
            // Create vehicle based on type
            if ("Voiture".equals(vehicleType)) {
                controller.enterVehicle(new Voiture(plate));
            } else {
                controller.enterVehicle(new Moto(plate));
            }

            messageArea.setText("✅ Véhicule " + plate + " (" + vehicleType + ") entré avec succès");
            plateTextField.setText("");
            
        } catch (ParkingException e) {
            messageArea.setText("❌ Erreur: " + e.getMessage());
        } catch (Exception e) {
            messageArea.setText("❌ Erreur inattendue: " + e.getMessage());
        }
    }

    /**
     * Handle Exit button action
     * Reads plate number, delegates to controller
     */
    private void handleExit() {
        try {
            String plate = plateTextField.getText().trim();
            if (plate.isEmpty()) {
                messageArea.setText("❌ Erreur: Entrez un numéro de matricule");
                return;
            }

            controller.exitVehicle(plate);
            messageArea.setText("✅ Véhicule " + plate + " a quitté le parking");
            plateTextField.setText("");
            
        } catch (ParkingException e) {
            messageArea.setText("❌ Erreur: " + e.getMessage());
        } catch (Exception e) {
            messageArea.setText("❌ Erreur inattendue: " + e.getMessage());
        }
    }
}
