package com.phifi.clahe;

import org.micromanager.Studio;
import org.micromanager.PropertyMap;
import org.micromanager.data.Image;
import org.micromanager.data.Processor;
import org.micromanager.data.ProcessorContext;

public class ClaheProcessor implements Processor {
    private final Studio studio;
    
    // Live parameters updated by the Configurator
    public static volatile int liveTiles = 8;
    public static volatile float liveClip = 2.0f;

    public ClaheProcessor(Studio studio, PropertyMap settings) {
        this.studio = studio;
        if (settings != null) {
            liveTiles = settings.getInt("tiles", liveTiles);
            liveClip = (float) settings.getDouble("clip", liveClip);
        }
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
            int width = image.getWidth();
            int height = image.getHeight();

            // 1. Detect Bit Depth from Metadata to fix the "White Out"
            int bitDepth = image.getMetadata().getBitDepth();
            if (bitDepth == 0) bitDepth = 10; // Default to 10-bit if metadata is missing
            int numBins = 1 << bitDepth;  // 10-bit depth for Kiralux
            // int maxPossibleVal = numBins - 1; //calculate in CLAHE function

            // 2. Fetch Live GUI Parameters
            int nTiles = liveTiles;
            float clipLimit = liveClip;
            
            // Execute our from-scratch CLAHE algorithm
            short[] newPixels = applyClahe(originalPixels, width, height, nTiles, clipLimit, numBins);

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

    /**
    * Pure Java implementation of 16-bit CLAHE.
    */
    private short[] applyClahe(short[] pixels, int width, int height, int nTiles, float clipLimit, int numBins) {
        short[] out = new short[pixels.length];
        int tileW = width / nTiles;
        int tileH = height / nTiles;
        int maxVal = numBins - 1;

        // 1. Calculate histograms for each tile
        int[][][] hists = new int[nTiles][nTiles][numBins];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int tx = Math.min(x / tileW, nTiles - 1);
                int ty = Math.min(y / tileH, nTiles - 1);
                // Bitwise AND converts signed Java short to unsigned integer
                int val = pixels[y * width + x] & 0xffff;
                // Safety clamp to prevent array overflow from hot pixels
                if (val >= numBins) val = numBins - 1; 
                hists[ty][tx][val]++;
            }
        }

        // 2. Clip histograms and create Cumulative Distribution Functions (CDFs)
        int limit = (int) (clipLimit * (tileW * tileH) / numBins);
        limit = Math.max(limit, 1);

        int[][][] cdfs = new int[nTiles][nTiles][numBins];
        for (int ty = 0; ty < nTiles; ty++) {
            for (int tx = 0; tx < nTiles; tx++) {
                int[] hist = hists[ty][tx];

                // Clip and accumulate excess
                int excess = 0;
                for (int i = 0; i < numBins; i++) {
                    if (hist[i] > limit) {
                        excess += (hist[i] - limit);
                        hist[i] = limit;
                    }
                }
                
                // Redistribute excess equally among all bins
                int binIncr = excess / numBins;
                long sum = 0;
                int pixelsInTile = tileW * tileH;
                for (int i = 0; i < numBins; i++) {
                    sum += (hist[i] + binIncr);
                    // Scale to maxVal (e.g. 1023 instead of 65535)
                    cdfs[ty][tx][i] = (int) ((sum * maxVal) / pixelsInTile);
                }
            }
        }

        // 3. Bilinear Interpolation
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int val = (pixels[y * width + x] & 0xffff);
                if (val >= numBins) val = maxVal;

                // Find center points of the tiles relative to current pixel
                float txFloat = ((float) x / tileW) - 0.5f;
                float tyFloat = ((float) y / tileH) - 0.5f;

                // Clamp to prevent out-of-bounds arrays on the edges
                int tx1 = Math.max((int) Math.floor(txFloat), 0);
                int tx2 = Math.min(tx1 + 1, nTiles - 1);
                int ty1 = Math.max((int) Math.floor(tyFloat), 0);
                int ty2 = Math.min(ty1 + 1, nTiles - 1);

                // Calculate X interpolation weights
                float wx2 = txFloat - tx1; 
                if (wx2 < 0) wx2 = 0;
                float wx1 = 1.0f - wx2;

                // Calculate Y interpolation weights
                float wy2 = tyFloat - ty1; 
                if (wy2 < 0) wy2 = 0;
                float wy1 = 1.0f - wy2;

                // Interpolate from 4 nearest CDFs and cast back to 16-bit short
                float interpolated = wy1 * (wx1 * cdfs[ty1][tx1][val] + wx2 * cdfs[ty1][tx2][val]) +
                                     wy2 * (wx1 * cdfs[ty2][tx1][val] + wx2 * cdfs[ty2][tx2][val]);
                out[y * width + x] = (short) Math.min(interpolated, maxVal);
            }
        }
        return out;
    }


    @Override
    public void cleanup(ProcessorContext context) {
        // Just leave this empty
    }
}