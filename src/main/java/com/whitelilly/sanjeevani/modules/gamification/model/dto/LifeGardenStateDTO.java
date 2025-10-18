package com.whitelilly.sanjeevani.modules.gamification.model.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class LifeGardenStateDTO {
    private int treeLevel;
    private int treeHealth;
    private List<GardenFlower> flowers;
    private List<GardenAnimal> animals;
    private int currentStreak;
    private int totalPoints;
    private int level;

    @Data
    public static class GardenFlower {
        private String type;
        private String color;
        private int x;
        private int y;
    }

    @Data
    public static class GardenAnimal {
        private String type;
        private String name;
        private int x;
        private int y;
    }
}