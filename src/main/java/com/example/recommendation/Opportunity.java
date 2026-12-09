package com.example.recommendation;

import java.util.List;

public record Opportunity(String id, String title, String organization, String type,
                         String description, List<String> skills, String level,
                         String deadline, String color) {}
