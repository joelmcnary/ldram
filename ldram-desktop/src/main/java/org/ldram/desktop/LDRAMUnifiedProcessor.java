/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.io.FilenameUtils;
import org.ldram.common.util.Benchmarker;
import org.ldram.common.util.CommonDirectoryManager;
import org.ldram.finalizer.FinalizerJobHandler;
import org.ldram.finalizer.ffmpeg.FfmpegFinalizer;
import org.ldram.finalizer.model.FinalizerData;
import org.ldram.finalizer.util.FinalizerEnvironment;
import org.ldram.grammar.ParseException;
import org.ldram.pce.PositionCalculationEngine;
import org.ldram.pce.camera.CameraCommands;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.scene.Scene;
import org.ldram.pce.semantics.ProcessingData;
import org.ldram.rendering.RenderingService;
import org.ldram.rendering.instructions.RenderingJobInstructions;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LDRAMUnifiedProcessor {

	private static final long WAIT_PER_FRAME = 30000L;
	private static final long WAIT_PER_FINALIZATION_FRAME = 5000L;
	private static final long SLEEP_PER_FRAME = 1000L;
	private static final long FINALIZATION_SLEEP_TIME = 5000L;

	public void run(LDRAMParameters params)
			throws IOException, ParseException, InterpreterRuntimeException {
		Benchmarker.start("Total Processing Time");
		Benchmarker.start("PCE frame creation time");
		ProcessingData processingData = this.calcualteFramePositions(params);
		Benchmarker.stop("PCE frame creation time");
		Benchmarker.start("Scene rendering time");
		List<File> frameList = this.renderScene(params, processingData);
		if (params.isRemoteRender()) {
			this.waitForFrames(frameList);
		}
		Benchmarker.stop("Scene rendering time");
		Benchmarker.start("Movie finalization time");
		this.maybeFinalizeMovie(params, frameList, processingData);
		if (params.isRemoteRender()) {
			this.waitForMovie(params.getMovieFile(), frameList.size());
		}
		Benchmarker.stop("Movie finalization time");
		Benchmarker.stop("Total Processing Time");
		Benchmarker.recapBenchmarks();
		Benchmarker.reset();
	}

	private void waitForMovie(File movieFile, int frameListSize) {
		if (movieFile != null) {
			long start = System.currentTimeMillis();
			boolean finished = false;
			long totalWaitTime = WAIT_PER_FINALIZATION_FRAME * frameListSize;

			long lastSize = 0L;
			while (!finished && start + totalWaitTime > System.currentTimeMillis()) {
				boolean exists = movieFile.exists();
				if (exists) {
					long fileSize = movieFile.length();
					if (fileSize != lastSize) {
						lastSize = fileSize;
					} else {
						finished = true;
					}
				}
				if (!finished) {
					log.debug("Sleeping {} millies for finalization to complete", FINALIZATION_SLEEP_TIME);
					try {
						Thread.sleep(FINALIZATION_SLEEP_TIME);
					} catch (InterruptedException e) {
						log.trace("Woke up too early.", e);
					}

				}
			}
		}
	}

	private void waitForFrames(List<File> frameList) {
		List<File> missing = new ArrayList<>(frameList);
		long totalWaitTime = WAIT_PER_FRAME * missing.size();
		log.debug("Waiting {} millis for {} frames to finish", totalWaitTime, missing.size());
		long start = System.currentTimeMillis();
		long averageTimePerFrame = SLEEP_PER_FRAME;
		while (!missing.isEmpty() && start + totalWaitTime > System.currentTimeMillis()) {
			long intermittantSleepTime = averageTimePerFrame * missing.size();
			// If we are in the first quarter of processing, only wait half as long
			// So as to get a good feel for how long processing is taking.
			// If in the last eighth, only wait for half as long to reduce unneeded
			// sleep time
			if (missing.size() > (frameList.size() * 3) / 4 || missing.size() < frameList.size() / 8) {
				intermittantSleepTime = intermittantSleepTime / 2;
			} else {
				intermittantSleepTime = intermittantSleepTime - (intermittantSleepTime / 10);
			}
			log.debug("Sleeping {} millies for processing to complete", intermittantSleepTime);
			try {
				Thread.sleep(intermittantSleepTime);
			} catch (InterruptedException e) {
				log.trace("Woke up too early.", e);
			}
			Iterator<File> iter = missing.iterator();
			while (iter.hasNext()) {
				File toCheck = iter.next();
				if (toCheck.exists()) {
					iter.remove();
				}
			}
			long totalTimeSlept = System.currentTimeMillis() - start;
			long totalFramesProcessed = frameList.size() - missing.size();
			if (totalFramesProcessed != 0) {
				averageTimePerFrame = totalTimeSlept / totalFramesProcessed;
			}
			log.debug("Woke up.  {} frames remain to be processed", missing.size());
		}

	}

	private ProcessingData calcualteFramePositions(LDRAMParameters params)
			throws IOException, ParseException, InterpreterRuntimeException {
		PositionCalculationEngine pce = this.getPositionCalculationEngine();
		ProcessingData processingData = new ProcessingData();
		processingData.setBuildDirectory(params.getLDRAMFrameDirectory());
		processingData.setFramesPerSecond(params.getFramesPerSecond());
		processingData.setScript(params.getScript());
		pce.run(processingData);

		return processingData;
	}

	protected PositionCalculationEngine getPositionCalculationEngine() {
		return new PositionCalculationEngine();
	}

	public List<File> renderScene(LDRAMParameters params, ProcessingData processingData) throws IOException {
		File dir = params.getRenderedFrameDirectory();
		long start = params.getStartRenderFrame() == null ? 0L : params.getStartRenderFrame().longValue();
		long end = params.getEndRenderFrame() == null ? processingData.getEndFrame()
				: params.getEndRenderFrame().longValue();
		List<File> frameList = new ArrayList<>();
		for (long index = start; index < end; index += params.getSkipFrames()) {
			File aFile = processingData.getOutputFileList().get((int) index);
			String baseFileName = FilenameUtils.getBaseName(aFile.getName());
			File output = new File(dir, baseFileName + ".png");
			frameList.add(output);
			Scene scene = processingData.getScene();
			CameraCommands commands = scene.getCameraCommands(index);
			RenderingJobInstructions job = new RenderingJobInstructions();
			job.setImageHeight(params.getImageHeight());
			job.setImageWidth(params.getImageWidth());
			job.setFloorType(params.getFloorType());
			job.setSeamWidth(params.getSeamWidth());
			job.setQuality(params.getQuality());
			job.setCameraCommands(this.formatCameraOptions(commands.getCameraOptions()));
			job.setRenderingType(
					params.isImageMode() ? RenderingService.IMAGE_2D_RENDER : RenderingService.L4P_POV_RENDER);
			if (params.isRemoteRender()) {
				job.setInputFileName(CommonDirectoryManager.getReferenceForFile(aFile));
				job.setOutputImageFile(CommonDirectoryManager.getReferenceForFile(output));
				this.submitRemoteRenderJob(params, job);
			} else {
				job.setInputFileName(aFile.getCanonicalPath());
				job.setOutputImageFile(output.getCanonicalPath());
				this.submitLocalRenderJob(params, job);
			}
		}
		return frameList;
	}

	public void submitRemoteRenderJob(LDRAMParameters params, RenderingJobInstructions job) throws IOException {
		ObjectMapper m = new ObjectMapper();
		File aFile = CommonDirectoryManager.getDereferencedFile(job.getInputFileName());
		String baseFileName = FilenameUtils.getBaseName(aFile.getName());
		m.writeValue(new File(params.getRemoteRendererMonitorLocation(),
				baseFileName + RenderingService.LDRAM_RENDERING_INSTRUCTIONS_EXTENSION), job);
	}

	public void submitLocalRenderJob(LDRAMParameters params, RenderingJobInstructions job) throws IOException {
		RenderingService.render(job);
	}

	private String formatCameraOptions(String[] cameraOptions) {
		StringBuffer b = new StringBuffer("");
		for (String option : cameraOptions) {
			if (b.length() > 0) {
				b.append(" ");
			}
			b.append(option);
		}
		return b.toString();
	}

	public void maybeFinalizeMovie(LDRAMParameters data, List<File> frameList, ProcessingData processingData)
			throws IOException {
		if (data.getMovieFile() != null) {
			this.finalizeMovie(data, frameList, processingData);
		}
	}

	public void finalizeMovie(LDRAMParameters params, List<File> frameList, ProcessingData processingData)
			throws IOException {

		int numFrames = frameList.size();
		String name = params.getBaseFileName();
		int size = (int) Math.log10((double) numFrames) + 1;
		String format = name + "-%0" + size + "d.png";
		FinalizerData fData = new FinalizerData();
		fData.setFrameRate((int) params.getFramesPerSecond());
		fData.setHeight(1080);
		fData.setWidth(1920);
		fData.setImageFilePattern(format);
		fData.setSize(numFrames);
		if (params.isRemoteRender()) {
			this.submitRemoteFinalizerJob(params, fData);
		} else {
			this.submitLocalFinalizerJob(params, fData);
		}

	}

	protected void submitRemoteFinalizerJob(LDRAMParameters params, FinalizerData fData) throws IOException {
		if (params.getAudioTrack() != null) {
			fData.setAudioTrack(CommonDirectoryManager.getReferenceForFile(params.getAudioTrack()));
		}
		fData.setOutputFile(CommonDirectoryManager.getReferenceForFile(params.getMovieFile()));
		fData.setImageDirectory(CommonDirectoryManager.getReferenceForFile(params.getRenderedFrameDirectory()));

		ObjectMapper m = new ObjectMapper();
		String baseFileName = FilenameUtils.getBaseName(params.getMovieFile().getName());
		m.writeValue(new File(params.getRemoteRendererMonitorLocation(),
				baseFileName + FinalizerEnvironment.LDRAM_FINALIZER_INSTRUCTIONS_EXTENSION), fData);

	}

	protected void submitLocalFinalizerJob(LDRAMParameters params, FinalizerData fData) throws IOException {
		if (params.getAudioTrack() != null) {
			fData.setAudioTrack(params.getAudioTrack().getCanonicalPath());
		}
		fData.setOutputFile(params.getMovieFile().getCanonicalPath());
		fData.setImageDirectory(params.getRenderedFrameDirectory().getCanonicalPath());
		FinalizerJobHandler finalizer = this.getFinalizer();
		finalizer.runJob(fData);
	}

	protected FinalizerJobHandler getFinalizer() {
		return new FfmpegFinalizer();
	}

}
