
package com.example.expedientes_juridicos.Service;

import java.time.LocalDateTime;

public class ActivityItem {

    private String action;
    private String descripcion;
    private String numFile;
    private LocalDateTime dateTime;

    // Constructor
    public ActivityItem(
            String action,
            String descripcion,
            String numFile,
            LocalDateTime dateTime) {

        this.action = action;
        this.descripcion = descripcion;
        this.numFile = numFile;
        this.dateTime = dateTime;
    }

    // Getters

    public String getAction() {
        return action;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getNumFile() {
        return numFile;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }
}
