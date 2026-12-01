# UI and sound-level engineering notes

## Gauge dimensions

The monitoring gauge is a custom Android `View`, so it uses the available view width and height rather than screen pixels. Its nominal height is 286 dp, the arc radius is derived from the smaller view dimension, and the stroke is 12 dp. The idle circular control has an 8 dp visual halo and a minimum view height of 250 dp. The active stop target is drawn as a 164 dp by 40 dp button area inside the same clickable view.

These dimensions keep the control large enough for touch interaction while allowing the monitor screen to remain a vertically scrolling RTL layout. The gauge does not create a second microphone capture path and its animations are cancelled when the view detaches.

## Sound-level measurement

The service calculates RMS directly from the normalized float samples already read into the existing `AudioRecord` buffer:

`RMS = sqrt(sum(sample²) / sampleCount)`

The displayed digital level is `20 * log10(RMS)` relative to full scale. Near-zero input is clamped to -90 dBFS to avoid negative infinity. The value is smoothed with a faster attack coefficient (0.65) and slower release coefficient (0.20), then converted to a 0–100 visual gauge range over -60 to 0 dBFS. UI updates are limited to approximately five per second.

This is a device-dependent digital signal indicator, not calibrated dB SPL. Microphone sensitivity, gain, preprocessing, and the device audio path vary between phones. The application must not present this reading as a laboratory sound-pressure measurement without a separate calibration procedure.
