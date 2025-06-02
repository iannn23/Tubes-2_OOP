package com.labpro;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardController {
    @FXML private Label dashboardClockLabel;
    @FXML private Label dashboardDateLabel;

    public void updateClock(String time, String date) {
        if (dashboardClockLabel != null) dashboardClockLabel.setText(time);
        if (dashboardDateLabel != null) dashboardDateLabel.setText(date);
    }
}