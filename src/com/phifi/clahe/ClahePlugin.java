package com.phifi.clahe;

import org.micromanager.PropertyMap;
import org.micromanager.Studio;
import org.micromanager.data.ProcessorConfigurator;
import org.micromanager.data.ProcessorFactory;
import org.micromanager.data.ProcessorPlugin;
import org.scijava.plugin.Plugin;
import org.scijava.plugin.SciJavaPlugin;

@Plugin(type = ProcessorPlugin.class)
public class ClahePlugin implements ProcessorPlugin, SciJavaPlugin {
    private Studio studio;

    @Override
    public void setContext(Studio studio) {
        this.studio = studio;
    }

    @Override
    public ProcessorConfigurator createConfigurator(PropertyMap settings) {
        return new ClaheConfigurator(studio, settings);
    }

    @Override
    public ProcessorFactory createFactory(PropertyMap settings) {
        return new ClaheFactory(studio);
    }

    @Override
    public String getName() {
        return "CLAHE";
    }

    @Override
    public String getHelpText() {
        return "Applies global histogram equalization to the live stream (16-bit).";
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