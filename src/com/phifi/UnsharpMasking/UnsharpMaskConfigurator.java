package com.phifi.UnsharpMasking;

import javax.swing.*;
import java.awt.*;
import org.micromanager.PropertyMap;
import org.micromanager.Studio;
import org.micromanager.data.ProcessorConfigurator;

public class UnsharpMaskConfigurator extends JFrame implements ProcessorConfigurator {
    private final Studio studio;
    private PropertyMap settings;
    private JSlider sigmaSlider;
    private JSlider amountSlider;
    private JLabel sigmaLabel;
    private JLabel amountLabel;

    public UnsharpMaskConfigurator(Studio studio, PropertyMap settings) {
        this.studio = studio;
        if (settings == null) {
            this.settings = studio.data().getPropertyMapBuilder().build();
        } else {
            this.settings = settings;
        }
        
        // Sync the live processor variables with the saved settings
        UnsharpMaskProcessor.liveSigma = this.settings.getDouble("sigma", 1.5);
        UnsharpMaskProcessor.liveAmount = (float) this.settings.getDouble("amount", 0.7);

        initUI();
    }

    private void initUI() {
        setTitle("Unsharp Mask Settings");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE); // Hide, don't destroy
        setLayout(new GridLayout(4, 1));

        // JSliders only take ints. We scale by 10 (e.g., 15 = 1.5)
        int initialSigma = (int) (UnsharpMaskProcessor.liveSigma * 10);
        int initialAmount = (int) (UnsharpMaskProcessor.liveAmount * 10);

        sigmaLabel = new JLabel("Sigma (Blur Radius): " + UnsharpMaskProcessor.liveSigma);
        sigmaSlider = new JSlider(1, 50, initialSigma); // Range: 0.1 to 5.0
        sigmaSlider.addChangeListener(e -> updateLiveSettings());

        amountLabel = new JLabel("Amount (Strength): " + UnsharpMaskProcessor.liveAmount);
        amountSlider = new JSlider(0, 50, initialAmount); // Range: 0.0 to 5.0
        amountSlider.addChangeListener(e -> updateLiveSettings());

        add(sigmaLabel);
        add(sigmaSlider);
        add(amountLabel);
        add(amountSlider);
    }

    private void updateLiveSettings() {
        double s = sigmaSlider.getValue() / 10.0;
        float a = amountSlider.getValue() / 10.0f;

        sigmaLabel.setText("Sigma (Blur Radius): " + s);
        amountLabel.setText("Amount (Strength): " + a);

        // 1. Instantly update the live processor (Real-Time Adjustment)
        UnsharpMaskProcessor.liveSigma = s;
        UnsharpMaskProcessor.liveAmount = a;

        // 2. Save to PropertyMap so Micro-Manager remembers the values
        settings = studio.data().getPropertyMapBuilder()
            .putDouble("sigma", s)
            .putDouble("amount", (double) a)
            .build();
    }

    @Override
    public void showGUI() {
        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void cleanup() {
        dispose();
    }

    @Override
    public PropertyMap getSettings() {
        return settings;
    }
}