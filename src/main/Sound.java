package main;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public class Sound {

	private static final float VOLUME = 0.5f;

	private final AudioFormat format;
	private final byte[] audioData;
	private final Clip primaryClip;
	private final List<Clip> overlappingClips = new ArrayList<Clip>();
	private boolean looping;
	static int length;

	public Sound(URL url) throws IOException {
		AudioFormat loadedFormat;
		byte[] loadedAudioData;
		try (AudioInputStream input = AudioSystem.getAudioInputStream(url)) {
			loadedFormat = input.getFormat();
			loadedAudioData = readAudioData(input);
		} catch (UnsupportedAudioFileException e) {
			throw new IOException("Unable to load audio from URL: " + url, e);
		}
		format = loadedFormat;
		audioData = loadedAudioData;
		try {
			primaryClip = createClip();
		} catch (LineUnavailableException e) {
			throw new IOException("Unable to open audio from URL: " + url, e);
		}
	}

	public Sound(String soundtrack) throws IOException {
		this(new File(soundtrack).toURI().toURL());
	}

	private static byte[] readAudioData(AudioInputStream input) throws IOException {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		byte[] buffer = new byte[8192];
		int bytesRead;
		while ((bytesRead = input.read(buffer)) != -1) {
			output.write(buffer, 0, bytesRead);
		}
		return output.toByteArray();
	}

	private Clip createClip() throws LineUnavailableException {
		Clip clip = AudioSystem.getClip();
		try {
			clip.open(format, audioData, 0, audioData.length);
			applyVolume(clip);
			return clip;
		} catch (LineUnavailableException | RuntimeException e) {
			clip.close();
			throw e;
		}
	}

	private static void applyVolume(Clip clip) {
		if (VOLUME < 0.0f || VOLUME > 1.0f) {
			throw new IllegalStateException("Sound volume must be between 0.0 and 1.0");
		}
		if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
			throw new IllegalStateException("Audio clip does not support volume control");
		}

		FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
		float decibels = VOLUME == 0.0f ? gain.getMinimum() : (float) (20.0 * Math.log10(VOLUME));
		gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels)));
	}

	public synchronized void play() {
		if (looping) {
			stop();
		}
		if (primaryClip.isRunning()) {
			playOverlappingVoice();
		} else {
			primaryClip.setFramePosition(0);
			primaryClip.start();
		}
	}

	public synchronized void loop() {
		stop();
		looping = true;
		primaryClip.loop(Clip.LOOP_CONTINUOUSLY);
	}

	public synchronized void stop() {
		looping = false;
		primaryClip.stop();
		primaryClip.setFramePosition(0);
		Clip[] clips;
		synchronized (overlappingClips) {
			clips = overlappingClips.toArray(new Clip[overlappingClips.size()]);
			overlappingClips.clear();
		}
		for (Clip activeClip : clips) {
			if (activeClip.isOpen()) {
				activeClip.stop();
				activeClip.close();
			}
		}
	}

	private void playOverlappingVoice() {
		final Clip voice;
		try {
			voice = createClip();
		} catch (LineUnavailableException e) {
			throw new IllegalStateException("Could not start sound playback", e);
		}

		synchronized (overlappingClips) {
			overlappingClips.add(voice);
		}
		voice.addLineListener(event -> {
			if (event.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
				synchronized (overlappingClips) {
					overlappingClips.remove(voice);
				}
				voice.close();
			}
		});
		try {
			voice.start();
		} catch (RuntimeException e) {
			synchronized (overlappingClips) {
				overlappingClips.remove(voice);
			}
			voice.close();
			throw e;
		}
	}

	public static void main(String args[]) throws Exception {
		URL url1 = Sound.class.getResource("/Music/player_claw.m4a");
		if (url1 == null) {
			throw new IOException("Missing sound resource: /Music/player_claw.m4a");
		}
		Sound soundtrack = new Sound(url1);
		soundtrack.play();
		soundtrack.loop();
		try {
			Thread.sleep(0);
		} catch (InterruptedException ie) {
		}
		soundtrack.stop();
	}
}
