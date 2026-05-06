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
            short[] newPixels = equalizeHistogram(originalPixels);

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

    private short[] equalizeHistogram(short[] pixels) {
        int[] hist = new int[65536];
        
        // 1. Calculate Histogram
        for (short p : pixels) {
            // Use bitwise AND to handle Java's signed shorts as unsigned 16-bit integers
            hist[p & 0xffff]++;
        }

        // 2. Calculate CDF (Cumulative Distribution Function)
        int[] cdf = new int[65536];
        cdf[0] = hist[0];
        for (int i = 1; i < 65536; i++) {
            cdf[i] = cdf[i - 1] + hist[i];
        }

        // 3. Find minimum non-zero CDF value
        int minCdf = 0;
        for (int i = 0; i < 65536; i++) {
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
            // Apply the global histogram equalization formula
            int equalized = Math.round(((cdf[val] - minCdf) / denominator) * 65535.0f);
            newPixels[i] = (short) equalized;
        }

        return newPixels;
    }

    @Override
    public void cleanup(ProcessorContext context) {
        // Just leave this empty
    }
}