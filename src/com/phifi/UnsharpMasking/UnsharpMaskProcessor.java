package com.phifi.UnsharpMasking;

import org.micromanager.Studio;
import org.micromanager.PropertyMap;
import ij.process.ImageProcessor;
import ij.process.FloatProcessor;
import ij.process.ShortProcessor;
import ij.plugin.filter.GaussianBlur;
import org.micromanager.data.Image;
import org.micromanager.data.Processor;
import org.micromanager.data.ProcessorContext;

public class UnsharpMaskProcessor implements Processor {
    private final Studio studio;
    
    // Volatile ensures the image processing thread instantly sees changes from the GUI thread
    public static volatile double liveSigma = 1.5;
    public static volatile float liveAmount = 0.7f;

    public UnsharpMaskProcessor(Studio studio, PropertyMap settings) {
        this.studio = studio;
        // Initialize from saved settings if they exist
        if (settings != null) {
            liveSigma = settings.getDouble("sigma", liveSigma);
            liveAmount = (float) settings.getDouble("amount", liveAmount);
        }
    }

    @Override
    public void processImage(Image image, ProcessorContext context) {
        if (image == null) {
            context.outputImage(image);
            return;
        }

        // 1. Pull the real-time parameters
        double sigma = liveSigma;
        float amount = liveAmount;
        
        // 2. Safely handle bit-depth to prevent white-outs
        int bitDepth = image.getMetadata().getBitDepth();
        if (bitDepth == 0) bitDepth = 16; // Fallback if metadata is missing
        int maxVal = (int) Math.pow(2, bitDepth) - 1;

        ImageProcessor ip = studio.data().ij().createProcessor(image);
        
        // 3. Create the blur mask
        ImageProcessor blurredIp = ip.duplicate();
        GaussianBlur gb = new GaussianBlur();
        gb.blurGaussian(blurredIp, sigma);
        
        // 4. High-precision arithmetic
        FloatProcessor fpOrig = ip.convertToFloatProcessor();
        FloatProcessor fpBlur = blurredIp.convertToFloatProcessor();
        
        float[] origPixels = (float[]) fpOrig.getPixels();
        float[] blurPixels = (float[]) fpBlur.getPixels();
        
        // 5. Sharpen & Clamp (Per-Pixel)
        for (int i = 0; i < origPixels.length; i++) {
            float mask = origPixels[i] - blurPixels[i];
            float enhanced = origPixels[i] + (amount * mask);
            
            // Manual Clamp to camera bounds
            if (enhanced > maxVal) enhanced = maxVal;
            if (enhanced < 0) enhanced = 0;
            
            origPixels[i] = enhanced;
        }
        
        // 6. Convert back to original 16-bit without auto-scaling
        ShortProcessor resultIp = new ShortProcessor(ip.getWidth(), ip.getHeight());
        short[] resultPixels = (short[]) resultIp.getPixels();
        for (int i = 0; i < origPixels.length; i++) {
            resultPixels[i] = (short) ((int) origPixels[i]);
        }
        
        // 7. Output to the pipeline
        Image resultImage = studio.data().createImage(
                resultPixels,
                image.getWidth(),
                image.getHeight(),
                image.getBytesPerPixel(),
                image.getNumComponents(),
                image.getCoords(), 
                image.getMetadata()
        );
        
        context.outputImage(resultImage);
    }

    @Override
    public void cleanup(ProcessorContext context) {
        // Nothing needed here
    }
}