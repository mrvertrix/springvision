package org.horn.leo.springvision;

import org.bytedeco.javacv.*;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Point;
import org.bytedeco.opencv.opencv_core.Scalar;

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

        Mat mat = converter.convert(frame);

      

        return converter.convert(mat);
    }
}