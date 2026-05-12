package com.phifi.UnsharpMasking;

import org.micromanager.Studio;
import ij.process.ImageProcessor;
import ij.process.FloatProcessor;
import ij.process.ShortProcessor;
import ij.plugin.filter.GaussianBlur;
import org.micromanager.data.Image;
import org.micromanager.data.Processor;
import org.micromanager.data.ProcessorContext;

public class UnsharpMaskProcessor implements Processor {
    private final Studio studio;

    public UnsharpMaskProcessor(Studio studio) {
        this.studio = studio;
    }

    @Override
    public void processImage(Image image, ProcessorContext context) {
        if (image == null) {
            context.outputImage(image);
            return;
        }
        // 1. Configuration Parameters (Ideally pulled from your Plugin GUI)
        double sigma = 1.5;  // Radius of the Gaussian blur (defines edge scale)
        float amount = 0.7f; // Sharpening strength (k)
        
        // 2. Convert MM Image to ImageJ ImageProcessor
        // Studio.data().ij() provides the bridge between MM and ImageJ
        ImageProcessor ip = studio.data().ij().createProcessor(image);
        
        // 3. Create the blur mask
        // We duplicate to keep the original for the final addition
        ImageProcessor blurredIp = ip.duplicate();
        GaussianBlur gb = new GaussianBlur();
        gb.blurGaussian(blurredIp, sigma);
        
        // 4. Mathematical Sharpening: Original + Weight * (Original - Blurred)
        // To prevent clipping and handle negative values in (Orig - Blur), 
        // we convert to FloatProcessor for high-precision arithmetic.
        FloatProcessor fpOrig = ip.convertToFloatProcessor();
        FloatProcessor fpBlur = blurredIp.convertToFloatProcessor();
        
        float[] origPixels = (float[]) fpOrig.getPixels();
        float[] blurPixels = (float[]) fpBlur.getPixels();
        
        // Process pixels in a single pass for efficiency
        for (int i = 0; i < origPixels.length; i++) {
            float mask = origPixels[i] - blurPixels[i];
            origPixels[i] = origPixels[i] + (amount * mask);
        }
        
        // // Manual Clamp: Prevent values from exceeding the camera's bit-depth
        // if (origPixels > 4095) origPixels = 4095;
        // if (origPixels < 0) origPixels = 0;
        
        // 5. Convert back to the original bit depth (8-bit or 16-bit)
        // ImageProcessor resultIp;
        // if (ip instanceof ij.process.ByteProcessor) {
        //     resultIp = fpOrig.convertToByteProcessor();
        // } else {
        //     // Handles 16-bit microscopy data (ShortProcessor)
        //     resultIp = fpOrig.convertToShortProcessor();
        // }

        // We avoid convertToShortProcessor(true) to bypass ImageJ's auto-scaling.
        ShortProcessor resultIp = new ShortProcessor(ip.getWidth(), ip.getHeight());
        short[] resultPixels = (short[]) resultIp.getPixels();
        for (int i = 0; i < origPixels.length; i++) {
            // Cast float to int, then to short (Micro-manager treats short as unsigned)
            resultPixels[i] = (short) ((int) origPixels[i]);
        }
        
        // 6. Wrap back into a Micro-Manager Image object and pass to the next processor/display
        Image resultImage = studio.data().createImage(
        // Image resultImage = studio.data().ij().createImage( 
                // fpBlur.convertToShortProcessor(),
                // resultIp, 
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
        // Just leave this empty
    }
}