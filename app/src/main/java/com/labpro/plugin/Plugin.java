package com.labpro.plugin;
import javafx.scene.Node;
import java.util.Optional;

public interface Plugin {
    String getName();
    String getDescription();
    void onEnable(PluginContext context);
    void onDisable();
    Optional<Node> getWidget();
    Optional<String> getFXMLPath();
    
}