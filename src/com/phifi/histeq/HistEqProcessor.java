package com.phifi.histeq;

import org.micromanager.Studio;
import org.micromanager.data.Image;
import org.micromanager.data.Processor;
import org.micromanager.data.ProcessorContext;

public class HistEqProcessor implements Processor {
    private final Studio studio;

    public HistEqProcessor(Studio studio) {
        this.studio = studio;
    }

    @Override
    public void processImage(Image image, ProcessorContext context) {
        if (image == null) {
            context.outputImage(image);
            return;
        }
        // We only apply this to 16-bit images (common for scientific cameras)
        if (image.getBytesPerPixel() == 2) {
            short[] originalPixels = (short[]) image.getRawPixels();
            if (originalPixels == null) {
                context.outputImage(image);
                return;
            }

            // Extract real bit depth from metadata, default to 16 if missing
            Integer metaBitDepth = image.getMetadata().getBitDepth();
            int bitDepth = (metaBitDepth != null && metaBitDepth > 0) ? metaBitDepth : 16;
            
            short[] newPixels = equalizeHistogram(originalPixels, bitDepth);

            // Create a new image with the modified pixels but identical metadata
            Image newImage = studio.data().createImage(
                    newPixels, 
                    image.getWidth(), 
                    image.getHeight(), 
                    image.getBytesPerPixel(), 
                    image.getNumComponents(), 
                    image.getCoords(), 
                    image.getMetadata()
            );
            
            // Pass the new image down the pipeline
            context.outputImage(newImage);
        } else {
            // If it's not 16-bit, just pass it through untouched
            context.outputImage(image);
        }
    }

    private short[] equalizeHistogram(short[] pixels, int bitDepth) {
        int numBins = 1 << bitDepth;
        int maxPixelValue = numBins - 1;
        int[] hist = new int[numBins];
        
        // 1. Calculate Histogram
        for (short p : pixels) {
            // Use bitwise AND to handle Java's signed shorts as unsigned 16-bit integers
            int val = p & 0xffff;
            // Safety clamp: Prevent crash if a stray pixel exceeds stated bit depth
            if (val >= numBins) {
                val = maxPixelValue;
            }
            hist[val]++;
        }

        // 2. Calculate CDF (Cumulative Distribution Function)
        int[] cdf = new int[numBins];
        cdf[0] = hist[0];
        for (int i = 1; i < numBins; i++) {
            cdf[i] = cdf[i - 1] + hist[i];
        }

        // 3. Find minimum non-zero CDF value
        int minCdf = 0;
        for (int i = 0; i < numBins; i++) {
            if (cdf[i] > 0) {
                minCdf = cdf[i];
                break;
            }
        }

        // 4. Map old pixels to new equalized values
        short[] newPixels = new short[pixels.length];
        float denominator = pixels.length - minCdf;
        
        for (int i = 0; i < pixels.length; i++) {
            int val = pixels[i] & 0xffff;
            if (val >= numBins) {
                val = maxPixelValue; // Safety clamp
            }
            // Apply the global histogram equalization formula
            int equalized = Math.round(((cdf[val] - minCdf) / denominator) * maxPixelValue);
            newPixels[i] = (short) equalized;
        }

        return newPixels;
    }

    @Override
    public void cleanup(ProcessorContext context) {
        // Just leave this empty
    }
}