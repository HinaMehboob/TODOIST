package com.mycompany.todoapp.util;

import java.awt.Color;

/**
 * Utility class for defining and accessing the application's color palette.
 * Updated to match the "TODOIST" design.
 */
public class ColorPalette {
    
    // Using a common, safe bold font since custom TTF loading is outside the current scope.
    public static final String CUSTOM_FONT_NAME = "Arial Black"; 
    
    // Primary Colors derived from the "TODOIST" image
    
    /** Dark Blue for side panel and header text. */
    public static final Color SIDEBAR_DARK = new Color(25, 45, 60); 

    /** Faded Blue/Gray for the main content area background. */
    public static final Color MAIN_BACKGROUND = new Color(130, 160, 175); 

    /** Light color for buttons/sidebar highlights and Edit button background. */
    public static final Color ACCENT_LIGHT = new Color(175, 205, 220); 

    /** Button background color for 'Add New Task' and table headers. Also dark text color. */
    public static final Color BUTTON_DARK = new Color(40, 70, 90); 

    /** White for all text and table background. */
    public static final Color TEXT_LIGHT = Color.WHITE;

    /** Red for the Delete button. */
    public static final Color DELETE_RED = new Color(220, 50, 50);

    /** Light color for general background area (used for table background). */
    public static final Color PANEL_LIGHT = Color.WHITE;
    
    // Since the image shows a white/solid background, we don't need alternating colors.
    public static final Color TABLE_ROW_EVEN = PANEL_LIGHT; 
    public static final Color TABLE_ROW_ODD = PANEL_LIGHT;
}