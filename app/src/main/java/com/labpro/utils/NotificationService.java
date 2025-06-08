package com.labpro.utils;

import com.labpro.model.Kurir;
import com.labpro.model.Pengiriman;
import com.labpro.model.Parsel;
import com.labpro.model.Status;
import com.labpro.datastore.PengirimanRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.stream.Collectors;


public class NotificationService {
    
    private Thread notificationThread;
    private boolean isRunning = false;
    private Kurir currentKurir;
    private Consumer<List<Parsel>> notificationCallback;
    private PengirimanRepository pengirimanRepo;
    
    // Interval check dalam milisecond (5 detik)
    private static final long CHECK_INTERVAL = 5000;
    
    public NotificationService() {
        DataAdapter<List<Pengiriman>> adapter = new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {});
        pengirimanRepo = new PengirimanRepository(adapter);
    }
    
    /**
     * Mulai service notifikasi untuk kurir tertentu
     * @param kurir 
     * @param callback 
     */
    public void startNotificationService(Kurir kurir, Consumer<List<Parsel>> callback) {
        if (isRunning) {
            stopNotificationService();
        }
        
        this.currentKurir = kurir;
        this.notificationCallback = callback;
        this.isRunning = true;
        
        // Background thread untuk check parsel baru yang di-assign
        notificationThread = new Thread(this::checkForNewAssignedParcels);
        notificationThread.setDaemon(true); 
        notificationThread.setName("ParcelNotificationThread-" + kurir.getNama());
        notificationThread.start();
        
        System.out.println("Notification service dimulai untuk kurir: " + kurir.getNama());
    }
    
    // Untuk menghentikan sistem notifikasi
    public void stopNotificationService() {
        isRunning = false;
        if (notificationThread != null && notificationThread.isAlive()) {
            notificationThread.interrupt();
        }
        System.out.println("Notification service dihentikan");
    }
    
    
    // Background thread method untuk check PARSEL baru secara berkala
    private void checkForNewAssignedParcels() {
        while (isRunning && !Thread.currentThread().isInterrupted()) {
            try {
                List<Parsel> newParcels = findNewAssignedParcels();
                
                if (!newParcels.isEmpty() && notificationCallback != null) {
                    javafx.application.Platform.runLater(() -> {
                        notificationCallback.accept(newParcels);
                    });
                }

                Thread.sleep(CHECK_INTERVAL);
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println("Error dalam notification service: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    

    // Cari PARSEL baru yang di-assign ke kurir sejak login terakhir
    private List<Parsel> findNewAssignedParcels() {
        if (currentKurir == null) {
            return new ArrayList<>();
        }

        final LocalDateTime cutoffTime = currentKurir.getLastLoginTime() != null 
            ? currentKurir.getLastLoginTime() 
            : LocalDateTime.now().minusYears(10); 
        
        try {
            List<Pengiriman> allPengiriman = pengirimanRepo.findAll();
            List<Parsel> newParcels = new ArrayList<>();
            
            // Filter pengiriman yang di-assign ke kurir ini dan updated setelah login terakhir
            List<Pengiriman> relevantPengiriman = allPengiriman.stream()
                .filter(p -> p.getKurir() != null)
                .filter(p -> p.getKurir().getId().equals(currentKurir.getId()))
                .filter(p -> p.getStatus() == Status.Menunggu_Kurir) // Status baru di-assign
                .filter(p -> p.getTanggalDiperbarui().isAfter(cutoffTime))
                .collect(Collectors.toList());
            
            for (Pengiriman pengiriman : relevantPengiriman) {
                if (pengiriman.getListParsel() != null) {
                    newParcels.addAll(pengiriman.getListParsel());
                }
            }
            
            return newParcels;
                
        } catch (Exception e) {
            System.err.println("Error saat mencari parsel baru: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    
    // Get current running status
    public boolean isRunning() {
        return isRunning;
    }
    
    // Get current kurir
    public Kurir getCurrentKurir() {
        return currentKurir;
    }
}