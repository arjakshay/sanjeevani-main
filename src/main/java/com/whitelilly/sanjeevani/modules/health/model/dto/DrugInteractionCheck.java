// modules/health/model/dto/DrugInteractionCheck.java
package com.whitelilly.sanjeevani.modules.health.model.dto;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class DrugInteractionCheck {
    private boolean hasInteractions = false;
    private boolean hasCriticalInteractions = false;
    private List<String> interactions = new ArrayList<>();
    private List<String> criticalInteractions = new ArrayList<>();

    public void addInteraction(String interaction, boolean critical) {
        this.hasInteractions = true;
        this.interactions.add(interaction);
        if (critical) {
            this.hasCriticalInteractions = true;
            this.criticalInteractions.add(interaction);
        }
    }
}