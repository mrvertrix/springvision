package org.horn.leo.springvision;


import org.bytedeco.javacv.Frame;
import org.bytedeco.opencv.opencv_core.Mat;
import org.springframework.stereotype.Component;

import java.awt.*;

import org.bytedeco.javacv.*;

import static org.bytedeco.opencv.global.opencv_imgproc.*;
import static org.bytedeco.opencv.global.opencv_imgcodecs.imwrite;
import static org.bytedeco.opencv.global.opencv_imgproc.COLOR_YUV2BGR_YUYV;

@Component
public class WebcamGrabber
{
    public static void main(String[] args) throws Exception {
        // macOS camera device (default webcam)
        FFmpegFrameGrabber grabber =
                new FFmpegFrameGrabber("default:none");

        grabber.setFormat("avfoundation");
        grabber.setFrameRate(30);
        grabber.setPixelFormat(1);
        grabber.setImageWidth(1280);
        grabber.setImageHeight(720);


        grabber.start();
        // grab a frame (you may need a few warm-up frames on macOS)
        Frame frame = null;

        for (int i = 0; i < 5; i++) {
            frame = grabber.grab();
            if (frame != null && frame.image != null) {
                break;
            }
        }

        if (frame == null || frame.image == null) {
            throw new RuntimeException("No valid frame captured");
        }

        // Convert via OpenCV Mat (IMPORTANT FIX)
        OpenCVFrameConverter.ToMat converter =
                new OpenCVFrameConverter.ToMat();

        Mat mat = converter.convert(frame);

        if (mat == null) {
            throw new RuntimeException("Mat conversion failed");
        }
        // 🔥 CRITICAL FIX: convert YUV → BGR
        Mat bgr = new Mat();
        cvtColor(mat, bgr, COLOR_YUV2BGR_YUYV);

        // Save image using OpenCV (more reliable than ImageIO here)
        imwrite("capture.jpg", bgr);

        System.out.println("Saved capture.jpg");

        grabber.stop();
        grabber.release();
    }

}
