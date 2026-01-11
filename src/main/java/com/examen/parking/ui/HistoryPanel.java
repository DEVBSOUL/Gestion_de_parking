package com.examen.parking.ui;

import com.examen.parking.service.ParkingSystemService;
import com.examen.parking.model.Vehicule;
import com.examen.parking.model.ParkingTicket;
import com.examen.parking.exception.ParkingException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class HistoryPanel extends JPanel implements ParkingEventObserver {
    private JTable historyTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JLabel statsLabel;
    private ParkingSystemService service;
    private Map<String, VehicleHistory> vehicleHistory = new LinkedHashMap<>();
    
    // Classe interne pour stocker l'historique complet
    private static class VehicleHistory {
        String matricule;
        String type;
        LocalDateTime entryTime;
        LocalDateTime exitTime;
        
        VehicleHistory(String matricule, String type, LocalDateTime entryTime) {
            this.matricule = matricule;
            this.type = type;
            this.entryTime = entryTime;
            this.exitTime = null;
        }
    }

    public HistoryPanel(ParkingSystemService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Panel - Stats
        JPanel topPanel = new JPanel(new BorderLayout());
        statsLabel = new JLabel("Statistiques du jour - Initialisation...");
        statsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statsLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        statsLabel.setBackground(new Color(200, 220, 240));
        statsLabel.setOpaque(true);
        topPanel.add(statsLabel, BorderLayout.CENTER);

        refreshButton = new JButton("🔄 Actualiser");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.setBackground(new Color(70, 130, 180));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> rafraichirHistorique());
        topPanel.add(refreshButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Table - Sans colonne Tarif
        String[] columnNames = {"Plaque", "Type", "Date Entrée", "Date Sortie", "Durée", "Statut"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(tableModel);
        historyTable.setFont(new Font("Arial", Font.PLAIN, 11));
        historyTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        historyTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(historyTable);
        add(scrollPane, BorderLayout.CENTER);

        // Register as observer
        ParkingEventManager.getInstance().addObserver(this);

        // Charger les données depuis la base de données au démarrage
        chargerDonneesDepuisDB();
        
        // Rafraîchir l'affichage APRÈS le chargement
        rafraichirHistorique();
    }

    private void chargerDonneesDepuisDB() {
        try {
            var donneesVehicules = service.chargerDonneesVehicules();
            System.out.println("🔍 DEBUG HISTORY: Chargement de " + donneesVehicules.size() + " véhicules");
            
            for (var entry : donneesVehicules.entrySet()) {
                String matricule = entry.getKey();
                java.sql.Timestamp[] dates = entry.getValue();
                java.sql.Timestamp entryTime = dates[0];
                java.sql.Timestamp exitTime = dates[1];
                
                System.out.println("  → " + matricule + ": entry=" + entryTime + ", exit=" + exitTime);
                
                if (!vehicleHistory.containsKey(matricule)) {
                    // Récupérer le type du véhicule
                    String type = "Voiture"; // Par défaut
                    try {
                        var vehicule = service.obtenirVehicule(matricule);
                        if (vehicule != null) {
                            type = vehicule.getType();
                        }
                    } catch (Exception ignored) {}
                    
                    VehicleHistory history = new VehicleHistory(
                        matricule, 
                        type,
                        entryTime != null ? entryTime.toLocalDateTime() : LocalDateTime.now()
                    );
                    
                    if (exitTime != null) {
                        history.exitTime = exitTime.toLocalDateTime();
                    }
                    
                    vehicleHistory.put(matricule, history);
                }
            }
            System.out.println("✅ Historique chargé: " + vehicleHistory.size() + " véhicules");
        } catch (Exception e) {
            System.err.println("❌ Erreur chargement historique: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void rafraichirHistorique() {
        try {
            tableModel.setRowCount(0);
            
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            LocalDateTime now = LocalDateTime.now();
            
            // Compter les véhicules actuellement au parking
            var currentVehicles = service.obtenirTousLesVehicules();
            Set<String> currentPlates = new HashSet<>();
            for (Vehicule v : currentVehicles) {
                currentPlates.add(v.getMatricule());
            }
            
            // Afficher tout l'historique (véhicules présents et sortis)
            // Trier du plus récent au plus ancien
            java.util.List<VehicleHistory> sortedHistory = new ArrayList<>(vehicleHistory.values());
            sortedHistory.sort((h1, h2) -> h2.entryTime.compareTo(h1.entryTime));
            
            for (VehicleHistory history : sortedHistory) {
                String dateEntree = history.entryTime.format(dateFormatter);
                String dateSortie;
                String duree;
                String statut;
                
                if (history.exitTime != null) {
                    // Véhicule sorti
                    dateSortie = history.exitTime.format(dateFormatter);
                    long minutes = ChronoUnit.MINUTES.between(history.entryTime, history.exitTime);
                    long heures = minutes / 60;
                    long minutesRestantes = minutes % 60;
                    duree = String.format("%dh %dmin", heures, minutesRestantes);
                    statut = "✅ Sorti";
                } else if (currentPlates.contains(history.matricule)) {
                    // Véhicule encore au parking
                    dateSortie = "-";
                    long minutes = ChronoUnit.MINUTES.between(history.entryTime, now);
                    long heures = minutes / 60;
                    long minutesRestantes = minutes % 60;
                    duree = String.format("%dh %dmin", heures, minutesRestantes);
                    statut = "🟢 Au parking";
                } else {
                    // Véhicule qui n'est plus là mais pas de date de sortie enregistrée
                    dateSortie = "Non enregistrée";
                    duree = "-";
                    statut = "⚠️ Sortie inconnue";
                }
                
                Object[] row = {
                    history.matricule,
                    history.type,
                    dateEntree,
                    dateSortie,
                    duree,
                    statut
                };
                tableModel.addRow(row);
            }
            
            updateStats(currentPlates.size(), vehicleHistory.size());
        } catch (ParkingException e) {
            tableModel.setRowCount(0);
        }
    }

    private void updateStats(int currentVehicles, int totalHistory) {
        long sortis = vehicleHistory.values().stream()
            .filter(h -> h.exitTime != null)
            .count();
        
        statsLabel.setText(String.format(
            "📊 Statistiques - Au parking: %d | Total entrées: %d | Sorties: %d",
            currentVehicles, totalHistory, sortis
        ));
    }

    @Override
    public void onVehicleEntered(String plate, String type) {
        // Ajouter ou récupérer l'historique du véhicule
        if (!vehicleHistory.containsKey(plate)) {
            ParkingTicket ticket = ParkingEventManager.getInstance().getTicket(plate);
            LocalDateTime entryTime = ticket != null ? ticket.getEntryTime() : LocalDateTime.now();
            vehicleHistory.put(plate, new VehicleHistory(plate, type, entryTime));
        }
        rafraichirHistorique();
    }

    @Override
    public void onVehicleExited(String plate) {
        // Marquer le véhicule comme sorti avec la date de sortie
        VehicleHistory history = vehicleHistory.get(plate);
        if (history != null && history.exitTime == null) {
            history.exitTime = LocalDateTime.now();
        }
        rafraichirHistorique();
    }

    @Override
    public void onParkingUpdated() {
        rafraichirHistorique();
    }
}
