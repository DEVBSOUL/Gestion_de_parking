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
import java.util.List;

public class TicketManagementPanel extends JPanel implements ParkingEventObserver {
    private JTable ticketTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private ParkingSystemService service;
    private Map<String, ParkingTicket> allTickets = new LinkedHashMap<>();
    private int ticketCounter = 1;

    public TicketManagementPanel(ParkingSystemService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Button Panel
        JPanel buttonPanel = new JPanel();
        refreshButton = new JButton("🔄 Actualiser");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.setBackground(new Color(70, 130, 180));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> chargerTickets());
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.NORTH);

        // Table
        String[] columnNames = {"ID Ticket", "Plaque", "Type", "Date d'entrée", "Date de sortie", "Durée", "Statut"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ticketTable = new JTable(tableModel);
        ticketTable.setFont(new Font("Arial", Font.PLAIN, 11));
        ticketTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        ticketTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(ticketTable);
        add(scrollPane, BorderLayout.CENTER);

        // Register as observer
        ParkingEventManager.getInstance().addObserver(this);

        // Charger les données depuis la base de données
        chargerDonneesDepuisDB();

        // Load tickets
        chargerTickets();
    }

    private void chargerDonneesDepuisDB() {
        try {
            var donneesVehicules = service.chargerDonneesVehicules();
            System.out.println("🔍 DEBUG: Chargement de " + donneesVehicules.size() + " véhicules depuis service");
            
            for (var entry : donneesVehicules.entrySet()) {
                String matricule = entry.getKey();
                java.sql.Timestamp[] dates = entry.getValue();
                java.sql.Timestamp entryTime = dates[0];
                java.sql.Timestamp exitTime = dates[1];
                
                System.out.println("  → " + matricule + ": entryTime=" + entryTime + ", exitTime=" + exitTime);
                
                if (!allTickets.containsKey(matricule)) {
                    // Récupérer le type du véhicule
                    String type = "Voiture";
                    try {
                        var vehicule = service.obtenirVehicule(matricule);
                        if (vehicule != null) {
                            type = vehicule.getType();
                        }
                    } catch (Exception ignored) {}
                    
                    String ticketId = "TKT-" + String.format("%03d", ticketCounter++);
                    ParkingTicket ticket = new ParkingTicket(
                        ticketId, 
                        matricule, 
                        type,
                        entryTime != null ? entryTime.toLocalDateTime() : LocalDateTime.now()
                    );
                    
                    if (exitTime != null) {
                        ticket.setExitTime(exitTime.toLocalDateTime());
                    }
                    
                    allTickets.put(matricule, ticket);
                    ParkingEventManager.getInstance().registerTicket(matricule, ticket);
                }
            }
            System.out.println("✅ Tickets chargés: " + allTickets.size() + " tickets");
        } catch (Exception e) {
            System.err.println("❌ Erreur chargement tickets: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void chargerTickets() {
        tableModel.setRowCount(0);
        
        // Afficher tous les tickets (actifs et terminés) triés par ordre chronologique inverse
        List<ParkingTicket> sortedTickets = new ArrayList<>(allTickets.values());
        Collections.reverse(sortedTickets); // Les plus récents en premier
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        
        for (ParkingTicket ticket : sortedTickets) {
            LocalDateTime entryTime = ticket.getEntryTime();
            LocalDateTime exitTime = ticket.getExitTime();
            
            String dateEntree = entryTime.format(formatter);
            String dateSortie = exitTime != null ? exitTime.format(formatter) : "-";
            
            String duree;
            String statut;
            if (exitTime != null) {
                // Ticket terminé - calculer la durée totale
                long minutes = ChronoUnit.MINUTES.between(entryTime, exitTime);
                long heures = minutes / 60;
                long minutesRestantes = minutes % 60;
                duree = String.format("%dh %dmin", heures, minutesRestantes);
                statut = "✅ Terminé";
            } else {
                // Ticket actif - calculer la durée en cours
                long minutes = ChronoUnit.MINUTES.between(entryTime, LocalDateTime.now());
                long heures = minutes / 60;
                long minutesRestantes = minutes % 60;
                duree = String.format("%dh %dmin", heures, minutesRestantes);
                statut = "🟢 En cours";
            }
            
            Object[] row = {
                ticket.getTicketId(),
                ticket.getMatricule(),
                ticket.getType(),
                dateEntree,
                dateSortie,
                duree,
                statut
            };
            tableModel.addRow(row);
        }
    }

    @Override
    public void onVehicleEntered(String plate, String type) {
        // Vérifier si le ticket existe déjà dans le registre global
        ParkingTicket existingTicket = ParkingEventManager.getInstance().getTicket(plate);
        
        if (existingTicket != null) {
            // Le ticket a déjà été créé par EntryVehiclePanel, on l'ajoute juste à notre map locale
            allTickets.put(plate, existingTicket);
        } else if (!allTickets.containsKey(plate)) {
            // Créer un nouveau ticket seulement s'il n'existe nulle part
            String ticketId = "TKT-" + String.format("%03d", ticketCounter++);
            ParkingTicket ticket = new ParkingTicket(ticketId, plate, type, LocalDateTime.now());
            allTickets.put(plate, ticket);
            // Enregistrer dans le gestionnaire global
            ParkingEventManager.getInstance().registerTicket(plate, ticket);
        }
        chargerTickets();
    }

    @Override
    public void onVehicleExited(String plate) {
        // Marquer le ticket comme terminé avec date de sortie
        ParkingTicket ticket = allTickets.get(plate);
        if (ticket != null && ticket.isActive()) {
            ticket.setExitTime(LocalDateTime.now());
        }
        chargerTickets();
    }

    @Override
    public void onParkingUpdated() {
        chargerTickets();
    }
}
