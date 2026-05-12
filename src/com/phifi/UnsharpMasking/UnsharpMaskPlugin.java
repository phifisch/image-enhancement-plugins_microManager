package com.phifi.UnsharpMasking;

import org.micromanager.PropertyMap;
import org.micromanager.Studio;
import org.micromanager.data.ProcessorConfigurator;
import org.micromanager.data.ProcessorFactory;
import org.micromanager.data.ProcessorPlugin;
import org.scijava.plugin.Plugin;
import org.scijava.plugin.SciJavaPlugin;

@Plugin(type = ProcessorPlugin.class)
public class UnsharpMaskPlugin implements ProcessorPlugin, SciJavaPlugin {
    private Studio studio;

    @Override
    public void setContext(Studio studio) {
        this.studio = studio;
    }

    @Override
    public ProcessorConfigurator createConfigurator(PropertyMap settings) {
        return new UnsharpMaskConfigurator(studio, settings);
    }

    @Override
    public ProcessorFactory createFactory(PropertyMap settings) {
        return new UnsharpMaskFactory(studio);
    }

    @Override
    public String getName() {
        return "Unsharp Masking";
    }

    @Override
    public String getHelpText() {
        return "Applies unsharp masking (subtracting a blurred image) to the live stream.";
    }

    @Override
    public String getVersion() {
        return "1.0";
    }

    @Override
    public String getCopyright() {
        return "Open Source";
    }
}