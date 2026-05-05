package com.yourname.histeq;

import org.micromanager.Studio;
import org.micromanager.data.Processor;
import org.micromanager.data.ProcessorFactory;

public class HistEqFactory implements ProcessorFactory {
    private final Studio studio;

    public HistEqFactory(Studio studio) {
        this.studio = studio;
    }

    @Override
    public Processor createProcessor() {
        return new HistEqProcessor(studio);
    }
}