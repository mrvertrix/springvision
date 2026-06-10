package org.horn.leo.springvision;

import org.bytedeco.javacv.*;
import org.bytedeco.opencv.global.opencv_core;
import org.bytedeco.opencv.opencv_core.*;

import javax.swing.*;

import static org.bytedeco.opencv.global.opencv_core.bitwise_not;
import static org.bytedeco.opencv.global.opencv_imgproc.*;
import static org.bytedeco.opencv.global.opencv_core.inRange;

public final class WebcamGrabber {

    private static final String DEVICE = "HD Pro Webcam C920:none";
    private static final int WIDTH = 1920;
    private static final int HEIGHT = 1080;
    private static final int FPS = 30;

    private static final byte H_MIN = 0;
    private static final byte S_MIN = 0;
    private static final byte V_MIN = (byte)200;

    private static final byte H_MAX = (byte)180;
    private static final byte S_MAX = (byte)45;
    private static final byte V_MAX = (byte)255;

    static Rect last = null;
    static int stableCount = 0;

    public static void main(String[] args) throws Exception {

        FFmpegFrameGrabber grabber = createGrabber();
        CanvasFrame window = new CanvasFrame("Live");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        CanvasFrame maskWindow = new CanvasFrame("Mask");;

        OpenCVFrameConverter.ToMat converter =
                new OpenCVFrameConverter.ToMat();

        try {

            grabber.start();

            while (window.isVisible()) {

                Frame frame = grabber.grab();

                if (frame == null || frame.image == null) {
                    continue;
                }

                FrameResult processed =
                        processFrame(frame, converter);

                FrameResult r = processFrame(frame, converter);

// show live video
                window.showImage(converter.convert(r.frame));

// optional debug windows (temporary)

               maskWindow.showImage(converter.convert(r.mask));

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

    private static FrameResult processFrame(
            Frame frame,
            OpenCVFrameConverter.ToMat converter) {

        Mat src = converter.convert(frame);

        // ----------------------------
        // 1. Convert to HSV (color filter)
        // ----------------------------
        Mat hsv = new Mat();
        cvtColor(src, hsv, COLOR_BGR2HSV);

        // Yellow Post-it range (tweak if needed)
        Mat lowerb = new Mat(1, 1, opencv_core.CV_8UC3);
        Mat upperb = new Mat(1, 1, opencv_core.CV_8UC3);

// HSV lower bound (H, S, V)
        lowerb.ptr(0, 0).put(H_MIN, S_MIN, V_MIN);
        upperb.ptr(0, 0).put(H_MAX, S_MAX, V_MAX);

        Mat mask = new Mat();
        inRange(hsv, lowerb, upperb, mask);
        bitwise_not(mask, mask);



        // ----------------------------
        // 2. Clean up noise
        // ----------------------------
        GaussianBlur(mask, mask, new Size(7, 7), 0);

        Mat kernel = getStructuringElement(MORPH_RECT, new Size(5, 5));
        morphologyEx(mask, mask, MORPH_CLOSE, kernel);

        // ----------------------------
        // 3. Find contours
        // ----------------------------
        MatVector contours = new MatVector();
        Mat hierarchy = new Mat();

        findContours(
                mask,
                contours,
                hierarchy,
                RETR_EXTERNAL,
                CHAIN_APPROX_SIMPLE
        );

        double bestArea = 0;
        Rect bestRect = null;


        // ----------------------------
        // 4. Filter contours
        // ----------------------------
        for (int i = 0; i < contours.size(); i++) {

            Mat contour = contours.get(i);
            double area = contourArea(contour);

            if (area < 2000 || area > 200000) continue;

            Rect r = boundingRect(contour);

            double aspect = (double) r.width() / r.height();
            if (aspect < 0.7 || aspect > 1.3) continue;

            double rectArea = r.width() * r.height();
            double fill = area / rectArea;
            if (fill < 0.4) continue;

            if (area > bestArea) {
                bestArea = area;
                bestRect = r;
            }
        }
        if (bestRect != null) {

            if (last != null && overlap(bestRect, last) > 0.5) {
                stableCount++;
            } else {
                stableCount = 0;
            }

            last = bestRect;

            if (stableCount < 2) {
                bestRect = null;
            }
        }



        // ----------------------------
        // 5. Draw result
        // ----------------------------
        if (bestRect != null) {
            rectangle(
                    src,
                    bestRect,
                    new Scalar(0, 255, 0, 0),
                    3,
                    LINE_8,
                    0
            );

            putText(
                    src,
                    "POST-IT",
                    new Point(bestRect.x(), bestRect.y() - 10),
                    FONT_HERSHEY_SIMPLEX,
                    0.7,
                    new Scalar(0, 255, 0, 0)
            );
        }

        FrameResult result = new FrameResult();

        result.frame = src;
        result.mask = mask;
        result.rect = bestRect;

        return result;
    }

    private static double overlap(Rect a, Rect b) {
        int x1 = Math.max(a.x(), b.x());
        int y1 = Math.max(a.y(), b.y());
        int x2 = Math.min(a.x() + a.width(), b.x() + b.width());
        int y2 = Math.min(a.y() + a.height(), b.y() + b.height());

        int inter = Math.max(0, x2 - x1) * Math.max(0, y2 - y1);
        int union = a.width() * a.height() + b.width() * b.height() - inter;

        return union == 0 ? 0 : (double) inter / union;
    }

    static class FrameResult {
        Mat frame;
        Mat mask;
        Rect rect;
    }

}