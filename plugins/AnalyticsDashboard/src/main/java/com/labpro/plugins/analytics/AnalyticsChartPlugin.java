package com.labpro.plugins.analytics;

import com.labpro.plugin.Plugin;
import com.labpro.plugin.PluginContext;
import com.labpro.controller.PluginAnalyticsController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;

public class AnalyticsChartPlugin implements Plugin {

    private PluginContext context;
    private PluginAnalyticsController pluginAnalyticsController;

    public AnalyticsChartPlugin() {
        System.out.println("DEBUG (Plugin): AnalyticsChartPlugin instance created.");
    }

    @Override
    public String getName() {
        return "Analytics Status Pengiriman";
    } 

    @Override
    public String getDescription() {
        return "Menampilkan ringkasan visual status pengiriman yang telah Selesai atau Gagal.";
    }

    @Override
    public void onEnable(PluginContext context) {
        this.context = context;
        System.out.println("Plugin '" + getName() + "' telah diaktifkan. Context set.");
    }

    @Override
    public void onDisable() {
        System.out.println("Plugin '" + getName() + "' telah di-nonaktifkan.");
        this.pluginAnalyticsController = null;
    }


    public PluginContext getContext() {
        return context;
    }

    @Override
    public Optional<Node> getView(ClassLoader pluginClassLoader) {
        System.out.println("=== DEBUG Plugin View Loading ===");
        System.out.println("Plugin: " + getName());
        System.out.println("ClassLoader: " + pluginClassLoader.getClass().getName());
        
        try {
            // Strategy 1: Load via plugin's own class
            String fxmlPath = "/fxml/PluginAnalyticsView.fxml";
            URL fxmlUrl = this.getClass().getResource(fxmlPath);
            
            if (fxmlUrl == null) {
                // Strategy 2: Load via provided classloader
                fxmlUrl = pluginClassLoader.getResource(fxmlPath);
            }
            
            if (fxmlUrl == null) {
                // Strategy 3: Try without leading slash
                fxmlPath = "fxml/PluginAnalyticsView.fxml";
                fxmlUrl = this.getClass().getResource("/" + fxmlPath);
                if (fxmlUrl == null) {
                    fxmlUrl = pluginClassLoader.getResource(fxmlPath);
                }
            }
            
            if (fxmlUrl == null) {
                // Strategy 4: Debug - list all available resources
                System.out.println("=== Available Resources Debug ===");
                listAvailableResources(pluginClassLoader);
                System.err.println("❌ FXML not found: " + fxmlPath);
                return Optional.empty();
            }
            
            System.out.println("✅ FXML found at: " + fxmlUrl);
            
            // Create FXMLLoader
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            
            // IMPORTANT: Set the same classloader
            loader.setClassLoader(pluginClassLoader);
            
            // Set controller factory
            loader.setControllerFactory(type -> {
                try {
                    System.out.println("Creating controller: " + type.getName());
                    
                    // Load controller class via plugin classloader
                    Class<?> controllerClass = pluginClassLoader.loadClass(type.getName());
                    Object controllerInstance = controllerClass.getDeclaredConstructor().newInstance();

                    if (controllerInstance instanceof PluginAnalyticsController) {
                        this.pluginAnalyticsController = (PluginAnalyticsController) controllerInstance;
                        this.pluginAnalyticsController.setPluginContext(this.context);
                        System.out.println("✅ PluginAnalyticsController created and context set");
                    }
                    
                    return controllerInstance;
                } catch (Exception e) {
                    System.err.println("❌ Controller creation failed: " + e.getMessage());
                    e.printStackTrace();
                    throw new RuntimeException("Failed to create controller", e);
                }
            });

            Parent view = loader.load();
            System.out.println("✅ FXML loaded successfully!");
            return Optional.of(view);

        } catch (IOException e) {
            System.err.println("❌ IOException loading FXML: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("❌ Unexpected error: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }

    private void listAvailableResources(ClassLoader classLoader) {
        try {
            // Try to find jar file and list its contents
            String[] commonPaths = {
                "/", "/fxml/", "/css/", "/images/",
                "fxml/", "css/", "images/"
            };
            
            for (String path : commonPaths) {
                URL url = classLoader.getResource(path);
                System.out.println("Path '" + path + "': " + url);
            }
            
            // List specific files we're looking for
            String[] targetFiles = {
                "/fxml/PluginAnalyticsView.fxml",
                "fxml/PluginAnalyticsView.fxml",
                "/PluginAnalyticsView.fxml",
                "PluginAnalyticsView.fxml"
            };
            
            for (String file : targetFiles) {
                URL url = classLoader.getResource(file);
                System.out.println("File '" + file + "': " + url);
            }
            
        } catch (Exception e) {
            System.err.println("Error listing resources: " + e.getMessage());
        }
    }
}