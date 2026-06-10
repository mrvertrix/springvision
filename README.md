# springvision

for MacOS it was necessary to install this component externally.

brew install ffmpeg

I was then able to run this command :

ffmpeg -f avfoundation -list_devices true -i ""

Which returns results like :

```aiignore
ffmpeg version 8.1.1 Copyright (c) 2000-2026 the FFmpeg developers
  built with Apple clang version 16.0.0 (clang-1600.0.26.6)
  configuration: --prefix=/opt/homebrew/Cellar/ffmpeg/8.1.1 --enable-shared --enable-pthreads --enable-version3 --cc=clang --host-cflags= --host-ldflags= --enable-ffplay --enable-gpl --enable-libsvtav1 --enable-libopus --enable-libx264 --enable-libmp3lame --enable-libdav1d --enable-libvmaf --enable-libvpx --enable-libx265 --enable-openssl --enable-videotoolbox --enable-audiotoolbox --enable-neon
  libavutil      60. 26.101 / 60. 26.101
  libavcodec     62. 28.101 / 62. 28.101
  libavformat    62. 12.101 / 62. 12.101
  libavdevice    62.  3.101 / 62.  3.101
  libavfilter    11. 14.101 / 11. 14.101
  libswscale      9.  5.101 /  9.  5.101
  libswresample   6.  3.101 /  6.  3.101
2026-06-10 19:16:56.980 ffmpeg[60170:18835019] WARNING: Add NSCameraUseContinuityCameraDeviceType to your Info.plist to use AVCaptureDeviceTypeContinuityCamera.
2026-06-10 19:16:57.127 ffmpeg[60170:18835019] WARNING: AVCaptureDeviceTypeExternal is deprecated for Continuity Cameras. Please use AVCaptureDeviceTypeContinuityCamera and add NSCameraUseContinuityCameraDeviceType to your Info.plist.
[AVFoundation indev @ 0x148804900] AVFoundation video devices:
[AVFoundation indev @ 0x148804900] [0] FaceTime HD Camera
[AVFoundation indev @ 0x148804900] [1] HD Pro Webcam C920
[AVFoundation indev @ 0x148804900] [2] Drax 7 (2) Desk View Camera
[AVFoundation indev @ 0x148804900] [3] Drax 7 (2) Camera
[AVFoundation indev @ 0x148804900] [4] Capture screen 0
[AVFoundation indev @ 0x148804900] [5] Capture screen 1
[AVFoundation indev @ 0x148804900] [6] Capture screen 2
[AVFoundation indev @ 0x148804900] AVFoundation audio devices:
[AVFoundation indev @ 0x148804900] [0] Poly Blackwire 3320 Series
[AVFoundation indev @ 0x148804900] [1] Drax 7 (2) Microphone
[AVFoundation indev @ 0x148804900] [2] HD Pro Webcam C920
[AVFoundation indev @ 0x148804900] [3] MacBook Pro Microphone

```