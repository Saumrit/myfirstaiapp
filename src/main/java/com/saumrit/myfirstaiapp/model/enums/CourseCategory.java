package com.saumrit.myfirstaiapp.model.enums;

public enum CourseCategory {
    SPRING_BOOT("Spring-Boot"),
    CORE_JAVA("The core java 17"),
    FINANCE("Finance"),
    LAW("Law"),
    PHYSICS("Physics"),
    CHEMISTRY("Chemistry"),
    PSYCHOLOGY("Psychology"),
    WALL_ART("Wall_Art");

    final String description;

    CourseCategory(String description) {
        this.description = description;
    }
}
