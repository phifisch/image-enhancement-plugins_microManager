package com.phifi.clahe;

import org.micromanager.Studio;
import org.micromanager.data.Processor;
import org.micromanager.data.ProcessorFactory;

public class ClaheFactory implements ProcessorFactory {
    private final Studio studio;

    public ClaheFactory(Studio studio) {
        this.studio = studio;
    }

    @Override
    public Processor createProcessor() {
        return new ClaheProcessor(studio);
    }
}