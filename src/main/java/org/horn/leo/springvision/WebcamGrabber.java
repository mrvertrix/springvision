package org.horn.leo.springvision;

import org.bytedeco.javacv.*;
import org.bytedeco.opencv.opencv_core.*;

import static org.bytedeco.opencv.global.opencv_imgproc.*;

public final class WebcamGrabber {

    private static final String DEVICE = "HD Pro Webcam C920:none";
    private static final int WIDTH = 1920;
    private static final int HEIGHT = 1080;
    private static final int FPS = 30;

    public static void main(String[] args) throws Exception {

        FFmpegFrameGrabber grabber = createGrabber();
        CanvasFrame window = new CanvasFrame("Live");

        OpenCVFrameConverter.ToMat converter =
                new OpenCVFrameConverter.ToMat();

        try {

            grabber.start();

            while (window.isVisible()) {

                Frame frame = grabber.grab();

                if (frame == null || frame.image == null) {
                    continue;
                }

                Frame processed =
                        processFrame(frame, converter);

                window.showImage(processed);
            }

        } finally {

            window.dispose();

            try {
                grabber.stop();
            } finally {
                grabber.release();
            }
        }
    }

    private static FFmpegFrameGrabber createGrabber() {

        FFmpegFrameGrabber grabber =
                new FFmpegFrameGrabber(DEVICE);

        grabber.setFormat("avfoundation");
        grabber.setFrameRate(FPS);
        grabber.setImageWidth(WIDTH);
        grabber.setImageHeight(HEIGHT);

        return grabber;
    }

    private static Frame processFrame(
            Frame frame,
            OpenCVFrameConverter.ToMat converter) {

        Mat src = converter.convert(frame);

        Mat gray = new Mat();
        cvtColor(src, gray, COLOR_BGR2GRAY); //Greyscale

        Mat blurred = new Mat();
        GaussianBlur(gray, blurred, new Size(5, 5), 0);

        Mat edges = new Mat();
        Canny(blurred, edges, 50, 150);

        MatVector contours = new MatVector();
        Mat hierarchy = new Mat();

        findContours(
                edges,
                contours,
                hierarchy,
                RETR_EXTERNAL,
                CHAIN_APPROX_SIMPLE
        );

        for (int i = 0; i < contours.size(); i++) {

            Mat contour = contours.get(i);

            double area = contourArea(contour);

            // ignore tiny noise
            if (area < 900) continue;

            Mat approx = new Mat();
            approxPolyDP(
                    contour,
                    approx,
                    0.02 * arcLength(contour, true),
                    true
            );

            // Post-it = 4 sides
            if (approx.rows() == 4) {

                MatVector pts = new MatVector(1);
                pts.put(0, approx);

                // draw outline
                polylines(
                        src,
                        pts,
                        true,
                        new Scalar(0, 255, 0, 0),
                        3,
                        LINE_AA,
                        0
                );
            }
        }

        return converter.convert(src);
    }
}