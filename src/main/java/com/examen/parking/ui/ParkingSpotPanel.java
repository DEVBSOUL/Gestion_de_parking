package com.examen.parking.ui;

import com.examen.parking.service.ParkingSystemService;
import com.examen.parking.model.Vehicule;
import com.examen.parking.exception.ParkingException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class ParkingSpotPanel extends JPanel implements ParkingEventObserver {
    private JTable spotTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private ParkingSystemService service;
    private JLabel statusLabel;
    
    // Historique des véhicules sortis avec leur dernière place occupée
    private Map<Integer, VehiculeInfo> recentlyExitedVehicles = new LinkedHashMap<>();
    
    // Classe interne pour stocker les infos du véhicule sorti
    private static class VehiculeInfo {
        String matricule;
        String type;
        
        VehiculeInfo(String matricule, String type) {
            this.matricule = matricule;
            this.type = type;
        }
    }

    public ParkingSpotPanel(ParkingSystemService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        statusLabel = new JLabel("État du parking");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        topPanel.add(statusLabel, BorderLayout.CENTER);

        refreshButton = new JButton("🔄 Actualiser");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.setBackground(new Color(70, 130, 180));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> chargerPlaces());
        topPanel.add(refreshButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columnNames = {"Place #", "État", "Véhicule", "Type"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        spotTable = new JTable(tableModel);
        spotTable.setFont(new Font("Arial", Font.PLAIN, 11));
        spotTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(spotTable);
        add(scrollPane, BorderLayout.CENTER);

        // Auto-refresh every 2 seconds
        chargerPlaces();
        javax.swing.Timer timer = new javax.swing.Timer(2000, e -> chargerPlaces());
        timer.start();

        // S'enregistrer comme observateur pour rafraîchir immédiatement
        ParkingEventManager.getInstance().addObserver(this);
    }

    private void chargerPlaces() {
        try {
            tableModel.setRowCount(0);
            
            // Charger tous les véhicules avec leurs dates
            List<Vehicule> allVehicules = service.obtenirTousLesVehicules();
            java.util.Map<String, java.sql.Timestamp[]> vehiculesData = service.chargerDonneesVehicules();
            
            // Filtrer seulement les véhicules actifs (sans date de sortie)
            List<Vehicule> vehicules = new java.util.ArrayList<>();
            for (Vehicule v : allVehicules) {
                java.sql.Timestamp[] dates = vehiculesData.get(v.getMatricule());
                if (dates != null && dates[1] == null) { // date_sortie == null
                    vehicules.add(v);
                }
            }
            
            int total = service.obtenirCapaciteTotale();
            int occupied = vehicules.size(); // Nombre de véhicules actifs
            int exited = recentlyExitedVehicles.size();
            
            // Actualiser status
            statusLabel.setText(String.format("🅿️ État: %d/%d occupées | %d sorties récentes",
                occupied, total, exited));

            // Afficher chaque place
            for (int i = 1; i <= total; i++) {
                String state;
                String plate;
                String type;
                
                // Vérifier si cette place a un véhicule sorti récemment
                if (recentlyExitedVehicles.containsKey(i)) {
                    VehiculeInfo info = recentlyExitedVehicles.get(i);
                    state = "🔵 Sortie";
                    plate = info.matricule + " (sorti)";
                    type = info.type;
                }
                // Chercher si une place est occupée
                else if (i <= vehicules.size()) {
                    Vehicule v = vehicules.get(i - 1);
                    state = "🔴 Occupée";
                    plate = v.getMatricule();
                    type = v.getType();
                } else {
                    state = "🟢 Libre";
                    plate = "-";
                    type = "-";
                }
                
                tableModel.addRow(new Object[]{i, state, plate, type});
            }
        } catch (ParkingException e) {
            tableModel.setRowCount(0);
            tableModel.addRow(new Object[]{"Erreur", e.getMessage(), "", ""});
        }
    }

    @Override
    public void onVehicleEntered(String plate, String type) {
        // Si le véhicule entre à nouveau, retirer de la liste des sortis
        recentlyExitedVehicles.values().removeIf(info -> info.matricule.equals(plate));
        chargerPlaces();
    }

    @Override
    public void onVehicleExited(String plate) {
        // Trouver quelle place était occupée par ce véhicule avant sa sortie
        try {
            List<Vehicule> vehiculesBeforeExit = service.obtenirTousLesVehicules();
            
            // Chercher le véhicule dans l'historique pour déterminer son type
            com.examen.parking.model.ParkingTicket ticket = 
                ParkingEventManager.getInstance().getTicket(plate);
            
            if (ticket != null) {
                // Trouver la première place libre (celle qui vient d'être libérée)
                int placeNumber = vehiculesBeforeExit.size() + 1;
                
                // Enregistrer le véhicule sorti avec sa place
                recentlyExitedVehicles.put(placeNumber, 
                    new VehiculeInfo(plate, ticket.getType()));
            }
        } catch (Exception e) {
            // En cas d'erreur, on enregistre quand même avec une place par défaut
            recentlyExitedVehicles.put(recentlyExitedVehicles.size() + 1, 
                new VehiculeInfo(plate, "Inconnu"));
        }
        
        chargerPlaces();
    }

    @Override
    public void onParkingUpdated() {
        chargerPlaces();
    }
}
