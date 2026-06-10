package org.horn.leo.springvision;


import org.bytedeco.javacv.Frame;
import org.springframework.stereotype.Component;

import java.awt.*;
import org.bytedeco.javacv.*;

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
        grabber.start();

        Frame frame = grabber.grab();

        System.out.println(frame);

        grabber.stop();
    }

}
