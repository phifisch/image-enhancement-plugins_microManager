package com.phifi.UnsharpMasking;

import org.micromanager.PropertyMap;
import org.micromanager.Studio;
import org.micromanager.data.ProcessorConfigurator;

public class UnsharpMaskConfigurator implements ProcessorConfigurator {
    private final PropertyMap settings;

    public UnsharpMaskConfigurator(Studio studio, PropertyMap settings) {
        // If Micro-Manager passes null settings, we generate an empty set to be safe
        if (settings == null) {
            this.settings = studio.data().getPropertyMapBuilder().build();
        } else {
            this.settings = settings;
        }
    }

    @Override
    public void showGUI() {
        // We leave this empty because we have no settings window to show
    }

    @Override
    public void cleanup() {
        // Nothing to clean up
    }

    @Override
    public PropertyMap getSettings() {
        // Hand the empty settings back to the pipeline so it doesn't crash
        return settings;
    }
}