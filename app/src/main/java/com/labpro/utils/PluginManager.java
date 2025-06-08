package com.labpro.utils;
import com.labpro.plugin.Plugin;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.io.IOException;


public class PluginManager {
    public static PluginManager instance;
    private final List<Plugin> loadedPlugins;
    private final Map<String, URLClassLoader> pluginClassLoaders; // Map untuk menyimpan ClassLoader setiap plugin

    private PluginManager() {
        this.loadedPlugins = new ArrayList<>();
        this.pluginClassLoaders = new HashMap<>(); // Inisialisasi map
    }

    public static synchronized PluginManager getInstance() {
        if (instance == null) {
            instance = new PluginManager();
        }
        return instance;
    }

    public void addPlugin(Plugin plugin, URLClassLoader classLoader) {
        if (plugin != null && !isPluginLoaded(plugin.getName())) {
            loadedPlugins.add(plugin);
            pluginClassLoaders.put(plugin.getName(), classLoader); // Simpan ClassLoader-nya
            System.out.println("Plugin added: " + plugin.getName());
        } else if (plugin != null) {
            System.out.println("Plugin '" + plugin.getName() + "' already loaded.");
        }
    }


    public Optional<Plugin> getPluginByName(String pluginName) {
        return loadedPlugins.stream()
                .filter(p -> p.getName().equals(pluginName))
                .findFirst();
    }

    public Optional<URLClassLoader> getPluginClassLoader(String pluginName) {
        return Optional.ofNullable(pluginClassLoaders.get(pluginName));
    }

    public boolean isPluginLoaded(String pluginName) {
        return loadedPlugins.stream().anyMatch(p -> p.getName().equals(pluginName));
    }

    public List<Plugin> getLoadedPlugins() {
        return Collections.unmodifiableList(loadedPlugins);
    }

    public void removePlugin(Plugin plugin) {
        if (plugin != null) {
            loadedPlugins.remove(plugin);
            URLClassLoader classLoader = pluginClassLoaders.remove(plugin.getName());
            if (classLoader != null) {
                try {
                    // Tutup ClassLoader jika memungkinkan untuk membebaskan sumber daya JAR
                    classLoader.close();
                } catch (IOException e) {
                    System.err.println("Error closing plugin classloader: " + e.getMessage());
                }
            }
        }
    }
}
