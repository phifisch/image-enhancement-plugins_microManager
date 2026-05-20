package com.phifi.clahe;

import javax.swing.*;
import java.awt.*;
import org.micromanager.PropertyMap;
import org.micromanager.Studio;
import org.micromanager.data.ProcessorConfigurator;

public class ClaheConfigurator extends JFrame implements ProcessorConfigurator {
    private final Studio studio;
    private PropertyMap settings;
    private JSlider tileSlider;
    private JSlider clipSlider;
    private JLabel tileLabel;
    private JLabel clipLabel;

    public ClaheConfigurator(Studio studio, PropertyMap settings) {
        this.studio = studio;
        this.settings = (settings == null) ? studio.data().getPropertyMapBuilder().build() : settings;
        
        // Sync live variables with saved settings
        ClaheProcessor.liveTiles = this.settings.getInt("tiles", 8);
        ClaheProcessor.liveClip = (float) this.settings.getDouble("clip", 2.0);

        initUI();
    }

    private void initUI() {
        setTitle("CLAHE Real-Time Settings");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setLayout(new GridLayout(4, 1));

        tileLabel = new JLabel("Grid Size (Tiles): " + ClaheProcessor.liveTiles + "x" + ClaheProcessor.liveTiles);
        tileSlider = new JSlider(2, 24, ClaheProcessor.liveTiles); // Range: 2x2 to 64x64 tiles
        tileSlider.addChangeListener(e -> updateSettings());

        clipLabel = new JLabel("Clip Limit: " + ClaheProcessor.liveClip);
        clipSlider = new JSlider(10, 100, (int)(ClaheProcessor.liveClip * 10)); // Range: 1.0 to 10.0
        clipSlider.addChangeListener(e -> updateSettings());

        add(tileLabel); add(tileSlider);
        add(clipLabel); add(clipSlider);
    }

    private void updateSettings() {
        int t = tileSlider.getValue();
        float c = clipSlider.getValue() / 10.0f;

        tileLabel.setText("Grid Size (Tiles): " + t + "x" + t);
        clipLabel.setText("Clip Limit: " + c);

        ClaheProcessor.liveTiles = t;
        ClaheProcessor.liveClip = c;

        settings = studio.data().getPropertyMapBuilder()
            .putInt("tiles", t)
            .putDouble("clip", (double) c)
            .build();
    }

    @Override public void showGUI() { setVisible(true); }
    @Override public void cleanup() { dispose(); }
    @Override public PropertyMap getSettings() { return settings; }
}