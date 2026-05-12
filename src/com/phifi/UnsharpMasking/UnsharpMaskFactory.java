package com.phifi.UnsharpMasking;

import org.micromanager.Studio;
import org.micromanager.data.Processor;
import org.micromanager.data.ProcessorFactory;

public class UnsharpMaskFactory implements ProcessorFactory {
    private final Studio studio;

    public UnsharpMaskFactory(Studio studio) {
        this.studio = studio;
    }

    @Override
    public Processor createProcessor() {
        return new UnsharpMaskProcessor(studio);
    }
}