package com.mycompany.todoapp.ui;

import com.mycompany.todoapp.util.ColorPalette;
import javax.swing.JFrame;
import java.awt.Dimension;

/**
 * Abstract base class for all application frames.
 * Demonstrates Inheritance and provides a consistent look and feel.
 */
public abstract class BaseFrame extends JFrame {

    public BaseFrame(String title) {
        super(title);
        initializeFrame();
    }

    /**
     * Initializes common frame properties (size, close operation, look, etc.)
     */
    private void initializeFrame() {
        this.setSize(new Dimension(1000, 700));
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.getContentPane().setBackground(ColorPalette. MAIN_BACKGROUND);
        this.setLocationRelativeTo(null); // Center the window
    }
    
    /**
     * Abstract method that concrete frames must implement to build their unique layout.
     * This forces subclass implementation (Abstraction/Polymorphism).
     */
    protected abstract void setupLayout();
}