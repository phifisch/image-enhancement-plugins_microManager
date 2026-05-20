package com.phifi.clahe;

import org.micromanager.PropertyMap;
import org.micromanager.Studio;
import org.micromanager.data.Processor;
import org.micromanager.data.ProcessorFactory;

public class ClaheFactory implements ProcessorFactory {
    private final Studio studio;
    private final PropertyMap settings;

    public ClaheFactory(Studio studio, PropertyMap settings) {
        this.studio = studio;
        this.settings = settings;
    }

    @Override
    public Processor createProcessor() {
        return new ClaheProcessor(studio, settings);
    }
}