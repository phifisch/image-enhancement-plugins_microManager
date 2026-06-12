# image-enhancement-plugins_microManager
A collection of plugins for live streaming in microManager microscopy control software. Histogram equalization, CLAHE, unsharp masking and (possibly) more.

I wrote these for use with my own electrophysiology rig so that I could see the cells more clearly for patch-clamping.
It was stronlgy inspired by the mp4-stream-plugin by Oftatkofta, which gave me a clear example to follow for how to develop a micro-manager plugin (my experience with Java is limited).

## Why
In (visually targeted) electrophysiology, it's important to be able to discern the cell boundaries clearly. Unfortunately, there is very little contrast in typical preparations. Especially in vivo, the illumination is uneven, often brighter on one side than the other, strong scattering etc. It's near impossible t improve the illumination much if at all.
But we can try to enhance the image, adjusting contrast (beyond a min/max boundary), or enhance the salience of edges.

## Features
Currently, there are three separate plugins in this repo:
- **Global Histogram Equalisation** : make the contrast linear in the entire image
- **CLAHE** (Contrast Limited Adaptive Histogram Equalization) : similar vein, but operating on smaller tiles of the image to counter uneven illumination
- **Unsharp masking** : enhance the salience of edges by subtracting a blurred version of the image

## Installation
I assume that you have Micro-Manager 2.x installed already (tested with MM Studio version 2.0.3.20260120 (nightly build))

### Option 1: Download pre-built JARs
1) Download the jars individually
2) copy jar-file to your `mmplugins` folder in Micro-Manager
3) restart Micro-Manager

### Option 2: Compile from source
Requires the `ant` build system.
1) clone the repository
2) in the individual subfolder that you want: build with `ant jar`
3) copy from `dist/<pluginName>.jar` to `mmplugins` folder in Micro-Manager
4) restart Micro-Manager

Now, the new plugins should be available in `Plugins > On-The-Fly Image Processing`. Under `configure`, you will find options to adjust the algorithm.
