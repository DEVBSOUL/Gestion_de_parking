package com.examen.parking.ui;

import com.examen.parking.service.ParkingSystemService;
import com.examen.parking.model.Vehicule;
import com.examen.parking.exception.ParkingException;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ExitVehiclePanel extends JPanel implements ParkingEventObserver {
    private JTextField plateTextField;
    private JButton exitButton;
    private JTextArea messageArea;
    private JLabel vehiclesListLabel;
    private ParkingSystemService service;

    public ExitVehiclePanel(ParkingSystemService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        
        inputPanel.add(new JLabel("Plaque d'immatriculation:"));
        plateTextField = new JTextField();
        plateTextField.setFont(new Font("Arial", Font.PLAIN, 14));
        inputPanel.add(plateTextField);

        vehiclesListLabel = new JLabel("Véhicules présents: 0");
        vehiclesListLabel.setFont(new Font("Arial", Font.BOLD, 12));
        inputPanel.add(vehiclesListLabel);

        inputPanel.add(new JLabel(""));
        exitButton = new JButton("🚪 Sortie Véhicule");
        exitButton.setFont(new Font("Arial", Font.BOLD, 14));
        exitButton.setBackground(new Color(220, 20, 60));
        exitButton.setForeground(Color.WHITE);
        exitButton.addActionListener(e -> handleExit());
        inputPanel.add(exitButton);

        add(inputPanel, BorderLayout.NORTH);

        // Message Area
        messageArea = new JTextArea();
        messageArea.setEditable(false);
        messageArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        messageArea.setBorder(BorderFactory.createTitledBorder("Résultat de l'opération"));
        JScrollPane scrollPane = new JScrollPane(messageArea);
        add(scrollPane, BorderLayout.CENTER);

        // Actualiser liste
        actualiserListe();
        
        // S'enregistrer comme observateur
        ParkingEventManager.getInstance().addObserver(this);
    }

    private void actualiserListe() {
        try {
            // Charger tous les véhicules avec leurs dates
            var allVehicules = service.obtenirTousLesVehicules();
            java.util.Map<String, java.sql.Timestamp[]> vehiculesData = service.chargerDonneesVehicules();
            
            // Filtrer seulement les véhicules ACTIFS (sans date de sortie)
            var vehicules = new java.util.ArrayList<com.examen.parking.model.Vehicule>();
            for (var v : allVehicules) {
                java.sql.Timestamp[] dates = vehiculesData.get(v.getMatricule());
                if (dates != null && dates[1] == null) { // date_sortie == null
                    vehicules.add(v);
                }
            }
            
            int count = vehicules.size();
            vehiclesListLabel.setText("Véhicules présents: " + count);
            
            StringBuilder sb = new StringBuilder("📋 VÉHICULES ACTUELLEMENT AU PARKING:\n");
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            sb.append("(Triés du plus récent au plus ancien)\n\n");
            
            if (vehicules.isEmpty()) {
                sb.append("Le parking est vide");
            } else {
                // Trier les véhicules par date d'entrée (plus récent en premier)
                var sortedVehicules = new java.util.ArrayList<>(vehicules);
                sortedVehicules.sort((v1, v2) -> {
                    LocalDateTime time1 = ParkingEventManager.getInstance().getEntryTime(v1.getMatricule());
                    LocalDateTime time2 = ParkingEventManager.getInstance().getEntryTime(v2.getMatricule());
                    if (time1 == null) return 1;
                    if (time2 == null) return -1;
                    return time2.compareTo(time1); // Plus récent en premier
                });
                
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                for (Vehicule v : sortedVehicules) {
                    LocalDateTime entryTime = ParkingEventManager.getInstance().getEntryTime(v.getMatricule());
                    String timeStr = entryTime != null ? entryTime.format(formatter) : "--:--:--";
                    sb.append("• ").append(v.getMatricule())
                      .append(" (").append(v.getType()).append(")")
                      .append(" - Entrée: ").append(timeStr).append("\n");
                }
            }
            messageArea.setText(sb.toString());
        } catch (ParkingException e) {
            messageArea.setText("❌ Erreur: " + e.getMessage());
        }
    }

    private void handleExit() {
        String plate = plateTextField.getText().trim().toUpperCase();

        if (plate.isEmpty()) {
            messageArea.setText("❌ ERREUR: Veuillez entrer une plaque d'immatriculation");
            return;
        }

        try {
            // Vérifier que le véhicule existe
            Vehicule vehicule = service.obtenirVehicule(plate);
            if (vehicule == null) {
                messageArea.setText("❌ ERREUR:\nVéhicule " + plate + " non trouvé au parking");
                return;
            }

            // Retirer du parking
            service.retirerVehicule(plate);

            messageArea.setText(
                "✅ SUCCÈS - Véhicule libéré\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                "Type: " + vehicule.getType() + "\n" +
                "Plaque: " + plate + "\n" +
                "Heure de sortie: " + LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("HH:mm:ss")) + "\n\n" +
                "✅ Billet fermé - Place libérée"
            );
            plateTextField.setText("");
            actualiserListe();

            // Notifier tous les panneaux
            ParkingEventManager.getInstance().notifyVehicleExited(plate);
        } catch (ParkingException e) {
            messageArea.setText("❌ ERREUR:\n" + e.getMessage());
        }
    }

    @Override
    public void onVehicleEntered(String plate, String type) {
        // Rafraîchir la liste immédiatement quand une voiture entre
        actualiserListe();
    }

    @Override
    public void onVehicleExited(String plate) {
        // Rafraîchir la liste immédiatement quand une voiture sort
        actualiserListe();
    }

    @Override
    public void onParkingUpdated() {
        // Rafraîchir la liste quand le parking est mis à jour
        actualiserListe();
    }
}
