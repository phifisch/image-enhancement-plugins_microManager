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
        // Now passing settings down the chain
        return new UnsharpMaskFactory(studio, settings); 
    }

    @Override
    public String getName() {
        return "Unsharp Masking";
    }

    @Override
    public String getHelpText() {
        return "Applies unsharp masking to enhance cell boundaries in the live stream.";
    }

    @Override
    public String getVersion() {
        return "1.1";
    }

    @Override
    public String getCopyright() {
        return "Open Source";
    }
}